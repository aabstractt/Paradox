package it.bitrule.paradox.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.utils.TextFormat;
import it.bitrule.paradox.object.QueuePlayer;
import it.bitrule.paradox.protocol.RequestPlayerStatusPacket;
import it.bitrule.paradox.registry.QueueRegistry;
import it.bitrule.plorex.shared.PlorexAPI;

public final class LeaveQueueCommand extends Command {

    public LeaveQueueCommand(String name, String description) {
        super(name, description);
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextFormat.RED + "You must be a player to use this command!");

            return true;
        }

        QueuePlayer queuePlayer = QueueRegistry.getInstance()
                .getQueuePlayerObjectCache()
                .remove(((Player) sender).getLoginChainData().getXUID());
        if (queuePlayer == null) {
            sender.sendMessage(TextFormat.RED + "You are not in any queue!");

            return true;
        }

        PlorexAPI.getInstance().getBridgeRepository().publish(
                RequestPlayerStatusPacket.create(
                        queuePlayer.getXuid(),
                        queuePlayer.getName(),
                        queuePlayer.getServerName(),
                        "bungeecord01",
                        -1,
                        -1
                ),
                true
        );

        sender.sendMessage(TextFormat.GREEN + "You have left the queue for " + queuePlayer.getServerName() + "!");

        return true;
    }
}