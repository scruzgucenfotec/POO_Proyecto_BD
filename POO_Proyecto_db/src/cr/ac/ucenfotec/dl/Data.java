package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.bl.Entities.Subasta.Subasta;
import cr.ac.ucenfotec.bl.Entities.Orden.Orden;
import cr.ac.ucenfotec.bl.Entities.Usuario.Usuario;

import java.util.*;

/**
 * Clase encargada de almacenar y administrar los datos principales
 * del sistema en memoria.
 *
 * Esta entidad funciona como repositorio simple para usuarios,
 * subastas, órdenes y categorías registradas.
 *
 * Conceptos de Programación Orientada a Objetos aplicados:
 *
 * - Encapsulamiento: mantiene colecciones internas accesibles mediante métodos.
 * - Abstracción: centraliza el manejo de datos del sistema.
 * - Poliformismo: almacena distintos tipos de Usuario bajo una referencia común.
 *
 * Esta clase pertenece a la capa de datos (dl), utilizada para persistencia
 * temporal durante la ejecución del programa.
 */
public class Data {

    /**
     * Lista de usuarios registrados.
     */
    ArrayList<Usuario> usuarios;

    /**
     * Lista de subastas registradas.
     */
    ArrayList<Subasta> subastas;

    /**
     * Lista de órdenes registradas.
     */
    ArrayList<Orden> ordenes;

    /**
     * Lista de categorías disponibles para subastas.
     */
    ArrayList<String> categoriasSubastas;

    /**
     * Constructor principal.
     *
     * Inicializa todas las estructuras de almacenamiento.
     */
    public Data(){
        usuarios = new ArrayList<>();
        subastas = new ArrayList<>();
        ordenes = new ArrayList<>();
        categoriasSubastas = new ArrayList<>();
    }

    //todo: EQUALS 2
    //--------------------------------------------------------------------------------------------------
    // REGISTROS
    //--------------------------------------------------------------------------------------------------

    /**
     * Registra un usuario si no es nulo y no existe previamente.
     *
     * La validación de duplicados depende del método equals().
     *
     * @param u usuario a registrar
     */
    public void registrarUsuario(Usuario u) {
        if (u != null && !usuarios.contains(u)) {
            usuarios.add(u);
        }
    }

    /**
     * Registra una subasta si no es nula y no existe previamente.
     *
     * @param s subasta a registrar
     */
    public void registrarSubasta(Subasta s){
        if (s != null && !subastas.contains(s)) {
            subastas.add(s);
        }
    }

    /**
     * Registra una orden si no es nula y no existe previamente.
     *
     * @param o orden a registrar
     */
    public void registrarOrden(Orden o){
        if (o != null && !ordenes.contains(o)) {
            ordenes.add(o);
        }
    }

    /**
     * Registra una categoría válida si no existe previamente.
     *
     * No acepta valores nulos ni vacíos.
     *
     * @param c categoría a registrar
     */
    public void registrarCategoriaSubasta(String c){
        if (c != null && !c.trim().isEmpty() && !categoriasSubastas.contains(c)) {
            categoriasSubastas.add(c);
        }
    }

    //--------------------------------------------------------------------------------------------------
    // GETTERS (PROTEGIDOS)
    //--------------------------------------------------------------------------------------------------

    /**
     * Obtiene la lista de usuarios.
     *
     * @return usuarios registrados
     */
    public ArrayList<Usuario> getUsuarios(){
        return usuarios;
    }

    /**
     * Obtiene la lista de subastas.
     *
     * @return subastas registradas
     */
    public ArrayList<Subasta> getSubastas(){
        return subastas;
    }

    /**
     * Obtiene la lista de órdenes.
     *
     * @return órdenes registradas
     */
    public ArrayList<Orden> getOrdenes(){
        return ordenes;
    }

    /**
     * Obtiene las categorías de subastas.
     *
     * @return categorías registradas
     */
    public ArrayList<String> getCategoriasSubastas(){
        return categoriasSubastas;
    }
}