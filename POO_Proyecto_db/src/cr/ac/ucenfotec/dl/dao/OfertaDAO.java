package cr.ac.ucenfotec.dl.dao;


import cr.ac.ucenfotec.bl.Entities.Oferta.Oferta;


import java.sql.*;
import java.util.ArrayList;


// CONCEPTO: DAO para entidad Oferta
// DEFINICIÓN: Encapsula operaciones CRUD de Oferta
// CÓMO SE APLICA AQUÍ: Maneja la persistencia de ofertas en la BD
// DETALLE DEL CÓDIGO: Las ofertas pertenecen a una subasta específica (idSubasta)
public class OfertaDAO {


    // Credenciales hardcodeadas (mismo problema)
    private final String url =
            "jdbc:sqlserver://localhost:1433;DatabaseName=subastas;encrypt=true;trustServerCertificate=true;";
    private final String user = "sa";
    private final String pass = "1234567890";


    // CONCEPTO: INSERT con clave foránea
    // DEFINICIÓN: Guardar una oferta que pertenece a una subasta específica
    // CÓMO SE APLICA AQUÍ: Inserta en Oferta el idSubasta, idUsuario del oferente, y el precio
    // DETALLE DEL CÓDIGO: La relación con Subasta se guarda mediante idSubasta
    public void insertar(Oferta o, int idSubasta) {


        String sql = "INSERT INTO Oferta (idSubasta, idUsuario, precioOfertado) VALUES (?, ?, ?)";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ps.setInt(1, idSubasta);
            // CONCEPTO: Navegación por objetos
            // DEFINICIÓN: Acceder a atributos de objetos relacionados a través de referencias
            // CÓMO SE APLICA AQUÍ: o.getOferente().getIdentificacion() obtiene el ID del usuario oferente
            // DETALLE DEL CÓDIGO: Esto asume que o.getOferente() no es null
            ps.setInt(2, o.getOferente().getIdentificacion());
            ps.setDouble(3, o.getPrecioOfertado());


            ps.executeUpdate();


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // CONCEPTO: SELECT con WHERE
    // DEFINICIÓN: Recuperar todas las ofertas de una subasta específica
    // CÓMO SE APLICA AQUÍ: Busca ofertas cuyo idSubasta coincida con el parámetro
    // DETALLE DEL CÓDIGO: Usa PreparedStatement para el parámetro idSubasta
    public ArrayList<Oferta> listarPorSubasta(int idSubasta) {


        ArrayList<Oferta> lista = new ArrayList<>();


        String sql = "SELECT * FROM Oferta WHERE idSubasta = ?";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ps.setInt(1, idSubasta);
            ResultSet rs = ps.executeQuery();


            while (rs.next()) {


                // CONCEPTO: Objeto incompleto
                // DEFINICIÓN: Oferta se crea sin el oferente (se deja como null)
                // CÓMO SE APLICA AQUÍ: Solo se carga precioOfertado; el oferente se debe cargar aparte
                // DETALLE DEL CÓDIGO: Esto es un problema de diseño porque el objeto no está completamente cargado
                Oferta o = new Oferta(
                        null,
                        rs.getDouble("precioOfertado")
                );


                lista.add(o);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return lista;
    }
}


