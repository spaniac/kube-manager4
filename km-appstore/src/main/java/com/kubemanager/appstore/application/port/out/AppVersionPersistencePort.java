package com.kubemanager.appstore.application.port.out;

import com.kubemanager.appstore.domain.model.AppVersion;

import java.util.List;
import java.util.Optional;

public interface AppVersionPersistencePort {

    AppVersion save(AppVersion version);

    Optional<AppVersion> findVersionById(Long id);

    List<AppVersion> findByTemplateId(Long templateId);

    Optional<AppVersion> findByTemplateIdAndChartVersion(Long templateId, String chartVersion);

    Optional<AppVersion> findLatestByTemplateId(Long templateId);
}
