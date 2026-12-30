package link.e4mc.mixin;

import link.e4mc.E4mcClient;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.EnumGameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IntegratedServer.class)
public class IntegratedServerMixin {
    @Inject(method = "shareToLAN", at = @At("RETURN"))
    public void shareToLAN(EnumGameType gameType, boolean allowedCommandsForEveryone, CallbackInfoReturnable<String> cir) {
        E4mcClient.onLanOpened(cir.getReturnValue());
    }

    @Inject(method = "stopServer", at = @At("HEAD"))
    public void stopServer(CallbackInfo ci) {
        E4mcClient.stopHostSession();
    }

    @Inject(method = "initiateShutdown", at = @At("HEAD"))
    public void initiateShutdown(CallbackInfo ci) {
        E4mcClient.stopHostSession();
    }
}
