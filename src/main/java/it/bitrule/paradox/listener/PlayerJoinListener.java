package it.bitrule.paradox.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerJoinEvent;
import cn.nukkit.item.ItemArrow;
import cn.nukkit.item.ItemCompass;
import cn.nukkit.item.ItemEnderPearl;
import cn.nukkit.utils.TextFormat;
import lombok.NonNull;

public final class PlayerJoinListener implements Listener {

    public final static @NonNull String SERVER_SELECTOR_DISPLAY_NAME = TextFormat.colorize("&r&u&lServer Selector");
    public final static @NonNull String COSMETICS_DISPLAY_NAME = TextFormat.colorize("&r&g&lCosmetics");
    public final static @NonNull String ENDERPEARL_DISPLAY_NAME = TextFormat.colorize("&r&b&lEnderpearl");

    @EventHandler
    public void onPlayerJoinEvent(@NonNull PlayerJoinEvent ev) {
        Player player = ev.getPlayer();

        player.getCursorInventory().clearAll();
        player.getInventory().clearAll();

        player.setGamemode(Player.SURVIVAL);
        player.setHealth(20);
        player.getFoodData().setFood(20);
        player.getFoodData().setEnabled(false);

        player.getInventory().setItem(0, new ItemCompass()
                .setCustomName(SERVER_SELECTOR_DISPLAY_NAME)
        );
        player.getInventory().setItem(4, new ItemEnderPearl()
                .setCustomName(ENDERPEARL_DISPLAY_NAME)
        );
        player.getInventory().setItem(8, new ItemArrow()
                .setCustomName(COSMETICS_DISPLAY_NAME)
        );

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