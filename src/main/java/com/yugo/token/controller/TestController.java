package com.yugo.token.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/error")
    public void testError() {
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Test error message");
    }
}
