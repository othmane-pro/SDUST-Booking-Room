package edu.sdust.srb.util;

import edu.sdust.srb.dao.BookingDao;
import edu.sdust.srb.model.Booking;
import edu.sdust.srb.model.Room;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * The booking rules from the FAQ, checked on the server. The same rules run in
 * the browser (js/booking.js), but the server check is the one that counts.
 */
public final class BookingRules {
    public static final int MAX_HOURS = 3;
    public static final int DAYS_AHEAD = 7;

    private BookingRules() { }

    public static boolean isWeekend(LocalDate d) {
        return d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    /** 08:00 on weekdays, 09:00 at weekends. */
    public static int openHour(LocalDate d) { return isWeekend(d) ? 9 : 8; }

    /** 22:00 on weekdays, 20:00 at weekends. */
    public static int closeHour(LocalDate d) { return isWeekend(d) ? 20 : 22; }

    /**
     * Returns null when the slot can be booked, otherwise a message saying why not.
     * Checks, in order: room, date window, opening hours, length, capacity,
     * clashes with saved bookings, clashes with the user's other bookings and cart.
     */
    public static String check(Room room, LocalDate date, int start, int hours, int people,
                               String username, BookingDao bookings, List<Booking> cart) {
        if (room == null || !room.isActive()) return "This room cannot be booked.";
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) return "The date is in the past.";
        if (date.isAfter(today.plusDays(DAYS_AHEAD))) return "You can book at most " + DAYS_AHEAD + " days ahead.";
        if (hours < 1 || hours > MAX_HOURS) return "A booking lasts 1 to " + MAX_HOURS + " hours.";
        int open = openHour(date), close = closeHour(date);
        if (start < open || start + hours > close) {
            return String.format("The room is open %02d:00 - %02d:00 on this day.", open, close);
        }
        if (!date.atTime(start, 0).isAfter(LocalDateTime.now())) return "This start time has already passed.";
        if (people < 1 || people > room.getCapacity()) {
            return room.getCapacity() == 1 ? "This room is for one person only." : "This room holds at most " + room.getCapacity() + " people.";
        }
        for (Booking b : bookings.findActiveByRoomAndDate(room.getId(), date)) {
            if (b.overlaps(room.getId(), date, start, hours)) {
                return "The room is already booked " + b.getTimeRange() + ".";
            }
        }
        for (Booking b : bookings.findActiveByUserAndDate(username, date)) {
            if (b.getStartHour() < start + hours && start < b.getEndHour()) {
                return "You already have a booking " + b.getTimeRange() + " that day.";
            }
        }
        if (cart != null) {
            for (Booking b : cart) {
                if (b.getDate().equals(date) && b.getStartHour() < start + hours && start < b.getEndHour()) {
                    return "Your booking cart already has " + b.getRoomId() + " at " + b.getTimeRange() + ".";
                }
            }
        }
        return null;
    }
}
