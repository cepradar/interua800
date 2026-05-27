package org.example;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class GeneradorConsultasSQL {
    private static final Map<String, String> homologacionAnalito = new HashMap<>();

    static {
        homologacionAnalito.put("COL", "020");
        homologacionAnalito.put("ASP", "025");
        homologacionAnalito.put("DEN", "030");
        homologacionAnalito.put("pH", "035");
        homologacionAnalito.put("UNC", "035");
        homologacionAnalito.put("LIP", "035");
        homologacionAnalito.put("PRO", "040");
        homologacionAnalito.put("SAN", "045");
        homologacionAnalito.put("NIT", "050");
        homologacionAnalito.put("LEU", "055");
        homologacionAnalito.put("GLU", "060");
        homologacionAnalito.put("CET", "065");
        homologacionAnalito.put("BIL", "070");
        homologacionAnalito.put("URO", "075");
        homologacionAnalito.put("RBC", "080");
        homologacionAnalito.put("WBC", "081");
        homologacionAnalito.put("EPI", "082");
        homologacionAnalito.put(".WBCc", "083");
        homologacionAnalito.put(".CaOx", "085");
        homologacionAnalito.put(".CaOxm", "086");
        homologacionAnalito.put(".CaOxd", "101");
        homologacionAnalito.put(".TRI", "110");
        homologacionAnalito.put(".URI", "111");
        homologacionAnalito.put(".CaPh", "112");
        homologacionAnalito.put(".CYS", "114");
        homologacionAnalito.put(".LEU", "115");
        homologacionAnalito.put(".TYR", "116");
        homologacionAnalito.put(".U-AMO", "130");
        homologacionAnalito.put(".P-AMO", "135");
        homologacionAnalito.put("HYA", "140");
        homologacionAnalito.put("PAT", "145");
        homologacionAnalito.put("NEC", "196");
        homologacionAnalito.put("YEA", "198");
        homologacionAnalito.put("BAC", "199");
        homologacionAnalito.put("MUC", "202");
        homologacionAnalito.put("SPRM", "203");
        homologacionAnalito.put("TRV", "204");
    }

    public static void main(String[] args) {
        String rutaArchivoEntrada = "C:/temporal/InterUA800/resultados_procesados.txt";

        procesarArchivo(rutaArchivoEntrada);
    }

    public static void procesarArchivo(String rutaEntrada) {
        Map<String, BufferedWriter> archivosSalida = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaEntrada))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split("\\|");
                if (partes.length < 6) continue;

                String pacienteCod = limpiarCodigoPaciente(partes[0].split(":")[1].trim());
                String rutaSalida = "C:/temporal/InterUA800/sql_pacientes/" + pacienteCod + ".sql";

                BufferedWriter bw = archivosSalida.computeIfAbsent(pacienteCod, k -> {
                    try {
                        BufferedWriter writer = new BufferedWriter(new FileWriter(rutaSalida));
                        writer.write(generarInsertInto(pacienteCod));
                        writer.newLine();
                        return writer;
                    } catch (IOException e) {
                        e.printStackTrace();
                        return null;
                    }
                });

                if (bw != null) {
                    String sqlUpdate = generarConsultaUpdate(linea);
                    if (sqlUpdate != null) {
                        bw.write(sqlUpdate);
                        bw.newLine();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            archivosSalida.values().forEach(bw -> {
                try {
                    if (bw != null) bw.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }
    }

    public static String generarInsertInto(String pacienteCod) {
        return String.format(
                "INSERT INTO resul_lab (paciente_cod, hora, fecha, sede_codigo, historia, tipodcto_cod, nit, pac_examen, reg_exa, " +
                        "posiexa, secuencia, codigo, examen_cod, analito_cod, activo, analito, unidades, tablav, minimo, intermedio, maximo, " +
                        "resultado, equipo, reactivo, tablaa, tabla1, tabla2, marcaresultado, evaluacionformula) " +
                        "SELECT paciente_examenes.paciente_cod, paciente_examenes.hora, paciente_examenes.fecha, paciente_examenes.sede_codigo, " +
                        "paciente_examenes.historia, paciente_examenes.tipodcto_cod, paciente_examenes.nit, paciente_examenes.examen, " +
                        "paciente_examenes.reg_exa, paciente_examenes.reg_exa, '1', 1, caratulas_equipos.examen_cod, caratulas_equipos.codili, " +
                        "caratulas_equipos.activo, caratulas_equipos.nombre, caratulas_equipos.unid, caratulas_equipos.tablav, caratulas_equipos.minimo, " +
                        "caratulas_equipos.intermedio, caratulas_equipos.maximo, ' ', caratulas_equipos.equipo_cod, caratulas_equipos.reactivo_cod, " +
                        "caratulas_equipos.tablaa, caratulas_equipos.tabla1, caratulas_equipos.tabla2, caratulas_equipos.resequi, caratulas_equipos.resequi " +
                        "FROM paciente_examenes " +
                        "JOIN caratulas_equipos ON caratulas_equipos.examen_cod = paciente_examenes.examen " +
                        "WHERE paciente_examenes.fecha >= current_date - 150 " +
                        "AND paciente_examenes.paciente_cod = '%s' " +
                        "AND paciente_examenes.examen = 'PO' " +
                        "AND caratulas_equipos.equipo_cod = 'AT1500' " +
                        "AND reactivo_cod = 'NA';", pacienteCod);
    }

    private static String generarConsultaUpdate(String linea) {
        String[] partes = linea.split("\\|");
        if (partes.length < 6) return null;

        String pacienteCod = limpiarCodigoPaciente(partes[0].split(":")[1].trim());
        String analito = limpiarCodigoExamen(partes[2].split(":")[1].trim());
        String valorResultado = partes[3].split(":")[1].trim();
        String estado = partes[5].split(":")[1].trim();
        //String analitoCod = analito.toString();
        String analitoCod = homologarAnalito(analito);
        if (analitoCod == null) return null;

        String resultadoInterpretado = interpretarResultado(analito, valorResultado);

        return String.format("UPDATE resul_lab SET resultado = '%s', tabla2 = '%s' WHERE paciente_cod = '%s' AND fecha >= current_date - 150 AND examen_cod = 'PO' AND analito_cod = '%s';",
                resultadoInterpretado, estado, pacienteCod, analitoCod);
    }

    private static String limpiarCodigoPaciente(String codigo) {
        return (codigo.length() > 2) ? codigo.substring(2) : codigo;
    }

    private static String limpiarCodigoExamen(String codigo) {
        return codigo.contains("^^^") ? codigo.split("\\^\\^\\^")[1] : codigo;
    }

    private static String homologarAnalito(String analito) {
        return homologacionAnalito.getOrDefault(analito, null);
    }

    private static String interpretarResultado(String analito, String resultado) {
        if ("N/A".equals(resultado)) return "";
        if ("-".equals(resultado)) {
            if (analito.equals("NEC") || analito.equals("EPI") || analito.equals("HYA") || analito.equals("BAC")) {
                return "ESCASAS";
            }
        }
        return resultado;
    }
}
