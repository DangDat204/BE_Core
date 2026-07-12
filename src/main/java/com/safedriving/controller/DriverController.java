package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Driver;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.DriverRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/drivers")
@RequiredArgsConstructor
@Tag(name = "Driver Management")
public class DriverController {

    private final DriverRepository driverRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Driver>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Driver list retrieved", driverRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Driver>> getById(@PathVariable String id) {
        Driver entity = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Driver retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Driver>> create(@Valid @RequestBody Driver driver) {
        Driver saved = driverRepository.save(driver);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Driver created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Driver>> update(@PathVariable String id, @Valid @RequestBody Driver driver) {
        if (!driverRepository.existsById(id)) {
            throw new ResourceNotFoundException("Driver not found: " + id);
        }
        driver.setId(id);
        Driver updated = driverRepository.save(driver);
        return ResponseEntity.ok(ApiResponse.success("Driver updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!driverRepository.existsById(id)) {
            throw new ResourceNotFoundException("Driver not found: " + id);
        }
        driverRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Driver deleted", null));
    }
}
