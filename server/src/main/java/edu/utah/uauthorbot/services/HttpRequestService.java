package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.ApiRequestInput;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HttpRequestService {

    private final RestTemplate restTemplate;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public HttpRequestService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Executes an HTTP request based on the provided input and returns the response content as a string.
     * The method validates the response size against the specified maximum size to ensure it doesn't exceed the allowed limit.
     *
     * @param input the {@link ApiRequestInput} object containing details such as URL, HTTP method, headers, query parameters, and body of the request
     * @param maxResponseSizeInMB the maximum allowable size of the response content in megabytes
     * @return the response body as a string, or an empty string if an error occurs during the request
     * @throws IllegalStateException if the response size exceeds the specified maximum allowed size
     */
    public String executeRequest(ApiRequestInput input, final long maxResponseSizeInMB) {
        String fetchedContent = null;
        // Configure headers
        HttpHeaders headers = new HttpHeaders();
        if (input.getHeaders() != null) {
            input.getHeaders().forEach( inputHeader ->
                headers.add(inputHeader.getName(), inputHeader.getValue())
             );
        }

        // Configure request body
        HttpEntity<String> requestEntity = new HttpEntity<>(input.getBody(), headers);

        try {
            // Send HTTP request
            ResponseEntity<String> response = restTemplate.exchange(
                    buildUrlWithParams(input.getUrl(), input.getQueryParams().stream().collect(Collectors.toMap(param -> param.getName(), param -> param.getValue()))),
                    this.resolveMethod(input.getMethod()),
                    requestEntity,
                    String.class // Expect JSON response as a String
            );

            // Enforce maximum response size is within limits
            validateResponseSize(response, maxResponseSizeInMB);

            fetchedContent = response.getBody();
        } catch (Exception ex) {
            logger.error("Error when executing http request: " + ex.getMessage(), ex);
        }
        return fetchedContent;
    }

    public String resolveRequesterIpAddress() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return null;

        HttpServletRequest request = attrs.getRequest();
        if (request == null) return null;

        // Prefer proxy headers if present
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            // May contain: "client, proxy1, proxy2"
            String first = xff.split(",")[0].trim();
            if (!first.isBlank()) return first;
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isBlank()) {
            return xRealIp.trim();
        }
        return request.getRemoteAddr();
    }

    private void validateResponseSize(ResponseEntity<String> response, final long maxResponseSizeInMB) {
        // 1. First, honor Content-Length (may be -1 if missing)
        long contentLength = response.getHeaders().getContentLength();
        final long maxResponseSizeBites = maxResponseSizeInMB * 1024 * 1024;
        if (contentLength > maxResponseSizeBites) {
            String errorMessage = "Response size (" + contentLength + " bytes) exceeds the "+maxResponseSizeInMB+" MB limit.";
            logger.error(errorMessage);
            throw new IllegalStateException(
                    errorMessage
            );
        }

        // 2. Double-check with actual body size (covers unknown / wrong header)
        String body = response.getBody();
        if (body == null)
            return;
        long bodySizeInBytes = body.getBytes(StandardCharsets.UTF_8).length;
        if ( bodySizeInBytes > maxResponseSizeBites) {
            long bodySizeMB = bodySizeInBytes * 1024 * 1024;
            String errorMessage = "Response body size (" + bodySizeMB + " Mbytes) exceeds the "+maxResponseSizeInMB+" Mbytes limit.";
            logger.error(errorMessage);
            throw new IllegalStateException(errorMessage);
        }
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