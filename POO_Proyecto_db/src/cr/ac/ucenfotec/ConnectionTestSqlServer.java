package cr.ac.ucenfotec;
import cr.ac.ucenfotec.dl.dao.UsuarioDAO;
import cr.ac.ucenfotec.dl.dao.SubastaDAO;
import java.sql.SQLException;

// CONCEPTO: Clase de prueba (Test class)
// DEFINICIÓN: Clase con método main para probar manualmente que la conexión a BD funciona
// CÓMO SE APLICA AQUÍ: Se ejecuta para verificar que DAOs se crean correctamente
// DETALLE DEL CÓDIGO: No es parte del programa final; es para desarrollo
public class ConnectionTestSqlServer {


    // CONCEPTO: Mapeo de objetos a tablas (persistencia)
    // DEFINICIÓN: Convertir datos entre objetos Java y registros de base de datos
    // CÓMO SE APLICA AQUÍ: El driver permite que SQL Server entienda las peticiones Java
    // DETALLE DEL CÓDIGO: "com.microsoft.sqlserver.jdbc.SQLServerDriver" es el controlador específico de SQL Server
    static String driver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";


    // CONCEPTO: URL de conexión JDBC
    // DEFINICIÓN: Cadena que contiene toda la información para localizar y conectar con la BD
    // CÓMO SE APLICA AQUÍ: Especifica servidor (localhost), puerto (1433), BD (subastas), y credenciales
    // DETALLE DEL CÓDIGO: encrypt y trustServerCertificate son configuraciones de seguridad de SQL Server
    static String url =
            "jdbc:sqlserver://localhost:1433;" +
                    "databaseName=subastas;" +
                    "encrypt=true;" +
                    "trustServerCertificate=true;" +
                    "user=sa;" +
                    "password=1234567890";


    // CONCEPTO: Método main para pruebas
    // DEFINICIÓN: Punto de entrada independiente que permite ejecutar esta clase por sí sola
    // CÓMO SE APLICA AQUÍ: Se ejecuta para crear los DAOs y verificar que la conexión funciona
    // DETALLE DEL CÓDIGO: Si la conexión falla, lanza SQLException o ClassNotFoundException
    public static void main(String[] args) throws SQLException, ClassNotFoundException {


        // CONCEPTO: Inyección de dependencia
        // DEFINICIÓN: Un objeto recibe sus dependencias desde fuera en lugar de crearlas internamente
        // CÓMO SE APLICA AQUÍ: UsuarioDAO y SubastaDAO reciben AccesoBD desde Conector
        // DETALLE DEL CÓDIGO: Esto hace que los DAOs sean más fáciles de probar y reutilizar
        UsuarioDAO usuarioDAO = new UsuarioDAO(Conector.getAccesoBD(driver, url));
        SubastaDAO subastaDAO = new SubastaDAO(Conector.getAccesoBD(driver, url));
    }
}




