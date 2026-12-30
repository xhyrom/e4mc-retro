package link.e4mc.command;

import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;

public final class CommandPermissions {
    private CommandPermissions() {}

    public static boolean isServerOwner(ICommandSender sender) {
        if (sender == null) {
            return false;
        }

        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return false;
        }

        String owner = server.getServerOwner();
        if (owner != null) {
            return owner.equals(sender.getCommandSenderName());
        }

        return sender.getCommandSenderName().equals("Server");
    }
}
