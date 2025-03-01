package it.bitrule.paradox.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.projectile.EntityEnderPearl;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.entity.ProjectileLaunchEvent;
import cn.nukkit.event.player.PlayerInteractEvent;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import com.denzelcode.form.FormAPI;
import com.denzelcode.form.event.SimpleFormButtonClickEvent;
import com.denzelcode.form.window.SimpleWindowForm;
import it.bitrule.stray.common.registry.MonitorRegistry;
import it.bitrule.stray.common.server.ServerInfo;
import it.bitrule.stray.common.server.ServerStatus;
import lombok.NonNull;

import java.util.List;

public final class PlayerInteractListener implements Listener {

    private final @NonNull List<String> servers = List.of("HCF", "UHCF");

    @EventHandler
    public void onPlayerInteractEvent(@NonNull PlayerInteractEvent ev) {
        Player player = ev.getPlayer();
        if (!player.isOnline()) return;

        Item item = ev.getItem();
        if (item == null || item.isNull()) return;

        if (item.getCustomName().equals(PlayerJoinListener.COSMETICS_DISPLAY_NAME)) {
            Server.getInstance().getCommandMap().dispatch(player, "cosmetics");

            return;
        }

        if (!item.getCustomName().equals(PlayerJoinListener.SERVER_SELECTOR_DISPLAY_NAME)) return;

        SimpleWindowForm simpleWindowForm = FormAPI.simpleWindowForm("server-selector", "Server Selector");
        for (String server : this.servers) {
            simpleWindowForm.addButton(server, serverButton(server));
        }

        player.showFormWindow(simpleWindowForm);
    }

    @EventHandler
    public void onSimpleFormButtonClickEvent(SimpleFormButtonClickEvent ev) {
        Player source = ev.getPlayer();
        if (source == null || !source.isOnline() || ev.isClosed()) return;

        if (!ev.getForm().getName().equals("server-selector")) return;

        Server.getInstance().dispatchCommand(
                source,
                "joinqueue " + ev.getButton().getName()
        );
    }

    @EventHandler
    public void onProjectileLaunchEvent(@NonNull ProjectileLaunchEvent ev) {
        if (!(ev.getEntity() instanceof EntityEnderPearl)) return;

        Entity shooter = ev.getShooter();
        if (!(shooter instanceof Player)) return;

        Server.getInstance()
                .getScheduler()
                .scheduleDelayedTask(
                        () -> ((Player) shooter).getInventory().setItem(4, Item.get(Item.ENDER_PEARL)
                                .setCustomName(PlayerJoinListener.ENDERPEARL_DISPLAY_NAME)
                        ),
                        10
                );
    }

    public static @NonNull String serverButton(@NonNull String serverName) {
        ServerInfo serverInfo = MonitorRegistry.getInstance()
                .getServerInfoObjectCache()
                .findById(serverName.toLowerCase())
                .orElse(null);
        if (serverInfo == null) return serverName + "\n" + TextFormat.DARK_RED + "Offline";

        ServerStatus serverStatus = serverInfo.getServerStatus();
        if (serverStatus.equals(ServerStatus.OFFLINE)) return serverInfo.getName() + "\n" + TextFormat.DARK_RED + "Offline";
        if (serverStatus.equals(ServerStatus.MAINTENANCE)) return serverInfo.getName() + "\n" + TextFormat.GOLD + "Maintenance";

        return serverInfo.getName() + "\n" + TextFormat.GREEN + serverInfo.getCurrentPlayers() + "/" + serverInfo.getMaxSlots();
    }
}