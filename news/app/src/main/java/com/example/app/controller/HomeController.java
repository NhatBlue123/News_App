package com.example.app.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.app.article.Article;
import com.example.app.article.ArticleService;
import com.example.app.category.CategoryService;
import com.example.app.image.ImageService;
import com.example.app.user.UserService;

@Controller
public class HomeController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final ImageService imageService;
    private final UserService userService;


    public HomeController(ArticleService articleService, CategoryService categoryService, ImageService imageService, UserService userService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
        this.imageService = imageService;
        this.userService = userService;
    }

     @GetMapping("/")
    public String home(@RequestParam(value = "page", defaultValue = "0") int page,
                       @RequestParam(value = "size", defaultValue = "5") int size,
                       Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articlesPage = articleService.getAllArticles(pageable);

        articlesPage.getContent()
                .forEach(a -> a.setThumbnail(imageService.getFileNamesByArticle(a.getId())));

        model.addAttribute("articles", articlesPage.getContent());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articlesPage.getTotalPages());
        model.addAttribute("articleNumber", articleService.countArticles());
        model.addAttribute("size", size);

        return "frontend/home";
    }
    
    @GetMapping("/category/{slug}")
    public String articlesByCategory(@RequestParam(value = "page", defaultValue = "0") int page,
                       @RequestParam(value = "size", defaultValue = "5") int size,@PathVariable String slug, Model model ) {
        Pageable pageable = PageRequest.of(page, size);

         long articleNumber = articleService.countArticlesByCategory(categoryService.getCategoryBySlugForCount(slug));

        Page<Article> articlesPage = articleService.getArticlesByCategoryPage(slug, pageable);
        articlesPage.getContent()
                .forEach(a -> a.setThumbnail(imageService.getFileNamesByArticle(a.getId())));
        
        model.addAttribute("articles", articlesPage.getContent());
        model.addAttribute("categories", categoryService.getAllCategories());
         model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articlesPage.getTotalPages());
        model.addAttribute("articleNumber", articleNumber);
        model.addAttribute("size", size);
        return "frontend/home";
    }

      @GetMapping("/article/search")
    public String search(@RequestParam("q") String q,
                         @RequestParam(value = "page", defaultValue = "0") int page,
                         @RequestParam(value = "size", defaultValue = "5") int size,
                         Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articlesPage = articleService.search(q, pageable);

        articlesPage.getContent()
                .forEach(a -> a.setThumbnail(imageService.getFileNamesByArticle(a.getId())));

        model.addAttribute("articles", articlesPage.getContent());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("param", q);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articlesPage.getTotalPages());
        model.addAttribute("size", size);

        return "frontend/home";
    }



    @GetMapping("/article/{id}")
    public String getArticalId(@PathVariable String id, Model model) {
        Article article = articleService.getArticleById(id).orElse(null);
        if (article == null) {
        return "redirect:/";
    }
        System.out.println("Called getArticalId with id: " + id);
        model.addAttribute("article", articleService.getArticleById(id).orElse(null));
        System.out.println(articleService.getArticleById(id).orElse(null));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("related", articleService.getLatestArticlesByCategory(article.getCategory().getId(), id, 5));
        model.addAttribute("images", imageService.getImagesByArticle(id));

        return "frontend/detail"; 
    }

  

//    @GetMapping("/search")
//    public String search(@RequestParam(value = "q", required = false) String q,
//                      @RequestParam(value = "page", defaultValue = "0") int page,
//                      @RequestParam(value = "size", defaultValue = "10") int size,
//                      Model model) {
//     var result = searchService.search(q, page, size, null);

//     model.addAttribute("articles", result.getContent());
//     model.addAttribute("categories", categoryService.getAllCategories());
//     model.addAttribute("param", Map.of("q", q));
//     model.addAttribute("currentPage", page);
//     model.addAttribute("totalPages", result.getTotalPages());

//     return "frontend/home";
// }
    

    
}


