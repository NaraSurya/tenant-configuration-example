package com.example.tenantconfigurable.commons;

import io.burt.jmespath.Expression;
import io.burt.jmespath.JmesPath;
import io.burt.jmespath.jackson.JacksonRuntime;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.List;

@Service
public class JsonExtractorService {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public <T> T extract(JsonNode context , String query , Class<T> targetClass){
        if (context == null || query == null) {
            return null;
        }

        // Format path if leading slash was omitted
        String path = query.startsWith("/") ? query : "/" + query.replace('.', '/');

        // Extract sub-node using Jackson's built-in pointer path
        JsonNode resultNode = context.at(path);

        if (resultNode.isMissingNode() || resultNode.isNull()) {
            return null;
        }

        // If target requested is JsonNode, return as is
        if (JsonNode.class.isAssignableFrom(targetClass)) {
            return (T) resultNode;
        }

        // Convert the extracted JsonNode directly to target Class (POJO, Record, String, etc.)
        return (T) objectMapper.convertValue(resultNode, targetClass);
    }

    public void store(JsonNode context , Object data , String path){
            if (context == null || path == null || path.isBlank()) {
                return;
            }

            // Must be a mutable ObjectNode to set fields
            if (!(context instanceof ObjectNode root)) {
                throw new IllegalArgumentException("The context JsonNode must be a mutable ObjectNode.");
            }

            // Normalize path: clean leading/trailing slashes and split by dot or slash
            String cleanPath = path.startsWith("/") ? path.substring(1) : path;
            String[] keys = cleanPath.split("[./]");

            ObjectNode current = root;

            // Traverse / create parent nodes
            for (int i = 0; i < keys.length - 1; i++) {
                String key = keys[i];

                // Reuse existing ObjectNode or create a new nested ObjectNode
                if (current.has(key) && current.get(key).isObject()) {
                    current = (ObjectNode) current.get(key);
                } else {
                    current = current.putObject(key);
                }
            }

            String finalKey = keys[keys.length - 1];

            // Convert data payload to JsonNode and put into the destination node
            if (data == null) {
                current.putNull(finalKey);
            } else if (data instanceof JsonNode valueNode) {
                current.set(finalKey, valueNode);
            } else {
                current.set(finalKey, objectMapper.valueToTree(data));
            }
    }

    public List<JsonNode> extractArray(JsonNode context , String propertyName){
        List<JsonNode> result = new ArrayList<>();
        JsonNode arrayNode = context.findValue(propertyName);
        if (arrayNode != null && arrayNode.isArray()) {
            arrayNode.forEach(result::add);
        }

        return result;
    }
}
