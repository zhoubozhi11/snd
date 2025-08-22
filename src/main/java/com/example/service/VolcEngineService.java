package com.example.service;


import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class VolcEngineService {

    @Value("${volc.api-url}")
    private String apiUrl;

    @Value("${volc.api-key}")
    private String apiKey;

    public String callModel(String userPrompt) throws Exception {
        JSONObject tool = new JSONObject();
        tool.put("name", "wps_doc_converter");
        tool.put("description", "下载并转换 WPS 在线文档为 HTML 链接");
        tool.put("parameters", new JSONObject().put("fileUrl", "string"));

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "Doubao-Seed-1.6"); // 替换为实际模型
        requestBody.put("messages", new org.json.JSONArray()
                .put(new JSONObject().put("role", "user").put("content", userPrompt)));
        requestBody.put("tools", new org.json.JSONArray().put(tool));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response =
                HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();
    }
}