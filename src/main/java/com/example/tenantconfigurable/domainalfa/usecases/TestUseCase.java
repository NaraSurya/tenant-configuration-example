package com.example.tenantconfigurable.domainalfa.usecases;

import com.example.tenantconfigurable.commons.JsonExtractorService;
import com.example.tenantconfigurable.commons.LifeCycleRunnerService;
import com.example.tenantconfigurable.domainalfa.controllers.TestController;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.NullNode;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TestUseCase {

    private final String event = "TestUseCase";
    private final JsonExtractorService jsonExtractorService;
    private final LifeCycleRunnerService lifeCycleRunnerService;

    private String tenantConfigJson = """
            {
              "beforeExecute" : [
                {
                    "service":"prefixService",
                    "event":["TestUseCase"],
                    "config":{
                        "data": "requestBody/message",
                        "prefix":"AddPrefixBySystem-"
                    }
                }
              ],
              "afterExecute" : [
                {
                    "service":"postFixService",
                    "event":["TestUseCase"],
                    "config":{
                        "data": "requestBody/message",
                        "postfix":"-AddPostFixBySystem"
                    }
                }
              ]
            }
            """;

    public TestController.RequestData execute(TestController.RequestData data){
        ObjectMapper mapper = new ObjectMapper();
        JsonNode tenantConfiguration = mapper.readTree(tenantConfigJson);
        System.out.println(tenantConfiguration);
        JsonNode context = mapper.createObjectNode();
        jsonExtractorService.store(context , data , "requestBody");
        System.out.println(context);

        List<JsonNode> beforeExecute = jsonExtractorService.extractArray(
                tenantConfiguration ,
                "beforeExecute"
        );
        lifeCycleRunnerService.execute(
                context,
                beforeExecute,
                event
        );

        // main execute here

        List<JsonNode> afterExecute = jsonExtractorService.extractArray(
                tenantConfiguration ,
                "afterExecute"
        );
        lifeCycleRunnerService.execute(
                context,
                afterExecute,
                event
        );

        return jsonExtractorService.extract(
                context ,
                "requestBody",
                TestController.RequestData.class
                );
    }
}
