package mx.uv.isw.modelo;

import java.sql.DriverManager;
import java.sql.SQLException;

public class AccesoDatosPostgreSQL extends AccesoDatos {

    public AccesoDatosPostgreSQL() {
        this.sUsuario = "usrenlace";
        this.sDBName = "enlace";
        this.sPsswd = "enlace123";
        this.sHost = "localhost";
        this.sPort = "5432";
        this.sUrl = "jdbc:postgresql://" + this.sHost + ":" + this.sPort + "/" + this.sDBName;
    }

    public AccesoDatosPostgreSQL(String sUsuario, String sDBName, String sHost, String sPsswd, String sPort) {
        this.sUsuario = sUsuario;
        this.sDBName = sDBName;
        this.sHost = sHost;
        this.sPsswd = sPsswd;
        this.sPort = sPort;
        this.sUrl = "jdbc:postgresql://" + this.sHost + ":" + this.sPort + "/" + this.sDBName;
    }

    @Override
    public boolean conectar() throws Exception {
        try {
            Class.forName("org.postgresql.Driver").newInstance();
            oConexion = DriverManager.getConnection(sUrl, sUsuario, sPsswd);
        } catch (SQLException e) {
            throw e;
        }
        return true;
    }
}