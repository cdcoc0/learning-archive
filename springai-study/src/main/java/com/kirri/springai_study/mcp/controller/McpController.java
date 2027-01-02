package com.kirri.springai_study.mcp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class McpController {
    private final ChatClient chatClient;
    private final SyncMcpToolCallbackProvider mcpTools;

    @GetMapping("/labs/mcp")
    public String ask(@RequestParam("q") String question) {
        return chatClient.prompt()
                .system("주문 상태는 조회 도구를 사용해 확인하세요. 결과의 조회 코드를 그대로 알려주세요.")
                .user(question)
                .tools(mcpTools)
                .call()
                .content();
    }
}
