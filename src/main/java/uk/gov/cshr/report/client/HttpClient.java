package uk.gov.cshr.report.client;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Slf4j
@AllArgsConstructor
public class HttpClient implements IHttpClient {

    private final RestClient restClient;

    private <R> RestClient.RequestBodySpec request(RequestEntity<R> request) {
        RestClient.RequestBodyUriSpec spec = restClient.method(request.getMethod());
        RestClient.RequestBodySpec bodySpec;
        if (request instanceof RequestEntity.UriTemplateRequestEntity<?> template) {
            bodySpec = template.getVarsMap() != null
                    ? spec.uri(template.getUriTemplate(), template.getVarsMap())
                    : spec.uri(template.getUriTemplate(), template.getVars());
        } else {
            bodySpec = spec.uri(request.getUrl());
        }
        bodySpec.headers(headers -> headers.addAll(request.getHeaders()));
        if (request.getBody() != null) {
            if (request.getType() != null) {
                bodySpec.body(request.getBody(), ParameterizedTypeReference.forType(request.getType()));
            } else {
                bodySpec.body(request.getBody());
            }
        }
        return bodySpec;
    }

    @Override
    public <T, R> T executeRequest(RequestEntity<R> request, Class<T> responseClass) {
        try {
            log.debug("Sending request: {}", request);
            ResponseEntity<T> response = request(request).retrieve().toEntity(responseClass);
            log.debug("Request response: {}", response);
            return response.getBody();
        } catch (RestClientResponseException e) {
            String msg = String.format("Error sending '%s' request to endpoint", request.getMethod());
            if (request.getBody() != null) {
                msg = String.format("%s Body was: %s.", msg, request.getBody().toString());
            }
            msg = String.format("%s Error was: %s", msg, e.getMessage());
            log.error(msg);
            throw e;
        }
    }

    public <T, R> Map<String, T> executeMapRequest(RequestEntity<R> request, ParameterizedTypeReference<Map<String, T>> ptr) {
        try {
            log.debug("Sending request: {}", request);
            ResponseEntity<Map<String, T>> response = request(request).retrieve().toEntity(ptr);

            log.debug("Request response: {}", response);
            return response.getBody();
        } catch (RestClientResponseException e) {
            String msg = String.format("Error sending '%s' request to endpoint", request.getMethod());
            if (request.getBody() != null) {
                msg = String.format("%s Body was: %s.", msg, request.getBody().toString());
            }
            msg = String.format("%s Error was: %s", msg, e.getMessage());
            log.error(msg);
            throw e;
        }
    }

    @Override
    public <T, R> List<T> executeListRequest(RequestEntity<R> request, ParameterizedTypeReference<List<T>> parameterizedTypeReference) {
        try {
            log.debug("Sending request: {}", request);
            ResponseEntity<List<T>> response = request(request).retrieve().toEntity(parameterizedTypeReference);

            log.debug("Request response: {}", response);
            return response.getBody();
        } catch (RestClientResponseException e) {
            String msg = String.format("Error sending '%s' request to endpoint", request.getMethod());
            if (request.getBody() != null) {
                msg = String.format("%s Body was: %s.", msg, request.getBody().toString());
            }
            msg = String.format("%s Error was: %s", msg, e.getMessage());
            log.error(msg);
            throw e;
        }
    }
}
