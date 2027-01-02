package com.kirri.springai_study.toolcalling.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class ToolCallingController {
    private final ChatClient chatClient;
    private final OrderTools orderTools = new OrderTools();

    public ToolCallingController(ChatClient.Builder builder) { this.chatClient = builder.build(); }

    @GetMapping("/labs/tool-calling")
    public String ask(@RequestParam("q") String question) {
        return chatClient.prompt()
                .system("주문 상태는 조회 도구를 사용해 확인하세요. 결과의 조회 코드를 그대로 알려주세요.")
                .user(question)
                .tools(orderTools)
                .call()
                .content();
    }

    @Slf4j
    private static class OrderTools {

        @Tool(name = "lookup_order", description = "주문 번호로 배송 상태와 조회 코드를 반환합니다.")
        public String lookupOrder(@ToolParam(description = "주문 번호") String orderId) {
            String status = "A-100".equalsIgnoreCase(orderId) ? "배송 중" : "주문 없음";
            String lookupCode = UUID.randomUUID().toString().substring(0, 8);

        log.info("LOCAL lookup_order orderId={} code={}", orderId, lookupCode);
        return "주문 %s, 상태 %s, 조회 코드 %s".formatted(orderId, status, lookupCode);
        }
    }
}
