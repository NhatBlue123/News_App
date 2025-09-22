package com.example.app.article;


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.app.category.Category;
import com.example.app.user.User;

public interface ArticleRepository extends JpaRepository<Article, String> {
    List<Article> findByCategory(Category category);
    Page<Article> findByAuthor(User author,Pageable pageable);
    // List<Acticle> findByAuthorId(String authorId);
    List<Article> findByStatus(Article.Status status);
    Page<Article> findAllByOrderByPublishedAtDesc(Pageable pageable);
    @Query("SELECT a FROM Article a " +
       "WHERE a.title LIKE %:keyword% " +
       "OR a.shortDesc LIKE %:keyword% " +
       "ORDER BY a.publishedAt DESC")
    Page<Article> searchArticles(@Param("keyword") String keyword, Pageable pageable);
    Page<Article> findByCategory(Category category, Pageable pageable);
    // admin
    Page<Article> findAll(Pageable pageable);
    // lấy số lượng bài viết
    long count();
    // Lấy số lượng bài viết theo chuyên mục
    long countByCategory(Category category);




    
}