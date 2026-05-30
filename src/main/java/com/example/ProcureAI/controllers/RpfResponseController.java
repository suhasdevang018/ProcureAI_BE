package com.example.ProcureAI.controllers;

import com.example.ProcureAI.DTO.RpfRequest;
import com.example.ProcureAI.services.RpfResponseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class RpfResponseController {
    @Autowired
    RpfResponseService rpfResponseService;
    @GetMapping("/rpfResponse/{rpfId}")
    public ResponseEntity<String> postRpf(@PathVariable Long rpfId){

        return new ResponseEntity<>(rpfResponseService.getOrGenerateComparison(rpfId), HttpStatus.OK);
    }
}
