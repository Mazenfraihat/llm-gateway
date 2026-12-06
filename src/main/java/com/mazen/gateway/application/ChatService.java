package com.mazen.gateway.application;

import com.mazen.gateway.domain.chain.RequestHandler;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;
import com.mazen.gateway.domain.model.Mode;
import com.mazen.gateway.domain.usage.UsageEvent;
import com.mazen.gateway.domain.usage.UsagePublisher;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final RequestHandler chain;
    private final UsagePublisher publisher;

    public ChatService(RequestHandler chain, UsagePublisher publisher) {
        this.chain = chain;
        this.publisher = publisher;
    }

    public ChatResult chat(String apiKey, String prompt, Mode mode) {
        GatewayRequest request = GatewayRequest.builder()
                .apiKey(apiKey)
                .prompt(prompt)
                .mode(mode)
                .build();
        ChatResult result = chain.handle(request);
        publisher.publish(new UsageEvent(apiKey, result));
        return result;
    }
}
