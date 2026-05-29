package eventboard.repository;

import eventboard.model.Participant;

import java.util.List;

public interface ParticipantRepository {
    Participant save(Participant participant);

    List<Participant> findByEventId(long eventId);

    int countByEventId(long eventId);
}
