package edu.sdust.srb.servlet;

import edu.sdust.srb.dao.DataStore;
import edu.sdust.srb.model.Booking;
import edu.sdust.srb.model.Room;
import edu.sdust.srb.model.User;
import edu.sdust.srb.util.BookingRules;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * GET /api/availability?roomId=A102&date=2026-12-08[&start=14&hours=2&people=3]
 * Called by jQuery $.getJSON from the room page. Answers with JSON (not HTML):
 * the state of every hour of that day, and, when start/hours are given, whether
 * that slot can be booked. Status codes: 200 OK, 400 bad parameters, 404 unknown room.
 */
@WebServlet(name = "AvailabilityServlet", urlPatterns = "/api/availability")
public class AvailabilityServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");          // always fresh data
        PrintWriter out = resp.getWriter();
        DataStore ds = data();

        Room room = ds.rooms().findById(req.getParameter("roomId"));
        if (room == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\":\"Unknown room\"}");
            return;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(param(req, "date"));
        } catch (DateTimeParseException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Parameter date must look like 2026-12-08\"}");
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        List<Booking> cart = (user == null) ? null : BookingServlet.cart(session);
        List<Booking> taken = ds.bookings().findActiveByRoomAndDate(room.getId(), date);

        int open = BookingRules.openHour(date), close = BookingRules.closeHour(date);
        StringBuilder json = new StringBuilder();
        json.append("{\"roomId\":\"").append(room.getId()).append('"')
            .append(",\"date\":\"").append(date).append('"')
            .append(",\"open\":").append(open)
            .append(",\"close\":").append(close)
            .append(",\"price\":").append(room.getPrice())
            .append(",\"capacity\":").append(room.getCapacity())
            .append(",\"slots\":[");
        LocalDateTime now = LocalDateTime.now();
        for (int h = open; h < close; h++) {
            String state = "free";
            if (!date.atTime(h, 0).isAfter(now)) state = "past";
            for (Booking b : taken) if (h >= b.getStartHour() && h < b.getEndHour()) state = "taken";
            if (cart != null) {
                for (Booking b : cart) {
                    if (b.getRoomId().equals(room.getId()) && b.getDate().equals(date)
                            && h >= b.getStartHour() && h < b.getEndHour()) state = "cart";
                }
            }
            if (h > open) json.append(',');
            json.append("{\"hour\":").append(h).append(",\"state\":\"").append(state).append("\"}");
        }
        json.append(']');

        // Optional: check one slot with exactly the same rules as the real booking.
        if (req.getParameter("start") != null && req.getParameter("hours") != null) {
            int start = intParam(req, "start", -1);
            int hours = intParam(req, "hours", 0);
            int people = intParam(req, "people", 1);
            String problem = BookingRules.check(room, date, start, hours, people,
                    user == null ? "" : user.getUsername(), ds.bookings(), cart);
            json.append(",\"check\":{\"available\":").append(problem == null)
                .append(",\"message\":\"")
                .append(escape(problem == null
                        ? String.format("%s is free %02d:00 - %02d:00. Total ¥%d.",
                                room.getId(), start, start + hours, room.getPrice() * hours)
                        : problem))
                .append("\"}");
        }
        json.append('}');
        out.print(json);
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
