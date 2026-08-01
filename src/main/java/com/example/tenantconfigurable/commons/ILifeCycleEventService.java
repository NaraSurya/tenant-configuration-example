package com.example.tenantconfigurable.commons;

import tools.jackson.databind.JsonNode;

public interface ILifeCycleEventService {

    JsonNode execute(JsonNode context , JsonNode config);
}
