package com.example.app.article_audit;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleAuditRepository extends JpaRepository<ArticleAudit, Long> {
    List<ArticleAudit> findByArticleId(String articleId);
}