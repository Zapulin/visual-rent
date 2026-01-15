package edu.uoc.epcsd.rental.infrastructure.repository.jpa;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.uoc.epcsd.rental.domain.Rental;
import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import java.util.Collections;
import java.util.List;

@Entity(name = "Rental")
@ToString(exclude = "itemList")
@Getter
@Setter
@EqualsAndHashCode
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RentalEntity implements DomainTranslatable<Rental> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "itemId", nullable = false)
    private String itemId;

    @Column(name = "userId", nullable = false)
    private Long userId;

    @Column(name = "startDate", nullable = false)
    private String startDate;

    @Column(name = "endDate", nullable = false)
    private String endDate;

    public static RentalEntity fromDomain(Rental rental) {
        if (rental == null) {
            return null;
        }

        return RentalEntity.builder()
                .id(rental.getId())
                .itemId(rental.getItemId())
                .userId(rental.getUserId())
                .startDate(rental.getStartDate())
                .endDate(rental.getEndDate())
                .build();
    }

    @Override
    public Rental toDomain() {
        return Rental.builder()
                .id(this.getId())
                .itemId(this.getItemId())
                .userId(this.getUserId())
                .startDate(this.getStartDate())
                .endDate(this.getEndDate())
                .build();
    }
}
