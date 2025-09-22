package com.example.app.article;

import java.util.Random;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.app.category.Category;
import com.example.app.image.Image;
import com.example.app.image.ImageService;
import com.example.app.user.User;
import com.github.javafaker.Faker;


@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    private final ArticleService articleService;
    private final ImageService imageService;
    Faker faker = new Faker();

    public ArticleController(ArticleService articleService, ImageService imageService) {
        this.articleService = articleService;
        this.imageService = imageService;
    }

    // @GetMapping
    // public List<Article> getAll() {
    //     return articleService.getAllArticles();
    // }

    @GetMapping("/{id}")
    public ResponseEntity<Article> getById(@PathVariable String id) {
        return articleService.getArticleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Article create(@RequestBody Article article) {
        return articleService.createArticle(article);
    }

    // @PutMapping("/{id}")
    // public ResponseEntity<Article> update(@PathVariable String id, @RequestBody Article updated) {
    //     return articleService.updateArticle(id, updated)
    //             .map(ResponseEntity::ok)
    //             .orElse(ResponseEntity.notFound().build());
    // }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (articleService.deleteArticle(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/create-fake")
    public String createFake() {
        // Random string chuoi tu 1 den 5
        Random random = new Random();
        int length = random.nextInt(5) + 1; // Độ dài từ
        String lgCateId = String.valueOf(length);
        
        User user = new User();
        user.setUsername("publisher1");
        user.setRole(User.Role.publisher);
        user.setId("f7e6f8e2-08d6-405d-9f9a-4fb3788efdc1");

        Image image = new Image();
        Category category = new Category();

        Long cateId = Long.parseLong(lgCateId); 
        category.setId(cateId);
        Article article = new Article();
        image.setArticleId(article.getId());
        image.setUrl(faker.internet().image());
        image.setFilename("default.jpg");
        article.setTitle(faker.book().title());
        article.setAuthor(user);
        article.setCategory(category);
        article.setShortDesc(faker.lorem().sentence());
        article.setContent(faker.lorem().paragraphs(3).toString());
        article.setStatus(Article.Status.published);
        article.setThumbnail(image.getFilename());
        System.out.println("Thumbnail URL: " + article.getThumbnail());
        article.setPublishedAt(java.time.LocalDateTime.now());
        image.setAlt("Image for " + article.getTitle());
        articleService.createArticle(article);
        imageService.save(image);
        return "Created fake article with title: " + article.getTitle();

    }
    // tạo fake 10000 bài viết
    @PostMapping("/create-multiple-fake")
    public String createMultipleFake() {
        //đem thời gian chạy vòng lặp
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 10000; i++) {
            createFake();
        }
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        return "Created 10000 fake articles in " + duration + " milliseconds";
    }
     @PostMapping("/create-multiple-fake/{count}")
    public String createMultipleFake(@PathVariable int count) {
        //đem thời gian chạy vòng lặp
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            createFake();
        }
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        return "Created "+count+" fake articles in " + duration + " milliseconds";
    }
    
}