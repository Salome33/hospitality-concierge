package com.hospitality.concierge;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void pingReturns200() throws Exception {
        mockMvc.perform(get("/api/concierge/ping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void registerLoginAndServicesWork() throws Exception {
        String uniqueEmail = "test+" + UUID.randomUUID() + "@concierge.com";
        String registerBody = """
                {"email":"%s","password":"123456"}
                """.formatted(uniqueEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists());

        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn().getResponse().getContentAsString();

        JsonNode loginJson = objectMapper.readTree(loginResponse);
        String token = loginJson.get("token").asText();

        String itineraryBody = """
                {"city":"Cartagena","guestProfile":"pareja, aventura","days":2}
                """;

        mockMvc.perform(post("/api/concierge/itinerary")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itineraryBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Cartagena"))
                .andExpect(jsonPath("$.plan").isArray());

        String requestBody = """
                {"type":"TAXI","details":"Recojo en el aeropuerto a las 8pm, destino hotel."}
                """;

        String created = mockMvc.perform(post("/api/concierge/requests")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").exists())
                .andReturn().getResponse().getContentAsString();

        String requestId = objectMapper.readTree(created).get("requestId").asText();

        mockMvc.perform(get("/api/concierge/requests/" + requestId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CREADA"));
    }

    @Test
    void protectedEndpointsRequireAuth() throws Exception {
        String itineraryBody = """
                {"city":"Bogota","guestProfile":"negocios","days":1}
                """;

        mockMvc.perform(post("/api/concierge/itinerary")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itineraryBody))
                .andExpect(status().is(anyOf(is(401), is(403))));
    }
}

