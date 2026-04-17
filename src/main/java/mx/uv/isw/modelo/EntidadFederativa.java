package mx.uv.isw.modelo;

import java.util.Vector;

public class EntidadFederativa {
    private String clave;
    private String nombre;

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

    public int obtenerIdPorClave() throws Exception {
        AccesoDatos oAD = new AccesoDatosPostgreSQL();
        String sQuery = "";
        Vector oResult = null;

        if (this.clave == null || this.clave.equals("")) {
            throw new Exception("EntidadFederativa.obtenerIdPorClave(): faltan datos");
        }

        if (oAD.conectar()) {
            sQuery = "SELECT id FROM entidad_federativa WHERE clave = '" + this.clave + "'";
            oResult = oAD.ejecutarConsulta(sQuery);
            oAD.desconectar();

            if (oResult.size() > 0) {
                Vector vRowTemp = (Vector) oResult.elementAt(0);
                return Integer.parseInt(vRowTemp.elementAt(0).toString());
            }
        }
        return -1;
    }

    public int insertar() throws Exception {
        AccesoDatos oAD = new AccesoDatosPostgreSQL();
        String sQuery = "";
        int nAfectados = 0;

        if (this.clave == null || this.clave.equals("") ||
            this.nombre == null || this.nombre.equals("")) {
            throw new Exception("EntidadFederativa.insertar(): faltan datos");
        }

        if (oAD.conectar()) {
            sQuery = "INSERT INTO entidad_federativa(clave, nombre) " +
                     "VALUES('" + this.clave + "', '" + this.nombre + "') " +
                     "ON CONFLICT (clave) DO NOTHING";
            nAfectados = oAD.ejecutarComando(sQuery);
            oAD.desconectar();
        }

        return nAfectados;
    }
}