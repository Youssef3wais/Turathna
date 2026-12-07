package com.turathna.publishing.client;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.turathna.publishing.exception.ResourceNotFoundException;
import com.turathna.publishing.exception.ServiceUnavailableException;

@Component
public class ContentDiscoveryClient {

    private final RestClient restClient;

    public ContentDiscoveryClient(
            @Value("${content-discovery.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public void verifyPlaceExists(Integer placeId) {
        try {
            restClient.get()
                    .uri("/api/places/{id}", placeId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException(
                    "Place with ID " + placeId + " does not exist");
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException(
                    "Content & Discovery Service is unavailable");
        }
    }

    public void deletePost(Integer postId) {
        delete("/api/posts/{id}", postId, "Post");
    }

    public void deletePlace(Integer placeId) {
        delete("/api/places/{id}", placeId, "Place");
    }

    private void delete(String path, Integer id, String resourceName) {
        try {
            restClient.delete()
                    .uri(path, id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException(
                    resourceName + " with ID " + id + " does not exist");
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException(
                    "Content & Discovery Service is unavailable");
        }
    }
}
