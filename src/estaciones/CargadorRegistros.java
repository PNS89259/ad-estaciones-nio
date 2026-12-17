package estaciones;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Vuelca los CSV de estaciones a una lista de registros. */
public final class CargadorRegistros {

    private CargadorRegistros() { }

    /**
     * Carga los registros de un CSV de estaciones, saltando la cabecera y las líneas en blanco.
     * @param fichero CSV de estaciones
     * @return la lista de registros del fichero
     * @throws IOException si no se puede leer
     */
    public static List<RegistroMeteorologico> cargar(Path fichero) throws IOException {
        try (Stream<String> lineas = Files.lines(fichero)) {
            return lineas.skip(1)
                    .filter(linea -> !linea.isBlank())
                    .map(RegistroMeteorologico::desdeCsv)
                    .toList();
        }
    }

    /** Como {@link #cargar}, pero con la IOException envuelta, para poder usarlo dentro de una lambda. */
    private static List<RegistroMeteorologico> cargarSinComprobar(Path fichero) {
        try {
            return cargar(fichero);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    /**
     * Carga y junta en una sola lista los registros de varios ficheros.
     * @param ficheros CSV de estaciones
     * @return todos los registros, fichero tras fichero
     * @throws java.io.UncheckedIOException si algún fichero no se puede leer
     */
    public static List<RegistroMeteorologico> cargarTodos(List<Path> ficheros) {
        return ficheros.stream()
                .flatMap(fichero -> cargarSinComprobar(fichero).stream())
                .toList();
    }

}