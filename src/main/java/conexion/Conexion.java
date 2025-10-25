package conexion;
import java.sql.*;

public class Conexion {
    public static Connection obtenerConexion(String userDB, String passDB){
    String url = "jdbc:mysql://127.0.0.1:3306/hotel?user="+userDB+"&password="+passDB;

        try{
            Connection con = DriverManager.getConnection(url);
            return con;
        }catch(SQLException ex){
            System.out.println(ex.toString());
            return null;
        }
        
        
    }
}
