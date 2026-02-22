package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.notification.application.port.out.ChannelPersistencePort;
import com.kubemanager.notification.domain.model.NotificationChannel;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChannelPersistenceAdapter implements ChannelPersistencePort {

    private final NotificationChannelRepository channelRepository;
    private final ChannelEntityMapper channelMapper;

    @Override
    public NotificationChannel save(NotificationChannel channel) {
        var entity = channelMapper.toEntity(channel);
        var saved = channelRepository.save(entity);
        return channelMapper.toDomain(saved);
    }

    @Override
    public Optional<NotificationChannel> findById(Long id) {
        return channelRepository.findById(id)
                .map(channelMapper::toDomain);
    }

    @Override
    public Page<NotificationChannel> findAll(Pageable pageable) {
        return channelRepository.findAll(pageable)
                .map(channelMapper::toDomain);
    }

    @Override
    public boolean existsByName(String name) {
        return channelRepository.existsByName(name);
    }

    @Override
    public void deleteById(Long id) {
        channelRepository.deleteById(id);
    }
}
