package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.LicenseClass;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.LicenseClassRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/license-classes")
@RequiredArgsConstructor
@Tag(name = "LicenseClass Management")
public class LicenseClassController {

    private final LicenseClassRepository licenseClassRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<LicenseClass>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("LicenseClass list retrieved", licenseClassRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LicenseClass>> getById(@PathVariable Short id) {
        LicenseClass entity = licenseClassRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LicenseClass not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("LicenseClass retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LicenseClass>> create(@Valid @RequestBody LicenseClass licenseClass) {
        LicenseClass saved = licenseClassRepository.save(licenseClass);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("LicenseClass created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LicenseClass>> update(@PathVariable Short id, @Valid @RequestBody LicenseClass licenseClass) {
        if (!licenseClassRepository.existsById(id)) {
            throw new ResourceNotFoundException("LicenseClass not found: " + id);
        }
        licenseClass.setId(id);
        LicenseClass updated = licenseClassRepository.save(licenseClass);
        return ResponseEntity.ok(ApiResponse.success("LicenseClass updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Short id) {
        if (!licenseClassRepository.existsById(id)) {
            throw new ResourceNotFoundException("LicenseClass not found: " + id);
        }
        licenseClassRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("LicenseClass deleted", null));
    }
}
