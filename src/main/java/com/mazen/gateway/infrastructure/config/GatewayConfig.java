package com.mazen.gateway.infrastructure.config;

import com.mazen.gateway.domain.chain.ApiKeyHandler;
import com.mazen.gateway.domain.chain.BudgetHandler;
import com.mazen.gateway.domain.chain.CacheHandler;
import com.mazen.gateway.domain.chain.RateLimitHandler;
import com.mazen.gateway.domain.chain.RequestHandler;
import com.mazen.gateway.domain.chain.RoutingHandler;
import com.mazen.gateway.domain.port.AccountStore;
import com.mazen.gateway.domain.port.ModelCatalog;
import com.mazen.gateway.domain.port.ResponseCache;
import com.mazen.gateway.domain.routing.RoutingStrategyFactory;
import com.mazen.gateway.domain.usage.UsageListener;
import com.mazen.gateway.domain.usage.UsagePublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;

@Configuration
public class GatewayConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public RoutingStrategyFactory routingStrategyFactory() {
        return new RoutingStrategyFactory();
    }

    @Bean
    public UsagePublisher usagePublisher(List<UsageListener> listeners) {
        UsagePublisher publisher = new UsagePublisher();
        listeners.forEach(publisher::subscribe);
        return publisher;
    }

    @Bean
    public RequestHandler requestHandler(AccountStore accounts, Clock clock, ResponseCache cache,
                                         ModelCatalog catalog, RoutingStrategyFactory strategies) {
        RequestHandler first = new ApiKeyHandler(accounts);
        first.setNext(new RateLimitHandler(clock))
                .setNext(new BudgetHandler())
                .setNext(new CacheHandler(cache))
                .setNext(new RoutingHandler(catalog, strategies));
        return first;
    }
}
