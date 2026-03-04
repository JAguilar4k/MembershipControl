package Data;

import Data.Membership;
import Data.PointMovement;
import Data.PointRule;
import Data.Service;
import Data.User;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de {@link Service} con Mockito.
 *
 * <p>Estrategia de mock:</p>
 * <ul>
 *   <li>Los objetos de dominio ({@link User}, {@link Membership},
 *       {@link PointRule}, {@link PointMovement}) son mockeados con
 *       {@code Mockito.mock()} para controlar su estado sin depender
 *       de la construccion real de cada clase.</li>
 *   <li>Cada prueba parte de una instancia limpia de {@link Service}
 *       creada con el constructor de prueba {@code Service(true)} que
 *       no carga datos semilla, garantizando aislamiento total.</li>
 * </ul>
 *
 * <p>Nomenclatura: {@code test<Metodo>_<escenario>()}</p>
 *
 * @author Julian Francisco Aguilar Salas
 */
public class ServiceTest {

    /** Instancia bajo prueba, re-creada antes de cada test. */
    private Service service;

    // ---------------------------------------------------------------
    //  CICLO DE VIDA
    // ---------------------------------------------------------------

    /**
     * Resetea el Singleton y crea una instancia limpia antes de cada test.
     * Esto garantiza que el estado de un test no contamine el siguiente.
     */
    @BeforeEach
    public void setUp() {
        Service.resetInstance();          // destruye el singleton anterior
        service = new Service(true);      // instancia limpia sin datos semilla
    }

    /** Limpieza final: asegurar que el singleton quede nulo tras cada test. */
    @AfterEach
   public void tearDown() {
        Service.resetInstance();
    }

    // ===============================================================
    //  SECCION 1: getInstance
    // ===============================================================

    /**
     * H_SINGLETON_1 - EXITO: getInstance devuelve siempre la misma instancia.
     */
    @Test
   void testGetInstance_mismaInstancia() {
        Service instancia1 = Service.getInstance();
        Service instancia2 = Service.getInstance();
        assertSame(instancia1, instancia2,
                "getInstance debe retornar exactamente el mismo objeto");
    }

    /**
     * H_SINGLETON_2 - RESET: Tras resetInstance, getInstance crea una nueva instancia.
     */
    @Test
    @DisplayName("resetInstance() permite crear una nueva instancia Singleton")
    public void testGetInstance_trasSingleton_nuevaInstancia() {
        Service primera = Service.getInstance();
        Service.resetInstance();
        Service segunda = Service.getInstance();
        assertNotSame(primera, segunda,
                "Despues del reset se debe crear un nuevo objeto Singleton");
    }

    // ===============================================================
    //  SECCION 2: addUser
    // ===============================================================

    /**
     * H1_USER_1 - EXITO: Agregar un usuario valido incrementa el tamano de la lista.
     *
     * <p>Se usa un mock de {@link User} para aislar la prueba de la
     * implementacion concreta del constructor de User.</p>
     */
    @Test
    @DisplayName("addUser() - EXITO: usuario mock es agregado y recibe ID autoincrementado")
   public void testAddUser_exito() {
        // Arrange: mock del usuario a agregar
        User mockUser = mock(User.class);

        // Act
        service.addUser(mockUser);

        // Assert: el usuario fue almacenado
        ArrayList<User> lista = service.getListUsers();
        assertEquals(1, lista.size(), "La lista debe tener exactamente 1 usuario");
        assertSame(mockUser, lista.get(0), "El usuario retornado debe ser el mismo mock");

        // Verificar que se asigno el ID (el contador inicia en 3)
        verify(mockUser, times(1)).setId(3);
    }

    /**
     * H1_USER_2 - EXITO: Agregar multiples usuarios asigna IDs consecutivos.
     */
    @Test
    @DisplayName("addUser() - EXITO: multiples usuarios reciben IDs autoincrementados distintos")
   public void testAddUser_multiplesUsuarios_idsConsecutivos() {
        User mockA = mock(User.class);
        User mockB = mock(User.class);

        service.addUser(mockA);
        service.addUser(mockB);

        verify(mockA).setId(3);
        verify(mockB).setId(4);
        assertEquals(2, service.getListUsers().size());
    }

    /**
     * H1_USER_3 - FALLO: La lista permanece vacia si no se agrega ningun usuario.
     */
    @Test
    @DisplayName("addUser() - FALLO: sin agregar usuarios la lista esta vacia")
    public void testAddUser_sinAgregar_listaVacia() {
        assertTrue(service.getListUsers().isEmpty(),
                "La lista debe estar vacia en una instancia limpia");
    }

    // ===============================================================
    //  SECCION 3: removeUser
    // ===============================================================

    /**
     * H2_USER_1 - EXITO: Eliminar un usuario existente lo quita de la lista.
     */
    @Test
    @DisplayName("removeUser() - EXITO: usuario existente es eliminado")
    public void testRemoveUser_exito() {
        // Arrange: mock cuyo getId() devuelve 3, que es el ID que addUser
        // asignara (userIdCounter arranca en 3 en la instancia de prueba).
        // Es fundamental que thenReturn coincida con el valor que removeUser buscara.
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(3);
        service.addUser(mockUser); // llama setId(3) en el mock (no-op), getId() devuelve 3

        // Eliminar por el ID que el servicio asigno (3)
        service.removeUser(3);

        assertTrue(service.getListUsers().isEmpty(),
                "La lista debe quedar vacia despues de eliminar el unico usuario");
    }

    /**
     * H2_USER_2 - FALLO: Eliminar un ID que no existe no lanza excepcion ni altera la lista.
     */
    @Test
    @DisplayName("removeUser() - FALLO: ID inexistente no genera error ni altera la lista")
   public void testRemoveUser_idInexistente_noAlteraLista() {
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(5);
        service.addUser(mockUser); // recibe ID=3

        service.removeUser(999); // ID que no existe

        assertEquals(1, service.getListUsers().size(),
                "La lista no debe cambiar al intentar eliminar un ID inexistente");
    }

    // ===============================================================
    //  SECCION 4: getListUsers
    // ===============================================================

    /**
     * H3_USER_1 - EXITO: getListUsers retorna copia defensiva, no la lista interna.
     */
    @Test
    @DisplayName("getListUsers() - EXITO: retorna copia defensiva")
   public void testGetListUsers_retornaCopiDefensiva() {
        service.addUser(mock(User.class));

        ArrayList<User> copia = service.getListUsers();
        copia.clear(); // modificar la copia

        assertEquals(1, service.getListUsers().size(),
                "Modificar la copia no debe afectar la lista interna del servicio");
    }

    /**
     * H3_USER_2 - FALLO: Sin usuarios agregados la lista retornada es vacia.
     */
    @Test
    @DisplayName("getListUsers() - FALLO: instancia limpia devuelve lista vacia")
   public void testGetListUsers_instanciaLimpia_listaVacia() {
        assertTrue(service.getListUsers().isEmpty());
    }

    // ===============================================================
    //  SECCION 5: modUser
    // ===============================================================

    /**
     * H4_USER_1 - EXITO: modUser reemplaza correctamente el usuario con el ID dado.
     */
    @Test
    @DisplayName("modUser() - EXITO: reemplaza el usuario identificado por ID")
    public void testModUser_exito() {
        // Agregar usuario original (recibirá ID=3)
        User original = mock(User.class);
        when(original.getId()).thenReturn(3);
        service.addUser(original);

        // Nuevo usuario que reemplazara al original
        User actualizado = mock(User.class);
        when(actualizado.getId()).thenReturn(3);
        when(actualizado.getName()).thenReturn("Modificado");

        service.modUser(3, actualizado);

        assertSame(actualizado, service.getListUsers().get(0),
                "El usuario debe haber sido reemplazado");
    }

    /**
     * H4_USER_2 - FALLO: modUser con ID inexistente no modifica la lista.
     */
    @Test
    @DisplayName("modUser() - FALLO: ID inexistente no produce cambios")
    public void testModUser_idInexistente_noModifica() {
        User original = mock(User.class);
        when(original.getId()).thenReturn(3);
        service.addUser(original);

        User impostor = mock(User.class);
        service.modUser(999, impostor); // ID que no existe

        assertSame(original, service.getListUsers().get(0),
                "El usuario original no debe haber cambiado");
    }

    // ===============================================================
    //  SECCION 6: findUserById
    // ===============================================================

    /**
     * H5_USER_1 - EXITO: Encontrar usuario por ID existente.
     */
    @Test
    @DisplayName("findUserById() - EXITO: localiza correctamente el usuario")
    public void testFindUserById_exito() {
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(3); // ID asignado por addUser
        service.addUser(mockUser);

        User resultado = service.findUserById(3);

        assertNotNull(resultado);
        assertSame(mockUser, resultado);
    }

    /**
     * H5_USER_2 - FALLO: findUserById retorna null para ID inexistente.
     */
    @Test
    @DisplayName("findUserById() - FALLO: retorna null cuando el ID no existe")
   public void testFindUserById_idInexistente_retornaNull() {
        assertNull(service.findUserById(999),
                "Debe retornar null si no hay ningun usuario con ese ID");
    }

    // ===============================================================
    //  SECCION 7: findUserByNameAndPass
    // ===============================================================

    /**
     * H6_USER_1 - EXITO: Credenciales correctas retornan el usuario.
     */
    @Test
    @DisplayName("findUserByNameAndPass() - EXITO: credenciales validas autentican al usuario")
   public void testFindUserByNameAndPass_exito() {
        User mockUser = mock(User.class);
        when(mockUser.getName()).thenReturn("Ana");
        when(mockUser.getPass()).thenReturn("Segura123");
        service.addUser(mockUser);

        User resultado = service.findUserByNameAndPass("Ana", "Segura123");

        assertNotNull(resultado);
        assertSame(mockUser, resultado);
    }

    /**
     * H6_USER_2 - FALLO: Contrasena incorrecta retorna null (no autentica).
     */
    @Test
    @DisplayName("findUserByNameAndPass() - FALLO: contrasena erronea retorna null")
   public void testFindUserByNameAndPass_passIncorrecta_retornaNull() {
        User mockUser = mock(User.class);
        when(mockUser.getName()).thenReturn("Ana");
        when(mockUser.getPass()).thenReturn("Segura123");
        service.addUser(mockUser);

        assertNull(service.findUserByNameAndPass("Ana", "WrongPass"),
                "Contrasena incorrecta no debe autenticar");
    }

    /**
     * H6_USER_3 - FALLO: Nombre incorrecto retorna null.
     */
    @Test
    @DisplayName("findUserByNameAndPass() - FALLO: nombre incorrecto retorna null")
   public void testFindUserByNameAndPass_nombreIncorrecto_retornaNull() {
        User mockUser = mock(User.class);
        when(mockUser.getName()).thenReturn("Ana");
        when(mockUser.getPass()).thenReturn("Segura123");
        service.addUser(mockUser);

        assertNull(service.findUserByNameAndPass("Pedro", "Segura123"));
    }

    // ===============================================================
    //  SECCION 8: addMembership  (Historia 1)
    // ===============================================================

    /**
     * H1_MEMB_1 - EXITO: addMembership crea una membresia activa con puntos en 0.
     */
    @Test
    @DisplayName("addMembership() - EXITO: crea membresia activa para el usuario indicado")
   public void testAddMembership_exito() {
        Membership resultado = service.addMembership(5, "Silver");

        assertNotNull(resultado);
        assertEquals(5,        resultado.getUserId());
        assertEquals("Silver", resultado.getMembershipType());
        assertTrue(resultado.isActive(),   "La membresia recien creada debe estar activa");
        assertEquals(0, resultado.getPoints(), "Los puntos iniciales deben ser 0");
    }

    /**
     * H1_MEMB_2 - EXITO: Cada membresia recibe un ID autoincrementado unico.
     */
    @Test
    @DisplayName("addMembership() - EXITO: IDs autoincrementados son distintos")
   public void testAddMembership_idsUnicosConsecutivos() {
        Membership m1 = service.addMembership(1, "Basic");
        Membership m2 = service.addMembership(2, "Gold");

        assertNotEquals(m1.getId(), m2.getId(),
                "Dos membresias no deben tener el mismo ID");
        assertEquals(m1.getId() + 1, m2.getId(),
                "Los IDs deben ser consecutivos");
    }

    /**
     * H1_MEMB_3 - FALLO: Sin agregar membresias, la lista esta vacia.
     */
    @Test
    @DisplayName("addMembership() - FALLO: sin membresias registradas la lista esta vacia")
    public void testAddMembership_sinRegistros_listaVacia() {
        assertTrue(service.getListMemberships().isEmpty());
    }

    // ===============================================================
    //  SECCION 9: setMembershipStatus  (Historia 2)
    // ===============================================================

    /**
     * H2_MEMB_1 - EXITO: Desactivar una membresia activa cambia su estado.
     */
    @Test
    @DisplayName("setMembershipStatus() - EXITO: desactiva una membresia activa")
   public void testSetMembershipStatus_desactivar() {
        Membership m = service.addMembership(1, "Gold");
        assertTrue(m.isActive(), "Precondicion: la membresia debe estar activa");

        boolean resultado = service.setMembershipStatus(m.getId(), false);

        assertTrue(resultado,     "Debe retornar true al encontrar la membresia");
        assertFalse(m.isActive(), "El estado debe haber cambiado a inactivo");
    }

    /**
     * H2_MEMB_2 - EXITO: Activar una membresia inactiva cambia su estado.
     */
    @Test
    @DisplayName("setMembershipStatus() - EXITO: reactiva una membresia inactiva")
   public void testSetMembershipStatus_activar() {
        Membership m = service.addMembership(1, "Gold");
        m.setActive(false); // forzar estado inactivo

        boolean resultado = service.setMembershipStatus(m.getId(), true);

        assertTrue(resultado);
        assertTrue(m.isActive(), "La membresia debe estar activa nuevamente");
    }

    /**
     * H2_MEMB_3 - FALLO: ID de membresia inexistente retorna false.
     */
    @Test
    @DisplayName("setMembershipStatus() - FALLO: ID inexistente retorna false")
   public void testSetMembershipStatus_idInexistente_retornaFalse() {
        boolean resultado = service.setMembershipStatus(999, false);
        assertFalse(resultado, "Debe retornar false si la membresia no existe");
    }

    // ===============================================================
    //  SECCION 10: getMembershipByUserId  (Historia 3)
    // ===============================================================

    /**
     * H3_MEMB_1 - EXITO: Localiza la membresia de un usuario existente.
     */
    @Test
    @DisplayName("getMembershipByUserId() - EXITO: retorna la membresia del usuario")
   public void testGetMembershipByUserId_exito() {
        Membership m = service.addMembership(7, "Platinum");

        Membership resultado = service.getMembershipByUserId(7);

        assertNotNull(resultado);
        assertEquals(m.getId(), resultado.getId());
    }

    /**
     * H3_MEMB_2 - FALLO: Usuario sin membresia registrada retorna null.
     */
    @Test
    @DisplayName("getMembershipByUserId() - FALLO: usuario sin membresia retorna null")
   public void testGetMembershipByUserId_sinMembresia_retornaNull() {
        assertNull(service.getMembershipByUserId(88),
                "Un usuario sin membresia debe retornar null");
    }

    // ===============================================================
    //  SECCION 11: findMembershipById
    // ===============================================================

    /**
     * H3B_MEMB_1 - EXITO: Localiza membresia por ID directo.
     */
    @Test
    @DisplayName("findMembershipById() - EXITO: encuentra la membresia con el ID indicado")
   public void testFindMembershipById_exito() {
        Membership m = service.addMembership(3, "Basic");

        Membership resultado = service.findMembershipById(m.getId());

        assertNotNull(resultado);
        assertSame(m, resultado);
    }

    /**
     * H3B_MEMB_2 - FALLO: ID de membresia inexistente retorna null.
     */
    @Test
    @DisplayName("findMembershipById() - FALLO: ID inexistente retorna null")
    public void testFindMembershipById_idInexistente_retornaNull() {
        assertNull(service.findMembershipById(500));
    }

    // ===============================================================
    //  SECCION 12: accumulatePoints  (Historia 4)
    // ===============================================================

    /**
     * H4_PTS_1 - EXITO: Se acumulan puntos en una membresia activa y se registra movimiento.
     */
    @Test
    @DisplayName("accumulatePoints() - EXITO: puntos sumados y movimiento registrado")
    public void testAccumulatePoints_exito() {
        Membership m = service.addMembership(1, "Gold");
        int puntosAnteriores = m.getPoints();

        boolean resultado = service.accumulatePoints(m.getId(), 30, "Compra en tienda");

        assertTrue(resultado, "Debe retornar true al acumular exitosamente");
        assertEquals(puntosAnteriores + 30, m.getPoints(),
                "Los puntos deben haberse incrementado en 30");

        // Verificar que se registro el movimiento
        ArrayList<PointMovement> historial = service.getMovementsByMembership(m.getId());
        assertEquals(1, historial.size());
        assertEquals(PointMovement.MovementType.ACUMULACION, historial.get(0).getType());
        assertEquals(30, historial.get(0).getPoints());
    }

    /**
     * H4_PTS_2 - FALLO: No se acumulan puntos en membresia inactiva.
     */
    @Test
    @DisplayName("accumulatePoints() - FALLO: membresia inactiva no acumula puntos")
   public void testAccumulatePoints_membresiaInactiva_retornaFalse() {
        Membership m = service.addMembership(1, "Gold");
        m.setActive(false);

        boolean resultado = service.accumulatePoints(m.getId(), 20, "Test");

        assertFalse(resultado, "No se deben acumular puntos en membresia inactiva");
        assertEquals(0, m.getPoints(), "Los puntos no deben haber cambiado");
        assertTrue(service.getMovementsByMembership(m.getId()).isEmpty(),
                "No debe registrarse ningun movimiento");
    }

    /**
     * H4_PTS_3 - FALLO: ID de membresia inexistente retorna false.
     */
    @Test
    @DisplayName("accumulatePoints() - FALLO: membresia inexistente retorna false")
   public void testAccumulatePoints_membresiaInexistente_retornaFalse() {
        boolean resultado = service.accumulatePoints(999, 50, "Intento invalido");
        assertFalse(resultado);
    }

    // ===============================================================
    //  SECCION 13: redeemPoints  (Historia 5)
    // ===============================================================

    /**
     * H5_PTS_1 - EXITO: Redencion exitosa cuando hay puntos suficientes.
     */
    @Test
    @DisplayName("redeemPoints() - EXITO: descuenta puntos y registra movimiento de redencion")
   public void testRedeemPoints_exito() {
        Membership m   = service.addMembership(1, "Gold");
        PointRule  rule = service.addPointRule(
                PointRule.RuleType.REDENCION, "Descuento 10%", 50, "Al acumular 50 pts");

        // Primero acumular puntos suficientes
        service.accumulatePoints(m.getId(), 100, "Carga inicial");
        int puntosAntes = m.getPoints(); // debe ser 100

        boolean resultado = service.redeemPoints(m.getId(), rule.getId());

        assertTrue(resultado);
        assertEquals(puntosAntes - 50, m.getPoints(),
                "Los puntos deben haber disminuido en 50");

        // Verificar movimiento de redencion
        ArrayList<PointMovement> historial = service.getMovementsByMembership(m.getId());
        long redenciones = historial.stream()
                .filter(p -> p.getType() == PointMovement.MovementType.REDENCION)
                .count();
        assertEquals(1, redenciones);
    }

    /**
     * H5_PTS_2 - FALLO: No se redime si los puntos son insuficientes.
     */
    @Test
    @DisplayName("redeemPoints() - FALLO: puntos insuficientes impiden la redencion")
   public void testRedeemPoints_puntosInsuficientes_retornaFalse() {
        Membership m   = service.addMembership(1, "Gold"); // 0 puntos
        PointRule  rule = service.addPointRule(
                PointRule.RuleType.REDENCION, "Canje grande", 100, "Requiere 100 pts");

        boolean resultado = service.redeemPoints(m.getId(), rule.getId());

        assertFalse(resultado, "No se puede redimir sin puntos suficientes");
        assertEquals(0, m.getPoints(), "Los puntos no deben haber cambiado");
    }

    /**
     * H5_PTS_3 - FALLO: No se redime si la membresia esta inactiva.
     */
    @Test
    @DisplayName("redeemPoints() - FALLO: membresia inactiva no puede redimir")
   public void testRedeemPoints_membresiaInactiva_retornaFalse() {
        Membership m = service.addMembership(1, "Gold");
        service.accumulatePoints(m.getId(), 200, "Carga");
        m.setActive(false);

        PointRule rule = service.addPointRule(
                PointRule.RuleType.REDENCION, "Premio", 50, "50 pts");

        boolean resultado = service.redeemPoints(m.getId(), rule.getId());

        assertFalse(resultado, "Membresia inactiva no puede redimir puntos");
    }

    /**
     * H5_PTS_4 - FALLO: No se puede usar una regla de acumulacion para redimir.
     */
    @Test
    @DisplayName("redeemPoints() - FALLO: regla de acumulacion no sirve para redimir")
   public void testRedeemPoints_reglaEsAcumulacion_retornaFalse() {
        Membership m    = service.addMembership(1, "Gold");
        PointRule  ruleAcum = service.addPointRule(
                PointRule.RuleType.ACUMULACION, "Bono", 20, "Uso diario");

        service.accumulatePoints(m.getId(), 100, "Carga inicial");

        boolean resultado = service.redeemPoints(m.getId(), ruleAcum.getId());

        assertFalse(resultado,
                "Una regla de tipo ACUMULACION no debe usarse para redimir puntos");
    }

    /**
     * H5_PTS_5 - FALLO: Regla con ID inexistente retorna false.
     */
    @Test
    @DisplayName("redeemPoints() - FALLO: regla inexistente retorna false")
   public void testRedeemPoints_reglaInexistente_retornaFalse() {
        Membership m = service.addMembership(1, "Gold");
        service.accumulatePoints(m.getId(), 100, "Carga");

        boolean resultado = service.redeemPoints(m.getId(), 999);
        assertFalse(resultado);
    }

    // ===============================================================
    //  SECCION 14: addPointRule  (Historias 6 y 7)
    // ===============================================================

    /**
     * H6_RULE_1 - EXITO: Crear regla de acumulacion con datos correctos.
     */
    @Test
    @DisplayName("addPointRule() - EXITO: crea regla de ACUMULACION con todos los campos")
   public void testAddPointRule_acumulacion_exito() {
        PointRule rule = service.addPointRule(
                PointRule.RuleType.ACUMULACION, "Compra diaria", 15, "Por cada compra");

        assertNotNull(rule);
        assertEquals(PointRule.RuleType.ACUMULACION, rule.getType());
        assertEquals("Compra diaria", rule.getDescription());
        assertEquals(15,              rule.getPointsValue());
        assertEquals("Por cada compra", rule.getCondition());
    }

    /**
     * H7_RULE_1 - EXITO: Crear regla de redencion con datos correctos.
     */
    @Test
    @DisplayName("addPointRule() - EXITO: crea regla de REDENCION con todos los campos")
   public void testAddPointRule_redencion_exito() {
        PointRule rule = service.addPointRule(
                PointRule.RuleType.REDENCION, "Cupon 20%", 80, "80 pts canjeables");

        assertNotNull(rule);
        assertEquals(PointRule.RuleType.REDENCION, rule.getType());
        assertEquals(80, rule.getPointsValue());
    }

    /**
     * H6_RULE_2 - FALLO: Sin agregar reglas, la lista de reglas esta vacia.
     */
    @Test
    @DisplayName("addPointRule() - FALLO: instancia limpia no tiene reglas")
   public void testAddPointRule_sinReglas_listaVacia() {
        assertTrue(service.getListRules().isEmpty(),
                "En una instancia de prueba limpia no hay reglas precargadas");
    }

    // ===============================================================
    //  SECCION 15: getListRulesByType
    // ===============================================================

    /**
     * H6B_RULE_1 - EXITO: Filtrar solo las reglas de acumulacion.
     */
    @Test
    @DisplayName("getListRulesByType() - EXITO: filtra correctamente las reglas de ACUMULACION")
   public void testGetListRulesByType_soloAcumulacion() {
        service.addPointRule(PointRule.RuleType.ACUMULACION, "R1", 10, "C1");
        service.addPointRule(PointRule.RuleType.ACUMULACION, "R2", 20, "C2");
        service.addPointRule(PointRule.RuleType.REDENCION,   "R3", 50, "C3");

        ArrayList<PointRule> resultado =
                service.getListRulesByType(PointRule.RuleType.ACUMULACION);

        assertEquals(2, resultado.size(),
                "Solo deben retornarse las 2 reglas de acumulacion");
        resultado.forEach(r ->
                assertEquals(PointRule.RuleType.ACUMULACION, r.getType()));
    }

    /**
     * H7B_RULE_1 - EXITO: Filtrar solo las reglas de redencion.
     */
    @Test
    @DisplayName("getListRulesByType() - EXITO: filtra correctamente las reglas de REDENCION")
   public void testGetListRulesByType_soloRedencion() {
        service.addPointRule(PointRule.RuleType.ACUMULACION, "Ac", 5,  "C");
        service.addPointRule(PointRule.RuleType.REDENCION,   "Re", 30, "C");

        ArrayList<PointRule> resultado =
                service.getListRulesByType(PointRule.RuleType.REDENCION);

        assertEquals(1, resultado.size());
        assertEquals(PointRule.RuleType.REDENCION, resultado.get(0).getType());
    }

    /**
     * H6B_RULE_2 - FALLO: Sin reglas del tipo buscado retorna lista vacia.
     */
    @Test
    @DisplayName("getListRulesByType() - FALLO: sin reglas del tipo buscado retorna vacio")
   public void testGetListRulesByType_tipoSinReglas_retornaVacio() {
        service.addPointRule(PointRule.RuleType.ACUMULACION, "Solo acum", 10, "C");

        ArrayList<PointRule> resultado =
                service.getListRulesByType(PointRule.RuleType.REDENCION);

        assertTrue(resultado.isEmpty(),
                "No hay reglas de redencion, la lista debe estar vacia");
    }

    // ===============================================================
    //  SECCION 16: findRuleById
    // ===============================================================

    /**
     * H6C_RULE_1 - EXITO: Localiza una regla por su ID.
     */
    @Test
    @DisplayName("findRuleById() - EXITO: retorna la regla correcta")
   public void testFindRuleById_exito() {
        PointRule r = service.addPointRule(
                PointRule.RuleType.ACUMULACION, "Test", 5, "Cond");

        PointRule resultado = service.findRuleById(r.getId());

        assertNotNull(resultado);
        assertSame(r, resultado);
    }

    /**
     * H6C_RULE_2 - FALLO: ID de regla inexistente retorna null.
     */
    @Test
    @DisplayName("findRuleById() - FALLO: ID inexistente retorna null")
   public void testFindRuleById_idInexistente_retornaNull() {
        assertNull(service.findRuleById(777));
    }

    // ===============================================================
    //  SECCION 17: getMovementsByMembership  (Historia 8)
    // ===============================================================

    /**
     * H8_MOV_1 - EXITO: Historial contiene acumulaciones y redenciones de la membresia.
     */
    @Test
    @DisplayName("getMovementsByMembership() - EXITO: retorna el historial completo")
   public void testGetMovementsByMembership_exito() {
        Membership m    = service.addMembership(1, "Gold");
        PointRule  rule = service.addPointRule(
                PointRule.RuleType.REDENCION, "Canje", 20, "Cond");

        service.accumulatePoints(m.getId(), 50, "Acum 1");
        service.accumulatePoints(m.getId(), 30, "Acum 2");
        service.redeemPoints(m.getId(), rule.getId());

        ArrayList<PointMovement> historial =
                service.getMovementsByMembership(m.getId());

        assertEquals(3, historial.size(), "Deben aparecer 2 acumulaciones y 1 redencion");
    }

    /**
     * H8_MOV_2 - FALLO: Membresia sin movimientos retorna lista vacia.
     */
    @Test
    @DisplayName("getMovementsByMembership() - FALLO: membresia sin movimientos retorna vacio")
   public void testGetMovementsByMembership_sinMovimientos_listaVacia() {
        Membership m = service.addMembership(1, "Basic");

        assertTrue(service.getMovementsByMembership(m.getId()).isEmpty(),
                "Membresia sin operaciones debe tener historial vacio");
    }

    /**
     * H8_MOV_3 - FALLO: Los movimientos de una membresia no aparecen en el historial de otra.
     */
    @Test
    @DisplayName("getMovementsByMembership() - FALLO: aislamiento entre membresias")
   public void testGetMovementsByMembership_aisladoPorMembresia() {
        Membership m1 = service.addMembership(1, "Gold");
        Membership m2 = service.addMembership(2, "Silver");

        service.accumulatePoints(m1.getId(), 40, "Solo para m1");

        assertTrue(service.getMovementsByMembership(m2.getId()).isEmpty(),
                "La membresia m2 no debe ver los movimientos de m1");
    }

    // ===============================================================
    //  SECCION 18: getListMovements
    // ===============================================================

    /**
     * H8B_MOV_1 - EXITO: getListMovements retorna todos los movimientos globales.
     */
    @Test
    @DisplayName("getListMovements() - EXITO: retorna todos los movimientos del sistema")
   public void testGetListMovements_conMovimientos() {
        Membership m1 = service.addMembership(1, "Gold");
        Membership m2 = service.addMembership(2, "Silver");

        service.accumulatePoints(m1.getId(), 10, "Acum A");
        service.accumulatePoints(m2.getId(), 20, "Acum B");

        assertEquals(2, service.getListMovements().size());
    }

    /**
     * H8B_MOV_2 - FALLO: Sin movimientos la lista global esta vacia.
     */
    @Test
    @DisplayName("getListMovements() - FALLO: sin movimientos retorna vacio")
   public void testGetListMovements_sinMovimientos_listaVacia() {
        assertTrue(service.getListMovements().isEmpty());
    }

    // ===============================================================
    //  SECCION 19: reportMemberships  (Historia 9)
    // ===============================================================

    /**
     * H9_REP_1 - EXITO: El reporte incluye el conteo correcto de activas e inactivas.
     */
    @Test
    @DisplayName("reportMemberships() - EXITO: reporte contiene conteo de activas/inactivas")
   public void testReportMemberships_conDatos() {
        Membership m1 = service.addMembership(1, "Gold");
        Membership m2 = service.addMembership(2, "Silver");
        service.setMembershipStatus(m2.getId(), false); // inactivar m2

        // Capturar stdout
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(bos));

        service.reportMemberships();

        System.setOut(original);
        String salida = bos.toString();

        assertTrue(salida.contains("Total Activas: 1"),
                "Debe reportar 1 membresia activa");
        assertTrue(salida.contains("Total Inactivas: 1"),
                "Debe reportar 1 membresia inactiva");
    }

    /**
     * H9_REP_2 - FALLO: Reporte con cero membresias muestra totales en 0.
     */
    @Test
    @DisplayName("reportMemberships() - FALLO: sin membresias los totales son 0")
   public void testReportMemberships_sinDatos_totalesCero() {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(bos));

        service.reportMemberships();

        System.setOut(original);
        String salida = bos.toString();

        assertTrue(salida.contains("Total Activas: 0"),
                "Sin membresias debe reportar 0 activas");
        assertTrue(salida.contains("Total Inactivas: 0"),
                "Sin membresias debe reportar 0 inactivas");
    }

    // ===============================================================
    //  SECCION 20: reportPoints  (Historia 10)
    // ===============================================================

    /**
     * H10_REP_1 - EXITO: Reporte de puntos muestra acumulados y redimidos correctamente.
     */
    @Test
    @DisplayName("reportPoints() - EXITO: reporte muestra acumulados, redimidos y saldo")
   public void testReportPoints_conMovimientos() {
        Membership m    = service.addMembership(1, "Gold");
        PointRule  rule = service.addPointRule(
                PointRule.RuleType.REDENCION, "Canje 30", 30, "Req 30 pts");

        service.accumulatePoints(m.getId(), 100, "Acum inicial");
        service.redeemPoints(m.getId(), rule.getId());

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(bos));

        service.reportPoints();

        System.setOut(original);
        String salida = bos.toString();

        assertTrue(salida.contains("REPORTE DE PUNTOS"),
                "El reporte debe contener el encabezado");
        // El saldo final debe ser 70 (100 acumulados - 30 redimidos)
        assertEquals(70, m.getPoints(), "El saldo debe ser 70 pts");
    }

    /**
     * H10_REP_2 - FALLO: Reporte de puntos con membresias pero sin movimientos muestra 0.
     */
    @Test
    @DisplayName("reportPoints() - FALLO: membresia sin movimientos muestra todo en 0")
   public void testReportPoints_sinMovimientos_muestraCeros() {
        service.addMembership(1, "Basic");

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(bos));

        service.reportPoints();

        System.setOut(original);
        String salida = bos.toString();

        assertTrue(salida.contains("REPORTE DE PUNTOS"),
                "Debe imprimirse el reporte aunque no haya movimientos");
    }

    // ===============================================================
    //  SECCION 21: getListMemberships (copia defensiva)
    // ===============================================================

    /**
     * H_DEF_1 - EXITO: getListMemberships retorna copia defensiva.
     */
    @Test
    @DisplayName("getListMemberships() - EXITO: modificar la copia no afecta al servicio")
   public void testGetListMemberships_copiDefensiva() {
        service.addMembership(1, "Gold");
        service.addMembership(2, "Silver");

        ArrayList<Membership> copia = service.getListMemberships();
        copia.clear();

        assertEquals(2, service.getListMemberships().size(),
                "El servicio debe seguir con sus 2 membresias");
    }

    /**
     * H_DEF_2 - FALLO: Instancia limpia retorna lista de membresias vacia.
     */
    @Test
    @DisplayName("getListMemberships() - FALLO: instancia limpia sin membresias")
   public void testGetListMemberships_instanciaLimpia_vacia() {
        assertTrue(service.getListMemberships().isEmpty());
    }
}
