dependencies {
    implementation(project(":km-common:km-common-core"))
    implementation(rootProject.libs.spring.kafka)
    implementation(rootProject.libs.spring.boot.starter.web)

    testImplementation(rootProject.libs.spring.kafka.test)
    testImplementation(rootProject.libs.testcontainers.kafka)
}
