package com.example.taskmaster.Controller;

import com.example.taskmaster.Service.VertokService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class Verification {
    @Autowired
    private VertokService vertokService;
    @GetMapping("/verificationtoken1")
    public String verificationtoken(@RequestParam("token") String token){
        return vertokService.ver( token);


    }
}
