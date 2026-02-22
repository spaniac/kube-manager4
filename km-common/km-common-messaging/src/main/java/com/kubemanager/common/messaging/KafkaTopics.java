package com.kubemanager.common.messaging;

public final class KafkaTopics {

    private KafkaTopics() {}

    public static final String AUTH_EVENTS = "km.auth.events";
    public static final String CLUSTER_EVENTS = "km.cluster.events";
    public static final String WORKSPACE_EVENTS = "km.workspace.events";
    public static final String RESOURCE_EVENTS = "km.resource.events";
    public static final String MONITOR_ALERTS = "km.monitor.alerts";
    public static final String DEVOPS_EVENTS = "km.devops.events";
    public static final String APPSTORE_EVENTS = "km.appstore.events";
    public static final String EDGE_EVENTS = "km.edge.events";
}
