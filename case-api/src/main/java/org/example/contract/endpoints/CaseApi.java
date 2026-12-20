package org.example.contract.endpoints;

import org.example.contract.dto.AccessRequestDto;
import org.example.contract.dto.requests.CaseRequest;
import org.example.contract.dto.requests.PatchCaseRequest;
import org.example.contract.dto.responses.CaseResponse;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RequestMapping(value = "/api/cases", produces = APPLICATION_JSON_VALUE)
public interface CaseApi {

    @GetMapping
    PagedModel<EntityModel<CaseResponse>> getAllCases(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );

    @GetMapping("/{id}")
    EntityModel<CaseResponse> getCaseById(@PathVariable Long id);

    @PostMapping(consumes = APPLICATION_JSON_VALUE)
    ResponseEntity<EntityModel<CaseResponse>> createCase(
            @Valid @RequestBody CaseRequest request
    );

    @PutMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE)
    EntityModel<CaseResponse> updateCase(
            @PathVariable Long id,
            @Valid @RequestBody CaseRequest request
    );

    @PatchMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE)
    EntityModel<CaseResponse> patchCase(
            @PathVariable Long id,
            @Valid @RequestBody PatchCaseRequest request
    );

    @DeleteMapping("/{id}")
    void deleteCase(@PathVariable Long id);

    @PostMapping(value = "/access", consumes = APPLICATION_JSON_VALUE)
    ResponseEntity<?> requestAccess(@RequestBody AccessRequestDto request);
}
