dependencies {
    implementation(project(":km-common:km-common-core"))
    implementation(project(":km-common:km-common-security"))

    implementation(rootProject.libs.spring.cloud.starter.gateway)
    implementation(rootProject.libs.spring.boot.starter.data.redis.reactive)
    implementation(rootProject.libs.spring.boot.starter.actuator)
}
