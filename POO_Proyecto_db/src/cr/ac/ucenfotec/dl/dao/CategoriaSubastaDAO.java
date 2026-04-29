package cr.ac.ucenfotec.dl.dao;


import java.sql.*;
import java.util.ArrayList;


// CONCEPTO: DAO para categorías (entidad más simple)
// DEFINICIÓN: Maneja operaciones con la tabla CategoriaSubasta (solo nombre de categoría)
// CÓMO SE APLICA AQUÍ: Operaciones para guardar, listar y verificar existencia de categorías
// DETALLE DEL CÓDIGO: No hay objetos complejos; solo cadenas de texto
public class CategoriaSubastaDAO {


    // Credenciales hardcodeadas otra vez (misma inconsistencia)
    private final String url =
            "jdbc:sqlserver://localhost:1433;DatabaseName=subastas;encrypt=true;trustServerCertificate=true;";
    private final String user = "sa";
    private final String pass = "1234567890";


    // INSERTAR
    // CONCEPTO: Persistencia simple con mayúsculas
    // DEFINICIÓN: Guardar una categoría convirtiéndola a mayúsculas para estandarizar
    // CÓMO SE APLICA AQUÍ: categoria.toUpperCase() asegura que las categorías se almacenen en mayúsculas
    // DETALLE DEL CÓDIGO: Facilita búsquedas case-insensitive
    public void insertar(String categoria) {


        String sql = "INSERT INTO CategoriaSubasta (nombre) VALUES (?)";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ps.setString(1, categoria.toUpperCase());
            ps.executeUpdate();


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // LISTAR
    // CONCEPTO: SELECT simples
    // DEFINICIÓN: Recuperar todas las categorías registradas
    // CÓMO SE APLICA AQUÍ: Consulta SELECT sin condiciones para obtener todas las filas
    // DETALLE DEL CÓDIGO: Retorna un ArrayList de strings, no objetos complejos
    public ArrayList<String> listar() {


        ArrayList<String> lista = new ArrayList<>();


        String sql = "SELECT nombre FROM CategoriaSubasta";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {


            while (rs.next()) {
                lista.add(rs.getString("nombre"));
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return lista;
    }


    // VERIFICAR EXISTE
    // CONCEPTO: Consulta de existencia con UPPER
    // DEFINICIÓN: Verificar si una categoría ya existe ignorando mayúsculas/minúsculas
    // CÓMO SE APLICA AQUÍ: Usa UPPER() en SQL para comparar sin importar el caso
    // DETALLE DEL CÓDIGO: Si la consulta retorna al menos una fila, existe la categoría
    public boolean existe(String categoria) {


        String sql = "SELECT nombre FROM CategoriaSubasta WHERE UPPER(nombre) = UPPER(?)";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ps.setString(1, categoria);
            ResultSet rs = ps.executeQuery();


            // CONCEPTO: rs.next() como indicador booleano
            // DEFINICIÓN: Si hay resultados, next() retorna true
            // CÓMO SE APLICA AQUÍ: Retorna true si encuentra la categoría, false en caso contrario
            // DETALLE DEL CÓDIGO: No se necesita hacer rs.getString si solo se quiere saber si existe
            return rs.next();


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return false;
    }
}