package com.sboh.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public String ask(String question) {
        log.info("Portfolio 질의 시작: {}", question);

        List<Document> context = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(4)
                        .build()
        );

        if (context.isEmpty()) {
            log.info("관련 컨텍스트 없음: {}", question);
            return "관련 정보를 찾을 수 없습니다.";
        }

        log.debug("검색된 청크 수: {}", context.size());

        String contextText = IntStream.range(0, context.size())
                .mapToObj(i -> "[" + (i + 1) + "] " + context.get(i).getText())
                .collect(Collectors.joining("\n\n"));

        String sourceInfo = IntStream.range(0, context.size())
                .mapToObj(i -> "[" + (i + 1) + "] " +
                        context.get(i).getMetadata().getOrDefault("source", "unknown"))
                .collect(Collectors.joining("\n"));

        String answer = chatClient.prompt()
                .system("""
                        당신은 오색빛의 포트폴리오 어시스턴트입니다.
                        아래 컨텍스트를 바탕으로 질문에 답하세요.
                        컨텍스트에 없는 내용은 모른다고 하세요.
                        질문이 의미없거나 너무 짧거나 관련없는 내용이면 "관련된 질문을 입력해주세요." 라고만 답하세요.
                        
                        [컨텍스트]
                        """ + contextText)
                .user(question)
                .call()
                .content();

        log.info("Portfolio 질의 완료");
        return answer + "\n\n참고 문서:\n" + sourceInfo;
    }
}