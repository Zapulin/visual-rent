package edu.uoc.epcsd.productcatalog.application.rest.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.validation.constraints.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public final class CreateProductRequest {

    @NotBlank(message = "El nom del producte és obligatori")
    @Size(max = 100, message = "El nom no pot superar els 100 caràcters")
    private String name;

    @NotBlank(message = "La descripció és obligatòria")
    @Size(min = 5, max = 1000, message = "La descripció ha de tenir entre 5 i 1000 caràcters")
    private String description;

    @NotNull(message = "El preu és obligatori")
    @DecimalMin(value = "0.01", message = "El preu ha de ser superior a 0")
    private Double dailyPrice;

    @NotBlank(message = "La marca és obligatòria")
    @Size(max = 50, message = "La marca no pot superar els 50 caràcters")
    private String brand;

    @NotBlank(message = "El model és obligatori")
    @Size(max = 100, message = "El model no pot superar els 100 caràcters")
    private String model;

    @NotNull(message = "La categoria és obligatòria")
    @Positive(message = "L'identificador de categoria ha de ser positiu")
    private Long categoryId;
}
