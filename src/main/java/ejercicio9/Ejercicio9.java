package ejercicio9;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class Ejercicio9 {
    private Ejercicio9() {
    }

    public record Configuracion(String endpoint, String usuario, String credencial) {
        public Configuracion {
            if (endpoint == null || usuario == null || usuario.isBlank()
                    || credencial == null || credencial.isBlank()) {
                throw new IllegalArgumentException(
                        "Endpoint, usuario y credencial son obligatorios.");
            }
            URI uri;
            try {
                uri = URI.create(endpoint);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("El endpoint no es una URI válida.", e);
            }
            if (uri.getHost() == null) {
                throw new IllegalArgumentException("El endpoint debe incluir un host.");
            }
        }
    }

    public enum Estado {
        CONECTADO,
        DESCONECTADO
    }

    public static final class Conector {
        private final String protocolo;
        private final Configuracion configuracion;
        private volatile Estado estado = Estado.DESCONECTADO;

        private Conector(String protocolo, Configuracion configuracion) {
            this.protocolo = protocolo;
            this.configuracion = configuracion;
        }

        public synchronized void conectar() {
            estado = Estado.CONECTADO;
        }

        public synchronized void reconectar() {
            estado = Estado.DESCONECTADO;
            conectar();
        }

        public String estadoInicial() {
            return protocolo + " conectado a " + configuracion.endpoint()
                    + " (estado=" + estado + ").";
        }
    }

    public interface CreadorConector {
        Conector crear(Configuracion configuracion);
    }

    private static final class CreadorProtocolo implements CreadorConector {
        private final String protocolo;
        private final String esquemaSeguro;

        private CreadorProtocolo(String protocolo, String esquemaSeguro) {
            this.protocolo = protocolo;
            this.esquemaSeguro = esquemaSeguro;
        }

        @Override
        public Conector crear(Configuracion configuracion) {
            if (configuracion == null) {
                throw new IllegalArgumentException("La configuración es obligatoria.");
            }
            URI endpoint = URI.create(configuracion.endpoint());
            if (!esquemaSeguro.equalsIgnoreCase(endpoint.getScheme())) {
                throw new IllegalArgumentException(
                        protocolo + " requiere el esquema seguro " + esquemaSeguro + ".");
            }
            Conector conector = new Conector(protocolo, configuracion);
            conector.conectar();
            return conector;
        }
    }

    public static final class RegistroCreadores {
        private final Map<String, CreadorConector> creadores = new ConcurrentHashMap<>();
        private final Map<String, LongAdder> metricas = new ConcurrentHashMap<>();

        public void registrar(String protocolo, CreadorConector creador) {
            if (protocolo == null || protocolo.isBlank() || creador == null) {
                throw new IllegalArgumentException("Protocolo y creador son obligatorios.");
            }
            creadores.put(protocolo.toUpperCase(java.util.Locale.ROOT), creador);
        }

        public Conector crear(String protocolo, Configuracion configuracion) {
            if (protocolo == null || protocolo.isBlank()) {
                throw new IllegalArgumentException("El protocolo es obligatorio.");
            }
            String clave = protocolo.toUpperCase(java.util.Locale.ROOT);
            CreadorConector creador = creadores.get(clave);
            if (creador == null) {
                throw new IllegalArgumentException("Protocolo no registrado: " + protocolo);
            }
            try {
                Conector conector = creador.crear(configuracion);
                metricas.computeIfAbsent(clave, key -> new LongAdder()).increment();
                return conector;
            } catch (RuntimeException e) {
                throw new IllegalStateException(
                        "No se pudo inicializar el conector " + clave + ".", e);
            }
        }

        public long conexionesCreadas(String protocolo) {
            LongAdder total = metricas.get(protocolo.toUpperCase(java.util.Locale.ROOT));
            return total == null ? 0 : total.sum();
        }
    }

    public static List<String> ejecutar() {
        RegistroCreadores registro = new RegistroCreadores();
        registro.registrar("MQTT", new CreadorProtocolo("MQTT", "mqtts"));
        registro.registrar("HTTP", new CreadorProtocolo("HTTP", "https"));
        registro.registrar("CoAP", new CreadorProtocolo("CoAP", "coaps"));

        Conector mqtt = registro.crear("MQTT",
                new Configuracion("mqtts://iot.ejemplo.com:8883", "sensor-1", "credencial-demo"));
        Conector http = registro.crear("HTTP",
                new Configuracion("https://iot.ejemplo.com/telemetria", "sensor-2", "credencial-demo"));
        Conector coap = registro.crear("CoAP",
                new Configuracion("coaps://iot.ejemplo.com:5684", "sensor-3", "credencial-demo"));
        mqtt.reconectar();
        return List.of(
                mqtt.estadoInicial(),
                http.estadoInicial(),
                coap.estadoInicial(),
                "Conectores MQTT inicializados: " + registro.conexionesCreadas("MQTT"));
    }
}
