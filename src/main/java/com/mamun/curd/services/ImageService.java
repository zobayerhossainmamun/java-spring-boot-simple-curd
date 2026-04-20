package com.mamun.curd.services;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class ImageService {

    @Value("${upload.dir:uploads}")
    private String uploadDir;

    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final int MAX_WIDTH = 1920;
    private static final int MAX_HEIGHT = 1080;
    private static final int THUMBNAIL_WIDTH = 400;
    private static final int THUMBNAIL_HEIGHT = 300;
    private static final float QUALITY = 0.85f;

    public String saveImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("不支持的图片格式，仅支持: JPEG, PNG, GIF, WebP");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("图片大小不能超过5MB");
        }

        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String baseDir = uploadDir + File.separator + "images" + File.separator + datePath;
        
        Path uploadPath = Paths.get(baseDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : ".jpg";
        
        String fileName = UUID.randomUUID().toString() + extension;
        String thumbnailFileName = UUID.randomUUID().toString() + "_thumb" + extension;

        Path filePath = uploadPath.resolve(fileName);
        Path thumbnailPath = uploadPath.resolve(thumbnailFileName);

        Thumbnails.of(file.getInputStream())
                .size(MAX_WIDTH, MAX_HEIGHT)
                .outputQuality(QUALITY)
                .toFile(filePath.toFile());

        Thumbnails.of(filePath.toFile())
                .size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT)
                .outputQuality(QUALITY)
                .toFile(thumbnailPath.toFile());

        return "/uploads/images/" + datePath + "/" + fileName;
    }

    public void deleteImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return;
        }

        try {
            String relativePath = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
            Path filePath = Paths.get(relativePath);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }

            String thumbnailPath = getThumbnailPath(imagePath);
            if (thumbnailPath != null) {
                Path thumbPath = Paths.get(thumbnailPath.startsWith("/") ? thumbnailPath.substring(1) : thumbnailPath);
                if (Files.exists(thumbPath)) {
                    Files.delete(thumbPath);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getThumbnailPath(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return null;
        }

        int lastDotIndex = imagePath.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return imagePath + "_thumb";
        }

        String extension = imagePath.substring(lastDotIndex);
        String baseName = imagePath.substring(0, lastDotIndex);
        return baseName + "_thumb" + extension;
    }
}
