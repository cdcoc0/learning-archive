package com.kirri.mcpserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@SpringBootApplication
public class OrderMcpApplication {
    public static void main(String[] args) { SpringApplication.run(OrderMcpApplication.class, args); }
}

@Component
class OrderMcpTools {
    private static final Logger log = LoggerFactory.getLogger(OrderMcpTools.class);

    @McpTool(name = "lookup_order", description = "주문 번호로 배송 상태와 조회 코드를 반환합니다.")
    public String lookupOrder(@McpToolParam(description = "주문 번호", required = true) String orderId) {
        String status = "A-100".equalsIgnoreCase(orderId) ? "배송 중" : "주문 없음";
        String lookupCode = UUID.randomUUID().toString().substring(0, 8);

        log.info("MCP lookup_order orderId={} code={}", orderId, lookupCode);
        return "주문 %s, 상태 %s, 조회 코드 %s".formatted(orderId, status, lookupCode);
    }
}