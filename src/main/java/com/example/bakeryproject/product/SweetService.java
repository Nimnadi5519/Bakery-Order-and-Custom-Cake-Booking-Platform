package com.example.bakeryproject.product;

import com.example.bakeryproject.common.FileUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SweetService {

    private final String FILE_PATH = "src/main/resources/data/sweets.txt";

    public void addSweet(Sweet sweet) {
        if (sweet.getSweetId() == null || sweet.getSweetId().trim().isEmpty() || "null".equalsIgnoreCase(sweet.getSweetId())) {
            sweet.setSweetId(generateSweetId());
        }
        FileUtil.saveLine(FILE_PATH, sweet.toFileString());
    }

    public List<Sweet> getAllSweets() {
        List<String> lines = FileUtil.readLines(FILE_PATH);
        List<Sweet> sweets = new ArrayList<>();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                sweets.add(Sweet.fromFileString(line));
            }
        }

        return sweets;
    }

    public Sweet findSweetById(String id) {
        if (id == null) {
            return null;
        }
        for (Sweet sweet : getAllSweets()) {
            if (sweet.getSweetId() != null && sweet.getSweetId().equalsIgnoreCase(id.trim())) {
                return sweet;
            }
        }
        return null;
    }

    public Sweet findSweetByName(String name) {
        if (name == null) {
            return null;
        }
        for (Sweet sweet : getAllSweets()) {
            if (sweet.getSweetName() != null && sweet.getSweetName().equalsIgnoreCase(name.trim())) {
                return sweet;
            }
        }
        return null;
    }

    public void updateSweet(Sweet updatedSweet) {
        List<Sweet> sweets = getAllSweets();
        List<String> updatedLines = new ArrayList<>();

        for (Sweet sweet : sweets) {
            if (sweet.getSweetId().equals(updatedSweet.getSweetId())) {
                updatedLines.add(updatedSweet.toFileString());
            } else {
                updatedLines.add(sweet.toFileString());
            }
        }

        FileUtil.overwriteFile(FILE_PATH, updatedLines);
    }

    public void deleteSweet(String id) {
        List<Sweet> sweets = getAllSweets();
        List<String> updatedLines = new ArrayList<>();

        for (Sweet sweet : sweets) {
            if (!sweet.getSweetId().equals(id)) {
                updatedLines.add(sweet.toFileString());
            }
        }

        FileUtil.overwriteFile(FILE_PATH, updatedLines);
    }

    private String generateSweetId() {
        int maxNumber = 0;
        for (Sweet sweet : getAllSweets()) {
            String id = sweet.getSweetId();
            if (id != null && id.toUpperCase().startsWith("SW")) {
                try {
                    int number = Integer.parseInt(id.substring(2));
                    if (number > maxNumber) {
                        maxNumber = number;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("SW%03d", maxNumber + 1);
    }
}
