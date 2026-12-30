package link.e4mc.platform;

import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import cpw.mods.fml.common.DummyModContainer;
import cpw.mods.fml.common.LoadController;
import cpw.mods.fml.common.MetadataCollection;
import cpw.mods.fml.common.ModMetadata;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.registry.LanguageRegistry;
import link.e4mc.E4mcClient;
import net.minecraft.command.CommandBase;
import net.minecraft.util.StringTranslate;

import java.io.InputStream;
import java.net.URL;
import java.util.Arrays;

@SuppressWarnings("unused")
public class E4mcModContainer extends DummyModContainer {

    public E4mcModContainer() {
        super(loadMetadata());
    }

    private static ModMetadata loadMetadata() {
        try {
            InputStream stream = E4mcModContainer.class.getResourceAsStream("/mcmod.info");
            if (stream != null) {
                MetadataCollection collection = MetadataCollection.from(stream, "e4mc-retro");
                ModMetadata metadata = collection.getMetadataForId(E4mcClient.MOD_ID, null);
                if (metadata != null) {
                    return metadata;
                }
            }
        } catch (Throwable ignored) {
            // Fall back to manually created metadata below.
        }

        ModMetadata metadata = new ModMetadata();
        metadata.modId = E4mcClient.MOD_ID;
        metadata.name = "e4mc Retro";
        metadata.description = "Open a LAN server to anyone, anywhere, anytime. For Forge 1.4.7, place this jar in the coremods folder.";
        metadata.url = "https://modrinth.com/mod/e4mc-retro";
        metadata.authorList = Arrays.asList("skyevg", "xhyrom");
        metadata.credits = "skyevg as original author, xhyrom for the backport";
        metadata.logoFile = "assets/" + E4mcClient.MOD_ID + "/icon.png";

        String version = E4mcModContainer.class.getPackage().getImplementationVersion();
        metadata.version = version != null ? version : "1.1.1";
        return metadata;
    }

    @Override
    public boolean registerBus(EventBus bus, LoadController controller) {
        bus.register(this);
        return true;
    }

    @Subscribe
    public void preInit(FMLPreInitializationEvent event) {
        loadLocalizations();
        E4mcClient.init();
    }

    private static void loadLocalizations() {
        URL localization = E4mcModContainer.class.getResource("/assets/e4mc_retro_minecraft/lang/en_US.lang");
        if (localization == null) {
            return;
        }

        LanguageRegistry.instance().loadLocalization(localization, "en_US", false);
        try {
            if (StringTranslate.getInstance() != null) {
                LanguageRegistry.reloadLanguageTable();
            }
        } catch (Throwable ignored) {
            // StringTranslate will merge the LanguageRegistry data the next time it is loaded.
        }
    }

    @Subscribe
    public void serverStarting(FMLServerStartingEvent event) {
        for (CommandBase command : E4mcClient.commands()) {
            event.registerServerCommand(command);
        }
    }
}
