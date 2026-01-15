package edu.uoc.epcsd.productcatalog.domain.service;

import edu.uoc.epcsd.productcatalog.domain.Item;
import edu.uoc.epcsd.productcatalog.domain.ItemStatus;
import edu.uoc.epcsd.productcatalog.domain.repository.ItemRepository;
import edu.uoc.epcsd.productcatalog.infrastructure.kafka.KafkaConstants;
import edu.uoc.epcsd.productcatalog.infrastructure.kafka.ProductMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    ItemRepository itemRepository;

    @Mock
    KafkaTemplate<String, ProductMessage> productKafkaTemplate;

    @InjectMocks
    ItemServiceImpl itemService;

    @Captor
    ArgumentCaptor<Item> itemCaptor;

    @Captor
    ArgumentCaptor<ProductMessage> productMessageCaptor;

    @Captor
    ArgumentCaptor<String> topicCaptor;

    @Test
    void findAllItems_delegatesToRepository() {
        List<Item> expected = List.of(Item.builder().serialNumber("s1").build());
        when(itemRepository.findAllItems()).thenReturn(expected);

        List<Item> actual = itemService.findAllItems();

        assertSame(expected, actual);
        verify(itemRepository).findAllItems();
    }

    @Test
    void findBySerialNumber_delegatesToRepository() {
        Item expected = Item.builder().serialNumber("s1").build();
        when(itemRepository.findBySerialNumber("s1")).thenReturn(Optional.of(expected));

        Optional<Item> actual = itemService.findBySerialNumber("s1");

        assertTrue(actual.isPresent());
        assertSame(expected, actual.get());
        verify(itemRepository).findBySerialNumber("s1");
    }

    @Test
    void findByProductId_delegatesToRepository() {
        List<Item> expected = List.of(Item.builder().serialNumber("s").build());
        when(itemRepository.findByProductId(10L)).thenReturn(expected);

        List<Item> actual = itemService.findByProductId(10L);

        assertSame(expected, actual);
        verify(itemRepository).findByProductId(10L);
    }

    @Test
    void createItem_setsProductId_savesAndSendsKafkaMessage() {
        Long productId = 77L;
        String serial = "SN-1";
        when(itemRepository.createItem(any())).thenReturn("created-id");
        // allow kafka send to be called
        when(productKafkaTemplate.send(anyString(), any(ProductMessage.class))).thenReturn(null);

        String id = itemService.createItem(productId, serial);

        assertEquals("created-id", id);

        verify(itemRepository).createItem(itemCaptor.capture());
        Item saved = itemCaptor.getValue();
        assertEquals(serial, saved.getSerialNumber());
        assertEquals(productId, saved.getProductId());

        String expectedTopic = KafkaConstants.PRODUCT_TOPIC + KafkaConstants.SEPARATOR + KafkaConstants.UNIT_AVAILABLE;
        verify(productKafkaTemplate).send(topicCaptor.capture(), productMessageCaptor.capture());
        assertEquals(expectedTopic, topicCaptor.getValue());
        ProductMessage sent = productMessageCaptor.getValue();
        assertEquals(productId, sent.getProductId());
    }

    @Test
    void setOperational_throwsWhenItemNotFound() {
        String serial = "missing";
        when(itemRepository.findBySerialNumber(serial)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> itemService.setOperational(serial, true));

        verify(itemRepository).findBySerialNumber(serial);
        verify(itemRepository, never()).save(any());
        verify(productKafkaTemplate, never()).send(anyString(), any());
    }

    @Test
    void setOperational_noChange_whenStatusSame_noSaveNoSend() {
        String serial = "s2";
        Item item = Item.builder().serialNumber(serial).status(ItemStatus.OPERATIONAL).build();
        when(itemRepository.findBySerialNumber(serial)).thenReturn(Optional.of(item));

        Item result = itemService.setOperational(serial, true);

        assertSame(item, result);
        verify(itemRepository, never()).save(any());
        verify(productKafkaTemplate, never()).send(anyString(), any());
    }

    @Test
    void setOperational_changesToOperational_savesAndSends() {
        String serial = "s3";
        Long productId = 5L;
        Item original = Item.builder().serialNumber(serial).status(ItemStatus.NON_OPERATIONAL).productId(productId).build();
        Item saved = Item.builder().serialNumber(serial).status(ItemStatus.OPERATIONAL).productId(productId).build();

        when(itemRepository.findBySerialNumber(serial)).thenReturn(Optional.of(original));
        when(itemRepository.save(any())).thenReturn(saved);
        when(productKafkaTemplate.send(anyString(), any(ProductMessage.class))).thenReturn(null);

        Item result = itemService.setOperational(serial, true);

        assertSame(saved, result);

        verify(itemRepository).save(itemCaptor.capture());
        Item toSave = itemCaptor.getValue();
        assertEquals(ItemStatus.OPERATIONAL, toSave.getStatus());

        String expectedTopic = KafkaConstants.PRODUCT_TOPIC + KafkaConstants.SEPARATOR + KafkaConstants.UNIT_AVAILABLE;
        verify(productKafkaTemplate).send(topicCaptor.capture(), productMessageCaptor.capture());
        assertEquals(expectedTopic, topicCaptor.getValue());
        assertEquals(productId, productMessageCaptor.getValue().getProductId());
    }

    @Test
    void setOperational_changesToNonOperational_savesButDoesNotSend() {
        String serial = "s4";
        Long productId = 66L;
        Item original = Item.builder().serialNumber(serial).status(ItemStatus.OPERATIONAL).productId(productId).build();
        Item saved = Item.builder().serialNumber(serial).status(ItemStatus.NON_OPERATIONAL).productId(productId).build();

        when(itemRepository.findBySerialNumber(serial)).thenReturn(Optional.of(original));
        when(itemRepository.save(any())).thenReturn(saved);

        Item result = itemService.setOperational(serial, false);

        assertSame(saved, result);

        verify(itemRepository).save(itemCaptor.capture());
        Item toSave = itemCaptor.getValue();
        assertEquals(ItemStatus.NON_OPERATIONAL, toSave.getStatus());

        verify(productKafkaTemplate, never()).send(anyString(), any());
    }

    @Test
    void deleteItem_delegatesToRepository() {
        String serial = "todel";
        doNothing().when(itemRepository).deleteItem(serial);

        itemService.deleteItem(serial);

        verify(itemRepository).deleteItem(serial);
    }
}
