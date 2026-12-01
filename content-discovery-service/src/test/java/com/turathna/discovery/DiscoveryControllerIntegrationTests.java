package com.turathna.discovery;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.turathna.discovery.repository.PlaceRepository;

@SpringBootTest
@AutoConfigureMockMvc
class DiscoveryControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaceRepository placeRepository;

    @Test
    void retrievesPlacesById() throws Exception {
        Integer placeId = placeRepository.findByTitle("The Egyptian Museum")
                .orElseThrow()
                .getId();

        mockMvc.perform(get("/api/places/{id}", placeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Egyptian Museum"));
    }

    @Test
    void searchesPlacesAcrossTitleDescriptionAndLocation() throws Exception {
        mockMvc.perform(get("/api/places/search").param("query", "museum"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title")
                        .value("The Egyptian Museum"));

        mockMvc.perform(get("/api/places/search").param("query", "Luxor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title")
                        .value("Luxor Temple"));
    }

    @Test
    void returnsPlacesAsPages() throws Exception {
        mockMvc.perform(get("/api/places").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void retrievesPostsAndFiltersThemByPlace() throws Exception {
        Integer museumId = placeRepository.findByTitle("The Egyptian Museum")
                .orElseThrow()
                .getId();

        mockMvc.perform(get("/api/posts").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.totalElements").value(5));

        mockMvc.perform(get("/api/posts/place/{placeId}", museumId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void returnsNotFoundForInvalidPlaceIds() throws Exception {
        mockMvc.perform(get("/api/places/{id}", 99999))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/posts/place/{placeId}", 99999))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/posts/create")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Post for missing place",
                                  "body": "This request should fail.",
                                  "placeId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankPlaceSearchQuery() throws Exception {
        mockMvc.perform(get("/api/places/search").param("query", "  "))
                .andExpect(status().isBadRequest());
    }
}
