package com.example.app.article;

import com.example.app.category.Category;
import com.example.app.user.User;

public class ArticleMapper {

    public static Article toEntity(ArticleDTO dto, Category category, User author) {
        Article article = new Article();
        if (dto.getId() != null) {
            article.setDeleted(dto.getDeleted());
        }
        article.setCategory(category);
        article.setAuthor(author);
        article.setTitle(dto.getTitle());
        article.setShortDesc(dto.getShortDesc());
        article.setContent(dto.getContent());
        article.setStatus(dto.getStatus());
        article.setPublishedAt(dto.getPublishedAt());
        return article;
    }

    public static ArticleDTO toDTO(Article article) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(article.getId());
        dto.setCategoryId(article.getCategory().getId());
        dto.setAuthorId(article.getAuthor().getId());
        dto.setTitle(article.getTitle());
        dto.setShortDesc(article.getShortDesc());
        dto.setContent(article.getContent());
        dto.setStatus(article.getStatus());
        dto.setPublishedAt(article.getPublishedAt());
        dto.setDeleted(article.getDeleted());
        return dto;
    }
}
