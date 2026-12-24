package link.e4mc.core;

import link.e4mc.E4mcClient;

import java.net.URL;

@SuppressWarnings("unused")
public class GameHooks {
    public static void onShareToLAN(String address) {
        E4mcClient.onLanOpened(address);
    }

    public static void onIntegratedServerStop() {
        E4mcClient.stopHostSession();
    }

    public static String rewriteServerAddress(String address) {
        if (address != null && address.startsWith("cloudflared://")) {
            String targetHost = address.substring("cloudflared://".length()).trim();

            if (targetHost.isEmpty()) {
                return address;
            }

            int localPort = E4mcClient.getOrCreateClientProxy(targetHost);
            return "127.0.0.1:" + localPort;
        }

        return address;
    }

    public static URL fixNativeLibraryResource(URL current, String path, ClassLoader loader) {
        if (current == null && loader != null) {
            return loader.getResource(path);
        }

        return current;
    }
}
