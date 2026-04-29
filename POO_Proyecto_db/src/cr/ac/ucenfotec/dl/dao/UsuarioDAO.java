package cr.ac.ucenfotec.dl.dao;


import cr.ac.ucenfotec.AccesoBD;
import cr.ac.ucenfotec.bl.Entities.Subasta.Subasta;
import cr.ac.ucenfotec.bl.Entities.Usuario.Usuario;


import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;


// CONCEPTO: DAO (Data Access Object)
// DEFINICIÓN: Patrón que encapsula toda la lógica de acceso a datos para una entidad específica
// CÓMO SE APLICA AQUÍ: UsuarioDAO maneja todas las operaciones CRUD para Usuario en BD
// DETALLE DEL CÓDIGO: Separa la lógica de base de datos del resto de la aplicación
public class UsuarioDAO {


    // CONCEPTO: Composición con AccesoBD
    // DEFINICIÓN: Un objeto DAO contiene una referencia a la capa de conexión
    // CÓMO SE APLICA AQUÍ: accesoBD se inyecta en el constructor y se usa para ejecutar SQL
    // DETALLE DEL CÓDIGO: Esto permite cambiar la implementación de conexión sin modificar el DAO
    private AccesoBD accesoBD;

    // CONCEPTO: Inyección de dependencia por constructor
    // DEFINICIÓN: Las dependencias se pasan como parámetros al constructor
    // CÓMO SE APLICA AQUÍ: El DAO recibe AccesoBD desde fuera (desde Conector)
    // DETALLE DEL CÓDIGO: mejora la testabilidad y el desacoplamiento
    public UsuarioDAO(AccesoBD accesoBD) {
        this.accesoBD = accesoBD;
    }


    // CONCEPTO: Hardcoding de credenciales (práctica cuestionable)
    // DEFINICIÓN: Escribir directamente datos sensibles como usuario y contraseña en el código fuente
    // CÓMO SE APLICA AQUÍ: url, user, pass están escritas en texto plano
    // DETALLE DEL CÓDIGO: Idealmente deberían estar en archivos de configuración externos
    private final String url =
            "jdbc:sqlserver://localhost:1433;DatabaseName=subastas;encrypt=true;trustServerCertificate=true;";
    private final String user = "sa";
    private final String pass = "1234567890";


    // CONCEPTO: Persistencia - INSERT
    // DEFINICIÓN: Guardar un objeto Java en la base de datos como un nuevo registro
    // CÓMO SE APLICA AQUÍ: Toma un objeto Usuario y crea una fila en la tabla Usuario
    // DETALLE DEL CÓDIGO: Convierte atributos del objeto a columnas de la tabla
    public void insertar(Usuario u) {


        // CONCEPTO: SQL con marcadores de posición
        // DEFINICIÓN: Usar "?" para marcar valores que se reemplazarán después
        // CÓMO SE APLICA AQUÍ: Los valores se asignan con setInt, setString, etc.
        // DETALLE DEL CÓDIGO: Es más seguro que concatenar strings (evita SQL Injection)
        String sql = "INSERT INTO Usuario (identificacion, nombre, correo, clave, activo) VALUES (?, ?, ?, ?, ?)";


        // CONCEPTO: Try-with-resources (Java 7+)
        // DEFINICIÓN: Bloque try que cierra automáticamente los recursos que implementan AutoCloseable
        // CÓMO SE APLICA AQUÍ: Connection y PreparedStatement se cierran automáticamente al salir del try
        // DETALLE DEL CÓDIGO: No es necesario llamar manualmente a close()
        // CONCEPTO: PreparedStatement (JDBC)
        // DEFINICIÓN: Versión de Statement que permite precompilar SQL con parámetros variables
        // CÓMO SE APLICA AQUÍ: Mejor que Statement cuando hay valores variables; previene SQL Injection
        // DETALLE DEL CÓDIGO: Los "?" se reemplazan con los valores usando los métodos setXxx
        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {


            // CONCEPTO: Establecer parámetros en PreparedStatement
            // DEFINICIÓN: Métodos setInt, setString, setBoolean asignan valores a los marcadores "?"
            // CÓMO SE APLICA AQUÍ: El primer "?" recibe identificación, el segundo nombre, etc.
            // DETALLE DEL CÓDIGO: El primer argumento (1,2,3,4,5) es la posición del "?"
            ps.setInt(1, u.getIdentificacion());
            ps.setString(2, u.getNombreCompleto());
            ps.setString(3, u.getCorreo());
            ps.setString(4, u.getClave());
            ps.setBoolean(5, u.isActivo());


            // CONCEPTO: executeUpdate en PreparedStatement
            // DEFINICIÓN: Ejecuta la sentencia SQL que modifica datos
            // CÓMO SE APLICA AQUÍ: Inserta el nuevo usuario en la tabla
            // DETALLE DEL CÓDIGO: Retorna el número de filas afectadas
            ps.executeUpdate();


        } catch (SQLException e) {
            // CONCEPTO: printStackTrace
            // DEFINICIÓN: Método que imprime el error completo en consola para depuración
            // CÓMO SE APLICA AQUÍ: Si algo falla, muestra el error en consola
            // DETALLE DEL CÓDIGO: En producción, debería registrar el error en un log, no solo imprimirlo
            e.printStackTrace();
        }
    }


    // CONCEPTO: SELECT con Statement (menos seguro)
    // DEFINICIÓN: Recuperar múltiples registros de la base de datos
    // CÓMO SE APLICA AQUÍ: Lista todos los usuarios de la tabla Usuario
    // DETALLE DEL CÓDIGO: Usa Statement (no PreparedStatement) porque no tiene parámetros variables
    public ArrayList<Usuario> listar() {


        // CONCEPTO: ArrayList de objetos
        // DEFINICIÓN: Colección dinámica que almacena objetos Usuario recuperados de la BD
        // CÓMO SE APLICA AQUÍ: Cada fila de la BD se convierte en un objeto Usuario y se agrega aquí
        // DETALLE DEL CÓDIGO: Se retorna esta lista para que la capa de negocio la use
        ArrayList<Usuario> lista = new ArrayList<>();


        String sql = "SELECT * FROM Usuario";


        // CONCEPTO: Statement (JDBC)
        // DEFINICIÓN: Objeto que ejecuta consultas SQL sin parámetros
        // CÓMO SE APLICA AQUÍ: Como la consulta no tiene "?", se usa Statement en lugar de PreparedStatement
        // DETALLE DEL CÓDIGO: Menos seguro que PreparedStatement pero más simple
        // CONCEPTO: ResultSet (JDBC)
        // DEFINICIÓN: Cursor que apunta a una tabla de resultados de la BD
        // CÓMO SE APLICA AQUÍ: rs contiene todas las filas de la tabla Usuario
        // DETALLE DEL CÓDIGO: rs.next() mueve el cursor a la siguiente fila; si no hay más, retorna false
        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {


            // CONCEPTO: Recorrido de ResultSet
            // DEFINICIÓN: Bucle que itera sobre todas las filas devueltas por la consulta
            // CÓMO SE APLICA AQUÍ: Mientras haya filas, crea un objeto Usuario por cada una
            // DETALLE DEL CÓDIGO: rs.next() es true si hay siguiente fila, false si terminó
            while (rs.next()) {


                // CONCEPTO: Clase anónima
                // DEFINICIÓN: Clase sin nombre definida e instanciada en el mismo lugar
                // CÓMO SE APLICA AQUÍ: Usuario es abstracta, pero se crea una implementación anónima para probar
                // DETALLE DEL CÓDIGO: Esto es un parche temporal; lo correcto sería tener implementaciones reales
                // CONCEPTO: Conversión SQL → Java (LocalDate)
                // DEFINICIÓN: Convertir Date de SQL Server a LocalDate de Java
                // CÓMO SE APLICA AQUÍ: rs.getDate() devuelve java.sql.Date, toLocalDate() lo convierte
                // DETALLE DEL CÓDIGO: Si la BD tiene fecha nula, usa una fecha por defecto (2000-01-01)
                Usuario u = new Usuario(
                        rs.getString("nombre"),
                        rs.getInt("identificacion"),
                        rs.getDate("fechaNacimiento") != null
                                ? rs.getDate("fechaNacimiento").toLocalDate()
                                : LocalDate.of(2000,1,1),
                        rs.getString("clave"),
                        rs.getString("correo")
                ) {
                    // Estos métodos abstractos se implementan vacíos en esta instancia anónima
                    // DETALLE DEL CÓDIGO: Esto es solo para pruebas; no es una implementación real
                    @Override
                    public boolean esColeccionista() {
                        return false;
                    }


                    @Override
                    public boolean esVendedor() {
                        return false;
                    }


                    @Override
                    public boolean esAdmin() {
                        return false;
                    }


                    @Override
                    public String getTipo() {
                        return "";
                    }


                    @Override
                    public int getPuntuacion() {
                        return 0;
                    }


                    @Override
                    public boolean puedeRegistrarCategoria() {
                        return false;
                    }


                    @Override
                    public boolean puedeRegistrarSubasta() {
                        return false;
                    }


                    @Override
                    public boolean puedeVerSubastasVigentes() {
                        return false;
                    }


                    @Override
                    public boolean puedeVerSubasta(Subasta s) {
                        return false;
                    }


                    @Override
                    public void procesarComoGanador(Subasta s) {


                    }


                    @Override
                    public void procesarComoCreador(Subasta s) {


                    }
                };


                // CONCEPTO: Encapsulamiento
                // DEFINICIÓN: Ocultar datos internos y acceder solo mediante métodos públicos
                // CÓMO SE APLICA AQUÍ: setActivo modifica el estado interno protegido del objeto Usuario
                // DETALLE DEL CÓDIGO: El estado activo viene de la BD y se asigna después de construir el objeto
                u.setActivo(rs.getBoolean("activo"));
                lista.add(u);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return lista;
    }


    // CONCEPTO: SELECT con PreparedStatement
    // DEFINICIÓN: Recuperar un único registro de la BD usando un parámetro
    // CÓMO SE APLICA AQUÍ: Busca un usuario específico por su identificación
    // DETALLE DEL CÓDIGO: Usa PreparedStatement porque el WHERE tiene un parámetro (id)
    public Usuario buscarPorId(int id) {


        String sql = "SELECT * FROM Usuario WHERE identificacion = ?";


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ps.setInt(1, id);
            // CONCEPTO: executeQuery con PreparedStatement
            // DEFINICIÓN: Ejecuta la consulta SELECT y devuelve un ResultSet
            // CÓMO SE APLICA AQUÍ: Recupera el usuario con esa identificación específica
            // DETALLE DEL CÓDIGO: Solo debería traer 0 o 1 filas (identificación es PK)
            ResultSet rs = ps.executeQuery();


            // CONCEPTO: rs.next() para un solo registro
            // DEFINICIÓN: Verifica si la consulta retornó algún resultado
            // CÓMO SE APLICA AQUÍ: Si hay un usuario, crea el objeto; si no, retorna null
            // DETALLE DEL CÓDIGO: No se usa while porque solo se espera un registro
            if (rs.next()) {
                // Nueva instancia anónima (mismo problema que listar)
                return new Usuario(
                        rs.getString("nombre"),
                        rs.getInt("identificacion"),
                        null,
                        rs.getString("clave"),
                        rs.getString("correo")
                ) {
                    // Implementaciones vacías de métodos abstractos (solo para compilar)
                    @Override
                    public boolean esColeccionista() { return false; }
                    @Override
                    public boolean esVendedor() { return false; }
                    @Override
                    public boolean esAdmin() { return false; }
                    @Override
                    public String getTipo() { return ""; }
                    @Override
                    public int getPuntuacion() { return 0; }
                    @Override
                    public boolean puedeRegistrarCategoria() { return false; }
                    @Override
                    public boolean puedeRegistrarSubasta() { return false; }
                    @Override
                    public boolean puedeVerSubastasVigentes() { return false; }
                    @Override
                    public boolean puedeVerSubasta(Subasta s) { return false; }
                    @Override
                    public void procesarComoGanador(Subasta s) {}
                    @Override
                    public void procesarComoCreador(Subasta s) {}
                };
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return null;
    }
}


