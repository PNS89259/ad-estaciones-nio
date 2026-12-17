package estaciones;

import java.time.LocalDate;

/** Una medición horaria de una estación. Se corresponde con una línea de los CSV de estaciones. */
public record RegistroMeteorologico(String idEstacion, String localidad, LocalDate fecha, int hora,
                                    double temperatura, double humedad, double presion, double velocidadViento, int direccionViento) {

    /** Primera línea de todos los CSV de estaciones. */
    public static final String CABECERA =
            "idEstacion;localidad;fecha;hora;temperatura;humedad;presion;velocidadViento;direccionViento";

    public RegistroMeteorologico {
        if (hora < 0 || hora > 23) {
            throw new IllegalArgumentException("Hora fuera de rango: " + hora);
        }
        if (humedad < 0 || humedad > 100) {
            throw new IllegalArgumentException("Humedad fuera de rango: " + humedad);
        }
    }

    /** Construye un registro a partir de una línea del CSV (sin la cabecera). */
    public static RegistroMeteorologico desdeCsv(String linea) {
        String[] campos = linea.split(";", -1);
        return new RegistroMeteorologico(campos[0], campos[1], LocalDate.parse(campos[2]),
                Integer.parseInt(campos[3]), Double.parseDouble(campos[4]), Double.parseDouble(campos[5]),
                Double.parseDouble(campos[6]), Double.parseDouble(campos[7]), Integer.parseInt(campos[8]));
    }

    /** @return el mes de la fecha, de 1 a 12 */
    public int mes() {
        return fecha.getMonthValue();
    }

    /** @return el año de la fecha */
    public int anio() {
        return fecha.getYear();
    }

}