package org.example.api.service;

import org.example.contract.common.error.ResourceNotFoundException;
import org.example.contract.common.pagination.PagedResponse;
import org.example.api.storage.InMemoryStorage;
import org.example.contract.dto.responses.CaseResponse;
import org.example.api.event.UserEventPublisher;
import org.example.contract.dto.requests.PatchUserRequest;
import org.example.contract.dto.requests.UserRequest;
import org.example.contract.dto.responses.UserResponse;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final InMemoryStorage storage;
    private final CaseService caseService;
    private final UserEventPublisher userEventPublisher;

    public UserService(InMemoryStorage storage, @Lazy CaseService caseService, UserEventPublisher userEventPublisher) {
        this.caseService = caseService;
        this.userEventPublisher = userEventPublisher;
        this.storage = storage;
    }

    public PagedResponse<UserResponse> findAll(int page, int size) {
        List<UserResponse> all = storage.users.values().stream()
                .sorted(Comparator.comparingLong(UserResponse::getId))
                .toList();
        int totalElements = all.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<UserResponse> content = (from >= totalElements) ? List.of() : all.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public UserResponse findById(Long id) {
        return Optional.ofNullable(storage.users.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("User", id));    }

    public UserResponse create(UserRequest request) {
        long id = storage.userSequence.incrementAndGet();
        String fullName = request.firstName() + " " + request.lastName();
        UserResponse user = UserResponse.builder()
                .id(id)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .fullName(fullName)
                .email(request.email())
                .position(request.position())
                .birthDate(request.birthDate())
                .accessibleCasesCount(0L)
                .build();
        storage.users.put(id, user);
        userEventPublisher.publishCreated(user);
        return user;
    }

    public UserResponse update(Long id, UserRequest request) {
        UserResponse existing = findById(id);
        String fullName = request.firstName() + " " + request.lastName();
        UserResponse updatedUser = UserResponse.builder()
                .id(id)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .fullName(fullName)
                .email(request.email())
                .position(request.position())
                .birthDate(request.birthDate())
                .accessibleCasesCount(existing.getAccessibleCasesCount())
                .build();
        storage.users.put(id, updatedUser);
        userEventPublisher.publishUpdated(updatedUser);
        return updatedUser;
    }

    public UserResponse patch(Long id, PatchUserRequest request) {
        UserResponse existing = findById(id);
        String newFirstName = request.firstName() != null ? request.firstName() : existing.getFirstName();
        String newLastName = request.lastName() != null ? request.lastName() : existing.getLastName();
        UserResponse updated = UserResponse.builder()
                .id(id)
                .firstName(newFirstName)
                .lastName(newLastName)
                .fullName(newFirstName + " " + newLastName)
                .email(request.email() != null ? request.email() : existing.getEmail())
                .position(request.position() != null ? request.position() : existing.getPosition())
                .birthDate(request.birthDate() != null ? request.birthDate() : existing.getBirthDate())
                .accessibleCasesCount(existing.getAccessibleCasesCount())
                .build();
        storage.users.put(id, updated);
        userEventPublisher.publishUpdated(updated);
        return updated;
    }

    public void delete(Long id) {
        UserResponse user = findById(id);

        int delaCount = (int) storage.cases.values().stream()
                .filter(b -> b.getAssignedTo() != null && b.getAssignedTo().getId().equals(id))
                .count();

        caseService.deleteCaseByUserId(id);
        storage.users.remove(id);
        userEventPublisher.publishDeleted(user, delaCount);
    }
    public List<UserResponse> findAllSimple() {
        return new ArrayList<>(storage.users.values());
    }
}
