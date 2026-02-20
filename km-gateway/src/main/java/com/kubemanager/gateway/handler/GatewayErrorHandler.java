package com.kubemanager.gateway.handler;

import java.time.Instant;
import java.util.Map;

import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.autoconfigure.web.reactive.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.web.reactive.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ResponseStatusException;

import com.kubemanager.common.core.constant.Headers;
import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.ErrorResponse;
import com.kubemanager.common.core.exception.CommonErrorCode;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Global error handler for the reactive gateway.
 * Renders all errors in the standard ApiResponse&lt;ErrorResponse&gt; format.
 */
@Component
@Order(-2)
@Slf4j
public class GatewayErrorHandler extends AbstractErrorWebExceptionHandler {

    public GatewayErrorHandler(ErrorAttributes errorAttributes,
                               WebProperties webProperties,
                               ApplicationContext applicationContext,
                               ServerCodecConfigurer serverCodecConfigurer) {
        super(errorAttributes, webProperties.getResources(), applicationContext);
        super.setMessageWriters(serverCodecConfigurer.getWriters());
        super.setMessageReaders(serverCodecConfigurer.getReaders());
    }

    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
    }

    private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {
        Throwable error = getError(request);
        Map<String, Object> errorAttributes = getErrorAttributes(request, false);

        HttpStatus status = determineHttpStatus(error, errorAttributes);
        CommonErrorCode errorCode = mapToErrorCode(status);

        String requestId = request.headers().firstHeader(Headers.X_REQUEST_ID);
        String path = request.path();

        log.warn("Gateway error: status={}, path={}, error={}", status.value(), path,
                error.getMessage());

        var errorResponse = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getMessage(),
                error.getMessage(),
                Instant.now(),
                requestId,
                path,
                null
        );
        var apiResponse = new ApiResponse<>(errorResponse,
                new ApiResponse.Meta(requestId, Instant.now()));

        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(apiResponse));
    }

    @SuppressWarnings("deprecation")
    private Map<String, Object> getErrorAttributes(ServerRequest request, boolean includeStackTrace) {
        return getErrorAttributes(request,
                org.springframework.boot.web.error.ErrorAttributeOptions.defaults());
    }

    private HttpStatus determineHttpStatus(Throwable error, Map<String, Object> errorAttributes) {
        if (error instanceof ResponseStatusException rse) {
            return HttpStatus.valueOf(rse.getStatusCode().value());
        }

        Object statusObj = errorAttributes.get("status");
        if (statusObj instanceof Integer statusCode) {
            try {
                return HttpStatus.valueOf(statusCode);
            } catch (IllegalArgumentException e) {
                // fall through
            }
        }

        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private CommonErrorCode mapToErrorCode(HttpStatus status) {
        return switch (status) {
            case NOT_FOUND -> CommonErrorCode.NOT_FOUND;
            case UNAUTHORIZED -> CommonErrorCode.UNAUTHORIZED;
            case FORBIDDEN -> CommonErrorCode.FORBIDDEN;
            case SERVICE_UNAVAILABLE -> CommonErrorCode.SERVICE_UNAVAILABLE;
            case GATEWAY_TIMEOUT -> CommonErrorCode.GATEWAY_TIMEOUT;
            default -> CommonErrorCode.INTERNAL_ERROR;
        };
    }
}
