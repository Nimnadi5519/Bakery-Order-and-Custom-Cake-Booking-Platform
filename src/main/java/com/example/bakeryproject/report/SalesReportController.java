package com.example.bakeryproject.report;

import com.example.bakeryproject.order.Order;
import com.example.bakeryproject.order.OrderService;
import com.example.bakeryproject.payment.PaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/reports")
public class SalesReportController {
    private final OrderService orderService;
    private final PaymentService paymentService;
    public SalesReportController(OrderService orderService, PaymentService paymentService){this.orderService=orderService;this.paymentService=paymentService;}
    @GetMapping("/sales")
    public String sales(Model model, HttpSession session){
        if(!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/";
        int totalOrders=0, todayOrders=0, pending=0, delivered=0, cancelled=0;
        Map<String,Integer> itemCount=new HashMap<>();
        String today= LocalDate.now().toString();
        for(Order o: orderService.getAllOrders()){
            totalOrders++;
            if(today.equals(o.getOrderDate())) todayOrders++;
            if("Pending".equalsIgnoreCase(o.getStatus())) pending++;
            if("Delivered".equalsIgnoreCase(o.getStatus())) delivered++;
            if("Cancelled".equalsIgnoreCase(o.getStatus())) cancelled++;
            itemCount.put(o.getCakeName(), itemCount.getOrDefault(o.getCakeName(),0)+o.getQuantity());
        }
        String mostSold="No sales yet"; int max=0;
        for(Map.Entry<String,Integer> e:itemCount.entrySet()) if(e.getValue()>max){mostSold=e.getKey()+" ("+e.getValue()+")";max=e.getValue();}
        model.addAttribute("totalOrders",totalOrders); model.addAttribute("todayOrders",todayOrders); model.addAttribute("pendingOrders",pending); model.addAttribute("deliveredOrders",delivered); model.addAttribute("cancelledOrders",cancelled); model.addAttribute("mostSoldItem",mostSold); model.addAttribute("totalIncome",paymentService.getTotalPaidIncome());
        return "report/sales-report";
    }
}
