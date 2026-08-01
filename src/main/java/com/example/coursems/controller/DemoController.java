package com.example.coursems.controller;

import com.example.coursems.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DemoController {

    @GetMapping("/demo")
    public ResponseEntity<ApiResponse<List<String>>> demo() {
        List<String> resultList = List.of("Spring", "Boot", "Backend");
        return ResponseEntity.ok(ApiResponse.success("Thao tác thành công", resultList));
    }
}
