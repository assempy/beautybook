package app.repository;

import app.entity.MasterProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MasterProfileRepository extends JpaRepository<MasterProfile, Long> {

    Optional<MasterProfile> findByUserId(Long userId);

    Optional<MasterProfile> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("select m from MasterProfile m join fetch m.user u where m.hidden = false and u.masterMode = true")
    List<MasterProfile> findVisible();

    @Query("select m from MasterProfile m join fetch m.user order by m.createdAt desc")
    List<MasterProfile> findAllWithUser();

    long countByHiddenTrue();

    // Row lock on the master while a booking is checked and saved:
    // two clients booking the same master wait for each other, so double booking is impossible
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MasterProfile m where m.id = :id")
    Optional<MasterProfile> lockById(@Param("id") Long id);
}
