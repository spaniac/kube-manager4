package com.kubemanager.appstore.application.port.out;

import com.kubemanager.appstore.domain.model.AppCategory;

import java.util.List;

public interface AppCategoryPersistencePort {

    List<AppCategory> findAll();
}
