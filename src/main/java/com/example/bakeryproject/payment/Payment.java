package com.example.bakeryproject.payment;

public class Payment {
    private String paymentId;
    private String orderId;
    private String customerName;
    private double amount;
    private String method;
    private String status;
    private String paymentDate;
    private String offerId;
    private String offerName;
    private double discountAmount;
    private double originalAmount;
    private double deliveryFee;

    public Payment() {}

    public Payment(String paymentId, String orderId, String customerName, double amount, String method, String status, String paymentDate) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.customerName = customerName;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.paymentDate = paymentDate;
    }

    public String toFileString() {
        return clean(paymentId) + "," + clean(orderId) + "," + clean(customerName) + "," + amount + "," + clean(method) + "," + clean(status) + "," + clean(paymentDate)
                + "," + clean(offerId) + "," + clean(offerName) + "," + discountAmount + "," + originalAmount + "," + deliveryFee;
    }

    public static Payment fromFileString(String line) {
        String[] data = line.split(",", -1);
        Payment payment = new Payment(
                data.length > 0 ? data[0] : "",
                data.length > 1 ? data[1] : "",
                data.length > 2 ? data[2] : "",
                data.length > 3 && !data[3].isEmpty() ? parseDouble(data[3]) : 0.0,
                data.length > 4 ? data[4] : "Cash On Delivery",
                data.length > 5 ? data[5] : "Pending",
                data.length > 6 ? data[6] : ""
        );
        payment.setOfferId(data.length > 7 ? data[7] : "");
        payment.setOfferName(data.length > 8 ? data[8] : "");
        payment.setDiscountAmount(data.length > 9 ? parseDouble(data[9]) : 0.0);
        payment.setOriginalAmount(data.length > 10 ? parseDouble(data[10]) : payment.getAmount());
        payment.setDeliveryFee(data.length > 11 ? parseDouble(data[11]) : 0.0);
        return payment;
    }

    private static String clean(String value) {
        return value == null ? "" : value.replace(",", " ").replace("\n", " ").replace("\r", " ").trim();
    }
    private static double parseDouble(String value) { try { return value == null || value.isEmpty() ? 0.0 : Double.parseDouble(value); } catch(Exception e) { return 0.0; } }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }
    public String getOfferId() { return offerId; }
    public void setOfferId(String offerId) { this.offerId = offerId; }
    public String getOfferName() { return offerName; }
    public void setOfferName(String offerName) { this.offerName = offerName; }
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    public double getOriginalAmount() { return originalAmount; }
    public void setOriginalAmount(double originalAmount) { this.originalAmount = originalAmount; }
    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }
}
