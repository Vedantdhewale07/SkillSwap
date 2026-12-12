package com.skillswap.repository;
import com.skillswap.entity.SessionBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
public interface SessionBookingRepository extends JpaRepository<SessionBooking,Long> {
 List<SessionBooking> findByLearnerIdOrMentorIdOrderByStartTimeDesc(Long learnerId,Long mentorId);
 List<SessionBooking> findByStatusAndStartTimeBetweenAndLearnerReminderSentFalse(String status,LocalDateTime from,LocalDateTime to);
}
