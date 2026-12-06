package com.mazen.gateway.web;

import com.mazen.gateway.application.UsageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usage")
public class UsageController {

    private final UsageService service;

    public UsageController(UsageService service) {
        this.service = service;
    }

    @GetMapping
    public UsageResponse usage(@RequestHeader(value = ApiHeaders.API_KEY, required = false) String apiKey) {
        return UsageResponse.from(service.usageFor(apiKey));
    }
}
