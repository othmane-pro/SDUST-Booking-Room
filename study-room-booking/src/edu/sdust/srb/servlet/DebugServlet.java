package edu.sdust.srb.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GET or POST /debug : the "About / Debug" page. Shows what the server received:
 * request line, request headers, parameters, cookies and the HttpSession.
 * The page has one form for GET and one for POST, so the difference can be seen.
 */
@WebServlet(name = "DebugServlet", urlPatterns = "/debug")
public class DebugServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp);
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, String> headers = new LinkedHashMap<>();
        for (String name : Collections.list(req.getHeaderNames())) {
            headers.put(name, req.getHeader(name));
        }
        req.setAttribute("headers", headers);

        Map<String, String> info = new LinkedHashMap<>();
        info.put("Method", req.getMethod());
        info.put("Request URI", req.getRequestURI());
        info.put("Query string", req.getQueryString() == null ? "(none)" : req.getQueryString());
        info.put("Protocol", req.getProtocol());
        info.put("Scheme", req.getScheme());
        info.put("Server", req.getServerName() + ":" + req.getServerPort());
        info.put("Context path", req.getContextPath());
        info.put("Servlet path", req.getServletPath());
        info.put("Remote address", req.getRemoteAddr());
        info.put("Character encoding", String.valueOf(req.getCharacterEncoding()));
        info.put("Server software", getServletContext().getServerInfo());
        info.put("Servlet API", getServletContext().getMajorVersion() + "." + getServletContext().getMinorVersion());
        req.setAttribute("info", info);

        HttpSession s = req.getSession(false);   // do not create a session just by looking
        if (s != null) {
            req.setAttribute("sessionCreated", new Date(s.getCreationTime()));
            req.setAttribute("sessionLastAccess", new Date(s.getLastAccessedTime()));
            req.setAttribute("sessionNames", new ArrayList<>(Collections.list(s.getAttributeNames())));
        }
        req.setAttribute("sessionFromCookie", req.isRequestedSessionIdFromCookie());
        req.setAttribute("sessionFromUrl", req.isRequestedSessionIdFromURL());
        req.setAttribute("now", new Date());

        List<String[]> codes = List.of(
            new String[] {"200 OK", "Normal page or JSON answer", "/rooms"},
            new String[] {"302 Found", "Redirect after login, logout and every booking POST", "/bookings (logged out)"},
            new String[] {"400 Bad Request", "Bad parameters to the JSON API", "/api/availability?roomId=A102&date=x"},
            new String[] {"401 Unauthorized", "Wrong password on the login form", "POST /login"},
            new String[] {"403 Forbidden", "A student opens the admin page", "/admin"},
            new String[] {"404 Not Found", "Unknown room id", "/room?id=Z999"},
            new String[] {"405 Method Not Allowed", "Logout only accepts POST", "/logout"},
            new String[] {"409 Conflict", "The slot is already booked", "POST /bookings"});
        req.setAttribute("codes", codes);
        view(req, resp, "debug.jsp");
    }
}
