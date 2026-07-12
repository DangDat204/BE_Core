package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Device;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.DeviceRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/devices")
@RequiredArgsConstructor
@Tag(name = "Device Management")
public class DeviceController {

    private final DeviceRepository deviceRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Device>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Device list retrieved", deviceRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Device>> getById(@PathVariable String id) {
        Device entity = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Device retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Device>> create(@Valid @RequestBody Device device) {
        Device saved = deviceRepository.save(device);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Device created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Device>> update(@PathVariable String id, @Valid @RequestBody Device device) {
        if (!deviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Device not found: " + id);
        }
        device.setId(id);
        Device updated = deviceRepository.save(device);
        return ResponseEntity.ok(ApiResponse.success("Device updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!deviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Device not found: " + id);
        }
        deviceRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Device deleted", null));
    }
}
