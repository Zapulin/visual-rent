package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import edu.uoc.epcsd.rental.domain.repository.ItemRepository;
import edu.uoc.epcsd.rental.domain.service.ItemNotFoundException;
import edu.uoc.epcsd.rental.domain.service.ItemNotOperationalException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;

@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ItemRepositoryImpl implements ItemRepository {

    private final RestTemplate restTemplate;

    @Value("${productcatalogService.getItemById.url}")
    private String itemServiceUrl;

    @Override
    public boolean existsById(String id) {
        try {
            restTemplate.getForEntity(itemServiceUrl, GetItemResponse.class, id);
            return true;
        } catch (Exception e) {
            throw new ItemNotFoundException(id);
        }
    }

    @Override
    public boolean isOperational(String id) {
        try {
            GetItemResponse itemResponse = restTemplate.getForEntity(itemServiceUrl, GetItemResponse.class, id).getBody();
            if (itemResponse == null || !Objects.equals(itemResponse.getStatus(), "OPERATIONAL")) {
                throw new ItemNotOperationalException(id);
            }
            return true;
        } catch (Exception e) {
            throw new ItemNotFoundException(id);
        }
    }
}
