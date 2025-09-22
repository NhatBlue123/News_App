package com.example.app.image;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @GetMapping("/article/{articleId}")
    public List<Image> getImagesByArticle(@PathVariable String articleId) {
        return imageService.getImagesByArticle(articleId);
    }

    @PostMapping("/upload")
    public ResponseEntity<Image> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("articleId") String articleId,
            @RequestParam(value = "alt", required = false) String alt) throws IOException {
        Image savedImage = imageService.saveImage(file, articleId, alt);
        return ResponseEntity.ok(savedImage);
    }
    // test postman 
    // localhost:8080/api/images/filenames/1
    @GetMapping("/filenames/{articleId}")
    public List<String> getFileNamesByArticle(@PathVariable String articleId) {
        return imageService.getFileNamesByArticleTest(articleId);
    }

    @DeleteMapping("/{id}")
    public void deleteImage(@PathVariable String id) {
        imageService.deleteImage(id);
    }


}