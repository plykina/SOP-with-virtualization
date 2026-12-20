package org.example.api.assemblers;

import org.example.contract.endpoints.UserApi;
import org.example.contract.dto.responses.UserResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UserModelAssembler implements RepresentationModelAssembler<UserResponse, EntityModel<UserResponse>> {
    @Override
    public EntityModel<UserResponse> toModel(UserResponse student) {
        return EntityModel.of(
                student,
                linkTo(methodOn(UserApi.class).getUserById(student.getId())).withSelfRel(),
                linkTo(methodOn(UserApi.class).getAllUsers(0, 20)).withRel("collection")
        );
    }
}
