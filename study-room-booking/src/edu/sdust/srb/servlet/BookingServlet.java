package edu.sdust.srb.servlet;

import edu.sdust.srb.dao.DataStore;
import edu.sdust.srb.model.Booking;
import edu.sdust.srb.model.Room;
import edu.sdust.srb.model.User;
import edu.sdust.srb.util.BookingRules;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Protected by AuthFilter (login needed).
 * GET  /bookings                 : "My Bookings" page with the session booking cart and the history.
 * POST /bookings action=add      : check a slot and put it in the cart (session).
 * POST /bookings action=book     : check a slot and save it at once.
 * POST /bookings action=remove   : take one item out of the cart.
 * POST /bookings action=checkout : save every item of the cart.
 * POST /bookings action=cancel   : cancel one of my saved bookings.
 * Every successful POST ends with a redirect (Post/Redirect/Get), so reloading the
 * page never books twice.
 */
@WebServlet(name = "BookingServlet", urlPatterns = "/bookings")
public class BookingServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        DataStore ds = data();
        List<Booking> mine = ds.bookings().findByUser(user.getUsername());

        int upcoming = 0, monthHours = 0, cancelled = 0;
        YearMonth ym = YearMonth.now();
        for (Booking b : mine) {
            if (Booking.CANCELLED.equals(b.getStatus())) { cancelled++; continue; }
            if (b.isCancellable()) upcoming++;
            if (YearMonth.from(b.getDate()).equals(ym)) monthHours += b.getHours();
        }
        int cartTotal = 0;
        for (Booking b : cart(req.getSession())) cartTotal += b.getTotal();

        Map<String, Room> rooms = new HashMap<>();
        for (Room r : ds.rooms().findAll()) rooms.put(r.getId(), r);

        req.setAttribute("bookings", mine);
        req.setAttribute("roomsById", rooms);
        req.setAttribute("upcoming", upcoming);
        req.setAttribute("monthHours", monthHours);
        req.setAttribute("cancelled", cancelled);
        req.setAttribute("cartTotal", cartTotal);
        view(req, resp, "my-bookings.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        switch (action) {
            case "add":
            case "book":
                addOrBook(req, resp, "book".equals(action));
                break;
            case "remove":
                removeFromCart(req, resp);
                break;
            case "checkout":
                checkout(req, resp);
                break;
            case "cancel":
                cancel(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action.");   // 400
        }
    }

    @SuppressWarnings("unchecked")
    static List<Booking> cart(HttpSession session) {
        List<Booking> cart = (List<Booking>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    private void addOrBook(HttpServletRequest req, HttpServletResponse resp, boolean bookNow)
            throws ServletException, IOException {
        User user = currentUser(req);
        DataStore ds = data();
        Room room = ds.rooms().findById(req.getParameter("roomId"));
        if (room == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "No room with this id.");
            return;
        }
        LocalDate date;
        int start;
        try {
            date = LocalDate.parse(param(req, "date"));
            String[] hm = param(req, "start").split(":");
            start = Integer.parseInt(hm[0]);
            if (hm.length > 1 && Integer.parseInt(hm[1]) != 0) {
                fail(req, resp, room, HttpServletResponse.SC_BAD_REQUEST, "Bookings start on the hour (e.g. 14:00).");
                return;
            }
        } catch (DateTimeParseException | NumberFormatException e) {
            fail(req, resp, room, HttpServletResponse.SC_BAD_REQUEST, "Please choose a valid date and start time.");
            return;
        }
        int hours = intParam(req, "hours", 0);
        int people = intParam(req, "people", 0);

        List<Booking> cart = cart(req.getSession());
        String problem = BookingRules.check(room, date, start, hours, people, user.getUsername(), ds.bookings(), cart);
        if (problem != null) {
            fail(req, resp, room, HttpServletResponse.SC_CONFLICT, problem);                 // 409
            return;
        }

        Booking b = new Booking();
        b.setUsername(user.getUsername());
        b.setRoomId(room.getId());
        b.setDate(date);
        b.setStartHour(start);
        b.setHours(hours);
        b.setPeople(people);
        b.setPurpose(param(req, "purpose"));
        b.setNote(param(req, "note"));
        b.setTotal(room.getPrice() * hours);

        if (bookNow) {
            ds.bookings().add(b);
            flash(req, "ok", "Booked " + room.getName() + " (" + b.getId() + ").");
        } else {
            cart.add(b);
            flash(req, "ok", room.getName() + " " + b.getTimeRange() + " was added to your booking cart.");
        }
        redirect(req, resp, "/bookings");
    }

    /** Booking failed: show the room page again (forward), with the error and the right status code. */
    private void fail(HttpServletRequest req, HttpServletResponse resp, Room room, int status, String message)
            throws ServletException, IOException {
        resp.setStatus(status);
        req.setAttribute("error", message);
        RoomServlet.prepareRoomPage(req, room);
        view(req, resp, "booking.jsp");
    }

    private void removeFromCart(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Booking> cart = cart(req.getSession());
        int i = intParam(req, "index", -1);
        if (i >= 0 && i < cart.size()) {
            cart.remove(i);
            flash(req, "info", "The item was removed from your cart.");
        }
        redirect(req, resp, "/bookings");
    }

    private void checkout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        DataStore ds = data();
        List<Booking> cart = cart(req.getSession());
        List<String> saved = new ArrayList<>();
        List<String> failed = new ArrayList<>();
        // Check again: someone may have booked the same slot since it went into the cart.
        for (Booking b : new ArrayList<>(cart)) {
            Room room = ds.rooms().findById(b.getRoomId());
            String problem = BookingRules.check(room, b.getDate(), b.getStartHour(), b.getHours(), b.getPeople(),
                    user.getUsername(), ds.bookings(), null);
            if (problem == null) {
                ds.bookings().add(b);
                saved.add(b.getId());
                cart.remove(b);
            } else {
                failed.add(b.getRoomId() + " " + b.getTimeRange() + ": " + problem);
            }
        }
        if (failed.isEmpty()) {
            flash(req, "ok", saved.size() + " booking(s) confirmed: " + String.join(", ", saved) + ".");
        } else {
            flash(req, "error", "Some items could not be booked and stay in your cart. " + String.join(" ", failed));
        }
        redirect(req, resp, "/bookings");
    }

    private void cancel(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        String id = param(req, "id");
        if (data().bookings().cancel(id, user.getUsername())) {
            flash(req, "info", "Booking " + id + " was cancelled.");
        } else {
            flash(req, "error", "Booking " + id + " cannot be cancelled.");
        }
        redirect(req, resp, "/bookings");
    }
}
