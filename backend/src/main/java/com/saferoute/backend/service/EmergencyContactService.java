package com.saferoute.backend.service;

import com.saferoute.backend.dto.EmergencyContactDto;
import com.saferoute.backend.entity.EmergencyContact;
import com.saferoute.backend.entity.Profile;
import com.saferoute.backend.exception.BadRequestException;
import com.saferoute.backend.exception.ResourceNotFoundException;
import com.saferoute.backend.repository.EmergencyContactRepository;
import com.saferoute.backend.repository.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EmergencyContactService {

    private final EmergencyContactRepository contactRepository;
    private final ProfileRepository profileRepository;

    public EmergencyContactService(EmergencyContactRepository contactRepository, ProfileRepository profileRepository) {
        this.contactRepository = contactRepository;
        this.profileRepository = profileRepository;
    }

    public List<EmergencyContactDto> getAllContacts() {
        return contactRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<EmergencyContactDto> getContactsByUserId(UUID userId) {
        return contactRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public EmergencyContactDto getContactById(Long id) {
        EmergencyContact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency contact with id " + id + " not found"));
        return toDto(contact);
    }

    @Transactional
    public EmergencyContactDto createContact(EmergencyContactDto dto) {
        UUID targetUserId = dto.getUserId();

        // If no userId is supplied in the request, try to find an existing profile (e.g. for testing)
        if (targetUserId == null) {
            targetUserId = profileRepository.findFirstByOrderByCreatedAtAsc()
                    .map(Profile::getId)
                    .orElse(null);
        }

        if (targetUserId == null) {
            throw new BadRequestException("A valid userId is required because emergency_contacts references profiles(id). " +
                    "Please register a user in the app first or pass an existing userId.");
        }

        // Verify profile exists
        if (!profileRepository.existsById(targetUserId)) {
            throw new BadRequestException("Profile with userId " + targetUserId + " does not exist in the database.");
        }

        EmergencyContact contact = new EmergencyContact();
        contact.setUserId(targetUserId);
        contact.setName(dto.getName().trim());
        contact.setPhone(dto.getPhone().trim());

        EmergencyContact saved = contactRepository.save(contact);
        return toDto(saved);
    }

    @Transactional
    public EmergencyContactDto updateContact(Long id, EmergencyContactDto dto) {
        EmergencyContact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency contact with id " + id + " not found"));

        if (dto.getName() != null && !dto.getName().isBlank()) {
            contact.setName(dto.getName().trim());
        }
        if (dto.getPhone() != null && !dto.getPhone().isBlank()) {
            contact.setPhone(dto.getPhone().trim());
        }

        EmergencyContact updated = contactRepository.save(contact);
        return toDto(updated);
    }

    @Transactional
    public void deleteContact(Long id) {
        if (!contactRepository.existsById(id)) {
            throw new ResourceNotFoundException("Emergency contact with id " + id + " not found");
        }
        contactRepository.deleteById(id);
    }

    private EmergencyContactDto toDto(EmergencyContact contact) {
        return new EmergencyContactDto(
                contact.getId(),
                contact.getUserId(),
                contact.getName(),
                contact.getPhone()
        );
    }
}
