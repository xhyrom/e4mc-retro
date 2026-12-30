package link.e4mc.command;

import net.minecraft.command.CommandServerBanlist;
import net.minecraft.command.ICommandSender;

public class CommandServerBanlistCompat extends CommandServerBanlist {
    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        if (CommandPermissions.isServerOwner(sender)) {
            return true;
        }

        return super.canCommandSenderUseCommand(sender);
    }
}
