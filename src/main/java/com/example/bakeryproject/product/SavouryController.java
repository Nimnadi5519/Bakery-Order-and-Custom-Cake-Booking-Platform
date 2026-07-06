package com.example.bakeryproject.product;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/savouries")
public class SavouryController {

    private final SavouryService savouryService;

    public SavouryController(SavouryService savouryService) {
        this.savouryService = savouryService;
    }

    @GetMapping("/list")
    public String showSavouryList(Model model, HttpSession session) {
        model.addAttribute("savouries", savouryService.getAllSavouries());
        return "product/savoury-list";
    }

    @GetMapping("/add")
    public String showAddSavouryPage(Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        model.addAttribute("savoury", new Savoury());
        return "product/add-savoury";
    }

    @PostMapping("/add")
    public String addSavoury(@ModelAttribute Savoury savoury,
                             @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                             HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        savoury.setImagePath(ProductImageUtil.saveImage(imageFile, savoury.getSavouryId()));
        savouryService.addSavoury(savoury);
        return "redirect:/savouries/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditSavouryPage(@PathVariable String id, Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        model.addAttribute("savoury", savouryService.findSavouryById(id));
        return "product/edit-savoury";
    }

    @PostMapping("/update")
    public String updateSavoury(@ModelAttribute Savoury savoury,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        Savoury existingSavoury = savouryService.findSavouryById(savoury.getSavouryId());
        String newImagePath = ProductImageUtil.saveImage(imageFile, savoury.getSavouryId());
        savoury.setImagePath(ProductImageUtil.keepExistingWhenNoNewImage(existingSavoury == null ? "" : existingSavoury.getImagePath(), newImagePath));
        savouryService.updateSavoury(savoury);
        return "redirect:/savouries/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteSavoury(@PathVariable String id, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        savouryService.deleteSavoury(id);
        return "redirect:/savouries/list";
    }
}
