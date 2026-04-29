package cr.ac.ucenfotec.dl.dao;


import cr.ac.ucenfotec.AccesoBD;
import cr.ac.ucenfotec.bl.Entities.Subasta.Subasta;


import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;


// CONCEPTO: DAO para entidad Subasta
// DEFINICIÓN: Encapsula operaciones CRUD de Subasta en la base de datos
// CÓMO SE APLICA AQUÍ: Mismo patrón que UsuarioDAO pero con la tabla Subasta
// DETALLE DEL CÓDIGO: Persiste objetos Subasta en la BD
public class SubastaDAO {


    private AccesoBD accesoBD;


    public SubastaDAO(AccesoBD accesoBD) {
        this.accesoBD = accesoBD;
    }


    // (Las credenciales están hardcodeadas otra vez - mismo problema que UsuarioDAO)
    private final String url =
            "jdbc:sqlserver://localhost:1433;DatabaseName=subastas;encrypt=true;trustServerCertificate=true;";
    private final String user = "sa";
    private final String pass = "1234567890";


    // CONCEPTO: Persistencia - INSERT para Subasta
    // DEFINICIÓN: Guardar una subasta en la tabla Subasta de la BD
    // CÓMO SE APLICA AQUÍ: Convierte un objeto Subasta en un registro de BD
    // CONCEPTO: Timestamp (JDBC)
    // DEFINICIÓN: Clase SQL que representa fecha y hora con precisión de milisegundos
    // CÓMO SE APLICA AQUÍ: Convierte LocalDateTime de Java a Timestamp de SQL
    // DETALLE DEL CÓDIGO: Timestamp.valueOf() hace la conversión automáticamente
    public void insertar(Subasta s) {


        String sql = "INSERT INTO Subasta (id, categoria, fechaVencimiento, estado, precioMinimo) VALUES (?, ?, ?, ?, ?)";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ps.setInt(1, s.getId());
            ps.setString(2, s.getCategoria());
            ps.setTimestamp(3, Timestamp.valueOf(s.getFechaVencimiento()));
            ps.setString(4, s.getEstado());
            ps.setDouble(5, s.getPrecioMinimo());


            ps.executeUpdate();


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // CONCEPTO: SELECT para listar subastas
    // DEFINICIÓN: Recupera todas las subastas almacenadas
    // CÓMO SE APLICA AQUÍ: Construye objetos Subasta con datos de la BD
    // CONCEPTO: Conversión Timestamp → LocalDateTime
    // DEFINICIÓN: Convertir fecha/hora de SQL a Java
    // CÓMO SE APLICA AQUÍ: rs.getTimestamp().toLocalDateTime() convierte el dato
    // DETALLE DEL CÓDIGO: Si la BD tuviera null, toLocalDateTime() lanzaría NullPointerException
    public ArrayList<Subasta> listar() {


        ArrayList<Subasta> lista = new ArrayList<>();


        String sql = "SELECT * FROM Subasta";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {


            while (rs.next()) {


                // CONCEPTO: Constructor con datos de BD
                // DEFINICIÓN: Crear un objeto Subasta usando valores recuperados de la BD
                // CÓMO SE APLICA AQUÍ: El timestamp de fechaVencimiento se convierte a LocalDateTime
                // DETALLE DEL CÓDIGO: Los parámetros creador y moderador se dejan como null (problema de diseño)
                Subasta s = new Subasta(
                        rs.getString("categoria"),
                        rs.getTimestamp("fechaVencimiento").toLocalDateTime(),
                        null,
                        rs.getDouble("precioMinimo"),
                        null
                );


                // CONCEPTO: Setters adicionales
                // DEFINICIÓN: Métodos que permiten modificar atributos después de la construcción
                // CÓMO SE APLICA AQUÍ: El ID y estado se asignan después de crear la subasta
                // DETALLE DEL CÓDIGO: Esto es necesario porque el constructor no incluía todos los campos
                s.setId(rs.getInt("id"));
                s.setEstado(rs.getInt("estado"));


                lista.add(s);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return lista;
    }
}


