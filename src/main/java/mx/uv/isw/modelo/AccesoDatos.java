/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.uv.isw.modelo;

import java.sql.Array;
import java.sql.CallableStatement;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Vector;

/**
 *
 * @author Oscar
 */
public abstract class AccesoDatos {
    
    public static AccesoDatos buildAcceso() {
        //return new AccesoDatosMySQL();
        return new AccesoDatosPostgreSQL();
    }
    
    
    protected java.sql.Connection oConexion;
    protected String sUsuario;
    protected String sDBName;
    protected String sPsswd;
    protected String sHost;
    protected String sPort;
    protected String sUrl;
    
    public abstract boolean conectar() throws Exception;

    public void desconectar() throws Exception {
        oConexion.close();
    }

    @Override
    public void finalize() throws Exception {
        oConexion.close();
        oConexion = null;
    }
    public synchronized Vector ejecutarConsulta(String psQuery) throws Exception {
        Statement stmt = null;
        ResultSet rset = null;
        Vector vrset = null;
        ResultSetMetaData rsmd = null;
        int nNumCols = 0;
        try {
            stmt = oConexion.createStatement();
            rset = stmt.executeQuery(psQuery);
            rsmd = rset.getMetaData();
            nNumCols = rsmd.getColumnCount();
            vrset = convierteAVector(rset, rsmd, nNumCols);
        } catch (Exception e) {
            if (e.getMessage().contains("Multiple ResultSets")) {
                System.out.println("Varios resultsets");
            } else {
                e.printStackTrace();
            }
            if (rset != null) {
                rset.close();
            }
            rset = null;
            stmt = null;
            vrset = new Vector();
            try {
                vrset.addElement(" " + e.getMessage());
            } catch (Exception e6) {
                e6.printStackTrace();
            }

        } finally {
            if (rset != null) {
                rset.close();
                if (stmt != null) {
                    stmt.close();
                }
            }
            rset = null;
            stmt = null;
        }
        return vrset;
    }

    public synchronized int ejecutarComando(String psStatement) throws Exception {
        int ret = 0;
        Vector vTransaction = new Vector();
        vTransaction.addElement(psStatement);
        ret = ejecutarComando(vTransaction);
        return ret;
    }

    public synchronized int ejecutarComando(Vector pvStatement) throws Exception {
        int ret = 0, i = 0;
        Statement stmt = null;
        String temp = "";
        try {
            oConexion.setAutoCommit(false);
            stmt = oConexion.createStatement();
            for (i = 0; i < pvStatement.size(); i++) {
                temp = (String) pvStatement.elementAt(i);
                ret += stmt.executeUpdate(temp);
            }
            oConexion.commit();
        } catch (SQLException e) {
            oConexion.rollback();
            throw e;
        } finally {
            if (stmt != null) {
                stmt.close();
            }
            stmt = null;
        }
        return ret;
    }
    private synchronized Vector convierteAVector(ResultSet rset, ResultSetMetaData rsmd, int nNumCols) throws Exception {
        Vector vrset = new Vector();
        Vector vrsettmp = null;
        int i = 0;
        while (rset.next()) {
            vrsettmp = new Vector();
            for (i = 1; i <= nNumCols; i++) {
                switch (rsmd.getColumnType(i)) {
                    case Types.CHAR:
                    case Types.VARCHAR:
                        String varchar = doubleQuote(rset.getString(i));
                        vrsettmp.addElement(varchar);
                        break;
                    case Types.INTEGER:
                    case Types.SMALLINT:
                        vrsettmp.addElement(Long.valueOf(rset.getLong(i)));
                        break;
                    case Types.BIGINT:
                        vrsettmp.addElement(Long.valueOf(rset.getLong(i)));
                        break;
                    case Types.NUMERIC:
                    case Types.DECIMAL:
                    case Types.DOUBLE:
                        vrsettmp.addElement(Double.valueOf(rset.getDouble(i)));
                        break;
                    default:
                        String str = rset.getString(i);
                        vrsettmp.addElement(str);
                }
            }
            vrset.addElement(vrsettmp);
        }
        return vrset;
    }
    private String doubleQuote(String psCadena) {
        if (psCadena == null) {
            psCadena = "";
        }
        String CadenaEntrada = "";
        if (psCadena.equals("")) {
            return psCadena;
        } else if (psCadena.equals("\"")) {
            return "&quot;";
        } else {
            int indice = -2;
            CadenaEntrada = psCadena;
            while ((indice = CadenaEntrada.indexOf("\"", indice + 2)) != -1) {
                CadenaEntrada = CadenaEntrada.substring(0, CadenaEntrada.indexOf("\"", indice)) + "&quot;"; CadenaEntrada.substring(CadenaEntrada.indexOf("\"", indice) + 1);
            }
        }
        return CadenaEntrada;
    }
    public String createArray(String lista[][], String clase) throws SQLException {
        Array arr = oConexion.createArrayOf("varchar", lista);
        CallableStatement cstmt;
        if (clase.equals("pf")) {
            cstmt = oConexion.prepareCall("{? = call actualizaRelPF(?)}");
        } else {
            cstmt = oConexion.prepareCall("{? = call actualizaRelPU(?)}");
        }
        cstmt.registerOutParameter(1, 12);
        try {
            cstmt.setArray(2, arr);
        } catch (Exception e) {
            e.printStackTrace();
        }
        cstmt.execute();
        String result = cstmt.getString(1);
        return result;
    }

    public String arrayMAPac(String lista[][]) throws SQLException {
        Array arr = oConexion.createArrayOf("varchar", lista);
        CallableStatement cstmt;
        cstmt = oConexion.prepareCall("{? = call actualizaMAPac(?)}");
        cstmt.registerOutParameter(1, 12);
        try {
            cstmt.setArray(2, arr);
        } catch (Exception e) {
            e.printStackTrace();
        }
        cstmt.execute();
        String result = cstmt.getString(1);
        return result;
    }

    public static String[] convierteArregloPg(String sArr) throws Exception {
        String[] arrRet = null;
        if (sArr.indexOf("{") == 0 && sArr.indexOf("}") > 0) {
            sArr = sArr.substring(1);
            sArr = sArr.replaceAll("}", "");
            sArr = sArr.replaceAll("\"", "");
            arrRet = sArr.split(",");
        }
        return arrRet;
    }
    public String toString() {
        String s = "Class = DataAccess \n"
                + "    static sUrl  = " + sUrl + "\n"
                + "    static sUsuario = " + sUsuario + "\n"
                + "    static sPsswd  = " + sPsswd + "\n"
                + "    oConexion = " + oConexion + "\n";
        return s;
    }
}
