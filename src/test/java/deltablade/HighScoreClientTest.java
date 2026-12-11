package deltablade;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Pruebas unitarias de la clave HMAC de {@link HighScoreClient}.
 */
@DisplayName("Cliente de récords globales")
class HighScoreClientTest {

    private String propiedadOriginal;

    @BeforeEach
    void guardarPropiedad() {
        propiedadOriginal = System.getProperty(HighScoreClient.SECRET_PROPERTY);
        System.clearProperty(HighScoreClient.SECRET_PROPERTY);
    }

    @AfterEach
    void restaurarPropiedad() {
        if (propiedadOriginal == null) {
            System.clearProperty(HighScoreClient.SECRET_PROPERTY);
        } else {
            System.setProperty(HighScoreClient.SECRET_PROPERTY, propiedadOriginal);
        }
    }

    @Nested
    @DisplayName("Dado que no hay clave configurada")
    class SinClave {

        @Test
        @DisplayName("Entonces no se pueden enviar récords y el token está vacío")
        void sinClaveNoSeEnvia() {
            assumeTrue(System.getenv(HighScoreClient.SECRET_ENV) == null,
                    "La variable de entorno está definida en esta máquina");
            assertFalse(HighScoreClient.canSubmit());
            assertEquals("", HighScoreClient.token("ANDREA", 1000, 5));
        }
    }

    @Nested
    @DisplayName("Dado que la clave se configura con una propiedad del sistema")
    class ConClave {

        @Test
        @DisplayName("Entonces se pueden enviar récords")
        void conClaveSePuedeEnviar() {
            System.setProperty(HighScoreClient.SECRET_PROPERTY, "clave-de-prueba");
            assertTrue(HighScoreClient.canSubmit());
        }

        @Test
        @DisplayName("Entonces el token es un HMAC-SHA256 en hexadecimal (64 caracteres)")
        void elTokenEsHexadecimal() {
            System.setProperty(HighScoreClient.SECRET_PROPERTY, "clave-de-prueba");
            String token = HighScoreClient.token("ANDREA", 1000, 5);
            assertEquals(64, token.length());
            assertTrue(token.matches("[0-9a-f]{64}"), token);
        }

        @Test
        @DisplayName("Entonces el mismo récord genera siempre el mismo token")
        void elTokenEsDeterminista() {
            System.setProperty(HighScoreClient.SECRET_PROPERTY, "clave-de-prueba");
            assertEquals(HighScoreClient.token("ANDREA", 1000, 5), HighScoreClient.token("ANDREA", 1000, 5));
        }

        @Test
        @DisplayName("Entonces otra clave genera un token distinto")
        void otraClaveOtroToken() {
            System.setProperty(HighScoreClient.SECRET_PROPERTY, "clave-de-prueba");
            String uno = HighScoreClient.token("ANDREA", 1000, 5);
            System.setProperty(HighScoreClient.SECRET_PROPERTY, "otra-clave");
            assertNotEquals(uno, HighScoreClient.token("ANDREA", 1000, 5));
        }
    }
}
