package edu.uoc.epcsd.rental.application.rest.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.validation.constraints.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public final class CreateRentalRequest {

    @NotNull(message = "L'usuari és obligatori")
    @Positive(message = "L'identificador d'usuari ha de ser positiu")
    private Long userId;

    @NotNull(message = "El producte és obligatori")
    @Positive(message = "L'identificador de producte ha de ser positiu")
    private Long productId;

    @NotBlank(message = "La data d'inici del lloguer és obligatòria")
    private String startDate;

    @NotBlank(message = "La data de finalització del lloguer és obligatòria")
    private String endDate;

}
