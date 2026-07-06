package com.example.bakeryproject.product;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/sweets")
public class SweetController {

    private final SweetService sweetService;

    public SweetController(SweetService sweetService) {
        this.sweetService = sweetService;
    }

    @GetMapping("/list")
    public String showSweetList(Model model, HttpSession session) {
        model.addAttribute("sweets", sweetService.getAllSweets());
        return "product/sweet-list";
    }

    @GetMapping("/add")
    public String showAddSweetPage(Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        model.addAttribute("sweet", new Sweet());
        return "product/add-sweet";
    }

    @PostMapping("/add")
    public String addSweet(@ModelAttribute Sweet sweet,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        sweet.setImagePath(ProductImageUtil.saveImage(imageFile, sweet.getSweetId()));
        sweetService.addSweet(sweet);
        return "redirect:/sweets/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditSweetPage(@PathVariable String id, Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        model.addAttribute("sweet", sweetService.findSweetById(id));
        return "product/edit-sweet";
    }

    @PostMapping("/update")
    public String updateSweet(@ModelAttribute Sweet sweet,
                              @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                              HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        Sweet existingSweet = sweetService.findSweetById(sweet.getSweetId());
        String newImagePath = ProductImageUtil.saveImage(imageFile, sweet.getSweetId());
        sweet.setImagePath(ProductImageUtil.keepExistingWhenNoNewImage(existingSweet == null ? "" : existingSweet.getImagePath(), newImagePath));
        sweetService.updateSweet(sweet);
        return "redirect:/sweets/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteSweet(@PathVariable String id, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        sweetService.deleteSweet(id);
        return "redirect:/sweets/list";
    }
}
