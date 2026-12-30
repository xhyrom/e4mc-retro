package link.e4mc.mixin;

import link.e4mc.E4mcClient;
import net.minecraft.command.CommandHandler;
import net.minecraft.command.ServerCommandManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommandManager.class)
public abstract class ServerCommandManagerMixin extends CommandHandler {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void e4mc$registerCommands(CallbackInfo ci) {
        E4mcClient.commands().forEach(this::registerCommand);
    }
}
