package com.ecommerce.apigateway;

import com.ecommerce.apigateway.filter.AddSystemHeaderFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "eureka.client.enabled=false")
class AddSystemHeaderFilterTests {

    @Autowired
    private AddSystemHeaderFilter addSystemHeaderFilter;

    @Autowired
    private RouteDefinitionLocator routeDefinitionLocator;

    @Test
    void postFilterAddsSystemNameHeader() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/customers/1").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        GatewayFilterChain chain = ex -> Mono.empty();
        addSystemHeaderFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getHeaders().getFirst(AddSystemHeaderFilter.HEADER_NAME))
                .isEqualTo(AddSystemHeaderFilter.HEADER_VALUE);
    }

    @Test
    void propertiesConfigHasAddResponseHeaderFilter() {
        List<RouteDefinition> routes = routeDefinitionLocator.getRouteDefinitions().collectList().block();
        assertThat(routes).isNotNull();
        assertThat(routes).anySatisfy(route -> {
            assertThat(route.getId()).isEqualTo("customer-service-route");
            assertThat(route.getFilters()).anySatisfy(filter -> {
                assertThat(filter.getName()).isEqualTo("AddResponseHeader");
                assertThat(filter.getArgs().values()).contains("X-System-Name", "Api-Gateway-System");
            });
        });
    }
}
