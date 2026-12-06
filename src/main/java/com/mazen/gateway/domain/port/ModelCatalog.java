package com.mazen.gateway.domain.port;

import com.mazen.gateway.domain.model.LlmModel;

import java.util.List;

public interface ModelCatalog {

    List<LlmModel> all();
}
