package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Address;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.AddressRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
@Tag(name = "Address Management")
public class AddressController {

    private final AddressRepository addressRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Address>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Address list retrieved", addressRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Address>> getById(@PathVariable String id) {
        Address entity = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Address retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Address>> create(@Valid @RequestBody Address address) {
        Address saved = addressRepository.save(address);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Address>> update(@PathVariable String id, @Valid @RequestBody Address address) {
        if (!addressRepository.existsById(id)) {
            throw new ResourceNotFoundException("Address not found: " + id);
        }
        address.setId(id);
        Address updated = addressRepository.save(address);
        return ResponseEntity.ok(ApiResponse.success("Address updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!addressRepository.existsById(id)) {
            throw new ResourceNotFoundException("Address not found: " + id);
        }
        addressRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Address deleted", null));
    }
}
