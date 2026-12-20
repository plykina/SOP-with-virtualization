package org.example.api.graphql.fetcher;

import org.example.api.graphql.types.CreateUserInputGql;
import org.example.api.graphql.types.PageInfoGql;
import org.example.api.graphql.types.UpdateUserInputGql;
import org.example.api.graphql.types.UserConnectionGql;
import org.example.api.service.UserService;
import org.example.contract.common.pagination.PagedResponse;
import org.example.contract.dto.requests.UserRequest;
import org.example.contract.dto.responses.UserResponse;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class UserDataFetcher {

    private final UserService userService;

    public UserDataFetcher(UserService userService) {
        this.userService = userService;
    }

    @QueryMapping
    public UserResponse user(@Argument String id) {
        return userService.findById(Long.parseLong(id));
    }

    @QueryMapping
    public UserConnectionGql users(@Argument Integer page, @Argument Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        PagedResponse<UserResponse> paged = userService.findAll(pageNum, pageSize);
        return new UserConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements()
        );
    }

    @MutationMapping
    public UserResponse createUser(@Argument CreateUserInputGql input) {
        UserRequest request = new UserRequest(
                input.firstName(), input.lastName(), input.email(),
                input.position(), input.birthDate()
        );
        return userService.create(request);
    }

    @MutationMapping
    public UserResponse updateUser(@Argument String id, @Argument UpdateUserInputGql input) {
        UserRequest request = new UserRequest(
                input.firstName(), input.lastName(), input.email(),
                input.position(), input.birthDate()
        );
        return userService.update(Long.parseLong(id), request);
    }

    @MutationMapping
    public boolean deleteUser(@Argument String id) {
        userService.delete(Long.parseLong(id));
        return true;
    }
}