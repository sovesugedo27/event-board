package eventboard.repository;

import eventboard.config.DbUtil;
import eventboard.model.Participant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcParticipantRepository implements ParticipantRepository {
    @Override
    public Participant save(Participant participant) {
        String sql = "INSERT INTO participants (event_id, student_name, student_email) VALUES (?, ?, ?)";

        try (Connection con = DbUtil.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, participant.getEventId());
            stmt.setString(2, participant.getStudentName());
            stmt.setString(3, participant.getStudentEmail());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    participant.setId(keys.getLong(1));
                }
            }

            return participant;
        } catch (SQLException e) {
            throw new RepositoryException("Could not save participant", e);
        }
    }

    @Override
    public List<Participant> findByEventId(long eventId) {
        String sql = """
                SELECT id, event_id, student_name, student_email
                FROM participants
                WHERE event_id = ?
                ORDER BY id
                """;

        try (Connection con = DbUtil.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Participant> participants = new ArrayList<>();
                while (rs.next()) {
                    participants.add(mapParticipant(rs));
                }
                return participants;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not list event participants", e);
        }
    }

    @Override
    public int countByEventId(long eventId) {
        String sql = "SELECT COUNT(*) FROM participants WHERE event_id = ?";

        try (Connection con = DbUtil.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not count event participants", e);
        }
    }

    private Participant mapParticipant(ResultSet rs) throws SQLException {
        return new Participant(
                rs.getLong("id"),
                rs.getLong("event_id"),
                rs.getString("student_name"),
                rs.getString("student_email")
        );
    }
}
