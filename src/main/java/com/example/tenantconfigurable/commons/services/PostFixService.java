package com.example.tenantconfigurable.commons.services;

import com.example.tenantconfigurable.commons.ILifeCycleEventService;
import com.example.tenantconfigurable.commons.JsonExtractorService;
import com.example.tenantconfigurable.commons.LifeCycleEventRegistryService;
import jakarta.annotation.PostConstruct;
import lombok.*;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PostFixService implements ILifeCycleEventService {

    private final JsonExtractorService jsonExtractorService;
    private final LifeCycleEventRegistryService registryService;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Configuration {
        private String data;
        private String postfix;
    }

    @PostConstruct
    public void init(){
        registryService.register("postFixService" , this);
    }


    @Override
    public JsonNode execute(JsonNode context, JsonNode config) {
        ObjectMapper mapper = new ObjectMapper();
        Configuration configuration = mapper.treeToValue(config , Configuration.class);

        String message = jsonExtractorService.extract(
                context,
                configuration.getData(),
                String.class
                );

        message = message + configuration.getPostfix();

        jsonExtractorService.store(
                context,
                message,
                configuration.data
        );

        return context;
    }
}
