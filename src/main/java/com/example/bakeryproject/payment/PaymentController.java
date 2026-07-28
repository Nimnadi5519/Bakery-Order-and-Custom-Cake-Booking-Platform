package com.example.bakeryproject.payment;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/list")
    public String showPaymentList(@RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) String status,
                                  Model model,
                                  HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }
        model.addAttribute("payments", paymentService.searchPayments(keyword, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "payment/payment-list";
    }

    @GetMapping("/invoice/{id}")
    public String showInvoice(@PathVariable String id, Model model, HttpSession session) {
        if (session.getAttribute("role") == null) {
            return "redirect:/login";
        }
        Payment payment = paymentService.findPaymentById(id);
        if (payment == null) {
            if ("ADMIN".equals(session.getAttribute("role"))) {
                return "redirect:/payments/list";
            }
            return "redirect:/orders/my-orders";
        }
        model.addAttribute("payment", payment);
        return "payment/payment-invoice";
    }

    @GetMapping("/new")
    public String redirectNewPayment(HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/payments/list";
        }
        return "redirect:/orders/my-orders";
    }

    @PostMapping("/save")
    public String redirectSavePayment(HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/payments/list";
        }
        return "redirect:/orders/my-orders";
    }

    @GetMapping("/status/{id}/{status}")
    public String updatePaymentStatus(@PathVariable String id,
                                      @PathVariable String status,
                                      HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }
        paymentService.updateStatus(id, status);
        return "redirect:/payments/list";
    }
}
