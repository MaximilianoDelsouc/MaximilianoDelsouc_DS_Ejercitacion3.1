import java.util.List;
import java.util.Scanner;

import ejercicio1.Ejercicio1;
import ejercicio2.Ejercicio2;
import ejercicio3.Ejercicio3;
import ejercicio4.Ejercicio4;
import ejercicio5.Ejercicio5;
import ejercicio6.Ejercicio6;
import ejercicio7.Ejercicio7;
import ejercicio8.Ejercicio8;
import ejercicio9.Ejercicio9;
import ejercicio10.Ejercicio10;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean continuar = true;
            while (continuar) {
                mostrarMenu();
                System.out.print("Seleccione una opción: ");
                String entrada = scanner.nextLine().trim();

                try {
                    int opcion = Integer.parseInt(entrada);
                    if (opcion == 0) {
                        continuar = false;
                    } else if (opcion >= 1 && opcion <= 10) {
                        ejecutarEjercicio(opcion);
                    } else {
                        System.out.println("Opción fuera de rango. Ingrese un número del 0 al 10.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Entrada inválida. Ingrese un número del 0 al 10.");
                }
            }
        }
        System.out.println("Programa finalizado.");
    }

    private static void mostrarMenu() {
        System.out.println("\n=== Menú ===");
        System.out.println("1. Generador de documentos");
        System.out.println("2. Conexiones a bases de datos");
        System.out.println("3. Notificaciones");
        System.out.println("4. Exportadores de reportes");
        System.out.println("5. Personajes de videojuego");
        System.out.println("6. Métodos de pago");
        System.out.println("7. Interfaz gráfica adaptativa");
        System.out.println("8. Compresores de archivos");
        System.out.println("9. Conectores IoT");
        System.out.println("10. Comprobantes fiscales");
        System.out.println("0. Salir");
    }

    private static void ejecutarEjercicio(int opcion) throws Exception {
        List<String> salida;
        switch (opcion) {
            case 1 -> salida = Ejercicio1.ejecutar();
            case 2 -> salida = Ejercicio2.ejecutar();
            case 3 -> salida = Ejercicio3.ejecutar();
            case 4 -> salida = Ejercicio4.ejecutar();
            case 5 -> salida = Ejercicio5.ejecutar();
            case 6 -> salida = Ejercicio6.ejecutar();
            case 7 -> salida = Ejercicio7.ejecutar();
            case 8 -> salida = Ejercicio8.ejecutar();
            case 9 -> salida = Ejercicio9.ejecutar();
            case 10 -> salida = Ejercicio10.ejecutar();
            default -> throw new IllegalArgumentException("Ejercicio desconocido: " + opcion);
        }
        System.out.println("");
        salida.forEach(System.out::println);
    }
}
