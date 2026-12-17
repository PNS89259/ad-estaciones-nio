package estaciones;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Cálculos sobre la lista de registros, todos con streams. */
public final class Estadisticas {

    private Estadisticas() { }

    /** Media, máxima, mínima y número de registros de temperatura de cada estación. */
    public static Map<String, DoubleSummaryStatistics> temperaturasPorEstacion(List<RegistroMeteorologico> registros) {
        return registros.stream()
                .collect(Collectors.groupingBy(RegistroMeteorologico::idEstacion, TreeMap::new,
                        Collectors.summarizingDouble(RegistroMeteorologico::temperatura)));
    }

    /** El registro con la temperatura más alta, o vacío si la lista está vacía. */
    public static Optional<RegistroMeteorologico> masCaluroso(List<RegistroMeteorologico> registros) {
        return registros.stream()
                .max(Comparator.comparingDouble(RegistroMeteorologico::temperatura));
    }

    /** Temperatura media de una localidad en un mes y año, o vacío si no hay registros. */
    public static OptionalDouble mediaMensual(List<RegistroMeteorologico> registros,
                                              String localidad, int mes, int anio) {
        return registros.stream()
                .filter(registro -> registro.localidad().equals(localidad))
                .filter(registro -> registro.mes() == mes && registro.anio() == anio)
                .mapToDouble(RegistroMeteorologico::temperatura)
                .average();
    }

    /** Número de registros de cada estación. */
    public static Map<String, Long> registrosPorEstacion(List<RegistroMeteorologico> registros) {
        return registros.stream()
                .collect(Collectors.groupingBy(RegistroMeteorologico::idEstacion, TreeMap::new,
                        Collectors.counting()));
    }

    /** Fecha y hora de un registro como texto, para mostrarlo: «2025-07-22 16:00». */
    public static String cuando(RegistroMeteorologico registro) {
        return registro.fecha() + " " + registro.hora() + ":00";
    }

}