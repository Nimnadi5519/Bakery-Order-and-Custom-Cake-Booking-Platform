package com.example.bakeryproject.custombooking;

public class CustomBooking {
    private String bookingId;
    private String customerName;
    private String cakeSize;
    private String cakeFlavor;
    private String designDescription;
    private String date;
    private String status;
    private String addressLine;
    private String city;
    private String phoneNumber;
    private String specialDeliveryNote;
    private String deliveryLatitude;
    private String deliveryLongitude;
    private double deliveryDistanceKm;
    private double deliveryFee;
    private double totalPrice;

    public CustomBooking() {
    }

    public CustomBooking(String bookingId, String customerName, String cakeSize, String cakeFlavor,
                         String designDescription, String date, String status) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.cakeSize = cakeSize;
        this.cakeFlavor = cakeFlavor;
        this.designDescription = designDescription;
        this.date = date;
        this.status = status;
    }

    public String toFileString() {
        return clean(bookingId) + "," + clean(customerName) + "," + clean(cakeSize) + "," + clean(cakeFlavor) + "," +
                clean(designDescription) + "," + clean(date) + "," + clean(status) + "," +
                clean(addressLine) + "," + clean(city) + "," + clean(phoneNumber) + "," + clean(specialDeliveryNote) + "," +
                clean(deliveryLatitude) + "," + clean(deliveryLongitude) + "," + deliveryDistanceKm + "," + deliveryFee + "," + totalPrice;
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", " ").replace("\n", " ").replace("\r", " ").trim();
    }

    public static CustomBooking fromFileString(String line) {
        String[] data = line.split(",", -1);
        String[] safeData = new String[16];
        for (int i = 0; i < safeData.length; i++) {
            safeData[i] = i < data.length ? data[i] : "";
        }

        CustomBooking booking = new CustomBooking(safeData[0], safeData[1], safeData[2], safeData[3], safeData[4], safeData[5], safeData[6]);
        booking.setAddressLine(safeData[7]);
        booking.setCity(safeData[8]);
        booking.setPhoneNumber(safeData[9]);
        booking.setSpecialDeliveryNote(safeData[10]);
        booking.setDeliveryLatitude(safeData[11]);
        booking.setDeliveryLongitude(safeData[12]);
        booking.setDeliveryDistanceKm(parseDouble(safeData[13]));
        booking.setDeliveryFee(parseDouble(safeData[14]));
        booking.setTotalPrice(parseDouble(safeData[15]));
        return booking;
    }

    private static double parseDouble(String value) {
        try {
            return value == null || value.trim().isEmpty() ? 0.0 : Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    public boolean hasDeliveryLocation() {
        return deliveryLatitude != null && !deliveryLatitude.trim().isEmpty()
                && deliveryLongitude != null && !deliveryLongitude.trim().isEmpty();
    }

    public String getGoogleMapsUrl() {
        return hasDeliveryLocation() ? "https://www.google.com/maps?q=" + deliveryLatitude.trim() + "," + deliveryLongitude.trim() : "#";
    }

    public int getTrackingStep() { return trackingStep(status); }

    public int getTrackingPercent() {
        int step = getTrackingStep();
        return step <= 0 ? 0 : Math.min(100, step * 25);
    }

    public String getTrackingMessage() {
        String safeStatus = status == null ? "Pending" : status.trim();
        if ("Pending".equalsIgnoreCase(safeStatus)) return "Your custom cake booking has been received and is waiting for bakery confirmation.";
        if ("Approved".equalsIgnoreCase(safeStatus) || "Confirmed".equalsIgnoreCase(safeStatus)) return "Your custom cake booking was approved by the bakery team.";
        if ("Preparing".equalsIgnoreCase(safeStatus) || "Baking".equalsIgnoreCase(safeStatus)) return "Your custom cake is being prepared.";
        if ("Ready".equalsIgnoreCase(safeStatus) || "Out for Delivery".equalsIgnoreCase(safeStatus)) return "Your custom cake is ready or on the way.";
        if ("Completed".equalsIgnoreCase(safeStatus) || "Delivered".equalsIgnoreCase(safeStatus)) return "Your custom cake booking has been completed successfully.";
        if ("Cancelled".equalsIgnoreCase(safeStatus)) return "This custom cake booking was cancelled.";
        return "Your booking status was updated by the bakery team.";
    }

    public boolean isTrackingDone(String stepName) {
        return !"Cancelled".equalsIgnoreCase(status) && getTrackingStep() >= trackingStep(stepName);
    }

    private static int trackingStep(String value) {
        if (value == null) return 1;
        switch (value.trim().toLowerCase()) {
            case "pending": return 1;
            case "approved":
            case "confirmed": return 2;
            case "preparing":
            case "baking": return 3;
            case "ready":
            case "out for delivery": return 4;
            case "completed":
            case "delivered": return 5;
            case "cancelled": return 0;
            default: return 1;
        }
    }

    public double getCustomerTotal() {
        return totalPrice > 0 ? totalPrice + deliveryFee : 0.0;
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCakeSize() { return cakeSize; }
    public void setCakeSize(String cakeSize) { this.cakeSize = cakeSize; }
    public String getCakeFlavor() { return cakeFlavor; }
    public void setCakeFlavor(String cakeFlavor) { this.cakeFlavor = cakeFlavor; }
    public String getDesignDescription() { return designDescription; }
    public void setDesignDescription(String designDescription) { this.designDescription = designDescription; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getSpecialDeliveryNote() { return specialDeliveryNote; }
    public void setSpecialDeliveryNote(String specialDeliveryNote) { this.specialDeliveryNote = specialDeliveryNote; }
    public String getDeliveryLatitude() { return deliveryLatitude; }
    public void setDeliveryLatitude(String deliveryLatitude) { this.deliveryLatitude = deliveryLatitude; }
    public String getDeliveryLongitude() { return deliveryLongitude; }
    public void setDeliveryLongitude(String deliveryLongitude) { this.deliveryLongitude = deliveryLongitude; }
    public double getDeliveryDistanceKm() { return deliveryDistanceKm; }
    public void setDeliveryDistanceKm(double deliveryDistanceKm) { this.deliveryDistanceKm = deliveryDistanceKm; }
    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
}
