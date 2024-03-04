package it.bitrule.paradox.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import cn.nukkit.utils.TextFormat;
import lombok.NonNull;

public final class PlayerQuitListener implements Listener {

    @EventHandler
    public void onPlayerQuitEvent(@NonNull PlayerQuitEvent ev) {
        ev.setQuitMessage(TextFormat.colorize("&8[&c-&8]&3 " + ev.getPlayer().getName()));

        PlayerLocallyInitializedListener.SPAWN_CACHE.remove(ev.getPlayer().getLoginChainData().getXUID());
    }
}