package com.example.bakeryproject.driver;

import com.example.bakeryproject.order.Order;
import com.example.bakeryproject.order.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/drivers")
public class DriverController {
    private final DriverService driverService;
    private final OrderService orderService;

    public DriverController(DriverService driverService, OrderService orderService) {
        this.driverService = driverService;
        this.orderService = orderService;
    }

    @GetMapping("/list")
    public String list(Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/";
        model.addAttribute("drivers", driverService.getAllDrivers());
        return "driver/driver-list";
    }

    @GetMapping("/new")
    public String form(Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/";
        model.addAttribute("driver", new Driver());
        return "driver/driver-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Driver driver, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/";
        if (driver.getDriverId() == null || driver.getDriverId().trim().isEmpty()) driverService.addDriver(driver);
        else driverService.updateDriver(driver);
        return "redirect:/drivers/list";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable String id, Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/";
        model.addAttribute("driver", driverService.findById(id));
        return "driver/driver-form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/";
        driverService.deleteDriver(id);
        return "redirect:/drivers/list";
    }

    @GetMapping("/login")
    public String loginPage() { return "driver/driver-login"; }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        Driver driver = driverService.login(username, password);
        if (driver == null) { model.addAttribute("error", "Invalid driver username or password"); return "driver/driver-login"; }
        session.setAttribute("role", "DRIVER");
        session.setAttribute("driverId", driver.getDriverId());
        session.setAttribute("driverName", driver.getName());
        session.setAttribute("username", username);
        return "redirect:/drivers/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        if (!"DRIVER".equals(session.getAttribute("role"))) return "redirect:/drivers/login";
        String driverId = session.getAttribute("driverId").toString();
        model.addAttribute("orders", orderService.getOrdersByDriverId(driverId));
        return "driver/driver-dashboard";
    }

    @GetMapping("/location/{orderId}")
    public String locationForm(@PathVariable String orderId, Model model, HttpSession session) {
        if (!"DRIVER".equals(session.getAttribute("role")) && !"ADMIN".equals(session.getAttribute("role"))) return "redirect:/drivers/login";
        Order order = orderService.findOrderById(orderId);
        model.addAttribute("order", order);
        return "driver/driver-update-location";
    }

    @PostMapping("/location")
    public String updateLocation(@RequestParam String orderId, @RequestParam String deliveryLatitude, @RequestParam String deliveryLongitude, @RequestParam(required=false) String deliveryLocationNote, HttpSession session) {
        if (!"DRIVER".equals(session.getAttribute("role")) && !"ADMIN".equals(session.getAttribute("role"))) return "redirect:/";
        orderService.updateDeliveryLocation(orderId, deliveryLatitude, deliveryLongitude, deliveryLocationNote);
        return "DRIVER".equals(session.getAttribute("role")) ? "redirect:/drivers/dashboard" : "redirect:/orders/list";
    }

    @PostMapping("/status")
    public String updateDeliveryStatus(@RequestParam String orderId, @RequestParam String status, HttpSession session) {
        if (!"DRIVER".equals(session.getAttribute("role")) && !"ADMIN".equals(session.getAttribute("role"))) return "redirect:/";
        if ("DRIVER".equals(session.getAttribute("role"))) {
            Order order = orderService.findOrderById(orderId);
            String driverId = session.getAttribute("driverId") == null ? "" : session.getAttribute("driverId").toString();
            if (order == null || order.getDriverId() == null || !order.getDriverId().equalsIgnoreCase(driverId)) return "redirect:/drivers/dashboard";
        }
        orderService.updateStatus(orderId, status);
        return "DRIVER".equals(session.getAttribute("role")) ? "redirect:/drivers/dashboard" : "redirect:/orders/list";
    }
}
