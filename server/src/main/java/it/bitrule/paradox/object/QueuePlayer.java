package it.bitrule.paradox.object;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data @EqualsAndHashCode
public final class QueuePlayer {

    private final @NonNull String xuid;
    private final @NonNull String name;
    private final @NonNull String serverName;

    private final long sinceJoined;
    private final int priority;

    private int position = -2;
}