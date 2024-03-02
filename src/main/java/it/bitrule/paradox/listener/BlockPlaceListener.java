package it.bitrule.paradox.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.block.BlockPlaceEvent;
import lombok.NonNull;

public final class BlockPlaceListener implements Listener {

    @EventHandler
    public void onBlockPlaceEvent(@NonNull BlockPlaceEvent ev) {
        Player player = ev.getPlayer();
        if (player.isCreative() && player.hasPermission("paradox.admin")) return;

        ev.setCancelled();
    }
}