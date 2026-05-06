package com.example.projecttracker.graphql;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import java.util.List;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class GraphQlExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected List<GraphQLError> resolveToMultipleErrors(Throwable ex, DataFetchingEnvironment environment) {
        if (ex instanceof ResponseStatusException responseStatusException) {
            GraphQLError error = GraphqlErrorBuilder.newError(environment)
                    .message(responseStatusException.getReason())
                    .errorType(ErrorType.NOT_FOUND)
                    .build();
            return List.of(error);
        }
        return null;
    }
}
