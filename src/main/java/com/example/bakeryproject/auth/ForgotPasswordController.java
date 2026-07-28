package com.example.bakeryproject.auth;

import com.example.bakeryproject.customer.Customer;
import com.example.bakeryproject.customer.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Controller
public class ForgotPasswordController {

    private final CustomerService customerService;
    private final OtpEmailService otpEmailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public ForgotPasswordController(CustomerService customerService, OtpEmailService otpEmailService) {
        this.customerService = customerService;
        this.otpEmailService = otpEmailService;
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "customer/forgot-password";
    }

    @PostMapping("/forgot-password/send-otp")
    public String sendOtp(@RequestParam String email, HttpSession session, Model model) {
        Customer customer = customerService.findByEmail(email);

        if (customer == null) {
            model.addAttribute("error", "This email is not registered in the system.");
            return "customer/forgot-password";
        }

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        session.setAttribute("resetEmail", customer.getEmail());
        session.setAttribute("resetOtp", otp);
        session.setAttribute("resetOtpExpiry", LocalDateTime.now().plusMinutes(5));
        session.removeAttribute("otpVerified");

        try {
            otpEmailService.sendOtpEmail(customer.getEmail(), otp);
            model.addAttribute("message", "OTP code sent to your email. Please check inbox or spam folder.");
        } catch (Exception e) {
            model.addAttribute("message", "OTP generated. Email settings are not configured correctly, so check IntelliJ console for OTP.");
            System.out.println("Forgot Password OTP for " + customer.getEmail() + " = " + otp);
        }

        return "customer/verify-otp";
    }

    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session) {
        if (session.getAttribute("resetEmail") == null) {
            return "redirect:/forgot-password";
        }
        return "customer/verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String otp, HttpSession session, Model model) {
        String savedOtp = (String) session.getAttribute("resetOtp");
        LocalDateTime expiry = (LocalDateTime) session.getAttribute("resetOtpExpiry");

        if (savedOtp == null || expiry == null || LocalDateTime.now().isAfter(expiry)) {
            model.addAttribute("error", "OTP expired. Please send OTP again.");
            return "customer/forgot-password";
        }

        if (!savedOtp.equals(otp)) {
            model.addAttribute("error", "Invalid OTP code. Please try again.");
            return "customer/verify-otp";
        }

        session.setAttribute("otpVerified", true);
        return "redirect:/reset-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session) {
        Boolean verified = (Boolean) session.getAttribute("otpVerified");
        if (verified == null || !verified) {
            return "redirect:/forgot-password";
        }
        return "customer/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String newPassword,
                                @RequestParam String confirmPassword,
                                HttpSession session,
                                Model model) {
        Boolean verified = (Boolean) session.getAttribute("otpVerified");
        String email = (String) session.getAttribute("resetEmail");

        if (verified == null || !verified || email == null) {
            return "redirect:/forgot-password";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "customer/reset-password";
        }

        customerService.updatePasswordByEmail(email, newPassword);
        session.removeAttribute("resetEmail");
        session.removeAttribute("resetOtp");
        session.removeAttribute("resetOtpExpiry");
        session.removeAttribute("otpVerified");

        model.addAttribute("success", "Password reset successfully. Please login with your new password.");
        return "login";
    }
}
