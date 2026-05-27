package org.example;

import java.io.*;
import java.util.*;

public class BusquedaResultadosPaciente {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ingrese los códigos de los pacientes separados por comas: ");
        String input = scanner.nextLine();

        // Limpiar espacios y dividir códigos
        String[] codigosPacientes = Arrays.stream(input.split(","))
                .map(String::trim)
                .toArray(String[]::new);

        String directorioPacientes = "C:/temporal/InterUA800/sql_pacientes/";
        String archivoSalida = "C:/temporal/InterUA800/ResultadoFinal/resultados_busqueda.sql";

        guardarResultadosEnArchivo(directorioPacientes, codigosPacientes, archivoSalida);
        System.out.println("\nLos resultados se han guardado en: " + archivoSalida);
        scanner.close();
    }

    public static void guardarResultadosEnArchivo(String directorioPacientes, String[] codigosPacientes, String archivoSalida) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoSalida))) {
            for (String codigoPaciente : codigosPacientes) {
                String rutaArchivo = directorioPacientes + codigoPaciente + ".sql";
                File archivo = new File(rutaArchivo);

                if (archivo.exists()) {
                    bw.write("\n-- Resultados para el paciente: " + codigoPaciente + "\n");
                    copiarContenidoArchivo(archivo, bw);
                } else {
                    bw.write("\n-- No se encontró archivo para el paciente: " + codigoPaciente + "\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void copiarContenidoArchivo(File archivo, BufferedWriter bw) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                bw.write(linea);
                bw.newLine();
            }
        }
    }
}
