package org.example.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
public class CitizenClient {
    private static final Logger log = LoggerFactory.getLogger(CitizenClient.class);
    private final RestClient restClient;
    private List<UserResponse> citizens = List.of();
    private final Random random = new Random();

    public CitizenClient(@Value("${case-api.url:http://localhost:8080}") String caseApiUrl) {
        this.restClient = RestClient.builder().baseUrl(caseApiUrl).build();
        refreshCitizens();
    }

    public void refreshCitizens() {
        try {
            UserResponse[] users = restClient.get()
                    .uri("/api/simple/users?position=CITIZEN")
                    .retrieve()
                    .body(UserResponse[].class);
            if (users != null && users.length > 0) {
                citizens = Arrays.asList(users);
                log.info("Загружено {} граждан", citizens.size());
                return;
            }
        } catch (Exception e) {
            log.warn("Не удалось загрузить граждан: {}", e.getMessage());
        }
        citizens = List.of();
    }

    public UserResponse getRandomCitizen() {
        if (citizens == null || citizens.isEmpty()) {
            refreshCitizens();
        }
        if (citizens == null || citizens.isEmpty()) {
            return null;
        }
        return citizens.get(random.nextInt(citizens.size()));
    }
}