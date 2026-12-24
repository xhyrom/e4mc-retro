package link.e4mc.command;

import net.minecraft.command.CommandServerBan;
import net.minecraft.command.ICommandSender;

public class CommandServerBanCompat extends CommandServerBan {
    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        if (CommandPermissions.isServerOwner(sender)) {
            return true;
        }

        return super.canCommandSenderUseCommand(sender);
    }
}
