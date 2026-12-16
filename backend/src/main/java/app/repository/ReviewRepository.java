package app.repository;

import app.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByMasterIdOrderByCreatedAtDesc(Long masterId);

    boolean existsByBookingId(Long bookingId);

    Optional<Review> findByBookingId(Long bookingId);

    long countByMasterId(Long masterId);

    @Query("select avg(r.rating) from Review r where r.master.id = :masterId")
    Double averageRating(@Param("masterId") Long masterId);

    @Query("select avg(r.rating) from Review r")
    Double averageRatingAll();
}
