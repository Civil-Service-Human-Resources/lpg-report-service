package uk.gov.cshr.report.service.messaging;

public abstract class ObjectMapperQueueClient implements IQueueClient {

    protected final MessageConverter converter;

    protected ObjectMapperQueueClient(MessageConverter converter) {
        this.converter = converter;
    }
}
