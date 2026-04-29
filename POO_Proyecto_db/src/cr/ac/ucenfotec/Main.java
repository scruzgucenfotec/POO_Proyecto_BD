package cr.ac.ucenfotec;
import cr.ac.ucenfotec.bl.Logic.Service;
import java.io.*;
import java.time.*;

/**
 * Clase principal que implementa la interfaz de usuario por consola para el sistema de subastas.
 *
 * Esta clase actúa como la capa de presentación del sistema, manejando toda la interacción
 * con el usuario a través de la entrada/salida estándar. Implementa un menú interactivo que
 * permite gestionar usuarios, subastas, ofertas y todas las funcionalidades del sistema.
 *
 * Responsabilidades principales:
 * - Mostrar menús y opciones al usuario
 * - Capturar entrada del usuario por consola
 * - Validar entrada básica (tipos de datos, rangos)
 * - Delegar la lógica de negocio a la capa de servicio (Service)
 * - Mostrar resultados y mensajes al usuario
 *
 * Arquitectura: Pertenece a la capa de presentación (UI) siguiendo una arquitectura por capas.
 * Depende únicamente de la capa de servicio (Service) y no tiene acceso directo a la capa
 * de persistencia o lógica de negocio.
 *
 * - Depende de Service para toda la lógica de negocio
 * - Utiliza clases del paquete java.io para entrada/salida
 * - Utiliza LocalDate y LocalDateTime para manejo de fechas
 *
 * @author Sebastián Cruz González
 * @version 1.0
 * @see Service
 * @since 2026
 */
public class Main {
    /**
     * Flujo de salida estándar para mostrar mensajes al usuario.
     * Redirigido a System.out para facilitar su uso en toda la clase.
     */
    static PrintStream out = System.out;

    /**
     * Lector de entrada estándar para capturar datos ingresados por el usuario.
     * Envuelve System.in en un BufferedReader para lectura eficiente de líneas completas.
     */
    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

    private static AccesoBD accesoBD;
    /**
     * Instancia del servicio que contiene toda la lógica de negocio del sistema.
     * Actúa como fachada entre la capa de presentación y las capas subyacentes.
     */
    static Service myService = new Service(accesoBD);

    //MENU
    /**
     * Punto de entrada principal del programa.
     *
     * Flujo de ejecución:
     * 1. Verifica si debe registrarse un administrador inicial
     * 2. Muestra subastas vigentes si existen
     * 3. Presenta el menú principal y procesa opciones hasta que el usuario elija salir
     *
     * Validaciones relevantes:
     * - Si no hay administrador registrado, fuerza el registro de uno antes de continuar
     * - Las subastas vigentes se muestran automáticamente antes de cada menú
     *
     * @param args Argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) throws IOException {

        if (myService.debeRegistrarAdmin()) {
            out.println("Bienvenido, administrador!");
            registrarAdmin();
        }

        int opcion;

        do {
            if (myService.puedeVerSubastasVigentes()) {
                out.println("--SUBASTAS VIGENTES--");
                for (String s : myService.listarSubastasVigentes()) {
                    out.println(s);
                }
            }

            opcion = mostrarMenu();
            procesarOpcion(opcion);

        } while (opcion != 0);
    }

    //MOSTRAR MENU
    /**
     * Muestra el menú principal de opciones del sistema y captura la selección del usuario.
     *
     * El menú incluye 16 opciones funcionales más la opción 0 para salir, abarcando
     * gestión de usuarios, subastas, ofertas y funcionalidades de moderador.
     *
     * @return Número entero correspondiente a la opción seleccionada por el usuario
     */
    public static int mostrarMenu() throws IOException {
        out.println("----------MENU----------");
        out.println("1. Inicio de sesión");
        out.println("2. Cerrar sesión");
        out.println("3. Registro de usuarios");
        out.println("4. Listado de usuarios");
        out.println("5. Modificar datos de usuario");
        out.println("6. Activar usuarios");
        out.println("7. Desactivar usuarios");
        out.println("8. Creación de subastas");
        out.println("9. Listado de subastas");
        out.println("10. Participar en subasta");
        out.println("11. Adjudicar objetos");
        out.println("12. Registrar categoría de subasta");
        out.println("13. Validación de Admin");
        out.println("14. Ver correo");
        out.println("15. Opciones de moderador");
        out.println("16. Listar datos");
        out.println("0. Salir");
        out.println("------------------------");
        out.println("Digite la opción: ");

        return Integer.parseInt(in.readLine());
    }


    //PROCESAR OPCION
    /**
     * Procesa la opción seleccionada por el usuario en el menú principal.
     *
     * Este método actúa como enrutador que dirige el flujo de ejecución hacia el
     * método específico según la opción elegida. Delega completamente la lógica
     * de negocio a los métodos correspondientes.
     *
     * @param opcion Número entero con la opción seleccionada (0-16)
     */
    public static void procesarOpcion(int opcion) throws IOException {
        switch (opcion) {
            case 1:
                iniciarSesion();
                break;

            case 2:
                cerrarSesion();
                break;

            case 3:
                seleccionRol();
                break;

            case 4:
                listarUsuarios();
                break;

            case 5:
                modificarDatosUsuario();
                break;

            case 6:
                activarUsuarios();
                break;

            case 7:
                desactivarUsuarios();
                break;

            case 8:
                registrarSubasta();
                break;

            case 9:
                listarSubastas();
                break;

            case 10:
                participarSubasta();
                break;

            case 11:
                adjudicarObjetos();
                break;

            case 12:
                registrarCategoriaSubasta();
                break;

            case 13:
                validacionAdmin();
                break;

            case 14:
                verCorreo();
                break;

            case 15:
                opcionesModerador();
                break;

            case 16:
                listarDatos();
                break;

            case 0:
                out.println("Fin del programa...");
                System.exit(0);
                break;

            default:
                out.println("Por favor, ingrese una opcion valida.");
                break;
        }
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN INICIAR Y CERRAR SESION
    //------------------------------------------------------------------------------------------------------------------

    /**
     * Inicia sesión de un usuario en el sistema.
     *
     * Solicita identificación y contraseña al usuario, y delega en el servicio
     * la validación de credenciales. El resultado se muestra directamente al usuario.
     *
     */
    public static void iniciarSesion() throws IOException {

        out.println("Ingrese identificacion: ");
        int identificacion = Integer.parseInt(in.readLine());

        out.println("Ingrese contraseña: ");
        String clave = in.readLine();

        out.println(myService.iniciarSesion(identificacion, clave));
    }

    /**
     * Cierra la sesión actual del usuario.
     *
     * Delega en el servicio la gestión del cierre de sesión y muestra el resultado.
     */
    public static void cerrarSesion() {
        out.println(myService.resultadoCerrarSesion());
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN REGISTRAR USUARIOS
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Solicita al usuario que seleccione el rol para el registro.
     * Permite elegir entre Coleccionista o Vendedor.
     *
     */
    public static void seleccionRol() throws IOException {
        out.println("1. Coleccionista | 2. Vendedor ");
        out.println("Seleccione un rol: ");
        int opcionRol = Integer.parseInt(in.readLine());
        procesarSeleccionRol(opcionRol);
    }

    /**
     * Procesa la selección de rol y redirige al método de registro correspondiente.
     *
     * @param opcionRol Opción seleccionada (1 para Coleccionista, 2 para Vendedor)
     */
    public static void procesarSeleccionRol(int opcionRol) throws IOException {
        switch (opcionRol) {
            case 1:
                registrarColeccionista();
                break;
            case 2:
                registrarVendedor();
                break;
            default:
                out.println("Opcion de rol invalida.");
        }
    }

    /**
     * Registra un nuevo coleccionista en el sistema.
     *
     * Solicita al usuario todos los datos necesarios: nombre, identificación,
     * fecha de nacimiento, clave, correo y dirección. Delega la inserción en el servicio.
     *
     */
    public static void registrarColeccionista() throws IOException {

        out.println("Ingrese nombre: ");
        String nombre = in.readLine();

        out.println("Ingrese identificacion: ");
        int identificacion = Integer.parseInt(in.readLine());

        out.println("Ingrese fecha nacimiento (yyyy-mm-dd): ");
        LocalDate fechaNacimiento = LocalDate.parse(in.readLine());

        out.println("Ingrese clave: ");
        String clave = in.readLine();

        out.println("Ingrese correo: ");
        String correo = in.readLine();

        out.println("Ingrese direccion: ");
        String direccion = in.readLine();

        out.println(myService.insertarColeccionista(nombre, identificacion, fechaNacimiento, clave, correo, direccion));
    }

    /**
     * Registra un nuevo vendedor en el sistema.
     *
     * Solicita al usuario todos los datos necesarios: nombre, identificación,
     * fecha de nacimiento, clave, correo y dirección. Delega la inserción en el servicio.
     *
     */
    public static void registrarVendedor() throws IOException {

        out.println("Ingrese nombre: ");
        String nombre = in.readLine();

        out.println("Ingrese identificacion: ");
        int identificacion = Integer.parseInt(in.readLine());

        out.println("Ingrese fecha nacimiento (yyyy-mm-dd): ");
        LocalDate fechaNacimiento = LocalDate.parse(in.readLine());

        out.println("Ingrese clave: ");
        String clave = in.readLine();

        out.println("Ingrese correo: ");
        String correo = in.readLine();

        out.println("Ingrese direccion: ");
        String direccion = in.readLine();

        out.println(myService.insertarVendedor(nombre, identificacion, fechaNacimiento, clave, correo, direccion));
    }

    /**
     * Registra un administrador en el sistema.
     *
     * Solicita al usuario nombre, identificación, fecha de nacimiento, clave y correo.
     * El administrador no tiene dirección asociada. Este método normalmente se ejecuta
     * durante la primera ejecución del sistema.
     *
     */
    public static void registrarAdmin() throws IOException {

        out.println("Ingrese nombre: ");
        String nombre = in.readLine();

        out.println("Ingrese identificacion: ");
        int identificacion = Integer.parseInt(in.readLine());

        out.println("Ingrese fecha nacimiento (yyyy-mm-dd): ");
        LocalDate fechaNacimiento = LocalDate.parse(in.readLine());

        out.println("Ingrese clave: ");
        String clave = in.readLine();

        out.println("Ingrese correo: ");
        String correo = in.readLine();

        out.println(myService.insertarAdmin(nombre, identificacion, fechaNacimiento, clave, correo));
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN LISTAR USUARIOS
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Lista todos los usuarios registrados en el sistema.
     * Obtiene los datos del servicio y los muestra línea por línea.
     */
    public static void listarUsuarios() {
        out.println("--DATOS DE USUARIOS--");
        for (String datosUsuario : myService.listarUsuarios()) {
            out.println(datosUsuario);
        }
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN MODIFICAR DATOS DE USUARIO
    //------------------------------------------------------------------------------------------------------------------

    //MODIFICAR DATOS DE USUARIO
    /**
     * Permite modificar los datos del usuario que tiene la sesión iniciada.
     *
     * Validaciones:
     * - Verifica que haya una sesión activa antes de proceder
     * - Redirige al menú de selección de dato a modificar
     *
     */
    public static void modificarDatosUsuario() throws IOException {

        if (!myService.verificarSesionIniciada()) {
            out.println("Debe iniciar sesion para modificar datos de usuario.");
            return;
        }

        int opcion = mostrarMenuModificarDatos();
        procesarModificarDatos(opcion);
    }

    //RUTINA PARA MOSTRAR MENU DE MODIFICACIÓN
    /**
     * Muestra el menú de opciones para modificar datos del usuario.
     * Permite seleccionar entre modificar correo, clave o dirección.
     *
     * @return Opción seleccionada (1, 2 o 3)
     */
    public static int mostrarMenuModificarDatos() throws IOException {

        out.println("1. Correo");
        out.println("2. Clave");
        out.println("3. Dirección");
        out.println("Seleccione un dato a modificar: ");

        return Integer.parseInt(in.readLine());
    }

    //RUTINA PARA PROCESAR OPCIÓN
    /**
     * Procesa la opción seleccionada del menú de modificación de datos.
     *
     * @param opcion Opción seleccionada (1, 2 o 3)
     */
    public static void procesarModificarDatos(int opcion) throws IOException {

        switch (opcion) {

            case 1:
                modificarCorreoUsuario();
                break;

            case 2:
                modificarClaveUsuario();
                break;

            case 3:
                modificarDireccionUsuario();
                break;

            default:
                out.println("Opción invalida.");
        }
    }

    //RUTINA PARA MODIFICAR CORREO
    /**
     * Modifica el correo electrónico del usuario con sesión activa.
     *
     */
    public static void modificarCorreoUsuario() throws IOException {
        out.println("Ingrese el nuevo correo: ");
        String newCorreo = in.readLine();

        out.println(myService.resultadoModificarCorreo(newCorreo));
    }

    //RUTINA PARA MODIFICAR CLAVE
    /**
     * Modifica la contraseña del usuario con sesión activa.
     *
     */
    public static void modificarClaveUsuario() throws IOException {
        out.println("Ingrese la nueva clave: ");
        String newClave = in.readLine();

        out.println(myService.resultadoModificarClave(newClave));
    }

    //RUTINA PARA MODIFICAR DIRECCIÓN
    /**
     * Modifica la dirección del usuario con sesión activa.
     *
     * Validación:
     * - Los administradores no tienen dirección asociada y no pueden modificarla
     *
     */
    public static void modificarDireccionUsuario() throws IOException {

        if (myService.verificarEsAdmin()) {
            out.println("El administrador no tiene dirección.");
            return;
        }

        out.println("Ingrese la nueva dirección: ");
        String newDireccion = in.readLine();

        out.println(myService.resultadoModificarDireccion(newDireccion));
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN ACTIVAR/DESACTIVAR USUARIOS
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Activa un usuario del sistema.
     * Primero lista todos los usuarios, solicita el ID y delega la activación en el servicio.
     *
     * @throws IOException Si ocurre un error al leer la entrada del usuario
     */
    public static void activarUsuarios() throws IOException {

        for (String u : myService.listarUsuarios()) {
            out.println(u);
        }

        out.println("Ingrese ID: ");
        int id = Integer.parseInt(in.readLine());

        out.println(myService.resultadoActivarUsuario(id));
    }

    /**
     * Desactiva un usuario del sistema.
     * Primero lista todos los usuarios, solicita el ID y delega la desactivación en el servicio.
     *
     */
    public static void desactivarUsuarios() throws IOException {

        for (String u : myService.listarUsuarios()) {
            out.println(u);
        }

        out.println("Ingrese ID: ");
        int id = Integer.parseInt(in.readLine());

        out.println(myService.resultadoDesactivarUsuario(id));
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN REGISTRAR SUBASTA
    //------------------------------------------------------------------------------------------------------------------

    //REGISTRAR SUBASTA
    /**
     * Registra una nueva subasta en el sistema.
     *
     * Flujo general:
     * 1. Verifica que el usuario no sea administrador
     * 2. Comprueba la existencia de categorías de subasta
     * 3. Muestra categorías disponibles y solicita selección
     * 4. Determina el tipo de usuario (coleccionista o vendedor)
     * 5. Procesa según el tipo seleccionado
     * 6. Finaliza el registro con fecha de vencimiento y precio mínimo
     *
     * Validaciones:
     * - Los administradores no pueden registrar subastas
     * - Debe existir al menos una categoría de subasta
     * - Debe existir al menos un coleccionista para asignar moderadores
     *
     */
    public static void registrarSubasta() throws IOException {

        if (myService.verificarEsAdmin()) {
            out.println("Solo coleccionistas y vendedores pueden registrar subastas.");
            return;
        }

        if (!myService.verificarExistenCategoriasSubastas()) {
            out.println("No existen categorías de subastas.");
            return;
        }

        out.println(myService.listarCategoriasSubastas());
        out.println("Seleccione una categoría: ");
        String categoria = in.readLine();

        int tipo = mostrarTipoUsuarioSubasta();

        boolean resultado = procesarTipoSubasta(tipo);

        if (!resultado) {
            return;
        }

        finalizarRegistroSubasta(categoria);
    }

    //RUTINA PARA MOSTRAR TIPO DE USUARIO
    /**
     * Muestra opciones para seleccionar el tipo de usuario que registra la subasta.
     *
     * @return Opción seleccionada (1: Coleccionista con sesión, 2: Vendedor sin sesión)
     */
    public static int mostrarTipoUsuarioSubasta() throws IOException {
        out.println("1. Coleccionista (con sesión)");
        out.println("2. Vendedor (sin sesión)");
        out.println("Seleccione una opción: ");

        return Integer.parseInt(in.readLine());
    }

    //RUTINA PARA PROCESAR TIPO DE SUBASTA
    /**
     * Procesa el tipo de usuario seleccionado para registrar la subasta.
     *
     * @param tipo Tipo seleccionado (1 o 2)
     * @return true si el proceso se completa exitosamente, false en caso contrario
     */
    public static boolean procesarTipoSubasta(int tipo) throws IOException {

        switch (tipo) {
            case 1:
                return procesoColeccionistaSubasta();
            case 2:
                return procesoVendedorSubasta();
            default:
                out.println("Opción inválida.");
                return false;
        }
    }

    //RUTINA PARA PROCESO DE COLECCIONISTA
    /**
     * Procesa el registro de subasta para un coleccionista autenticado.
     *
     * Validaciones:
     * - Debe haber sesión iniciada
     * - El usuario debe estar activado
     * - El coleccionista debe tener al menos un objeto en su colección
     *
     * @return true si todas las validaciones pasan y se registran los objetos
     */
    public static boolean procesoColeccionistaSubasta() throws IOException {

        if (!myService.verificarSesionIniciada()) {
            out.println("Debe iniciar sesión.");
            return false;
        }

        if (myService.verificarUsuarioDesactivado()) {
            out.println("Su usuario debe estar activado.");
            return false;
        }

        if (myService.verificarColeccionVacia()) {
            out.println("El coleccionista no posee objetos.");
            return false;
        }

        myService.limpiarObjetosTemp();
        registrarObjetosColeccionista();

        return true;
    }

    //RUTINA PARA PROCESO DE VENDEDOR
    /**
     * Procesa el registro de subasta para un vendedor.
     *
     * Permite registro de vendedores nuevos o existentes validando por correo.
     * Si el vendedor ya existe, ofrece opción de crear nueva cuenta o continuar.
     *
     * @return true si la subasta puede continuar, false si se necesita registrar vendedor
     */
    public static boolean procesoVendedorSubasta() throws IOException {

        out.println("Ingrese correo:");
        String correo = in.readLine();

        boolean existe = myService.verificarExisteVendedorCorreo(correo);

        if (existe) {

            out.println("Usted ya ha realizado ventas en la aplicación.");
            out.println("Desea crear una cuenta nueva? (1. Si | 2. No)");

            int opcion = Integer.parseInt(in.readLine());

            String resultado = myService.procesoVendedorExistente(correo, opcion);
            out.println(resultado);

            if (opcion == 1) {
                registrarVendedor();
                return false; // se va a registrar, no continúa subasta
            }

        } else {
            out.println("Creando vendedor temporal para registrar subasta...\nCorreo: "+ correo);

            out.println("Ingrese nombre:");
            String nombre = in.readLine();

            out.println("Ingrese direccion:");
            String direccion = in.readLine();

            out.println(myService.insertarVendedorTemporal(nombre, correo, direccion));
        }
        myService.limpiarObjetosTemp();
        myService.asignarCreadorSubasta(correo);
        registrarObjetosVendedor();

        return true;
    }

    /**
     * Registra los objetos que un vendedor desea incluir en la subasta.
     *
     * Valida que se ingrese al menos un objeto y permite registrar múltiples objetos
     * con nombre, descripción, estado y fecha de compra.
     *
     */
    public static void registrarObjetosVendedor() throws IOException {

        out.println("Ingrese la cantidad de objetos: ");
        int cantidad = Integer.parseInt(in.readLine());

        if (!myService.validarCantidadObjetos(cantidad)){
            out.println("Debe subastar al menos un objeto.");
            return;
        }

        for (int i = 1; i <= cantidad; i++) {

            out.println("Nombre del objeto:");
            String nombre = in.readLine();

            out.println("Descripcion del objeto:");
            String descripcion = in.readLine();

            out.println("Estado (1. Nuevo | 2. Usado | 3. Antiguo sin abrir):");
            int estado = Integer.parseInt(in.readLine());

            out.println("Fecha compra (yyyy-mm-dd):");
            LocalDate fecha = LocalDate.parse(in.readLine());

            myService.agregarObjetoSubastaVendedor(nombre, descripcion, estado, fecha);

            out.println("Objeto agregado (" + i + "/" + cantidad + ")");
        }
    }

    /**
     * Registra los objetos que un coleccionista desea incluir en la subasta.
     *
     * Permite seleccionar objetos de la colección existente del coleccionista,
     * validando que no se seleccionen objetos duplicados o inválidos.
     *
     */
    public static void registrarObjetosColeccionista() throws IOException {

        out.println("Ingrese la cantidad de objetos: ");
        int cantidad = Integer.parseInt(in.readLine());

        if (myService.validarCantidadObjetos(cantidad)){
            out.println("Debe subastar objetos segun la cantidad en su coleccion.");
            return;
        }

        for (int i = 1; i <= cantidad; i++) {

            out.println(myService.listarColeccion());

            out.println("ID del objeto:");
            int id = Integer.parseInt(in.readLine());

            if (!myService.validarOpcionColeccion(id)) {
                out.println("Objeto inválido.");
                i--;
                continue;
            }

            if (myService.verificarObjetoRepetido(id)) {
                out.println("Objeto duplicado.");
                i--;
                continue;
            }

            myService.agregarObjetoSubastaColeccionista(id);

            out.println("Objeto agregado (" + i + "/" + cantidad + ")");
        }
    }

    //RUTINA FINAL PARA REGISTRAR SUBASTA
    /**
     * Finaliza el registro de la subasta con la categoría seleccionada.
     *
     * Solicita fecha de vencimiento y precio mínimo, valida la existencia de la categoría
     * y la presencia de coleccionistas para asignar moderadores.
     *
     * @param categoria Nombre de la categoría seleccionada para la subasta
     */
    public static void finalizarRegistroSubasta(String categoria) throws IOException {

        if (!myService.verificarExisteCategoriaSubasta(categoria)) {
            out.println("Categoría no encontrada. La subasta no se registro.");
            return;
        }

        out.println("Ingrese la fecha de vencimiento de la siguiente manera -> yyyy-mm-ddThh:mm");
        out.println("(Ejemplo: 2026-03-29T18:30): ");
        LocalDateTime fechaVencimiento = LocalDateTime.parse(in.readLine());

        out.println("Ingrese el precio mínimo para participar: ");
        double precioMinimo = Double.parseDouble(in.readLine());

        if (!myService.verificarExistenColeccionistas()){
            out.println("El sistema no tiene coleccionistas registrados para asignar moderadores.\nLa subasta no fue registrada.");
            return;
        }

        myService.insertarSubasta(categoria, fechaVencimiento, precioMinimo);

        out.println("La subasta ha sido registrada.");
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN LISTAR SUBASTAS
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Lista todas las subastas registradas en el sistema.
     * Obtiene los datos del servicio y los muestra línea por línea.
     */
    public static void listarSubastas() {
        out.println("--DATOS DE SUBASTAS--");
        for (String datosSubasta : myService.listarSubasta()) {
            out.println(datosSubasta);
        }
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN PARTICIPAR SUBASTA (REGISTRAR OFERTA)
    //------------------------------------------------------------------------------------------------------------------

    //PARTICIPAR EN SUBASTA
    /**
     * Permite a un coleccionista participar en una subasta realizando una oferta.
     *
     * Flujo general:
     * 1. Lista todas las subastas disponibles
     * 2. Valida que haya sesión iniciada y sea coleccionista
     * 3. Verifica que el usuario esté activado y existan subastas
     * 4. Solicita el ID de la subasta y realiza múltiples validaciones
     * 5. Pregunta interés y opción de ofertar
     * 6. Registra la oferta según corresponda
     *
     * Validaciones:
     * - Solo coleccionistas pueden participar
     * - No se puede ofertar en subastas finalizadas, canceladas o propias
     *
     */
    public static void participarSubasta() throws IOException {

        listarSubastas();

        if (!myService.verificarSesionIniciada()) {
            out.println("Debe iniciar sesión.");
            return;
        }

        if (!myService.verificarEsColeccionista()) {
            out.println("Solo los coleccionistas pueden participar.");
            return;
        }

        if (myService.verificarUsuarioDesactivado()) {
            out.println("Usuario desactivado.");
            return;
        }

        if (!myService.verificarExistenSubastasRegistradas()) {
            out.println("No hay subastas.");
            return;
        }

        out.println("Ingrese el ID de la subasta:");
        int id = Integer.parseInt(in.readLine());

        if (!myService.verificarExisteSubastaId(id)) {
            out.println("Subasta no existe.");
            return;
        }

        if (myService.verificarSubastaFinalizada(id)) {
            out.println("No puedes ofertar en una subasta finalizada.");
            return;
        }

        if (myService.verificarSubastaCancelada(id)) {
            out.println("No puedes ofertar en una subasta cancelada.");
            return;
        }

        if (myService.verificarSubastaCreador(id)) {
            out.println("No puedes ofertar en tu propia subasta.");
            return;
        }

        out.println("Le interesa? (1. Si | 2. No):");
        int interes = Integer.parseInt(in.readLine());

        out.println("Desea ofertar? (1. Si | 2. No):");
        int opcionOferta = Integer.parseInt(in.readLine());

        double monto = 0;

        if (opcionOferta == 1) {
            out.println("Ingrese monto:");
            monto = Double.parseDouble(in.readLine());
        }

        out.println(myService.resultadoParticiparSubasta(id, interes, opcionOferta, monto));
    }

    //------------------------------------------------------------------------------------------------------------------
    //RUTINA PARA ADJUDICAR OBJETOS
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Adjudica los objetos de una subasta al ganador.
     *
     * Valida que la subasta sea válida para adjudicación y solicita confirmación
     * con la palabra "ACEPTAR" antes de proceder.
     *
     */
    public static void adjudicarObjetos() throws IOException {
        listarSubastas();

        out.println("Ingrese una subasta por ID (si no hay subastas, presione cualquier número para salir): ");
        int idSubasta = Integer.parseInt(in.readLine());

        String validacion = myService.resultadoValidarAdjudicarObjetos(idSubasta);

        if (!validacion.equals("OK")) {
            out.println(validacion);
            return;
        }

        out.println("Ingrese 'ACEPTAR' para recibir los objetos.");
        String ingresar = in.readLine();

        out.println(myService.resultadoAdjudicarObjetos(ingresar, idSubasta));
    }

    //------------------------------------------------------------------------------------------------------------------
    //RUTINA PARA REGISTRAR CATEGORIA DE SUBASTA
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Registra una nueva categoría de subasta en el sistema.
     *
     */
    public static void registrarCategoriaSubasta() throws IOException {
        out.println("Ingrese una nueva categoria: ");
        String newCategoria = in.readLine();

        out.println(myService.resultadoRegistrarCategoriaSubasta(newCategoria));
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN VALIDAR EXISTE ADMIN
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Verifica y muestra si existe al menos un administrador registrado en el sistema.
     */
    public static void validacionAdmin() {
        out.println(myService.resultadoExisteAdmin());
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN VER CORREO
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Muestra los correos electrónicos del sistema.
     */
    public static void verCorreo() {
        out.println("--CORREO ELECTRÓNICO--");
        out.println(myService.listarCorreos());
    }

    //------------------------------------------------------------------------------------------------------------------
    //RUTINA PARA OPCIONES DE MODERADOR
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Presenta y procesa las opciones disponibles para moderadores.
     *
     * Valida el acceso del usuario como moderador antes de mostrar el menú.
     *
     */
    public static void opcionesModerador() throws IOException {
        String validacion = myService.validarAccesoModerador();

        if (!validacion.equals("OK")) {
            out.println(validacion);
            return;
        }

        int opcion = mostrarMenuMod();
        procesarMenuMod(opcion);
    }

    /**
     * Muestra el menú de opciones para moderadores.
     *
     * @return Opción seleccionada (1-5)
     */
    public static int mostrarMenuMod() throws IOException {
        out.println("""
    --OPCIONES--
    1. Eliminar oferta
    2. Bloquear participante
    3. Cancelar subasta
    4. Ver datos de subasta
    5. Salir
    Seleccione una opción:
    """);

        return Integer.parseInt(in.readLine());
    }

    /**
     * Procesa la opción seleccionada del menú de moderador.
     *
     * @param opcion Opción seleccionada (1-5)
     */
    public static void procesarMenuMod(int opcion) throws IOException {
        switch (opcion) {
            case 1: eliminarOferta(); break;
            case 2: bloquearParticipante(); break;
            case 3: cancelarSubasta(); break;
            case 4: listarSubastas(); break;
            case 5: out.println("Saliendo..."); break;
            default: out.println("Opción inválida.");
        }
    }

    /**
     * Elimina una oferta del sistema.
     *
     * Lista todas las ofertas, solicita el ID y delega la eliminación en el servicio.
     *
     */
    public static void eliminarOferta() throws IOException {
        out.println("--OFERTAS--");
        out.println(myService.listarOfertas());

        out.println("Seleccione la oferta a eliminar por ID: ");
        int idOferta = Integer.parseInt(in.readLine());

        out.println(myService.resultadoEliminarOferta(idOferta));
    }

    /**
     * Bloquea a un participante del sistema.
     *
     * Lista todos los usuarios, solicita la identificación y delega el bloqueo en el servicio.
     *
     */
    public static void bloquearParticipante() throws IOException {
        out.println("--USUARIOS--");
        out.println(myService.listarUsuarios());

        out.println("Seleccione el participante a bloquear por identificación: ");
        int id = Integer.parseInt(in.readLine());

        out.println(myService.resultadoBloquearOferente(id));
    }

    /**
     * Permite al usuario seleccionar una subasta por su ID.
     *
     * @return ID de la subasta seleccionada
     */
    public static int elegirSubasta() throws IOException {
        listarSubastas();
        out.println("Seleccione la subasta por ID: ");

        return Integer.parseInt(in.readLine());
    }

    /**
     * Cancela una subasta existente.
     *
     * Solicita confirmación antes de proceder y delega la cancelación en el servicio.
     *
     */
    public static void cancelarSubasta() throws IOException{
        out.println("Desea cancelar una subasta (1. Si | 2. No)?\nIngrese 1 o 2: ");
        int opcion = Integer.parseInt(in.readLine());

        if (opcion == 1) {
            int id = elegirSubasta();
            out.println(myService.resultadoCancelarSubasta(opcion, id));
        } else {
            out.println("Operación cancelada.");
        }
    }

    //------------------------------------------------------------------------------------------------------------------
    //MAIN LISTAR DATOS
    //------------------------------------------------------------------------------------------------------------------
    /**
     * Lista todos los datos del sistema para administradores.
     * Proporciona una visión completa del estado del sistema.
     */
    public static void listarDatos() {
        for (String linea : myService.listarDatosAdmin()) {
            out.println(linea);
        }
    }
}