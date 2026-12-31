package uk.gov.cshr.report.service.messaging.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class Message<T> implements Serializable {
    private String messageId;
    private LocalDateTime messageTimestamp;
    private T metadata;
}
