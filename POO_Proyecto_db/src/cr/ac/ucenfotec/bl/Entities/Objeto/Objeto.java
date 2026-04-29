package cr.ac.ucenfotec.bl.Entities.Objeto;
import java.time.*;


/**
 * Clase que representa un objeto coleccionable dentro del sistema.
 *
 * Esta entidad modela los artículos que pueden pertenecer a usuarios
 * coleccionistas y posteriormente participar en subastas.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Encapsulamiento: atributos privados con acceso controlado.
 * - Abstracción: representa solo la información esencial del objeto.
 * - Identidad: cada objeto posee un identificador único automático.
 *
 * La antigüedad del objeto se calcula dinámicamente con base en la fecha
 * de compra registrada.
 */
public class Objeto {


    //------------------------------------------------------------------------------------------------------------------
    //ATRIBUTOS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Contador general para generar identificadores únicos.
     */
    private static int contador = 1;


    /**
     * Identificador único del objeto.
     */
    private int id;


    /**
     * Nombre del objeto.
     */
    private String nombre;


    /**
     * Descripción detallada del objeto.
     */
    private String descripcion;


    /**
     * Estado numérico interno del objeto.
     */
    private int estado;


    /**
     * Fecha en la que fue adquirido.
     */
    private LocalDate fechaCompra;


    //------------------------------------------------------------------------------------------------------------------
    //CONSTRUCTORES
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Constructor vacío.
     *
     * Permite crear instancias sin inicialización inmediata.
     */
    public Objeto(){


    }


    /**
     * Constructor principal del objeto.
     *
     * Asigna un identificador único automático.
     *
     * @param nombre nombre del objeto
     * @param descripcion descripción del objeto
     * @param estado estado numérico
     * @param fechaCompra fecha de compra
     */
    public Objeto(String nombre, String descripcion, int estado, LocalDate fechaCompra) {
        this.id = contador++; //Cada objeto hecho tiene su propio id
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaCompra = fechaCompra;
    }


    //------------------------------------------------------------------------------------------------------------------
    //GETTERS Y SETTERS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Obtiene el identificador del objeto.
     *
     * @return id
     */
    public int getId() {
        return id;
    }


    /**
     * Obtiene el nombre.
     *
     * @return nombre
     */
    public String getNombre() {
        return nombre;
    }


    /**
     * Modifica el nombre.
     *
     * @param nombre nuevo nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }


    /**
     * Obtiene la descripción.
     *
     * @return descripción
     */
    public String getDescripcion() {
        return descripcion;
    }


    /**
     * Modifica la descripción.
     *
     * @param descripcion nueva descripción
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }


    /**
     * Obtiene el estado textual del objeto.
     *
     * Traduce el valor numérico interno a una descripción legible.
     *
     * @return estado en texto
     */
    public String getEstado() {
        switch (estado){
            case 1:
                return "Nuevo";
            case 2:
                return "Usado";
            case 3:
                return "Antiguo sin abrir";
            default:
                return "Estado invalido.";
        }
    }


    /**
     * Modifica el estado numérico.
     *
     * @param estado nuevo estado
     */
    public void setEstado(int estado) {
        this.estado = estado;
    }


    /**
     * Obtiene la fecha de compra.
     *
     * @return fecha de compra
     */
    public LocalDate getFechaCompra() {
        return fechaCompra;
    }


    /**
     * Modifica la fecha de compra.
     *
     * @param fechaCompra nueva fecha
     */
    public void setFechaCompra(LocalDate fechaCompra) {
        this.fechaCompra = fechaCompra;
    }


    /**
     * Obtiene la antigüedad calculada del objeto.
     *
     * @return período transcurrido desde la compra
     */
    public Period getAntiguedad() {
        return calcularAntiguedad(fechaCompra);
    }


    //------------------------------------------------------------------------------------------------------------------
    //METODO CALCULA ANTIGUEDAD
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Calcula la antigüedad con base en la fecha de compra.
     *
     * @param fechaCompra fecha de compra
     * @return período entre la compra y hoy
     */


    public Period calcularAntiguedad(LocalDate fechaCompra){
        LocalDate hoy = LocalDate.now(); //hoy toma el valor de la fecha actual
        return Period.between(fechaCompra, hoy); //retorna cantidad de tiempo entre la fecha de compra y hoy
    }


    //------------------------------------------------------------------------------------------------------------------
    //TOSTRING
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Devuelve representación textual del objeto.
     *
     * Incluye antigüedad expresada en años, meses y días.
     *
     * @return datos del objeto
     */
    @Override
    public String toString() {
        return "\n--- OBJETO ---" +
                "\nID: #" + id +
                "\nNombre: " + nombre +
                "\nDescripcion: " + descripcion +
                "\nEstado: " + getEstado() +
                "\nFecha Compra: " + fechaCompra +
                "\nAntiguedad: " + getAntiguedad().getYears() + " años, " +
                getAntiguedad().getMonths() + " meses, " +
                getAntiguedad().getDays() + " días" +
                "\n----------------";
    }
}




