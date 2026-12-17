package estaciones;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.function.Predicate;

/** Filtros de ficheros como predicados combinables con and, or y negate. */
public final class Filtros {

    private Filtros() { }

    /** Acepta los ficheros con alguna de las extensiones, sin distinguir mayúsculas. */
    public static Predicate<Path> conExtension(String... extensiones) {
        return ruta -> {
            String nombre = ruta.getFileName().toString().toLowerCase();
            return Arrays.stream(extensiones)
                    .map(extension -> extension.startsWith(".") ? extension : "." + extension)
                    .anyMatch(extension -> nombre.endsWith(extension.toLowerCase()));
        };
    }

    /** Ficheros CSV: el único filtro que usa el proyecto. */
    public static Predicate<Path> esCsv() {
        return esFichero().and(conExtension("csv"));
    }

    public static Predicate<Path> esImagen() {
        return esFichero().and(conExtension("jpg", "jpeg", "png", "gif", "bmp", "tiff", "webp"));
    }

    public static Predicate<Path> esVideo() {
        return esFichero().and(conExtension("mp4", "avi", "mkv", "mov", "webm"));
    }

    public static Predicate<Path> esFichero() {
        return ruta -> Files.isRegularFile(ruta);
    }

    public static Predicate<Path> esDirectorio() {
        return ruta -> Files.isDirectory(ruta);
    }

    /** Ficheros de al menos {@code bytes} bytes. */
    public static Predicate<Path> tamanoMinimo(long bytes) {
        return esFichero().and(ruta -> tamano(ruta) >= bytes);
    }

    /** Modificados dentro del periodo indicado, contado hacia atrás desde ahora. */
    public static Predicate<Path> modificadoEnLasUltimas(Duration periodo) {
        Instant limite = Instant.now().minus(periodo);
        return ruta -> ultimaModificacion(ruta).isAfter(limite);
    }

    private static long tamano(Path ruta) {
        try {
            return Files.size(ruta);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static Instant ultimaModificacion(Path ruta) {
        try {
            return Files.getLastModifiedTime(ruta).toInstant();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }
}