package ejercicio1;

import java.util.List;

public final class Ejercicio1 {
    private Ejercicio1() {
    }

    public interface Documento {
        String renderizar();
    }

    public abstract static class CreadorDocumento {
        protected abstract Documento crearDocumento();

        public final String abrirDocumento() {
            return crearDocumento().renderizar();
        }
    }

    private static final class DocumentoTexto implements Documento {
        @Override
        public String renderizar() {
            return "Documento de texto plano abierto.";
        }
    }

    private static final class DocumentoEnriquecido implements Documento {
        @Override
        public String renderizar() {
            return "Documento enriquecido abierto (formato con estilos).";
        }
    }

    public static final class CreadorTexto extends CreadorDocumento {
        @Override
        protected Documento crearDocumento() {
            return new DocumentoTexto();
        }
    }

    public static final class CreadorEnriquecido extends CreadorDocumento {
        @Override
        protected Documento crearDocumento() {
            return new DocumentoEnriquecido();
        }
    }

    public static List<String> ejecutar() {
        CreadorDocumento texto = new CreadorTexto();
        CreadorDocumento enriquecido = new CreadorEnriquecido();
        return List.of(texto.abrirDocumento(), enriquecido.abrirDocumento());
    }
}
