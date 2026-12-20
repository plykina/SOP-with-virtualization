package org.example.api.service;

import org.example.contract.common.error.CaseNumberAlreadyExistsException;
import org.example.contract.common.error.ResourceNotFoundException;
import org.example.contract.common.pagination.PagedResponse;
import org.example.api.storage.InMemoryStorage;
import org.example.contract.dto.requests.CaseRequest;
import org.example.contract.dto.requests.PatchCaseRequest;
import org.example.contract.dto.responses.CaseResponse;
import org.example.api.event.CaseEventPublisher;
import org.example.contract.dto.responses.UserResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class CaseService {
    private final InMemoryStorage storage;
    private final UserService userService;
    private final CaseEventPublisher caseEventPublisher;

    public CaseService(
            InMemoryStorage storage,
            UserService userService,
            CaseEventPublisher caseEventPublisher
    ) {
        this.storage = storage;
        this.userService = userService;
        this.caseEventPublisher = caseEventPublisher;
    }

    public PagedResponse<CaseResponse> findAll(int page, int size) {
        Stream<CaseResponse> stream = storage.cases.values().stream()
                .sorted((c1, c2) -> c1.getId().compareTo(c2.getId()));

        List<CaseResponse> allCases = stream.toList();
        int totalElements = allCases.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<CaseResponse> content = (from >= totalElements) ? List.of() : allCases.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public CaseResponse findById(Long id) {
        return Optional.ofNullable(storage.cases.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));
    }

    public CaseResponse create(CaseRequest request) {
        validateCaseNumber(request.caseNumber(), null);
        UserResponse user = userService.findById(request.assignedToId());

        long id = storage.caseSequence.incrementAndGet();
        CaseResponse caseResponse = CaseResponse.builder()
                .id(id)
                .title(request.title())
                .caseNumber(request.caseNumber())
                .description(request.description())
                .securityLevel(request.securityLevel())
                .assignedTo(user)
                .status(request.status())
                .createdAt(OffsetDateTime.now().toLocalDate())
                .evidenceList(request.evidenceList() != null ? request.evidenceList() : List.of())
                .primarySuspect(request.primarySuspect())
                .readinessScore(null)
                .build();
        storage.cases.put(id, caseResponse);
        caseEventPublisher.publishCreated(caseResponse);
        return caseResponse;
    }

    public CaseResponse update(Long id, CaseRequest request) {
        CaseResponse existing = findById(id);
        validateCaseNumber(request.caseNumber(), id);

        CaseResponse updated = CaseResponse.builder()
                .id(id)
                .title(request.title())
                .caseNumber(request.caseNumber())
                .description(request.description())
                .securityLevel(request.securityLevel())
                .assignedTo(existing.getAssignedTo())
                .status(request.status())
                .createdAt(existing.getCreatedAt())
                .evidenceList(request.evidenceList() != null ? request.evidenceList() : existing.getEvidenceList())
                .primarySuspect(request.primarySuspect() != null ? request.primarySuspect() : existing.getPrimarySuspect())
                .readinessScore(existing.getReadinessScore()) // оставляем существующий
                .build();
        storage.cases.put(id, updated);
        caseEventPublisher.publishUpdated(updated);
        return updated;
    }

    public CaseResponse patch(Long id, PatchCaseRequest request) {
        CaseResponse existing = findById(id);

        if (request.caseNumber() != null && !request.caseNumber().equalsIgnoreCase(existing.getCaseNumber())) {
            validateCaseNumber(request.caseNumber(), id);
        }

        CaseResponse updated = CaseResponse.builder()
                .id(id)
                .title(request.title() != null ? request.title() : existing.getTitle())
                .caseNumber(request.caseNumber() != null ? request.caseNumber() : existing.getCaseNumber())
                .description(request.description() != null ? request.description() : existing.getDescription())
                .securityLevel(request.securityLevel() != null ? request.securityLevel() : existing.getSecurityLevel())
                .assignedTo(existing.getAssignedTo()) // assignedTo не меняется через patch
                .status(request.status() != null ? request.status() : existing.getStatus())
                .createdAt(existing.getCreatedAt())
                .readinessScore(existing.getReadinessScore())
                .build();
        storage.cases.put(id, updated);
        caseEventPublisher.publishUpdated(updated);
        return updated;
    }

    public void delete(Long id) {
        CaseResponse caseResponse = findById(id);
        storage.cases.remove(id);
        caseEventPublisher.publishDeleted(id, caseResponse.getTitle());
    }

    public void deleteCaseByUserId(Long userId) {
        List<Long> toDelete = storage.cases.values().stream()
                .filter(c -> c.getAssignedTo() != null && c.getAssignedTo().getId().equals(userId))
                .map(CaseResponse::getId)
                .toList();
        toDelete.forEach(storage.cases::remove);
    }

    private void validateCaseNumber(String caseNumber, Long currentCaseId) {
        storage.cases.values().stream()
                .filter(c -> c.getCaseNumber().equalsIgnoreCase(caseNumber))
                .filter(c -> !c.getId().equals(currentCaseId))
                .findAny()
                .ifPresent(c -> { throw new CaseNumberAlreadyExistsException(caseNumber); });
    }
}
