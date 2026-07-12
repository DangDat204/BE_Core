package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.TripProgress;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.TripProgressRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trip-progress")
@RequiredArgsConstructor
@Tag(name = "TripProgress Management")
public class TripProgressController {

    private final TripProgressRepository tripProgressRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TripProgress>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("TripProgress list retrieved", tripProgressRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TripProgress>> getById(@PathVariable String id) {
        TripProgress entity = tripProgressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TripProgress not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("TripProgress retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TripProgress>> create(@Valid @RequestBody TripProgress tripProgress) {
        TripProgress saved = tripProgressRepository.save(tripProgress);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("TripProgress created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TripProgress>> update(@PathVariable String id, @Valid @RequestBody TripProgress tripProgress) {
        if (!tripProgressRepository.existsById(id)) {
            throw new ResourceNotFoundException("TripProgress not found: " + id);
        }
        tripProgress.setId(id);
        TripProgress updated = tripProgressRepository.save(tripProgress);
        return ResponseEntity.ok(ApiResponse.success("TripProgress updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!tripProgressRepository.existsById(id)) {
            throw new ResourceNotFoundException("TripProgress not found: " + id);
        }
        tripProgressRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("TripProgress deleted", null));
    }
}
