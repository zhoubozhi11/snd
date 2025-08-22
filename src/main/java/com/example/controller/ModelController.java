package com.example.controller;

import com.example.service.VolcEngineService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/model")
public class ModelController {

    private final VolcEngineService volcEngineService;

    public ModelController(VolcEngineService volcEngineService) {
        this.volcEngineService = volcEngineService;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String question) {
        try {
            return volcEngineService.callModel(question);
        } catch (Exception e) {
            e.printStackTrace();
            return "调用失败: " + e.getMessage();
        }
    }
}