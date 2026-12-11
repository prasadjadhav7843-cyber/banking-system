
package com.banking.apigateway.config;

import org.springframework.http.HttpMethod;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthenticatedUserGlobalFilter
        implements GlobalFilter, Ordered {

    private static final String HEADER =
            "X-Authenticated-User";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        // Remove any header supplied by the client
        ServerHttpRequest sanitizedRequest =
                exchange.getRequest()
                        .mutate()
                        .headers(headers -> headers.remove(HEADER))
                        .build();

        ServerWebExchange sanitizedExchange =
                exchange.mutate()
                        .request(sanitizedRequest)
                        .build();

        String path = sanitizedExchange
                .getRequest()
                .getURI()
                .getPath();

        // Allow CORS preflight requests without authentication
        if (sanitizedExchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(sanitizedExchange);
        }

        // Apply identity forwarding to account APIs
        if (!(path.equals("/api/v1/accounts")
                || path.startsWith("/api/v1/accounts/")
                || path.equals("/api/v1/transactions")
                || path.startsWith("/api/v1/transactions/")
                || path.equals("/api/v1/notifications")
                || path.startsWith("/api/v1/notifications/"))) {

            return chain.filter(sanitizedExchange);
        }

        // Read authenticated user from Spring Security
        Mono<ServerWebExchange> authenticatedExchange =
                sanitizedExchange.getPrincipal()
                        .ofType(Authentication.class)
                        .filter(Authentication::isAuthenticated)
                        .map(authentication -> {

                            ServerHttpRequest request =
                                    sanitizedExchange.getRequest()
                                            .mutate()
                                            .headers(headers ->
                                                    headers.set(
                                                            HEADER,
                                                            authentication.getName()
                                                    ))
                                            .build();

                            return sanitizedExchange.mutate()
                                    .request(request)
                                    .build();
                        })
                        .switchIfEmpty(Mono.error(
                                new org.springframework.web.server.ResponseStatusException(
                                        org.springframework.http.HttpStatus.UNAUTHORIZED,
                                        "Authenticated user not found"
                                )
                        ));

        return authenticatedExchange.flatMap(chain::filter);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
