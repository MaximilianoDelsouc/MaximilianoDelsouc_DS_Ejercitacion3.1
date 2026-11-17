package ejercicio6;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public final class Ejercicio6 {
    private static final AtomicLong NUMERO_COMPROBANTE = new AtomicLong(1000);

    private Ejercicio6() {
    }

    public record Comprobante(String medio, BigDecimal importeOriginal,
            BigDecimal recargo, BigDecimal total, long numero) {
        public String descripcion() {
            return "Comprobante #" + numero + " - " + medio + ": total "
                    + total.toPlainString() + " (recargo "
                    + recargo.toPlainString() + ").";
        }
    }

    public interface PasarelaPago {
        Comprobante cobrar(BigDecimal importe);
    }

    public abstract static class CreadorPago {
        private final BigDecimal minimo;

        protected CreadorPago(BigDecimal minimo) {
            this.minimo = minimo;
        }

        protected abstract PasarelaPago crearPasarela();

        public final Comprobante procesar(BigDecimal importe) {
            if (importe == null || importe.signum() <= 0) {
                throw new IllegalArgumentException("El importe debe ser positivo.");
            }
            if (importe.compareTo(minimo) < 0) {
                throw new IllegalArgumentException(
                        "El importe mí­nimo para esta pasarela es " + minimo.toPlainString());
            }
            return crearPasarela().cobrar(importe);
        }
    }

    private abstract static class PasarelaConRecargo implements PasarelaPago {
        private final String medio;
        private final BigDecimal porcentaje;

        private PasarelaConRecargo(String medio, String porcentaje) {
            this.medio = medio;
            this.porcentaje = new BigDecimal(porcentaje);
        }

        @Override
        public Comprobante cobrar(BigDecimal importe) {
            BigDecimal recargo = importe.multiply(porcentaje).setScale(2,
                    java.math.RoundingMode.HALF_UP);
            return new Comprobante(medio, importe, recargo, importe.add(recargo),
                    NUMERO_COMPROBANTE.incrementAndGet());
        }
    }

    private static final class PasarelaTarjeta extends PasarelaConRecargo {
        private PasarelaTarjeta() {
            super("Tarjeta de crédito", "0.03");
        }
    }

    private static final class PasarelaTransferencia extends PasarelaConRecargo {
        private PasarelaTransferencia() {
            super("Transferencia bancaria", "0.01");
        }
    }

    private static final class PasarelaMonedero extends PasarelaConRecargo {
        private PasarelaMonedero() {
            super("Monedero digital", "0.00");
        }
    }

    public static final class CreadorTarjeta extends CreadorPago {
        public CreadorTarjeta() {
            super(new BigDecimal("10.00"));
        }

        @Override
        protected PasarelaPago crearPasarela() {
            return new PasarelaTarjeta();
        }
    }

    public static final class CreadorTransferencia extends CreadorPago {
        public CreadorTransferencia() {
            super(new BigDecimal("1.00"));
        }

        @Override
        protected PasarelaPago crearPasarela() {
            return new PasarelaTransferencia();
        }
    }

    public static final class CreadorMonedero extends CreadorPago {
        public CreadorMonedero() {
            super(new BigDecimal("5.00"));
        }

        @Override
        protected PasarelaPago crearPasarela() {
            return new PasarelaMonedero();
        }
    }

    public static List<String> ejecutar() {
        BigDecimal importe = new BigDecimal("100.00");
        return List.of(
                new CreadorTarjeta().procesar(importe).descripcion(),
                new CreadorTransferencia().procesar(importe).descripcion(),
                new CreadorMonedero().procesar(importe).descripcion());
    }
}
