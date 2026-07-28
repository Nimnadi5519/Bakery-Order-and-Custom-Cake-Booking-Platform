package com.example.bakeryproject.order;

public class Order {
    private String orderId;
    private String customerName;
    private String cakeName;
    private int quantity;
    private double totalPrice;
    private String orderDate;
    private String status;
    private String deliveryLatitude;
    private String deliveryLongitude;
    private String deliveryLocationNote;
    private String deliveryLocationUpdatedAt;
    private String addressLine;
    private String city;
    private String phoneNumber;
    private String specialDeliveryNote;
    private String driverId;
    private String driverName;
    private double deliveryFee;
    private double deliveryDistanceKm;
    private String cancelRequestStatus;
    private String paymentMethod;
    private String paymentStatus;
    private String cardLast4;
    private String transactionId;

    public Order() {}

    public Order(String orderId, String customerName, String cakeName, int quantity, double totalPrice, String status) {
        this(orderId, customerName, cakeName, quantity, totalPrice, "", status);
    }

    public Order(String orderId, String customerName, String cakeName, int quantity, double totalPrice, String orderDate, String status) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.cakeName = cakeName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.orderDate = orderDate;
        this.status = status;
    }

    public String toFileString() {
        return clean(orderId) + "," + clean(customerName) + "," + clean(cakeName) + "," + quantity + "," + totalPrice + "," + clean(orderDate) + "," + clean(status)
                + "," + clean(deliveryLatitude) + "," + clean(deliveryLongitude) + "," + clean(deliveryLocationNote) + "," + clean(deliveryLocationUpdatedAt)
                + "," + clean(addressLine) + "," + clean(city) + "," + clean(phoneNumber) + "," + clean(specialDeliveryNote)
                + "," + clean(driverId) + "," + clean(driverName)
                + "," + deliveryFee + "," + deliveryDistanceKm + "," + clean(cancelRequestStatus)
                + "," + clean(paymentMethod) + "," + clean(paymentStatus) + "," + clean(cardLast4) + "," + clean(transactionId);
    }

    public static Order fromFileString(String line) {
        String[] data = line.split(",", -1);
        Order order;
        if (data.length == 6) {
            order = new Order(data[0], data[1], data[2], parseInt(data[3]), parseDouble(data[4]), "", data[5].isEmpty() ? "Pending" : data[5]);
            return order;
        }
        order = new Order(
                data.length > 0 ? data[0] : "",
                data.length > 1 ? data[1] : "",
                data.length > 2 ? data[2] : "",
                data.length > 3 ? parseInt(data[3]) : 0,
                data.length > 4 ? parseDouble(data[4]) : 0.0,
                data.length > 5 ? data[5] : "",
                data.length > 6 && !data[6].isEmpty() ? data[6] : "Pending"
        );
        order.setDeliveryLatitude(data.length > 7 ? data[7] : "");
        order.setDeliveryLongitude(data.length > 8 ? data[8] : "");
        order.setDeliveryLocationNote(data.length > 9 ? data[9] : "");
        order.setDeliveryLocationUpdatedAt(data.length > 10 ? data[10] : "");
        order.setAddressLine(data.length > 11 ? data[11] : "");
        order.setCity(data.length > 12 ? data[12] : "");
        order.setPhoneNumber(data.length > 13 ? data[13] : "");
        order.setSpecialDeliveryNote(data.length > 14 ? data[14] : "");
        order.setDriverId(data.length > 15 ? data[15] : "");
        order.setDriverName(data.length > 16 ? data[16] : "");
        order.setDeliveryFee(data.length > 17 ? parseDouble(data[17]) : 0.0);
        if (data.length > 19) {
            order.setDeliveryDistanceKm(parseDouble(data[18]));
            order.setCancelRequestStatus(data[19]);
            order.setPaymentMethod(data.length > 20 && !data[20].isEmpty() ? data[20] : "Cash on Delivery");
            order.setPaymentStatus(data.length > 21 && !data[21].isEmpty() ? data[21] : "COD Pending");
            order.setCardLast4(data.length > 22 ? data[22] : "");
            order.setTransactionId(data.length > 23 ? data[23] : "");
        } else {
            order.setDeliveryDistanceKm(0.0);
            order.setCancelRequestStatus(data.length > 18 ? data[18] : "");
            order.setPaymentMethod("Cash on Delivery");
            order.setPaymentStatus("COD Pending");
            order.setCardLast4("");
            order.setTransactionId("");
        }
        return order;
    }

    private static int parseInt(String value) { try { return value == null || value.isEmpty() ? 0 : Integer.parseInt(value); } catch (Exception e) { return 0; } }
    private static double parseDouble(String value) { try { return value == null || value.isEmpty() ? 0.0 : Double.parseDouble(value); } catch (Exception e) { return 0.0; } }
    private static String clean(String value) { return value == null ? "" : value.replace(",", " ").replace("\n", " ").replace("\r", " ").trim(); }

    public boolean canCancel() {
        return "Pending".equalsIgnoreCase(status) || "Confirmed".equalsIgnoreCase(status);
    }

    public boolean canRequestCancel() {
        if ("Cancelled".equalsIgnoreCase(status) || "Delivered".equalsIgnoreCase(status) || "Out for Delivery".equalsIgnoreCase(status)) return false;
        return cancelRequestStatus == null || cancelRequestStatus.trim().isEmpty() || "Rejected".equalsIgnoreCase(cancelRequestStatus);
    }

    public boolean hasPendingCancelRequest() {
        return "Requested".equalsIgnoreCase(cancelRequestStatus);
    }

    public double getItemTotal() { return Math.max(0, totalPrice - deliveryFee); }

    public boolean hasAssignedDriver() {
        return driverName != null && !driverName.trim().isEmpty();
    }

    public int getTrackingStep() { return trackingStep(status); }
    public int getTrackingPercent() { int step = getTrackingStep(); return step <= 0 ? 0 : Math.min(100, step * 25); }
    public String getTrackingMessage() {
        String safeStatus = status == null ? "Pending" : status.trim();
        if ("Pending".equalsIgnoreCase(safeStatus)) return "Your order has been received and is waiting for confirmation.";
        if ("Confirmed".equalsIgnoreCase(safeStatus)) return "Your order was confirmed by the bakery team.";
        if ("Preparing".equalsIgnoreCase(safeStatus) || "Baking".equalsIgnoreCase(safeStatus)) return "Your order is being prepared.";
        if ("Ready".equalsIgnoreCase(safeStatus) || "Out for Delivery".equalsIgnoreCase(safeStatus)) return "Your order is ready or on the way.";
        if ("Delivered".equalsIgnoreCase(safeStatus)) return "Your order has been delivered successfully.";
        if ("Cancelled".equalsIgnoreCase(safeStatus)) return "This order was cancelled. Please contact the bakery if you need help.";
        return "Your order status was updated by the admin.";
    }
    public boolean isTrackingDone(String stepName) { return !"Cancelled".equalsIgnoreCase(status) && getTrackingStep() >= trackingStep(stepName); }
    public boolean hasLiveDeliveryLocation() { return deliveryLatitude != null && !deliveryLatitude.trim().isEmpty() && deliveryLongitude != null && !deliveryLongitude.trim().isEmpty(); }
    public String getMapEmbedUrl() { return hasLiveDeliveryLocation() ? "https://maps.google.com/maps?q=" + deliveryLatitude.trim() + "," + deliveryLongitude.trim() + "&z=15&output=embed" : ""; }
    public String getGoogleMapsUrl() { return hasLiveDeliveryLocation() ? "https://www.google.com/maps?q=" + deliveryLatitude.trim() + "," + deliveryLongitude.trim() : "#"; }
    private static int trackingStep(String value) {
        if (value == null) return 1;
        switch (value.trim().toLowerCase()) {
            case "pending": return 1;
            case "confirmed": return 2;
            case "preparing": case "baking": return 3;
            case "ready": case "out for delivery": return 4;
            case "delivered": return 5;
            case "cancelled": return 0;
            default: return 1;
        }
    }

    public boolean isCardPayment() { return "Card Payment".equalsIgnoreCase(paymentMethod); }
    public String getPaymentDisplay() {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) return "Cash on Delivery";
        if (isCardPayment()) return "Card Payment";
        return paymentMethod;
    }

    public String getOrderId() { return orderId; } public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getCustomerName() { return customerName; } public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCakeName() { return cakeName; } public void setCakeName(String cakeName) { this.cakeName = cakeName; }
    public int getQuantity() { return quantity; } public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getTotalPrice() { return totalPrice; } public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public String getOrderDate() { return orderDate; } public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getDeliveryLatitude() { return deliveryLatitude; } public void setDeliveryLatitude(String deliveryLatitude) { this.deliveryLatitude = deliveryLatitude; }
    public String getDeliveryLongitude() { return deliveryLongitude; } public void setDeliveryLongitude(String deliveryLongitude) { this.deliveryLongitude = deliveryLongitude; }
    public String getDeliveryLocationNote() { return deliveryLocationNote; } public void setDeliveryLocationNote(String deliveryLocationNote) { this.deliveryLocationNote = deliveryLocationNote; }
    public String getDeliveryLocationUpdatedAt() { return deliveryLocationUpdatedAt; } public void setDeliveryLocationUpdatedAt(String deliveryLocationUpdatedAt) { this.deliveryLocationUpdatedAt = deliveryLocationUpdatedAt; }
    public String getAddressLine() { return addressLine; } public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public String getCity() { return city; } public void setCity(String city) { this.city = city; }
    public String getPhoneNumber() { return phoneNumber; } public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getSpecialDeliveryNote() { return specialDeliveryNote; } public void setSpecialDeliveryNote(String specialDeliveryNote) { this.specialDeliveryNote = specialDeliveryNote; }
    public String getDriverId() { return driverId; } public void setDriverId(String driverId) { this.driverId = driverId; }
    public String getDriverName() { return driverName; } public void setDriverName(String driverName) { this.driverName = driverName; }
    public double getDeliveryFee() { return deliveryFee; } public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }
    public double getDeliveryDistanceKm() { return deliveryDistanceKm; } public void setDeliveryDistanceKm(double deliveryDistanceKm) { this.deliveryDistanceKm = deliveryDistanceKm; }
    public String getCancelRequestStatus() { return cancelRequestStatus; } public void setCancelRequestStatus(String cancelRequestStatus) { this.cancelRequestStatus = cancelRequestStatus; }
    public String getPaymentMethod() { return paymentMethod; } public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; } public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getCardLast4() { return cardLast4; } public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
    public String getTransactionId() { return transactionId; } public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
}
