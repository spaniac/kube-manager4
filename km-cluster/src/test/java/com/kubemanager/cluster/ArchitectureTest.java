package com.kubemanager.cluster;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(packages = "com.kubemanager.cluster", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String DOMAIN = "Domain";
    private static final String APPLICATION = "Application";
    private static final String ADAPTER_IN = "AdapterIn";
    private static final String ADAPTER_OUT = "AdapterOut";
    private static final String CONFIG = "Config";

    @ArchTest
    static final ArchRule layered_architecture_is_respected = layeredArchitecture()
            .consideringAllDependencies()
            .layer(DOMAIN).definedBy("com.kubemanager.cluster.domain..")
            .layer(APPLICATION).definedBy("com.kubemanager.cluster.application..")
            .layer(ADAPTER_IN).definedBy("com.kubemanager.cluster.adapter.in..")
            .layer(ADAPTER_OUT).definedBy("com.kubemanager.cluster.adapter.out..")
            .layer(CONFIG).definedBy("com.kubemanager.cluster.config..")
            .whereLayer(DOMAIN).mayOnlyBeAccessedByLayers(APPLICATION, ADAPTER_IN, ADAPTER_OUT, CONFIG)
            .whereLayer(APPLICATION).mayOnlyBeAccessedByLayers(ADAPTER_IN, ADAPTER_OUT, CONFIG)
            .whereLayer(ADAPTER_IN).mayNotBeAccessedByAnyLayer()
            .whereLayer(ADAPTER_OUT).mayNotBeAccessedByAnyLayer();

    @ArchTest
    static final ArchRule domain_should_not_depend_on_adapter = noClasses()
            .that().resideInAPackage("com.kubemanager.cluster.domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                    "com.kubemanager.cluster.adapter..",
                    "com.kubemanager.cluster.application.."
            )
            .as("도메인 레이어는 어댑터와 애플리케이션 레이어에 의존하면 안 됩니다");

    @ArchTest
    static final ArchRule domain_should_not_depend_on_config = noClasses()
            .that().resideInAPackage("com.kubemanager.cluster.domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("com.kubemanager.cluster.config..")
            .as("도메인 레이어는 설정 레이어에 의존하면 안 됩니다");

    @ArchTest
    static final ArchRule application_should_not_depend_on_adapter = noClasses()
            .that().resideInAPackage("com.kubemanager.cluster.application..")
            .should().dependOnClassesThat()
            .resideInAPackage("com.kubemanager.cluster.adapter..")
            .as("애플리케이션 레이어는 어댑터 레이어에 의존하면 안 됩니다");

    @ArchTest
    static final ArchRule inbound_adapter_should_not_depend_on_outbound_adapter = noClasses()
            .that().resideInAPackage("com.kubemanager.cluster.adapter.in..")
            .should().dependOnClassesThat()
            .resideInAPackage("com.kubemanager.cluster.adapter.out..")
            .as("인바운드 어댑터는 아웃바운드 어댑터에 의존하면 안 됩니다");

    @ArchTest
    static final ArchRule domain_should_not_use_spring_annotations = noClasses()
            .that().resideInAPackage("com.kubemanager.cluster.domain..")
            .should().beAnnotatedWith("org.springframework.stereotype.Service")
            .orShould().beAnnotatedWith("org.springframework.stereotype.Component")
            .orShould().beAnnotatedWith("org.springframework.stereotype.Repository")
            .orShould().beAnnotatedWith("org.springframework.web.bind.annotation.RestController")
            .as("도메인 레이어는 Spring 어노테이션을 사용하면 안 됩니다");
}
