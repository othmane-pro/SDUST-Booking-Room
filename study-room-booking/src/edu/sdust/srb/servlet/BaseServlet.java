package edu.sdust.srb.servlet;

import edu.sdust.srb.dao.DataStore;
import edu.sdust.srb.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/** Small helpers shared by all servlets of the application. */
public abstract class BaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;


    protected DataStore data() { return DataStore.get(getServletContext()); }

    /** Server-side forward to a JSP under WEB-INF/views (the URL in the browser does not change). */
    protected void view(HttpServletRequest req, HttpServletResponse resp, String jsp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + jsp).forward(req, resp);
    }

    /** Client-side redirect (HTTP 302): the browser makes a new GET request. */
    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** The logged-in user, or null. getSession(false) does not create a new session. */
    protected User currentUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (User) s.getAttribute("user");
    }

    /** One-time message shown on the next page and then removed (see header.jsp). */
    protected void flash(HttpServletRequest req, String type, String text) {
        req.getSession().setAttribute("flash", new String[] {type, text});
    }

    protected static int intParam(HttpServletRequest req, String name, int fallback) {
        try {
            return Integer.parseInt(req.getParameter(name).trim());
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    protected static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    protected static String cookieValue(HttpServletRequest req, String name) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if (c.getName().equals(name)) return c.getValue();
        }
        return null;
    }
}
