package org.example.contract.endpoints;

import org.example.contract.dto.requests.PatchUserRequest;
import org.example.contract.dto.requests.UserRequest;
import org.example.contract.dto.responses.UserResponse;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RequestMapping(value = "/api/users", produces = APPLICATION_JSON_VALUE)
public interface UserApi {

    @GetMapping
    PagedModel<EntityModel<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );

    @GetMapping("/{id}")
    EntityModel<UserResponse> getUserById(@PathVariable Long id);

    @PostMapping(consumes = APPLICATION_JSON_VALUE)
    ResponseEntity<EntityModel<UserResponse>> createUser(@Valid @RequestBody UserRequest request);

    @PutMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE)
    EntityModel<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request
    );

    @PatchMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE)
    EntityModel<UserResponse> patchUser(
            @PathVariable Long id,
            @Valid @RequestBody PatchUserRequest studentRequest
    );

    @DeleteMapping("/{id}")
    void deleteUser(@PathVariable Long id);
}
