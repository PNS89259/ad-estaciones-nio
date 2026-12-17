package estaciones;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/** Proyecto del tema 2: estaciones meteorológicas con NIO.2 y streams. Cada bloque prueba un paso. */
public class Principal {

    public static void main(String[] args) {
        // Paso 1: la zona de pruebas
        System.out.println("--- Paso 1 ---");
        System.out.println("Zona: " + Zona.RAIZ.getFileName());
        System.out.println("Dentro: " + Zona.corta(Zona.dentro(Path.of("otros/../estaciones"))));
        try {
            Zona.dentro(Path.of("..", "..", "secreto.txt"));
        } catch (IllegalArgumentException error) {
            System.out.println("Rechazada: " + error.getMessage());
        }

        try {
            // Paso 2: consultar los datos con Files
            System.out.println("\n--- Paso 2 ---");
            Path estaciones = Zona.dentro(Path.of("estaciones"));
            Path ovi2025 = estaciones.resolve("2025").resolve("EST-OVI-01_2025.csv");
            System.out.println("¿estaciones es una carpeta? " + Files.isDirectory(estaciones));
            System.out.println("¿Existe EST-OVI-01_2025.csv? " + Files.exists(ovi2025));
            System.out.println("Tamaño: " + Files.size(ovi2025) + " bytes");

            // Paso 3: leer solo la cabecera
            System.out.println("\n--- Paso 3 ---");
            System.out.println(BuscadorCsv.leerCabecera(ovi2025));
            System.out.println(BuscadorCsv.leerCabecera(Zona.dentro(Path.of("otros", "manzanas.csv"))));

            // Paso 4: buscar todos los CSV
            System.out.println("\n--- Paso 4 ---");
            List<Path> csv = BuscadorCsv.buscarCsv(Path.of(""));
            System.out.println("CSV encontrados: " + csv.size());
            csv.forEach(fichero -> System.out.println("  " + Zona.corta(fichero)));

            // Paso 5: los filtros
            System.out.println("\n--- Paso 5 ---");
            try (Stream<Path> todo = Files.walk(Zona.RAIZ)) {
                todo.filter(Filtros.esImagen().or(Filtros.esVideo()))
                        .sorted()
                        .forEach(fichero -> System.out.println("  " + Zona.corta(fichero)));
            }

            // Paso 6: una línea del CSV como record
            System.out.println("\n--- Paso 6 ---");
            RegistroMeteorologico registro = RegistroMeteorologico.desdeCsv(
                    "EST-OVI-01;Oviedo;2026-01-01;0;7.3;84;1016.2;8.4;211");
            System.out.println(registro);
            System.out.println(registro.localidad() + ", mes " + registro.mes() + ", " + registro.temperatura() + " °C");
            try {
                RegistroMeteorologico.desdeCsv("EST-OVI-01;Oviedo;2026-01-01;25;7.3;84;1016.2;8.4;211");
            } catch (IllegalArgumentException error) {
                System.out.println("Rechazado: " + error.getMessage());
            }

            // Paso 7: buscar los CSV de estaciones y cargarlos
            System.out.println("\n--- Paso 7 ---");
            List<Path> deEstaciones = BuscadorCsv.buscarCsvEstaciones(Path.of(""));
            System.out.println("CSV de estaciones: " + deEstaciones.size());
            List<RegistroMeteorologico> registros = CargadorRegistros.cargarTodos(deEstaciones);
            System.out.println("Registros cargados: " + registros.size());

            // Paso 8: los cálculos base
            System.out.println("\n--- Paso 8 ---");
            Map<String, DoubleSummaryStatistics> porEstacion = Estadisticas.temperaturasPorEstacion(registros);
            porEstacion.forEach((idEstacion, estadisticas) -> System.out.printf(Locale.ROOT,
                    "  %-11s media %5.2f  máx %5.1f  mín %5.1f%n", idEstacion,
                    estadisticas.getAverage(), estadisticas.getMax(), estadisticas.getMin()));
            Estadisticas.masCaluroso(registros).ifPresent(caluroso -> System.out.println(
                    "Más caluroso: " + caluroso.temperatura() + " °C en " + caluroso.localidad()
                            + ", " + Estadisticas.cuando(caluroso)));
            Estadisticas.mediaMensual(registros, "Gijón", 7, 2026).ifPresentOrElse(
                    media -> System.out.printf(Locale.ROOT, "Media de Gijón en julio de 2026: %.2f °C%n", media),
                    () -> System.out.println("Sin datos de Gijón en julio de 2026"));
            System.out.println("Registros por estación: " + Estadisticas.registrosPorEstacion(registros));

            // Paso 9: el informe
            System.out.println("\n--- Paso 9 ---");
            Path informe = Informe.escribirResumen(porEstacion, Path.of("informes", "resumen.csv"));
            System.out.println("Informe escrito en " + Zona.corta(informe));
            Files.readAllLines(informe).forEach(linea -> System.out.println("  " + linea));

        } catch (IOException error) {
            System.out.println("Error de E/S: " + error.getMessage());
        }
    }
}