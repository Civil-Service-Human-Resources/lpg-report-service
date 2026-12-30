package uk.gov.cshr.report.integration;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AzuriteBlobIntegrationTest {
    @Test
    void defaultSdkVersionCanRoundTripBlob() {
        try (GenericContainer<?> azurite = CustomAzuriteContainer.getInstance()) {
            azurite.start();
            BlobContainerClient container = new BlobServiceClientBuilder()
                    .connectionString("UseDevelopmentStorage=true")
                    .buildClient()
                    .getBlobContainerClient("version-compatibility");
            container.create();
            byte[] content = "test blob".getBytes(StandardCharsets.UTF_8);
            container.getBlobClient("test.txt").upload(new ByteArrayInputStream(content), content.length);
            assertEquals("test blob", container.getBlobClient("test.txt").downloadContent().toString());
            container.delete();
        }
    }
}
