package it.bitrule.paradox.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.utils.TextFormat;
import it.bitrule.paradox.Paradox;
import it.bitrule.paradox.object.QueuePlayer;
import it.bitrule.paradox.registry.QueueRegistry;

public final class JoinQueueCommand extends Command {

    public JoinQueueCommand(String name, String description) {
        super(name, description);
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextFormat.RED + "You must be a player to use this command!");

            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(TextFormat.RED + "Usage: /joinqueue <server>");

            return true;
        }

        String targetServerName = Paradox.getInstance().parseServerName(args[0]);
        if (targetServerName == null) {
            sender.sendMessage(TextFormat.RED + "The server " + args[0] + " does not exist!");

            return true;
        }

        QueuePlayer queuePlayer = QueueRegistry.getInstance()
                .getQueuePlayerObjectCache()
                .findById(((Player) sender).getLoginChainData().getXUID())
                .orElse(null);
        if (queuePlayer != null) {
            sender.sendMessage(TextFormat.RED + "You are already in the queue for " + queuePlayer.getServerName() + "!");

            return true;
        }

        QueueRegistry.getInstance()
                .lock(new QueuePlayer(
                        ((Player) sender).getLoginChainData().getXUID(),
                        sender.getName(),
                        targetServerName,
                        System.currentTimeMillis(),
                        Paradox.getInstance().getPlayerGroupPriority(((Player) sender).getLoginChainData().getXUID())
                )).whenComplete((queueInfo, throwable) -> {
                    if (throwable != null || queueInfo == null) {
                        sender.sendMessage(TextFormat.RED + "An error occurred while joining the queue for " + targetServerName + "!");

                        return;
                    }

                    String message = "&aYou have joined the queue for &6" + queueInfo.getDisplayName() + "&a!\n";
                    message += Paradox.wrapMessage(((Player) sender).getLoginChainData().getXUID(), queueInfo);

                    sender.sendMessage(TextFormat.colorize(message));
                });

        return true;
    }
}