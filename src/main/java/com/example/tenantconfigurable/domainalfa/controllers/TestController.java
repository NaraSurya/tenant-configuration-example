package com.example.tenantconfigurable.domainalfa.controllers;

import com.example.tenantconfigurable.domainalfa.usecases.TestUseCase;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {

    private final TestUseCase testUseCase;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RequestData {
        String message;
    }

    @PostMapping
    public ResponseEntity<Object> test(
            @RequestBody RequestData data
    ){
        return ResponseEntity.ok().body(testUseCase.execute(data));
    }
}
