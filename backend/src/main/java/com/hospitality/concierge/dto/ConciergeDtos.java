package com.hospitality.concierge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class ConciergeDtos {
    // Servicio 1: Sugerencias tipo "IA generativa" (simulada)
    public static class ItineraryRequest {
        @NotBlank public String city;
        @NotBlank @Size(min = 5) public String guestProfile; // ej: "pareja, aventura"
        public int days = 1;
    }

    public static class ItineraryResponse {
        public String city;
        public int days;
        public List<String> plan;
        public ItineraryResponse(String city, int days, List<String> plan) { this.city = city; this.days = days; this.plan = plan; }
    }

    // Servicio 2: Gestión de solicitudes (ej: reserva/concierge request)
    public static class ServiceRequestCreate {
        @NotBlank public String type; // ej: "TAXI", "RESTAURANTE", "LIMPIEZA"
        @NotBlank @Size(min = 10) public String details;
    }

    public static class ServiceRequestResponse {
        public String requestId;
        public String status;
        public String message;
        public ServiceRequestResponse(String requestId, String status, String message) {
            this.requestId = requestId; this.status = status; this.message = message;
        }
    }
}

