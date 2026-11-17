package ejercicio7;

import java.util.List;

public final class Ejercicio7 {
    private Ejercicio7() {
    }

    public interface Boton {
        String renderizar();

        String pulsar();
    }

    public interface CampoTexto {
        String renderizar();

        String escribir(String texto);
    }

    public abstract static class CreadorInterfaz {
        protected abstract Boton crearBoton();

        protected abstract CampoTexto crearCampoTexto();

        public final List<String> construirPantalla(String texto) {
            return List.of(
                    crearBoton().renderizar(),
                    crearBoton().pulsar(),
                    crearCampoTexto().renderizar(),
                    crearCampoTexto().escribir(texto));
        }
    }

    private static final class BotonEscritorio implements Boton {
        @Override
        public String renderizar() {
            return "Botón de escritorio [tema oscuro].";
        }

        @Override
        public String pulsar() {
            return "Botón de escritorio pulsado.";
        }
    }

    private static final class CampoEscritorio implements CampoTexto {
        @Override
        public String renderizar() {
            return "Campo de texto de escritorio [tema oscuro].";
        }

        @Override
        public String escribir(String texto) {
            return "Escritura en campo de escritorio: " + texto;
        }
    }

    private static final class BotonMovil implements Boton {
        @Override
        public String renderizar() {
            return "Botón móvil [estilo minimalista].";
        }

        @Override
        public String pulsar() {
            return "Botón móvil pulsado.";
        }
    }

    private static final class CampoMovil implements CampoTexto {
        @Override
        public String renderizar() {
            return "Campo de texto móvil [estilo minimalista].";
        }

        @Override
        public String escribir(String texto) {
            return "Escritura en campo móvil: " + texto;
        }
    }

    public static final class CreadorEscritorio extends CreadorInterfaz {
        @Override
        protected Boton crearBoton() {
            return new BotonEscritorio();
        }

        @Override
        protected CampoTexto crearCampoTexto() {
            return new CampoEscritorio();
        }
    }

    public static final class CreadorMovil extends CreadorInterfaz {
        @Override
        protected Boton crearBoton() {
            return new BotonMovil();
        }

        @Override
        protected CampoTexto crearCampoTexto() {
            return new CampoMovil();
        }
    }

    public static List<String> ejecutar() {
        List<String> pantallaEscritorio =
                new CreadorEscritorio().construirPantalla("Hola");
        List<String> pantallaMovil = new CreadorMovil().construirPantalla("Hola");
        java.util.ArrayList<String> resultado = new java.util.ArrayList<>(pantallaEscritorio);
        resultado.addAll(pantallaMovil);
        return List.copyOf(resultado);
    }
}
