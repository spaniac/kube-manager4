package com.kubemanager.appstore.application.port.in;

import com.kubemanager.appstore.domain.model.ChartRepository;

import java.util.List;

public interface ManageChartRepoUseCase {

    record CreateChartRepoCommand(
            String name,
            String url,
            String repoType,
            String credential
    ) {}

    ChartRepository create(CreateChartRepoCommand command);

    List<ChartRepository> listAll();

    void delete(Long repoId);
}
