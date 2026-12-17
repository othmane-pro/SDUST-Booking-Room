package edu.sdust.srb.servlet;

import edu.sdust.srb.model.User;
import edu.sdust.srb.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * GET  /register : shows the sign-up form.
 * POST /register : validates again on the server (the browser checks can be
 *                  bypassed), saves the user to users.csv, then redirects to /login.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
public class RegisterServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        view(req, resp, "register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = param(req, "username");
        String fullName = param(req, "fullName");
        String email = param(req, "email");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        List<String> errors = new ArrayList<>();
        if (!username.matches("\\d{12}")) errors.add("The student ID must have exactly 12 digits.");
        if (fullName.length() < 2 || fullName.length() > 40) errors.add("Enter your full name (2-40 characters).");
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}")) errors.add("Enter a valid e-mail address.");
        if (password == null || password.length() < 6) errors.add("The password needs at least 6 characters.");
        else if (!password.equals(confirm)) errors.add("The two passwords are not the same.");

        if (errors.isEmpty()) {
            User u = new User(username, PasswordUtil.hash(username, password), fullName, email, User.ROLE_STUDENT);
            if (!data().users().add(u)) {
                resp.setStatus(HttpServletResponse.SC_CONFLICT);                // 409
                errors.add("An account with this student ID already exists.");
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);                 // 400
        }

        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            view(req, resp, "register.jsp");
            return;
        }
        // Log the new user in at once, in a fresh session (same as LoginServlet).
        User user = data().users().findByUsername(username);
        HttpSession old = req.getSession(false);
        Object next = old == null ? null : old.getAttribute("next");
        if (old != null) old.invalidate();
        HttpSession session = req.getSession(true);
        session.setAttribute("user", user);
        flash(req, "ok", "Welcome, " + user.getFullName() + "! Your account was created and you are logged in.");
        if (next instanceof String) {
            resp.sendRedirect((String) next);                                   // back to the room page
        } else {
            redirect(req, resp, "/rooms");                                      // Post/Redirect/Get
        }
    }
}
