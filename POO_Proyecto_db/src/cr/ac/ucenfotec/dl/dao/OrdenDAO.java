package cr.ac.ucenfotec.dl.dao;


import cr.ac.ucenfotec.bl.Entities.Orden.Orden;


import java.sql.*;
import java.util.ArrayList;


// CONCEPTO: DAO para entidad Orden
// DEFINICIÓN: Encapsula operaciones CRUD de Orden en la base de datos
// CÓMO SE APLICA AQUÍ: Mismo patrón de los DAOs anteriores
// DETALLE DEL CÓDIGO: Persiste objetos Orden en la BD
public class OrdenDAO {


    // (Credenciales hardcodeadas otra vez)
    private final String url =
            "jdbc:sqlserver://localhost:1433;DatabaseName=subastas;encrypt=true;trustServerCertificate=true;";
    private final String user = "sa";
    private final String pass = "1234567890";


    // CONCEPTO: INSERT para Orden
    // DEFINICIÓN: Guarda una orden en la BD
    // CÓMO SE APLICA AQUÍ: Inserta fecha y monto en la tabla Orden
    // DETALLE DEL CÓDIGO: No guarda la relación con ganador ni objetos (incompleto)
    public void insertar(Orden o) {


        String sql = "INSERT INTO Orden (fecha, monto) VALUES (?, ?)";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ps.setTimestamp(1, Timestamp.valueOf(o.getFechaOrden()));
            ps.setDouble(2, o.getPrecioTotal());


            ps.executeUpdate();


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // CONCEPTO: SELECT para listar órdenes
    // DEFINICIÓN: Recupera todas las órdenes almacenadas
    // CÓMO SE APLICA AQUÍ: Construye objetos Orden con datos de la BD
    // DETALLE DEL CÓDIGO: Los objetos relacionados (ganador, lista de objetos) se dejan como null
    public ArrayList<Orden> listar() {


        ArrayList<Orden> lista = new ArrayList<>();


        String sql = "SELECT * FROM Orden";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {


            while (rs.next()) {


                // CONCEPTO: Constructor mínimo
                // DEFINICIÓN: Crea Orden solo con los datos disponibles de la BD
                // CÓMO SE APLICA AQUÍ: ganador y objetosAdjudicados se dejan como null
                // DETALLE DEL CÓDIGO: No es un objeto completamente cargado (diseño pendiente de mejorar)
                Orden o = new Orden(
                        null,
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        null,
                        rs.getDouble("monto")
                );


                lista.add(o);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return lista;
    }
}


