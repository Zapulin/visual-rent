package edu.uoc.epcsd.digital.domain.service;

import edu.uoc.epcsd.digital.domain.DigitalItem;
import edu.uoc.epcsd.digital.domain.DigitalStatus;
import edu.uoc.epcsd.digital.domain.repository.DigitalItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DigitalItemServiceImplTest {

    @Mock
    DigitalItemRepository digitalItemRepository;

    @InjectMocks
    DigitalItemServiceImpl service;

    @Captor
    ArgumentCaptor<DigitalItem> itemCaptor;

    @Test
    void findAll_and_findBySession_delegate_to_repository() {
        List<DigitalItem> all = asList(
                DigitalItem.builder().id(1L).description("a").digitalsessionid(10L).lat(0L).lon(0L).link("l").build()
        );
        List<DigitalItem> bySession = asList(
                DigitalItem.builder().id(2L).description("b").digitalsessionid(20L).lat(1L).lon(1L).link("u").build()
        );

        when(digitalItemRepository.findAllDigitalItem()).thenReturn(all);
        when(digitalItemRepository.findDigitalItemBySession(20L)).thenReturn(bySession);

        assertSame(all, service.findAllDigitalItem());
        assertSame(bySession, service.findDigitalItemBySession(20L));

        verify(digitalItemRepository).findAllDigitalItem();
        verify(digitalItemRepository).findDigitalItemBySession(20L);
    }

    @Test
    void getDigitalItemById_returns_optional_from_repository() {
        DigitalItem item = DigitalItem.builder().id(5L).digitalsessionid(1L).description("x").lat(1L).lon(2L).link("link").build();
        when(digitalItemRepository.getDigitalItemById(5L)).thenReturn(Optional.of(item));

        Optional<DigitalItem> res = service.getDigitalItemById(5L);
        assertTrue(res.isPresent());
        assertEquals(item, res.get());

        verify(digitalItemRepository).getDigitalItemById(5L);
    }

    @Test
    void addDigitalItem_delegates_to_repository_and_returns_generated_id() {
        DigitalItem toAdd = DigitalItem.builder().id(0L).digitalsessionid(2L).description("d").lat(1L).lon(1L).link("l").build();
        when(digitalItemRepository.createDigitalItem(toAdd)).thenReturn(99L);

        Long created = service.addDigitalItem(toAdd);
        assertEquals(99L, created);
        verify(digitalItemRepository).createDigitalItem(toAdd);
    }

    @Test
    void updateDigitalItem_updates_fields_and_returns_repository_value() {
        DigitalItem existing = DigitalItem.builder()
                .id(7L)
                .digitalsessionid(3L)
                .description("old")
                .lat(10L)
                .lon(20L)
                .link("oldlink")
                .status(DigitalStatus.AVAILABLE)
                .build();

        when(digitalItemRepository.getDigitalItemById(7L)).thenReturn(Optional.of(existing));
        when(digitalItemRepository.updateDigitalItem(any())).thenReturn(55L);

        Long result = service.updateDigitalItem(7L, "newdesc", "newlink", 111L, 222L);
        assertEquals(55L, result);

        verify(digitalItemRepository).getDigitalItemById(7L);
        verify(digitalItemRepository).updateDigitalItem(itemCaptor.capture());
        DigitalItem updated = itemCaptor.getValue();

        assertEquals("newdesc", updated.getDescription());
        assertEquals("newlink", updated.getLink());
        assertEquals(111L, updated.getLat());
        assertEquals(222L, updated.getLon());
    }

    @Test
    void updateDigitalItem_throws_when_not_found() {
        when(digitalItemRepository.getDigitalItemById(100L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.updateDigitalItem(100L, "a", "b", 1L, 2L));
        verify(digitalItemRepository).getDigitalItemById(100L);
        verify(digitalItemRepository, never()).updateDigitalItem(any());
    }

    @Test
    void dropDigitalItem_removes_when_found_and_throws_when_missing() {
        DigitalItem existing = DigitalItem.builder().id(8L).digitalsessionid(4L).description("x").lat(1L).lon(2L).link("l").build();
        when(digitalItemRepository.getDigitalItemById(8L)).thenReturn(Optional.of(existing));
        doNothing().when(digitalItemRepository).removeDigitalItem(any());

        service.dropDigitalItem(8L);

        verify(digitalItemRepository).getDigitalItemById(8L);
        verify(digitalItemRepository).removeDigitalItem(existing);

        when(digitalItemRepository.getDigitalItemById(999L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.dropDigitalItem(999L));
    }

    @Test
    void setDigitalItemForReview_sets_status_and_updates_repository_and_throws_when_missing() {
        DigitalItem existing = DigitalItem.builder().id(9L).digitalsessionid(5L).description("r").lat(1L).lon(2L).link("l").status(DigitalStatus.AVAILABLE).build();
        when(digitalItemRepository.getDigitalItemById(9L)).thenReturn(Optional.of(existing));
        when(digitalItemRepository.updateDigitalItem(any())).thenReturn(1L);

        service.setDigitalItemForReview(9L);

        verify(digitalItemRepository).getDigitalItemById(9L);
        verify(digitalItemRepository).updateDigitalItem(itemCaptor.capture());
        assertEquals(DigitalStatus.REVIEW_PENDING, itemCaptor.getValue().getStatus());

        when(digitalItemRepository.getDigitalItemById(12345L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.setDigitalItemForReview(12345L));
    }

    @Test
    void approvePendingDigitalItem_success_when_pending_throws_when_not_pending_and_not_found() {
        // success path
        DigitalItem pending = DigitalItem.builder().id(11L).digitalsessionid(6L).description("p").lat(1L).lon(2L).link("l").status(DigitalStatus.REVIEW_PENDING).build();
        when(digitalItemRepository.getDigitalItemById(11L)).thenReturn(Optional.of(pending));
        when(digitalItemRepository.updateDigitalItem(any())).thenReturn(2L);

        service.approvePendingDigitalItem(11L);

        verify(digitalItemRepository).getDigitalItemById(11L);
        verify(digitalItemRepository).updateDigitalItem(itemCaptor.capture());
        assertEquals(DigitalStatus.AVAILABLE, itemCaptor.getValue().getStatus());

        // not pending -> ResponseStatusException
        DigitalItem notPending = DigitalItem.builder().id(12L).digitalsessionid(7L).description("np").lat(1L).lon(2L).link("l").status(DigitalStatus.AVAILABLE).build();
        when(digitalItemRepository.getDigitalItemById(12L)).thenReturn(Optional.of(notPending));

        ResponseStatusException rse = assertThrows(ResponseStatusException.class, () -> service.approvePendingDigitalItem(12L));
        assertTrue(rse.getReason().contains("12"));

        // not found -> IllegalArgumentException
        when(digitalItemRepository.getDigitalItemById(500L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.approvePendingDigitalItem(500L));
    }

    @Test
    void rejectPendingDigitalItem_success_when_pending_throws_when_not_pending_and_not_found() {
        // success path
        DigitalItem pending = DigitalItem.builder().id(21L).digitalsessionid(8L).description("p").lat(1L).lon(2L).link("l").status(DigitalStatus.REVIEW_PENDING).build();
        when(digitalItemRepository.getDigitalItemById(21L)).thenReturn(Optional.of(pending));
        when(digitalItemRepository.updateDigitalItem(any())).thenReturn(3L);

        service.rejectPendingDigitalItem(21L);

        verify(digitalItemRepository).getDigitalItemById(21L);
        verify(digitalItemRepository).updateDigitalItem(itemCaptor.capture());
        assertEquals(DigitalStatus.NOT_AVAILABLE, itemCaptor.getValue().getStatus());

        // not pending -> ResponseStatusException
        DigitalItem notPending = DigitalItem.builder().id(22L).digitalsessionid(9L).description("np").lat(1L).lon(2L).link("l").status(DigitalStatus.AVAILABLE).build();
        when(digitalItemRepository.getDigitalItemById(22L)).thenReturn(Optional.of(notPending));

        ResponseStatusException rse = assertThrows(ResponseStatusException.class, () -> service.rejectPendingDigitalItem(22L));
        assertNotNull(rse.getReason());
        assertTrue(rse.getReason().contains("22"));

        // not found -> IllegalArgumentException
        when(digitalItemRepository.getDigitalItemById(600L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.rejectPendingDigitalItem(600L));
    }
}
