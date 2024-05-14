package it.bitrule.paradox.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerChatEvent;
import cn.nukkit.utils.TextFormat;
import dev.aabstractt.winker.account.Account;
import dev.aabstractt.winker.manager.AccountManager;
import it.bitrule.paradox.Paradox;
import it.bitrule.stray.common.utils.MinecraftUtils;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class PlayerChatListener implements Listener {

    private final @NonNull Paradox plugin;

    @EventHandler
    public void onPlayerChatEvent(@NonNull PlayerChatEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        String message = ev.getMessage().replace("$", "\\$").replace("\\", "\\\\");
        if (!source.hasPermission("paradox.chat.color")) {
            message = TextFormat.clean(MinecraftUtils.restripText(message));
        } else {
            message = TextFormat.colorize(message);
        }

        List<String> blockedWords = this.plugin.getConfig().getStringList("blocked-words");
        if (blockedWords != null) {
            for (String blockedWord : blockedWords) {
                message = message.replace(blockedWord, "****");
            }
        }

        if (message.isEmpty()) {
            ev.setCancelled();

            return;
        }

        Account account = AccountManager.getInstance().find(source.getLoginChainData().getXUID());
        if (account == null) {
            ev.setCancelled();

            return;
        }

        String prefix = account.getHighestGroup().getPrefix();
        String suffix = account.getHighestGroup().getSuffix();
        if (prefix == null && suffix == null) {
            ev.setCancelled();

            return;
        }

        ev.setFormat(TextFormat.colorize("<first_tag>" + prefix + source.getName() + "<second_tag>" + TextFormat.DARK_GRAY + ": " + suffix + message));
    }
}