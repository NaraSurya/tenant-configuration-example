package com.example.tenantconfigurable.commons;

import com.example.tenantconfigurable.commons.services.PrefixService;
import lombok.*;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LifeCycleRunnerService {

    private final LifeCycleEventRegistryService registryService;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Configuration {
        private String service;
        private List<String> event;
        private JsonNode config;
    }


    public JsonNode execute(JsonNode context , List<JsonNode> configs , String event){
        System.out.println(configs);
        ObjectMapper mapper = new ObjectMapper();

        for(JsonNode config : configs){
            Configuration configuration = mapper.treeToValue(config , Configuration.class);
            System.out.println(configuration);
            if(!configuration.getEvent().contains(event)) continue;
            ILifeCycleEventService service = registryService.getServices(configuration.getService());
            context = service.execute(context , configuration.getConfig());
        }

        return context;
    }
}
