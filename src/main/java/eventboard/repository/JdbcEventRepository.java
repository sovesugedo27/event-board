package eventboard.repository;

import eventboard.config.DbUtil;
import eventboard.model.Event;
import eventboard.model.EventSummary;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcEventRepository implements EventRepository {
    @Override
    public Event save(Event event) {
        String sql = "INSERT INTO events (title, event_date, max_seats) VALUES (?, ?, ?)";

        try (Connection con = DbUtil.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, event.getTitle());
            stmt.setDate(2, Date.valueOf(event.getEventDate()));
            stmt.setInt(3, event.getMaxSeats());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    event.setId(keys.getLong(1));
                }
            }

            return event;
        } catch (SQLException e) {
            throw new RepositoryException("Could not save event", e);
        }
    }

    @Override
    public Optional<Event> findById(long id) {
        String sql = "SELECT id, title, event_date, max_seats FROM events WHERE id = ?";

        try (Connection con = DbUtil.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapEvent(rs));
                }
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Could not find event by id", e);
        }
    }

    @Override
    public List<EventSummary> findUpcomingWithStats(LocalDate today) {
        String sql = """
                SELECT e.id,
                       e.title,
                       e.event_date,
                       e.max_seats,
                       COUNT(p.id) AS registered_count,
                       e.max_seats - COUNT(p.id) AS free_seats
                FROM events e
                LEFT JOIN participants p ON p.event_id = e.id
                WHERE e.event_date >= ?
                GROUP BY e.id, e.title, e.event_date, e.max_seats
                ORDER BY e.event_date, e.title
                """;

        try (Connection con = DbUtil.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(today));

            try (ResultSet rs = stmt.executeQuery()) {
                List<EventSummary> events = new ArrayList<>();
                while (rs.next()) {
                    Event event = mapEvent(rs);
                    int count = rs.getInt("registered_count");
                    int free = rs.getInt("free_seats");
                    events.add(new EventSummary(event, count, free));
                }
                return events;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not list upcoming events", e);
        }
    }

    private Event mapEvent(ResultSet rs) throws SQLException {
        return new Event(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getDate("event_date").toLocalDate(),
                rs.getInt("max_seats")
        );
    }
}
