package org.example.api.assemblers;

import org.example.api.controllers.CaseController;
import org.example.api.controllers.UserController;
import org.example.contract.dto.responses.CaseResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CaseModelAssembler implements RepresentationModelAssembler<CaseResponse, EntityModel<CaseResponse>> {

    @Override
    public EntityModel<CaseResponse> toModel(CaseResponse caseResponse) {
        EntityModel<CaseResponse> model = EntityModel.of(caseResponse,
                linkTo(methodOn(CaseController.class).getCaseById(caseResponse.getId())).withSelfRel(),
                linkTo(methodOn(CaseController.class).getAllCases( 0, 20)).withRel("collection")
        );
        if (caseResponse.getAssignedTo() != null) {
            Link link = linkTo(methodOn(UserController.class)
                    .getUserById(caseResponse.getAssignedTo().getId()))
                    .withRel("assignedTo");
            model.add(link);
        }
        return model;
    }
}
