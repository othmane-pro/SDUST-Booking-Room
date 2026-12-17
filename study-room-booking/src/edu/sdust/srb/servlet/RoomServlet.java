package edu.sdust.srb.servlet;

import edu.sdust.srb.dao.DataStore;
import edu.sdust.srb.model.Booking;
import edu.sdust.srb.model.Room;
import edu.sdust.srb.util.BookingRules;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GET /rooms          : list of rooms, filtered by the GET parameters of the filter form
 *                       (GET is right here: it only reads data and the URL can be bookmarked).
 * GET /room?id=A102   : details of one room with the booking form. Also remembers the
 *                       room in the "lastRoom" cookie. Unknown id = HTTP 404.
 */
@WebServlet(name = "RoomServlet", urlPatterns = {"/rooms", "/room"})
public class RoomServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    static final String LAST_ROOM_COOKIE = "lastRoom";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/room".equals(req.getServletPath())) {
            showRoom(req, resp);
        } else {
            listRooms(req, resp);
        }
    }

    private void listRooms(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        DataStore ds = data();
        String[] types = nonBlank(req.getParameterValues("type"));
        String[] facilities = nonBlank(req.getParameterValues("f"));
        List<Room> rooms = ds.rooms().search(param(req, "q"), param(req, "building"), types, facilities,
                intParam(req, "price", 0), intParam(req, "people", 0), param(req, "sort"));

        req.setAttribute("rooms", rooms);
        req.setAttribute("buildings", ds.rooms().buildings());
        req.setAttribute("freeToday", freeHoursToday(ds));
        // Sets make it easy for c:if to re-tick the checkboxes the user chose.
        req.setAttribute("typeSel", types == null ? List.of() : List.of(types));
        req.setAttribute("facSel", facilities == null ? List.of() : List.of(facilities));
        view(req, resp, "rooms.jsp");
    }

    private void showRoom(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Room room = data().rooms().findById(req.getParameter("id"));
        if (room == null || !room.isActive()) {
            // A "lastRoom" cookie may name a room that was closed or removed: delete it,
            // so the "Book a Room" menu link goes back to the room list.
            String id = req.getParameter("id");
            if (id != null && id.equals(cookieValue(req, LAST_ROOM_COOKIE))) {
                Cookie gone = new Cookie(LAST_ROOM_COOKIE, "");
                gone.setPath(req.getContextPath() + "/");
                gone.setMaxAge(0);                                                       // delete it
                resp.addCookie(gone);
            }
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "No room with this id.");   // 404 -> error.jsp
            return;
        }
        Cookie c = new Cookie(LAST_ROOM_COOKIE, room.getId());
        c.setPath(req.getContextPath() + "/");
        c.setMaxAge(30 * 24 * 60 * 60);                                                // 30 days
        resp.addCookie(c);

        prepareRoomPage(req, room);
        view(req, resp, "booking.jsp");
    }

    /** Drops empty values, e.g. type= from the "Any type" option on the home page. */
    private static String[] nonBlank(String[] values) {
        if (values == null) return null;
        List<String> out = new java.util.ArrayList<>();
        for (String v : values) if (v != null && !v.isBlank()) out.add(v);
        return out.isEmpty() ? null : out.toArray(new String[0]);
    }

    /** Request attributes needed by booking.jsp (also used by BookingServlet when a booking fails). */
    static void prepareRoomPage(HttpServletRequest req, Room room) {
        LocalDate today = LocalDate.now();
        req.setAttribute("room", room);
        req.setAttribute("today", today.toString());
        req.setAttribute("maxDate", today.plusDays(BookingRules.DAYS_AHEAD).toString());
        req.setAttribute("maxHours", BookingRules.MAX_HOURS);
    }

    /** Room id -> number of hours that can still be booked today. */
    static Map<String, Integer> freeHoursToday(DataStore ds) {
        LocalDate today = LocalDate.now();
        int from = Math.max(BookingRules.openHour(today), LocalDateTime.now().getHour() + 1);
        int close = BookingRules.closeHour(today);
        Map<String, Integer> free = new HashMap<>();
        for (Room r : ds.rooms().findAll()) {
            int n = 0;
            for (int h = from; h < close; h++) {
                boolean taken = false;
                for (Booking b : ds.bookings().findActiveByRoomAndDate(r.getId(), today)) {
                    if (h >= b.getStartHour() && h < b.getEndHour()) taken = true;
                }
                if (!taken) n++;
            }
            free.put(r.getId(), n);
        }
        return free;
    }
}
