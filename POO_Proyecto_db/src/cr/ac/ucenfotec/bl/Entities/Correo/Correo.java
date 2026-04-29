package cr.ac.ucenfotec.bl.Entities.Correo;

/**
 * Clase que representa un correo interno dentro del sistema.
 *
 * Esta entidad permite almacenar mensajes simples compuestos por
 * un identificador, asunto y descripción.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Encapsulamiento: los atributos son privados y se acceden mediante métodos públicos.
 * - Abstracción: modela únicamente los datos esenciales de un correo.
 * - Identidad de objeto: cada correo recibe un identificador único automático.
 *
 * La clase utiliza un contador estático para asignar IDs consecutivos
 * a cada instancia creada.
 */
public class Correo {

    /**
     * Contador general utilizado para generar identificadores únicos.
     *
     * Al ser static, pertenece a la clase y no a cada objeto.
     */
    private static int contador = 1;

    /**
     * Identificador único del correo.
     */
    private int id;

    /**
     * Asunto principal del mensaje.
     */
    private String asunto;

    /**
     * Contenido o descripción del correo.
     */
    private String descripcion;

    /**
     * Constructor principal del correo.
     *
     * Asigna automáticamente un identificador consecutivo.
     *
     * @param asunto asunto del mensaje
     * @param descripcion contenido del mensaje
     */
    public Correo(String asunto, String descripcion){
        this.id = contador++;
        this.asunto = asunto;
        this.descripcion = descripcion;
    }

    /**
     * Obtiene el identificador del correo.
     *
     * @return id del correo
     */
    public int getId(){
        return id;
    }

    /**
     * Obtiene el asunto del correo.
     *
     * @return asunto
     */
    public String getAsunto(){
        return asunto;
    }

    /**
     * Obtiene la descripción del correo.
     *
     * @return descripción
     */
    public String getDescripcion(){
        return descripcion;
    }

    /**
     * Modifica el identificador.
     *
     * @param id nuevo identificador
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Modifica el asunto del correo.
     *
     * @param asunto nuevo asunto
     */
    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    /**
     * Modifica la descripción del correo.
     *
     * @param descripcion nueva descripción
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Devuelve representación textual del correo.
     *
     * @return datos del correo
     */
    @Override
    public String toString() {
        return "\n--- CORREO ---" +
                "\nID: " + id +
                "\nAsunto: " + asunto +
                "\nDescripcion: " + descripcion +
                "\n----------------";
    }
}