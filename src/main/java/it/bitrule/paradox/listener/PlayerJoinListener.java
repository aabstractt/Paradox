package it.bitrule.paradox.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerJoinEvent;
import cn.nukkit.level.Location;
import cn.nukkit.utils.TextFormat;
import lombok.NonNull;

public final class PlayerJoinListener implements Listener {

    @EventHandler
    public void onPlayerJoinEvent(@NonNull PlayerJoinEvent ev) {
        Player player = ev.getPlayer();

        player.getCursorInventory().clearAll();
        player.getInventory().clearAll();

        player.setGamemode(Player.SURVIVAL);
        player.setHealth(20);
        player.getFoodData().setLevel(20);
        player.setFoodEnabled(false);

        player.teleport(player.getLevel().getSafeSpawn());

        ev.setJoinMessage(TextFormat.colorize("&8[&b+&8]&3 " + player.getName()));

        PlayerLocallyInitializedListener.SPAWN_CACHE
                .findById(player.getLoginChainData().getXUID())
                .ifPresent(player::teleport);

        Server.getInstance().getScheduler().scheduleDelayedTask(
                () -> {
                    if (player.isInsideOfSolid()) {
                        player.teleport(player.getLevel().getSafeSpawn());
                    }
                },
                40
        );
    }
}