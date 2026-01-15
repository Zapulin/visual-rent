package edu.uoc.epcsd.rental.application.rest.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public final class IsProductAvailableRequest {

    @NotNull(message = "El producte és obligatori")
    @Positive(message = "El producte ha de ser un valor positiu")
    private Long productId;

    @NotBlank(message = "La data d'inici del lloguer és obligatòria")
    private String startDate;

    @NotBlank(message = "La data de finalització del lloguer és obligatòria")
    private String endDate;

}
