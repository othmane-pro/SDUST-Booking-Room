package edu.sdust.srb.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * JavaBean for one booking of a room for whole hours on one day.
 * Items in the session "booking cart" are Booking objects whose id is still null.
 */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";

    private String id;
    private String username;
    private String roomId;
    private LocalDate date;
    private int startHour;        // 8 = 08:00
    private int hours;            // 1..3
    private int people;
    private String purpose;
    private String note;
    private int total;            // yuan
    private String status = CONFIRMED;
    private LocalDateTime createdAt;

    public Booking() { }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public int getStartHour() { return startHour; }
    public void setStartHour(int startHour) { this.startHour = startHour; }

    public int getHours() { return hours; }
    public void setHours(int hours) { this.hours = hours; }

    public int getPeople() { return people; }
    public void setPeople(int people) { this.people = people; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /* ---- derived properties for the JSPs ---- */

    /** java.util.Date version of the booking day, for <fmt:formatDate>. */
    public Date getDateValue() {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /** java.util.Date version of createdAt, for <fmt:formatDate>. */
    public Date getCreatedValue() {
        return createdAt == null ? null : Date.from(createdAt.atZone(ZoneId.systemDefault()).toInstant());
    }

    public int getEndHour() { return startHour + hours; }

    public String getTimeRange() {
        return String.format("%02d:00 - %02d:00", startHour, startHour + hours);
    }

    public LocalDateTime getStart() { return date.atTime(startHour, 0); }

    /** Confirmed / Completed / Cancelled, as shown in the history table. */
    public String getDisplayStatus() {
        if (CANCELLED.equals(status)) return "Cancelled";
        if (date.atTime(getEndHour() % 24, 0).isBefore(LocalDateTime.now())) return "Completed";
        return "Confirmed";
    }

    /** A booking can be cancelled while it is confirmed and has not started yet. */
    public boolean isCancellable() {
        return CONFIRMED.equals(status) && getStart().isAfter(LocalDateTime.now());
    }

    /** True if this booking uses the same room for an overlapping time. */
    public boolean overlaps(String otherRoom, LocalDate otherDate, int otherStart, int otherHours) {
        return roomId.equals(otherRoom) && date.equals(otherDate)
                && startHour < otherStart + otherHours && otherStart < startHour + hours;
    }
}
