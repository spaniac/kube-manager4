package com.kubemanager.common.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
@Slf4j
public class DomainEventConverter {

    private static final Set<String> BASE_PROPERTIES = Set.of("class", "eventId", "eventType", "occurredAt");

    public IntegrationEvent convert(DomainEvent event, String source) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("eventId", event.getEventId());
        payload.put("eventType", event.getEventType());
        payload.put("occurredAt", event.getOccurredAt().toString());

        // Extract event-specific properties via bean introspection
        try {
            PropertyDescriptor[] descriptors = Introspector.getBeanInfo(event.getClass()).getPropertyDescriptors();
            for (PropertyDescriptor pd : descriptors) {
                String name = pd.getName();
                if (BASE_PROPERTIES.contains(name) || pd.getReadMethod() == null) {
                    continue;
                }
                Object value = pd.getReadMethod().invoke(event);
                if (value != null) {
                    payload.put(name, value instanceof Enum<?> e ? e.name() : value);
                }
            }
        } catch (IntrospectionException | ReflectiveOperationException e) {
            log.warn("Failed to extract event properties: {}", e.getMessage());
        }

        return new IntegrationEvent(
            event.getEventId(),
            event.getEventType(),
            source,
            event.getOccurredAt(),
            payload
        );
    }
}
