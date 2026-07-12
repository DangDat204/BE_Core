package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Stop;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.StopRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stops")
@RequiredArgsConstructor
@Tag(name = "Stop Management")
public class StopController {

    private final StopRepository stopRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Stop>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Stop list retrieved", stopRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Stop>> getById(@PathVariable String id) {
        Stop entity = stopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stop not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Stop retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Stop>> create(@Valid @RequestBody Stop stop) {
        Stop saved = stopRepository.save(stop);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Stop created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Stop>> update(@PathVariable String id, @Valid @RequestBody Stop stop) {
        if (!stopRepository.existsById(id)) {
            throw new ResourceNotFoundException("Stop not found: " + id);
        }
        stop.setId(id);
        Stop updated = stopRepository.save(stop);
        return ResponseEntity.ok(ApiResponse.success("Stop updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!stopRepository.existsById(id)) {
            throw new ResourceNotFoundException("Stop not found: " + id);
        }
        stopRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Stop deleted", null));
    }
}
