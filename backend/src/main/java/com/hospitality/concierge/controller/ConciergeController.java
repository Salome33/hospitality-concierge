package com.hospitality.concierge.controller;

import com.hospitality.concierge.dto.ConciergeDtos;
import com.hospitality.concierge.service.ConciergeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/concierge")
public class ConciergeController {
    private final ConciergeService conciergeService;

    public ConciergeController(ConciergeService conciergeService) {
        this.conciergeService = conciergeService;
    }

    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    // Servicio 1
    @PostMapping("/itinerary")
    public ResponseEntity<ConciergeDtos.ItineraryResponse> itinerary(@Valid @RequestBody ConciergeDtos.ItineraryRequest req) {
        return ResponseEntity.ok(conciergeService.generateItinerary(req));
    }

    // Servicio 2
    @PostMapping("/requests")
    public ResponseEntity<ConciergeDtos.ServiceRequestResponse> createRequest(@Valid @RequestBody ConciergeDtos.ServiceRequestCreate req) {
        return ResponseEntity.ok(conciergeService.createRequest(req));
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<ConciergeDtos.ServiceRequestResponse> getRequest(@PathVariable("id") String id) {
        return ResponseEntity.ok(conciergeService.getRequest(id));
    }
}

