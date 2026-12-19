package com.technova.apireview;

import com.technova.apireview.ApiDesignReviewApp.EndpointCritique;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies all 10 bad-vs-fixed REST endpoint critiques follow RESTful conventions.
 */
class ApiDesignReviewTest {

    @Test
    @DisplayName("All 10 bad endpoints are cataloged and every fixed route passes REST lint rules")
    void allTenCritiquesAreValidAndFixed() {
        List<EndpointCritique> critiques = ApiDesignReviewApp.allCritiques();
        assertEquals(10, critiques.size());
        assertEquals("GET", critiques.get(0).badMethod());
        assertEquals("/deleteBook?id=5", critiques.get(0).badUri());
        assertEquals("DELETE", critiques.get(0).fixedMethod());
        assertEquals(204, critiques.get(0).fixedStatus());

        for (EndpointCritique critique : critiques) {
            assertTrue(critique.fixedPassesRestLint(),
                    () -> "Fixed endpoint failed REST lint: " + critique.fixedMethod() + " " + critique.fixedUri());
        }
    }
}
