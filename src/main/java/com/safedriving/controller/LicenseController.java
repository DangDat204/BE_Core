package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.License;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.LicenseRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/licenses")
@RequiredArgsConstructor
@Tag(name = "License Management")
public class LicenseController {

    private final LicenseRepository licenseRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<License>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("License list retrieved", licenseRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<License>> getById(@PathVariable String id) {
        License entity = licenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("License not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("License retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<License>> create(@Valid @RequestBody License license) {
        License saved = licenseRepository.save(license);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("License created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<License>> update(@PathVariable String id, @Valid @RequestBody License license) {
        if (!licenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("License not found: " + id);
        }
        license.setId(id);
        License updated = licenseRepository.save(license);
        return ResponseEntity.ok(ApiResponse.success("License updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!licenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("License not found: " + id);
        }
        licenseRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("License deleted", null));
    }
}
