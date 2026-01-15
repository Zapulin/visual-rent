package edu.uoc.epcsd.rental.domain;

import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotNull;

@ToString
@Getter
@Setter
@EqualsAndHashCode
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Rental {

    @NotNull
    private Long id;

    @NotNull
    private Long userId;

    @NotNull
    private String itemId;

    @NotNull
    private String startDate;

    @NotNull
    private String endDate;

}

