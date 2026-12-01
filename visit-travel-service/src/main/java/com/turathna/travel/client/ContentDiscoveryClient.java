package com.turathna.travel.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

// Marks this class as a Spring-managed bean so other classes (like services) can inject it
@Component
public class ContentDiscoveryClient {

    // HTTP client used to call the Content & Discovery microservice
    private final RestClient restClient;

    public ContentDiscoveryClient(
            @Value("${services.content-discovery.base-url}") String baseUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    // Checks whether a place with the given ID exists; throws an HTTP exception if not or if unreachable
    public void validatePlaceExists(Integer placeId) {

        try {
            // Sends GET <base-url>/api/places/{id} and discards the response body since we only care about status
            restClient.get()
                    .uri("/api/places/{id}", placeId)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException ex) {
            // Translate 404 from the remote service into a clear 404 error for our caller
            if (ex.getStatusCode().value() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Place with ID " + placeId + " does not exist"
                );
            }

            // Translate 5xx errors from the remote service into 503 Service Unavailable
            if (ex.getStatusCode().is5xxServerError()) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Content & Discovery Service is unavailable"
                );
            }

            // Any other error status (such as 400, 401, or 403) becomes 502 Bad Gateway
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unexpected response from Content & Discovery Service"
            );

        } catch (ResourceAccessException ex) {
            // Thrown when the network call fails completely (connection refused, DNS error, timeout)
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to connect to Content & Discovery Service"
            );
        }
    }
}