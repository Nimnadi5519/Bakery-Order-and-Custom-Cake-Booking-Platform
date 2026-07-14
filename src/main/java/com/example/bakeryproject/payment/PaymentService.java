package com.example.bakeryproject.payment;

import com.example.bakeryproject.common.FileUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {
    private final String FILE_PATH = "src/main/resources/data/payments.txt";

    public Payment addPayment(Payment payment) {
        if (payment.getPaymentId() == null || payment.getPaymentId().trim().isEmpty()) {
            payment.setPaymentId(generatePaymentId());
        }
        if (payment.getPaymentDate() == null || payment.getPaymentDate().trim().isEmpty()) {
            payment.setPaymentDate(LocalDate.now().toString());
        }
        if (payment.getStatus() == null || payment.getStatus().trim().isEmpty()) {
            payment.setStatus("Pending");
        }
        FileUtil.saveLine(FILE_PATH, payment.toFileString());
        return payment;
    }

    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        for (String line : FileUtil.readLines(FILE_PATH)) {
            if (!line.trim().isEmpty()) payments.add(Payment.fromFileString(line));
        }
        Collections.reverse(payments);
        return payments;
    }

    public List<Payment> searchPayments(String keyword, String status) {
        List<Payment> result = new ArrayList<>();
        String q = keyword == null ? "" : keyword.toLowerCase().trim();
        String s = status == null ? "" : status.trim();
        for (Payment p : getAllPayments()) {
            boolean matchesKeyword = q.isEmpty()
                    || safe(p.getPaymentId()).contains(q)
                    || safe(p.getOrderId()).contains(q)
                    || safe(p.getCustomerName()).contains(q)
                    || safe(p.getMethod()).contains(q);
            boolean matchesStatus = s.isEmpty() || safe(p.getStatus()).equalsIgnoreCase(s);
            if (matchesKeyword && matchesStatus) result.add(p);
        }
        return result;
    }

    public Payment findPaymentById(String id) {
        for (Payment p : getAllPayments()) {
            if (p.getPaymentId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    public Payment findLatestByOrderId(String orderId) {
        for (Payment p : getAllPayments()) {
            if (p.getOrderId().equalsIgnoreCase(orderId)) return p;
        }
        return null;
    }

    public void updateStatus(String paymentId, String status) {
        List<Payment> payments = getAllPayments();
        List<String> updatedLines = new ArrayList<>();
        for (Payment p : payments) {
            if (p.getPaymentId().equals(paymentId)) p.setStatus(status);
            updatedLines.add(p.toFileString());
        }
        Collections.reverse(updatedLines);
        FileUtil.overwriteFile(FILE_PATH, updatedLines);
    }

    public void updateStatusByOrderId(String orderId, String status) {
        List<Payment> payments = getAllPayments();
        List<String> updatedLines = new ArrayList<>();
        for (Payment p : payments) {
            if (p.getOrderId() != null && p.getOrderId().equalsIgnoreCase(orderId)) {
                p.setStatus(status);
            }
            updatedLines.add(p.toFileString());
        }
        Collections.reverse(updatedLines);
        FileUtil.overwriteFile(FILE_PATH, updatedLines);
    }

    public String getPaymentStatusByOrderId(String orderId) {
        Payment payment = findLatestByOrderId(orderId);
        return payment == null ? "Not Paid" : payment.getStatus();
    }

    public Map<String, String> getPaymentStatusMapByOrderIds(List<String> orderIds) {
        Map<String, String> map = new HashMap<>();
        for (String orderId : orderIds) map.put(orderId, getPaymentStatusByOrderId(orderId));
        return map;
    }

    public int getOfferUsageCount(String offerId) {
        int count = 0;
        if (offerId == null) return 0;
        for (Payment p : getAllPayments()) if (offerId.equalsIgnoreCase(p.getOfferId())) count++;
        return count;
    }

    public double getOfferDiscountTotal(String offerId) {
        double total = 0.0;
        if (offerId == null) return 0.0;
        for (Payment p : getAllPayments()) if (offerId.equalsIgnoreCase(p.getOfferId())) total += p.getDiscountAmount();
        return total;
    }

    public double getTotalPaidIncome() {
        double total = 0.0;
        for (Payment p : getAllPayments()) {
            if ("Paid".equalsIgnoreCase(p.getStatus())) total += p.getAmount();
        }
        return total;
    }

    private String generatePaymentId() {
        int next = 1001;
        for (Payment p : getAllPayments()) {
            if (p.getPaymentId() != null && p.getPaymentId().matches("PAY\\d+")) {
                int n = Integer.parseInt(p.getPaymentId().substring(3));
                if (n >= next) next = n + 1;
            }
        }
        return "PAY" + next;
    }

    private String safe(String value) { return value == null ? "" : value.toLowerCase(); }
}
