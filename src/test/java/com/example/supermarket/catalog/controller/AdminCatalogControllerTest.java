package com.example.supermarket.catalog.controller;

import com.example.supermarket.catalog.service.CatalogService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.supermarket.shared.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AdminCatalogControllerTest {
    @Test
    void invalidCategoryReturnsUniformValidationError() throws Exception {
        CatalogService service = mock(CatalogService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new AdminCatalogController(service))
            .setControllerAdvice(new GlobalExceptionHandler()).build();

        mvc.perform(post("/api/v1/admin/categories").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.path").value("/api/v1/admin/categories"));
        verify(service, never()).createCategory(any());
    }
}
