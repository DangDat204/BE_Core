package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Trip;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.TripRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trips")
@RequiredArgsConstructor
@Tag(name = "Trip Management")
public class TripController {

    private final TripRepository tripRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Trip>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Trip list retrieved", tripRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Trip>> getById(@PathVariable String id) {
        Trip entity = tripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Trip retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Trip>> create(@Valid @RequestBody Trip trip) {
        Trip saved = tripRepository.save(trip);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Trip created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Trip>> update(@PathVariable String id, @Valid @RequestBody Trip trip) {
        if (!tripRepository.existsById(id)) {
            throw new ResourceNotFoundException("Trip not found: " + id);
        }
        trip.setId(id);
        Trip updated = tripRepository.save(trip);
        return ResponseEntity.ok(ApiResponse.success("Trip updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!tripRepository.existsById(id)) {
            throw new ResourceNotFoundException("Trip not found: " + id);
        }
        tripRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Trip deleted", null));
    }
}
