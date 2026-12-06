package com.mazen.gateway.web;

import com.mazen.gateway.application.ModelAdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ModelAdminController {

    private final ModelAdminService service;

    public ModelAdminController(ModelAdminService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/models")
    public List<ModelInfo> listModels() {
        return service.listModels().stream().map(ModelInfo::from).toList();
    }

    @PostMapping("/api/v1/admin/models/{name}/status")
    public ModelInfo setStatus(@PathVariable String name, @Valid @RequestBody StatusRequest request) {
        return ModelInfo.from(service.setStatus(name, request.up()));
    }
}
