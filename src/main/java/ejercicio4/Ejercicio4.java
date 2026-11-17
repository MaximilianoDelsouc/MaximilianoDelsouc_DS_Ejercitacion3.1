package ejercicio4;

import java.math.BigDecimal;
import java.util.List;

public final class Ejercicio4 {
    private Ejercicio4() {
    }

    public record Fila(String concepto, BigDecimal importe) {
        public Fila {
            if (concepto == null || concepto.isBlank() || importe == null) {
                throw new IllegalArgumentException("Cada fila requiere concepto e importe.");
            }
        }
    }

    public record Reporte(String titulo, List<Fila> filas) {
        public Reporte {
            if (titulo == null || titulo.isBlank() || filas == null || filas.isEmpty()) {
                throw new IllegalArgumentException("El reporte requiere tí­tulo y datos.");
            }
            filas = List.copyOf(filas);
        }
    }

    public interface Exportador {
        String exportar(Reporte reporte);
    }

    public abstract static class CreadorReporte {
        protected abstract Exportador crearExportador();

        public final String generar(Reporte reporte) {
            validar(reporte);
            return crearExportador().exportar(reporte);
        }

        private void validar(Reporte reporte) {
            if (reporte == null) {
                throw new IllegalArgumentException("El reporte no puede ser nulo.");
            }
            for (Fila fila : reporte.filas()) {
                if (fila.importe().signum() < 0) {
                    throw new IllegalArgumentException(
                            "No se admiten importes negativos: " + fila.concepto());
                }
            }
        }
    }

    private static final class ExportadorPDF implements Exportador {
        @Override
        public String exportar(Reporte reporte) {
            return "PDF simulado - " + reporte.titulo() + " - "
                    + reporte.filas().size() + " filas.";
        }
    }

    private static final class ExportadorCSV implements Exportador {
        @Override
        public String exportar(Reporte reporte) {
            StringBuilder csv = new StringBuilder("Concepto,Importe\n");
            for (Fila fila : reporte.filas()) {
                csv.append('"').append(fila.concepto().replace("\"", "\"\""))
                        .append("\",").append(fila.importe().toPlainString()).append('\n');
            }
            return "CSV:\n" + csv.toString().stripTrailing();
        }
    }

    public static final class CreadorPDF extends CreadorReporte {
        @Override
        protected Exportador crearExportador() {
            return new ExportadorPDF();
        }
    }

    public static final class CreadorCSV extends CreadorReporte {
        @Override
        protected Exportador crearExportador() {
            return new ExportadorCSV();
        }
    }

    public static List<String> ejecutar() {
        Reporte reporte = new Reporte("Resumen mensual",
                List.of(new Fila("Ventas", new BigDecimal("12500.50")),
                        new Fila("Gastos", new BigDecimal("3200.00"))));
        return List.of(
                new CreadorPDF().generar(reporte),
                new CreadorCSV().generar(reporte));
    }
}
