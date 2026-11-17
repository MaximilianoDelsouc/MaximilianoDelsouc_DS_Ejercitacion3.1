package ejercicio10;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;
import java.util.List;

public final class Ejercicio10 {
    private Ejercicio10() {
    }

    public record SolicitudFiscal(String pais, String emisor, String identificadorFiscal,
            String autorizacion, String moneda, long importeCentavos) {
    }

    public record ComprobanteFiscal(String pais, String autorizacion, String xml, String firma) {
        public String resumen() {
            return pais + " - autorizaci�n " + autorizacion
                    + " - firma Ed25519: " + firma.substring(0, 16) + "...";
        }
    }

    public abstract static class CreadorFiscal {
        private final java.security.PrivateKey clavePrivada;

        protected CreadorFiscal(java.security.PrivateKey clavePrivada) {
            if (clavePrivada == null) {
                throw new IllegalArgumentException("La clave privada es obligatoria.");
            }
            this.clavePrivada = clavePrivada;
        }

        protected abstract void validarJurisdiccion(SolicitudFiscal solicitud);

        protected abstract String pais();

        public final ComprobanteFiscal emitir(SolicitudFiscal solicitud) {
            validarDatosComunes(solicitud);
            validarJurisdiccion(solicitud);
            String xml = crearXml(solicitud);
            return new ComprobanteFiscal(pais(), solicitud.autorizacion(), xml, firmar(xml));
        }

        private void validarDatosComunes(SolicitudFiscal solicitud) {
            if (solicitud == null || solicitud.emisor() == null || solicitud.emisor().isBlank()
                    || solicitud.identificadorFiscal() == null
                    || solicitud.identificadorFiscal().isBlank()
                    || solicitud.autorizacion() == null || solicitud.autorizacion().isBlank()
                    || solicitud.moneda() == null || solicitud.moneda().isBlank()
                    || solicitud.importeCentavos() <= 0) {
                throw new IllegalArgumentException(
                        "Faltan datos fiscales obligatorios o el importe no es v�lido.");
            }
        }

        private String crearXml(SolicitudFiscal solicitud) {
            return "<comprobante pais=\"" + escapar(pais()) + "\">"
                    + "<emisor>" + escapar(solicitud.emisor()) + "</emisor>"
                    + "<identificadorFiscal>" + escapar(solicitud.identificadorFiscal())
                    + "</identificadorFiscal>"
                    + "<autorizacion>" + escapar(solicitud.autorizacion()) + "</autorizacion>"
                    + "<moneda>" + escapar(solicitud.moneda()) + "</moneda>"
                    + "<importeCentavos>" + solicitud.importeCentavos() + "</importeCentavos>"
                    + "</comprobante>";
        }

        private String firmar(String contenido) {
            try {
                Signature firma = Signature.getInstance("Ed25519");
                firma.initSign(clavePrivada);
                firma.update(contenido.getBytes(StandardCharsets.UTF_8));
                return Base64.getEncoder().encodeToString(firma.sign());
            } catch (java.security.GeneralSecurityException e) {
                throw new IllegalStateException("No se pudo firmar el comprobante fiscal.", e);
            }
        }

        private static String escapar(String valor) {
            return valor.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;").replace("\"", "&quot;")
                    .replace("'", "&apos;");
        }
    }

    public static final class CreadorArgentina extends CreadorFiscal {
        public CreadorArgentina(java.security.PrivateKey clavePrivada) {
            super(clavePrivada);
        }

        @Override
        protected void validarJurisdiccion(SolicitudFiscal solicitud) {
            if (!"Argentina".equalsIgnoreCase(solicitud.pais())
                    || !solicitud.identificadorFiscal().matches("\\d{11}")
                    || !solicitud.autorizacion().matches("\\d{14}")
                    || !"ARS".equalsIgnoreCase(solicitud.moneda())) {
                throw new IllegalArgumentException(
                        "Para Argentina se requieren CUIT de 11 dígitos, autorización de 14 dígitos y ARS.");
            }
        }

        @Override
        protected String pais() {
            return "Argentina";
        }
    }

    public static final class CreadorChile extends CreadorFiscal {
        public CreadorChile(java.security.PrivateKey clavePrivada) {
            super(clavePrivada);
        }

        @Override
        protected void validarJurisdiccion(SolicitudFiscal solicitud) {
            if (!"Chile".equalsIgnoreCase(solicitud.pais())
                    || !solicitud.identificadorFiscal().matches("\\d{7,8}-[0-9Kk]")
                    || !solicitud.autorizacion().matches("\\d{1,10}")
                    || !"CLP".equalsIgnoreCase(solicitud.moneda())) {
                throw new IllegalArgumentException(
                        "Para Chile se requieren RUT con dígito verificador, folio numérico y CLP.");
            }
        }

        @Override
        protected String pais() {
            return "Chile";
        }
    }

    public static List<String> ejecutar() throws java.security.GeneralSecurityException {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("Ed25519");
        KeyPair claves = generador.generateKeyPair();

        CreadorFiscal argentina = new CreadorArgentina(claves.getPrivate());
        CreadorFiscal chile = new CreadorChile(claves.getPrivate());
        ComprobanteFiscal facturaArgentina = argentina.emitir(new SolicitudFiscal(
                "Argentina", "Comercial Ejemplo", "20123456786",
                "12345678901234", "ARS", 259990));
        ComprobanteFiscal facturaChile = chile.emitir(new SolicitudFiscal(
                "Chile", "Comercial Ejemplo", "12345678-5",
                "456789", "CLP", 259990));

        return List.of(
                facturaArgentina.resumen(),
                facturaChile.resumen(),
                "XML firmado (ejemplo educativo): " + facturaArgentina.xml());
    }
}
