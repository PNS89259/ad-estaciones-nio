package estaciones;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.stream.Stream;

/** Busca dentro de la zona los CSV que contienen datos de estaciones. */
public final class BuscadorCsv {

    private BuscadorCsv() { }

    /**
     * Lee solo la primera línea de un fichero.
     * @param fichero fichero de texto en UTF-8
     * @return la primera línea, o una cadena vacía si el fichero está vacío
     * @throws IOException si no se puede leer
     */
    public static String leerCabecera(Path fichero) throws IOException {
        try (BufferedReader lector = Files.newBufferedReader(fichero)) {
            String primera = lector.readLine();
            return primera == null ? "" : primera;
        }
    }

    /**
     * Todos los CSV que cuelgan de una carpeta de la zona, a cualquier profundidad, ordenados.
     * @param carpeta carpeta relativa a la zona
     * @return las rutas absolutas de los CSV
     * @throws IOException si la carpeta no se puede recorrer
     */
    public static List<Path> buscarCsv(Path carpeta) throws IOException {
        try (Stream<Path> todo = Files.walk(Zona.dentro(carpeta))) {
            return todo.filter(Filtros.esCsv()).sorted().toList();
        }
    }

    /**
     * Dice si un CSV es de estaciones: su cabecera es exactamente la de los registros.
     * @param fichero fichero CSV
     * @return true si es de estaciones
     * @throws UncheckedIOException si no se puede leer (para poder usarlo dentro de un filter)
     */
    public static boolean esDeEstaciones(Path fichero) {
        try {
            return RegistroMeteorologico.CABECERA.equals(leerCabecera(fichero));
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    /**
     * Los CSV de estaciones de una carpeta de la zona.
     * @param carpeta carpeta relativa a la zona
     * @return las rutas de los CSV cuya cabecera es la de estaciones
     * @throws IOException si la carpeta no se puede recorrer
     */
    public static List<Path> buscarCsvEstaciones(Path carpeta) throws IOException {
        return buscarCsv(carpeta).stream()
                .filter(fichero -> esDeEstaciones(fichero))
                .toList();
    }

}