package com.example.bakeryproject.product;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ItemController {

    private final CakeService cakeService;
    private final SavouryService savouryService;
    private final SweetService sweetService;

    public ItemController(CakeService cakeService, SavouryService savouryService, SweetService sweetService) {
        this.cakeService = cakeService;
        this.savouryService = savouryService;
        this.sweetService = sweetService;
    }

    @GetMapping("/items")
    public String showItemsPage(Model model, HttpSession session) {
        model.addAttribute("cakes", cakeService.getAllCakes());
        model.addAttribute("savouries", savouryService.getAllSavouries());
        model.addAttribute("sweets", sweetService.getAllSweets());
        return "product/items";
    }
}
