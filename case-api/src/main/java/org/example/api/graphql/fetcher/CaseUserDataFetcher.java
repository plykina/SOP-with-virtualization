package org.example.api.graphql.fetcher;

import org.example.contract.dto.responses.CaseResponse;
import org.example.contract.dto.responses.UserResponse;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class CaseUserDataFetcher {

    @SchemaMapping(typeName = "Case", field = "assignedTo")
    public UserResponse getUser(CaseResponse caseResponse) {
        return caseResponse.getAssignedTo();
    }
}