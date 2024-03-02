package it.bitrule.paradox.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.block.BlockBreakEvent;
import lombok.NonNull;

public final class BlockBreakListener implements Listener {

    @EventHandler
    public void onBlockBreakEvent(@NonNull BlockBreakEvent ev) {
        Player player = ev.getPlayer();
        if (player.isCreative() && player.hasPermission("paradox.admin")) return;

        ev.setCancelled();
    }
}