package com.insk.insk_backend.controller;

import com.insk.insk_backend.dto.KeywordDto;
import com.insk.insk_backend.service.KeywordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/keywords")
public class KeywordController {

    private final KeywordService keywordService;

    /**
     * ✅ [1] 키워드 생성 (수동 등록용)
     * POST /api/v1/keywords
     */
    @PostMapping
    public ResponseEntity<KeywordDto.Response> createKeyword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody KeywordDto.CreateRequest request) {
        if (userDetails == null) {
            log.warn("로그인되지 않은 사용자의 키워드 등록 시도");
            throw new IllegalStateException("로그인이 필요합니다.");
        }

        KeywordDto.Response response = keywordService.createKeyword(userDetails, request);
        return ResponseEntity.ok(response);
    }

    /**
     * ✅ [2] 모든 키워드 조회
     * GET /api/v1/keywords
     */
    @GetMapping
    public ResponseEntity<List<KeywordDto.Response>> getAllKeywords() {
        List<KeywordDto.Response> keywords = keywordService.getAllKeywords();
        return ResponseEntity.ok(keywords);
    }

    /**
     * ✅ [3] 승인된 키워드만 조회
     * GET /api/v1/keywords/approved
     */
    @GetMapping("/approved")
    public ResponseEntity<List<KeywordDto.Response>> getApprovedKeywords() {
        List<KeywordDto.Response> approvedKeywords = keywordService.getApprovedKeywords();
        return ResponseEntity.ok(approvedKeywords);
    }

    /**
     * ✅ [4] 관리자 승인 (approved = true 설정)
     * PATCH /api/v1/keywords/approve/{keywordId}
     */
    @PatchMapping("/approve/{keywordId}")
    public ResponseEntity<KeywordDto.Response> approveKeyword(@PathVariable Long keywordId) {
        KeywordDto.Response approved = keywordService.approveKeyword(keywordId);
        return ResponseEntity.ok(approved);
    }

    /**
     * ✅ [5] AI 자동 추천 키워드 생성 (기사 내용 기반)
     * POST /api/v1/keywords/auto
     * RequestBody: { "content": "기사 본문 내용" }
     */
    @PostMapping("/auto")
    public ResponseEntity<List<String>> generateKeywordsByAI(@RequestBody String content) {
        List<String> aiKeywords = keywordService.generateKeywordsByAI(content);
        return ResponseEntity.ok(aiKeywords);
    }
}
