package org.example;

import java.io.*;
import java.util.Scanner;
import java.util.regex.*;

public class ProcesadorResultadosLab {

    private static final String REGEX_INICIO_TRAMA = "SEND on COM2:.*?\\|\\d+\\|(\\d{10})\\|"; // Inicio de la trama con código de paciente
    private static final String REGEX_FIN_TRAMA = "0R\\|12\\|\\^\\^\\^URO\\|[\\d.]+\\|E\\.U\\.\\/dL\\|\\|N\\|\\|F\\|\\| <0D-CR> <17-ETB> EA <0D-CR> <0A-LF>\n"; // Marca el final de la trama
    private static final String REGEX_RESULTADO = "R\\|(\\d+)\\|(.*?)\\|([^|]*)\\|([^|]*)\\|([^|]*)\\|([^|]*)\\|([^|]*)\\|.*?\\|";

    public static void main(String[] args) {
        System.out.println("Ingresa el nombre del archivo\nEste debe estar en 'temporal/InterUA800' y no tener espacios:");
        Scanner aux = new Scanner(System.in);
        String Archivo = aux.next();
        String rutaArchivo = "C:/temporal/InterUA800/"+Archivo; // Cambia la ruta del archivo
        procesarArchivo(rutaArchivo);
    }

    public static void procesarArchivo(String rutaArchivo) {
        File archivoEntrada = new File(rutaArchivo);
        String rutaSalida = "C:/temporal/InterUA800/resultados_procesados.txt"; // Guardar en la misma carpeta

        try (BufferedReader br = new BufferedReader(new FileReader(archivoEntrada));
             BufferedWriter bw = new BufferedWriter(new FileWriter(rutaSalida))) {

            String linea;
            String codigoPaciente = null;
            boolean enTramaPaciente = false; // Indica si estamos dentro de una trama válida
            Pattern patternInicioTrama = Pattern.compile(REGEX_INICIO_TRAMA);
            Pattern patternFinTrama = Pattern.compile(REGEX_FIN_TRAMA);
            Pattern patternResultado = Pattern.compile(REGEX_RESULTADO);

            while ((linea = br.readLine()) != null) {
                // Detectar equipo en la trama
                /*if (linea.contains("Atellica UAS 800") || linea.contains("CLINITEK Novus 10")) {
                    System.out.println("Equipo detectado en línea: " + linea);
                }*/
                // Detectar inicio de la trama de un paciente
                Matcher matcherInicio = patternInicioTrama.matcher(linea);
                if (matcherInicio.find()) {
                    codigoPaciente = matcherInicio.group(1); // Extrae el código del paciente
                    enTramaPaciente = true;
                    System.out.println("\n--- INICIO TRAMA PACIENTE: " + codigoPaciente + " ---");
                    bw.write("\n--- INICIO TRAMA PACIENTE: " + codigoPaciente + " ---\n");
                    continue; // Pasar a la siguiente línea
                }

                // Detectar fin de la trama de un paciente
                Matcher matcherFin = patternFinTrama.matcher(linea);
                if (matcherFin.find() && enTramaPaciente) {
                    enTramaPaciente = false;
                    System.out.println("--- FIN TRAMA PACIENTE: " + codigoPaciente + " ---\n");
                    bw.write("--- FIN TRAMA PACIENTE: " + codigoPaciente + " ---\n");
                    codigoPaciente = null; // Reiniciar para el próximo paciente
                    continue; // Pasar a la siguiente línea
                }

                // Si estamos dentro de una trama de paciente, procesar resultados
                if (enTramaPaciente) {
                    Matcher matcherResultado = patternResultado.matcher(linea);
                    while (matcherResultado.find()) {
                        String numero = matcherResultado.group(1);
                        String codigoExamen = matcherResultado.group(2);
                        String valorResultado = matcherResultado.group(3);
                        String unidad = matcherResultado.group(4);
                        String estado = matcherResultado.group(6);

                        // Formato para guardar en el archivo
                        String resultado = String.format("Código Paciente: %s | Número: %s | Código Examen: %s | Valor: %s | Unidad: %s | Estado: %s",
                                (codigoPaciente != null ? codigoPaciente : "Desconocido"), numero, codigoExamen, valorResultado, unidad, estado);

                        System.out.println(resultado); // Mostrar en consola
                        bw.write(resultado); // Guardar en archivo
                        bw.newLine();
                    }
                }
            }

            System.out.println("\nResultados guardados en: " + rutaSalida);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
