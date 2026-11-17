package ejercicio8;

import java.util.List;

public final class Ejercicio8 {
    private Ejercicio8() {
    }

    public interface Compresor {
        String comprimir(String contenido);
    }

    public abstract static class CreadorCompresor {
        protected abstract Compresor crearCompresor();

        public final String comprimirArchivo(String contenido) {
            if (contenido == null) {
                throw new IllegalArgumentException("El contenido no puede ser nulo.");
            }
            return crearCompresor().comprimir(contenido);
        }
    }

    private static final class CompresorZIP implements Compresor {
        @Override
        public String comprimir(String contenido) {
            return "Archivo ZIP creado (compresión simulada, "
                    + contenido.length() + " caracteres).";
        }
    }

    private static final class CompresorTAR implements Compresor {
        @Override
        public String comprimir(String contenido) {
            return "Archivo TAR creado (empaquetado simulado, "
                    + contenido.length() + " caracteres).";
        }
    }

    private static final class CompresorGZ implements Compresor {
        @Override
        public String comprimir(String contenido) {
            return "Archivo GZ creado (compresión simulada, "
                    + contenido.length() + " caracteres).";
        }
    }

    public static final class CreadorZIP extends CreadorCompresor {
        @Override
        protected Compresor crearCompresor() {
            return new CompresorZIP();
        }
    }

    public static final class CreadorTAR extends CreadorCompresor {
        @Override
        protected Compresor crearCompresor() {
            return new CompresorTAR();
        }
    }

    public static final class CreadorGZ extends CreadorCompresor {
        @Override
        protected Compresor crearCompresor() {
            return new CompresorGZ();
        }
    }

    public static List<String> ejecutar() {
        String archivo = "Contenido de ejemplo para comprimir.";
        return List.of(
                new CreadorZIP().comprimirArchivo(archivo),
                new CreadorTAR().comprimirArchivo(archivo),
                new CreadorGZ().comprimirArchivo(archivo));
    }
}
