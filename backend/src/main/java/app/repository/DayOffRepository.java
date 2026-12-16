package app.repository;

import app.entity.DayOff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DayOffRepository extends JpaRepository<DayOff, Long> {

    List<DayOff> findByMasterIdAndDateGreaterThanEqualOrderByDateAsc(Long masterId, LocalDate from);

    boolean existsByMasterIdAndDate(Long masterId, LocalDate date);

    Optional<DayOff> findByIdAndMasterId(Long id, Long masterId);
}
