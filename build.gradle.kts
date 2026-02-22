plugins {
    java
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
}

allprojects {
    group = "com.kubemanager"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    tasks.withType<JavaCompile> {
        options.compilerArgs.add("--enable-preview")
        options.encoding = "UTF-8"
    }

    tasks.withType<Test> {
        useJUnitPlatform()
        jvmArgs("--enable-preview")
    }

    // km-common 하위 모듈: java-library 플러그인 (bootJar 불필요)
    if (project.path.startsWith(":km-common")) {
        apply(plugin = "java-library")
        apply(plugin = "io.spring.dependency-management")

        the<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension>().apply {
            imports {
                mavenBom(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES)
                mavenBom(rootProject.libs.fabric8.kubernetes.client.bom.get().toString())
                mavenBom(rootProject.libs.testcontainers.bom.get().toString())
            }
        }
    } else {
        // 서비스 모듈: Spring Boot 플러그인 적용
        apply(plugin = "org.springframework.boot")
        apply(plugin = "io.spring.dependency-management")

        the<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension>().apply {
            imports {
                mavenBom(rootProject.libs.spring.cloud.dependencies.get().toString())
                mavenBom(rootProject.libs.fabric8.kubernetes.client.bom.get().toString())
                mavenBom(rootProject.libs.testcontainers.bom.get().toString())
            }
        }
    }

    configurations {
        compileOnly {
            extendsFrom(configurations.annotationProcessor.get())
        }
    }

    dependencies {
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.mapstruct.processor)

        testCompileOnly(rootProject.libs.lombok)
        testAnnotationProcessor(rootProject.libs.lombok)

        testImplementation(rootProject.libs.spring.boot.starter.test)
        testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    }

    // JaCoCo
    apply(plugin = "jacoco")

    tasks.named<JacocoReport>("jacocoTestReport") {
        dependsOn(tasks.test)
        reports {
            xml.required.set(true)
            html.required.set(true)
        }
    }

    // Checkstyle (km-common, km-gateway 제외)
    if (!project.path.startsWith(":km-common") && project.name != "km-gateway") {
        apply(plugin = "checkstyle")

        configure<CheckstyleExtension> {
            toolVersion = "10.20.1"
            configFile = rootProject.file("config/checkstyle/checkstyle.xml")
            isIgnoreFailures = true
            maxWarnings = 0
        }
    }
}
