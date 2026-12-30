package link.e4mc.core;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import net.minecraft.launchwrapper.Launch;
import org.spongepowered.asm.launch.MixinBootstrap;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
@IFMLLoadingPlugin.TransformerExclusions({
        "link.e4mc.core",
        "link.e4mc.command",
        "link.e4mc.platform",
        "link.e4mc.session",
        "link.e4mc.util",
        "link.e4mc.E4mcClient",
        "link.e4mc.Config",
        "link.e4mc.shadow",
        "dev.xhyrom",
        "org.tinylog",
        "folk.sisby",
        "com.electronwill",
        "com.google.gson",
        "org.apache.logging.log4j"
})
@IFMLLoadingPlugin.SortingIndex(Integer.MIN_VALUE + 2)
public class E4mcClientForgeCore implements IFMLLoadingPlugin {
    public E4mcClientForgeCore() {}

    static {
        fixMixinClasspathOrder();
        MixinBootstrap.init();
        org.spongepowered.asm.mixin.Mixins.addConfiguration("e4mc_retro_minecraft.mixins.json");
    }

    private static void fixMixinClasspathOrder() {
        // Borrowed from VanillaFix -- Move jar up in the classloader's URLs to make sure that the latest version of Mixin is used
        URL url = E4mcClientForgeCore.class.getProtectionDomain().getCodeSource().getLocation();
        givePriorityInClasspath(url, Launch.classLoader);
        givePriorityInClasspath(url, (URLClassLoader) ClassLoader.getSystemClassLoader());
    }

    private static void givePriorityInClasspath(URL url, URLClassLoader classLoader) {
        try {
            Field ucpField = URLClassLoader.class.getDeclaredField("ucp");
            ucpField.setAccessible(true);
            List<URL> urls = new ArrayList<>(Arrays.asList(classLoader.getURLs()));
            urls.remove(url);
            urls.add(0, url);
            Class<?> ucp = Class.forName("sun.misc.URLClassPath");
            Constructor<?> c = ucp.getDeclaredConstructor(URL[].class);
            ucpField.set(classLoader, c.newInstance((Object) urls.toArray(new URL[0])));
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public String[] getLibraryRequestClass() {
        return new String[0];
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[] {
                "link.e4mc.core.FMLTransformer"
        };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {}
}
