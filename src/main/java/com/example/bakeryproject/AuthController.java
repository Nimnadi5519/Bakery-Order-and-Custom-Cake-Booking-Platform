package com.example.bakeryproject;

import com.example.bakeryproject.admin.AdminService;
import com.example.bakeryproject.customer.Customer;
import com.example.bakeryproject.customer.CustomerService;
import com.example.bakeryproject.product.CakeService;
import com.example.bakeryproject.product.SavouryService;
import com.example.bakeryproject.product.SweetService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final AdminService adminService;
    private final CustomerService customerService;
    private final CakeService cakeService;
    private final SavouryService savouryService;
    private final SweetService sweetService;

    public AuthController(AdminService adminService, CustomerService customerService,
                          CakeService cakeService, SavouryService savouryService, SweetService sweetService) {
        this.adminService = adminService;
        this.customerService = customerService;
        this.cakeService = cakeService;
        this.savouryService = savouryService;
        this.sweetService = sweetService;
    }

    @GetMapping({"/", "/home", "/index"})
    public String publicHome(Model model) {
        model.addAttribute("cakes", cakeService.getAllCakes());
        model.addAttribute("savouries", savouryService.getAllSavouries());
        model.addAttribute("sweets", sweetService.getAllSweets());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping({"/staff-secret", "/secret-admin"})
    public String secretAdminLoginPage(HttpSession session, Model model) {
        Object role = session.getAttribute("role");

        if ("ADMIN".equals(role)) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("secretVisible", true);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Customer customer = customerService.loginCustomer(username, password);

        if (customer != null) {
            session.setAttribute("role", "CUSTOMER");
            session.setAttribute("username", username);
            session.setAttribute("customerId", customer.getId());
            session.setAttribute("customerName", customer.getName());

            return "redirect:/customer-home";
        }

        model.addAttribute("error", "Invalid customer username or password");
        return "login";
    }

    @PostMapping("/admin-secret-login")
    public String adminSecretLogin(@RequestParam String username,
                                   @RequestParam String password,
                                   HttpSession session,
                                   Model model) {

        boolean adminLogin = adminService.loginAdmin(username, password);

        if (adminLogin) {
            session.setAttribute("role", "ADMIN");
            session.setAttribute("username", username);

            return "redirect:/admin/dashboard";
        }

        model.addAttribute("secretVisible", true);
        model.addAttribute("adminError", "Invalid admin email or password");
        return "login";
    }

    @GetMapping("/customer-home")
    public String customerHome(HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        return "customer/customer-home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}