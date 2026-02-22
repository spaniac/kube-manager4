package com.kubemanager.monitor.adapter.out.persistence.mapper;

import com.kubemanager.monitor.adapter.out.persistence.entity.DashboardEntity;
import com.kubemanager.monitor.adapter.out.persistence.entity.DashboardPanelEntity;
import com.kubemanager.monitor.domain.model.Dashboard;
import com.kubemanager.monitor.domain.model.DashboardPanel;
import com.kubemanager.monitor.domain.model.PanelPosition;

import org.mapstruct.Mapper;

import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface DashboardEntityMapper {

    default Dashboard toDomain(DashboardEntity entity) {
        if (entity == null) return null;
        List<DashboardPanel> panels = entity.getPanels() != null
                ? entity.getPanels().stream().map(this::toPanelDomain).toList()
                : Collections.emptyList();
        return new Dashboard(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getClusterId(),
                entity.isDefault(),
                panels,
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt()
        );
    }

    default DashboardPanel toPanelDomain(DashboardPanelEntity entity) {
        if (entity == null) return null;
        return new DashboardPanel(
                entity.getId(),
                entity.getPanelKey(),
                entity.getTitle(),
                entity.getPanelType(),
                entity.getPromqlQuery(),
                new PanelPosition(entity.getPositionX(), entity.getPositionY(), entity.getWidth(), entity.getHeight()),
                entity.getOptions(),
                entity.getSortOrder()
        );
    }

    default DashboardEntity toEntity(Dashboard domain) {
        if (domain == null) return null;
        var entity = DashboardEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .description(domain.description())
                .clusterId(domain.clusterId())
                .isDefault(domain.isDefault())
                .createdBy(domain.createdBy())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .deletedAt(domain.deletedAt())
                .build();

        if (domain.panels() != null) {
            for (DashboardPanel panel : domain.panels()) {
                entity.addPanel(toPanelEntity(panel));
            }
        }

        return entity;
    }

    default DashboardPanelEntity toPanelEntity(DashboardPanel domain) {
        if (domain == null) return null;
        return DashboardPanelEntity.builder()
                .id(domain.id())
                .panelKey(domain.panelKey())
                .title(domain.title())
                .panelType(domain.panelType())
                .promqlQuery(domain.promqlQuery())
                .positionX(domain.position() != null ? domain.position().x() : 0)
                .positionY(domain.position() != null ? domain.position().y() : 0)
                .width(domain.position() != null ? domain.position().width() : 6)
                .height(domain.position() != null ? domain.position().height() : 4)
                .options(domain.options() != null ? domain.options() : java.util.Map.of())
                .sortOrder(domain.sortOrder())
                .build();
    }
}
