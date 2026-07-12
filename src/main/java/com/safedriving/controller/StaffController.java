package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Staff;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.StaffRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
@Tag(name = "Staff Management")
public class StaffController {

    private final StaffRepository staffRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Staff>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Staff list retrieved", staffRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Staff>> getById(@PathVariable String id) {
        Staff entity = staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Staff retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Staff>> create(@Valid @RequestBody Staff staff) {
        Staff saved = staffRepository.save(staff);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Staff created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Staff>> update(@PathVariable String id, @Valid @RequestBody Staff staff) {
        if (!staffRepository.existsById(id)) {
            throw new ResourceNotFoundException("Staff not found: " + id);
        }
        staff.setId(id);
        Staff updated = staffRepository.save(staff);
        return ResponseEntity.ok(ApiResponse.success("Staff updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!staffRepository.existsById(id)) {
            throw new ResourceNotFoundException("Staff not found: " + id);
        }
        staffRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Staff deleted", null));
    }
}
