package com.kubemanager.edge.domain.model;

import java.time.Instant;

public sealed interface EdgeNodeStatus
        permits EdgeNodeStatus.Online, EdgeNodeStatus.Offline, EdgeNodeStatus.Unknown {

    record Online(Instant since) implements EdgeNodeStatus {}

    record Offline(Instant since, String reason) implements EdgeNodeStatus {}

    record Unknown() implements EdgeNodeStatus {}
}
