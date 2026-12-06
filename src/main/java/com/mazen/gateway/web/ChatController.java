package com.mazen.gateway.web;

import com.mazen.gateway.application.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    @PostMapping
    public ChatResponse chat(@RequestHeader(value = ApiHeaders.API_KEY, required = false) String apiKey,
                             @Valid @RequestBody ChatRequest request) {
        return ChatResponse.from(service.chat(apiKey, request.prompt(), request.mode()));
    }
}
