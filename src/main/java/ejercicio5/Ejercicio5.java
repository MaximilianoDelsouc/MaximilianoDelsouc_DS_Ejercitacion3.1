package ejercicio5;

import java.util.List;

public final class Ejercicio5 {
    private Ejercicio5() {
    }

    public record Personaje(String clase, int vida, int ataque, int defensa, String arma) {
        public String descripcion() {
            return clase + " (vida=" + vida + ", ataque=" + ataque + ", defensa="
                    + defensa + ", arma=" + arma + ")";
        }
    }

    public abstract static class CreadorPersonaje {
        protected abstract Personaje crearPersonaje();

        public final Personaje crear() {
            return crearPersonaje();
        }
    }

    public static final class CreadorGuerrero extends CreadorPersonaje {
        @Override
        protected Personaje crearPersonaje() {
            return new Personaje("Guerrero", 150, 25, 20, "Espada");
        }
    }

    public static final class CreadorMago extends CreadorPersonaje {
        @Override
        protected Personaje crearPersonaje() {
            return new Personaje("Mago", 80, 40, 8, "Bastón");
        }
    }

    public static final class CreadorArquero extends CreadorPersonaje {
        @Override
        protected Personaje crearPersonaje() {
            return new Personaje("Arquero", 100, 30, 12, "Arco");
        }
    }

    public static List<String> ejecutar() {
        return List.of(
                new CreadorGuerrero().crear().descripcion(),
                new CreadorMago().crear().descripcion(),
                new CreadorArquero().crear().descripcion());
    }
}
