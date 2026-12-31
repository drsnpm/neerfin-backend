package com.neerfin.backend.admin.test;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminSecurityTestController {

    @GetMapping("/test")
    public Map<String, String> test() {

        return Map.of(
                "success", "true",
                "message", "Admin authentication successful."
        );
    }
}