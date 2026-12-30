package link.e4mc.mixin;

import link.e4mc.util.Localization;
import net.minecraft.util.StringTranslate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Properties;

@Mixin(StringTranslate.class)
public abstract class StringTranslateMixin {
    @Shadow public Properties translateTable;

    @Inject(method = "setLanguage", at = @At("RETURN"))
    private void e4mc$loadTranslations(String language, boolean force, CallbackInfo ci) {
        Localization.load(this.translateTable);
    }
}
