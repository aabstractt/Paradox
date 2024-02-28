package it.bitrule.paradox;

import cn.nukkit.plugin.PluginBase;
import dev.aabstractt.winker.account.Account;
import dev.aabstractt.winker.manager.AccountManager;
import dev.aabstractt.winker.permissible.Group;
import it.bitrule.paradox.command.JoinQueueCommand;
import it.bitrule.paradox.command.LeaveQueueCommand;
import it.bitrule.paradox.listener.PlayerQuitListener;
import it.bitrule.paradox.object.QueueInfo;
import it.bitrule.paradox.protocol.RequestPlayerStatusPacket;
import it.bitrule.paradox.protocol.ResponsePlayerStatusPacket;
import it.bitrule.paradox.protocol.handler.QueuePacketHandler;
import it.bitrule.paradox.object.QueuePlayer;
import it.bitrule.plorex.shared.PlorexAPI;
import it.bitrule.plorex.shared.repository.impl.BridgeRepository;
import lombok.Getter;
import lombok.NonNull;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.PriorityQueue;

@Getter
public final class Paradox extends PluginBase {

    private static @Nullable Paradox instance = null;

    public static @NonNull Paradox getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Paradox has not been initialized yet!");
        }

        return instance;
    }

    private final @NonNull PriorityQueue<QueuePlayer> playerPriorityQueue = new PriorityQueue<>(Comparator.comparingInt(QueuePlayer::getPriority)
            .thenComparing(QueuePlayer::getSinceJoined)
            .reversed()
    );

    @Override
    public void onEnable() {
        instance = this;

        BridgeRepository bridgeRepository = PlorexAPI.getInstance().getBridgeRepository();
        bridgeRepository.registerPacket(
                new RequestPlayerStatusPacket(),
                new ResponsePlayerStatusPacket()
        );

        bridgeRepository.getPacketHandlers().add(new QueuePacketHandler());

        this.getServer().getCommandMap().register("joinqueue", new JoinQueueCommand("joinqueue", "Join the queue for a server"));
        this.getServer().getCommandMap().register("leavequeue", new LeaveQueueCommand("leavequeue", "Leave the queue for a server"));

        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);

        this.getServer().getScheduler().scheduleRepeatingTask(
                this,
                () -> {
                    QueuePlayer queuePlayer = this.playerPriorityQueue.peek();
                    if (queuePlayer == null) return;

                    if (System.currentTimeMillis() - queuePlayer.getSinceJoined() < 1500L) {
                        System.out.println("Nop");

                        return;
                    }

                    queuePlayer.setPosition(0);

                    this.update(null);

                    System.out.println("Pushing!");

                    this.playerPriorityQueue.remove(queuePlayer);
                },
                30,
                true
        );
    }

    public void replyJoined(@NonNull QueuePlayer queuePlayer) {
        this.playerPriorityQueue.add(queuePlayer);

        this.update(queuePlayer.getXuid());
    }

    public void replyLeaved(@NonNull String xuid) {
        this.playerPriorityQueue.removeIf(queuePlayer -> {
            if (!queuePlayer.getXuid().equals(xuid)) return false;

            queuePlayer.setPosition(-1);

            return true;
        });

        this.update(null);
    }

    public void update(@Nullable String sourceXuid) {
        String serverDisplayName = this.getServerDisplayName();

        int position = 1;
        for (QueuePlayer queuePlayer : this.playerPriorityQueue) {
            if (queuePlayer.getPosition() != 0) {
                queuePlayer.setPosition(position++);
            }

            PlorexAPI.getInstance().getBridgeRepository().publish(
                    ResponsePlayerStatusPacket.create(
                            queuePlayer.getXuid(),
                            serverDisplayName,
                            queuePlayer.getPosition(),
                            this.playerPriorityQueue.size(),
                            this.getServer().getOnlinePlayersCount(),
                            this.getServer().getMaxPlayers(),
                            sourceXuid != null && sourceXuid.equals(queuePlayer.getXuid())
                    ),
                    true
            );
        }
    }

    public static @NonNull String wrapMessage(@NonNull String xuid, @NonNull QueueInfo queueInfo) {
        if (instance == null) {
            throw new IllegalStateException("Paradox has not been initialized yet!");
        }

        String message = "";
        String groupPrefix = instance.getPlayerGroupPrefix(xuid);

        int position = queueInfo.getPosition();

        int diff = queueInfo.getSize() - position;
        if (diff > 0 && groupPrefix != null && position > 0) {
            message += "&7Your " + groupPrefix + "&r&7 rank has placed you in front of " + diff + " players.\n";
        }

        if (position == 0) position = 1;

        message += "&8&l>&r&f Queue: &6" + queueInfo.getDisplayName() + "\n&8&l>&r&f Position: &6#" + position + "/" + queueInfo.getSize();

        return message;
    }

    /**
     * Parse the server name
     * @param sourceServerName the source server name
     * @return the server name
     */
    public @Nullable String parseServerName(@NonNull String sourceServerName) {
        for (String targetServerName : this.getConfig().getStringList("servers")) {
            if (!sourceServerName.equalsIgnoreCase(targetServerName)) continue;

            return targetServerName;
        }

        return null;
    }

    public @Nullable String getPlayerGroupPrefix(@NonNull String xuid) {
        Account account = AccountManager.getInstance().find(xuid);
        if (account == null) return null;

        Group highestGroup = account.getHighestGroup();
        if (highestGroup.getName().equalsIgnoreCase("default")) return null;

        return highestGroup.getDisplayName();
    }

    /**
     * Get the player group priority
     * @param xuid the player xuid
     * @return the player group priority
     */
    public int getPlayerGroupPriority(@NonNull String xuid) {
        Account account = AccountManager.getInstance().find(xuid);
        if (account == null) return 1;

        return account.getHighestGroup().getPriority();
    }

    private @NonNull String getServerDisplayName() {
        return PlorexAPI.getInstance().getServerName() + (this.getServer().hasWhitelist() ? " &c(Whitelisted)" : "");
    }
}