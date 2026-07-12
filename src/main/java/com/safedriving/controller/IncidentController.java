package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Incident;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.IncidentRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incidents")
@RequiredArgsConstructor
@Tag(name = "Incident Management")
public class IncidentController {

    private final IncidentRepository incidentRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Incident>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Incident list retrieved", incidentRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Incident>> getById(@PathVariable String id) {
        Incident entity = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Incident retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Incident>> create(@Valid @RequestBody Incident incident) {
        Incident saved = incidentRepository.save(incident);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Incident created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Incident>> update(@PathVariable String id, @Valid @RequestBody Incident incident) {
        if (!incidentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Incident not found: " + id);
        }
        incident.setId(id);
        Incident updated = incidentRepository.save(incident);
        return ResponseEntity.ok(ApiResponse.success("Incident updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!incidentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Incident not found: " + id);
        }
        incidentRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Incident deleted", null));
    }
}
