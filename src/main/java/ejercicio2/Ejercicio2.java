package ejercicio2;

import java.util.List;

public final class Ejercicio2 {
    private Ejercicio2() {
    }

    public interface Conexion {
        String probarConsulta();
    }

    public abstract static class CreadorConexion {
        protected abstract Conexion crearConexion();

        public final String ejecutarConsultaDePrueba() {
            return crearConexion().probarConsulta();
        }
    }

    private static final class ConexionSQLite implements Conexion {
        @Override
        public String probarConsulta() {
            return "SQLite: consulta de prueba ejecutada correctamente.";
        }
    }

    private static final class ConexionPostgreSQL implements Conexion {
        @Override
        public String probarConsulta() {
            return "PostgreSQL: consulta de prueba ejecutada correctamente.";
        }
    }

    public static final class CreadorSQLite extends CreadorConexion {
        @Override
        protected Conexion crearConexion() {
            return new ConexionSQLite();
        }
    }

    public static final class CreadorPostgreSQL extends CreadorConexion {
        @Override
        protected Conexion crearConexion() {
            return new ConexionPostgreSQL();
        }
    }

    public static List<String> ejecutar() {
        return List.of(
                new CreadorSQLite().ejecutarConsultaDePrueba(),
                new CreadorPostgreSQL().ejecutarConsultaDePrueba());
    }
}
