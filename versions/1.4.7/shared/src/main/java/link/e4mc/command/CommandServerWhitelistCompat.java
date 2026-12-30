package link.e4mc.command;

import net.minecraft.command.CommandServerWhitelist;
import net.minecraft.command.ICommandSender;

public class CommandServerWhitelistCompat extends CommandServerWhitelist {
    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        if (CommandPermissions.isServerOwner(sender)) {
            return true;
        }

        return super.canCommandSenderUseCommand(sender);
    }
}
