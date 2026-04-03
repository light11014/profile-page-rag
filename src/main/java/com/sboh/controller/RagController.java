package com.sboh.controller;

import com.sboh.dto.ApiResponseDto;
import com.sboh.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RagController {

    private final RagService ragService;

    @GetMapping("/ask")
    public ResponseEntity<ApiResponseDto<String>> ask(@RequestParam String question) {
        log.info("Portfolio 질의 요청: {}", question);

        if (question.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.failure("질문이 비어있습니다."));
        }

        try {
            return ResponseEntity.ok(ApiResponseDto.success(ragService.ask(question)));
        } catch (Exception e) {
            log.error("Portfolio 질의 처리 실패: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDto.failure("처리 중 오류가 발생했습니다."));
        }
    }
}