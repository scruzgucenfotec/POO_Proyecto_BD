package cr.ac.ucenfotec.bl.Entities.Subasta;
import java.util.*;
import java.time.*;
import cr.ac.ucenfotec.bl.Entities.Usuario.Usuario;
import cr.ac.ucenfotec.bl.Entities.Oferta.Oferta;
import cr.ac.ucenfotec.bl.Entities.Objeto.Objeto;


/**
 * Clase que representa una subasta dentro del sistema.
 *
 * Esta entidad central administra el proceso de publicación,
 * ofertas, objetos involucrados, usuarios participantes y estado
 * general de una subasta.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Encapsulamiento: atributos privados con acceso controlado.
 * - Abstracción: concentra solo la información relevante del dominio.
 * - Asociación: se relaciona con Usuario, Oferta y Objeto.
 * - Composición: crea internamente ofertas mediante crearOferta().
 *
 * Una subasta puede tener creador, moderador, múltiples objetos,
 * ofertas recibidas y usuarios bloqueados.
 */
public class Subasta {


    //------------------------------------------------------------------------------------------------------------------
    //ATRIBUTOS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Contador general para identificadores únicos.
     */
    private static int contador = 1;


    /**
     * Identificador único de la subasta.
     */
    private int id;


    /**
     * Categoría asignada.
     */
    private String categoria;


    /**
     * Fecha y hora de vencimiento.
     */
    private LocalDateTime fechaVencimiento;


    /**
     * Usuario creador de la subasta.
     */
    private Usuario creador;


    /**
     * Puntuación del creador al momento del proceso.
     */
    private int puntuacionCreador;


    /**
     * Precio mínimo permitido.
     */
    private double precioMinimo;


    /**
     * Objetos puestos en subasta.
     */
    private ArrayList<Objeto> objetosSubastados;


    /**
     * Lista de ofertas recibidas.
     */
    private ArrayList<Oferta> ofertas;


    /**
     * Oferta con mayor monto actual.
     */
    private Oferta ofertaMayor;


    /**
     * Estado interno numérico.
     */
    private int estado;


    /**
     * Usuario moderador asignado.
     */
    private Usuario moderador;


    /**
     * Usuarios bloqueados para participar.
     */
    private ArrayList<Usuario> usuariosBloqueados;


    //------------------------------------------------------------------------------------------------------------------
    //CONSTRUCTORES
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Constructor vacío.
     */
    public Subasta(){
        this.objetosSubastados = new ArrayList<>(); //Inicialización para evitar NullPointerException
        this.ofertas = new ArrayList<>(); //Inicialización para evitar NullPointerException
        this.usuariosBloqueados = new ArrayList<>(); //Inicialización para evitar NullPointerException
    }
    /**
     * Constructor principal de la subasta.
     *
     * @param categoria categoría
     * @param fechaVencimiento fecha límite
     * @param creador usuario creador
     * @param precioMinimo precio mínimo
     * @param moderador usuario moderador
     */
    public Subasta(String categoria, LocalDateTime fechaVencimiento, Usuario creador, double precioMinimo, Usuario moderador) {
        this.id = contador++;
        this.categoria = categoria;
        this.fechaVencimiento = fechaVencimiento;
        this.creador = creador;
        this.precioMinimo = precioMinimo;
        this.objetosSubastados = new ArrayList<>();
        this.ofertas = new ArrayList<>();
        this.estado = 1;
        this.moderador = moderador;
        this.usuariosBloqueados = new ArrayList<>();
    }


    //------------------------------------------------------------------------------------------------------------------
    //GETTERS Y SETTERS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Obtiene el identificador.
     *
     * @return id
     */
    public int getId(){
        return id;
    }


    /**
     * Obtiene la categoría.
     *
     * @return categoría
     */
    public String getCategoria() {
        return categoria;
    }


    /**
     * Modifica la categoría.
     *
     * @param categoria nueva categoría
     */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }


    /**
     * Obtiene la fecha de vencimiento.
     *
     * @return fecha de vencimiento
     */
    public LocalDateTime getFechaVencimiento() {
        return fechaVencimiento;
    }


    /**
     * Modifica la fecha de vencimiento.
     *
     * @param fechaVencimiento nueva fecha
     */
    public void setFechaVencimiento(LocalDateTime fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }


    /**
     * Calcula el tiempo restante de la subasta.
     *
     * Si la fecha ya pasó, retorna mensaje de finalización.
     *
     * @return tiempo restante en texto
     */
    public String getTiempoRestante(){


        LocalDateTime ahora = LocalDateTime.now();
        Duration duracion = Duration.between(ahora, fechaVencimiento);


        if(duracion.isNegative()){ //Si el tiempo de la subasta termina (si es menor a 0).
            return "Subasta finalizada";
        }


        long segundos = duracion.getSeconds();


        long dias = segundos / (24 * 3600); //Calcula cantidad de días
        segundos %= (24 * 3600); //Guarda resultado


        long horas = segundos / 3600; //Calcula cantidad de horas
        segundos %= 3600; //Guarda resultado


        long minutos = segundos / 60; //Calcula el total de minutos
        long seg = segundos % 60; //Calcula cantidad de segundos.


        return dias + " dias, " + horas + " horas, " + minutos + " minutos, " + seg + " segundos";
    }


    /**
     * Obtiene el creador.
     *
     * @return creador
     */
    public Usuario getCreador() {
        return creador;
    }


    /**
     * Modifica el creador.
     *
     * @param creador nuevo creador
     */
    public void setCreador(Usuario creador) {
        this.creador = creador;
    }


    /**
     * Obtiene el precio mínimo.
     *
     * @return precio mínimo
     */
    public double getPrecioMinimo() {
        return precioMinimo;
    }


    /**
     * Modifica el precio mínimo.
     *
     * @param precioMinimo nuevo precio
     */
    public void setPrecioMinimo(double precioMinimo) {
        this.precioMinimo = precioMinimo;
    }


    /**
     * Obtiene los objetos subastados.
     *
     * @return lista de objetos
     */
    public ArrayList<Objeto> getObjetosSubastados() {
        return objetosSubastados;
    }


    /**
     * Agrega un objeto a la subasta.
     *
     * @param objeto objeto a agregar
     */
    public void agregarObjeto(Objeto objeto){
        objetosSubastados.add(objeto);
    }


    /**
     * Obtiene las ofertas registradas.
     *
     * @return lista de ofertas
     */
    public ArrayList<Oferta> getOfertas() {
        return ofertas;
    }


    /**
     * Obtiene el estado textual.
     *
     * @return estado en texto
     */
    public String getEstado() {
        switch(estado){
            case 1:
                return "Activo";
            case 2:
                return "Finalizada";
            case 3:
                return "Cerrada";
            case 4:
                return "Cancelada";
            default:
                return "";
        }
    }


    /**
     * Modifica el estado interno.
     *
     * @param estado nuevo estado
     */
    public void setEstado(int estado) {
        this.estado = estado;
    }


    /**
     * Obtiene el moderador.
     *
     * @return moderador
     */
    public Usuario getModerador() {
        return moderador;
    }


    /**
     * Modifica el moderador.
     *
     * @param moderador nuevo moderador
     */
    public void setModerador(Usuario moderador) {
        this.moderador = moderador;
    }


    /**
     * Obtiene la oferta mayor.
     *
     * @return oferta mayor
     */
    public Oferta getOfertaMayor() {
        return ofertaMayor;
    }


    /**
     * Modifica la oferta mayor.
     *
     * @param ofertaMayor nueva oferta mayor
     */
    public void setOfertaMayor(Oferta ofertaMayor) {
        this.ofertaMayor = ofertaMayor;
    }


    /**
     * Obtiene usuarios bloqueados.
     *
     * @return lista bloqueados
     */
    public ArrayList<Usuario> getUsuariosBloqueados() {
        return usuariosBloqueados;
    }


    //------------------------------------------------------------------------------------------------------------------
    //OTROS METODOS
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Agrega un usuario a la lista de bloqueados.
     *
     * @param u usuario bloqueado
     */
    //AGREGAR USUARIO BLOQUEADO
    public void agregarUsuarioBloqueado(Usuario u){
        usuariosBloqueados.add(u);
    }


    /**
     * Crea una nueva oferta y la registra en la subasta.
     *
     * Aplica composición al instanciar Oferta internamente.
     *
     * @param oferente usuario oferente
     * @param precioOfertado monto ofertado
     */
    //CREAR OFERTA //todo: COMPOSICION 1
    public void crearOferta (Usuario oferente, double precioOfertado){
        Oferta o = new Oferta(oferente, precioOfertado);
        ofertas.add(o);


        //Mantener coherencia de oferta mayor
        if (ofertaMayor == null || o.getPrecioOfertado() > ofertaMayor.getPrecioOfertado()){
            ofertaMayor = o;
        }
    }


    //------------------------------------------------------------------------------------------------------------------
    //TOSTRING
    //------------------------------------------------------------------------------------------------------------------


    /**
     * Devuelve representación textual de la subasta.
     *
     * @return datos completos
     */
    @Override
    public String toString() {


        String datosOfertaMayor;
        if (ofertaMayor == null){
            datosOfertaMayor = "No hay oferta mayor";
        } else {
            datosOfertaMayor = "ID Oferta: " + ofertaMayor.getId() +
                    ", Monto: " + ofertaMayor.getPrecioOfertado();
        }


        return "\n--- SUBASTA ---" +
                "\nID: " + id +
                "\nCategoria: " + categoria +
                "\nFecha Vencimiento: " + fechaVencimiento +
                "\nTiempo Restante: " + getTiempoRestante() +
                "\nCreador: " + (creador != null ? creador.getNombreCompleto() : "N/A") +
                "\nPuntuacion Creador: " + puntuacionCreador +
                "\nPrecio Minimo: " + precioMinimo +
                "\nObjetos: " + (objetosSubastados != null ? objetosSubastados.size() : 0) +
                "\nOfertas: " + (ofertas != null ? ofertas.size() : 0) +
                "\nOferta Mayor: " + datosOfertaMayor +
                "\nEstado: " + getEstado() +
                "\nModerador: " + (moderador != null ? moderador.getNombreCompleto() : "N/A") +
                "\nUsuarios Bloqueados: " + (usuariosBloqueados != null ? usuariosBloqueados.size() : 0) +
                "\n----------------";
    }

    public void setId(int id) {
        this.id = id;
    }
}