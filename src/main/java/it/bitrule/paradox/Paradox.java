package it.bitrule.paradox;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.Entity;
import cn.nukkit.level.Level;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.TextFormat;
import dev.aabstractt.winker.account.Account;
import dev.aabstractt.winker.manager.AccountManager;
import dev.aabstractt.winker.permissible.Group;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.paradox.command.LinkNPCCommand;
import it.bitrule.paradox.listener.*;
import it.bitrule.stray.common.registry.MonitorRegistry;
import it.bitrule.stray.common.server.ServerInfo;
import it.bitrule.stray.common.server.ServerStatus;
import it.bitrule.stray.common.server.queue.QueueSlot;
import it.bitrule.stray.server.ScoreboardManager;
import it.bitrule.stray.server.StrayServer;
import it.bitrule.stray.server.player.LocalPlayer;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.text.SimpleDateFormat;
import java.util.Objects;

public final class Paradox extends PluginBase {

    public final static SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yy");
    public final static @NonNull SimpleDateFormat HOUR_DATE_FORMAT = new SimpleDateFormat("HH:mm");

    @Override
    public void onEnable() {
        this.saveDefaultConfig();

        this.getServer().getPluginManager().registerEvents(new PlayerInteractListener(), this);
        this.getServer().getPluginManager().registerEvents(new BlockPlaceListener(), this);
        this.getServer().getPluginManager().registerEvents(new BlockBreakListener(), this);
        this.getServer().getPluginManager().registerEvents(new EntityDamageListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerLocallyInitializedListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerChatListener(this), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);

        this.getServer().getCommandMap().register("linknpc", new LinkNPCCommand("linknpc", "Link an entity to a server"));

        ScoreboardManager.replacer = this::replacePlaceholders;

        System.out.println("Paradox has been enabled!");

        this.getServer().getScheduler().scheduleRepeatingTask(
                this,
                () -> {
                    Level level = this.getServer().getDefaultLevel();

                    level.setRaining(false);

                    for (Entity entity : level.getEntities()) {
                        if (entity.isClosed()) continue;

                        String serverName = entity.namedTag.getString("Server-Name");
                        if (serverName == null || serverName.isEmpty()) continue;

                        ServerInfo serverInfo = MonitorRegistry.getInstance()
                                .getServerInfoObjectCache()
                                .findById(serverName.toLowerCase())
                                .orElse(null);
                        ServerStatus serverStatus = serverInfo != null ? serverInfo.getServerStatus() : ServerStatus.OFFLINE;

                        String text = this.getConfig().getString(serverName.toLowerCase() + "." + serverStatus.name().toLowerCase(), "");
                        if (text == null || text.isEmpty()) continue;

                        entity.setNameTag(TextFormat.colorize(text
                                .replaceAll("<server>", serverName)
                                .replaceAll("<status>", serverStatus.name())
                                .replaceAll("<players-online>", String.valueOf(serverInfo != null ? serverInfo.getCurrentPlayers() : 0))
                                .replaceAll("<max-players>", String.valueOf(serverInfo != null ? serverInfo.getMaxSlots() : 0))
                                .replaceAll("<players-queued>", String.valueOf(serverInfo != null ? serverInfo.getQueuedPlayers() : 0))
                        ));
                        entity.setNameTagAlwaysVisible(true);
                        entity.setNameTagVisible(true);
                    }

                    for (Player player : Server.getInstance().getOnlinePlayers().values()) {
                        if (!player.isOnline()) continue;

                        Account account = AccountManager.getInstance().find(player.getLoginChainData().getXUID());
                        if (account == null) continue;

                        player.setNameTag(TextFormat.colorize(Objects.requireNonNull(account.getHighestGroup().getColor())) + player.getName());
                    }
                },
                10,
                true
        );
    }

    private @Nullable String replacePlaceholders(@NonNull Player source, @NonNull String placeholder) {
        if (placeholder.equalsIgnoreCase("network_online")) {
            return String.valueOf(MonitorRegistry.getInstance().getServerInfoObjectCache().values().stream()
                    .mapToInt(ServerInfo::getCurrentPlayers)
                    .sum()
            );
        }

        if (placeholder.equalsIgnoreCase("self_name")) return source.getName();
        if (placeholder.equalsIgnoreCase("self_rank")) {
            Account account = AccountManager.getInstance().find(source.getLoginChainData().getXUID());
            if (account == null) return "None";

            Group highestGroup = account.getHighestGroup();
            if (highestGroup.getName().equalsIgnoreCase("default")) return "None";

            return highestGroup.getDisplayName();
        }

        if (placeholder.equalsIgnoreCase("server_date")) {
            long now = System.currentTimeMillis();

            return "&8" + DATE_FORMAT.format(now) + " &7" + HOUR_DATE_FORMAT.format(now);
        }

        if (placeholder.equalsIgnoreCase("self_coins")) {
            ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
            if (profileModel == null) return "-1";

            return String.valueOf(profileModel.getCoins());
        }

        LocalPlayer localPlayer = StrayServer.getInstance()
                .getPlayerObjectCache()
                .findById(source.getLoginChainData().getXUID())
                .orElse(null);
        if (localPlayer == null) return null;

        QueueSlot queueSlot = localPlayer.getQueueSlot();
        if (queueSlot == null || localPlayer.getQueueInfoPromise() != null) return null;

        ServerInfo serverInfo = MonitorRegistry.getInstance()
                .getServerInfoObjectCache()
                .findById(queueSlot.getServerName().toLowerCase())
                .orElse(null);
        if (serverInfo == null) return null;

        if (placeholder.equalsIgnoreCase("queue_title")) return "";

        if (placeholder.equalsIgnoreCase("queue_server")) {
            return queueSlot.getServerName();
        }

        if (placeholder.equalsIgnoreCase("queue_slot")) {
            return queueSlot.getSlot() + "/" + serverInfo.getQueuedPlayers();
        }

        if (placeholder.equalsIgnoreCase("queue_empty")) return "";

        return null;
    }
}