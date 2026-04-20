package com.mamun.curd.services;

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
public class VideoService {

    @Value("${upload.dir:uploads}")
    private String uploadDir;

    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "video/mp4", "video/webm", "video/ogg", "video/quicktime", "video/x-msvideo"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    public String saveVideo(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("不支持的视频格式，仅支持: MP4, WebM, OGG, MOV, AVI");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("视频大小不能超过10MB");
        }

        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String baseDir = uploadDir + File.separator + "videos" + File.separator + datePath;
        
        Path uploadPath = Paths.get(baseDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : ".mp4";
        
        String fileName = UUID.randomUUID().toString() + extension;

        Path filePath = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), filePath);

        return "/uploads/videos/" + datePath + "/" + fileName;
    }

    public void deleteVideo(String videoPath) {
        if (videoPath == null || videoPath.isEmpty()) {
            return;
        }

        try {
            String relativePath = videoPath.startsWith("/") ? videoPath.substring(1) : videoPath;
            Path filePath = Paths.get(relativePath);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
