package cr.ac.ucenfotec.bl.Entities.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import cr.ac.ucenfotec.bl.Entities.Objeto.Objeto;
import cr.ac.ucenfotec.bl.Entities.Subasta.Subasta;


/**
 * Clase que representa a un usuario de tipo Coleccionista dentro del sistema.
 *
 * Esta clase hereda de Usuario, por lo que reutiliza atributos y comportamientos
 * generales comunes a todos los usuarios, especializando su funcionalidad
 * según las reglas de negocio asociadas a coleccionistas.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Herencia: extiende la clase abstracta Usuario.
 * - Polimorfismo: sobrescribe métodos abstractos definidos en Usuario.
 * - Encapsulamiento: protege atributos privados mediante métodos públicos.
 * - Sobrescritura de métodos (override): aplica al redefinir comportamientos heredados del padre.
 *
 * Un coleccionista puede participar en subastas, ganar objetos, mantener una
 * colección personal y registrar intereses sobre subastas activas.
 */
public class Coleccionista extends Usuario {


    /**
     * Puntuación acumulada del coleccionista.
     */
    private int puntuacion;


    /**
     * Dirección física del coleccionista.
     */
    private String direccion;


    /**
     * Colección personal de objetos del usuario.
     *
     * Representa una relación de agregación entre Coleccionista y Objeto.
     */
    private ArrayList<Objeto> coleccion;


    /**
     * Lista de subastas marcadas como interés.
     */
    private ArrayList<Subasta> intereses;


    /**
     * Constructor vacío.
     *
     * Permite instanciar el objeto sin inicialización inmediata.
     */
    public Coleccionista(){
        super();
        this.coleccion = new ArrayList<>(); //Inicialización para evitar NullPointerException
        this.intereses = new ArrayList<>(); //Inicialización para evitar NullPointerException
    }


    /**
     * Constructor principal del coleccionista.
     *
     * @param nombreCompleto nombre completo
     * @param identificacion identificación única
     * @param fechaNacimiento fecha de nacimiento
     * @param clave contraseña
     * @param correo correo electrónico
     * @param direccion dirección física
     */
    public Coleccionista(String nombreCompleto, int identificacion, LocalDate fechaNacimiento, String clave, String correo, String direccion) {
        super(nombreCompleto, identificacion, fechaNacimiento, clave, correo);
        this.puntuacion = 0;
        this.direccion = direccion;
        this.coleccion = new ArrayList<>();
        this.intereses = new ArrayList<>();
    }


    //-------------------------
    // POLIMORFISMO: TIPO
    //-------------------------


    /**
     * Indica si el usuario es coleccionista.
     *
     * @return true
     */
    @Override public boolean esColeccionista(){ return true; }


    /**
     * Indica si el usuario es vendedor.
     *
     * @return false
     */
    @Override public boolean esVendedor(){ return false; }


    /**
     * Indica si el usuario es administrador.
     *
     * @return false
     */
    @Override public boolean esAdmin(){ return false; }


    /**
     * Obtiene el tipo textual del usuario.
     *
     * @return COLECCIONISTA
     */
    @Override public String getTipo() { return "COLECCIONISTA"; }


    //-------------------------
    // POLIMORFISMO: PERFIL
    //-------------------------


    /**
     * Obtiene la puntuación del usuario.
     *
     * @return puntuación actual
     */
    @Override public int getPuntuacion() { return puntuacion; }


    /**
     * Modifica la dirección registrada.
     *
     * @param direccion nueva dirección
     */
    @Override public void modificarDireccion(String direccion){ this.direccion = direccion; }


    //-------------------------
    // POLIMORFISMO: COLECCION / INTERESES
    //-------------------------


    /**
     * Obtiene la colección personal del usuario.
     *
     * @return lista de objetos
     */
    @Override public ArrayList<Objeto> getColeccion() { return coleccion; }


    /**
     * Obtiene la lista de intereses en subastas.
     *
     * @return lista de subastas
     */
    @Override public ArrayList<Subasta> getIntereses() { return intereses; }


    /**
     * Agrega una subasta a intereses.
     *
     * @param s subasta de interés
     */
    @Override public void agregarInteres(Subasta s){
        intereses.add(s);
    }


    /**
     * Valida si una opción de objeto existe dentro del rango de la colección.
     *
     * @param idObjeto número ingresado
     * @return true si está dentro del rango válido
     */
    @Override public boolean validarOpcionColeccion(int idObjeto){
        return idObjeto >= 1 && idObjeto <= getColeccion().size();
    }


    /**
     * Determina si el usuario posee objetos en colección.
     *
     * @return true si la colección no está vacía
     */
    @Override public boolean tieneColeccion(){
        return !getColeccion().isEmpty();
    }


    //-------------------------
    // POLIMORFISMO: PERMISOS
    //-------------------------


    /**
     * Define si puede registrar categorías.
     *
     * @return false
     */
    @Override public boolean puedeRegistrarCategoria(){ return false; }


    /**
     * Define si puede registrar subastas.
     *
     * @return true
     */
    @Override public boolean puedeRegistrarSubasta(){ return true; }


    /**
     * Define si puede ver subastas vigentes.
     *
     * @return true
     */
    @Override public boolean puedeVerSubastasVigentes(){ return true; }


    //-------------------------
    // POLIMORFISMO: VISIBILIDAD
    //-------------------------


    /**
     * Un coleccionista puede visualizar cualquier subasta.
     *
     * @param s subasta consultada
     * @return true
     */
    @Override public boolean puedeVerSubasta(Subasta s) {
        return true;
    }


    //-------------------------
    // POLIMORFISMO: PROCESOS DE NEGOCIO
    //-------------------------


    /**
     * Procesa la lógica cuando el coleccionista gana una subasta.
     *
     * Se agregan todos los objetos adjudicados a la colección
     * y se incrementa la puntuación.
     *
     * @param s subasta ganada
     */
    @Override
    public void procesarComoGanador(Subasta s){
        for (Objeto obj : s.getObjetosSubastados()){
            coleccion.add(obj);
        }
        puntuacion++;
    }


    /**
     * Procesa la lógica cuando el coleccionista crea una subasta.
     *
     * Los objetos subastados se eliminan de su colección personal.
     *
     * @param s subasta creada
     */
    @Override
    public void procesarComoCreador(Subasta s){
        for (Objeto objSubastado : s.getObjetosSubastados()) {
            for (int i = 0; i < coleccion.size(); i++) {
                if (coleccion.get(i).getId() == objSubastado.getId()) {
                    coleccion.remove(i);
                    i--; // importante: ajusta el índice después de eliminar
                }
            }
        }
    }


    //-------------------------
    // GETTERS / SETTERS
    //-------------------------


    /**
     * Obtiene la dirección registrada.
     *
     * @return dirección
     */
    public String getDireccion() {
        return direccion;
    }


    /**
     * Devuelve representación textual del coleccionista.
     *
     * @return datos completos
     */
    @Override
    public String toString() {
        return "\n--- COLECCIONISTA ---" +
                "\nNombre: " + nombreCompleto +
                "\nID: " + identificacion +
                "\nEdad: " + edad +
                "\nFecha Nacimiento: " + fechaNacimiento +
                "\nClave: " + clave +
                "\nCorreo: " + correo +
                "\nActivo: " + activo +
                "\nPuntuacion: " + puntuacion +
                "\nDireccion: " + direccion +
                "\nColeccion: " + coleccion +
                "\nIntereses: " + intereses +
                "\n----------------";
    }
}