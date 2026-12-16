package app.repository;

import app.entity.WorkingHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface WorkingHoursRepository extends JpaRepository<WorkingHours, Long> {

    List<WorkingHours> findByMasterId(Long masterId);

    Optional<WorkingHours> findByMasterIdAndDayOfWeek(Long masterId, DayOfWeek dayOfWeek);
}
