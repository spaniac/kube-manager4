package com.kubemanager.resource.adapter.in.rest.mapper;

import com.kubemanager.resource.adapter.in.rest.dto.*;
import com.kubemanager.resource.application.port.in.ApplyYamlUseCase;
import com.kubemanager.resource.application.port.in.DryRunUseCase;
import com.kubemanager.resource.domain.model.AccessReviewResult;
import com.kubemanager.resource.domain.model.K8sResource;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ResourceMapper {

    @Mapping(target = "metadata", source = "metadata")
    K8sResourceResponse toResponse(K8sResource resource);

    K8sResourceResponse.MetadataResponse toMetadataResponse(
            com.kubemanager.resource.domain.model.K8sMetadata metadata);

    List<K8sResourceResponse> toResponseList(List<K8sResource> resources);

    ApplyResultResponse toApplyResultResponse(ApplyYamlUseCase.ApplyResult result);

    List<ApplyResultResponse> toApplyResultResponseList(List<ApplyYamlUseCase.ApplyResult> results);

    DryRunResultResponse toDryRunResultResponse(DryRunUseCase.DryRunResult result);

    List<DryRunResultResponse> toDryRunResultResponseList(List<DryRunUseCase.DryRunResult> results);

    AccessReviewResponse toAccessReviewResponse(AccessReviewResult result);
}
