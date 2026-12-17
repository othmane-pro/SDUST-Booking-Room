package edu.sdust.srb.servlet;

import edu.sdust.srb.dao.DataStore;
import edu.sdust.srb.dao.RoomDao;
import edu.sdust.srb.model.Booking;
import edu.sdust.srb.model.Room;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin only (AuthFilter answers 403 to students).
 * GET  /admin[?edit=A102] : dashboard figures, room table and the add/edit form.
 * POST /admin             : saves the room from the form, then redirects.
 */
@WebServlet(name = "AdminServlet", urlPatterns = "/admin")
public class AdminServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private static final String[] IMAGES = {
        "library-building.jpg", "student-library.jpg", "campus-building.jpg",
        "student-reading.jpg", "campus-spring.jpg", "campus-gate.jpg"
    };

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Room edit = data().rooms().findById(req.getParameter("edit"));
        show(req, resp, edit, null);
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Room form, List<String> errors)
            throws ServletException, IOException {
        DataStore ds = data();
        LocalDate today = LocalDate.now();
        int todayCount = 0, activeCount = 0, revenue = 0;
        for (Booking b : ds.bookings().findAll()) {
            if (Booking.CANCELLED.equals(b.getStatus())) continue;
            activeCount++;
            revenue += b.getTotal();
            if (b.getDate().equals(today)) todayCount++;
        }
        List<Booking> recent = ds.bookings().findAll();
        req.setAttribute("rooms", ds.rooms().findAll());
        req.setAttribute("recent", recent.subList(0, Math.min(6, recent.size())));
        req.setAttribute("userCount", ds.users().count());
        req.setAttribute("todayCount", todayCount);
        req.setAttribute("activeCount", activeCount);
        req.setAttribute("revenue", revenue);
        req.setAttribute("form", form);
        req.setAttribute("errors", errors);
        req.setAttribute("images", IMAGES);
        req.setAttribute("buildings", ds.rooms().buildings());
        view(req, resp, "admin.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Room r = new Room();
        r.setId(param(req, "id").toUpperCase());
        r.setName(param(req, "name"));
        r.setType(param(req, "type"));
        r.setBuilding(param(req, "building"));
        r.setFloor(intParam(req, "floor", 0));
        r.setCapacity(intParam(req, "capacity", 0));
        r.setArea(intParam(req, "area", 0));
        r.setPrice(intParam(req, "price", -1));
        r.setFacilities(RoomDao.splitFacilities(param(req, "facilities")));
        r.setDescription(param(req, "description"));
        r.setImage(param(req, "image"));
        r.setActive(req.getParameter("active") != null);
        boolean isNew = "new".equals(param(req, "mode"));

        List<String> errors = new ArrayList<>();
        if (!r.getId().matches("[A-Z]\\d{3}")) errors.add("Room id must be one letter and three digits, e.g. C210.");
        if (isNew && data().rooms().findById(r.getId()) != null) errors.add("Room " + r.getId() + " already exists.");
        if (r.getName().length() < 3) errors.add("Enter a room name.");
        if (!List.of("booth", "group", "seminar").contains(r.getType())) errors.add("Choose a room type.");
        if (r.getBuilding().isEmpty()) errors.add("Enter a building.");
        if (r.getFloor() < 1 || r.getFloor() > 20) errors.add("Floor must be 1 to 20.");
        if (r.getCapacity() < 1 || r.getCapacity() > 50) errors.add("Capacity must be 1 to 50.");
        if (r.getArea() < 2) errors.add("Enter the area in m².");
        if (r.getPrice() < 0 || r.getPrice() > 500) errors.add("Price must be 0 to 500.");
        if (!List.of(IMAGES).contains(r.getImage())) errors.add("Choose a photo.");

        if (!errors.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("isNew", isNew);
            show(req, resp, r, errors);
            return;
        }
        data().rooms().save(r);
        flash(req, "ok", "Room " + r.getId() + (isNew ? " was added." : " was updated."));
        redirect(req, resp, "/admin");
    }
}
