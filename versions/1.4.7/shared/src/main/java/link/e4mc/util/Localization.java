package link.e4mc.util;

import link.e4mc.E4mcClient;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class Localization {
    private Localization() {}

    public static void load(Properties table) {
        if (table == null) {
            return;
        }

        InputStream stream = Localization.class.getResourceAsStream("/assets/e4mc_retro_minecraft/lang/en_US.lang");
        if (stream == null) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                int separator = line.indexOf('=');
                if (separator <= 0) {
                    continue;
                }

                table.setProperty(line.substring(0, separator).trim(), line.substring(separator + 1).trim());
            }
        } catch (IOException e) {
            E4mcClient.LOGGER.warn("Failed to load e4mc translations");
        }
    }
}
