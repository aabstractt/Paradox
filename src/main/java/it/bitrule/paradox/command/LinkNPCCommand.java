package it.bitrule.paradox.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.entity.Entity;
import cn.nukkit.utils.TextFormat;
import it.bitrule.stray.common.registry.MonitorRegistry;
import it.bitrule.stray.common.server.ServerInfo;
import it.bitrule.stray.common.utils.JavaUtils;

public final class LinkNPCCommand extends Command {

    public LinkNPCCommand(String name, String description) {
        super(name, description);
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextFormat.RED + "This command can only be used in-game");

            return true;
        }

        if (!sender.hasPermission("paradox.command.addnpc")) {
            sender.sendMessage(TextFormat.RED + "You don't have permission to use this command");

            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(TextFormat.RED + "Usage: /addnpc <id> <server>");

            return true;
        }

        Integer entityId = JavaUtils.parseNumeric(args[0]);
        if (entityId == null) {
            sender.sendMessage(TextFormat.RED + "Invalid entity ID");

            return true;
        }

        Entity entity = ((Player) sender).getLevel().getEntity(entityId);
        if (entity == null) {
            sender.sendMessage(TextFormat.RED + "Entity not found");

            return true;
        }

        String serverName = MonitorRegistry.getInstance()
                .getServerInfoObjectCache()
                .findById(args[1].toLowerCase())
                .map(ServerInfo::getName)
                .orElse(args[1]);

        entity.namedTag.putString("Server-Name", serverName);

        sender.sendMessage(TextFormat.GREEN + "Entity " + entityId + " is now linked to server " + serverName);

        return true;
    }
}