package edu.sdust.srb.servlet;

import edu.sdust.srb.dao.DataStore;
import edu.sdust.srb.model.Booking;
import edu.sdust.srb.model.Room;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** GET /home : the start page (index.jsp forwards here). Puts the popular rooms and figures in the request. */
@WebServlet(name = "HomeServlet", urlPatterns = "/home")
public class HomeServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        DataStore ds = data();
        List<Room> rooms = ds.rooms().search(null, null, null, null, 0, 0, null);

        // "Most booked": count the confirmed bookings of each room.
        Map<String, Integer> count = new HashMap<>();
        int thisMonth = 0;
        YearMonth ym = YearMonth.now();
        for (Booking b : ds.bookings().findAll()) {
            if (Booking.CANCELLED.equals(b.getStatus())) continue;
            count.merge(b.getRoomId(), 1, Integer::sum);
            if (YearMonth.from(b.getDate()).equals(ym)) thisMonth++;
        }
        rooms.sort((a, b) -> count.getOrDefault(b.getId(), 0) - count.getOrDefault(a.getId(), 0));

        req.setAttribute("popular", rooms.subList(0, Math.min(4, rooms.size())));
        req.setAttribute("roomCount", rooms.size());
        req.setAttribute("buildingCount", ds.rooms().buildings().size());
        req.setAttribute("buildings", ds.rooms().buildings());
        req.setAttribute("monthBookings", thisMonth);
        req.setAttribute("freeToday", RoomServlet.freeHoursToday(ds));
        Room lastRoom = ds.rooms().findById(cookieValue(req, RoomServlet.LAST_ROOM_COOKIE));
        if (lastRoom != null && lastRoom.isActive()) {                  // closed rooms cannot be booked
            req.setAttribute("lastRoomObj", lastRoom);
        }
        req.setAttribute("today", LocalDate.now().toString());
        view(req, resp, "home.jsp");
    }

}
