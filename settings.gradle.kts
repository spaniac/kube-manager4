rootProject.name = "kube-manager"

include(
    // 공통 모듈
    "km-common:km-common-core",
    "km-common:km-common-security",
    "km-common:km-common-kubernetes",
    "km-common:km-common-web",

    // 서비스 모듈
    "km-gateway",
    "km-auth",
    "km-cluster",
    "km-resource",
)
