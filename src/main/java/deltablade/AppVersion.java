package deltablade;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Versión de la release tomada de la compilación de Maven, por ejemplo 1.0.0.
 */
public final class AppVersion {

    private static final String FALLBACK = "1.0.0";
    private static final String VALUE = load();

    private AppVersion() {}

    /**
     * Devuelve la versión del juego, leída de {@code version.properties}.
     *
     * @return versión, por ejemplo "1.0.8"
     */
    public static String current() {
        return VALUE;
    }

    /**
     * Devuelve la versión del juego precedida de "v", para mostrarla en pantalla.
     *
     * @return etiqueta de versión, por ejemplo "v1.0.8"
     */
    public static String label() {
        return "v" + VALUE;
    }

    private static String load() {
        try (InputStream in = AppVersion.class.getResourceAsStream("/deltablade/version.properties")) {
            if (in == null) {
                return FALLBACK;
            }
            Properties properties = new Properties();
            properties.load(in);
            String version = properties.getProperty("version", FALLBACK).trim();
            return version.isEmpty() || version.contains("${") ? FALLBACK : version;
        } catch (IOException | IllegalArgumentException e) {
            return FALLBACK;
        }
    }
}
