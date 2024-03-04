package it.bitrule.paradox.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerLocallyInitializedEvent;
import cn.nukkit.level.Location;
import it.bitrule.stray.common.utils.concurrency.ConcurrentObjectCache;
import it.bitrule.stray.common.utils.concurrency.ObjectCache;
import lombok.NonNull;

public final class PlayerLocallyInitializedListener implements Listener {

    public final static @NonNull ObjectCache<String, Location> SPAWN_CACHE = new ConcurrentObjectCache<>();

    @EventHandler
    public void onPlayerLocallyInitializedEvent(@NonNull PlayerLocallyInitializedEvent ev) {
        Player player = ev.getPlayer();

        SPAWN_CACHE.add(player.getLoginChainData().getXUID(), player.getLocation());
    }
}