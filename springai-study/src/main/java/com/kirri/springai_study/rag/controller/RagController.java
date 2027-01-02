package com.kirri.springai_study.rag.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/labs/rag")
public class RagController {
    private static final String POLICY = """
            [환불 정책]
            상품을 받은 날부터 7일 이내에 환불을 신청할 수 있습니다.
            환불은 주문 상세 화면에서 신청합니다.

            [배송 정책]
            결제가 완료되면 영업일 기준 2~3일 안에 상품이 도착합니다.

            [교환 정책]
            상품에 하자가 있으면 수령 후 14일 이내에 교환을 신청할 수 있습니다.
            """;

    private final VectorStore vectorStore;
    private final ChatClient ragChatClient;

    public RagController(VectorStore vectorStore, @Qualifier("ragChatClient") ChatClient ragChatClient) {
        this.vectorStore = vectorStore;
        this.ragChatClient = ragChatClient;
    }

    @PostMapping("/documents")
    public IndexedDocuments indexDocuments() {
        String[] paragraphs = POLICY.strip().split("\\R\\s*\\R");
        List<Document> documents = new ArrayList<>();

        for(int i = 0; i < paragraphs.length; i++) {
            String key = "lab8-policy:" + (i + 1);
            String id = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString();

            documents.add(Document.builder()
                    .id(id)
                    .text(paragraphs[i].strip())
                    .metadata("source", "lab8-policy")
                    .build());
        }

        vectorStore.add(documents);
        log.info("RAG indexing completed. documnet size={}", documents.size());

        return new IndexedDocuments(documents.size());
    }

    @GetMapping("/ask")
    public Answer ask(@RequestParam("q") String question) {
        log.info("RAG question={}", question);

        String answer = ragChatClient.prompt()
                .user(question)
                .call()
                .content();

        log.info("RAG answer={}", answer);
        return new Answer(answer);
    }

    public record IndexedDocuments(int indexedCunks) {}

    public record Answer(String answer) {}
}
