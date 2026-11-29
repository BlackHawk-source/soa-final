package com.evgrid.gateway.controller;

import com.evgrid.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@CrossOrigin(origins = "*")
public class GatewayRoutingController {
    private static final Logger log = LoggerFactory.getLogger(GatewayRoutingController.class);

    private final RestTemplate restTemplate;

    @Value("${services.station:http://localhost:8081}")
    private String stationServiceUrl;

    @Value("${services.grid:http://localhost:8082}")
    private String gridServiceUrl;

    @Value("${services.session:http://localhost:8083}")
    private String sessionServiceUrl;

    @Value("${services.user:http://localhost:8084}")
    private String userServiceUrl;

    public GatewayRoutingController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/api/gateway/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getGatewayHealth() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("gateway", "UP");
        status.put("timestamp", new Date());

        Map<String, String> services = new LinkedHashMap<>();
        services.put("station-service", checkServiceHealth(stationServiceUrl + "/api/stations"));
        services.put("grid-service", checkServiceHealth(gridServiceUrl + "/api/grid/zones"));
        services.put("session-service", checkServiceHealth(sessionServiceUrl + "/api/sessions/active"));
        services.put("user-service", checkServiceHealth(userServiceUrl + "/api/users"));
        status.put("microservices", services);

        return ResponseEntity.ok(ApiResponse.ok("Gateway and Microservices Health Check", status));
    }

    private String checkServiceHealth(String url) {
        try {
            ResponseEntity<String> resp = restTemplate.getForEntity(url, String.class);
            return resp.getStatusCode().is2xxSuccessful() ? "UP" : "DEGRADED (" + resp.getStatusCode() + ")";
        } catch (Exception e) {
            return "DOWN (" + e.getClass().getSimpleName() + ")";
        }
    }

    @RequestMapping(value = "/api/stations/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyStation(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return forwardRequest(stationServiceUrl, request, body);
    }

    @RequestMapping(value = "/api/grid/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyGrid(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return forwardRequest(gridServiceUrl, request, body);
    }

    @RequestMapping(value = "/api/sessions/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxySession(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return forwardRequest(sessionServiceUrl, request, body);
    }

    @RequestMapping(value = "/api/users/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyUser(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return forwardRequest(userServiceUrl, request, body);
    }

    private ResponseEntity<?> forwardRequest(String targetBaseUrl, HttpServletRequest request, byte[] body) {
        String path = request.getRequestURI();
        String queryString = request.getQueryString();
        String targetUrl = targetBaseUrl + path + (queryString != null ? "?" + queryString : "");

        HttpMethod method = HttpMethod.valueOf(request.getMethod());
        HttpHeaders headers = new HttpHeaders();

        Enumeration<String> headerNames = request.getHeaderNames();
        if (headerNames != null) {
            while (headerNames.hasMoreElements()) {
                String name = headerNames.nextElement();
                if (!name.equalsIgnoreCase(HttpHeaders.HOST) && !name.equalsIgnoreCase(HttpHeaders.CONTENT_LENGTH)) {
                    headers.addAll(name, Collections.list(request.getHeaders(name)));
                }
            }
        }
        if (headers.getContentType() == null && body != null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }

        HttpEntity<byte[]> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(targetUrl, method, entity, byte[].class);
            HttpHeaders responseHeaders = new HttpHeaders();
            response.getHeaders().forEach((k, v) -> {
                if (!k.equalsIgnoreCase(HttpHeaders.TRANSFER_ENCODING)) {
                    responseHeaders.put(k, v);
                }
            });
            return new ResponseEntity<>(response.getBody(), responseHeaders, response.getStatusCode());
        } catch (HttpStatusCodeException ex) {
            return new ResponseEntity<>(ex.getResponseBodyAsByteArray(), ex.getResponseHeaders(), ex.getStatusCode());
        } catch (Exception ex) {
            log.error("Proxy error forwarding to {}: {}", targetUrl, ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(ApiResponse.error("Gateway error communicating with microservice: " + ex.getMessage()));
        }
    }
}
