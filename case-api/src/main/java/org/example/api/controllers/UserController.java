package org.example.api.controllers;

import org.example.contract.common.pagination.PagedResponse;
import org.example.contract.endpoints.UserApi;
import org.example.contract.dto.requests.PatchUserRequest;
import org.example.contract.dto.requests.UserRequest;
import org.example.api.assemblers.UserModelAssembler;
import org.example.contract.dto.responses.UserResponse;
import org.example.api.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController implements UserApi {
    private final UserService userService;
    private final UserModelAssembler userModelAssembler;
    private final PagedResourcesAssembler<UserResponse> pagedUserAssembler;

    public UserController(
            UserService userService,
            UserModelAssembler userModelAssembler,
            PagedResourcesAssembler<UserResponse> pagedUserAssembler
    ) {
        this.pagedUserAssembler = pagedUserAssembler;
        this.userService = userService;
        this.userModelAssembler = userModelAssembler;
    }

    @Override
    public PagedModel<EntityModel<UserResponse>> getAllUsers(int page, int size) {
        PagedResponse<UserResponse> paged = userService.findAll(page, size);
        Page<UserResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedUserAssembler.toModel(springPage, userModelAssembler);
    }

    @Override
    public EntityModel<UserResponse> getUserById(Long id) {
        return userModelAssembler.toModel(userService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<UserResponse>> createUser(UserRequest request) {
        UserResponse created = userService.create(request);
        EntityModel<UserResponse> model = userModelAssembler.toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<UserResponse> updateUser(Long id, UserRequest request) {
        return userModelAssembler.toModel(userService.update(id, request));
    }

    @Override
    public EntityModel<UserResponse> patchUser(Long id, PatchUserRequest userRequest) {
        return userModelAssembler.toModel(userService.patch(id, userRequest));
    }

    @Override
    public void deleteUser(Long id) {
        userService.delete(id);
    }
}
