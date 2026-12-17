package estaciones;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Escribe el resumen por estación en un CSV dentro de la zona. */
public final class Informe {

    private Informe() { }

    /**
     * Escribe un CSV con una línea por estación: registros, media, máxima y mínima.
     * @param porEstacion estadísticas de temperatura de cada estación
     * @param destino ruta del informe, relativa a la zona
     * @return la ruta absoluta del informe escrito
     * @throws IOException si no se puede escribir
     */
    public static Path escribirResumen(Map<String, DoubleSummaryStatistics> porEstacion, Path destino)
            throws IOException {
        Path fichero = Zona.dentro(destino);
        Files.createDirectories(fichero.getParent());
        List<String> lineas = new ArrayList<>();
        lineas.add("idEstacion;registros;media;maxima;minima");
        porEstacion.forEach((idEstacion, estadisticas) -> lineas.add(String.format(Locale.ROOT,
                "%s;%d;%.2f;%.1f;%.1f", idEstacion, estadisticas.getCount(), estadisticas.getAverage(),
                estadisticas.getMax(), estadisticas.getMin())));
        Files.write(fichero, lineas);
        return fichero;
    }

}