package it.bitrule.paradox.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import it.bitrule.paradox.object.QueuePlayer;
import it.bitrule.paradox.protocol.RequestPlayerStatusPacket;
import it.bitrule.paradox.registry.QueueRegistry;
import it.bitrule.plorex.shared.PlorexAPI;
import lombok.NonNull;

public final class PlayerQuitListener implements Listener {

    @EventHandler
    public void onPlayerQuitEvent(@NonNull PlayerQuitEvent ev) {
        Player player = ev.getPlayer();

        QueuePlayer queuePlayer = QueueRegistry.getInstance()
                .getQueuePlayerObjectCache()
                .findById(player.getLoginChainData().getXUID())
                .orElse(null);
        if (queuePlayer == null) return;

        PlorexAPI.getInstance().getBridgeRepository().publish(
                RequestPlayerStatusPacket.create(
                        queuePlayer.getXuid(),
                        queuePlayer.getName(),
                        queuePlayer.getServerName(),
                        "bungeecord01",
                        -1L,
                        -1
                ),
                true
        );

        QueueRegistry.getInstance()
                .getPromiseObjectCache()
                .remove(player.getLoginChainData().getXUID());
    }
}