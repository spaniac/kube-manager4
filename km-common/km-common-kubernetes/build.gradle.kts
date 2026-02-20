dependencies {
    api(project(":km-common:km-common-core"))

    implementation(rootProject.libs.fabric8.kubernetes.client)
    implementation(rootProject.libs.fabric8.kubernetes.httpclient.jdk)

    testImplementation(rootProject.libs.fabric8.kubernetes.server.mock)
}
