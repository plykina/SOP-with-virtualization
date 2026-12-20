package org.example.api.graphql.types;


import org.example.contract.dto.responses.UserResponse;

import java.util.List;
public record UserConnectionGql (
        List<UserResponse> content,
        org.example.api.graphql.types.PageInfoGql pageInfo,
        int totalElements
) {}
