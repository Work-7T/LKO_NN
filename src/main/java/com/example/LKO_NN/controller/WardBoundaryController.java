package com.example.LKO_NN.controller;


import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.LKO_NN.dto.BoundaryRequest;
import com.example.LKO_NN.service.DynamicDataService;

@RestController
@RequestMapping("/api/boundary")
public class WardBoundaryController {   // You can rename or keep same

    @Autowired
    private DynamicDataService dynamicDataService;

    @PostMapping("/save")
    public ResponseEntity<?> saveBoundary(
            @RequestParam("nagarNigam") String nagarNigam,
            @RequestBody BoundaryRequest request) {

        System.out.println("📩 Received boundary save for: " + nagarNigam);

        dynamicDataService.saveBoundary(nagarNigam, request);

        return ResponseEntity.ok(
            Map.of("success", true, "message", "Boundary saved successfully")
        );
    }


}


