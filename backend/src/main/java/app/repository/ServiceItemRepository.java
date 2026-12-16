package app.repository;

import app.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {

    List<ServiceItem> findByMasterIdAndActiveTrueOrderByPriceKztAsc(Long masterId);

    Optional<ServiceItem> findByIdAndMasterId(Long id, Long masterId);
}
