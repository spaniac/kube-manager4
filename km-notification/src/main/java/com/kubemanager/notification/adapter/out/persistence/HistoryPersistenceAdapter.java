package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.notification.application.port.out.HistoryPersistencePort;
import com.kubemanager.notification.domain.model.NotificationHistory;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HistoryPersistenceAdapter implements HistoryPersistencePort {

    private final NotificationHistoryRepository historyRepository;
    private final HistoryEntityMapper mapper;

    @Override
    public NotificationHistory save(NotificationHistory history) {
        var entity = mapper.toEntity(history);
        var saved = historyRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Page<NotificationHistory> search(Pageable pageable, String eventType, String status) {
        return historyRepository.search(pageable, eventType, status)
                .map(mapper::toDomain);
    }
}
