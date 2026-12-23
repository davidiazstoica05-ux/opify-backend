package com.salesianostriana.dam.opify.error;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprueba en el build, sin arrancar Spring, que messages.properties y el código van a la par.
 * Si alguien lanza una excepción con una clave que no existe, falla aquí y no le llega
 * al usuario un error 500 ni un "{validacion.algo}" sin traducir.
 *
 * Busca en src/main/java las claves escritas entre comillas:
 *  - "error.xxx"          (excepciones y GlobalExceptionHandler)
 *  - "{validacion.xxx}"   (message de las anotaciones de Bean Validation)
 */
class MensajesPropertiesTests {

    private static final Path CODIGO = Path.of("src/main/java");
    private static final Path MENSAJES = Path.of("src/main/resources/messages.properties");

    private static final Pattern CLAVE_ERROR = Pattern.compile("\"(error\\.[a-z0-9.\\-]+)\"");
    private static final Pattern CLAVE_VALIDACION = Pattern.compile("\"\\{(validacion\\.[a-z0-9.\\-]+)}\"");
    private static final Pattern ARGUMENTO = Pattern.compile("\\{\\d+}");

    private static Properties mensajes;
    private static Set<String> clavesEnCodigo;

    @BeforeAll
    static void cargar() throws IOException {
        mensajes = new Properties();
        try (Reader r = Files.newBufferedReader(MENSAJES, StandardCharsets.UTF_8)) {
            mensajes.load(r);
        }
        clavesEnCodigo = new TreeSet<>();
        try (Stream<Path> ficheros = Files.walk(CODIGO)) {
            for (Path f : ficheros.filter(p -> p.toString().endsWith(".java")).toList()) {
                String fuente = Files.readString(f, StandardCharsets.UTF_8);
                buscar(CLAVE_ERROR, fuente);
                buscar(CLAVE_VALIDACION, fuente);
            }
        }
    }

    private static void buscar(Pattern patron, String fuente) {
        Matcher m = patron.matcher(fuente);
        while (m.find()) {
            clavesEnCodigo.add(m.group(1));
        }
    }

    @Test
    void elCodigoUsaClaves() {
        // Si la búsqueda dejara de encontrar claves (p. ej. por cambiar de carpeta), los demás tests no valdrían
        assertThat(clavesEnCodigo).contains("error.entidad.no-encontrada", "validacion.obligatorio");
    }

    @Test
    void todasLasClavesDelCodigoEstanEnElProperties() {
        assertThat(clavesEnCodigo)
                .as("claves usadas en el código que faltan en messages.properties")
                .allMatch(mensajes::containsKey);
    }

    @Test
    void noSobranClavesEnElProperties() {
        assertThat(mensajes.stringPropertyNames())
                .as("claves de messages.properties que no usa nadie")
                .allMatch(clavesEnCodigo::contains);
    }

    @Test
    void noHayDosClavesConElMismoTexto() {
        Map<String, List<String>> porTexto = mensajes.stringPropertyNames().stream()
                .collect(Collectors.groupingBy(mensajes::getProperty));
        assertThat(porTexto.values())
                .as("textos repetidos: reutiliza una sola clave")
                .allMatch(claves -> claves.size() == 1);
    }

    /**
     * Las comillas simples dependen de si el mensaje lleva argumentos: con {0} pasa por
     * MessageFormat y una comilla se escribe doble (''); sin argumentos sale tal cual.
     */
    @Test
    void lasComillasSimplesEstanBienEscritas() {
        for (String clave : mensajes.stringPropertyNames()) {
            String texto = mensajes.getProperty(clave);
            if (ARGUMENTO.matcher(texto).find()) {
                assertThat(texto.replace("''", ""))
                        .as("%s lleva argumentos: las comillas simples van dobles ('')", clave)
                        .doesNotContain("'");
            } else {
                assertThat(texto)
                        .as("%s no lleva argumentos: las comillas simples van sencillas", clave)
                        .doesNotContain("''");
            }
        }
    }
}
