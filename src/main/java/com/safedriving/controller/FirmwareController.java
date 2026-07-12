package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Firmware;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.FirmwareRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/firmware")
@RequiredArgsConstructor
@Tag(name = "Firmware Management")
public class FirmwareController {

    private final FirmwareRepository firmwareRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Firmware>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Firmware list retrieved", firmwareRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Firmware>> getById(@PathVariable Integer id) {
        Firmware entity = firmwareRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Firmware not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Firmware retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Firmware>> create(@Valid @RequestBody Firmware firmware) {
        Firmware saved = firmwareRepository.save(firmware);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Firmware created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Firmware>> update(@PathVariable Integer id, @Valid @RequestBody Firmware firmware) {
        if (!firmwareRepository.existsById(id)) {
            throw new ResourceNotFoundException("Firmware not found: " + id);
        }
        firmware.setId(id);
        Firmware updated = firmwareRepository.save(firmware);
        return ResponseEntity.ok(ApiResponse.success("Firmware updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        if (!firmwareRepository.existsById(id)) {
            throw new ResourceNotFoundException("Firmware not found: " + id);
        }
        firmwareRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Firmware deleted", null));
    }
}
