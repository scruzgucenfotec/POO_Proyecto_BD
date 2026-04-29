package cr.ac.ucenfotec.bl.Logic;
import cr.ac.ucenfotec.AccesoBD;
import cr.ac.ucenfotec.bl.Entities.Subasta.Subasta;
import cr.ac.ucenfotec.bl.Entities.Usuario.Administrador;
import cr.ac.ucenfotec.bl.Entities.Usuario.Coleccionista;
import cr.ac.ucenfotec.bl.Entities.Usuario.Usuario;
import cr.ac.ucenfotec.bl.Entities.Objeto.Objeto;
import cr.ac.ucenfotec.bl.Entities.Oferta.Oferta;
import cr.ac.ucenfotec.bl.Entities.Orden.Orden;
import cr.ac.ucenfotec.bl.Entities.Usuario.Vendedor;
import cr.ac.ucenfotec.dl.dao.*;
import cr.ac.ucenfotec.dl.Data;

import java.time.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * Clase Service que actúa como fachada y capa de lógica de negocio del sistema de subastas.
 *
 * Esta clase es el componente central que orquesta todas las operaciones del negocio,
 * actuando como intermediario entre la capa de presentación (UI) y la capa de datos (Data).
 * Contiene toda la lógica de negocio, validaciones y reglas del sistema de subastas.
 *
 * Responsabilidades principales:
 * - Gestionar el ciclo de vida de usuarios (registro, autenticación, modificación)
 * - Administrar subastas (creación, consulta, finalización, cancelación)
 * - Procesar ofertas y determinar ganadores
 * - Asignar moderadores aleatoriamente a las subastas
 * - Validar reglas de negocio (edades, duplicados, estados de subastas)
 * - Gestionar temporizadores concurrentes para el vencimiento de subastas
 * - Procesar órdenes de adjudicación de objetos
 *
 * Arquitectura: Pertenece a la capa de lógica de negocio (BL - Business Logic)
 * siguiendo una arquitectura por capas. Actúa como fachada que simplifica la
 * interacción con el sistema para la capa de presentación.
 *
 * Principios POO aplicados:
 * - Encapsulamiento: Los atributos son privados con métodos de acceso controlados
 * - Abstracción: Oculta la complejidad de persistencia y reglas de negocio
 * - Composición: Contiene una instancia de Data y colecciones como objetosTemp
 * - Cohesión: Métodos organizados por funcionalidad en secciones claras
 * - Separación por capas: No contiene lógica de presentación ni acceso directo a BD
 *
 * - Depende de Data para la persistencia de datos
 * - Gestiona entidades: Usuario, Subasta, Objeto, Oferta, Orden
 * - Es utilizada por la capa de presentación (Main)
 *
 * @author Sebastián Cruz González
 * @version 1.0
 * @see Data
 * @see Usuario
 * @see Subasta
 * @since 2026
 */
public class Service {

    /**
     * Instancia de la capa de datos para persistencia de la información.
     * Maneja almacenamiento y recuperación de usuarios, subastas, categorías y órdenes.
     */
    private UsuarioDAO usuarioDAO;
    private SubastaDAO subastaDAO;
    private OfertaDAO ofertaDAO;
    private OrdenDAO ordenDAO;
    private CategoriaSubastaDAO categoriaSubastaDAO;

    /**
     * Usuario actualmente autenticado en el sistema.
     * Almacena la referencia al usuario que ha iniciado sesión exitosamente.
     */
    private Usuario usuarioSesion;

    /**
     * Usuario utilizado para asignar como creador a una subasta.
     * Puede ser un coleccionista o vendedor que crea una nueva subasta.
     */
    private Usuario usuarioCreador;

    /**
     * Vendedor temporal creado para registrar subastas sin cuenta previa.
     * Permite registro ágil de vendedores ocasionales.
     */
    private Vendedor vendedorTemporalSubasta;

    /**
     * ArrayList temporal de objetos antes de crear subasta.
     * Acumula los objetos que serán incluidos en la subasta antes de su creación definitiva.
     */
    private final ArrayList<Objeto> objetosTemp = new ArrayList<>();

    /**
     * Constructor por defecto que inicializa la capa de datos.
     */
    public Service(AccesoBD accesoBD){
        usuarioDAO = new UsuarioDAO(accesoBD);
        subastaDAO = new SubastaDAO(accesoBD);
        ofertaDAO = new OfertaDAO();
        ordenDAO = new OrdenDAO();
    }

    /**
     * Inicializa la instancia de Data si aún no ha sido creada.
     * Implementa patrón de inicialización diferida (lazy initialization).
     */
    //public void setDb(){
      //  if (db == null){
          //  db = new Data();
        //}
    //}

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE ACCESO
    //------------------------------------------------------------------------------------------------------------------

    /**
     * Verifica si debe registrarse un administrador en el sistema.
     *
     * @return true si no existe ningún administrador registrado, false en caso contrario
     */
    public boolean debeRegistrarAdmin(){
        return !verificarExisteAdmin();
    }

    /**
     * Determina si el usuario actual puede visualizar subastas vigentes.
     *
     * @return true si hay sesión iniciada y el usuario tiene permiso para ver subastas vigentes
     */
    public boolean puedeVerSubastasVigentes(){
        return verificarSesionIniciada() && usuarioSesion.puedeVerSubastasVigentes();
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE ACTIVAR Y DESACTIVAR USUARIOS
    //------------------------------------------------------------------------------------------------------------------

    //ACTIVAR USUARIO
    /**
     * Activa un usuario del sistema por su número de identificación.
     * Un usuario activo puede participar en subastas y realizar operaciones.
     *
     * @param id Número de identificación del usuario a activar
     */
    public void activarUsuario(int id){
        for (Usuario u : usuarioDAO.listar()){
            if (u.getIdentificacion() == id){
                u.setActivo(true);
            }
        }
    }

    //DESACTIVAR USUARIO
    /**
     * Desactiva un usuario del sistema por su número de identificación.
     * Un usuario desactivado no puede participar en subastas.
     *
     * @param id Número de identificación del usuario a desactivar
     */
    public void desactivarUsuario(int id){
        for (Usuario u : usuarioDAO.listar()){
            if (u.getIdentificacion() == id){
                u.setActivo(false);
            }
        }
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE AGREGAR
    //------------------------------------------------------------------------------------------------------------------

    //AGREGAR INTERES
    /**
     * Agrega una subasta a la lista de intereses del usuario en sesión.
     *
     * @param idSubasta Identificador de la subasta a agregar como interés
     */
    public void agregarInteres(int idSubasta){

        if (usuarioSesion == null){
            return;
        }

        if (verificarInteresRepetido(idSubasta)){
            return;
        }

        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){
                usuarioSesion.agregarInteres(s);
                break;
            }
        }
    }

    //AGREGAR OBJETO SUBASTA COLECCIONISTA
    /**
     * Agrega un objeto de la colección del coleccionista al registro temporal de la subasta.
     * El objeto se toma de la colección existente del usuario autenticado.
     *
     * @param idObjeto Identificador del objeto a agregar a la subasta temporal
     */
    public void agregarObjetoSubastaColeccionista(int idObjeto){
        if (usuarioSesion == null){
            return;
        }
        if (verificarObjetoRepetido(idObjeto)){
            return;
        }

        for (Objeto o : usuarioSesion.getColeccion()){
            if (o.getId() == idObjeto){
                objetosTemp.add(o);
            }
        }
    }

    //AGREGAR OBJETO SUBASTA VENDEDOR
    /**
     * Crea y agrega un nuevo objeto al registro temporal de la subasta para un vendedor.
     * A diferencia del coleccionista, el vendedor crea objetos nuevos en el momento.
     *
     * @param nombre Nombre del objeto
     * @param descripcion Descripción detallada del objeto
     * @param estado Estado del objeto (1: Nuevo, 2: Usado, 3: Antiguo sin abrir)
     * @param fechaCompra Fecha de compra del objeto
     */
    public void agregarObjetoSubastaVendedor(String nombre, String descripcion, int estado, LocalDate fechaCompra){
        Objeto o = new Objeto(nombre, descripcion, estado, fechaCompra);
        objetosTemp.add(o); // se acumulan objetos antes de crear subasta final
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE ASGINAR
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Asigna el creador de la subasta buscándolo por su correo electrónico.
     *
     * @param correo Correo electrónico del usuario que será asignado como creador
     */
    public void asignarCreadorSubasta(String correo){
        for (Usuario u : usuarioDAO.listar()){
            if (u.getCorreo().equals(correo));
            usuarioCreador = u;
        }
    }

    //ASIGNAR PRECIO MAYOR
    /**
     * Determina y asigna la oferta con mayor monto a la subasta especificada.
     * Recorre todas las ofertas de la subasta y guarda la de mayor valor.
     *
     * @param idSubasta Identificador de la subasta a procesar
     * @return Monto de la oferta más alta, o -1 si la subasta no existe o no tiene ofertas
     */
    public double asignarOfertaMayor(int idSubasta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){
                double mayor = -1;

                for (Oferta o : s.getOfertas()){
                    if (o.getPrecioOfertado() > mayor){
                        mayor = o.getPrecioOfertado();
                        s.setOfertaMayor(o);  // guardar en la subasta
                    }
                }
                return mayor;
            }
        }
        return -1;
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE BUSCAR
    //------------------------------------------------------------------------------------------------------------------

    //BUSCAR VENDEDOR POR CORREO
    /**
     * Busca y retorna un vendedor por su correo electrónico.
     *
     * @param correo Correo electrónico del vendedor a buscar
     * @return Instancia de Vendedor si se encuentra, null en caso contrario
     */
    public Vendedor buscarVendedorPorCorreo(String correo) {

        for (Usuario u : usuarioDAO.listar()) {
            if (u.esVendedor()) {
                Vendedor v = (Vendedor) u;

                if (v.getCorreo().equalsIgnoreCase(correo)) {
                    return v;
                }
            }
        }
        return null;
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE INICIAR Y CERRAR SESION
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Autentica un usuario en el sistema.
     *
     * Flujo de validación:
     * 1. Verifica que no haya una sesión activa
     * 2. Busca usuario por identificación y contraseña
     * 3. Si es exitoso, establece el usuario en sesión
     *
     * @param identificacion Número de identificación del usuario
     * @param clave Contraseña del usuario
     * @return Mensaje de bienvenida si es exitoso, mensaje de error en caso contrario
     */
    public String iniciarSesion(int identificacion, String clave){

        if (verificarSesionIniciada()){
            return "Ya hay un usuario ingresado en el sistema.";
        }

        for (Usuario u : usuarioDAO.listar()){
            if(u.getIdentificacion() == identificacion && u.getClave().equals(clave)){
                usuarioSesion = u;
                return "Bienvenido, " + u.getNombreCompleto();
            }
        }
        return "Credenciales incorrectas.";
    }

    /**
     * Cierra la sesión actual del usuario si existe.
     */
    public void cerrarSesion(){
        if (usuarioSesion != null){
            usuarioSesion = null;
        }
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE INICIAR TEMPORIZADOR
    //------------------------------------------------------------------------------------------------------------------

    /**
     * Inicia un temporizador concurrente para monitorear el vencimiento de una subasta.
     *
     * Utiliza un hilo separado que verifica periódicamente el tiempo restante de la subasta.
     * Cuando la subasta finaliza, determina automáticamente al ganador y envía notificación.
     * Este método implementa concurrencia para manejar múltiples subastas simultáneamente.
     *
     * @param s Subasta a la que se le asignará el temporizador
     */
    public void iniciarTemporizador(Subasta s){

        Thread t = new Thread(new Runnable() {
            public void run() {

                while (true){

                    if (s.getEstado().equals("Cerrada")){
                        break;
                    }

                    String tiempo = (s.getTiempoRestante());

                    if (tiempo.equals("Subasta finalizada")){

                        if (s.getEstado().equals("Cancelada")){
                            break;
                        }

                        s.setEstado(2);

                        Usuario ganador = obtenerGanador(s.getId());

                        // buscar oferta más alta
                        if (ganador != null) {
                            insertarCorreo(ganador,
                                    "Has ganado la subasta",
                                    "Ganaste la subasta ID: " + s.getId());
                        }
                        break;
                    }
                    try {
                        Thread.sleep(1000); // polling cada 1 segundo del estado de subasta
                    } catch (InterruptedException e) {
                    }
                }
            }
        });
        t.start(); // ejecución concurrente del temporizador
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE INGRESAR
    //------------------------------------------------------------------------------------------------------------------

    /**
     * Verifica si el texto ingresado es "ACEPTAR" (insensible a mayúsculas/minúsculas).
     * Utilizado para confirmar acciones críticas como adjudicación de objetos.
     *
     * @param ingresar Texto ingresado por el usuario
     * @return true si el texto es "ACEPTAR", false en caso contrario
     */
    public boolean ingresarAceptar(String ingresar){
        return ingresar.equalsIgnoreCase("ACEPTAR");
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE INSERTAR
    //------------------------------------------------------------------------------------------------------------------

    //INSERTAR CATEGORIA SUBASTA
    /**
     * Registra una nueva categoría de subasta en el sistema.
     * La categoría se almacena en mayúsculas para estandarización.
     *
     * @param categoria Nombre de la categoría a registrar
     */
    public void insertarCategoriaSubasta(String categoria){
        categoriaSubastaDAO.insertar(categoria.toUpperCase());
    }

    //INSERTAR CORREO
    /**
     * Crea y almacena un correo electrónico en la bandeja del usuario especificado.
     *
     * @param usuario Usuario destinatario del correo
     * @param asunto Asunto del mensaje
     * @param descripcion Cuerpo o descripción del mensaje
     */
    public void insertarCorreo(Usuario usuario, String asunto, String descripcion){
        usuario.crearCorreo(asunto, descripcion);
    }

    //INSERTAR OFERTA
    /**
     * Registra una nueva oferta en una subasta para el usuario actual.
     *
     * Validaciones:
     * - Verifica sesión iniciada
     * - Comprueba que la subasta no esté finalizada
     * - Valida que el oferente no esté bloqueado
     *
     * @param idSubasta Identificador de la subasta donde se realiza la oferta
     * @param monto Monto ofertado
     */
    public void insertarOferta(int idSubasta, double monto){

        if (usuarioSesion == null){
            return;
        }

        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){

                if (s.getEstado().equals("Finalizada")){
                    return;
                }

                if (verificarOferenteBloqueado(idSubasta)){
                    return;
                }

                //todo: COMPOSICION 2
                s.crearOferta(usuarioSesion, monto);
                asignarOfertaMayor(idSubasta);
            }
        }
    }

    //INSERTAR SUBASTA
    /**
     * Registra una nueva subasta en el sistema.
     *
     * Flujo general:
     * 1. Selecciona un moderador aleatorio
     * 2. Crea la subasta con los parámetros especificados
     * 3. Notifica al moderador por correo
     * 4. Agrega los objetos temporales registrados
     * 5. Inicia el temporizador de vencimiento
     * 6. Limpia los objetos temporales
     *
     * @param categoria Categoría de la subasta
     * @param fechaVencimiento Fecha y hora de expiración de la subasta
     * @param precioMinimo Monto mínimo para participar en la subasta
     */
    public void insertarSubasta(String categoria, LocalDateTime fechaVencimiento, double precioMinimo){

        Usuario moderador = seleccionarModerador(usuarioCreador);
        Subasta s = new Subasta(categoria, fechaVencimiento, usuarioCreador, precioMinimo, moderador);

        if (moderador != null) {
            insertarCorreo(moderador,
                    "Nueva subasta asignada",
                    "Has sido seleccionado como moderador de la subasta ID#" + s.getId());
        }

        for (Objeto o : objetosTemp) {
            s.agregarObjeto(o);
        }

        subastaDAO.insertar(s);
        iniciarTemporizador(s);
        limpiarObjetosTemp();
    }

    //INSERTAR USUARIO ADMIN
    /**
     * Registra un nuevo administrador en el sistema.
     *
     * Validaciones:
     * - Identificación única
     * - Correo único
     * - Mayoría de edad
     *
     * @param nombre Nombre completo del administrador
     * @param identificacion Número de identificación
     * @param fechaNacimiento Fecha de nacimiento
     * @param clave Contraseña
     * @param correo Correo electrónico
     * @return Mensaje indicando éxito o error del registro
     */
    public String insertarAdmin(String nombre, int identificacion, LocalDate fechaNacimiento, String clave, String correo) {

        String resultado = resultadoRegistroUsuario(identificacion, correo, fechaNacimiento);

        if (!resultado.equals("OK")){
            return resultado;
        }

        Usuario a = new Administrador(nombre, identificacion, fechaNacimiento, clave, correo);
        usuarioDAO.insertar(a);

        return "Administrador registrado correctamente.";
    }

    //INSERTAR USUARIO COLECCIONISTA
    /**
     * Registra un nuevo coleccionista en el sistema.
     *
     * Validaciones:
     * - Identificación única
     * - Correo único
     * - Mayoría de edad
     *
     * @param nombre Nombre completo del coleccionista
     * @param identificacion Número de identificación
     * @param fechaNacimiento Fecha de nacimiento
     * @param clave Contraseña
     * @param correo Correo electrónico
     * @param direccion Dirección física (se almacena en mayúsculas)
     * @return Mensaje indicando éxito o error del registro
     */
    public String insertarColeccionista(String nombre, int identificacion, LocalDate fechaNacimiento, String clave, String correo, String direccion){

        String resultado = resultadoRegistroUsuario(identificacion, correo, fechaNacimiento);

        if (!resultado.equals("OK")){ return resultado; }

        Coleccionista c = new Coleccionista(nombre, identificacion, fechaNacimiento, clave, correo, direccion.toUpperCase());
        usuarioDAO.insertar(c);

        return "Coleccionista registrado correctamente.";
    }

    //INSERTAR USUARIO VENDEDOR
    /**
     * Registra un nuevo vendedor en el sistema.
     *
     * Validaciones:
     * - Identificación única
     * - Correo único
     * - Mayoría de edad
     *
     * @param nombre Nombre completo del vendedor
     * @param identificacion Número de identificación
     * @param fechaNacimiento Fecha de nacimiento
     * @param clave Contraseña
     * @param correo Correo electrónico
     * @param direccion Dirección física (se almacena en mayúsculas)
     * @return Mensaje indicando éxito o error del registro
     */
    public String insertarVendedor(String nombre, int identificacion, LocalDate fechaNacimiento, String clave, String correo, String direccion) {

        String resultado = resultadoRegistroUsuario(identificacion, correo, fechaNacimiento);

        if (!resultado.equals("OK")){ return resultado; }

        Vendedor v = new Vendedor(nombre, identificacion, fechaNacimiento, clave, correo, direccion.toUpperCase());
        usuarioDAO.insertar(v);

        return "Vendedor registrado correctamente.";
    }

    /**
     * Registra un vendedor temporal para permitir la creación de subastas sin cuenta completa.
     *
     * @param nombre Nombre del vendedor temporal
     * @param correo Correo electrónico
     * @param direccion Dirección física
     * @return Mensaje confirmando la creación del vendedor temporal
     */
    public String insertarVendedorTemporal(String nombre, String correo, String direccion) {

        vendedorTemporalSubasta = new Vendedor(nombre, correo, direccion);
        usuarioDAO.insertar(vendedorTemporalSubasta);
        return "Vendedor temporal creado para la subasta.";
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE LIMPIAR
    //------------------------------------------------------------------------------------------------------------------

    /**
     * Limpia el ArrayList temporal de objetos.
     * Se utiliza después de que una subasta ha sido creada exitosamente.
     */
    public void limpiarObjetosTemp(){
        objetosTemp.clear();
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE LISTAR
    //------------------------------------------------------------------------------------------------------------------

    //LISTAR CATEGORIAS SUBASTAS
    /**
     * Obtiene una lista con todas las categorías de subastas registradas.
     *
     * @return ArrayList de strings con las categorías, cada una precedida por un salto de línea
     */
    public ArrayList<String> listarCategoriasSubastas(){
        ArrayList<String> lista = new ArrayList<>();

        if (categoriaSubastaDAO.listar().size() > 0){
            for (String c : categoriaSubastaDAO.listar()){
                lista.add("\n" + c);
            }
        } else {
            lista.add("No hay categorias registradas.");
        }
        return lista;
    }

    //LISTAR COLECCION
    /**
     * Obtiene la lista de objetos en la colección del usuario actual.
     *
     * @return ArrayList de strings con la representación de los objetos de la colección
     */
    public ArrayList<String> listarColeccion(){

        ArrayList<String> lista = new ArrayList<>();

        if (usuarioSesion != null){
            if (!usuarioSesion.getColeccion().isEmpty()){
                for (int i = 0; i < usuarioSesion.getColeccion().size(); i++){
                    lista.add((i+1) + ". " + usuarioSesion.getColeccion().get(i));
                }
            } else {
                lista.add("No hay objetos en la colección.");
            }
        }
        return lista;
    }

    //LISTAR CORREOS
    /**
     * Obtiene la lista de correos del usuario actual.
     *
     * @return String con los correos del usuario o mensaje de error si no hay sesión o correos
     */
    public String listarCorreos(){

        if (usuarioSesion == null){
            return "Debe iniciar sesión.";
        }

        if (usuarioSesion.getCorreos().isEmpty()){
            return "No hay correos.";
        }

        return usuarioSesion.getCorreos().toString();
    }

    //LISTAR DATOS ADMIN
    /**
     * Obtiene un reporte completo del sistema para el administrador.
     * Incluye usuarios, categorías, subastas y órdenes.
     * Esta operación solo está disponible para administradores autenticados.
     *
     * @return ArrayList de strings con todos los datos del sistema
     */
    public ArrayList<String> listarDatosAdmin() {

        ArrayList<String> lista = new ArrayList<>();

        // Validación de sesión
        if (!verificarSesionIniciada()) {
            lista.add("Debe iniciar sesión.");
            return lista;
        }

        // Validación de rol
        if (!verificarEsAdmin()) {
            lista.add("Solo el administrador puede acceder a estos datos.");
            return lista;
        }

        // ---------------- USUARIOS ----------------
        lista.add("--DATOS DE USUARIOS--");
        lista.addAll(listarUsuarios());

        // ---------------- CATEGORÍAS ----------------
        lista.add("--DATOS DE CATEGORIAS--");
        lista.addAll(listarCategoriasSubastas());

        // ---------------- SUBASTAS ----------------
        lista.add("--DATOS DE SUBASTAS--");
        lista.addAll(listarSubasta());

        // ---------------- ÓRDENES ----------------
        lista.add("--DATOS DE ORDENES--");
        lista.addAll(listarOrdenes());

        return lista;
    }

    //LISTAR OFERTAS
    /**
     * Obtiene las ofertas de las subastas donde el usuario actual es moderador.
     *
     * @return ArrayList de strings con las representaciones de las ofertas
     */
    public ArrayList<String> listarOfertas(){

        ArrayList<String> lista = new ArrayList<>();

        if (usuarioSesion == null){
            return lista;
        }

        for (Subasta s : subastaDAO.listar()){

            if (s.getModerador() != null &&
                    usuarioSesion.getIdentificacion() == s.getModerador().getIdentificacion()){
                lista.add(s.getOfertas().toString());
            }
        }
        return lista;
    }

    //LISTAR ORDENES
    /**
     * Obtiene todas las órdenes de adjudicación registradas en el sistema.
     *
     * @return ArrayList de strings con las representaciones de las órdenes
     */
    public ArrayList<String> listarOrdenes(){

        ArrayList<String> lista = new ArrayList<>();

        if (ordenDAO.listar().isEmpty()){
            lista.add("No hay ordenes registradas.");
            return lista;
        }

        for (Orden o : ordenDAO.listar()){
            lista.add(o.toString());
        }

        return lista;
    }

    //LISTAR SUBASTAS
    /**
     * Obtiene las subastas que el usuario actual tiene permiso para visualizar.
     *
     * @return ArrayList de strings con las representaciones de las subastas
     */
    public ArrayList<String> listarSubasta(){

        ArrayList<String> lista = new ArrayList<>();

        if (usuarioSesion == null){
            lista.add("Debe iniciar sesión.");
            return lista;
        }

        for (Subasta s : subastaDAO.listar()) {
            if (usuarioSesion.puedeVerSubasta(s)) {
                lista.add(s.toString());
            }
        }

        if (lista.isEmpty()){
            lista.add("No hay subastas disponibles.");
        }
        return lista;
    }

    //LISTAR SUBASTAS VIGENTES
    /**
     * Obtiene todas las subastas en estado activo.
     *
     * @return ArrayList de strings con las representaciones de las subastas vigentes
     */
    public ArrayList<String> listarSubastasVigentes(){

        ArrayList<String> lista = new ArrayList<>();

        for (Subasta s : subastaDAO.listar()){
            if (s.getEstado().equals("Activo")){
                lista.add(s.toString());
            }
        }
        return lista;
    }

    //LISTAR USUARIOS
    /**
     * Obtiene la lista de todos los usuarios registrados en el sistema.
     *
     * @return ArrayList de strings con las representaciones de todos los usuarios
     */
    public ArrayList<String> listarUsuarios(){
        ArrayList<String> lista = new ArrayList<>();

        if (usuarioDAO.listar().isEmpty()){
            lista.add("No hay usuarios registrados en el sistema.");
            return lista;
        }

        for (Usuario u : usuarioDAO.listar()){
            lista.add(u.toString());
        }

        return lista;
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE MODIFICAR
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Modifica el correo electrónico del usuario actual.
     *
     * @param correo Nuevo correo electrónico
     */
    public void modificarCorreo(String correo){
        if (usuarioSesion == null) { return; }
        usuarioSesion.setCorreo(correo);
    }

    /**
     * Modifica la contraseña del usuario actual.
     *
     * @param clave Nueva contraseña
     */
    public void modificarClave(String clave){
        if (usuarioSesion == null) { return; }
        usuarioSesion.setClave(clave);
    }

    /**
     * Modifica la dirección del usuario actual.
     * Los administradores no tienen dirección asociada.
     *
     * @param direccion Nueva dirección
     */
    public void modificarDireccion(String direccion){
        if (usuarioSesion == null) { return; }
        usuarioSesion.modificarDireccion(direccion);
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE OBTENER
    //------------------------------------------------------------------------------------------------------------------

    //OBTENER GANADOR
    /**
     * Determina el usuario ganador de una subasta.
     * El ganador es quien realizó la oferta con mayor monto.
     *
     * @param idSubasta Identificador de la subasta
     * @return Usuario ganador, o null si la subasta no tiene ofertas
     */
    public Usuario obtenerGanador(int idSubasta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){

                double mayor = -1;
                Usuario ganador = null;

                for (Oferta o : s.getOfertas()){
                    if (o.getPrecioOfertado() > mayor){
                        mayor = o.getPrecioOfertado();
                        ganador = o.getOferente();
                    }
                }
                return ganador;
            }
        }
        return null;
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE PROCESOS
    //------------------------------------------------------------------------------------------------------------------

    //PROCESO ORDEN
    /**
     * Procesa la adjudicación de objetos al ganador de una subasta.
     *
     * Flujo:
     * 1. Localiza la subasta por ID
     * 2. Determina el ganador por la oferta más alta
     * 3. Aplica procesamiento polimórfico a ganador y creador
     * 4. Crea una orden de adjudicación
     * 5. Actualiza el estado de la subasta
     *
     * Aplica polimorfismo y ligado dinámico, ya que los métodos
     * procesarComoGanador() y procesarComoCreador() se ejecutan
     * según el tipo real del objeto Usuario en tiempo de ejecución
     * (por ejemplo: Coleccionista, Vendedor o Administrador).
     *
     * @param idSubasta Identificador de la subasta a procesar
     */
    public void procesoOrden(int idSubasta){

        Subasta s = null;

        for (Subasta sub : subastaDAO.listar()){
            if (sub.getId() == idSubasta){
                s = sub;
                break;
            }
        }

        if (s == null){
            return;
        }

        Usuario ganador = null;
        double mayor = -1;

        for (Oferta o : s.getOfertas()){
            if (o.getPrecioOfertado() > mayor){
                mayor = o.getPrecioOfertado();
                ganador = o.getOferente();
            }
        }

        if (ganador == null){
            return;
        }

        // todo: POLIMORFISMO Y LIGADO DINAMICO GANADOR Y CREADOR
        ganador.procesarComoGanador(s);
        s.getCreador().procesarComoCreador(s);

        Orden orden = new Orden(ganador, LocalDateTime.now(), s.getObjetosSubastados(), mayor);

        ordenDAO.insertar(orden);
        s.setEstado(3);
    }

    //PROCESO MOD BLOQUEAR OFERENTE
    /**
     * Bloquea a un oferente en las subastas donde el usuario actual es moderador.
     *
     * @param id Identificación del oferente a bloquear
     */
    public void procesoModBloquearOferente(int id){
        for (Subasta s : subastaDAO.listar()){
            if (s.getModerador() != null &&
                    usuarioSesion.getIdentificacion() == s.getModerador().getIdentificacion()){

                for (Usuario u : usuarioDAO.listar()){
                    if (u.getIdentificacion() == id){

                        if (!s.getUsuariosBloqueados().contains(u)){
                            s.agregarUsuarioBloqueado(u);
                        }
                    }
                }
            }
        }
    }

    //PROCESO MOD CANCELAR SUBASTA
    /**
     * Cancela una subasta específica (operación de moderador).
     *
     * Validaciones:
     * - Sesión iniciada
     * - Usuario es moderador
     * - La subasta no está finalizada ni cerrada
     *
     * @param idSubasta Identificador de la subasta a cancelar
     * @return Mensaje indicando éxito o motivo de error
     */
    public String procesoModCancelarSubasta(int idSubasta){

        if (!verificarSesionIniciada()) {
            return "Debe iniciar sesión como moderador.";
        }

        if (!verificarModerador()){
            return "Solo los moderadores pueden bloquear participantes.";
        }

        if (verificarSubastaFinalizada(idSubasta)){
            return "No puedes cancelar una subasta finalizada.";
        }

        if (verificarSubastaCerrada(idSubasta)){
            return "No puedes cancelar una subasta cerrada.";
        }

        for (Subasta s : subastaDAO.listar()) {
            if (s.getId() == idSubasta) {

                s.setEstado(4);
            }
        }
        return "Subasta cancelada.";
    }

    //PROCESO MOD ELIMINAR OFERTA
    /**
     * Elimina una oferta específica de una subasta donde el usuario es moderador.
     *
     * @param idOferta Identificador de la oferta a eliminar
     */
    public void procesoModEliminarOferta(int idOferta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getModerador() != null &&
                    usuarioSesion.getIdentificacion() == s.getModerador().getIdentificacion()){
                for (int i = 0; i < s.getOfertas().size(); i++){
                    if (s.getOfertas().get(i).getId() == idOferta){
                        s.getOfertas().remove(i);
                        asignarOfertaMayor(s.getId()); //Recalcula ganador
                        break;
                    }
                }
            }
        }
    }

    //PROCESO VENDEDOR EXISTENTE
    /**
     * Procesa la existencia de un vendedor al querer registrar una subasta.
     *
     * @param correo Correo del vendedor
     * @param opcion Opción seleccionada (1: crear nueva cuenta, otro: usar existente)
     * @return Mensaje indicando la acción a realizar
     */
    public String procesoVendedorExistente(String correo, int opcion) {

        Vendedor v = buscarVendedorPorCorreo(correo);

        if (opcion == 1) {
            return "Debe registrarse como usuario nuevo.";
        }

        vendedorTemporalSubasta = v;
        return "Se utilizará el vendedor existente.";
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE RESULTADOS
    //------------------------------------------------------------------------------------------------------------------

    //RESULTADO ACTIVAR USUARIO
    /**
     * Valida y ejecuta la activación de un usuario.
     *
     * @param id Identificación del usuario a activar
     * @return Mensaje con el resultado de la operación
     */
    public String resultadoActivarUsuario(int id){

        if (!verificarSesionIniciada()){
            return "Debe iniciar sesion como administrador.";
        }

        if (!verificarEsAdmin()){
            return "Solo el administrador puede activar usuarios.";
        }

        if (verificarEsUsuarioSesion(id)){
            return "El administrador no puede activarse o desactivarse.";
        }

        if (!verificarExisteUsuario(id)){
            return "No existe el usuario en el sistema.";
        }

        if (verificarUsuarioActivado(id)){
            return "Este usuario ya está activado.";
        }

        activarUsuario(id);
        return "Usuario activado.";
    }

    //RESULTADO ADJUDICAR OBJETOS
    /**
     * Valida y ejecuta la adjudicación de objetos de una subasta.
     *
     * @param ingresar Texto de confirmación (debe ser "ACEPTAR")
     * @param idSubasta Identificador de la subasta
     * @return Mensaje con el resultado de la adjudicación
     */
    public String resultadoAdjudicarObjetos(String ingresar, int idSubasta){
        if (!ingresarAceptar(ingresar)) {
            return "Ingreso invalido.";
        }

        procesoOrden(idSubasta);
        return "Objetos adjudicados.";
    }

    //RESULTADO BLOQUEAR OFERENTE
    /**
     * Valida y ejecuta el bloqueo de un oferente por parte del moderador.
     *
     * @param idUsuario Identificación del usuario a bloquear
     * @return Mensaje con el resultado del bloqueo
     */
    public String resultadoBloquearOferente(int idUsuario) {

        if (!verificarSesionIniciada()) {
            return "Debe iniciar sesión como moderador.";
        }

        if (!verificarModerador()){
            return "Solo los moderadores pueden bloquear participantes.";
        }

        if (!verificarExisteUsuario(idUsuario)) {
            return "Usuario no encontrado.";
        }

        procesoModBloquearOferente(idUsuario);
        return "Usuario bloqueado de la subasta.";
    }

    //RESULTADO CANCELAR SUBASTA
    /**
     * Valida y ejecuta la cancelación de una subasta.
     *
     * @param opcion Opción seleccionada (1: cancelar, otro: no cancelar)
     * @param elegirSubasta Identificador de la subasta a cancelar
     * @return Mensaje con el resultado de la cancelación
     */
    public String resultadoCancelarSubasta(int opcion, int elegirSubasta){
        switch (opcion) {
            case 1:
                return procesoModCancelarSubasta(elegirSubasta);
            case 2:
                return "";
            default:
                return "Opcion invalida.";
        }
    }

    //RESULTADO CERRAR SESION
    /**
     * Valida y ejecuta el cierre de sesión.
     *
     * @return Mensaje con el resultado del cierre de sesión
     */
    public String resultadoCerrarSesion(){

        if (!verificarSesionIniciada()){
            return "No hay una sesión iniciada.";
        }

        cerrarSesion(); // reutiliza tu método existente
        return "Sesión cerrada correctamente.";
    }

    //RESULTADO DESACTIVAR USUARIO
    /**
     * Valida y ejecuta la desactivación de un usuario.
     *
     * @param id Identificación del usuario a desactivar
     * @return Mensaje con el resultado de la desactivación
     */
    public String resultadoDesactivarUsuario(int id){

        if (!verificarSesionIniciada()){
            return "Debe iniciar sesion como administrador.";
        }

        if (!verificarEsAdmin()){
            return "Solo el administrador puede desactivar usuarios.";
        }

        if (verificarEsUsuarioSesion(id)){
            return "El administrador no puede activarse o desactivarse.";
        }

        if (!verificarExisteUsuario(id)){
            return "No existe el usuario en el sistema.";
        }

        if (verificarUsuarioDesactivado(id)){
            return "Este usuario ya está desactivado.";
        }

        desactivarUsuario(id);
        return "Usuario desactivado.";
    }

    //RESULTADO ELIMINAR OFERTA
    /**
     * Valida y ejecuta la eliminación de una oferta.
     *
     * @param idOferta Identificador de la oferta a eliminar
     * @return Mensaje con el resultado de la eliminación
     */
    public String resultadoEliminarOferta(int idOferta) {

        if (!verificarSesionIniciada()) {
            return "Debe iniciar sesión como moderador.";
        }

        if (!verificarModerador()){
            return "Solo los moderadores pueden bloquear participantes.";
        }

        if (!verificarExisteOferta(idOferta)) {
            return "Oferta no encontrada.";
        }

        procesoModEliminarOferta(idOferta);
        return "Oferta eliminada.";
    }

    //RESULTADO EXISTE ADMIN
    /**
     * Verifica si existe un administrador registrado.
     *
     * @return Mensaje indicando si existe o no un administrador
     */
    public String resultadoExisteAdmin(){
        if (!verificarExisteAdmin()){
            return "No existe un administrador registrado en el sistema.";
        }
        return "Existe un administrador registrado en el sistema.";
    }

    //RESULTADO MODIFICAR CLAVE
    /**
     * Valida y ejecuta la modificación de contraseña.
     *
     * @param newClave Nueva contraseña
     * @return Mensaje con el resultado de la modificación
     */
    public String resultadoModificarClave(String newClave){
        if (validarClaveRepetida(newClave)) {
            return "No puede ingresar una clave igual a la actual.";
        }

        modificarClave(newClave);
        return "Clave modificada.";
    }

    //RESULTADO MODIFICAR CORREO
    /**
     * Valida y ejecuta la modificación de correo.
     *
     * @param newCorreo Nuevo correo electrónico
     * @return Mensaje con el resultado de la modificación
     */
    public String resultadoModificarCorreo(String newCorreo){
        if (validarCorreoRepetido(newCorreo)) {
            return "No puede ingresar un correo igual a la actual.";
        }

        modificarCorreo(newCorreo);
        return "Correo modificado.";
    }

    //RESULTADO MODIFICAR DIRECCION
    /**
     * Ejecuta la modificación de dirección (sin validaciones adicionales).
     *
     * @param newDireccion Nueva dirección
     * @return Mensaje confirmando la modificación
     */
    public String resultadoModificarDireccion(String newDireccion){
        modificarDireccion(newDireccion);
        return "Direccion modificada.";
    }

    //RESULTADO PARTICIPAR SUBASTA
    /**
     * Valida y ejecuta la participación en una subasta.
     * Realiza múltiples validaciones de reglas de negocio.
     *
     * @param idSubasta Identificador de la subasta
     * @param interes Indica si la subasta es de interés (1: Sí, 2: No)
     * @param opcionOferta Indica si se realiza oferta (1: Sí, 2: No)
     * @param monto Monto ofertado (si aplica)
     * @return Mensaje con el resultado de la participación
     */
    public String resultadoParticiparSubasta(int idSubasta, int interes, int opcionOferta, double monto) {

        // VALIDACIONES GENERALES
        if (!verificarSesionIniciada()) {
            return "Debe iniciar sesion como coleccionista.";
        }

        if (!verificarEsColeccionista()) {
            return "Solo los coleccionistas pueden ofertar.";
        }

        if (verificarUsuarioDesactivado()) {
            return "Su usuario debe estar activado.";
        }

        if (!verificarExistenSubastasRegistradas()) {
            return "No hay subastas registradas.";
        }

        // VALIDACIONES DE SUBASTA
        if (!verificarExisteSubastaId(idSubasta)) {
            return "Subasta no encontrada.";
        }

        if (verificarSubastaFinalizada(idSubasta)) {
            return "No puede ofertar en una subasta finalizada.";
        }

        if (verificarSubastaCerrada(idSubasta)) {
            return "No puede ofertar en una subasta cerrada.";
        }

        if (verificarSubastaCreador(idSubasta)) {
            return "No puedes ofertar en tu propia subasta.";
        }

        if (verificarSubastaModerador(idSubasta)) {
            return "El moderador no puede ofertar.";
        }

        if (verificarOferenteBloqueado(idSubasta)) {
            return "Usuario bloqueado en esta subasta.";
        }

        if (verificarSubastaCancelada(idSubasta)) {
            return "Subasta cancelada.";
        }

        String resultado = "";

        // INTERÉS
        if (interes == 1) {
            if (verificarInteresRepetido(idSubasta)) {
                resultado += ("Interés repetido.\n");
            } else {
                agregarInteres(idSubasta);
                resultado += ("Agregado a intereses.\n");
            }
        }

        // OFERTA
        if (opcionOferta == 1) {

            if (monto <= 0) {
                return "Monto inválido.";
            }

            insertarOferta(idSubasta, monto);
            resultado += ("Oferta registrada.\n");

        } else {
            resultado += ("No se realizó oferta.\n");
        }

        return resultado;
    }

    //RESULTADO REGISTRAR CATEGORIA SUBASTA
    /**
     * Valida y ejecuta el registro de una nueva categoría de subasta.
     * Solo administradores pueden registrar categorías.
     *
     * @param categoria Nombre de la nueva categoría
     * @return Mensaje con el resultado del registro
     */
    public String resultadoRegistrarCategoriaSubasta(String categoria){

        if (usuarioSesion == null) {
            return "Debe iniciar sesion.";
        }

        if (!usuarioSesion.puedeRegistrarCategoria()) {
            return "Solo el administrador puede agregar categorias.";
        }

        if (verificarExisteCategoriaSubasta(categoria)) {
            return "Ya existe esa categoría en el sistema";
        }

        insertarCategoriaSubasta(categoria);
        return "Categoria registrada.";
    }

    //RESULTADO REGISTRO USUARIO
    /**
     * Valida los datos de registro de un nuevo usuario.
     * Verifica duplicados de ID, correo y mayoría de edad.
     *
     * @param identificacion Número de identificación
     * @param correo Correo electrónico
     * @param fechaNacimiento Fecha de nacimiento
     * @return "OK" si todas las validaciones pasan, mensaje de error en caso contrario
     */
    public String resultadoRegistroUsuario(int identificacion, String correo, LocalDate fechaNacimiento){

        if (verificarUsuarioId(identificacion)){
            return "ID duplicado. El usuario no fue registrado.";
        }

        if (!verificarUsuarioEdad(fechaNacimiento)){
            return "Menor de edad. El usuario no fue registrado.";
        }

        if (verificarUsuarioCorreo(correo)){
            return "Correo duplicado. El usuario no fue registrado.";
        }

        return "OK"; //El sistema acepta los datos
    }

    //RESULTADO VALIDAR ADJUDICAR OBJETOS
    /**
     * Valida si el usuario actual puede adjudicar objetos de una subasta.
     * Solo el ganador de una subasta finalizada puede adjudicar sus objetos.
     *
     * @param idSubasta Identificador de la subasta
     * @return "OK" si es válido, mensaje de error en caso contrario
     */
    public String resultadoValidarAdjudicarObjetos(int idSubasta){

        if (usuarioSesion == null) {
            return "Debe iniciar sesión.";
        }

        if (!verificarEsColeccionista()) {
            return "Solo los coleccionistas pueden adjudicar subastas.";
        }

        if (!usuarioSesion.isActivo()) {
            return "Su usuario debe estar activado.";
        }

        if (!verificarExisteSubastaId(idSubasta)) {
            return "Subasta no encontrada.";
        }

        if (!verificarSubastaFinalizada(idSubasta)) {
            return "Esta subasta no ha finalizado.";
        }

        if (!verificarSubastaGanador(idSubasta)) {
            return "Usted no es el ganador de esta subasta.";
        }

        return "OK";
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE SELECCIONAR
    //------------------------------------------------------------------------------------------------------------------

    //SELECCIONAR MODERADOR
    /**
     * Selecciona aleatoriamente un moderador para una subasta.
     * El moderador debe ser un coleccionista diferente al creador.
     *
     * @param creador Usuario creador de la subasta (no puede ser moderador)
     * @return Usuario seleccionado como moderador, o null si no hay candidatos
     */
    public Usuario seleccionarModerador(Usuario creador) {
        ArrayList<Usuario> candidatos = new ArrayList<>();

        for (Usuario u : usuarioDAO.listar()) {
            if (u.esColeccionista() && !u.equals(creador)) {
                candidatos.add(u);
            }
        }

        if (candidatos.isEmpty()) {
            return null;
        }

        Random rand = new Random();
        int index = rand.nextInt(candidatos.size());

        return candidatos.get(index);
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE VALIDAR
    //------------------------------------------------------------------------------------------------------------------

    //VALIDAR ACCESO MODERADOR
    /**
     * Valida si el usuario actual tiene acceso a las funciones de moderador.
     *
     * @return "OK" si el usuario es moderador, mensaje de error en caso contrario
     */
    public String validarAccesoModerador() {

        if (!verificarSesionIniciada()) {
            return "Debe iniciar sesión como moderador.";
        }

        if (verificarModerador()){
            return "OK";
        }

        return "Solo los moderadores pueden acceder.";
    }

    //VALIDAR CANTIDAD OBJETOS
    /**
     * Valida que la cantidad de objetos sea válida para la colección del usuario.
     *
     * @param cantidad Número de objetos a validar
     * @return true si la cantidad es mayor a 0 y no excede la colección
     */
    public boolean validarCantidadObjetos(int cantidad){
        return cantidad > 0 && cantidad <= usuarioSesion.getColeccion().size();
    }

    //VALIDAR CLAVE REPETIDA
    /**
     * Verifica si la nueva clave es igual a la actual.
     *
     * @param clave Nueva clave
     * @return true si la clave es igual a la actual
     */
    public boolean validarClaveRepetida(String clave){
        return usuarioSesion.getClave().equals(clave);
    }

    //VALIDAR CORREO REPETIDO
    /**
     * Verifica si el nuevo correo ya existe en el sistema o es igual al actual.
     *
     * @param correo Nuevo correo
     * @return true si el correo ya está registrado o es el actual
     */
    public boolean validarCorreoRepetido(String correo){
        if (usuarioSesion.getCorreo().equals(correo)){
            return true;
        }
        for (Usuario u : usuarioDAO.listar()){
            if (u.getCorreo().equals(correo)){
                return true;
            }
        }
        return false;
    }

    //VALIDAR OPCION COLECCION
    /**
     * Valida si el ID de objeto corresponde a un objeto en la colección del usuario.
     *
     * @param idObjeto Identificador del objeto a validar
     * @return true si el objeto existe en la colección
     */
    public boolean validarOpcionColeccion(int idObjeto){
        if (usuarioSesion != null){
            return usuarioSesion != null && usuarioSesion.validarOpcionColeccion(idObjeto);
        }
        return false;
    }

    //------------------------------------------------------------------------------------------------------------------
    //SERVICE VERIFICAR
    //------------------------------------------------------------------------------------------------------------------

    //VERIFICAR COLECCION VACIA
    /**
     * Verifica si la colección del usuario está vacía.
     *
     * @return true si la colección está vacía o el usuario no existe
     */
    public boolean verificarColeccionVacia(){
        return !verificarExisteColeccion();
    }

    //VERIFICAR ES ADMIN
    /**
     * Verifica si el usuario actual es administrador.
     *
     * @return true si es administrador, false en caso contrario
     */
    public boolean verificarEsAdmin(){
        if (usuarioSesion == null){
            return false;
        }
        return usuarioSesion.esAdmin();
    }

    //VERIFICAR ES COLECCIONISTA
    /**
     * Verifica si el usuario actual es coleccionista.
     *
     * @return true si es coleccionista, false en caso contrario
     */
    public boolean verificarEsColeccionista(){
        if (usuarioSesion == null){
            return false;
        }
        return usuarioSesion.esColeccionista();
    }

    //VERIFICAR ES USUARIO SESION
    /**
     * Verifica si la identificación corresponde al usuario en sesión.
     *
     * @param id Identificación a verificar
     * @return true si corresponde al usuario en sesión
     */
    public boolean verificarEsUsuarioSesion(int id){
        if (usuarioSesion == null){
            return false;
        }
        return usuarioSesion.getIdentificacion() == id;
    }

    //VERIFICAR EXISTE ADMIN
    /**
     * Verifica si existe al menos un administrador registrado.
     *
     * @return true si existe al menos un administrador
     */
    public boolean verificarExisteAdmin(){
        for (Usuario u : usuarioDAO.listar()){
            if (u.esAdmin()){
                return true;
            }
        }
        return false;
    }

    //VERIFICAR EXISTE CATEGORIA SUBASTA
    /**
     * Verifica si una categoría de subasta existe en el sistema.
     *
     * @param categoria Nombre de la categoría a verificar
     * @return true si la categoría existe
     */
    public boolean verificarExisteCategoriaSubasta(String categoria){
        for (String c : categoriaSubastaDAO.listar()){
            if (c.equalsIgnoreCase(categoria)){
                return true;
            }
        }
        return false;
    }

    //VERIFICAR EXISTE CATEGORIAS SUBASTAS
    /**
     * Verifica si hay categorías de subasta registradas.
     *
     * @return true si hay al menos una categoría registrada
     */
    public boolean verificarExistenCategoriasSubastas(){
        return !categoriaSubastaDAO.listar().isEmpty();
    }

    //VERIFICAR EXISTE COLECCION
    /**
     * Verifica si el usuario en sesión tiene una colección no vacía.
     *
     * @return true si tiene colección con al menos un objeto
     */
    public boolean verificarExisteColeccion(){
        return usuarioSesion != null && usuarioSesion.tieneColeccion();
    }

    //VERIFICAR EXISTEN COLECCIONISTAS
    /**
     * Verifica si hay al menos un coleccionista registrado en el sistema.
     *
     * @return true si existe al menos un coleccionista
     */
    public boolean verificarExistenColeccionistas(){
        for (Usuario u : usuarioDAO.listar()){
            if (u.esColeccionista()){
                return true;
            }
        }
        return false;
    }

    //VERIFICAR EXISTE OFERTA
    /**
     * Verifica si existe una oferta con el ID especificado en las subastas del moderador.
     *
     * @param idOferta Identificador de la oferta
     * @return true si la oferta existe
     */
    public boolean verificarExisteOferta(int idOferta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getModerador() != null &&
                    usuarioSesion.getIdentificacion() == s.getModerador().getIdentificacion()){
                for (int i = 0; i < s.getOfertas().size(); i++){
                    if (s.getOfertas().get(i).getId() == idOferta){
                        return true;
                    }
                }
            }
        }
        return false;
    }

    //VERIFICAR EXISTE SUBASTA ID
    /**
     * Verifica si existe una subasta con el ID especificado.
     *
     * @param idSubasta Identificador de la subasta
     * @return true si la subasta existe
     */
    public boolean verificarExisteSubastaId(int idSubasta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){
                return true;
            }
        }
        return false;
    }

    //VERIFICAR EXISTEN SUBASTAS REGISTRADAS
    /**
     * Verifica si hay al menos una subasta registrada en el sistema.
     *
     * @return true si existe al menos una subasta
     */
    public boolean verificarExistenSubastasRegistradas(){
        return !subastaDAO.listar().isEmpty();
    }

    //VERIFICAR EXISTE VENDEDOR CORREO
    /**
     * Verifica si existe un vendedor con el correo especificado.
     *
     * @param correo Correo electrónico a verificar
     * @return true si existe un vendedor con ese correo
     */
    public boolean verificarExisteVendedorCorreo(String correo) {
        return buscarVendedorPorCorreo(correo) != null;
    }

    //VERIFICAR EXISTE USUARIO
    /**
     * Verifica si existe un usuario con la identificación especificada.
     *
     * @param id Identificación del usuario
     * @return true si el usuario existe
     */
    public boolean verificarExisteUsuario(int id){
        for (Usuario u : usuarioDAO.listar()){
            if (u.getIdentificacion() == id){
                return true;
            }
        }
        return false;
    }

    //VERIFICAR INTERES REPETIDO
    /**
     * Verifica si el usuario ya tiene registrada la subasta como interés.
     *
     * @param idSubasta Identificador de la subasta
     * @return true si ya está en la lista de intereses
     */
    public boolean verificarInteresRepetido(int idSubasta){
        if (usuarioSesion == null) { return false; }

        for (Subasta interes : usuarioSesion.getIntereses()){
            if (interes.getId() == idSubasta){
                return true;
            }
        }
        return false;
    }

    //VERIFICAR MODERADOR
    /**
     * Verifica si el usuario actual es moderador de alguna subasta.
     *
     * @return true si es moderador de al menos una subasta
     */
    public boolean verificarModerador(){
        for (Subasta s : subastaDAO.listar()){
            if (s.getModerador() != null &&
                    usuarioSesion.getIdentificacion() == s.getModerador().getIdentificacion()){
                return true;
            }
        }
        return false;
    }

    //VERIFICAR OBJETO REPETIDO
    /**
     * Verifica si un objeto ya fue agregado al ArrayList temporal de subasta.
     * Previene duplicados en la misma subasta.
     *
     * @param idObjeto Identificador del objeto
     * @return true si el objeto ya está en la lista temporal
     */
    public boolean verificarObjetoRepetido(int idObjeto){
        for (Objeto o : objetosTemp){
            if (o.getId() == idObjeto){ // evita duplicados
                return true;
            }
        }
        return false;
    }

    //VERIFICAR OFERENTE BLOQUEADO
    /**
     * Verifica si el usuario actual está bloqueado en una subasta específica.
     *
     * @param idSubasta Identificador de la subasta
     * @return true si el usuario está bloqueado en esa subasta
     */
    public boolean verificarOferenteBloqueado(int idSubasta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){
                for (Usuario u : s.getUsuariosBloqueados()){
                    if (u.getIdentificacion() == usuarioSesion.getIdentificacion()){
                        return true;
                    }
                }
            }
        }
        return false;
    }

    //VERIFICAR SESION INICIADA
    /**
     * Verifica si hay una sesión activa en el sistema.
     *
     * @return true si hay un usuario autenticado
     */
    public boolean verificarSesionIniciada(){
        return usuarioSesion != null; // sesión activa si no es null
    }

    //VERIFICAR SUBASTA CANCELADA
    /**
     * Verifica si una subasta está cancelada.
     *
     * @param idSubasta Identificador de la subasta
     * @return true si la subasta está cancelada
     */
    public boolean verificarSubastaCancelada(int idSubasta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){
                return s.getEstado().equals("Cancelada");
            }
        }
        return false;
    }

    //VERIFICAR SUBASTA CREADOR
    /**
     * Verifica si el usuario actual es el creador de la subasta.
     *
     * @param idSubasta Identificador de la subasta
     * @return true si es el creador, false en caso contrario
     */
    public boolean verificarSubastaCreador(int idSubasta){
        for (Subasta s : subastaDAO.listar()) {
            if (s.getId() == idSubasta) {
                return s.getCreador().getCorreo().equals(usuarioSesion.getCorreo());
            }
        }
        return false;
    }

    //VERIFICAR SUBASTA CERRADA
    /**
     * Verifica si una subasta está cerrada (adjudicada).
     *
     * @param idSubasta Identificador de la subasta
     * @return true si la subasta está cerrada
     */
    public boolean verificarSubastaCerrada(int idSubasta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){
                if (s.getEstado().equals("Cerrada")){
                    return true;
                }
            }
        }
        return false;
    }

    //VERIFICAR SUBASTA FINALIZADA
    /**
     * Verifica si una subasta ha finalizado por tiempo.
     *
     * @param idSubasta Identificador de la subasta
     * @return true si la subasta está finalizada
     */
    public boolean verificarSubastaFinalizada(int idSubasta){
        for (Subasta s : subastaDAO.listar()){
            if (s.getId() == idSubasta){
                if (s.getEstado().equals("Finalizada")){
                    return true;
                }
            }
        }
        return false;
    }

    //VERIFICAR SUBASTA GANADOR
    /**
     * Verifica si el usuario actual es el ganador de la subasta.
     *
     * @param idSubasta Identificador de la subasta
     * @return true si el usuario actual es el ganador
     */
    public boolean verificarSubastaGanador(int idSubasta){
        Usuario ganador = obtenerGanador(idSubasta);

        if (ganador == null){
            return false;
        }
        return ganador.getIdentificacion() == usuarioSesion.getIdentificacion();
    }

    //VERIFICAR SUBASTA MODERADOR
    /**
     * Verifica si el usuario actual es el moderador de la subasta.
     *
     * @param idSubasta Identificador de la subasta
     * @return true si es el moderador
     */
    public boolean verificarSubastaModerador(int idSubasta){
        for (Subasta s : subastaDAO.listar()) {
            if (s.getId() == idSubasta) {
                if (usuarioSesion == s.getModerador()){
                    return true;
                }
            }
        }
        return false;
    }

    //VERIFICAR USUARIO ACTIVADO
    /**
     * Verifica si un usuario está activado por su identificación.
     *
     * @param id Identificación del usuario
     * @return true si el usuario está activado
     */
    public boolean verificarUsuarioActivado(int id){
        for (Usuario u : usuarioDAO.listar()){
            if (u.getIdentificacion() == id){
                if (u.isActivo()) {
                    return true;
                }
            }
        }
        return false;
    }

    //VERIFICAR USUARIO CORREO
    /**
     * Verifica si un correo electrónico ya está registrado.
     *
     * @param correo Correo a verificar
     * @return true si el correo ya existe en el sistema
     */
    public boolean verificarUsuarioCorreo(String correo){
        if (correo == null) return false;

        for (Usuario u : usuarioDAO.listar()){
            if (u.getCorreo().equalsIgnoreCase(correo)){
                return true;
            }
        }
        return false;
    }

    //VERIFICAR USUARIO DESACTIVADO
    /**
     * Verifica si un usuario está desactivado por su identificación.
     *
     * @param id Identificación del usuario
     * @return true si el usuario está desactivado
     */
    public boolean verificarUsuarioDesactivado(int id){
        for (Usuario u : usuarioDAO.listar()){
            if (u.getIdentificacion() == id){
                if (!u.isActivo()) {
                    return true;
                }
            }
        }
        return false;
    }

    //VERIFICAR USUARIO EDAD
    /**
     * Verifica si el usuario es mayor de edad (18 años o más).
     *
     * @param fechaNacimiento Fecha de nacimiento del usuario
     * @return true si es mayor de edad
     */
    public boolean verificarUsuarioEdad(LocalDate fechaNacimiento){
        return Period.between(fechaNacimiento, LocalDate.now()).getYears() >= 18;
    }

    //VERIFICAR USUARIO DESACTIVADO
    /**
     * Verifica si el usuario actual está desactivado.
     *
     * @return true si el usuario actual está desactivado
     */
    public boolean verificarUsuarioDesactivado(){
        return !usuarioSesion.isActivo();
    }

    //VERIFICAR USUARIO ID
    /**
     * Verifica si una identificación ya está registrada en el sistema.
     *
     * @param identificacion Identificación a verificar
     * @return true si la identificación ya existe
     */
    public boolean verificarUsuarioId(int identificacion){
        for (Usuario u : usuarioDAO.listar()){
            if (u.getIdentificacion() == identificacion){
                return true;
            }
        }
        return false;
    }
}