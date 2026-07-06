package com.example.bakeryproject.product;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public class ProductImageUtil {
    private static final String UPLOAD_DIR = "uploads/items";

    public static String saveImage(MultipartFile imageFile, String itemId) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String originalName = imageFile.getOriginalFilename() == null ? "item.jpg" : imageFile.getOriginalFilename();
            String extension = ".jpg";
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex >= 0 && dotIndex < originalName.length() - 1) {
                extension = originalName.substring(dotIndex).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9.]", "");
            }

            String safeId = (itemId == null || itemId.trim().isEmpty() ? "item" : itemId.trim())
                    .replaceAll("[^A-Za-z0-9_-]", "_");
            String fileName = safeId + "_" + System.currentTimeMillis() + extension;
            Path destination = uploadPath.resolve(fileName).normalize();

            imageFile.transferTo(destination.toFile());
            return "/uploads/items/" + fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String keepExistingWhenNoNewImage(String existingImagePath, String newImagePath) {
        if (newImagePath != null && !newImagePath.trim().isEmpty()) {
            return newImagePath;
        }
        return existingImagePath == null ? "" : existingImagePath;
    }
}
