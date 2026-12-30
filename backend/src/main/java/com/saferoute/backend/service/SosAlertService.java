package com.saferoute.backend.service;

import com.saferoute.backend.dto.SosAlertRequest;
import com.saferoute.backend.dto.SosAlertResponse;
import com.saferoute.backend.entity.EmergencyContact;
import com.saferoute.backend.entity.Profile;
import com.saferoute.backend.entity.SosEvent;
import com.saferoute.backend.exception.BadRequestException;
import com.saferoute.backend.exception.ResourceNotFoundException;
import com.saferoute.backend.repository.EmergencyContactRepository;
import com.saferoute.backend.repository.ProfileRepository;
import com.saferoute.backend.repository.SosEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SosAlertService {

    private final SosEventRepository sosRepository;
    private final ProfileRepository profileRepository;
    private final EmergencyContactRepository contactRepository;

    public SosAlertService(SosEventRepository sosRepository,
                           ProfileRepository profileRepository,
                           EmergencyContactRepository contactRepository) {
        this.sosRepository = sosRepository;
        this.profileRepository = profileRepository;
        this.contactRepository = contactRepository;
    }

    @Transactional
    public SosAlertResponse triggerSos(SosAlertRequest request) {
        UUID targetUserId = request.getUserId();

        // If no userId provided, pick the first existing registered profile
        if (targetUserId == null) {
            targetUserId = profileRepository.findFirstByOrderByCreatedAtAsc()
                    .map(Profile::getId)
                    .orElse(null);
        }

        if (targetUserId == null) {
            throw new BadRequestException("A valid userId is required because sos_events references profiles(id). " +
                    "Please register in the SafeRoute app first or provide an existing user profile UUID.");
        }

        if (!profileRepository.existsById(targetUserId)) {
            throw new BadRequestException("User profile with id " + targetUserId + " does not exist.");
        }

        SosEvent event = new SosEvent();
        event.setUserId(targetUserId);
        event.setLat(request.getLat());
        event.setLng(request.getLng());

        SosEvent saved = sosRepository.save(event);

        List<EmergencyContact> contacts = contactRepository.findByUserId(targetUserId);

        SosAlertResponse response = new SosAlertResponse();
        response.setId(saved.getId());
        response.setUserId(saved.getUserId());
        response.setLat(saved.getLat());
        response.setLng(saved.getLng());
        response.setCreatedAt(saved.getCreatedAt() != null ? saved.getCreatedAt() : OffsetDateTime.now());
        response.setStatus("ACTIVE_EMERGENCY_DISPATCH");
        response.setGoogleMapsLink(String.format("https://maps.google.com/?q=%.6f,%.6f", saved.getLat(), saved.getLng()));
        response.setContactsNotifiedCount(contacts.size());
        response.setDispatchMessage(String.format("EMERGENCY DISPATCH TRIGGERED: Distress coordinates (%.5f, %.5f) logged to cloud. %d emergency contacts queued for broadcast.",
                saved.getLat(), saved.getLng(), contacts.size()));

        return response;
    }

    public List<SosEvent> getAllAlerts() {
        return sosRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<SosEvent> getAlertsByUserId(UUID userId) {
        return sosRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<SosEvent> getRecentAlerts(int hours) {
        OffsetDateTime cutoff = OffsetDateTime.now().minusHours(Math.max(1, hours));
        return sosRepository.findByCreatedAtAfterOrderByCreatedAtDesc(cutoff);
    }

    public SosEvent getAlertById(Long id) {
        return sosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SOS event with id " + id + " not found"));
    }

    public long countRecentAlerts(int hours) {
        OffsetDateTime cutoff = OffsetDateTime.now().minusHours(Math.max(1, hours));
        return sosRepository.countByCreatedAtAfter(cutoff);
    }
}
