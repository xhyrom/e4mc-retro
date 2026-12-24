package link.e4mc.core;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import cpw.mods.fml.relauncher.RelaunchClassLoader;

import java.lang.reflect.Method;
import java.util.Map;

@SuppressWarnings("unused")
@IFMLLoadingPlugin.TransformerExclusions({
        "link.e4mc.",
        "dev.xhyrom.",
        "org.spongepowered.asm.",
        "org.tinylog.",
        "folk.sisby.",
        "com.electronwill.",
        "com.google.gson."
})
public class E4mcClientForgeCore implements IFMLLoadingPlugin {
    public E4mcClientForgeCore() {}

    static {
        excludeBundledClassesFromFmlTransformers();
    }

    private static void excludeBundledClassesFromFmlTransformers() {
        ClassLoader classLoader = E4mcClientForgeCore.class.getClassLoader();
        if (!(classLoader instanceof RelaunchClassLoader)) {
            return;
        }

        try {
            Method method = RelaunchClassLoader.class.getDeclaredMethod("addTransformerExclusion", String.class);
            method.setAccessible(true);
            method.invoke(classLoader, "link.e4mc.");
            method.invoke(classLoader, "dev.xhyrom.");
            method.invoke(classLoader, "org.spongepowered.asm.");
            method.invoke(classLoader, "org.tinylog.");
            method.invoke(classLoader, "folk.sisby.");
            method.invoke(classLoader, "com.electronwill.");
            method.invoke(classLoader, "com.google.gson.");
        } catch (Throwable ignored) {
            // The @TransformerExclusions annotation still protects the coremod classes.
        }
    }

    @Override
    public String[] getLibraryRequestClass() {
        return new String[0];
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[] {
                "link.e4mc.core.FMLTransformer",
                "link.e4mc.core.GameTransformer"
        };
    }

    @Override
    public String getModContainerClass() {
        return "link.e4mc.platform.E4mcModContainer";
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {}
}
