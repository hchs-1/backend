package com.insk.insk_backend.controller;

import com.insk.insk_backend.domain.Article;
import com.insk.insk_backend.dto.ArticleDto;
import com.insk.insk_backend.repository.ArticleRepository;
import com.insk.insk_backend.service.ArticleService;
import com.insk.insk_backend.service.NewsPipelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;
    private final NewsPipelineService newsPipelineService;
    private final ArticleRepository articleRepository;

    /**
     * ✅ 분석된 뉴스 기사 목록을 조회하는 API (국내 + 글로벌 통합)
     */
    @GetMapping
    public ResponseEntity<Page<ArticleDto.Response>> getArticles(
            @RequestParam(required = false) String category,
            @PageableDefault(size = 10, sort = "publishedAt") Pageable pageable) {

        Page<ArticleDto.Response> articles = articleService.getArticles(category, pageable);
        return ResponseEntity.ok(articles);
    }

    /**
     * ✅ 수동으로 뉴스 파이프라인을 실행하는 API (테스트용)
     */
    @PostMapping("/run-pipeline")
    public ResponseEntity<String> runPipeline() {
        newsPipelineService.runPipeline();
        return ResponseEntity.ok("뉴스 파이프라인 실행을 시작합니다.");
    }

    /**
     * ✅ 특정 뉴스 상세 조회 API
     */
    @GetMapping("/{articleId}")
    public ResponseEntity<ArticleDto.DetailResponse> getArticleById(@PathVariable Long articleId) {
        ArticleDto.DetailResponse article = articleService.getArticleById(articleId);
        return ResponseEntity.ok(article);
    }

    /**
     * ✅ [신규 추가]
     * 다국적(Global) 뉴스 기사 목록 조회 API
     * /api/v1/articles/global
     */
    @GetMapping("/global")
    public ResponseEntity<List<ArticleDto.Response>> getGlobalArticles() {

        // 1️⃣ GoogleNews 출처 기사만 조회
        List<Article> globalArticles = articleRepository.findBySource("GoogleNews");

        // 2️⃣ DTO로 변환 (간단히 제목, 링크, 날짜 중심)
        List<ArticleDto.Response> response = globalArticles.stream()
                .map(article -> new ArticleDto.Response(
                        article.getArticleId(),
                        article.getTitle(),
                        article.getOriginalUrl(),
                        article.getSource(),
                        article.getCountry(),
                        article.getLanguage(),
                        article.getPublishedAt()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}