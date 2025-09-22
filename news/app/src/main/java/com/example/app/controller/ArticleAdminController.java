package com.example.app.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.app.article.Article;
import com.example.app.article.ArticleService;
import com.example.app.category.Category;
import com.example.app.category.CategoryService;
import com.example.app.image.ImageService;
import com.example.app.user.User;
import com.example.app.user.UserService;

import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("/publisher/articles")
public class ArticleAdminController {
    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final ImageService imageService;
    private final UserService userService;
    public ArticleAdminController(ArticleService articleService, CategoryService categoryService, ImageService imageService, UserService userService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
        this.imageService = imageService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model, HttpSession session, @RequestParam(value = "page", defaultValue = "0") int page,
                       @RequestParam(value = "size", defaultValue = "10") int size) {
       User user = (User) session.getAttribute("user");
         if (user == null) {
             return "redirect:/login";
         }
        if (!"publisher".equals(user.getRoleString())) {
            return "redirect:/";
        }
        String username = user.getUsername();
       // Page<Article> articles = articleService.getArticlesByAuthor(userService.getCurrentUser(username));
        Page<Article> articles = articleService.getArticlesByAuthor(userService.getCurrentUser(username), page, size);
        articles.forEach(a -> a.setThumbnail(imageService.getFileNamesByArticle(a.getId())));
        model.addAttribute("articles", articles.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());
        model.addAttribute("size", size);

        model.addAttribute("categories", categoryService.getAllCategories());
        return "publisher/articles/list";
    }
    @GetMapping("/create")
    public String createForm(Model model,HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (!"publisher".equals(user.getRoleString())) {
            return "redirect:/";
        }
        Article article = new Article();
 
        model.addAttribute("article",article);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isNew", true);  // flag
        return "publisher/articles/form";
    }
    @PostMapping("/save")
    public String save(@ModelAttribute Article article, @RequestParam(value = "publishNow", required = false) String publishNow,@RequestParam("categoryId") Long categoryId,@RequestParam("images") MultipartFile[] images ,HttpSession session) {
        Category category = categoryService.getCategoryById(categoryId)
                                          .orElseThrow(() -> new RuntimeException("Category not found"));
        article.setCategory(category);
     //   article.setId(UUID.randomUUID().toString());
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        if (!"publisher".equals(user.getRoleString())) {
            return "redirect:/";
        }
        if (publishNow != null) {
        article.setStatus(Article.Status.published);
        article.setPublishedAt(LocalDateTime.now());
        } else {
            article.setStatus(Article.Status.draft);
        }
        article.setAuthor(user);
        articleService.createArticle(article);
        for (MultipartFile file : images) {
        if (!file.isEmpty()) {
            try{
             
            imageService.saveImage(file, article.getId(), article.getTitle());
            }catch(Exception e){
                e.printStackTrace();
            }
        }
    }
    return "redirect:/publisher/articles";

}


      @GetMapping("/edit/{id}")
    public String editForm(@PathVariable String id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
       if (!"publisher".equals(user.getRoleString())) {
            return "redirect:/";
        }
        model.addAttribute("article", articleService.getArticleByIdForEdit(id));
        model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("isNew", false);  // flag

        return "publisher/articles/form";
    }
    @PostMapping("/update/{id}")
public String update(@PathVariable String id,
                     @ModelAttribute Article article,
                     @RequestParam(value = "publishNow", required = false) String publishNow,
                     @RequestParam("categoryId") Long categoryId,
                     @RequestParam("images") MultipartFile[] images,
                     HttpSession session) {

    User user = (User) session.getAttribute("user");
    if (user == null) {
        return "redirect:/login";
    }
    if (!"publisher".equals(user.getRoleString())) {
        return "redirect:/";
    }

    Category category = categoryService.getCategoryById(categoryId)
            .orElseThrow(() -> new RuntimeException("Category not found"));
    article.setCategory(category);

    if (publishNow != null) {
        article.setStatus(Article.Status.published);
        article.setPublishedAt(LocalDateTime.now());
    } else {
        article.setStatus(Article.Status.draft);
    }

    article.setAuthor(user);
    articleService.updateArticle(id, article);

    for (MultipartFile file : images) {
        if (!file.isEmpty()) {
            try {
                imageService.saveImage(file, article.getId(), article.getTitle());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    return "redirect:/publisher/articles";
}


    // Xóa
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
       if (!"publisher".equals(user.getRoleString())) {
            return "redirect:/";
        }
        imageService.deleteImagesByArticle(id);
        articleService.deleteArticle(id);
        return "redirect:/publisher/articles";
    }
}

