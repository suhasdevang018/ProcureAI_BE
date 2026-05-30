package com.example.ProcureAI.controllers;

import com.example.ProcureAI.DTO.RpfRequest;
import com.example.ProcureAI.models.Rpf;
import com.example.ProcureAI.services.RpfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class RpfController {
    @Autowired
    RpfService rpfService;
    @PostMapping("/rpf")
    public ResponseEntity<String> postRpf(@RequestBody RpfRequest rpfRequest){
        rpfService.serveRequest(rpfRequest);
        return new ResponseEntity<>("Email sent successfully!!", HttpStatus.CREATED);
    }

    @GetMapping("/rpf")
    public ResponseEntity<List<Rpf>> getAllRpf(){
        List<Rpf> rpfList = rpfService.getAllRpf();
        if (rpfList == null) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        return ResponseEntity.ok(rpfList);
        //return new ResponseEntity<>(rpfService.getAllRpf(),HttpStatus.OK);
    }

    @GetMapping("/rpf/{rpfId}")
    public ResponseEntity<Rpf> getRpf(@PathVariable Long rpfId){
        return new ResponseEntity<>(rpfService.getRpf(rpfId),HttpStatus.OK);
    }
}
