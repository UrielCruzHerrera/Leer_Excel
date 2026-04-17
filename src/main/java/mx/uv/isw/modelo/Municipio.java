package mx.uv.isw.modelo;

import java.util.ArrayList;
import java.util.Vector;

public class Municipio {
    private String clave;
    private String nombre;
    private int entidadId;

    private ArrayList<Localidad> localidades = new ArrayList<>();

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getEntidadId() {
        return entidadId;
    }

    public void setEntidadId(int entidadId) {
        this.entidadId = entidadId;
    }

    public ArrayList<Localidad> getLocalidades() {
        return localidades;
    }

    public void setLocalidades(ArrayList<Localidad> localidades) {
        this.localidades = localidades;
    }

    public int insertar() throws Exception {
        AccesoDatos oAD = new AccesoDatosPostgreSQL();
        String sQuery = "";
        int nAfectados = 0;

        if (
            this.clave == null || this.clave.equals("") ||
            this.nombre == null || this.nombre.equals("") ||
            this.entidadId <= 0
        ) {
            throw new Exception("Municipio.insertar(): error, faltan datos");
        } else {
            if (oAD.conectar()) {
                sQuery = "INSERT INTO municipio(clave, nombre, entidad_id) " +
                         "VALUES('" + this.clave + "', '" + this.nombre + "', " + this.entidadId + ") " +
                         "ON CONFLICT DO NOTHING";
                nAfectados = oAD.ejecutarComando(sQuery);
                oAD.desconectar();
            }
        }
        return nAfectados;
    }
}