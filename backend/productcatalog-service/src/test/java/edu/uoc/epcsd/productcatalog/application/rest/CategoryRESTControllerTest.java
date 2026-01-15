package edu.uoc.epcsd.productcatalog.application.rest;

import edu.uoc.epcsd.productcatalog.application.rest.request.CreateCategoryRequest;
import edu.uoc.epcsd.productcatalog.application.rest.request.FindCategoriesByCriteria;
import edu.uoc.epcsd.productcatalog.domain.Category;
import edu.uoc.epcsd.productcatalog.domain.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryRESTControllerTest {

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryRESTController controller;

    @Test
    void getAllCategories_returnsListFromService() {
        Category c = Category.builder().name("cat").description("d").build();
        List<Category> expected = List.of(c);
        when(categoryService.findAllCategories()).thenReturn(expected);

        List<Category> result = controller.getAllCategories();

        assertSame(expected, result);
        verify(categoryService).findAllCategories();
    }

    @Test
    void findCategoryById_present_and_absent() {
        Category c = Category.builder().name("one").description("d").build();

        when(categoryService.findCategoryById(1L)).thenReturn(Optional.of(c));
        var respPresent = controller.findCategoryById(1L);
        assertEquals(200, respPresent.getStatusCodeValue());
        assertEquals(c, respPresent.getBody());

        when(categoryService.findCategoryById(99L)).thenReturn(Optional.empty());
        var respAbsent = controller.findCategoryById(99L);
        assertEquals(404, respAbsent.getStatusCodeValue());
        assertNull(respAbsent.getBody());

        verify(categoryService).findCategoryById(1L);
        verify(categoryService).findCategoryById(99L);
    }

    @Test
    void findCategoriesByCriteria_success_and_parentMissing_throwsBadRequest() {
        FindCategoriesByCriteria criteria = new FindCategoriesByCriteria("n", "d", null);

        Category c = Category.builder().name("x").description("y").build();
        when(categoryService.findCategoriesByExample(any())).thenReturn(List.of(c));

        var okResp = controller.findCategoriesByCriteria(criteria);
        assertEquals(200, okResp.getStatusCodeValue());
        assertEquals(List.of(c), okResp.getBody());
        verify(categoryService).findCategoriesByExample(any());

        // now simulate missing parent -> service throws IllegalArgumentException
        Long missingParent = 77L;
        FindCategoriesByCriteria withParent = new FindCategoriesByCriteria("n2", "d2", missingParent);

        when(categoryService.findCategoriesByExample(any())).thenThrow(new IllegalArgumentException("no parent"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.findCategoriesByCriteria(withParent));
        assertEquals(400, ex.getStatus().value());
        // message should include the missing parent id
        assertNotNull(ex.getReason());
        assertTrue(ex.getReason().contains(missingParent.toString()));
        verify(categoryService, times(2)).findCategoriesByExample(any());
    }

    @Test
    void createCategory_success_and_missingParent_throwsBadRequest() {
        CreateCategoryRequest req = new CreateCategoryRequest(null, "new", "desc");

        when(categoryService.createCategory(any())).thenReturn(123L);

        org.springframework.web.context.request.RequestContextHolder.setRequestAttributes(
                new org.springframework.web.context.request.ServletRequestAttributes(
                        new org.springframework.mock.web.MockHttpServletRequest()
                )
        );

        var resp = controller.createCategory(req);
        assertEquals(201, resp.getStatusCodeValue());
        assertEquals(Long.valueOf(123L), resp.getBody());
        // Location header should be present and contain the id
        URI location = resp.getHeaders().getLocation();
        assertNotNull(location);
        assertTrue(location.toString().contains("/123"));

        verify(categoryService).createCategory(any());

        // clear request attributes to avoid leaking into other tests
        org.springframework.web.context.request.RequestContextHolder.resetRequestAttributes();

        // now simulate missing parent -> IllegalArgumentException from service
        CreateCategoryRequest bad = new CreateCategoryRequest(55L, "b", "d");

        when(categoryService.createCategory(any())).thenThrow(new IllegalArgumentException("no parent"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.createCategory(bad));
        assertEquals(400, ex.getStatus().value());
        assertNotNull(ex.getReason());
        assertTrue(ex.getReason().contains("55"));
        verify(categoryService, times(2)).createCategory(any());
    }
}
