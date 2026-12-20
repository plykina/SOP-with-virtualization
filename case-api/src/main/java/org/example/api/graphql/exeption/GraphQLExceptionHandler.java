package org.example.api.graphql.exeption;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.example.contract.common.error.CaseNumberAlreadyExistsException;
import org.example.contract.common.error.ResourceNotFoundException;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GraphQLExceptionHandler {

    @GraphQlExceptionHandler(ResourceNotFoundException.class)
    public GraphQLError handleNotFound(ResourceNotFoundException ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError()
                .errorType(ErrorType.NOT_FOUND)
                .message(ex.getMessage())
                .path(env.getExecutionStepInfo().getPath())
                .build();
    }

    @GraphQlExceptionHandler(CaseNumberAlreadyExistsException.class)
    public GraphQLError handleConflict(CaseNumberAlreadyExistsException ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError()
                .errorType(ErrorType.BAD_REQUEST)  // В ErrorType нет CONFLICT, используем BAD_REQUEST
                .message(ex.getMessage())
                .path(env.getExecutionStepInfo().getPath())
                .build();
    }

    @GraphQlExceptionHandler(Exception.class)
    public GraphQLError handleGeneric(Exception ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError()
                .errorType(ErrorType.INTERNAL_ERROR)
                .message("Внутренняя ошибка сервера")
                .path(env.getExecutionStepInfo().getPath())
                .build();
    }
}