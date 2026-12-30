package link.e4mc.command;

import net.minecraft.command.CommandServerPardon;
import net.minecraft.command.ICommandSender;

public class CommandServerPardonCompat extends CommandServerPardon {
    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        if (CommandPermissions.isServerOwner(sender)) {
            return true;
        }

        return super.canCommandSenderUseCommand(sender);
    }
}
