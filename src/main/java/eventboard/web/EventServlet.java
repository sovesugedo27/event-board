package eventboard.web;

import eventboard.config.DbUtil;
import eventboard.model.Event;
import eventboard.repository.EventRepository;
import eventboard.repository.JdbcEventRepository;
import eventboard.repository.JdbcParticipantRepository;
import eventboard.repository.ParticipantRepository;
import eventboard.service.EventService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/event")
public class EventServlet extends HttpServlet {
    private EventService service;

    @Override
    public void init() {
        DbUtil.initDatabase();

        EventRepository eventRepo = new JdbcEventRepository();
        ParticipantRepository partRepo = new JdbcParticipantRepository();
        service = new EventService(eventRepo, partRepo);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long id;

        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Event event = service.getEvent(id);
        if (event == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        req.setAttribute("event", event);
        req.setAttribute("participants", service.getParticipants(id));
        req.setAttribute("free", service.getFreeSeats(id));
        req.getRequestDispatcher("/WEB-INF/views/event.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        long id;
        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Event event = service.getEvent(id);
        if (event == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            service.registerParticipant(
                    id,
                    req.getParameter("studentName"),
                    req.getParameter("studentEmail")
            );
            resp.sendRedirect(req.getContextPath() + "/event?id=" + id + "&registered=true");
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("studentNameValue", req.getParameter("studentName"));
            req.setAttribute("studentEmailValue", req.getParameter("studentEmail"));
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            doGet(req, resp);
        }
    }
}
