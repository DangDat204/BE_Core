package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.MaintenanceRecord;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.MaintenanceRecordRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/maintenance-records")
@RequiredArgsConstructor
@Tag(name = "MaintenanceRecord Management")
public class MaintenanceRecordController {

    private final MaintenanceRecordRepository maintenanceRecordRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MaintenanceRecord>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("MaintenanceRecord list retrieved", maintenanceRecordRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MaintenanceRecord>> getById(@PathVariable String id) {
        MaintenanceRecord entity = maintenanceRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MaintenanceRecord not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("MaintenanceRecord retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MaintenanceRecord>> create(@Valid @RequestBody MaintenanceRecord maintenanceRecord) {
        MaintenanceRecord saved = maintenanceRecordRepository.save(maintenanceRecord);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("MaintenanceRecord created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MaintenanceRecord>> update(@PathVariable String id, @Valid @RequestBody MaintenanceRecord maintenanceRecord) {
        if (!maintenanceRecordRepository.existsById(id)) {
            throw new ResourceNotFoundException("MaintenanceRecord not found: " + id);
        }
        maintenanceRecord.setId(id);
        MaintenanceRecord updated = maintenanceRecordRepository.save(maintenanceRecord);
        return ResponseEntity.ok(ApiResponse.success("MaintenanceRecord updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!maintenanceRecordRepository.existsById(id)) {
            throw new ResourceNotFoundException("MaintenanceRecord not found: " + id);
        }
        maintenanceRecordRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("MaintenanceRecord deleted", null));
    }
}
