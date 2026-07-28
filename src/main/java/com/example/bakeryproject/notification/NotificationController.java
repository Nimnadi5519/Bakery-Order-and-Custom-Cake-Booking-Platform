package com.example.bakeryproject.notification;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService notificationService;
    public NotificationController(NotificationService notificationService){this.notificationService=notificationService;}
    @GetMapping("/my")
    public String myNotifications(Model model, HttpSession session){ if(!"CUSTOMER".equals(session.getAttribute("role"))) return "redirect:/login"; String customerName=session.getAttribute("customerName")!=null?session.getAttribute("customerName").toString():session.getAttribute("username").toString(); model.addAttribute("notifications",notificationService.getByCustomer(customerName)); return "notification/my-notifications"; }
    @GetMapping("/list")
    public String all(Model model, HttpSession session){ if(!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/"; return "redirect:/admin/dashboard"; }
}
