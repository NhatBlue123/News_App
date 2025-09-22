package com.example.app.article_audit;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audits")
public class ArticleAuditController {

    private final ArticleAuditService articleAuditService;

    public ArticleAuditController(ArticleAuditService articleAuditService) {
        this.articleAuditService = articleAuditService;
    }

    @GetMapping("/article/{articleId}")
    public List<ArticleAudit> getLogsByArticle(@PathVariable String articleId) {
        return articleAuditService.getLogsByArticle(articleId);
    }

    @PostMapping
    public ArticleAudit logAction(@RequestBody ArticleAudit audit) {
        return articleAuditService.logAction(audit);
    }
}