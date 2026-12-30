package com.saferoute.backend.controller;

import com.saferoute.backend.dto.ApiResponse;
import com.saferoute.backend.dto.EmergencyContactDto;
import com.saferoute.backend.service.EmergencyContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contacts")
@Tag(name = "Emergency Contacts", description = "Endpoints for managing emergency contacts for SOS dispatch")
public class EmergencyContactController {

    private final EmergencyContactService contactService;

    public EmergencyContactController(EmergencyContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    @Operation(summary = "List all emergency contacts (optionally filtered by userId)")
    public ResponseEntity<ApiResponse<List<EmergencyContactDto>>> getContacts(
            @RequestParam(required = false) UUID userId) {
        List<EmergencyContactDto> contacts = (userId != null)
                ? contactService.getContactsByUserId(userId)
                : contactService.getAllContacts();
        return ResponseEntity.ok(ApiResponse.ok("Contacts retrieved successfully", contacts));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get single emergency contact by ID")
    public ResponseEntity<ApiResponse<EmergencyContactDto>> getContactById(@PathVariable Long id) {
        EmergencyContactDto contact = contactService.getContactById(id);
        return ResponseEntity.ok(ApiResponse.ok("Contact found", contact));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all emergency contacts for a specific user")
    public ResponseEntity<ApiResponse<List<EmergencyContactDto>>> getContactsByUser(@PathVariable UUID userId) {
        List<EmergencyContactDto> contacts = contactService.getContactsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok("User contacts retrieved", contacts));
    }

    @PostMapping
    @Operation(summary = "Add a new emergency contact")
    public ResponseEntity<ApiResponse<EmergencyContactDto>> createContact(
            @Valid @RequestBody EmergencyContactDto dto) {
        EmergencyContactDto created = contactService.createContact(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Emergency contact saved successfully", created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing emergency contact")
    public ResponseEntity<ApiResponse<EmergencyContactDto>> updateContact(
            @PathVariable Long id,
            @Valid @RequestBody EmergencyContactDto dto) {
        EmergencyContactDto updated = contactService.updateContact(id, dto);
        return ResponseEntity.ok(ApiResponse.ok("Emergency contact updated", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an emergency contact")
    public ResponseEntity<ApiResponse<Void>> deleteContact(@PathVariable Long id) {
        contactService.deleteContact(id);
        return ResponseEntity.ok(ApiResponse.ok("Emergency contact deleted successfully"));
    }
}
