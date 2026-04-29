package cr.ac.ucenfotec.bl.Entities.Usuario;

import java.time.LocalDate;
import cr.ac.ucenfotec.bl.Entities.Subasta.Subasta;

/**
 * Clase que representa a un usuario de tipo Administrador dentro del sistema.
 *
 * Hereda de la clase abstracta Usuario y especializa su comportamiento
 * según las funciones administrativas de la aplicación.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Herencia: reutiliza atributos y métodos comunes desde Usuario.
 * - Polimorfismo: redefine métodos abstractos según el rol administrador.
 * - Encapsulamiento: utiliza acceso controlado a través de métodos heredados.
 * - Sobrescritura de métodos (override): aplica al redefinir comportamientos heredados del padre.
 *
 * Especialización: concentra permisos administrativos del sistema.
 *
 * El administrador posee privilegios como registrar categorías y visualizar
 * subastas, pero no participa como oferente ni creador comercial.
 */
public class Administrador extends Usuario {

    /**
     * Constructor vacío.
     *
     * Permite crear una instancia sin inicialización inmediata.
     */
    public Administrador() {
        super();
    }

    /**
     * Constructor principal del administrador.
     *
     * @param nombreCompleto  nombre completo
     * @param identificacion  identificación única
     * @param fechaNacimiento fecha de nacimiento
     * @param clave           contraseña
     * @param correo          correo electrónico
     */
    public Administrador(String nombreCompleto, int identificacion, LocalDate fechaNacimiento, String clave, String correo) {
        super(nombreCompleto, identificacion, fechaNacimiento, clave, correo);
    }

    //-------------------------
    // POLIMORFISMO: TIPO
    //-------------------------

    /**
     * Indica si el usuario es coleccionista.
     *
     * @return false
     */
    @Override
    public boolean esColeccionista() {
        return false;
    }

    /**
     * Indica si el usuario es vendedor.
     *
     * @return false
     */
    @Override
    public boolean esVendedor() {
        return false;
    }

    /**
     * Indica si el usuario es administrador.
     *
     * @return true
     */
    @Override
    public boolean esAdmin() {
        return true;
    }

    /**
     * Obtiene el tipo textual del usuario.
     *
     * @return ADMIN
     */
    @Override
    public String getTipo() {
        return "ADMIN";
    }

    //-------------------------
    // POLIMORFISMO: PERFIL
    //-------------------------

    /**
     * El administrador no maneja puntuación comercial.
     *
     * @return 0
     */
    @Override
    public int getPuntuacion() {
        return 0;
    }

    /**
     * Método sin aplicación para administrador.
     *
     * @param direccion dirección recibida
     */
    @Override
    public void modificarDireccion(String direccion) {
    }

    //-------------------------
    // POLIMORFISMO: PERMISOS
    //-------------------------

    /**
     * Puede registrar categorías de subastas.
     *
     * @return true
     */
    @Override
    public boolean puedeRegistrarCategoria() {
        return true;
    }

    /**
     * No registra subastas como participante comercial.
     *
     * @return false
     */
    @Override
    public boolean puedeRegistrarSubasta() {
        return false;
    }

    /**
     * No utiliza el módulo general de subastas vigentes como participante.
     *
     * @return false
     */
    @Override
    public boolean puedeVerSubastasVigentes() {
        return false;
    }

    //-------------------------
    // POLIMORFISMO: VISIBILIDAD
    //-------------------------

    /**
     * El administrador puede visualizar cualquier subasta.
     *
     * @param s subasta consultada
     * @return true
     */
    @Override
    public boolean puedeVerSubasta(Subasta s) {
        return true;
    }

    //-------------------------
    // POLIMORFISMO: PROCESOS DE NEGOCIO
    //-------------------------

    /**
     * No aplica lógica de ganador para administrador.
     *
     * @param s subasta
     */
    @Override
    public void procesarComoGanador(Subasta s) {
    }

    /**
     * No aplica lógica de creador para administrador.
     *
     * @param s subasta
     */
    @Override
    public void procesarComoCreador(Subasta s) {
    }

    /**
     * Devuelve representación textual del administrador.
     *
     * @return datos del administrador
     */
    @Override
    public String toString() {
        return "\n--- ADMINISTRADOR ---" +
                "\nNombre: " + nombreCompleto +
                "\nID: " + identificacion +
                "\nEdad: " + edad +
                "\nFecha Nacimiento: " + fechaNacimiento +
                "\nClave: " + clave +
                "\nCorreo: " + correo +
                "\nEstado: " + activo +
                "\n----------------";
    }
}