package uk.gov.cshr.report.service;

import org.springframework.stereotype.Service;
import uk.gov.cshr.report.client.identity.IIdentitiesClient;
import uk.gov.cshr.report.domain.identity.Identity;

import java.util.Collection;
import java.util.Map;

@Service
public class IdentitiesService {
    private final IIdentitiesClient identitiesClient;

    public IdentitiesService(IIdentitiesClient identitiesClient){
        this.identitiesClient = identitiesClient;
    }

    public Map<String, Identity> getIdentitiesFromUids(Collection<String> identityUids){
        return identitiesClient.getIdentitiesFromUids(identityUids);
    }
}
