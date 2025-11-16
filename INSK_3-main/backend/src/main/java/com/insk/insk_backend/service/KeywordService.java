package com.insk.insk_backend.service;

import com.insk.insk_backend.domain.Keyword;
import com.insk.insk_backend.domain.User;
import com.insk.insk_backend.dto.KeywordDto;
import com.insk.insk_backend.repository.KeywordRepository;
import com.insk.insk_backend.repository.UserRepository;
import com.insk.insk_backend.client.OpenAIClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeywordService {

    private final KeywordRepository keywordRepository;
    private final UserRepository userRepository;   // ✅ 추가
    private final OpenAIClient openAIClient;

    /**
     * ✅ [1] 키워드 생성 (수동 등록)
     */
    @Transactional
    public KeywordDto.Response createKeyword(UserDetails userDetails, KeywordDto.CreateRequest request) {
        // 로그인 검증
        if (userDetails == null) {
            throw new IllegalStateException("로그인이 필요합니다.");
        }

        // UserDetails에서 이메일 추출
        String email = userDetails.getUsername();

        // ✅ DB에서 User 엔티티 조회
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("해당 사용자를 찾을 수 없습니다: " + email));

        // ✅ Keyword 엔티티 생성
        Keyword keyword = Keyword.builder()
                .user(user)  // 이미 DB에 존재하는 영속 객체 사용
                .keyword(request.getKeyword())
                .approved(false)
                .build();

        // ✅ 저장
        Keyword saved = keywordRepository.save(keyword);
        log.info("키워드 생성 완료: {} (by {})", saved.getKeyword(), email);

        return new KeywordDto.Response(saved);
    }

    /**
     * ✅ [2] 모든 키워드 조회
     */
    @Transactional(readOnly = true)
    public List<KeywordDto.Response> getAllKeywords() {
        return keywordRepository.findAll().stream()
                .map(KeywordDto.Response::new)
                .toList();
    }

    /**
     * ✅ [3] 승인된 키워드 조회
     */
    @Transactional(readOnly = true)
    public List<KeywordDto.Response> getApprovedKeywords() {
        return keywordRepository.findByApprovedTrue().stream()
                .map(KeywordDto.Response::new)
                .toList();
    }

    /**
     * ✅ [4] 키워드 승인 (관리자 기능)
     */
    @Transactional
    public KeywordDto.Response approveKeyword(Long keywordId) {
        Keyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new IllegalArgumentException("해당 키워드를 찾을 수 없습니다. ID=" + keywordId));

        keyword.setApproved(true);
        Keyword updated = keywordRepository.save(keyword);

        log.info("키워드 승인 완료: {}", updated.getKeyword());
        return new KeywordDto.Response(updated);
    }

    /**
     * ✅ [5] 기사 내용 기반 AI 키워드 자동 생성
     */
    @Transactional
    public List<String> generateKeywordsByAI(String articleContent) {
        try {
            log.info("🧠 OpenAIClient를 이용해 키워드 자동 생성 중...");
            var aiResponse = openAIClient.analyzeArticle(articleContent);
            return aiResponse.getTags();
        } catch (Exception e) {
            log.error("AI 키워드 생성 실패: {}", e.getMessage());
            throw new RuntimeException("AI 키워드 생성 중 오류 발생", e);
        }
    }
}

