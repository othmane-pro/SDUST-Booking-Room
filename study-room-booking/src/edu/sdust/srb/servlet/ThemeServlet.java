package edu.sdust.srb.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * POST /theme mode=dark|light : stores the colour theme in a cookie for one year,
 * then redirects back. header.jsp reads it with ${cookie.theme.value}.
 */
@WebServlet(name = "ThemeServlet", urlPatterns = "/theme")
public class ThemeServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String mode = "dark".equals(req.getParameter("mode")) ? "dark" : "light";
        Cookie c = new Cookie("theme", mode);
        c.setPath(req.getContextPath() + "/");
        c.setMaxAge(365 * 24 * 60 * 60);
        resp.addCookie(c);

        // Go back to the page the button was on, but only inside this application.
        String back = req.getParameter("back");
        if (back == null || !back.startsWith(req.getContextPath() + "/") || back.startsWith("//")) {
            back = req.getContextPath() + "/home";
        }
        resp.sendRedirect(back);
    }
}
