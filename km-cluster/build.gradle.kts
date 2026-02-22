dependencies {
    implementation(project(":km-common:km-common-core"))
    implementation(project(":km-common:km-common-security"))
    implementation(project(":km-common:km-common-web"))
    implementation(project(":km-common:km-common-kubernetes"))
    implementation(project(":km-common:km-common-messaging"))

    implementation(rootProject.libs.spring.boot.starter.web)
    implementation(rootProject.libs.spring.boot.starter.data.jpa)
    implementation(rootProject.libs.spring.boot.starter.validation)
    implementation(rootProject.libs.spring.boot.starter.actuator)
    implementation(rootProject.libs.fabric8.kubernetes.client)
    implementation(rootProject.libs.fabric8.kubernetes.httpclient.jdk)
    implementation(rootProject.libs.mapstruct)
    implementation(rootProject.libs.flyway.core)
    implementation(rootProject.libs.flyway.database.postgresql)
    implementation(rootProject.libs.springdoc.openapi.starter.webmvc)

    runtimeOnly(rootProject.libs.postgresql)

    testImplementation(rootProject.libs.spring.boot.starter.security)
    testImplementation(rootProject.libs.fabric8.kubernetes.server.mock)
    testImplementation(rootProject.libs.testcontainers.junit.jupiter)
    testImplementation(rootProject.libs.testcontainers.postgresql)
    testImplementation(rootProject.libs.archunit.junit5)
}
