package uk.gov.cshr.report.client.identity;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.RequestEntity;
import org.springframework.stereotype.Component;
import uk.gov.cshr.report.client.IHttpClient;
import uk.gov.cshr.report.domain.identity.Identity;
import uk.gov.cshr.report.service.ParameterizedTypeReferenceFactory;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static uk.gov.cshr.report.service.util.HttpUtils.batchList;

@Component
public class IdentitiesClient implements IIdentitiesClient{
    private final IHttpClient httpClient;

    @Value("${oauth.identityMapMaxBatchSize}")
    private Integer identityMapMaxBatchSize;

    @Value("${oauth.identitiesMapForLearnersIdsUrl}")
    private String identitiesMapForLearnerUidsUrl;

    private final ParameterizedTypeReferenceFactory parameterizedTypeReferenceFactory;

    public IdentitiesClient(
            @Qualifier("identitiesHttpClient") IHttpClient httpClient,
            ParameterizedTypeReferenceFactory parameterizedTypeReferenceFactory
    ){
        this.httpClient = httpClient;
        this.parameterizedTypeReferenceFactory = parameterizedTypeReferenceFactory;
    }

    @Override
    public Map<String, Identity> getIdentitiesFromUids(Collection<String> identityUids){
        Map<String, Identity> identitiesMap = new HashMap<>();
        batchList(identityMapMaxBatchSize, identityUids).forEach(batch -> {
            String url = String.format("%s?uids=%s", identitiesMapForLearnerUidsUrl, String.join(",", batch));
            RequestEntity<Void> request = RequestEntity.get(url).build();
            Map<String, Identity> identitiesFromUids = httpClient.executeMapRequest(request, parameterizedTypeReferenceFactory.createMapReference(Identity.class));
            if (identitiesFromUids != null) {
                identitiesMap.putAll(identitiesFromUids);
            }
        });

        return identitiesMap;
    }
}
