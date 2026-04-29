package cr.ac.ucenfotec.bl.Entities.Oferta;


import cr.ac.ucenfotec.bl.Entities.Usuario.Usuario;
import java.time.LocalDateTime;


/**
 * Clase que representa una oferta realizada dentro de una subasta.
 *
 * Esta entidad almacena la información relacionada con una propuesta
 * económica hecha por un usuario oferente.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Encapsulamiento: atributos privados con acceso controlado.
 * - Abstracción: representa únicamente la información esencial de una oferta.
 * - Asociación: mantiene relación con la entidad Usuario.
 *
 * La fecha de la oferta se registra automáticamente al momento
 * de crear la instancia.
 */
public class Oferta {


    //------------------------------------------------------------------------------------------------------------------
    //ATRIBUTOS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Contador general para generar identificadores únicos.
     */
    private static int contador = 1;


    /**
     * Identificador único de la oferta.
     */
    private int id;


    /**
     * Usuario que realiza la oferta.
     */
    private Usuario oferente;


    /**
     * Monto económico ofertado.
     */
    private double precioOfertado;


    /**
     * Fecha y hora exacta en que se realizó la oferta.
     */
    private LocalDateTime fechaOferta;


    //------------------------------------------------------------------------------------------------------------------
    //CONSTRUCTORES
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Constructor vacío.
     *
     * Permite crear instancias sin inicialización inmediata.
     */
    public Oferta(){}


    /**
     * Constructor principal de la oferta.
     *
     * Asigna automáticamente identificador y fecha actual.
     *
     * @param oferente usuario que oferta
     * @param precioOfertado monto ofertado
     */
    public Oferta(Usuario oferente, double precioOfertado) {
        this.id = contador++;
        this.oferente = oferente;
        this.precioOfertado = precioOfertado;
        this.fechaOferta = LocalDateTime.now();
    }


    //------------------------------------------------------------------------------------------------------------------
    //GETTERS Y SETTERS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Obtiene el identificador de la oferta.
     *
     * @return id
     */
    public int getId() {
        return id;
    }


    /**
     * Obtiene el usuario oferente.
     *
     * @return oferente
     */
    public Usuario getOferente() {
        return oferente;
    }


    /**
     * Obtiene el precio ofertado.
     *
     * @return monto ofertado
     */
    public double getPrecioOfertado() {
        return precioOfertado;
    }


    /**
     * Modifica el precio ofertado.
     *
     * @param precioOfertado nuevo monto
     */
    public void setPrecioOfertado(double precioOfertado) {
        this.precioOfertado = precioOfertado;
    }


    /**
     * Obtiene la fecha y hora de la oferta.
     *
     * @return fecha de oferta
     */
    public LocalDateTime getFechaOferta() {
        return fechaOferta;
    }


    //------------------------------------------------------------------------------------------------------------------
    //TOSTRING
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Devuelve representación textual de la oferta.
     *
     * Incluye datos del oferente y su puntuación actual.
     *
     * @return datos de la oferta
     */
    @Override
    public String toString() {


        String datosOferente;
        int puntuacion = 0;


        if (oferente == null){
            datosOferente = "N/A";
        } else {
            datosOferente = oferente.getNombreCompleto();
            puntuacion = oferente.getPuntuacion();
        }


        return "\n--- OFERTA ---" +
                "\nID: " + id +
                "\nOferente: " + datosOferente +
                "\nPuntuacion Oferente: " + puntuacion +
                "\nPrecio Ofertado: " + precioOfertado +
                "\nFecha Oferta: " + fechaOferta +
                "\n----------------";
    }
}