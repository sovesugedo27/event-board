package eventboard.web;

import eventboard.config.DbUtil;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/events")
public class EventsServlet extends HttpServlet {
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
        req.setAttribute("events", service.listUpcomingEvents());
        req.setAttribute("today", LocalDate.now());
        req.getRequestDispatcher("/WEB-INF/views/events.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        try {
            String title = req.getParameter("title");
            LocalDate date = LocalDate.parse(req.getParameter("eventDate"));
            int seats = Integer.parseInt(req.getParameter("maxSeats"));

            service.createEvent(title, date, seats);
            resp.sendRedirect(req.getContextPath() + "/events?created=true");
        } catch (DateTimeParseException e) {
            showError(req, resp, "Введіть коректну дату");
        } catch (NumberFormatException e) {
            showError(req, resp, "Кількість місць має бути числом");
        } catch (IllegalArgumentException e) {
            showError(req, resp, e.getMessage());
        }
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws ServletException, IOException {
        req.setAttribute("error", msg);
        req.setAttribute("titleValue", req.getParameter("title"));
        req.setAttribute("dateValue", req.getParameter("eventDate"));
        req.setAttribute("maxSeatsValue", req.getParameter("maxSeats"));
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        doGet(req, resp);
    }
}
