package edu.sdust.srb.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * POST /logout : invalidates the session (user + booking cart are gone) and
 * redirects to the login page. Only POST is allowed, because logging out changes
 * server state; a GET request gets HTTP 405 from HttpServlet's default doGet.
 * The "Remember me" cookie is kept on purpose, so the ID is still filled in.
 */
@WebServlet(name = "LogoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirect(req, resp, "/login?loggedOut=1");
    }
}
