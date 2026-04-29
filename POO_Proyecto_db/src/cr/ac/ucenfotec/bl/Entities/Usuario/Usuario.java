package cr.ac.ucenfotec.bl.Entities.Usuario;


import java.util.*;
import java.time.*;
import cr.ac.ucenfotec.bl.Entities.Correo.Correo;
import cr.ac.ucenfotec.bl.Entities.Objeto.Objeto;
import cr.ac.ucenfotec.bl.Entities.Subasta.Subasta;


/**
 * Clase abstracta que representa la entidad general de un usuario dentro del sistema.
 *
 * Esta clase funciona como superclase para los diferentes tipos de usuarios
 * existentes en la aplicación, tales como coleccionistas, vendedores y administradores.
 *
 * Desde la perspectiva de Programación Orientada a Objetos, esta clase aplica:
 *
 * - Abstracción: modela únicamente las características comunes de todo usuario.
 * - Herencia: permite que otras clases especializadas reutilicen su estructura.
 * - Encapsulamiento: protege atributos mediante getters y setters.
 * - Polimorfismo: define métodos abstractos que cada subtipo implementa según su rol.
 *
 * Además, mantiene relaciones con otras entidades del sistema como correos,
 * objetos y subastas.
 */
public abstract class Usuario {


    //------------------------------------------------------------------------------------------------------------------
    //ATRIBUTOS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Nombre completo del usuario.
     */
    protected String nombreCompleto;


    /**
     * Identificación única del usuario.
     */
    protected int identificacion;


    /**
     * Edad almacenada como valor entero calculado al registrar.
     */
    protected int edad;


    /**
     * Fecha de nacimiento del usuario.
     */
    protected LocalDate fechaNacimiento;


    /**
     * Contraseña de acceso del usuario.
     */
    protected String clave;


    /**
     * Correo electrónico principal del usuario.
     */
    protected String correo;


    /**
     * Estado lógico del usuario.
     * true = activo, false = inactivo.
     */
    protected boolean activo;


    /**
     * Lista de correos asociados al usuario.
     *
     * Representa una relación de agregación entre Usuario y Correo.
     */
    protected ArrayList<Correo> correos;


    //------------------------------------------------------------------------------------------------------------------
    //CONSTRUCTORES
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Constructor vacío.
     *
     * Permite crear objetos sin inicialización inmediata.
     */
    public Usuario(){
        this.correos = new ArrayList<>();
    }


    /**
     * Constructor principal para inicializar los datos comunes de un usuario.
     *
     * @param nombreCompleto nombre completo
     * @param identificacion identificación única
     * @param fechaNacimiento fecha de nacimiento
     * @param clave contraseña
     * @param correo correo electrónico
     */
    public Usuario(String nombreCompleto, int identificacion, LocalDate fechaNacimiento, String clave, String correo) {
        this.nombreCompleto = nombreCompleto;
        this.identificacion = identificacion;
        this.edad = calcularEdad(fechaNacimiento).getYears();
        this.fechaNacimiento = fechaNacimiento;
        this.clave = clave;
        this.correo = correo;
        this.activo = true;
        this.correos = new ArrayList<>();
    }


    //------------------------------------------------------------------------------------------------------------------
    //GETTERS Y SETTERS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Obtiene la identificación del usuario.
     *
     * @return identificación
     */
    public int getIdentificacion() {
        return identificacion;
    }


    /**
     * Obtiene el nombre completo.
     *
     * @return nombre completo
     */
    public String getNombreCompleto() {
        return nombreCompleto;
    }


    /**
     * Obtiene la edad calculada dinámicamente.
     *
     * @return período con años, meses y días
     */
    public Period getEdad() {
        return calcularEdad(fechaNacimiento);
    }


    /**
     * Obtiene la fecha de nacimiento.
     *
     * @return fecha de nacimiento
     */
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }


    /**
     * Obtiene la clave del usuario.
     *
     * @return clave
     */
    public String getClave() {
        return clave;
    }


    /**
     * Modifica la clave del usuario.
     *
     * @param clave nueva clave
     */
    public void setClave(String clave){
        this.clave = clave;
    }


    /**
     * Obtiene el correo principal.
     *
     * @return correo
     */
    public String getCorreo() {
        return correo;
    }


    /**
     * Modifica el correo principal.
     *
     * @param correo nuevo correo
     */
    public void setCorreo(String correo){
        this.correo = correo;
    }


    /**
     * Indica si el usuario está activo.
     *
     * @return true si está activo
     */
    public boolean isActivo(){
        return activo;
    }


    /**
     * Cambia el estado lógico del usuario.
     *
     * @param activo nuevo estado
     */
    public void setActivo(boolean activo){
        this.activo = activo;
    }


    /**
     * Obtiene la lista de correos del usuario.
     *
     * @return lista de correos
     */
    public ArrayList<Correo> getCorreos() {
        return correos;
    }


    //------------------------------------------------------------------------------------------------------------------
    //OTROS METODOS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Calcula la edad actual según la fecha de nacimiento.
     *
     * @param fechaNacimiento fecha de nacimiento
     * @return período transcurrido desde nacimiento hasta hoy
     */
    public Period calcularEdad(LocalDate fechaNacimiento) {
        return Period.between(fechaNacimiento, LocalDate.now());
    }


    /**
     * Crea y agrega un nuevo correo a la lista del usuario.
     *
     * Aplica composición lógica al crear internamente el objeto Correo.
     *
     * @param asunto asunto del mensaje
     * @param descripcion contenido del mensaje
     */
    public void crearCorreo(String asunto, String descripcion){
        Correo c = new Correo(asunto, descripcion);
        correos.add(c);
    }


    //------------------------------------------------------------------------------------------------------------------
    //EQUALS Y HASHCODE (NO MODIFICADO)
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Compara usuarios según identificación y correo.
     *
     * @param o objeto a comparar
     * @return true si representan el mismo usuario lógico
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return identificacion == usuario.identificacion && Objects.equals(correo, usuario.correo);
    }


    /**
     * Genera hash consistente con equals.
     *
     * @return hash del usuario
     */
    @Override
    public int hashCode() {
        return Objects.hash(identificacion, correo);
    }


    //------------------------------------------------------------------------------------------------------------------
    // POLIMORFISMO: TIPO DE USUARIO (IDENTIDAD)
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Indica si el usuario es coleccionista.
     *
     * @return true o false
     */
    public abstract boolean esColeccionista();


    /**
     * Indica si el usuario es vendedor.
     *
     * @return true o false
     */
    public abstract boolean esVendedor();


    /**
     * Indica si el usuario es administrador.
     *
     * @return true o false
     */
    public abstract boolean esAdmin();


    /**
     * Obtiene el tipo textual del usuario.
     *
     * @return tipo
     */
    public abstract String getTipo();


    //------------------------------------------------------------------------------------------------------------------
    // POLIMORFISMO: PERFIL / DATOS PROPIOS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Obtiene puntuación asociada al usuario.
     *
     * @return puntuación
     */
    public abstract int getPuntuacion();


    /**
     * Permite modificar dirección en tipos que lo requieran.
     *
     * @param direccion nueva dirección
     */
    public void modificarDireccion(String direccion){
        // default: no hace nada
    }


    //------------------------------------------------------------------------------------------------------------------
    // POLIMORFISMO: RELACION CON OBJETOS Y SUBASTAS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Obtiene colección personal.
     *
     * @return lista vacía por defecto
     */
    public ArrayList<Objeto> getColeccion(){
        return new ArrayList<>();
    }


    /**
     * Indica si posee colección.
     *
     * @return false por defecto
     */
    public boolean tieneColeccion(){
        return false;
    }


    /**
     * Valida opción de objeto dentro de colección.
     *
     * @param idObjeto identificador
     * @return false por defecto
     */
    public boolean validarOpcionColeccion(int idObjeto){
        return false;
    }


    /**
     * Obtiene intereses en subastas.
     *
     * @return lista vacía por defecto
     */
    public ArrayList<Subasta> getIntereses(){
        return new ArrayList<>();
    }


    /**
     * Agrega interés en una subasta.
     *
     * @param s subasta
     */
    public void agregarInteres(Subasta s){
        // default: no hace nada
    }


    //------------------------------------------------------------------------------------------------------------------
    // POLIMORFISMO: PERMISOS / REGLAS DE NEGOCIO
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Define si puede registrar categorías.
     *
     * @return permiso
     */
    public abstract boolean puedeRegistrarCategoria();


    /**
     * Define si puede registrar subastas.
     *
     * @return permiso
     */
    public abstract boolean puedeRegistrarSubasta();


    /**
     * Define si puede ver subastas vigentes.
     *
     * @return permiso
     */
    public abstract boolean puedeVerSubastasVigentes();


    //------------------------------------------------------------------------------------------------------------------
    // POLIMORFISMO: VISIBILIDAD DE SUBASTAS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Determina si puede visualizar una subasta específica.
     *
     * @param s subasta
     * @return permiso
     */
    public abstract boolean puedeVerSubasta(Subasta s);


    //------------------------------------------------------------------------------------------------------------------
    // POLIMORFISMO: PROCESOS DE NEGOCIO (SUBASTA / ORDEN)
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Ejecuta lógica cuando gana una subasta.
     *
     * @param s subasta ganada
     */
    public abstract void procesarComoGanador(Subasta s);


    /**
     * Ejecuta lógica como creador de subasta finalizada.
     *
     * @param s subasta creada
     */
    public abstract void procesarComoCreador(Subasta s);


    //------------------------------------------------------------------------------------------------------------------
    // POLIMORFISMO: VALIDACIONES ESPECIFICAS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Valida coincidencia entre nombre y correo.
     *
     * @param nombre nombre
     * @param correo correo
     * @return false por defecto
     */
    public boolean coincideNombreCorreo(String nombre, String correo){
        return false;
    }


    //------------------------------------------------------------------------------------------------------------------
    //TO STRING
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Devuelve representación textual del usuario.
     *
     * @return datos del usuario
     */
    @Override
    public String toString() {
        return "\n--- USUARIO ---" +
                "\nNombre: " + nombreCompleto +
                "\nID: " + identificacion +
                "\nEdad: " + edad +
                "\nFecha Nacimiento: " + fechaNacimiento +
                "\nClave: " + clave +
                "\nCorreo: " + correo +
                "\nActivo: " + activo +
                "\n----------------";
    }
}