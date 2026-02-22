package com.kubemanager.appstore.application.service;

import com.kubemanager.appstore.application.port.in.ManageChartRepoUseCase;
import com.kubemanager.appstore.application.port.in.SyncChartRepoUseCase;
import com.kubemanager.appstore.application.port.out.ChartRepoPersistencePort;
import com.kubemanager.appstore.domain.exception.AppstoreErrorCode;
import com.kubemanager.appstore.domain.model.ChartRepository;
import com.kubemanager.appstore.domain.model.RepoType;
import com.kubemanager.appstore.domain.model.SyncStatus;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChartRepoService implements ManageChartRepoUseCase, SyncChartRepoUseCase {

    private final ChartRepoPersistencePort chartRepoPersistencePort;

    @Override
    @Transactional
    public ChartRepository create(CreateChartRepoCommand command) {
        if (chartRepoPersistencePort.existsByName(command.name())) {
            throw new ConflictException(AppstoreErrorCode.CHART_REPO_NAME_DUPLICATE);
        }

        var repo = new ChartRepository(
                null,
                command.name(),
                command.url(),
                RepoType.valueOf(command.repoType()),
                command.credential(),
                true,
                null,
                SyncStatus.PENDING,
                Instant.now(),
                Instant.now()
        );

        ChartRepository saved = chartRepoPersistencePort.save(repo);
        log.info("Chart repository created: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChartRepository> listAll() {
        return chartRepoPersistencePort.findAll();
    }

    @Override
    @Transactional
    public void delete(Long repoId) {
        chartRepoPersistencePort.findById(repoId)
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.CHART_REPO_NOT_FOUND));
        chartRepoPersistencePort.deleteById(repoId);
        log.info("Chart repository deleted: id={}", repoId);
    }

    @Override
    @Transactional
    public void sync(Long repoId) {
        var repo = chartRepoPersistencePort.findById(repoId)
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.CHART_REPO_NOT_FOUND));

        if (repo.syncStatus() == SyncStatus.SYNCING) {
            throw new ConflictException(AppstoreErrorCode.SYNC_IN_PROGRESS);
        }

        var syncing = new ChartRepository(
                repo.id(),
                repo.name(),
                repo.url(),
                repo.repoType(),
                repo.credentialEncrypted(),
                repo.isEnabled(),
                repo.lastSyncedAt(),
                SyncStatus.SYNCING,
                repo.createdAt(),
                Instant.now()
        );
        chartRepoPersistencePort.save(syncing);
        log.info("Chart repository sync started: id={}, name={}", repo.id(), repo.name());
    }
}
