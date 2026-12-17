package com.ecommerce.apigateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Cách 2 (Java Global Post-Filter): Thêm Response Header X-System-Name = Api-Gateway-System
 * vào mọi phản hồi đi qua API Gateway.
 */
@Component
public class AddSystemHeaderFilter implements GlobalFilter, Ordered {

    public static final String HEADER_NAME = "X-System-Name";
    public static final String HEADER_VALUE = "Api-Gateway-System";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Đảm bảo header được gán trước khi response được commit về client
        exchange.getResponse().beforeCommit(() -> {
            exchange.getResponse().getHeaders().set(HEADER_NAME, HEADER_VALUE);
            return Mono.empty();
        });

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            if (!exchange.getResponse().isCommitted()) {
                exchange.getResponse().getHeaders().set(HEADER_NAME, HEADER_VALUE);
            }
        }));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
