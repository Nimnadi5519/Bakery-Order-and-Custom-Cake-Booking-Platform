package com.example.bakeryproject.payment;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    @GetMapping({"/list", "/new", "/invoice/{id}"})
    public String redirectRemovedPaymentPages(HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/orders/list";
        }
        return "redirect:/orders/my-orders";
    }

    @PostMapping("/save")
    public String ignoreRemovedPaymentSubmit(HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/orders/list";
        }
        return "redirect:/orders/my-orders";
    }

    @GetMapping("/status/{id}/{status}")
    public String ignoreRemovedPaymentStatus(HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/orders/list";
        }
        return "redirect:/orders/my-orders";
    }
}
