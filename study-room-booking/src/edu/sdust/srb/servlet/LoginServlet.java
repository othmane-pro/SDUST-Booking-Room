package edu.sdust.srb.servlet;

import edu.sdust.srb.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * GET  /login : shows the form (forward to login.jsp).
 * POST /login : checks the password, stores the User in the HttpSession,
 *               writes or deletes the "Remember me" cookie, then redirects.
 */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    static final String REMEMBER_COOKIE = "rememberUser";
    private static final int SEVEN_DAYS = 7 * 24 * 60 * 60;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (currentUser(req) != null) {
            redirect(req, resp, "/home");
            return;
        }
        // ?next=/study-room-booking/room?id=A102 : where to go after logging in.
        // Only paths inside this application are accepted (no open redirect).
        String next = req.getParameter("next");
        if (next != null && next.startsWith(req.getContextPath() + "/") && !next.startsWith("//")) {
            req.getSession().setAttribute("next", next);
        }
        view(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = param(req, "username");
        String password = req.getParameter("password");
        String role = param(req, "role");

        if (username.isEmpty() || password == null || password.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);                 // 400
            req.setAttribute("error", "Please enter your ID and password.");
            view(req, resp, "login.jsp");
            return;
        }
        User user = data().users().authenticate(username, password);
        if (user == null || !user.getRole().equals(role.isEmpty() ? user.getRole() : role)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);                // 401
            req.setAttribute("error", user == null
                    ? "Wrong ID or password."
                    : "This account is not an " + ("admin".equals(role) ? "administrator" : "student") + " account.");
            view(req, resp, "login.jsp");                                       // forward keeps the typed values
            return;
        }

        // Session fixation protection: throw the old session away, start a new one.
        HttpSession old = req.getSession(false);
        Object next = old == null ? null : old.getAttribute("next");
        if (old != null) old.invalidate();
        HttpSession session = req.getSession(true);
        session.setAttribute("user", user);

        // "Remember me": keep the username (never the password) in a cookie for 7 days.
        Cookie c = new Cookie(REMEMBER_COOKIE, user.getUsername());
        c.setPath(req.getContextPath() + "/");
        c.setHttpOnly(true);
        c.setMaxAge(req.getParameter("remember") != null ? SEVEN_DAYS : 0);    // 0 deletes it
        resp.addCookie(c);

        flash(req, "ok", "Welcome back, " + user.getFullName() + "!");
        // Go back to the page that asked for a login (saved by AuthFilter), else to a default page.
        if (next instanceof String) {
            resp.sendRedirect((String) next);
        } else {
            redirect(req, resp, user.isAdmin() ? "/admin" : "/bookings");
        }
    }
}
