package org.example.api.controllers;

import org.example.api.event.AccessEventPublisher;
import org.example.api.service.CaseService;
import org.example.api.service.UserService;
import org.example.contract.common.pagination.PagedResponse;
import org.example.contract.dto.AccessRequestDto;
import org.example.contract.dto.responses.UserResponse;
import org.example.contract.endpoints.CaseApi;
import org.example.contract.dto.requests.CaseRequest;
import org.example.contract.dto.requests.PatchCaseRequest;
import org.example.api.assemblers.CaseModelAssembler;
import org.example.contract.dto.responses.CaseResponse;
import org.example.events.CaseEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
public class CaseController implements CaseApi {
    private final CaseService caseService;
    private final UserService userService;
    private final AccessEventPublisher accessEventPublisher;
    private final CaseModelAssembler caseModelAssembler;
    private final PagedResourcesAssembler<CaseResponse> pagedCourseAssembler;

    public CaseController(
            CaseService caseService, UserService userService, AccessEventPublisher accessEventPublisher, CaseModelAssembler caseModelAssembler,
            PagedResourcesAssembler<CaseResponse> pagedCourseAssembler) {
        this.caseService = caseService;
        this.userService = userService;
        this.accessEventPublisher = accessEventPublisher;
        this.caseModelAssembler = caseModelAssembler;
        this.pagedCourseAssembler = pagedCourseAssembler;
    }

    @Override
    public PagedModel<EntityModel<CaseResponse>> getAllCases(int page, int size) {
        PagedResponse<CaseResponse> paged = caseService.findAll(page, size);
        Page<CaseResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedCourseAssembler.toModel(springPage, caseModelAssembler);
    }

    @Override
    public EntityModel<CaseResponse> getCaseById(Long id) {
        return caseModelAssembler.toModel(caseService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<CaseResponse>> createCase(CaseRequest request) {
        CaseResponse created = caseService.create(request);
        EntityModel<CaseResponse> model = caseModelAssembler.toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<CaseResponse> updateCase(Long id, CaseRequest request) {
        return caseModelAssembler.toModel(caseService.update(id, request));
    }

    @Override
    public EntityModel<CaseResponse> patchCase(Long id, PatchCaseRequest request) {
        return caseModelAssembler.toModel(caseService.patch(id, request));
    }

    @Override
    public void deleteCase(Long id) {
        caseService.delete(id);
    }

    @Override
    public ResponseEntity<?> requestAccess(AccessRequestDto request) {
        CaseResponse caseResponse = caseService.findById(request.getCaseId());
        UserResponse userResponse = userService.findById(request.getUserId());
        boolean granted = accessEventPublisher.publishAccessRequested(caseResponse, userResponse);
        return ResponseEntity.ok(java.util.Map.of("caseId", caseResponse.getId(), "userId", userResponse.getId(), "granted", granted));
    }
}
