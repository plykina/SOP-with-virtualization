package org.example.api.graphql.fetcher;

import org.example.api.graphql.types.CaseConnectionGql;
import org.example.api.graphql.types.CaseFilterGql;
import org.example.api.graphql.types.CreateCaseInputGql;
import org.example.api.graphql.types.PageInfoGql;
import org.example.api.service.CaseService;
import org.example.api.graphql.types.UpdateCaseInputGql;
import org.example.contract.common.pagination.PagedResponse;
import org.example.contract.dto.requests.CaseRequest;
import org.example.contract.dto.responses.CaseResponse;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class CaseDataFetcher {

    private final CaseService caseService;

    public CaseDataFetcher(CaseService caseService) {
        this.caseService = caseService;
    }

    @QueryMapping
    public CaseResponse caseResponse(@Argument String id) {
        return caseService.findById(Long.parseLong(id));
    }

    @QueryMapping
    public CaseConnectionGql dela(@Argument CaseFilterGql filter,
                                  @Argument Integer page,
                                  @Argument Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        Long assignedToId = null;
        String caseNumber = null;
        LocalDateTime createdAt = null;
        String titleSearch = null;

        if (filter != null) {
            assignedToId = filter.userId() != null ? Long.parseLong(filter.userId()) : null;
            caseNumber = filter.caseNumber();
            createdAt = filter.createdAt();
            titleSearch = filter.titleSearch();
        }

        PagedResponse<CaseResponse> paged = caseService.findAll(pageNum, pageSize);

        return new CaseConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements()
        );
    }

    @MutationMapping
    public CaseResponse createCase(@Argument CreateCaseInputGql input) {
        CaseRequest request = new CaseRequest(
                input.title(),
                input.caseNumber(),
                input.description(),
                input.securityLevel(),
                Long.parseLong(input.assignedToId()),
                input.status(),
                input.createdAt(),
                List.of(),
                null
        );
        return caseService.create(request);
    }

    @MutationMapping
    public boolean deleteCase(@Argument String id) {
        caseService.delete(Long.parseLong(id));
        return true;
    }
}