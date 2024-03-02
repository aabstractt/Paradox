package it.bitrule.paradox.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.entity.EntityDamageEvent;
import lombok.NonNull;

public final class EntityDamageListener implements Listener {

    @EventHandler
    public void onEntityDamageEvent(@NonNull EntityDamageEvent ev) {
        ev.setCancelled();
    }
}