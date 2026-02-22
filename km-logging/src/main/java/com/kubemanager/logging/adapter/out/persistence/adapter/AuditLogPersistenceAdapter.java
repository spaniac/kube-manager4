package com.kubemanager.logging.adapter.out.persistence.adapter;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.logging.adapter.out.persistence.entity.AuditLogEntity;
import com.kubemanager.logging.adapter.out.persistence.mapper.AuditLogEntityMapper;
import com.kubemanager.logging.adapter.out.persistence.repository.AuditLogJpaRepository;
import com.kubemanager.logging.application.port.in.GetLogHistogramUseCase.HistogramBucket;
import com.kubemanager.logging.application.port.in.SearchAuditLogsUseCase.AuditLogSearchQuery;
import com.kubemanager.logging.application.port.out.AuditLogPersistencePort;
import com.kubemanager.logging.domain.model.AuditLog;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AuditLogPersistenceAdapter implements AuditLogPersistencePort {

    private final AuditLogJpaRepository repository;
    private final AuditLogEntityMapper mapper;

    @Override
    public AuditLog save(AuditLog auditLog) {
        var entity = mapper.toEntity(auditLog);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<AuditLog> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<AuditLog> search(AuditLogSearchQuery query, Pageable pageable) {
        Specification<AuditLogEntity> spec = buildSearchSpec(query);
        Page<AuditLog> page = repository.findAll(spec, pageable).map(mapper::toDomain);
        return PageResponse.from(page);
    }

    private Specification<AuditLogEntity> buildSearchSpec(AuditLogSearchQuery query) {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query.userId() != null) {
                predicates.add(cb.equal(root.get("userId"), query.userId()));
            }
            if (query.username() != null) {
                predicates.add(cb.like(root.get("username"), "%" + query.username() + "%"));
            }
            if (query.clusterId() != null) {
                predicates.add(cb.equal(root.get("clusterId"), query.clusterId()));
            }
            if (query.action() != null) {
                predicates.add(cb.equal(root.get("action"), query.action()));
            }
            if (query.resourceType() != null) {
                predicates.add(cb.equal(root.get("resourceType"), query.resourceType()));
            }
            if (query.startTime() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), query.startTime()));
            }
            if (query.endTime() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), query.endTime()));
            }
            cq.orderBy(cb.desc(root.get("createdAt")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public List<HistogramBucket> countByInterval(Instant startTime, Instant endTime, String interval) {
        return repository.countByInterval(startTime, endTime, interval).stream()
                .map(row -> {
                    Instant timestamp = row[0] instanceof Timestamp ts
                            ? ts.toInstant()
                            : Instant.parse(row[0].toString());
                    long count = ((Number) row[1]).longValue();
                    return new HistogramBucket(timestamp, count);
                })
                .toList();
    }
}
