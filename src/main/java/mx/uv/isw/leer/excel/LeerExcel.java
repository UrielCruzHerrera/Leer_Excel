package mx.uv.isw.leer.excel;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import jxl.Sheet;
import jxl.Workbook;
import jxl.read.biff.BiffException;

public class LeerExcel {

    public static void main(String[] args) {
        // procesarHoja("/home/churielon/Documents/Desarrollo de bases/ENLACE.xls", 0); // PRIMARIA
        procesarHoja("/home/churielon/Documents/Desarrollo de bases/ENLACE.xls", 1); // SECUNDARIA
    }

    public static void procesarHoja(String archivo, int numHoja) {
        try {
            HashMap<Integer, ArrayList<String>> datos = leerExcelDB(archivo, numHoja);
            for (int i : datos.keySet()) {
                for (String cad : datos.get(i)) {
                    System.out.print(cad + " | ");
                }
                System.out.println();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

 public static HashMap<Integer, ArrayList<String>> leerExcelDB(String archivo, int numHoja) throws IOException, BiffException {

    HashMap<Integer, ArrayList<String>> datos = new HashMap<>();

    Workbook libro = Workbook.getWorkbook(new File(archivo));
    Sheet hoja = libro.getSheet(numHoja);

    for (int i = 3; i < hoja.getRows(); i++) {
        datos.put(i, new ArrayList<String>());

        String claveEntidad = hoja.getCell(0, i).getContents().trim();
        String nombreEntidad = hoja.getCell(1, i).getContents().trim();
        String claveMunicipio = hoja.getCell(6, i).getContents().trim();
        String nombreMunicipio = hoja.getCell(7, i).getContents().trim();

        datos.get(i).add(claveEntidad);
        datos.get(i).add(nombreEntidad);
        datos.get(i).add(claveMunicipio);
        datos.get(i).add(nombreMunicipio);

        if (claveEntidad.isEmpty() || nombreEntidad.isEmpty() ||
            claveMunicipio.isEmpty() || nombreMunicipio.isEmpty()) {
            continue;
        }

        try {
            mx.uv.isw.modelo.EntidadFederativa ef = new mx.uv.isw.modelo.EntidadFederativa();
            ef.setClave(claveEntidad);
            ef.setNombre(nombreEntidad);
            ef.insertar();

            int entidadId = ef.obtenerIdPorClave();

            if (entidadId <= 0) {
                System.out.println("No se pudo obtener entidad_id para: " + nombreEntidad);
                continue;
            }

            mx.uv.isw.modelo.Municipio m = new mx.uv.isw.modelo.Municipio();
            m.setClave(claveMunicipio);
            m.setNombre(nombreMunicipio);
            m.setEntidadId(entidadId);
            m.insertar();

            System.out.println("Insertado municipio: " + claveMunicipio + " - " + nombreMunicipio);

        } catch (Exception ex) {
            ex.printStackTrace();
            System.out.println("Error en fila " + i + ": " + nombreMunicipio);
        }
    }

    return datos;
}

    public static HashMap<Integer, ArrayList<String>> leerExcelInterfaz(String archivo, int numHoja) throws IOException, BiffException {

        HashMap<Integer, ArrayList<String>> datos = new HashMap<>();

        Workbook libro = Workbook.getWorkbook(new File(archivo));
        Sheet hoja = libro.getSheet(numHoja);

        for (int i = 3; i < hoja.getRows(); i++) {
            datos.put(i, new ArrayList<String>());
            for (int j = 0; j < hoja.getColumns(); j++) {
                datos.get(i).add(hoja.getCell(j, i).getContents());
            }
        }
        return datos;
    }
}