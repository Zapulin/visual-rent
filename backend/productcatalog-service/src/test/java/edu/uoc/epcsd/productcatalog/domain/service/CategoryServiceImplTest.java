package edu.uoc.epcsd.productcatalog.domain.service;

import edu.uoc.epcsd.productcatalog.domain.Category;
import edu.uoc.epcsd.productcatalog.domain.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl sut;

    @Test
    void findAllCategories_delegatesToRepository_andReturnsList() {
        Category c = Category.builder().name("cat").description("d").build();
        List<Category> expected = List.of(c);
        when(categoryRepository.findAllCategories()).thenReturn(expected);

        List<Category> result = sut.findAllCategories();

        assertSame(expected, result);
        verify(categoryRepository).findAllCategories();
    }

    @Test
    void findCategoryById_present_and_absent() {
        Category c = Category.builder().name("one").description("d").build();

        when(categoryRepository.findCategoryById(1L)).thenReturn(Optional.of(c));
        Optional<Category> present = sut.findCategoryById(1L);
        assertTrue(present.isPresent());
        assertEquals(c, present.get());

        when(categoryRepository.findCategoryById(99L)).thenReturn(Optional.empty());
        Optional<Category> absent = sut.findCategoryById(99L);
        assertTrue(absent.isEmpty());

        verify(categoryRepository).findCategoryById(1L);
        verify(categoryRepository).findCategoryById(99L);
    }

    @Test
    void findCategoriesByExample_withExample_and_withNull_delegatesAndReturns() {
        Category example = Category.builder().name("ex").description("desc").build();
        Category c = Category.builder().name("x").description("y").build();

        when(categoryRepository.findCategoriesByExample(example)).thenReturn(List.of(c));
        List<Category> res = sut.findCategoriesByExample(example);
        assertEquals(1, res.size());
        assertEquals(c, res.get(0));
        verify(categoryRepository).findCategoriesByExample(example);

        // also exercise null input path (delegates as-is)
        when(categoryRepository.findCategoriesByExample(null)).thenReturn(List.of());
        List<Category> resNull = sut.findCategoriesByExample(null);
        assertNotNull(resNull);
        assertTrue(resNull.isEmpty());
        verify(categoryRepository).findCategoriesByExample(null);
    }

    @Test
    void createCategory_delegatesAndReturnsId() {
        Category toCreate = Category.builder().name("new").description("nd").build();
        when(categoryRepository.createCategory(toCreate)).thenReturn(42L);

        Long id = sut.createCategory(toCreate);

        assertEquals(Long.valueOf(42L), id);
        verify(categoryRepository).createCategory(toCreate);
    }
}
