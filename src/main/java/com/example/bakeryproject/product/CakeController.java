package com.example.bakeryproject.product;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/products")
public class CakeController {

    private final CakeService cakeService;

    public CakeController(CakeService cakeService) {
        this.cakeService = cakeService;
    }

    @GetMapping("/add")
    public String showAddCakePage(Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        model.addAttribute("cake", new Cake());
        return "product/add-cake";
    }

    @PostMapping("/add")
    public String addCake(@ModelAttribute Cake cake,
                          @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                          HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }
        cake.setImagePath(ProductImageUtil.saveImage(imageFile, cake.getCakeId()));
        cakeService.addCake(cake);
        return "redirect:/products/list";
    }

    @GetMapping("/list")
    public String showCakeList(Model model, HttpSession session) {
        model.addAttribute("cakes", cakeService.getAllCakes());
        return "product/cake-list";
    }


    @GetMapping({"/categories", "/category", "/categorize", "/catagarize"})
    public String showCategoriesPage(Model model, HttpSession session) {
        return showCakeList(model, session);
    }

    @GetMapping("/edit/{id}")
    public String showEditCakePage(@PathVariable String id, Model model) {
        Cake cake = cakeService.findCakeById(id);
        model.addAttribute("cake", cake);
        return "product/edit-cake";
    }

    @PostMapping("/update")
    public String updateCake(@ModelAttribute Cake cake,
                             @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                             HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }
        Cake existingCake = cakeService.findCakeById(cake.getCakeId());
        String newImagePath = ProductImageUtil.saveImage(imageFile, cake.getCakeId());
        cake.setImagePath(ProductImageUtil.keepExistingWhenNoNewImage(existingCake == null ? "" : existingCake.getImagePath(), newImagePath));
        cakeService.updateCake(cake);
        return "redirect:/products/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteCake(@PathVariable String id, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/";
        }

        cakeService.deleteCake(id);
        return "redirect:/products/list";
    }
}
