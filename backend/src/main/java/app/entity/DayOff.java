package app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// An exception in the weekly schedule: one date when the master does not work
@Entity
@Table(name = "days_off",
        uniqueConstraints = @UniqueConstraint(columnNames = {"master_id", "off_date"}))
@Getter
@Setter
@NoArgsConstructor
public class DayOff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "master_id", nullable = false)
    private MasterProfile master;

    @Column(name = "off_date", nullable = false)
    private LocalDate date;

    @Column(name = "reason", length = 100)
    private String reason;
}
