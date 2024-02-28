package it.bitrule.paradox.protocol.handler;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.network.protocol.TransferPacket;
import cn.nukkit.utils.TextFormat;
import it.bitrule.paradox.Paradox;
import it.bitrule.paradox.object.QueueInfo;
import it.bitrule.paradox.protocol.RequestPlayerStatusPacket;
import it.bitrule.paradox.protocol.ResponsePlayerStatusPacket;
import it.bitrule.paradox.object.QueuePlayer;
import it.bitrule.paradox.registry.QueueRegistry;
import it.bitrule.plorex.shared.PlorexAPI;
import it.bitrule.plorex.shared.protocol.handler.InboundHandler;
import it.bitrule.plorex.shared.utils.concurrency.Promise;
import lombok.NonNull;

public final class QueuePacketHandler {

    @InboundHandler
    public void handleRequestPlayerStatusPacket(@NonNull RequestPlayerStatusPacket packet) {
        if (packet.getXuid() == null || packet.getName() == null || packet.getServerName() == null || packet.getProxyName() == null) {
            throw new IllegalStateException("PlayerStatusUpdatePacket is not fully initialized!");
        }

        if (!packet.getServerName().equalsIgnoreCase(PlorexAPI.getInstance().getServerName())) return;

        int priority = packet.getPriority();
        if (priority == -1) {
            Paradox.getInstance().replyLeaved(packet.getXuid());
        } else {
            Paradox.getInstance().replyJoined(new QueuePlayer(
                    packet.getXuid(),
                    packet.getName(),
                    packet.getServerName(),
                    packet.getSinceJoined(),
                    packet.getPriority()
            ));
        }
    }

    @InboundHandler
    public void handleResponsePlayerStatusPacket(@NonNull ResponsePlayerStatusPacket packet) {
        if (packet.getXuid() == null || packet.getDisplayName() == null) {
            throw new IllegalStateException("PlayerStatusUpdatePacket is not fully initialized!");
        }

        QueueInfo queueInfo = new QueueInfo(
                packet.getPosition(),
                packet.getSize(),
                packet.getOnlinePlayers(),
                packet.getMaxPlayers(),
                packet.getDisplayName()
        );

        if (packet.isRequested()) {
            Promise<QueueInfo> promise = QueueRegistry.getInstance()
                    .getPromiseObjectCache()
                    .remove(packet.getXuid());
            if (promise == null) return;

            promise.complete(queueInfo);

            return;
        }

        if (packet.getPosition() == -1) {
            QueueRegistry.getInstance()
                    .getQueuePlayerObjectCache()
                    .remove(packet.getXuid());

            return;
        }

        QueuePlayer queuePlayer = QueueRegistry.getInstance()
                .getQueuePlayerObjectCache()
                .findById(packet.getXuid())
                .orElse(null);
        if (queuePlayer == null) return;

        queuePlayer.setPosition(packet.getPosition());

        Player player = Server.getInstance().getPlayerExact(queuePlayer.getName());
        if (player == null || !player.isOnline()) return;

        player.sendMessage(TextFormat.colorize(Paradox.wrapMessage(queuePlayer.getXuid(), queueInfo)));

        if (queuePlayer.getPosition() > 0) return;

        player.sendMessage(TextFormat.GREEN + "You are now connecting to " + TextFormat.GOLD + TextFormat.colorize(queueInfo.getDisplayName()) + TextFormat.GREEN + "...");

        QueueRegistry.getInstance()
                .getQueuePlayerObjectCache()
                .remove(queuePlayer.getXuid());

        Server.getInstance().getScheduler().scheduleTask(
                () -> {
                    TransferPacket transferPacket = new TransferPacket();
                    transferPacket.address = queuePlayer.getServerName();

                    player.dataPacket(transferPacket);
                }
        );
    }
}