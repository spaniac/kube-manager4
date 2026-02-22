dependencies {
    api(project(":km-common:km-common-core"))
    implementation(project(":km-common:km-common-security"))

    implementation(rootProject.libs.spring.boot.starter.web)
    implementation(rootProject.libs.spring.boot.starter.validation)
}
