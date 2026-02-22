package com.kubemanager.appstore.adapter.in.rest;

import com.kubemanager.appstore.adapter.in.rest.dto.AppCategoryResponse;
import com.kubemanager.appstore.adapter.in.rest.mapper.AppstoreRestMapper;
import com.kubemanager.appstore.application.port.out.AppCategoryPersistencePort;
import com.kubemanager.common.core.dto.ApiResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appstore/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final AppCategoryPersistencePort categoryPersistencePort;
    private final AppstoreRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AppCategoryResponse>>> listCategories() {
        var categories = categoryPersistencePort.findAll();
        var response = categories.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }
}
