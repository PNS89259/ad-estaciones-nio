package estaciones;

import java.nio.file.Path;

/** Zona de pruebas: el programa solo puede trabajar dentro de la carpeta {@code datos/}. */
public final class Zona {

    /** Raíz de la zona, absoluta y normalizada. */
    public static final Path RAIZ = Path.of("datos").toAbsolutePath().normalize();

    private Zona() { }

    /**
     * Comprueba que una ruta queda dentro de la zona de pruebas.
     * @param ruta ruta relativa (a la raíz de la zona) o absoluta
     * @return la ruta absoluta y normalizada
     * @throws IllegalArgumentException si la ruta sale de la zona (por ejemplo, con {@code ../})
     */
    public static Path dentro(Path ruta) {
        Path absoluta = RAIZ.resolve(ruta).toAbsolutePath().normalize();
        if (!absoluta.startsWith(RAIZ)) {
            throw new IllegalArgumentException("Ruta fuera de la zona de pruebas: " + ruta);
        }
        return absoluta;
    }

    /** @return la ruta relativa a la zona, para mostrarla al usuario */
    public static Path corta(Path ruta) {
        return RAIZ.relativize(ruta);
    }
}