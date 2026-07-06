package com.example.bakeryproject.customer;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("customer", new Customer());
        return "customer/register";
    }

    @PostMapping("/register")
    public String registerCustomer(@ModelAttribute Customer customer) {
        customerService.addCustomer(customer);
        return "redirect:/login";
    }

    @GetMapping("/list")
    public String showCustomerList(Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }
        model.addAttribute("customers", customerService.getAllCustomers());
        return "customer/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditCustomerPage(@PathVariable String id, Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }
        Customer customer = customerService.findById(id);
        model.addAttribute("customer", customer);
        return "customer/edit-customer";
    }

    @PostMapping("/update")
    public String updateCustomer(@ModelAttribute Customer customer, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }
        customerService.updateCustomer(customer);
        return "redirect:/customers/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable String id, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }
        customerService.deleteCustomer(id);
        return "redirect:/customers/list";
    }

    @GetMapping("/profile")
    public String showProfilePage(Model model, HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        String customerId = (String) session.getAttribute("customerId");
        Customer customer = customerService.findById(customerId);

        if (customer == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("customer", customer);
        return "customer/profile";
    }

    @PostMapping("/profile/update")
    public String updateOwnProfile(@ModelAttribute Customer updatedCustomer, HttpSession session, Model model) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        String customerId = (String) session.getAttribute("customerId");
        Customer existingCustomer = customerService.findById(customerId);

        if (existingCustomer == null) {
            session.invalidate();
            return "redirect:/login";
        }

        updatedCustomer.setId(existingCustomer.getId());

        if (updatedCustomer.getPassword() == null || updatedCustomer.getPassword().trim().isEmpty()) {
            updatedCustomer.setPassword(existingCustomer.getPassword());
        }

        customerService.updateCustomer(updatedCustomer);

        session.setAttribute("username", updatedCustomer.getEmail());
        session.setAttribute("customerName", updatedCustomer.getName());

        model.addAttribute("customer", updatedCustomer);
        model.addAttribute("success", "Profile updated successfully.");
        return "customer/profile";
    }

}
