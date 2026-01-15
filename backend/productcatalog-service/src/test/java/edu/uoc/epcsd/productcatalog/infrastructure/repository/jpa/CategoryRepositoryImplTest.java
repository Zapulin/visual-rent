package edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa;

import edu.uoc.epcsd.productcatalog.domain.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Example;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryRepositoryImplTest {

    @Mock
    SpringDataCategoryRepository jpaRepository;

    @InjectMocks
    CategoryRepositoryImpl repository;

    @Test
    void findAllCategories_mapsEntitiesToDomain() throws Exception {
        Category domain = Category.builder().name("c1").description("d1").build();
        CategoryEntity entity = CategoryEntity.fromDomain(domain);
        setId(entity, 1L);

        when(jpaRepository.findAll()).thenReturn(List.of(entity));

        List<Category> res = repository.findAllCategories();

        assertNotNull(res);
        assertEquals(1, res.size());
        assertEquals(Long.valueOf(1L), res.get(0).getId());
        assertEquals("c1", res.get(0).getName());

        verify(jpaRepository).findAll();
    }

    @Test
    void findCategoryById_present_and_absent() throws Exception {
        Category domain = Category.builder().name("c2").description("d2").build();
        CategoryEntity entity = CategoryEntity.fromDomain(domain);
        setId(entity, 2L);

        when(jpaRepository.findById(2L)).thenReturn(Optional.of(entity));
        Optional<Category> present = repository.findCategoryById(2L);
        assertTrue(present.isPresent());
        assertEquals(Long.valueOf(2L), present.get().getId());

        when(jpaRepository.findById(99L)).thenReturn(Optional.empty());
        Optional<Category> absent = repository.findCategoryById(99L);
        assertTrue(absent.isEmpty());

        verify(jpaRepository).findById(2L);
        verify(jpaRepository).findById(99L);
    }

    @Test
    void findCategoriesByExample_withoutParent_callsFindAllWithExample() throws Exception {
        Category example = Category.builder().name("ex").description("desc").build();
        CategoryEntity entity = CategoryEntity.fromDomain(example);
        setId(entity, 3L);

        when(jpaRepository.findAll(any(Example.class))).thenReturn(List.of(entity));

        List<Category> res = repository.findCategoriesByExample(example);

        assertNotNull(res);
        assertEquals(1, res.size());
        assertEquals("ex", res.get(0).getName());

        // no parent lookup should happen
        verify(jpaRepository, never()).findById(anyLong());
        verify(jpaRepository).findAll(any(Example.class));
    }

    @Test
    void findCategoriesByExample_withParent_setsParentAndReturnsList() throws Exception {
        Long parentId = 5L;
        Category example = Category.builder().name("withParent").description("d").parentId(parentId).build();

        CategoryEntity parentEntity = CategoryEntity.builder().name("p").description("pd").build();
        setId(parentEntity, parentId);

        CategoryEntity entity = CategoryEntity.fromDomain(example);
        setId(entity, 4L);
        // the repository will set parent from findById; returned list can include entity
        when(jpaRepository.findById(parentId)).thenReturn(Optional.of(parentEntity));
        when(jpaRepository.findAll(any(Example.class))).thenReturn(List.of(entity));

        List<Category> res = repository.findCategoriesByExample(example);

        assertNotNull(res);
        assertEquals(1, res.size());
        // ensure parent lookup was invoked
        verify(jpaRepository).findById(parentId);
        verify(jpaRepository).findAll(any(Example.class));
    }

    @Test
    void findCategoriesByExample_withParent_missing_throws() {
        Long parentId = 7L;
        Category example = Category.builder().name("badParent").description("d").parentId(parentId).build();

        when(jpaRepository.findById(parentId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> repository.findCategoriesByExample(example));
        verify(jpaRepository).findById(parentId);
        verify(jpaRepository, never()).findAll(any(Example.class));
    }

    @Test
    void createCategory_withoutParent_savesAndReturnsId() throws Exception {
        Category toCreate = Category.builder().name("new").description("nd").build();
        CategoryEntity saved = CategoryEntity.fromDomain(toCreate);
        setId(saved, 11L);

        when(jpaRepository.save(any(CategoryEntity.class))).thenReturn(saved);

        Long id = repository.createCategory(toCreate);
        assertEquals(Long.valueOf(11L), id);

        ArgumentCaptor<CategoryEntity> captor = ArgumentCaptor.forClass(CategoryEntity.class);
        verify(jpaRepository).save(captor.capture());
        CategoryEntity passed = captor.getValue();
        assertNull(passed.getParent());
    }

    @Test
    void createCategory_withParent_succeeds_and_missing_parent_throws() throws Exception {
        Long parentId = 21L;
        Category withParent = Category.builder().name("child").description("d").parentId(parentId).build();

        CategoryEntity parentEntity = CategoryEntity.builder().name("par").description("pd").build();
        setId(parentEntity, parentId);

        CategoryEntity saved = CategoryEntity.fromDomain(withParent);
        setId(saved, 22L);

        when(jpaRepository.findById(parentId)).thenReturn(Optional.of(parentEntity));
        when(jpaRepository.save(any(CategoryEntity.class))).thenReturn(saved);

        Long id = repository.createCategory(withParent);
        assertEquals(Long.valueOf(22L), id);
        verify(jpaRepository).findById(parentId);
        verify(jpaRepository).save(any(CategoryEntity.class));

        // missing parent -> exception
        when(jpaRepository.findById(99L)).thenReturn(Optional.empty());
        Category bad = Category.builder().name("x").description("y").parentId(99L).build();
        assertThrows(IllegalArgumentException.class, () -> repository.createCategory(bad));
        verify(jpaRepository).findById(99L);
    }

    // helpers for setting id on entities (id is declared in a superclass)
    private static void setId(Object target, Long id) throws Exception {
        Field f = findField(target.getClass(), "id");
        f.setAccessible(true);
        f.set(target, id);
    }

    private static Field findField(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        throw new AssertionError("Field '" + name + "' not found in class hierarchy");
    }
}
