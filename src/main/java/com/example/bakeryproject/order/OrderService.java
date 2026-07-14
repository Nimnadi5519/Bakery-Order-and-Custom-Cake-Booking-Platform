package com.example.bakeryproject.order;

import com.example.bakeryproject.common.FileUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class OrderService {

    private final String FILE_PATH = "src/main/resources/data/orders.txt";

    public Order addOrder(Order order) {
        normalizeLongOrderIdsAndMissingDates();

        if (order.getOrderId() == null || order.getOrderId().trim().isEmpty() || "null".equalsIgnoreCase(order.getOrderId())) {
            order.setOrderId(generateOrderId());
        }

        if (order.getOrderDate() == null || order.getOrderDate().trim().isEmpty()) {
            order.setOrderDate(LocalDate.now().toString());
        }

        if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
            order.setStatus("Pending");
        }

        FileUtil.saveLine(FILE_PATH, order.toFileString());
        return order;
    }

    public List<Order> getAllOrders() {
        normalizeLongOrderIdsAndMissingDates();

        List<String> lines = FileUtil.readLines(FILE_PATH);
        List<Order> orders = new ArrayList<>();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                orders.add(Order.fromFileString(line));
            }
        }

        Collections.reverse(orders);
        return orders;
    }

    public List<Order> getOrdersByCustomerName(String customerName) {
        List<Order> customerOrders = new ArrayList<>();

        if (customerName == null) {
            return customerOrders;
        }

        for (Order order : getAllOrders()) {
            if (order.getCustomerName() != null && order.getCustomerName().equalsIgnoreCase(customerName.trim())) {
                customerOrders.add(order);
            }
        }

        return customerOrders;
    }

    public Order findOrderById(String id) {
        if (id == null) {
            return null;
        }

        for (Order order : getAllOrders()) {
            if (order.getOrderId() != null && order.getOrderId().equalsIgnoreCase(id.trim())) {
                return order;
            }
        }
        return null;
    }

    public void updateOrder(Order updatedOrder) {
        List<Order> orders = getAllOrders();
        List<String> updatedLines = new ArrayList<>();

        for (Order order : orders) {
            if (!order.getOrderId().equals(updatedOrder.getOrderId())) {
                updatedLines.add(order.toFileString());
            }
        }

        Collections.reverse(updatedLines);
        updatedLines.add(updatedOrder.toFileString());
        FileUtil.overwriteFile(FILE_PATH, updatedLines);
    }

    public void updateStatus(String id, String status) {
        Order order = findOrderById(id);

        if (order != null) {
            order.setStatus(status);
            if ("Delivered".equalsIgnoreCase(status) && "Cash on Delivery".equalsIgnoreCase(order.getPaymentMethod())) {
                order.setPaymentStatus("Paid");
            } else if ("Cancelled".equalsIgnoreCase(status)) {
                order.setPaymentStatus("Cancelled");
            }
            updateOrder(order);
        }
    }

    public void assignDriver(String orderId, String driverId, String driverName) {
        Order order = findOrderById(orderId);
        if (order != null) {
            order.setDriverId(driverId);
            order.setDriverName(driverName);
            if (order.getStatus() == null || order.getStatus().trim().isEmpty() || "Pending".equalsIgnoreCase(order.getStatus())) {
                order.setStatus("Confirmed");
            }
            updateOrder(order);
        }
    }

    public boolean requestCancelOrder(String orderId, String customerName) {
        Order order = findOrderById(orderId);
        if (order == null || customerName == null) return false;
        if (!customerName.equalsIgnoreCase(order.getCustomerName())) return false;
        if (!order.canRequestCancel()) return false;
        order.setCancelRequestStatus("Requested");
        updateOrder(order);
        return true;
    }

    public boolean approveCancelRequest(String orderId) {
        Order order = findOrderById(orderId);
        if (order == null || !order.hasPendingCancelRequest()) return false;
        order.setStatus("Cancelled");
        order.setCancelRequestStatus("Approved");
        updateOrder(order);
        return true;
    }

    public boolean rejectCancelRequest(String orderId) {
        Order order = findOrderById(orderId);
        if (order == null || !order.hasPendingCancelRequest()) return false;
        order.setCancelRequestStatus("Rejected");
        updateOrder(order);
        return true;
    }

    public boolean customerCancelOrder(String orderId, String customerName) {
        Order order = findOrderById(orderId);
        if (order == null || customerName == null) return false;
        if (!customerName.equalsIgnoreCase(order.getCustomerName())) return false;
        if (order.getStatus() == null || !"Pending".equalsIgnoreCase(order.getStatus())) return false;
        order.setStatus("Cancelled");
        order.setCancelRequestStatus("Cancelled by Customer");
        updateOrder(order);
        return true;
    }

    public boolean cancelOrder(String orderId, String customerName) {
        return customerCancelOrder(orderId, customerName);
    }

    public double calculateDeliveryFeeFromCoordinates(String latitude, String longitude) {
        double lat = parseDouble(latitude);
        double lon = parseDouble(longitude);
        if (lat == 0.0 || lon == 0.0) return 0.0;
        double distance = calculateDistanceFromNegombo(lat, lon);
        return calculateDeliveryFee(distance);
    }

    public double calculateDistanceFromCoordinates(String latitude, String longitude) {
        double lat = parseDouble(latitude);
        double lon = parseDouble(longitude);
        if (lat == 0.0 || lon == 0.0) return 0.0;
        return calculateDistanceFromNegombo(lat, lon);
    }

    private double calculateDistanceFromNegombo(double customerLat, double customerLon) {
        final double bakeryLat = 7.2083;
        final double bakeryLon = 79.8358;
        final double earthRadiusKm = 6371.0;

        double dLat = Math.toRadians(customerLat - bakeryLat);
        double dLon = Math.toRadians(customerLon - bakeryLon);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(bakeryLat)) * Math.cos(Math.toRadians(customerLat))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round((earthRadiusKm * c) * 10.0) / 10.0;
    }

    private double parseDouble(String value) {
        try {
            return value == null || value.trim().isEmpty() ? 0.0 : Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    public double calculateDeliveryFee(double distanceKm) {
        if (distanceKm <= 0) {
            return 0.0;
        }
        double firstKmFee = 100.0;
        double nextKmFee = 50.0;
        if (distanceKm <= 1) {
            return firstKmFee;
        }
        return firstKmFee + Math.ceil(distanceKm - 1) * nextKmFee;
    }

    public double calculateDeliveryFee(String city) {
        return 0.0;
    }

    public List<Order> getOrdersByDriverId(String driverId) {
        List<Order> driverOrders = new ArrayList<>();
        if (driverId == null) return driverOrders;
        for (Order order : getAllOrders()) {
            if (order.getDriverId() != null && order.getDriverId().equalsIgnoreCase(driverId.trim())) {
                driverOrders.add(order);
            }
        }
        return driverOrders;
    }


    public void updateDeliveryLocation(String id, String latitude, String longitude, String note) {
        Order order = findOrderById(id);

        if (order != null) {
            order.setDeliveryLatitude(latitude);
            order.setDeliveryLongitude(longitude);
            order.setDeliveryLocationNote(note);
            order.setDeliveryLocationUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            if (order.getStatus() == null || order.getStatus().trim().isEmpty()
                    || "Pending".equalsIgnoreCase(order.getStatus())
                    || "Confirmed".equalsIgnoreCase(order.getStatus())
                    || "Ready".equalsIgnoreCase(order.getStatus())) {
                order.setStatus("Out for Delivery");
            }

            updateOrder(order);
        }
    }

    public List<String> getTrackingStatuses() {
        List<String> statuses = new ArrayList<>();
        statuses.add("Pending");
        statuses.add("Confirmed");
        statuses.add("Preparing");
        statuses.add("Ready");
        statuses.add("Out for Delivery");
        statuses.add("Delivered");
        statuses.add("Cancelled");
        return statuses;
    }

    public List<String> getCustomerVisibleTrackingSteps() {
        List<String> steps = new ArrayList<>();
        steps.add("Pending");
        steps.add("Confirmed");
        steps.add("Preparing");
        steps.add("Out for Delivery");
        steps.add("Delivered");
        return steps;
    }

    public void deleteOrder(String id) {
        List<Order> orders = getAllOrders();
        List<String> updatedLines = new ArrayList<>();

        for (Order order : orders) {
            if (!order.getOrderId().equals(id)) {
                updatedLines.add(order.toFileString());
            }
        }

        Collections.reverse(updatedLines);
        FileUtil.overwriteFile(FILE_PATH, updatedLines);
    }

    private String generateOrderId() {
        int nextNumber = 1001;

        for (Order order : readOrdersWithoutNormalizing()) {
            int number = extractShortIdNumber(order.getOrderId(), "ORD");
            if (number >= nextNumber) {
                nextNumber = number + 1;
            }
        }

        return "ORD" + nextNumber;
    }

    private void normalizeLongOrderIdsAndMissingDates() {
        List<Order> orders = readOrdersWithoutNormalizing();
        List<String> updatedLines = new ArrayList<>();
        boolean changed = false;
        int nextShortNumber = 1001;

        for (Order order : orders) {
            String currentId = order.getOrderId();
            if (currentId == null || currentId.trim().isEmpty() || isLongTimestampId(currentId, "ORD")) {
                order.setOrderId("ORD" + nextShortNumber++);
                changed = true;
            } else {
                int existingNumber = extractShortIdNumber(currentId, "ORD");
                if (existingNumber >= nextShortNumber) {
                    nextShortNumber = existingNumber + 1;
                }
            }

            if (order.getOrderDate() == null || order.getOrderDate().trim().isEmpty()) {
                order.setOrderDate(LocalDate.now().toString());
                changed = true;
            }

            updatedLines.add(order.toFileString());
        }

        if (changed) {
            FileUtil.overwriteFile(FILE_PATH, updatedLines);
        }
    }

    private List<Order> readOrdersWithoutNormalizing() {
        List<String> lines = FileUtil.readLines(FILE_PATH);
        List<Order> orders = new ArrayList<>();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                orders.add(Order.fromFileString(line));
            }
        }

        return orders;
    }

    private boolean isLongTimestampId(String id, String prefix) {
        if (id == null || !id.startsWith(prefix)) {
            return true;
        }
        String numberPart = id.substring(prefix.length());
        return numberPart.length() > 5;
    }

    private int extractShortIdNumber(String id, String prefix) {
        if (id == null || !id.startsWith(prefix)) {
            return 0;
        }

        try {
            return Integer.parseInt(id.substring(prefix.length()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
