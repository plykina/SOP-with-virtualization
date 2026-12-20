package org.example.api.controllers;

import org.example.api.service.CaseService;
import org.example.contract.dto.responses.CaseResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simple/cases")
public class SimpleCaseController {
    private final CaseService caseService;
    public SimpleCaseController(CaseService caseService) { this.caseService = caseService; }
    @GetMapping("/{id}")
    public CaseResponse getCaseById(@PathVariable Long id) {
        return caseService.findById(id);
    }
}
