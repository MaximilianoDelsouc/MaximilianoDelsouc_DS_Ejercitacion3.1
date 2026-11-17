package ejercicio3;

import java.util.List;

public final class Ejercicio3 {
    private Ejercicio3() {
    }

    public interface Notificacion {
        String enviar(String mensaje);
    }

    public abstract static class CreadorNotificacion {
        protected abstract Notificacion crearNotificacion();

        public final String notificar(String mensaje) {
            if (mensaje == null || mensaje.isBlank()) {
                throw new IllegalArgumentException("El mensaje no puede estar vacío.");
            }
            return crearNotificacion().enviar(mensaje);
        }
    }

    private static final class NotificacionCorreo implements Notificacion {
        @Override
        public String enviar(String mensaje) {
            return "Correo enviado: " + mensaje;
        }
    }

    private static final class NotificacionSMS implements Notificacion {
        @Override
        public String enviar(String mensaje) {
            return "SMS enviado: " + mensaje;
        }
    }

    public static final class CreadorCorreo extends CreadorNotificacion {
        @Override
        protected Notificacion crearNotificacion() {
            return new NotificacionCorreo();
        }
    }

    public static final class CreadorSMS extends CreadorNotificacion {
        @Override
        protected Notificacion crearNotificacion() {
            return new NotificacionSMS();
        }
    }

    public static List<String> ejecutar() {
        String mensaje = "Su pedido fue despachado.";
        return List.of(
                new CreadorCorreo().notificar(mensaje),
                new CreadorSMS().notificar(mensaje));
    }
}
