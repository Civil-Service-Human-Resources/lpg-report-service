package uk.gov.cshr.report.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;

@Service
public class HttpService {
    private final RestClient restClient;
    private final ParameterizedTypeReferenceFactory parameterizedTypeReferenceFactory;

    public HttpService(RestClient restClient, ParameterizedTypeReferenceFactory parameterizedTypeReferenceFactory) {
        this.restClient = restClient;
        this.parameterizedTypeReferenceFactory = parameterizedTypeReferenceFactory;
    }

    <T> List<T> getList(URI uri, Class<T> type) {
        return restClient.get().uri(uri).retrieve()
                .body(parameterizedTypeReferenceFactory.createListReference(type));
    }
}
