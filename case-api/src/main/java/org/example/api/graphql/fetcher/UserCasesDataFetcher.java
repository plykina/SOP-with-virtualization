package org.example.api.graphql.fetcher;

import org.example.api.graphql.types.CaseConnectionGql;
import org.example.api.graphql.types.PageInfoGql;
import org.example.api.service.CaseService;
import org.example.contract.common.pagination.PagedResponse;
import org.example.contract.dto.responses.CaseResponse;
import org.example.contract.dto.responses.UserResponse;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class UserCasesDataFetcher {

    private final CaseService caseService;

    public UserCasesDataFetcher(CaseService caseService) {
        this.caseService = caseService;
    }

    @SchemaMapping(typeName = "User", field = "dela")
    public CaseConnectionGql getDela(UserResponse user,
                                     @Argument Integer page,
                                     @Argument Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        PagedResponse<CaseResponse> paged = caseService.findAll(pageNum, pageSize);
        return new CaseConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements()
        );
    }
}