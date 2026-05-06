package com.hospitality.concierge.service;

import com.hospitality.concierge.dto.ConciergeDtos;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ConciergeService {

    // "IA generativa" simulada: genera un itinerario a partir de reglas simples
    public ConciergeDtos.ItineraryResponse generateItinerary(ConciergeDtos.ItineraryRequest req) {
        int days = Math.max(1, Math.min(req.days, 7));
        String city = req.city.trim();
        String profile = req.guestProfile.toLowerCase(Locale.ROOT);

        List<String> base = new ArrayList<>();
        base.add("Desayuno recomendado en una cafetería local.");
        if (profile.contains("familia")) base.add("Actividad familiar: museo interactivo o parque temático.");
        if (profile.contains("pareja")) base.add("Plan romántico: mirador al atardecer y cena con reserva.");
        if (profile.contains("aventura")) base.add("Aventura: tour guiado + actividad al aire libre.");
        if (profile.contains("negocios")) base.add("Ruta eficiente: coworking cercano + cena rápida de negocios.");
        base.add("Sugerencia cultural: visita a un punto histórico principal.");
        base.add("Recomendación gastronómica: plato típico del destino.");

        List<String> plan = new ArrayList<>();
        for (int d = 1; d <= days; d++) {
            plan.add("Día " + d + " en " + city + ": " + String.join(" | ", base));
        }
        return new ConciergeDtos.ItineraryResponse(city, days, plan);
    }

    // Servicio 2: solicitudes (simulación en memoria)
    private final Map<String, String> requestStatus = new HashMap<>();

    public ConciergeDtos.ServiceRequestResponse createRequest(ConciergeDtos.ServiceRequestCreate req) {
        String id = UUID.randomUUID().toString();
        requestStatus.put(id, "CREADA");
        return new ConciergeDtos.ServiceRequestResponse(id, "CREADA", "Solicitud registrada: " + req.type);
    }

    public ConciergeDtos.ServiceRequestResponse getRequest(String requestId) {
        String status = requestStatus.get(requestId);
        if (status == null) {
            return new ConciergeDtos.ServiceRequestResponse(requestId, "NO_ENCONTRADA", "No existe una solicitud con ese ID.");
        }
        return new ConciergeDtos.ServiceRequestResponse(requestId, status, "Estado actual de la solicitud.");
    }
}

