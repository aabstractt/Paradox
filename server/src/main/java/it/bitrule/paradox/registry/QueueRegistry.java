package it.bitrule.paradox.registry;

import cn.nukkit.Server;
import it.bitrule.paradox.Paradox;
import it.bitrule.paradox.object.QueueInfo;
import it.bitrule.paradox.protocol.RequestPlayerStatusPacket;
import it.bitrule.paradox.object.QueuePlayer;
import it.bitrule.stray.common.StrayAPI;
import it.bitrule.stray.common.utils.concurrency.ConcurrentObjectCache;
import it.bitrule.stray.common.utils.concurrency.ObjectCache;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.Data;
import lombok.Getter;
import lombok.NonNull;

@Data
public final class QueueRegistry {

    @Getter private final static @NonNull QueueRegistry instance = new QueueRegistry();

    /**
     * The object cache of the queue player
     */
    private final @NonNull ObjectCache<String, QueuePlayer> queuePlayerObjectCache = new ConcurrentObjectCache<>();
    /**
     * The object cache of the queue promise
     */
    private final @NonNull ObjectCache<String, Promise<QueueInfo>> promiseObjectCache = new ConcurrentObjectCache<>();

    /**
     * Lock the queue player
     * @param queuePlayer the queue player
     * @return the promise
     */
    public @NonNull Promise<QueueInfo> lock(@NonNull QueuePlayer queuePlayer) {
        this.queuePlayerObjectCache.add(queuePlayer.getXuid(), queuePlayer);

        Promise<QueueInfo> promise = new Promise<>();
        this.promiseObjectCache.add(queuePlayer.getXuid(), promise);

        StrayAPI.getPublisherRepository().publish(
                RequestPlayerStatusPacket.create(
                        queuePlayer.getXuid(),
                        queuePlayer.getName(),
                        queuePlayer.getServerName(),
                        "bungeecord01",
                        queuePlayer.getSinceJoined(),
                        queuePlayer.getPriority()
                ),
                true
        );

        Server.getInstance().getScheduler().scheduleDelayedTask(
                Paradox.getInstance(),
                () -> {
                    if (!this.promiseObjectCache.contains(queuePlayer.getXuid())) return;

                    promise.completeExceptionally(new IllegalStateException("The request has timed out!"));

                    this.promiseObjectCache.remove(queuePlayer.getXuid());
                    this.queuePlayerObjectCache.remove(queuePlayer.getXuid());
                },
                30
        );

        return promise;
    }
}