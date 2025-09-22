package com.example.app.image;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageService {

    private final ImageRepository imageRepository;
     private final Path root = Paths.get("uploads/images");

    public ImageService(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;
    }

    //  public String getFileNamesByArticle(String articleId) {
    //     return imageRepository.findByArticleId(articleId)
    //             .stream()
    //             .map(Image::getFilename)
    //             .filter(f -> f != null && !f.isBlank()) // bỏ null và chuỗi rỗng
    //             .findFirst()
    //             .orElse("default.jpg");
    //   }

    public List<Image> getImagesByArticle(String articleId) {
        return imageRepository.findByArticleId(articleId)
                .stream()
                .filter(img -> img.getFilename() != null && !img.getFilename().isBlank()) // bỏ filename rỗng
                .collect(Collectors.toList())
            ;
    }

   public Image saveImage(MultipartFile file, String articleId, String alt) throws IOException {
        // Tạo id cho ảnh
        String fileId = UUID.randomUUID().toString();



        String filename = fileId + "_" + file.getOriginalFilename();

        Path destination = root.resolve(filename);

        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        Image image = new Image();
        image.setId(fileId);
        image.setArticleId(articleId);
        image.setFilename(filename);
        image.setAlt(alt);

        image.setUrl("/uploads/images/" + filename);

        // Lưu DB
        return imageRepository.save(image);
    }

    public Image save(Image image) {
        return imageRepository.save(image);
    }

    public String getThumbnail(String articleId) {
        return imageRepository.findByArticleId(articleId)
                .stream()
                .map(Image::getUrl)
                .findFirst()
                .orElse("default"); // fallback ảnh mặc định
    }
    public String getFileNamesByArticle(String articleId) {
        return imageRepository.findByArticleId(articleId)
                .stream()
                .map(Image::getFilename)
                .filter(f -> f != null && !f.isBlank()) // bỏ null và chuỗi rỗng
                .findFirst()
                .orElse("default");
      }
   
    public List<String> getFileNamesByArticleTest(String articleId) {
        return imageRepository.findByArticleId(articleId)
                .stream()
                .map(Image::getFilename)
                .filter(f -> f != null && !f.isBlank()) // bỏ filename rỗng
                .collect(Collectors.toList());
    }

    public Optional<Image> getImageById(String id) {
        return imageRepository.findById(id);
    }

    public void deleteImage(String id) {
        imageRepository.deleteById(id);
    }
    public void deleteImagesByArticle(String articleId) {
    List<Image> images = imageRepository.findByArticleId(articleId);

    for (Image img : images) {
        if (img.getFilename() != null && !img.getFilename().isBlank()) {
            try {
                // root = uploads/images
                Path filePath = root.resolve(img.getFilename());
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    imageRepository.deleteAll(images);
}
}