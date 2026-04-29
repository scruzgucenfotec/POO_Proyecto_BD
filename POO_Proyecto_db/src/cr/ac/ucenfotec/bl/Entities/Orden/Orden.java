package cr.ac.ucenfotec.bl.Entities.Orden;
import java.time.*;
import java.util.ArrayList;
import cr.ac.ucenfotec.bl.Entities.Objeto.Objeto;
import cr.ac.ucenfotec.bl.Entities.Usuario.Usuario;


/**
 * Clase que representa una orden generada tras la finalización
 * exitosa de una subasta.
 *
 * Esta entidad almacena al usuario ganador, la fecha de emisión,
 * los objetos adjudicados y el precio total cancelado.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Encapsulamiento: atributos privados con acceso mediante métodos públicos.
 * - Abstracción: modela la información esencial de una orden.
 * - Asociación: mantiene relación con Usuario y Objeto.
 *
 * La lista de objetos adjudicados se copia en el constructor para
 * evitar compartir la misma referencia externa.
 */
public class Orden {


    /**
     * Usuario ganador de la subasta.
     */
    private Usuario ganador;


    /**
     * Fecha y hora de creación de la orden.
     */
    private LocalDateTime fechaOrden;


    /**
     * Lista de objetos adjudicados al ganador.
     */
    private ArrayList<Objeto> objetosAdjudicados;


    /**
     * Precio total pagado.
     */
    private double precioTotal;


    /**
     * Constructor vacío.
     *
     * Permite crear una instancia sin inicialización inmediata.
     */
    public Orden(){
        this.objetosAdjudicados = new ArrayList<>(); //Inicialización para evitar NullPointerException
    }


    /**
     * Constructor principal de la orden.
     *
     * @param ganador usuario ganador
     * @param fechaOrden fecha de la orden
     * @param objetosAdjudicados objetos adjudicados
     * @param precioTotal precio total
     */
    public Orden(Usuario ganador, LocalDateTime fechaOrden, ArrayList<Objeto> objetosAdjudicados, double precioTotal) {
        this.ganador = ganador;
        this.fechaOrden = fechaOrden;


        // Se crea una nueva lista independiente (no es la misma referencia)
        // La copia es superficial: los objetos dentro siguen siendo los mismos en memoria
        this.objetosAdjudicados = (objetosAdjudicados != null)
                ? new ArrayList<>(objetosAdjudicados)
                : new ArrayList<>(); //Evita NullPointerException si llega null
        this.precioTotal = precioTotal;
    }


    /**
     * Obtiene el usuario ganador.
     *
     * @return ganador
     */
    public Usuario getGanador() {
        return ganador;
    }


    /**
     * Modifica el usuario ganador.
     *
     * @param nombreCompletoGanador nuevo ganador
     */
    public void setGanador(Usuario nombreCompletoGanador) {
        this.ganador = nombreCompletoGanador;
    }


    /**
     * Obtiene la fecha de la orden.
     *
     * @return fecha de orden
     */
    public LocalDateTime getFechaOrden() {
        return fechaOrden;
    }


    /**
     * Modifica la fecha de la orden.
     *
     * @param fechaOrden nueva fecha
     */
    public void setFechaOrden(LocalDateTime fechaOrden) {
        this.fechaOrden = fechaOrden;
    }


    /**
     * Obtiene los objetos adjudicados.
     *
     * @return lista de objetos
     */
    public ArrayList<Objeto> getObjetosAdjudicados() {
        return objetosAdjudicados;
    }


    /**
     * Agrega un objeto adjudicado a la orden.
     *
     * @param objeto objeto a agregar
     */
    public void agregarObjeto(Objeto objeto){ //agrega los objetos al ArrayList
        objetosAdjudicados.add(objeto);
    }


    /**
     * Obtiene el precio total.
     *
     * @return precio total
     */
    public double getPrecioTotal() {
        return precioTotal;
    }


    /**
     * Modifica el precio total.
     *
     * @param precioTotal nuevo precio total
     */
    public void setPrecioTotal(double precioTotal) {
        this.precioTotal = precioTotal;
    }


    /**
     * Devuelve representación textual de la orden.
     *
     * @return datos de la orden
     */
    @Override
    public String toString() {
        return "\n--- ORDEN ---" +
                "\nGanador: " + ganador +
                "\nFecha: " + fechaOrden +
                "\nObjetos: " + objetosAdjudicados +
                "\nPrecio Total: " + precioTotal +
                "\n----------------";
    }
}