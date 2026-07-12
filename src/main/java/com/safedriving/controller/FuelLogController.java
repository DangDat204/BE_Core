package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.FuelLog;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.FuelLogRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fuel-logs")
@RequiredArgsConstructor
@Tag(name = "FuelLog Management")
public class FuelLogController {

    private final FuelLogRepository fuelLogRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FuelLog>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("FuelLog list retrieved", fuelLogRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FuelLog>> getById(@PathVariable String id) {
        FuelLog entity = fuelLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FuelLog not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("FuelLog retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FuelLog>> create(@Valid @RequestBody FuelLog fuelLog) {
        FuelLog saved = fuelLogRepository.save(fuelLog);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("FuelLog created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FuelLog>> update(@PathVariable String id, @Valid @RequestBody FuelLog fuelLog) {
        if (!fuelLogRepository.existsById(id)) {
            throw new ResourceNotFoundException("FuelLog not found: " + id);
        }
        fuelLog.setId(id);
        FuelLog updated = fuelLogRepository.save(fuelLog);
        return ResponseEntity.ok(ApiResponse.success("FuelLog updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!fuelLogRepository.existsById(id)) {
            throw new ResourceNotFoundException("FuelLog not found: " + id);
        }
        fuelLogRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("FuelLog deleted", null));
    }
}
