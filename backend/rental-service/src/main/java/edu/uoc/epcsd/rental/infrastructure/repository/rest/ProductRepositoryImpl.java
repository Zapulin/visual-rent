package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import edu.uoc.epcsd.rental.domain.repository.ProductRepository;
import edu.uoc.epcsd.rental.domain.service.ProductHasNoItemsException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ProductRepositoryImpl implements ProductRepository {

    private final RestTemplate restTemplate;

    @Value("${productcatalogService.getProductItems.url}")
    private String productServiceUrl;

    @Override
    public List<String> getOperationalItems(Long productId) {
        String url = productServiceUrl.replace("{productId}", productId.toString());
        GetItemResponse[] items = restTemplate.getForObject(url, GetItemResponse[].class);

        if (items == null) {
            throw new ProductHasNoItemsException(productId);
        }

        return Arrays.stream(items)
                .filter(GetItemResponse::isOperational)
                .map(GetItemResponse::getSerialNumber)
                .collect(Collectors.toList());
    }
}
