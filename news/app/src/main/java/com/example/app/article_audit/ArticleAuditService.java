package com.example.app.article_audit;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ArticleAuditService {

    private final ArticleAuditRepository articleAuditRepository;

    public ArticleAuditService(ArticleAuditRepository articleAuditRepository) {
        this.articleAuditRepository = articleAuditRepository;
    }

    public ArticleAudit logAction(ArticleAudit audit) {
        return articleAuditRepository.save(audit);
    }

    public List<ArticleAudit> getLogsByArticle(String articleId) {
        return articleAuditRepository.findByArticleId(articleId);
    }
}