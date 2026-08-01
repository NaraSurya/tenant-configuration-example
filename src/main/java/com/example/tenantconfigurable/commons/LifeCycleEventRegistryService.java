package com.example.tenantconfigurable.commons;

import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
public class LifeCycleEventRegistryService {

    private final HashMap<String , ILifeCycleEventService> services = new HashMap<>();

    public void register(String key , ILifeCycleEventService service){
        services.put(key , service);
    }

    public ILifeCycleEventService getServices(String key){
        return services.get(key);
    }
}
