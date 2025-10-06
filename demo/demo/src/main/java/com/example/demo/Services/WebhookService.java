package com.example.demo.Services;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void initiateProcess() {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> request = Map.of(
                    "name", "Verman Harshvardhan Singh Manoj Kumar",
                "regNo", "112215197",
                "email", "112215198@cse.iiitp.ac.in"
        );
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        String finalQuery = """
                SELECT
                    P.AMOUNT AS SALARY,
                    CONCAT(E.FIRST_NAME, ' ', E.LAST_NAME) AS NAME,
                    TIMESTAMPDIFF(YEAR, E.DOB, CURDATE()) AS AGE,
                    D.DEPARTMENT_NAME
                FROM PAYMENTS P
                JOIN EMPLOYEE E ON P.EMP_ID = E.EMP_ID
                JOIN DEPARTMENT D ON E.DEPARTMENT = D.DEPARTMENT_ID
                WHERE DAY(P.PAYMENT_TIME) != 1
                ORDER BY P.AMOUNT DESC
                LIMIT 1;
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        Map<String, String> body = Map.of("finalQuery", finalQuery);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        restTemplate.postForEntity(webhookUrl, entity, String.class);

        System.out.println("✅ Final SQL query successfully submitted to webhook!");
    }
}
