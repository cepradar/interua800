package org.example;

public class Main {
    public static void main(String[] args) {
        // Ejecutar la primera clase
        System.out.println("Ejecutando ProcesadorResultadosLab...");
        ProcesadorResultadosLab.main(args);

        // Ejecutar la segunda clase (si tienes otra clase, por ejemplo, ProcesadorDatos)
        System.out.println("Ejecutando GeneradorConsultasSQL...");
        GeneradorConsultasSQL.main(args);

        System.out.println("Ejecutando BusquedaResultadosPaciente...");
        BusquedaResultadosPaciente.main(args);


        // Supongamos que tienes una clase llamada ProcesadorDatos
        // ProcesadorDatos.main(args);
    }
}
