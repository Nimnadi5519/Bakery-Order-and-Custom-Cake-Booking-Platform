package com.example.bakeryproject.custombooking;

import com.example.bakeryproject.common.FileUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class CustomBookingService {

    private final String FILE_PATH = "src/main/resources/data/custom_bookings.txt";

    public void addBooking(CustomBooking booking) {
        normalizeLongAndMissingBookingIds();

        if (booking.getBookingId() == null || booking.getBookingId().trim().isEmpty()) {
            booking.setBookingId(generateBookingId());
        }

        if (booking.getStatus() == null || booking.getStatus().isEmpty()) {
            booking.setStatus("Pending");
        }

        FileUtil.saveLine(FILE_PATH, booking.toFileString());
    }

    public List<CustomBooking> getAllBookings() {
        normalizeLongAndMissingBookingIds();

        List<String> lines = FileUtil.readLines(FILE_PATH);
        List<CustomBooking> bookings = new ArrayList<>();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                bookings.add(CustomBooking.fromFileString(line));
            }
        }

        Collections.reverse(bookings);
        return bookings;
    }

    public List<CustomBooking> getBookingsByCustomerName(String customerName) {
        List<CustomBooking> customerBookings = new ArrayList<>();

        if (customerName == null) {
            return customerBookings;
        }

        for (CustomBooking booking : getAllBookings()) {
            if (customerName.equalsIgnoreCase(booking.getCustomerName())) {
                customerBookings.add(booking);
            }
        }

        return customerBookings;
    }

    public CustomBooking findBookingById(String id) {
        for (CustomBooking booking : getAllBookings()) {
            if (booking.getBookingId().equals(id)) {
                return booking;
            }
        }

        return null;
    }

    public void updateBooking(CustomBooking updatedBooking) {
        List<CustomBooking> bookings = getAllBookings();
        List<String> updatedLines = new ArrayList<>();

        updatedLines.add(updatedBooking.toFileString());
        for (CustomBooking booking : bookings) {
            if (!booking.getBookingId().equals(updatedBooking.getBookingId())) {
                updatedLines.add(booking.toFileString());
            }
        }

        Collections.reverse(updatedLines);
        FileUtil.overwriteFile(FILE_PATH, updatedLines);
    }


    public void updateAdminBookingStatus(CustomBooking updatedBooking) {
        CustomBooking existingBooking = findBookingById(updatedBooking.getBookingId());

        if (existingBooking == null) {
            return;
        }

        existingBooking.setStatus(updatedBooking.getStatus());
        existingBooking.setTotalPrice(updatedBooking.getTotalPrice());
        updateBooking(existingBooking);
    }

    public void updateCustomerBooking(CustomBooking updatedBooking, String customerName) {
        CustomBooking existingBooking = findBookingById(updatedBooking.getBookingId());

        if (existingBooking == null || !isOwner(existingBooking, customerName)) {
            return;
        }

        updatedBooking.setCustomerName(existingBooking.getCustomerName());
        updatedBooking.setStatus(existingBooking.getStatus());
        updatedBooking.setTotalPrice(existingBooking.getTotalPrice());
        double distanceKm = calculateDistanceFromCoordinates(updatedBooking.getDeliveryLatitude(), updatedBooking.getDeliveryLongitude());
        updatedBooking.setDeliveryDistanceKm(distanceKm);
        updatedBooking.setDeliveryFee(calculateDeliveryFee(distanceKm));
        updateBooking(updatedBooking);
    }

    public boolean isOwner(CustomBooking booking, String customerName) {
        return booking != null
                && customerName != null
                && customerName.equalsIgnoreCase(booking.getCustomerName());
    }

    public boolean cancelBookingAsCustomer(String id, String customerName) {
        CustomBooking booking = findBookingById(id);
        if (!isOwner(booking, customerName)) {
            return false;
        }
        if (booking.getStatus() == null || !"Pending".equalsIgnoreCase(booking.getStatus())) {
            return false;
        }
        booking.setStatus("Cancelled");
        updateBooking(booking);
        return true;
    }

    public double calculateDistanceFromCoordinates(String latitude, String longitude) {
        double lat = parseDouble(latitude);
        double lon = parseDouble(longitude);
        if (lat == 0.0 || lon == 0.0) {
            return 0.0;
        }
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

    public double calculateDeliveryFee(double distanceKm) {
        if (distanceKm <= 0) {
            return 0.0;
        }
        if (distanceKm <= 1) {
            return 100.0;
        }
        return 100.0 + Math.ceil(distanceKm - 1) * 50.0;
    }

    private double parseDouble(String value) {
        try {
            return value == null || value.trim().isEmpty() ? 0.0 : Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    public void deleteBooking(String id) {
        List<CustomBooking> bookings = getAllBookings();
        List<String> updatedLines = new ArrayList<>();

        for (CustomBooking booking : bookings) {
            if (!booking.getBookingId().equals(id)) {
                updatedLines.add(booking.toFileString());
            }
        }

        Collections.reverse(updatedLines);
        FileUtil.overwriteFile(FILE_PATH, updatedLines);
    }

    private String generateBookingId() {
        int nextNumber = 1001;

        for (CustomBooking booking : readBookingsWithoutNormalizing()) {
            int number = extractShortIdNumber(booking.getBookingId(), "CBK");
            if (number >= nextNumber) {
                nextNumber = number + 1;
            }
        }

        return "CBK" + nextNumber;
    }

    private void normalizeLongAndMissingBookingIds() {
        List<CustomBooking> bookings = readBookingsWithoutNormalizing();
        List<String> updatedLines = new ArrayList<>();
        boolean changed = false;
        int nextShortNumber = 1001;

        for (CustomBooking booking : bookings) {
            String currentId = booking.getBookingId();

            if (currentId == null || currentId.trim().isEmpty() || isLongTimestampId(currentId, "CBK")) {
                booking.setBookingId("CBK" + nextShortNumber++);
                changed = true;
            } else {
                int existingNumber = extractShortIdNumber(currentId, "CBK");
                if (existingNumber >= nextShortNumber) {
                    nextShortNumber = existingNumber + 1;
                }
            }

            updatedLines.add(booking.toFileString());
        }

        if (changed) {
            FileUtil.overwriteFile(FILE_PATH, updatedLines);
        }
    }

    private List<CustomBooking> readBookingsWithoutNormalizing() {
        List<String> lines = FileUtil.readLines(FILE_PATH);
        List<CustomBooking> bookings = new ArrayList<>();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                bookings.add(CustomBooking.fromFileString(line));
            }
        }

        return bookings;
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
