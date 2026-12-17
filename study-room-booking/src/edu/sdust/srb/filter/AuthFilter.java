package edu.sdust.srb.filter;

import edu.sdust.srb.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Runs before the protected servlets (the url-patterns are in web.xml).
 * - Not logged in      : remember the page (GET only) and redirect to /login (302).
 * - Logged in, but not admin, on an admin page : 403 Forbidden.
 * - Otherwise          : let the request continue down the chain.
 * Also tells the browser not to cache protected pages, so the Back button
 * does not show them again after logout.
 */
public class AuthFilter implements Filter {
    private String adminPrefix;

    @Override
    public void init(FilterConfig config) {
        adminPrefix = config.getInitParameter("adminPrefix");   // "/admin", from web.xml
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");

        if (user == null) {
            if ("GET".equals(req.getMethod())) {
                String next = req.getRequestURI() + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
                req.getSession(true).setAttribute("next", next);
            }
            req.getSession(true).setAttribute("flash", new String[] {"info", "Please log in to continue."});
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (req.getServletPath().startsWith(adminPrefix) && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Only administrators can open this page.");
            return;
        }
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        chain.doFilter(request, response);
    }
}
