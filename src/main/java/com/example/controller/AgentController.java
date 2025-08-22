package com.example.controller;


import fr.opensagres.poi.xwpf.converter.xhtml.XHTMLConverter;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import com.example.service.FileService;
import com.example.service.VolcEngineService;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;

@RestController
@RequestMapping("/agent")
public class AgentController {

    private final FileService fileService;
    private final VolcEngineService volcEngineService;

    public AgentController(FileService fileService, VolcEngineService volcEngineService) {
        this.fileService = fileService;
        this.volcEngineService = volcEngineService;
    }

    @PostMapping("/process")
    public String process(@RequestParam String fileUrl) {
        try {
            File docx = fileService.downloadFile(fileUrl, "input.docx");
            File html = fileService.convertDocxToHtml(docx, "output.html");

            String htmlContent = Files.readString(html.toPath());
            return volcEngineService.callModel("请总结以下文档内容:\n" + htmlContent);
        } catch (Exception e) {
            e.printStackTrace();
            return "处理失败: " + e.getMessage();
        }
    }
}