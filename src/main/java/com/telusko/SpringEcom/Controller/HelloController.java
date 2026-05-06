package com.telusko.SpringEcom.Controller;


import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Hello APIs", description = "For health check")
public class HelloController {

    @GetMapping("/hello")
    public String greet()
    {
        return "Welcome to sourleaf." ;
    }
}
