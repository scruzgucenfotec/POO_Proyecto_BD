package cr.ac.ucenfotec.bl.Entities.Usuario;
import java.time.LocalDate;
import cr.ac.ucenfotec.bl.Entities.Subasta.Subasta;


/**
 * Clase que representa a un usuario de tipo Vendedor dentro del sistema.
 *
 * Hereda de la clase abstracta Usuario y especializa sus comportamientos
 * para operaciones relacionadas con la creación y administración comercial
 * de subastas.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Herencia: reutiliza estructura común definida en Usuario.
 * - Polimorfismo: redefine métodos abstractos según el rol vendedor.
 * - Encapsulamiento: protege atributos privados con acceso controlado.
 * - Sobrescritura de métodos (override): aplica al redefinir comportamientos heredados del padre.
 * - Sobrecarga: aplica mediante múltiples constructores con diferentes parámetros
 *
 * El vendedor puede registrar subastas, participar como creador o moderador
 * en algunas operaciones y acumular reputación dentro del sistema.
 */
public class Vendedor extends Usuario{


    /**
     * Puntuación acumulada del vendedor.
     */
    private int puntuacion;


    /**
     * Dirección física del vendedor.
     */
    private String direccion;


    /**
     * Constructor vacío.
     *
     * Permite crear una instancia sin inicialización inmediata.
     */
    public Vendedor(){
        super();
    }


    /**
     * Constructor temporal de vendedor.
     *
     * Se utiliza para crear instancias parciales con datos básicos.
     *
     * @param nombreCompleto nombre completo
     * @param correo correo electrónico
     * @param direccion dirección física
     */
    //CONSTRUCTOR VENDEDOR TEMPORAL
    public Vendedor(String nombreCompleto, String correo, String direccion) {
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.direccion = direccion;
    }


    /**
     * Constructor completo del vendedor.
     *
     * @param nombreCompleto nombre completo
     * @param identificacion identificación única
     * @param fechaNacimiento fecha de nacimiento
     * @param clave contraseña
     * @param correo correo electrónico
     * @param direccion dirección física
     */
    //CONSTRUCTOR COMPLETO
    public Vendedor(String nombreCompleto, int identificacion, LocalDate fechaNacimiento, String clave, String correo, String direccion) {
        super(nombreCompleto, identificacion, fechaNacimiento, clave, correo);
        this.puntuacion = 0;
        this.direccion = direccion;
    }


    //-------------------------
    // POLIMORFISMO: TIPO
    //-------------------------


    /**
     * Indica si el usuario es coleccionista.
     *
     * @return false
     */
    @Override public boolean esColeccionista(){ return false; }


    /**
     * Indica si el usuario es vendedor.
     *
     * @return true
     */
    @Override public boolean esVendedor(){ return true; }


    /**
     * Indica si el usuario es administrador.
     *
     * @return false
     */
    @Override public boolean esAdmin(){ return false; }


    /**
     * Obtiene el tipo textual del usuario.
     *
     * @return VENDEDOR
     */
    @Override public String getTipo() { return "VENDEDOR"; }


    //-------------------------
    // POLIMORFISMO: PERFIL
    //-------------------------


    /**
     * Obtiene la puntuación actual.
     *
     * @return puntuación
     */
    @Override public int getPuntuacion() { return puntuacion; }


    /**
     * Modifica la dirección registrada.
     *
     * @param direccion nueva dirección
     */
    @Override public void modificarDireccion(String direccion){ this.direccion = direccion; }


    //-------------------------
    // POLIMORFISMO: PERMISOS
    //-------------------------


    /**
     * No puede registrar categorías.
     *
     * @return false
     */
    @Override public boolean puedeRegistrarCategoria(){ return false; }


    /**
     * Puede registrar subastas.
     *
     * @return true
     */
    @Override public boolean puedeRegistrarSubasta(){ return true; }


    /**
     * No visualiza el módulo general de subastas vigentes.
     *
     * @return false
     */
    @Override public boolean puedeVerSubastasVigentes(){ return false; }


    //-------------------------
    // POLIMORFISMO: VISIBILIDAD
    //-------------------------


    /**
     * Puede visualizar subastas donde participa como creador
     * o como moderador asignado.
     *
     * @param s subasta consultada
     * @return true si participa en la subasta
     */
    @Override
    public boolean puedeVerSubasta(Subasta s) {
        return s != null && ((s.getCreador() != null &&
                s.getCreador().getIdentificacion() == this.getIdentificacion()) ||
                (s.getModerador() != null &&
                        s.getModerador().getIdentificacion() == this.getIdentificacion()));
    }
    //-------------------------
    // POLIMORFISMO: PROCESOS DE NEGOCIO
    //-------------------------


    /**
     * No aplica lógica de ganador para vendedor.
     *
     * @param s subasta
     */
    @Override
    public void procesarComoGanador(Subasta s){
        // no aplica
    }


    /**
     * Procesa lógica como creador de subasta.
     *
     * Incrementa la puntuación del vendedor.
     *
     * @param s subasta creada
     */
    @Override
    public void procesarComoCreador(Subasta s){
        this.puntuacion++;
    }


    //-------------------------
    // POLIMORFISMO: VALIDACION
    //-------------------------


    /**
     * Verifica coincidencia entre nombre y correo.
     *
     * La comparación no distingue mayúsculas y minúsculas.
     *
     * @param nombre nombre recibido
     * @param correo correo recibido
     * @return true si ambos coinciden
     */
    @Override
    public boolean coincideNombreCorreo(String nombre, String correo){
        return this.getNombreCompleto().equalsIgnoreCase(nombre)
                && this.getCorreo().equalsIgnoreCase(correo);
    }


    //-------------------------
    // GETTERS / SETTERS
    //-------------------------


    /**
     * Modifica la puntuación.
     *
     * @param puntuacion nueva puntuación
     */
    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
    }


    /**
     * Obtiene la dirección registrada.
     *
     * @return dirección
     */
    public String getDireccion() {
        return direccion;
    }


    /**
     * Devuelve representación textual del vendedor.
     *
     * @return datos del vendedor
     */
    @Override
    public String toString() {
        return "\n--- VENDEDOR ---" +
                "\nNombre: " + nombreCompleto +
                "\nID: " + identificacion +
                "\nEdad: " + edad +
                "\nFecha Nacimiento: " + fechaNacimiento +
                "\nClave: " + clave +
                "\nCorreo: " + correo +
                "\nActivo: " + activo +
                "\nPuntuacion: " + puntuacion +
                "\nDireccion: " + direccion +
                "\n----------------";
    }
}