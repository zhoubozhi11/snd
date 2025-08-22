package com.example.tool;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ToolAgent {

    @Value("${volc.api-url}")
    private String apiUrl;

    @Value("${volc.api-key}")
    private String apiKey;

    @Value("${volc.model}")
    private String model;

    private final OkHttpClient client = new OkHttpClient();

    public void run(String userInput) throws IOException {
        JSONObject req = new JSONObject()
                .put("model", model)
                .put("messages", new JSONArray()
                        .put(new JSONObject()
                                .put("role", "user")
                                .put("content", userInput)))
                .put("tools", new JSONArray()
                        .put(new JSONObject()
                                .put("type", "function")
                                .put("function", new JSONObject()
                                        .put("name", "download_wps_doc")
                                        .put("description", "下载 WPS 文档并转为 HTML 总结")
                                        .put("parameters", new JSONObject()
                                                .put("type", "object")
                                                .put("properties", new JSONObject()
                                                        .put("fileUrl", new JSONObject()
                                                                .put("type", "string")
                                                                .put("description", "WPS 文档链接")))
                                                .put("required", new JSONArray().put("fileUrl"))))));
        Request request = new Request.Builder()
                .url(apiUrl)
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(RequestBody.create(req.toString(), MediaType.parse("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String resp = response.body().string();
            JSONObject body = new JSONObject(resp);

            if (body.getJSONArray("choices").getJSONObject(0).has("tool_calls")) {
                JSONObject toolCall = body.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONArray("tool_calls")
                        .getJSONObject(0);

                String fileUrl = new JSONObject(toolCall.getJSONObject("function").getString("arguments"))
                        .getString("fileUrl");

                // 转发到本地 AgentController
                OkHttpClient localClient = new OkHttpClient();
                Request localReq = new Request.Builder()
                        .url("http://localhost:8080/agent/process?fileUrl=" + fileUrl)
                        .post(RequestBody.create("", null))
                        .build();

                try (Response localResp = localClient.newCall(localReq).execute()) {
                    System.out.println("Agent 执行结果: " + localResp.body().string());
                }
            } else {
                System.out.println("大模型直接回复: " +
                        body.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content"));
            }
        }
    }
}