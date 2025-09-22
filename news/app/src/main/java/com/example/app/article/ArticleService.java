package com.example.app.article;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.app.category.Category;
import com.example.app.category.CategoryRepository;
import com.example.app.image.Image;
import com.example.app.image.ImageRepository;
import com.example.app.user.User;


@Service
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final ImageRepository imageRepository;



    public ArticleService(ArticleRepository articleRepository,CategoryRepository categoryRepository, ImageRepository imageRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
        this.imageRepository = imageRepository;
    }

    // lấy số lượng tất cả bài viếi
    public long countArticles() {
        return articleRepository.count();
    }

    // lấy số lượng bài viết theo chuyên mục
    public long countArticlesByCategory(Category category) {
        return articleRepository.countByCategory(category);
    }


    public Page<Article> getAllArticles(Pageable pageable) {
        return articleRepository.findAllByOrderByPublishedAtDesc(pageable);
    }

    public Page<Article> search(String keyword, Pageable pageable) {
        return articleRepository.searchArticles(keyword, pageable);
    }

    public Optional<Article> getArticleById(String id) {
        return articleRepository.findById(id);
    }
    // New method to get published articles
    public List<Article> getPublishedArticles() {
        return articleRepository.findByStatus(Article.Status.published);
    }
    public Article getArticleByIdForEdit(String id) {
    return articleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));
}
    
   public List<Article> getArticlesByCategory(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên mục: " + slug));
        return articleRepository.findByCategory(category);
    }

    // lấy 1 số bài viết 

    public Page<Article> getArticlesByCategoryPage(String slug, Pageable pageable) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên mục: " + slug));
        return articleRepository.findByCategory(category, pageable);
    }
    
    // lấy bài viết liên quan
    public List<Article> getRelatedArticles(Long categoryId, String excludeArticleId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên mục với ID: " + categoryId));
        return articleRepository.findByCategory(category).stream()
                .filter(article -> !article.getId().equals(excludeArticleId))
                .toList();
    }
    // lấy 5 bài viết liên quan mới nhất
    public List<Article> getLatestArticlesByCategory(Long categoryId, String excludeArticleId, int limit) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên mục với ID: " + categoryId));
        return articleRepository.findByCategory(category).stream()
                .filter(article -> !article.getId().equals(excludeArticleId))
                .sorted((a1, a2) -> a2.getPublishedAt().compareTo(a1.getPublishedAt())) // Sắp xếp theo thời gian xuất bản giảm dần
                .limit(limit)
                .toList();
    } 
    // lấy bài viết theo tác giả
    public Page<Article> getArticlesByAuthor(User user, int page, int size) {
         Pageable pageable = Pageable.ofSize(size).withPage(page);
         Page<Article> articlePage = articleRepository.findByAuthor(user, pageable);
         return articlePage;
    }
    
    // 
    public Article createArticle(Article article) {
        Article saved = articleRepository.save(article);
     //   publisher.publishEvent(new ArticleSavedEvent(saved));
        return saved;
    }
    public Article updateArticle(String id, Article updatedArticle) {
    Article existingArticle = articleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));

    existingArticle.setTitle(updatedArticle.getTitle());
    existingArticle.setShortDesc(updatedArticle.getShortDesc());
    existingArticle.setContent(updatedArticle.getContent());
    existingArticle.setCategory(updatedArticle.getCategory());
    existingArticle.setStatus(updatedArticle.getStatus());
    existingArticle.setPublishedAt(updatedArticle.getPublishedAt());

     Article saved = articleRepository.save(existingArticle);
    //publisher.publishEvent(new ArticleSavedEvent(saved));
    return saved;
}

    public boolean deleteArticle(String id) {
        if (articleRepository.existsById(id)) {
            List<Image> images = imageRepository.findByArticleId(id);
            imageRepository.deleteAll(images);

            articleRepository.deleteById(id);
          // publisher.publishEvent(new ArticleDeletedEvent(id));
            return true;
        }
        return false;
    }
}