package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.VehicleType;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.VehicleTypeRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicle-types")
@RequiredArgsConstructor
@Tag(name = "VehicleType Management")
public class VehicleTypeController {

    private final VehicleTypeRepository vehicleTypeRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleType>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("VehicleType list retrieved", vehicleTypeRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleType>> getById(@PathVariable Short id) {
        VehicleType entity = vehicleTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehicleType not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("VehicleType retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleType>> create(@Valid @RequestBody VehicleType vehicleType) {
        VehicleType saved = vehicleTypeRepository.save(vehicleType);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("VehicleType created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleType>> update(@PathVariable Short id, @Valid @RequestBody VehicleType vehicleType) {
        if (!vehicleTypeRepository.existsById(id)) {
            throw new ResourceNotFoundException("VehicleType not found: " + id);
        }
        vehicleType.setId(id);
        VehicleType updated = vehicleTypeRepository.save(vehicleType);
        return ResponseEntity.ok(ApiResponse.success("VehicleType updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Short id) {
        if (!vehicleTypeRepository.existsById(id)) {
            throw new ResourceNotFoundException("VehicleType not found: " + id);
        }
        vehicleTypeRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("VehicleType deleted", null));
    }
}
