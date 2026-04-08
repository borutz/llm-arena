package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class WebhookService {

    @Autowired
    private WebhookSubscriptionRepository subscriptionRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Async
    public void triggerEvent(String event, Object payload) {
        List<WebhookSubscription> subscriptions = subscriptionRepository.findByIsActiveTrue();
        
        for (WebhookSubscription sub : subscriptions) {
            if (sub.getEvents().contains(event)) {
                sendWebhook(sub, event, payload);
            }
        }
    }

    private void sendWebhook(WebhookSubscription subscription, String event, Object payload) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(Map.of(
                    "event", event,
                    "timestamp", new Date(),
                    "data", payload
            ));

            String signature = generateSignature(jsonPayload, subscription.getSecret());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Webhook-Signature", signature);

            HttpEntity<String> request = new HttpEntity<>(jsonPayload, headers);
            restTemplate.postForEntity(subscription.getUrl(), request, String.class);

            subscription.setLastTriggered(new Date());
            subscriptionRepository.save(subscription);

        } catch (Exception e) {
            subscription.setRetryCount(subscription.getRetryCount() + 1);
            subscriptionRepository.save(subscription);
        }
    }

    private String generateSignature(String payload, String secret) 
            throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKey);
        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hash);
    }

    @Transactional
    public WebhookSubscription subscribe(String url, String secret, List<String> events) {
        WebhookSubscription sub = WebhookSubscription.builder()
                .url(url)
                .secret(secret)
                .events(events)
                .isActive(true)
                .retryCount(0)
                .build();
        return subscriptionRepository.save(sub);
    }

    @Transactional
    public void unsubscribe(UUID subscriptionId) {
        WebhookSubscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        sub.setIsActive(false);
        subscriptionRepository.save(sub);
    }
}
