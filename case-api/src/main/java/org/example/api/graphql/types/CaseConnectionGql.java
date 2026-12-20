package org.example.api.graphql.types;

import org.example.contract.dto.responses.CaseResponse;

import java.util.List;

public record CaseConnectionGql(List<CaseResponse> content,
                                PageInfoGql pageInfo,
                                int totalElements) {

}
