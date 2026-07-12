package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.VehicleLog;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.VehicleLogRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicle-logs")
@RequiredArgsConstructor
@Tag(name = "VehicleLog Management")
public class VehicleLogController {

    private final VehicleLogRepository vehicleLogRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleLog>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("VehicleLog list retrieved", vehicleLogRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleLog>> getById(@PathVariable Long id) {
        VehicleLog entity = vehicleLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehicleLog not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("VehicleLog retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleLog>> create(@Valid @RequestBody VehicleLog vehicleLog) {
        VehicleLog saved = vehicleLogRepository.save(vehicleLog);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("VehicleLog created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleLog>> update(@PathVariable Long id, @Valid @RequestBody VehicleLog vehicleLog) {
        if (!vehicleLogRepository.existsById(id)) {
            throw new ResourceNotFoundException("VehicleLog not found: " + id);
        }
        vehicleLog.setId(id);
        VehicleLog updated = vehicleLogRepository.save(vehicleLog);
        return ResponseEntity.ok(ApiResponse.success("VehicleLog updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        if (!vehicleLogRepository.existsById(id)) {
            throw new ResourceNotFoundException("VehicleLog not found: " + id);
        }
        vehicleLogRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("VehicleLog deleted", null));
    }
}
