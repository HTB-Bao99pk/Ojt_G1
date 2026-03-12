package com.group1.app.metadata.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class StaffClient {

    private final WebClient staffWebClient;

    public JsonNode getStaffById(String staffId) {

        return staffWebClient.get()
                .uri("/api/shift-service/staffs/{id}", staffId)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }
}