package app.repository;

import app.entity.Booking;
import app.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Is there an active booking that overlaps [start, end)? excludeId is used when rescheduling
    @Query("select count(b) > 0 from Booking b " +
            "where b.master.id = :masterId and b.status in :statuses " +
            "and b.startTime < :end and b.endTime > :start and b.id <> :excludeId")
    boolean existsOverlap(@Param("masterId") Long masterId,
                          @Param("statuses") Collection<BookingStatus> statuses,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end,
                          @Param("excludeId") Long excludeId);

    @Query("select b from Booking b " +
            "where b.master.id = :masterId and b.status in :statuses " +
            "and b.startTime < :to and b.endTime > :from and b.id <> :excludeId")
    List<Booking> findActiveBetween(@Param("masterId") Long masterId,
                                    @Param("statuses") Collection<BookingStatus> statuses,
                                    @Param("from") LocalDateTime from,
                                    @Param("to") LocalDateTime to,
                                    @Param("excludeId") Long excludeId);

    List<Booking> findByClientIdOrderByStartTimeDesc(Long clientId);

    List<Booking> findByMasterIdOrderByStartTimeDesc(Long masterId);

    List<Booking> findByMasterIdAndStatusOrderByStartTimeAsc(Long masterId, BookingStatus status);

    List<Booking> findByMasterIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(Long masterId, BookingStatus status,
                                                                               LocalDateTime from, LocalDateTime to);

    long countByMasterIdAndStatusInAndStartTimeBetween(Long masterId, Collection<BookingStatus> statuses,
                                                       LocalDateTime from, LocalDateTime to);

    long countByMasterId(Long masterId);

    long countByStatus(BookingStatus status);

    // For the scheduled jobs
    List<Booking> findByStatusAndReminderSentFalseAndStartTimeBetween(BookingStatus status,
                                                                     LocalDateTime from, LocalDateTime to);

    List<Booking> findByStatusAndEndTimeBefore(BookingStatus status, LocalDateTime time);

    List<Booking> findByStatusAndStartTimeBefore(BookingStatus status, LocalDateTime time);
}
