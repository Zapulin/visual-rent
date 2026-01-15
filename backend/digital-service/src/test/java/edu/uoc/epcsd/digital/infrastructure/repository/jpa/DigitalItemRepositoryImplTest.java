package edu.uoc.epcsd.digital.infrastructure.repository.jpa;

import edu.uoc.epcsd.digital.domain.DigitalItem;
import edu.uoc.epcsd.digital.domain.DigitalStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DigitalItemRepositoryImplTest {

    @Mock
    SpringDataDigitalItemRepository jpaDigitalItemRepository;

    @Mock
    SpringDataDigitalSessionRepository jpaDigitalSessionRepository;

    @InjectMocks
    DigitalItemRepositoryImpl repository;

    @Captor
    ArgumentCaptor<DigitalItemEntity> entityCaptor;

    @Test
    void findAll_getById_and_findBySession_map_entities_to_domain() {
        DigitalSessionEntity session = new DigitalSessionEntity();
        session.setId(77L);

        DigitalItemEntity e1 = DigitalItemEntity.builder()
                .id(1L)
                .description("a")
                .lat(10L)
                .lon(20L)
                .link("u")
                .status(DigitalStatus.AVAILABLE)
                .build();
        e1.setDigitalSession(session);

        DigitalItemEntity e2 = DigitalItemEntity.builder()
                .id(2L)
                .description("b")
                .lat(30L)
                .lon(40L)
                .link("v")
                .status(DigitalStatus.REVIEW_PENDING)
                .build();
        e2.setDigitalSession(session);

        when(jpaDigitalItemRepository.findAll()).thenReturn(Arrays.asList(e1, e2));
        when(jpaDigitalItemRepository.getDigitalItemById(2L)).thenReturn(Optional.of(e2));
        when(jpaDigitalItemRepository.findDigitalItemByDigitalSession(77L)).thenReturn(List.of(e1));

        List<DigitalItem> all = repository.findAllDigitalItem();
        assertEquals(2, all.size());
        assertTrue(all.stream().anyMatch(d -> d.getId().equals(1L)));
        assertTrue(all.stream().anyMatch(d -> d.getId().equals(2L)));

        Optional<DigitalItem> byId = repository.getDigitalItemById(2L);
        assertTrue(byId.isPresent());
        assertEquals("b", byId.get().getDescription());

        List<DigitalItem> bySession = repository.findDigitalItemBySession(77L);
        assertEquals(1, bySession.size());
        assertEquals(1L, bySession.get(0).getId());

        verify(jpaDigitalItemRepository).findAll();
        verify(jpaDigitalItemRepository).getDigitalItemById(2L);
        verify(jpaDigitalItemRepository).findDigitalItemByDigitalSession(77L);
    }

    @Test
    void createDigitalItem_success_and_throws_when_session_missing() {
        DigitalItem domain = DigitalItem.builder()
                .id(0L)
                .digitalsessionid(5L)
                .description("new")
                .lat(1L)
                .lon(2L)
                .link("link")
                .status(DigitalStatus.AVAILABLE)
                .build();

        DigitalSessionEntity session = new DigitalSessionEntity();
        session.setId(5L);

        DigitalItemEntity saved = DigitalItemEntity.fromDomain(domain);
        saved.setId(99L);
        saved.setDigitalSession(session);

        when(jpaDigitalSessionRepository.findById(5L)).thenReturn(Optional.of(session));
        when(jpaDigitalItemRepository.save(any())).thenReturn(saved);

        Long createdId = repository.createDigitalItem(domain);
        assertEquals(99L, createdId);

        verify(jpaDigitalSessionRepository).findById(5L);
        verify(jpaDigitalItemRepository).save(entityCaptor.capture());
        DigitalItemEntity passed = entityCaptor.getValue();
        // fromDomain produced entity with same description and link
        assertEquals("new", passed.getDescription());
        assertEquals("link", passed.getLink());

        // session missing -> exception
        when(jpaDigitalSessionRepository.findById(6L)).thenReturn(Optional.empty());
        DigitalItem domainMissingSession = DigitalItem.builder().id(0L).digitalsessionid(6L).description("x").lat(1L).lon(1L).link("l").build();
        assertThrows(IllegalArgumentException.class, () -> repository.createDigitalItem(domainMissingSession));
    }

    @Test
    void updateDigitalItem_success_and_throw_cases_for_missing_item_or_session() {
        // existing entity in DB
        DigitalSessionEntity oldSession = new DigitalSessionEntity();
        oldSession.setId(10L);
        DigitalItemEntity existing = DigitalItemEntity.builder()
                .id(7L)
                .description("old")
                .lat(9L)
                .lon(9L)
                .link("oldlink")
                .status(DigitalStatus.AVAILABLE)
                .build();
        existing.setDigitalSession(oldSession);

        DigitalSessionEntity newSession = new DigitalSessionEntity();
        newSession.setId(20L);

        DigitalItem updatedDomain = DigitalItem.builder()
                .id(7L)
                .digitalsessionid(20L)
                .description("newdesc")
                .lat(111L)
                .lon(222L)
                .link("newlink")
                .status(DigitalStatus.REVIEW_PENDING)
                .build();

        DigitalItemEntity saved = DigitalItemEntity.fromDomain(updatedDomain);
        saved.setId(7L);
        saved.setDigitalSession(newSession);

        when(jpaDigitalItemRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(jpaDigitalSessionRepository.findById(20L)).thenReturn(Optional.of(newSession));
        when(jpaDigitalItemRepository.save(any())).thenReturn(saved);

        Long resId = repository.updateDigitalItem(updatedDomain);
        assertEquals(7L, resId);

        verify(jpaDigitalItemRepository).findById(7L);
        verify(jpaDigitalSessionRepository).findById(20L);
        verify(jpaDigitalItemRepository).save(entityCaptor.capture());
        DigitalItemEntity toSave = entityCaptor.getValue();
        assertEquals("newdesc", toSave.getDescription());
        assertEquals(111L, toSave.getLat());
        assertEquals(222L, toSave.getLon());
        assertEquals("newlink", toSave.getLink());
        assertSame(updatedDomain.getStatus(), toSave.getStatus());

        // item not found -> IllegalArgumentException
        when(jpaDigitalItemRepository.findById(999L)).thenReturn(Optional.empty());
        DigitalItem missingItem = DigitalItem.builder().id(999L).digitalsessionid(1L).description("a").lat(1L).lon(1L).link("l").build();
        assertThrows(IllegalArgumentException.class, () -> repository.updateDigitalItem(missingItem));

        // session not found -> IllegalArgumentException
        when(jpaDigitalItemRepository.findById(7L)).thenReturn(Optional.of(existing)); // item exists again
        when(jpaDigitalSessionRepository.findById(555L)).thenReturn(Optional.empty());
        DigitalItem badSession = DigitalItem.builder().id(7L).digitalsessionid(555L).description("a").lat(1L).lon(1L).link("l").build();
        assertThrows(IllegalArgumentException.class, () -> repository.updateDigitalItem(badSession));
    }

    @Test
    void removeDigitalItem_delegates_to_jpa_delete() {
        DigitalItem domain = DigitalItem.builder()
                .id(42L)
                .digitalsessionid(3L)
                .description("toRemove")
                .lat(1L)
                .lon(2L)
                .link("x")
                .build();

        // no exception expected
        doNothing().when(jpaDigitalItemRepository).delete(any(DigitalItemEntity.class));
        repository.removeDigitalItem(domain);

        verify(jpaDigitalItemRepository).delete(entityCaptor.capture());
        DigitalItemEntity deleted = entityCaptor.getValue();
        assertEquals("toRemove", deleted.getDescription());
        assertEquals("x", deleted.getLink());
    }
}
