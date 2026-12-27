package com.kirri.springai_study.rag.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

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
    private final ChatClient chatClient;

    public RagController(VectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;

        var searchRequest = SearchRequest.builder()
                .topK(2)
                .filterExpression("source == 'lab8-policy'")
                .build();

        var advisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(searchRequest)
                .build();

        this.chatClient = builder
                .defaultSystem("""
                        검색으로 제공된 정책 문단만 근거로 한국어로 답하세요.
                        답변에 근거가 된 정책 제목을 포함하세요.
                        질문에 답할 근거가 문단에 없으면
                        "제공된 자료에 해당 정보가 없습니다."라고 답하세요.
                        """)
                .defaultAdvisors(advisor)
                .build();
    }

    @PostMapping("/documents")
    public IndexedDocuments indexDocuments() {
        String[] paragraphs = POLICY.strip().split("\\R\\s*\\R");
        List<Document> documents = new ArrayList<>();

        for(int i = 0; i < paragraphs.length; i++) {
            documents.add(Document.builder()
                    .id("00000000-0000-4000-8000-000000080%03d".formatted(i + 1))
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

        String answer = chatClient.prompt()
                .user(question)
                .call()
                .content();

        log.info("RAG answer={}", answer);
        return new Answer(answer);
    }

    public record IndexedDocuments(int indexedCunks) {}

    public record Answer(String answer) {}
}
