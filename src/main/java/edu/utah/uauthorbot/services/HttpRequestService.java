package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.ApiRequestInput;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HttpRequestService {

    private final RestTemplate restTemplate;

    public HttpRequestService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String executeRequest(ApiRequestInput input) {
        // Configure headers
        HttpHeaders headers = new HttpHeaders();
        if (input.getHeaders() != null) {
            input.getHeaders().forEach( inputHeader ->
                headers.add(inputHeader.getName(), inputHeader.getValue())
             );
        }

        // Configure request body
        HttpEntity<String> requestEntity = new HttpEntity<>(input.getBody(), headers);

        // Send HTTP request
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrlWithParams(input.getUrl(), input.getQueryParams().stream().collect(Collectors.toMap( param -> param.getName(), param -> param.getValue() ) )),
                this.resolveMethod(input.getMethod()),
                requestEntity,
                String.class // Expect JSON response as a String
        );

        // Check response status and return the result
        return response.getBody();
    }

    private HttpMethod resolveMethod(String method) {
        switch (method.toUpperCase()) {
            case "GET":
                return HttpMethod.GET;
            case "POST":
                return HttpMethod.POST;
            case "PUT":
                return HttpMethod.PUT;
            case "DELETE":
                return HttpMethod.DELETE;
            case "PATCH":
                return HttpMethod.PATCH;
            default:
                return HttpMethod.GET;
        }
    }

    private String buildUrlWithParams(String url, Map<String, String> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return url; // No query parameters, return the base URL
        }

        // Build URL string with query parameters
        StringBuilder urlBuilder = new StringBuilder(url);
        if (!url.contains("?")) {
            urlBuilder.append("?");
        } else if (!url.endsWith("&")) {
            urlBuilder.append("&");
        }

        queryParams.forEach((key, value) -> urlBuilder.append(key).append("=").append(value).append("&"));

        // Remove the trailing "&" and return the final URL
        return urlBuilder.substring(0, urlBuilder.length() - 1);
    }
}