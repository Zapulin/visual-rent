package edu.uoc.epcsd.rental.application.rest;


import edu.uoc.epcsd.rental.application.rest.request.CreateRentalRequest;
import edu.uoc.epcsd.rental.application.rest.request.IsProductAvailableRequest;
import edu.uoc.epcsd.rental.application.rest.response.GetRentalResponse;
import edu.uoc.epcsd.rental.domain.Rental;
import edu.uoc.epcsd.rental.domain.service.*;
import edu.uoc.epcsd.rental.infrastructure.repository.rest.ProductRepositoryImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;

@Log4j2
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RestController
@RequestMapping("/rentals")
public class RentalRESTController {

    private final RentalService rentalService;
    private final ProductRepositoryImpl productRepository;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<Rental> getAllRentals() {
        log.trace("getAllRentals");

        return rentalService.findAllRentals();
    }

    @GetMapping("/{rentalId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<GetRentalResponse> getRentalById(@PathVariable @NotNull Long rentalId) {
        log.trace("getRentalById");

        return rentalService.findRentalById(rentalId).map(rental -> ResponseEntity.ok().body(GetRentalResponse.fromDomain(rental)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/searchByUser/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<Rental>> findRentalsByUserId(@PathVariable Long userId) {
        log.trace("findRentalsByUser");

        try {
            return ResponseEntity.ok(rentalService.findRentalsByUser(userId));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "The specified user id " + userId + " does not exist.", e
            );
        }
    }


    @GetMapping("/searchByItem/{itemId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<Rental>> findRentalsByItemId(@PathVariable @NotNull String itemId) {
        log.trace("findRentalsByItem");

        try {
            return ResponseEntity.ok(rentalService.findRentalsByItem(itemId));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The specified item id " + itemId + " does not exist.", e);
        }
    }

    @PostMapping("/isAvailable")
    @ResponseStatus(HttpStatus.OK)
    public Boolean isProductAvailable(@RequestBody @NotNull @Valid IsProductAvailableRequest isProductAvailableRequest) {
        log.trace("isProductAvailable");

        return rentalService.isProductAvailable(isProductAvailableRequest.getProductId(),
                isProductAvailableRequest.getStartDate(), isProductAvailableRequest.getEndDate());
    }

    @PostMapping
    public ResponseEntity<Long> createRental(
            @RequestBody @NotNull @Valid CreateRentalRequest req) {

        log.trace("createRental");
        log.trace("Creating rental {}", req);

        try {
            List<String> itemIds = productRepository.getOperationalItems(req.getProductId());
            if (itemIds.isEmpty()) {
                throw new ProductHasNoItemsException(req.getProductId());
            }

            // Normalitzar dates (si venen invertides)
            String from = req.getStartDate();
            String until = req.getEndDate();
            if (from.compareTo(until) > 0) {
                String tmp = from;
                from = until;
                until = tmp;
            }

            // Buscar item disponible
            String availableItemId = null;
            for (String itemId : itemIds) {

                boolean itemIsFree = true;
                for (Rental rental : rentalService.findRentalsByItem(itemId)) {

                    // Si hi ha solapament → No disponible
                    boolean overlap =
                            !(until.compareTo(rental.getStartDate()) < 0 ||
                                    from.compareTo(rental.getEndDate()) > 0);

                    if (overlap) {
                        itemIsFree = false;
                        break;
                    }
                }

                if (itemIsFree) {
                    availableItemId = itemId;
                    break;
                }
            }

            if (availableItemId == null) {
                throw new ProductHasNoItemsException(req.getProductId());
            }

            Long rentalId = rentalService.createRental(
                    Rental.builder()
                            .userId(req.getUserId())
                            .itemId(availableItemId)
                            .startDate(from)
                            .endDate(until)
                            .build()
            );

            URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(rentalId)
                    .toUri();

            return ResponseEntity.created(uri).body(rentalId);

        } catch (ProductHasNoItemsException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "The specified product " + req.getProductId() + " has no available items.");
        } catch (ItemNotOperationalException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The specified product " + req.getProductId() + " does not have operational items.");
        }
    }


    @DeleteMapping("/{rentalId}")
    public ResponseEntity<Boolean> removeRental(@PathVariable @NotNull Long rentalId) {
        log.trace("removeRental");

        try {
            rentalService.deleteRental(rentalId);
            return new ResponseEntity<>(true, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The specified rental id " + rentalId + " does not exist.", e);
        }
    }
}
