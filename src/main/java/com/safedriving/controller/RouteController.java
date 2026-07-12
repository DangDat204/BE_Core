package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Route;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.RouteRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/routes")
@RequiredArgsConstructor
@Tag(name = "Route Management")
public class RouteController {

    private final RouteRepository routeRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Route>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Route list retrieved", routeRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Route>> getById(@PathVariable String id) {
        Route entity = routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Route retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Route>> create(@Valid @RequestBody Route route) {
        Route saved = routeRepository.save(route);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Route created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Route>> update(@PathVariable String id, @Valid @RequestBody Route route) {
        if (!routeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Route not found: " + id);
        }
        route.setId(id);
        Route updated = routeRepository.save(route);
        return ResponseEntity.ok(ApiResponse.success("Route updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!routeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Route not found: " + id);
        }
        routeRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Route deleted", null));
    }
}
