package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.RouteStop;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.RouteStopRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/route-stops")
@RequiredArgsConstructor
@Tag(name = "RouteStop Management")
public class RouteStopController {

    private final RouteStopRepository routeStopRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RouteStop>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("RouteStop list retrieved", routeStopRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RouteStop>> getById(@PathVariable String id) {
        RouteStop entity = routeStopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RouteStop not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("RouteStop retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RouteStop>> create(@Valid @RequestBody RouteStop routeStop) {
        RouteStop saved = routeStopRepository.save(routeStop);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("RouteStop created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RouteStop>> update(@PathVariable String id, @Valid @RequestBody RouteStop routeStop) {
        if (!routeStopRepository.existsById(id)) {
            throw new ResourceNotFoundException("RouteStop not found: " + id);
        }
        routeStop.setId(id);
        RouteStop updated = routeStopRepository.save(routeStop);
        return ResponseEntity.ok(ApiResponse.success("RouteStop updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!routeStopRepository.existsById(id)) {
            throw new ResourceNotFoundException("RouteStop not found: " + id);
        }
        routeStopRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("RouteStop deleted", null));
    }
}
