package edu.fra.uas.webX;

import edu.fra.uas.webX.service.TokenStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/*
    Service for managing grades.
    This service contains business logic related to grade operations.

    Communication in REST.

    Will be used by Student and Professor Roles.

    Every Role has allocated PO('s). Students usually have one PO, Professors can have multiple PO's.

    Depending on the Role and allocated PO's, different data will be accessible.

    Students can view their average grades, singular grades and a list of all their grades.
    Professors can view average grades of their courses, singular grades of students and a list of all grades in their courses.

    Professors can also assign grades to students in their courses.

*/

@Service
public class EXAMPLEGradeService {

    private static final Logger log = LoggerFactory.getLogger(EXAMPLEGradeService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final TokenStorageService tokenStorageService;

    @Value("${api.gateway.base-url:http://localhost:8081}")
    private String apiGatewayBaseUrl;

    public EXAMPLEGradeService(TokenStorageService tokenStorageService) {
        this.tokenStorageService = tokenStorageService;
    }

    /**
     * Retrieves all grades for a specific student by calling a backend service
     * through the API Gateway. This method demonstrates how to make an authenticated request
     * using the user's JWT.
     *
     * @param studentId The ID of the student whose grades are to be retrieved.
     * @return A list of grade objects, or an empty list if an error occurs or no grades are found.
     */
    public List<?> getGradesForStudent(Long studentId) {
        log.info("Fetching grades for student ID: {}", studentId);

        // 1. Get the current user's JWT from our storage service
        String jwt = getJwtFromSecurityContext();
        if (jwt == null) {
            log.error("Could not retrieve JWT from security context. User is not authenticated.");
            return List.of();
        }

        // 2. Prepare the HTTP headers with the Bearer token
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // 3. Construct the URL for the API Gateway endpoint (e.g., to get user grades)
        String url = apiGatewayBaseUrl + "/api/users/" + studentId + "/grades";
        log.debug("Calling API Gateway at URL: {}", url);

        try {
            // 4. Make the authenticated REST call
            ResponseEntity<List> response = restTemplate.exchange(url, HttpMethod.GET, entity, List.class);
            return response.getBody();
        } catch (Exception e) {
            log.error("An error occurred while fetching grades for student " + studentId, e);
            return List.of();
        }
    }

    /**
     * Helper method to extract the JWT token value from the storage.
     *
     * @return The JWT string, or null if not found.
     */
    private String getJwtFromSecurityContext() {
        // Retrieve token from session storage
        return tokenStorageService.getToken();
    }
}
