package com.example.bakeryproject.order;

import com.example.bakeryproject.cart.CartItem;
import com.example.bakeryproject.custombooking.CustomBookingService;
import com.example.bakeryproject.product.Cake;
import com.example.bakeryproject.product.CakeService;
import com.example.bakeryproject.product.Savoury;
import com.example.bakeryproject.product.SavouryService;
import com.example.bakeryproject.product.Sweet;
import com.example.bakeryproject.product.SweetService;
import com.example.bakeryproject.driver.Driver;
import com.example.bakeryproject.driver.DriverService;
import com.example.bakeryproject.inventory.InventoryService;
import com.example.bakeryproject.notification.NotificationService;
import com.example.bakeryproject.payment.Payment;
import com.example.bakeryproject.payment.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final CakeService cakeService;
    private final SavouryService savouryService;
    private final SweetService sweetService;
    private final CustomBookingService customBookingService;
    private final DriverService driverService;
    private final InventoryService inventoryService;
    private final NotificationService notificationService;
    private final PaymentService paymentService;
    private final OnlineOrderProcessor orderProcessor = new OnlineOrderProcessor();

    public OrderController(OrderService orderService, CakeService cakeService, SavouryService savouryService, SweetService sweetService, CustomBookingService customBookingService, DriverService driverService, InventoryService inventoryService, NotificationService notificationService, PaymentService paymentService) {
        this.orderService = orderService;
        this.cakeService = cakeService;
        this.savouryService = savouryService;
        this.sweetService = sweetService;
        this.customBookingService = customBookingService;
        this.driverService = driverService;
        this.inventoryService = inventoryService;
        this.notificationService = notificationService;
        this.paymentService = paymentService;
    }

    @GetMapping("/place")
    public String showPlaceOrderPage(@RequestParam(required = false) String cakeError,
                                     @RequestParam(required = false) String itemName,
                                     @RequestParam(required = false) String paymentError,
                                     Model model,
                                     HttpSession session) {
        if (session.getAttribute("role") == null) {
            return "redirect:/";
        }

        Order order = new Order();
        order.setOrderDate(LocalDate.now().toString());
        if ("CUSTOMER".equals(session.getAttribute("role")) && session.getAttribute("customerName") != null) {
            order.setCustomerName(session.getAttribute("customerName").toString());
        }

        if (itemName != null && !itemName.trim().isEmpty()) {
            String selectedItemName = itemName.trim();
            order.setCakeName(selectedItemName);
            model.addAttribute("itemLocked", true);

            Cake selectedCake = cakeService.findCakeByName(selectedItemName);
            Savoury selectedSavoury = savouryService.findSavouryByName(selectedItemName);
            Sweet selectedSweet = sweetService.findSweetByName(selectedItemName);
            if (selectedCake != null) {
                model.addAttribute("itemPrice", selectedCake.getPrice());
            } else if (selectedSavoury != null) {
                model.addAttribute("itemPrice", selectedSavoury.getPrice());
            } else if (selectedSweet != null) {
                model.addAttribute("itemPrice", selectedSweet.getPrice());
            } else {
                model.addAttribute("itemPrice", 0);
            }
        } else {
            model.addAttribute("itemLocked", false);
            model.addAttribute("itemPrice", 0);
        }

        model.addAttribute("order", order);
        model.addAttribute("cakes", cakeService.getAllCakes());
        model.addAttribute("savouries", savouryService.getAllSavouries());
        model.addAttribute("sweets", sweetService.getAllSweets());
        model.addAttribute("cakeError", cakeError != null);
        model.addAttribute("stockError", "stock".equals(cakeError));
        model.addAttribute("paymentError", paymentError != null);
        return "order/place-order";
    }

    @PostMapping("/place")
    public String placeOrder(@ModelAttribute Order order,
                             @RequestParam(required = false, defaultValue = "Cash on Delivery") String paymentMethod,
                             @RequestParam(required = false) String cardHolderName,
                             @RequestParam(required = false) String cardNumber,
                             @RequestParam(required = false) String cardExpiry,
                             @RequestParam(required = false) String cardCvv,
                             HttpSession session) {
        if (session.getAttribute("role") == null) {
            return "redirect:/login";
        }

        if ("CUSTOMER".equals(session.getAttribute("role")) && session.getAttribute("customerName") != null) {
            order.setCustomerName(session.getAttribute("customerName").toString());
        }

        Cake selectedCake = cakeService.findCakeByName(order.getCakeName());
        Savoury selectedSavoury = savouryService.findSavouryByName(order.getCakeName());
        Sweet selectedSweet = sweetService.findSweetByName(order.getCakeName());

        if ((selectedCake == null && selectedSavoury == null && selectedSweet == null) || order.getQuantity() <= 0) {
            return "redirect:/orders/place?cakeError=true";
        }

        double unitPrice;
        if (selectedCake != null) {
            order.setCakeName(selectedCake.getCakeName());
            unitPrice = selectedCake.getPrice();
        } else if (selectedSavoury != null) {
            order.setCakeName(selectedSavoury.getSavouryName());
            unitPrice = selectedSavoury.getPrice();
        } else {
            order.setCakeName(selectedSweet.getSweetName());
            unitPrice = selectedSweet.getPrice();
        }

        if (!inventoryService.hasStock(order.getCakeName(), order.getQuantity())) {
            return "redirect:/orders/place?cakeError=stock";
        }

        if (isCardPayment(paymentMethod) && !isValidDemoCard(cardNumber, cardExpiry, cardCvv)) {
            return "redirect:/orders/place?paymentError=true";
        }

        double itemTotal = orderProcessor.calculateTotal(unitPrice, order.getQuantity());
        double distanceKm = orderService.calculateDistanceFromCoordinates(order.getDeliveryLatitude(), order.getDeliveryLongitude());
        double deliveryFee = orderService.calculateDeliveryFee(distanceKm);
        order.setDeliveryDistanceKm(distanceKm);
        order.setDeliveryFee(deliveryFee);
        order.setTotalPrice(itemTotal + deliveryFee);
        order.setStatus("Pending");
        applyPaymentDetails(order, paymentMethod, cardNumber);

        Order savedOrder = orderService.addOrder(order);
        recordPayment(savedOrder);
        inventoryService.reduceStock(savedOrder.getCakeName(), savedOrder.getQuantity());
        notificationService.addNotification(savedOrder.getCustomerName(), savedOrder.getOrderId(), paymentNotification(savedOrder));

        if ("CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/orders/my-orders?ordered=true";
        }
        return "redirect:/orders/list";
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/place-cart")
    public String placeCartOrder(@RequestParam String addressLine,
                                 @RequestParam String city,
                                 @RequestParam String phoneNumber,
                                 @RequestParam(required = false) String specialDeliveryNote,
                                 @RequestParam(required = false) String deliveryLatitude,
                                 @RequestParam(required = false) String deliveryLongitude,
                                 @RequestParam(required = false, defaultValue = "Cash on Delivery") String paymentMethod,
                                 @RequestParam(required = false) String cardHolderName,
                                 @RequestParam(required = false) String cardNumber,
                                 @RequestParam(required = false) String cardExpiry,
                                 @RequestParam(required = false) String cardCvv,
                                 HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        Object cartObject = session.getAttribute("cart");
        if (!(cartObject instanceof List<?>)) {
            session.setAttribute("cartCount", 0);
            return "redirect:/cart";
        }

        List<CartItem> cartItems = new ArrayList<>();
        for (Object item : (List<?>) cartObject) {
            if (item instanceof CartItem) {
                cartItems.add((CartItem) item);
            }
        }

        if (cartItems.isEmpty()) {
            session.removeAttribute("cart");
            session.setAttribute("cartCount", 0);
            return "redirect:/cart";
        }

        String customerName = session.getAttribute("customerName") != null
                ? session.getAttribute("customerName").toString()
                : session.getAttribute("username").toString();

        for (CartItem cartItem : cartItems) {
            if (!inventoryService.hasStock(cartItem.getCakeName(), cartItem.getQuantity())) {
                return "redirect:/cart?stockError=true";
            }
        }

        if (isCardPayment(paymentMethod) && !isValidDemoCard(cardNumber, cardExpiry, cardCvv)) {
            return "redirect:/cart?paymentError=true";
        }

        String firstOrderId = null;
        for (CartItem cartItem : cartItems) {
            Order order = new Order();
            order.setCustomerName(customerName);
            order.setCakeName(cartItem.getCakeName());
            order.setQuantity(cartItem.getQuantity());
            order.setAddressLine(addressLine);
            order.setCity(city);
            order.setPhoneNumber(phoneNumber);
            order.setSpecialDeliveryNote(specialDeliveryNote);
            order.setDeliveryLatitude(deliveryLatitude);
            order.setDeliveryLongitude(deliveryLongitude);
            double distanceKm = orderService.calculateDistanceFromCoordinates(deliveryLatitude, deliveryLongitude);
            order.setDeliveryDistanceKm(distanceKm);
            double deliveryFee = firstOrderId == null ? orderService.calculateDeliveryFee(distanceKm) : 0.0;
            order.setDeliveryFee(deliveryFee);
            order.setTotalPrice(cartItem.getSubTotal() + deliveryFee);
            order.setOrderDate(java.time.LocalDate.now().toString());
            order.setStatus("Pending");
            applyPaymentDetails(order, paymentMethod, cardNumber);
            Order savedOrder = orderService.addOrder(order);
            recordPayment(savedOrder);
            inventoryService.reduceStock(savedOrder.getCakeName(), savedOrder.getQuantity());
            notificationService.addNotification(savedOrder.getCustomerName(), savedOrder.getOrderId(), paymentNotification(savedOrder));
            if (firstOrderId == null) {
                firstOrderId = savedOrder.getOrderId();
            }
        }

        // Clear cart after successfully creating the orders.
        session.removeAttribute("cart");
        session.setAttribute("cartCount", 0);

        return "redirect:/orders/my-orders?ordered=true";
    }

    @GetMapping("/list")
    public String showOrderList(@RequestParam(required = false) String status, Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }

        List<Order> orderList = orderService.getAllOrders();
        if (status != null && !status.trim().isEmpty()) {
            List<Order> filtered = new ArrayList<>();
            for (Order order : orderList) {
                if (status.equalsIgnoreCase(order.getStatus())) filtered.add(order);
            }
            orderList = filtered;
        }
        model.addAttribute("orders", orderList);
        model.addAttribute("status", status);
        model.addAttribute("statusOptions", orderService.getTrackingStatuses());
        model.addAttribute("drivers", driverService.getAllDrivers());
        return "order/order-list";
    }

    @GetMapping({"/my-status", "/my-orders"})
    public String showCustomerOrderStatus(@RequestParam(required = false) String orderId,
                                          @RequestParam(required = false) String ordered,
                                          Model model,
                                          HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        String customerName = session.getAttribute("customerName") != null
                ? session.getAttribute("customerName").toString()
                : session.getAttribute("username").toString();

        List<Order> myOrders = orderService.getOrdersByCustomerName(customerName);
        model.addAttribute("orders", myOrders);
        model.addAttribute("trackingSteps", orderService.getCustomerVisibleTrackingSteps());
        model.addAttribute("bookings", customBookingService.getBookingsByCustomerName(customerName));
        model.addAttribute("ordered", ordered != null);

        if (orderId != null && !orderId.trim().isEmpty()) {
            Order searchedOrder = orderService.findOrderById(orderId);

            if (searchedOrder == null) {
                model.addAttribute("error", "No order found for this Order ID.");
            } else if (searchedOrder.getCustomerName() == null || !searchedOrder.getCustomerName().equalsIgnoreCase(customerName)) {
                model.addAttribute("error", "This order does not belong to your account.");
            } else {
                model.addAttribute("searchedOrder", searchedOrder);
            }
        }

        return "order/customer-order-status";
    }

    @GetMapping("/track")
    public String showTrackingSearch(@RequestParam(required = false) String orderId,
                                     Model model,
                                     HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        String customerName = session.getAttribute("customerName") != null
                ? session.getAttribute("customerName").toString()
                : session.getAttribute("username").toString();

        model.addAttribute("orders", orderService.getOrdersByCustomerName(customerName));
        model.addAttribute("trackingSteps", orderService.getCustomerVisibleTrackingSteps());

        if (orderId != null && !orderId.trim().isEmpty()) {
            Order order = orderService.findOrderById(orderId);
            if (order == null) {
                model.addAttribute("error", "No order found for this Order ID.");
            } else if (order.getCustomerName() == null || !order.getCustomerName().equalsIgnoreCase(customerName)) {
                model.addAttribute("error", "This order does not belong to your account.");
            } else {
                model.addAttribute("trackedOrder", order);
            }
        }

        return "order/order-tracking";
    }

    @GetMapping("/track/{id}")
    public String showTrackingById(@PathVariable String id, Model model, HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        String customerName = session.getAttribute("customerName") != null
                ? session.getAttribute("customerName").toString()
                : session.getAttribute("username").toString();

        Order order = orderService.findOrderById(id);
        model.addAttribute("orders", orderService.getOrdersByCustomerName(customerName));
        model.addAttribute("trackingSteps", orderService.getCustomerVisibleTrackingSteps());

        if (order == null) {
            model.addAttribute("error", "No order found for this Order ID.");
        } else if (order.getCustomerName() == null || !order.getCustomerName().equalsIgnoreCase(customerName)) {
            model.addAttribute("error", "This order does not belong to your account.");
        } else {
            model.addAttribute("trackedOrder", order);
        }

        return "order/order-tracking";
    }

    @GetMapping("/status")
    public String redirectStatusPage(HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/orders/list";
        }
        return "redirect:/orders/my-status";
    }

    @GetMapping("/status/{id}")
    public String showAdminStatusPage(@PathVariable String id, Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }

        Order order = orderService.findOrderById(id);
        model.addAttribute("order", order);
        model.addAttribute("statusOptions", orderService.getTrackingStatuses());
        return "order/admin-update-status";
    }

    @PostMapping("/status")
    public String updateStatus(@RequestParam String orderId, @RequestParam String status, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }

        Order order = orderService.findOrderById(orderId);
        orderService.updateStatus(orderId, status);
        if ("Delivered".equalsIgnoreCase(status)) {
            paymentService.updateStatusByOrderId(orderId, "Paid");
        } else if ("Cancelled".equalsIgnoreCase(status)) {
            paymentService.updateStatusByOrderId(orderId, "Cancelled");
        }
        if (order != null) {
            notificationService.addNotification(order.getCustomerName(), orderId, "Your order status changed to " + status + ".");
        }
        return "redirect:/orders/list";
    }

    @PostMapping("/assign-driver")
    public String assignDriver(@RequestParam String orderId, @RequestParam String driverId, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/customer-home";
        Driver driver = driverService.findById(driverId);
        if (driver != null) {
            Order order = orderService.findOrderById(orderId);
            orderService.assignDriver(orderId, driver.getDriverId(), driver.getName());
            if (order != null) notificationService.addNotification(order.getCustomerName(), orderId, "Your order was assigned to driver " + driver.getName() + ".");
        }
        return "redirect:/orders/list";
    }

    @PostMapping("/cancel")
    public String cancelOrder(@RequestParam String orderId, HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) return "redirect:/login";
        String customerName = session.getAttribute("customerName") != null ? session.getAttribute("customerName").toString() : session.getAttribute("username").toString();
        Order order = orderService.findOrderById(orderId);
        boolean cancelled = orderService.customerCancelOrder(orderId, customerName);
        if (cancelled) {
            paymentService.updateStatusByOrderId(orderId, "Cancelled");
            notificationService.addNotification(customerName, orderId, "Your order was cancelled.");
            notificationService.addNotification("ADMIN", orderId, "Customer " + customerName + " cancelled order " + orderId + ".");
        }
        return "redirect:/orders/my-orders";
    }

    @PostMapping("/cancel/approve")
    public String approveCancelRequest(@RequestParam String orderId, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/customer-home";
        Order order = orderService.findOrderById(orderId);
        boolean approved = orderService.approveCancelRequest(orderId);
        if (approved && order != null) notificationService.addNotification(order.getCustomerName(), orderId, "Your cancellation request was approved.");
        return "redirect:/orders/list";
    }

    @PostMapping("/cancel/reject")
    public String rejectCancelRequest(@RequestParam String orderId, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/customer-home";
        Order order = orderService.findOrderById(orderId);
        boolean rejected = orderService.rejectCancelRequest(orderId);
        if (rejected && order != null) notificationService.addNotification(order.getCustomerName(), orderId, "Your cancellation request was rejected.");
        return "redirect:/orders/list";
    }

    @PostMapping("/reorder")
    public String reorder(@RequestParam String orderId, HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) return "redirect:/login";
        String customerName = session.getAttribute("customerName") != null ? session.getAttribute("customerName").toString() : session.getAttribute("username").toString();
        Order oldOrder = orderService.findOrderById(orderId);
        if (oldOrder == null || oldOrder.getCustomerName() == null || !oldOrder.getCustomerName().equalsIgnoreCase(customerName)) return "redirect:/orders/my-orders";
        if (!inventoryService.hasStock(oldOrder.getCakeName(), oldOrder.getQuantity())) return "redirect:/orders/my-orders?stockError=true";
        Order newOrder = new Order();
        newOrder.setCustomerName(customerName);
        newOrder.setCakeName(oldOrder.getCakeName());
        newOrder.setQuantity(oldOrder.getQuantity());
        newOrder.setAddressLine(oldOrder.getAddressLine());
        newOrder.setCity(oldOrder.getCity());
        newOrder.setPhoneNumber(oldOrder.getPhoneNumber());
        newOrder.setSpecialDeliveryNote(oldOrder.getSpecialDeliveryNote());
        newOrder.setDeliveryLatitude(oldOrder.getDeliveryLatitude());
        newOrder.setDeliveryLongitude(oldOrder.getDeliveryLongitude());
        newOrder.setDeliveryDistanceKm(oldOrder.getDeliveryDistanceKm());
        newOrder.setDeliveryFee(orderService.calculateDeliveryFee(oldOrder.getDeliveryDistanceKm()));
        newOrder.setTotalPrice(oldOrder.getItemTotal() + newOrder.getDeliveryFee());
        newOrder.setStatus("Pending");
        applyPaymentDetails(newOrder, "Cash on Delivery", null);
        Order savedOrder = orderService.addOrder(newOrder);
        recordPayment(savedOrder);
        inventoryService.reduceStock(savedOrder.getCakeName(), savedOrder.getQuantity());
        notificationService.addNotification(customerName, savedOrder.getOrderId(), "Your reorder was placed successfully.");
        return "redirect:/orders/my-orders?ordered=true";
    }

    @GetMapping("/live-track/{id}")
    public String showLiveDeliveryTracking(@PathVariable String id, Model model, HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return "redirect:/login";
        }

        String customerName = session.getAttribute("customerName") != null
                ? session.getAttribute("customerName").toString()
                : session.getAttribute("username").toString();

        Order order = orderService.findOrderById(id);
        if (order == null) {
            model.addAttribute("error", "No order found for this Order ID.");
        } else if (order.getCustomerName() == null || !order.getCustomerName().equalsIgnoreCase(customerName)) {
            model.addAttribute("error", "This order does not belong to your account.");
        } else {
            model.addAttribute("order", order);
        }

        return "order/live-delivery-tracking";
    }

    @GetMapping("/location/{id}")
    public String showUpdateDeliveryLocation(@PathVariable String id, Model model, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }

        Order order = orderService.findOrderById(id);
        model.addAttribute("order", order);
        return "order/admin-update-location";
    }

    @PostMapping("/location")
    public String updateDeliveryLocation(@RequestParam String orderId,
                                         @RequestParam String deliveryLatitude,
                                         @RequestParam String deliveryLongitude,
                                         @RequestParam(required = false) String deliveryLocationNote,
                                         HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }

        orderService.updateDeliveryLocation(orderId, deliveryLatitude, deliveryLongitude, deliveryLocationNote);
        return "redirect:/orders/list";
    }

    @ResponseBody
    @GetMapping("/live-location/{id}")
    public Map<String, Object> getLiveDeliveryLocation(@PathVariable String id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (session.getAttribute("role") == null) {
            response.put("allowed", false);
            response.put("message", "Please login first.");
            return response;
        }

        Order order = orderService.findOrderById(id);
        if (order == null) {
            response.put("allowed", false);
            response.put("message", "Order not found.");
            return response;
        }

        if ("CUSTOMER".equals(session.getAttribute("role"))) {
            String customerName = session.getAttribute("customerName") != null
                    ? session.getAttribute("customerName").toString()
                    : session.getAttribute("username").toString();
            if (order.getCustomerName() == null || !order.getCustomerName().equalsIgnoreCase(customerName)) {
                response.put("allowed", false);
                response.put("message", "This order does not belong to your account.");
                return response;
            }
        }

        response.put("allowed", true);
        response.put("orderId", order.getOrderId());
        response.put("status", order.getStatus());
        response.put("latitude", order.getDeliveryLatitude());
        response.put("longitude", order.getDeliveryLongitude());
        response.put("note", order.getDeliveryLocationNote());
        response.put("updatedAt", order.getDeliveryLocationUpdatedAt());
        response.put("hasLocation", order.hasLiveDeliveryLocation());
        response.put("mapUrl", order.getMapEmbedUrl());
        response.put("googleMapsUrl", order.getGoogleMapsUrl());
        return response;
    }

    private boolean isCardPayment(String paymentMethod) {
        return paymentMethod != null && paymentMethod.equalsIgnoreCase("Card Payment");
    }

    private boolean isValidDemoCard(String cardNumber, String cardExpiry, String cardCvv) {
        String digits = cardNumber == null ? "" : cardNumber.replaceAll("[^0-9]", "");
        String expiry = cardExpiry == null ? "" : cardExpiry.trim();
        String cvv = cardCvv == null ? "" : cardCvv.trim();
        return digits.length() >= 12 && digits.length() <= 19
                && expiry.matches("(0[1-9]|1[0-2])/([0-9]{2}|[0-9]{4})")
                && cvv.matches("[0-9]{3,4}");
    }

    private void applyPaymentDetails(Order order, String paymentMethod, String cardNumber) {
        if (isCardPayment(paymentMethod)) {
            String digits = cardNumber == null ? "" : cardNumber.replaceAll("[^0-9]", "");
            order.setPaymentMethod("Card Payment");
            order.setPaymentStatus("Paid");
            order.setCardLast4(digits.length() >= 4 ? digits.substring(digits.length() - 4) : "");
            order.setTransactionId("TXN" + System.currentTimeMillis());
        } else {
            order.setPaymentMethod("Cash on Delivery");
            order.setPaymentStatus("COD Pending");
            order.setCardLast4("");
            order.setTransactionId("");
        }
    }

    private void recordPayment(Order order) {
        Payment payment = new Payment();
        payment.setOrderId(order.getOrderId());
        payment.setCustomerName(order.getCustomerName());
        payment.setAmount(order.getTotalPrice());
        payment.setMethod(order.getPaymentMethod());
        payment.setStatus(order.getPaymentStatus());
        payment.setOriginalAmount(order.getItemTotal());
        payment.setDeliveryFee(order.getDeliveryFee());
        paymentService.addPayment(payment);
    }

    private String paymentNotification(Order order) {
        if (order.isCardPayment()) {
            return "Your order has been placed and card payment was successful.";
        }
        return "Your order has been placed successfully. Payment method: Cash on Delivery.";
    }

    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable String id, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return "redirect:/customer-home";
        }

        orderService.deleteOrder(id);
        return "redirect:/orders/list";
    }
}
