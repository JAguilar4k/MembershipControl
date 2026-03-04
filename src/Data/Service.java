package Data;

import java.util.ArrayList;

/**
 * Singleton central del sistema. Gestiona Usuarios, Membresias, Reglas y Movimientos.
 *
 * <p>Patron de diseno: Singleton. Una unica instancia compartida por toda la aplicacion.</p>
 *
 * @author Julian Francisco Aguilar Salas
 */
public class Service {

    /** Instancia unica del Singleton. */
    public static Service structure;

    // --- Colecciones internas de datos ---
    private ArrayList<User>          users;
    private ArrayList<Membership>    memberships;
    private ArrayList<PointRule>     pointRules;
    private ArrayList<PointMovement> pointMovements;

    // --- Contadores autoincrementales de ID ---
    private int userIdCounter       = 3;
    private int membershipIdCounter = 1;
    private int ruleIdCounter       = 1;
    private int movementIdCounter   = 1;

    /**
     * Constructor privado. Inicializa las colecciones y carga datos de ejemplo.
     * Solo se invoca desde {@link #getInstance()}.
     */
    private Service() {
        initCollections();
        loadSeedData();
    }

    /**
     * Constructor de paquete utilizado exclusivamente en pruebas unitarias.
     * Crea una instancia limpia sin datos precargados.
     *
     * @param forTesting Debe ser {@code true} para activar este modo.
     */
    Service(boolean forTesting) {
        initCollections();
        // No se cargan datos semilla: el test controla el estado inicial.
    }

    /** Inicializa los ArrayList internos. */
    private void initCollections() {
        users          = new ArrayList<>();
        memberships    = new ArrayList<>();
        pointRules     = new ArrayList<>();
        pointMovements = new ArrayList<>();
    }

    /** Carga usuarios, membresias y reglas de ejemplo para el entorno de produccion. */
    private void loadSeedData() {
        users.add(new User(1, "Admin",  "Admin123",  0));
        users.add(new User(2, "Julian", "Julian123", 1));

        memberships.add(new Membership(membershipIdCounter++, 2, "Gold"));

        pointRules.add(new PointRule(ruleIdCounter++, PointRule.RuleType.ACUMULACION,
                "Uso diario del servicio", 10, "Por cada uso del servicio"));
        pointRules.add(new PointRule(ruleIdCounter++, PointRule.RuleType.REDENCION,
                "Descuento en factura", 50, "Canje por beneficio de descuento"));
    }

    // =========================================================
    //  PATRON SINGLETON
    // =========================================================

    /**
     * Devuelve la instancia unica del servicio, creandola si no existe.
     *
     * @return La instancia Singleton de {@link Service}.
     */
    public static Service getInstance() {
        if (structure == null) {
            structure = new Service();
        }
        return structure;
    }

    /**
     * Destruye la instancia Singleton actual.
     * <strong>Uso exclusivo en pruebas unitarias</strong> para garantizar
     * aislamiento entre casos de prueba ({@code @BeforeEach}).
     */
    public static void resetInstance() {
        structure = null;
    }

    // =========================================================
    //  GESTION DE USUARIOS
    // =========================================================

    /**
     * Agrega un nuevo usuario asignandole un ID autoincrementado.
     *
     * @param element Usuario a agregar. Su campo {@code id} sera sobreescrito.
     */
    public void addUser(User element) {
        element.setId(userIdCounter++);
        users.add(element);
    }

    /**
     * Elimina el usuario cuyo ID coincide con el parametro.
     *
     * @param id Identificador del usuario a eliminar.
     */
    public void removeUser(int id) {
        users.removeIf(u -> u.getId() == id);
    }

    /**
     * Retorna una copia defensiva de la lista de usuarios.
     *
     * @return Lista de usuarios registrados.
     */
    public ArrayList<User> getListUsers() {
        return new ArrayList<>(users);
    }

    /**
     * Reemplaza los datos del usuario identificado por {@code id}.
     *
     * @param id      ID del usuario a modificar.
     * @param element Nuevo objeto {@link User} con los datos actualizados.
     */
    public void modUser(int id, User element) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == id) {
                users.set(i, element);
                return;
            }
        }
    }

    /**
     * Busca un usuario por su ID.
     *
     * @param id ID a buscar.
     * @return El {@link User} encontrado, o {@code null} si no existe.
     */
    public User findUserById(int id) {
        for (User u : users) {
            if (u.getId() == id) return u;
        }
        return null;
    }

    /**
     * Autentica un usuario por nombre y contrasena.
     *
     * @param name Nombre de usuario.
     * @param pass Contrasena en texto plano.
     * @return El {@link User} autenticado, o {@code null} si las credenciales son invalidas.
     */
    public User findUserByNameAndPass(String name, String pass) {
        for (User u : users) {
            if (u.getName().equals(name) && u.getPass().equals(pass)) return u;
        }
        return null;
    }

    // =========================================================
    //  HISTORIA 1 - Registrar membresia
    // =========================================================

    /**
     * Crea y registra una nueva membresia activa para un usuario.
     *
     * @param userId         ID del usuario dueno de la membresia.
     * @param membershipType Tipo de membresia (ej. Basic, Gold, Platinum).
     * @return La {@link Membership} recien creada.
     */
    public Membership addMembership(int userId, String membershipType) {
        Membership m = new Membership(membershipIdCounter++, userId, membershipType);
        memberships.add(m);
        return m;
    }

    // =========================================================
    //  HISTORIA 2 - Activar / Desactivar membresia
    // =========================================================

    /**
     * Cambia el estado activo/inactivo de una membresia.
     *
     * @param membershipId ID de la membresia a modificar.
     * @param active       {@code true} para activar, {@code false} para desactivar.
     * @return {@code true} si se encontro y modifico la membresia; {@code false} si no existe.
     */
    public boolean setMembershipStatus(int membershipId, boolean active) {
        Membership m = findMembershipById(membershipId);
        if (m != null) {
            m.setActive(active);
            return true;
        }
        return false;
    }

    // =========================================================
    //  HISTORIA 3 - Consultar estado de membresia
    // =========================================================

    /**
     * Obtiene la membresia asociada a un usuario por su ID de usuario.
     *
     * @param userId ID del usuario.
     * @return La {@link Membership} del usuario, o {@code null} si no tiene.
     */
    public Membership getMembershipByUserId(int userId) {
        for (Membership m : memberships) {
            if (m.getUserId() == userId) return m;
        }
        return null;
    }

    /**
     * Busca una membresia por su ID.
     *
     * @param membershipId ID de la membresia.
     * @return La {@link Membership} encontrada, o {@code null} si no existe.
     */
    public Membership findMembershipById(int membershipId) {
        for (Membership m : memberships) {
            if (m.getId() == membershipId) return m;
        }
        return null;
    }

    /**
     * Retorna una copia defensiva de la lista de membresias.
     *
     * @return Lista de todas las membresias.
     */
    public ArrayList<Membership> getListMemberships() {
        return new ArrayList<>(memberships);
    }

    // =========================================================
    //  HISTORIA 4 - Acumular puntos
    // =========================================================

    /**
     * Acumula puntos en una membresia activa y registra el movimiento.
     *
     * @param membershipId ID de la membresia.
     * @param points       Cantidad de puntos a sumar (debe ser positivo).
     * @param description  Descripcion del motivo de acumulacion.
     * @return {@code true} si se acumularon; {@code false} si la membresia no existe o esta inactiva.
     */
    public boolean accumulatePoints(int membershipId, int points, String description) {
        Membership m = findMembershipById(membershipId);
        if (m == null || !m.isActive()) return false;
        m.setPoints(m.getPoints() + points);
        pointMovements.add(new PointMovement(
                movementIdCounter++, membershipId,
                PointMovement.MovementType.ACUMULACION, points, description));
        return true;
    }

    // =========================================================
    //  HISTORIA 5 - Redimir puntos
    // =========================================================

    /**
     * Redime puntos de una membresia activa usando una regla de redencion existente.
     *
     * <p>Condiciones para que sea exitoso:</p>
     * <ul>
     *   <li>La membresia debe existir y estar activa.</li>
     *   <li>La regla debe existir y ser de tipo REDENCION.</li>
     *   <li>Los puntos de la membresia deben ser suficientes.</li>
     * </ul>
     *
     * @param membershipId ID de la membresia.
     * @param ruleId       ID de la regla de redencion a aplicar.
     * @return {@code true} si se realizo la redencion; {@code false} en caso contrario.
     */
    public boolean redeemPoints(int membershipId, int ruleId) {
        Membership m    = findMembershipById(membershipId);
        PointRule  rule = findRuleById(ruleId);

        if (m == null || !m.isActive())                            return false;
        if (rule == null || rule.getType() != PointRule.RuleType.REDENCION) return false;
        if (m.getPoints() < rule.getPointsValue())                 return false;

        m.setPoints(m.getPoints() - rule.getPointsValue());
        pointMovements.add(new PointMovement(
                movementIdCounter++, membershipId,
                PointMovement.MovementType.REDENCION,
                rule.getPointsValue(), rule.getDescription()));
        return true;
    }

    // =========================================================
    //  HISTORIA 6 y 7 - Definir reglas de puntos
    // =========================================================

    /**
     * Crea y almacena una nueva regla de acumulacion o redencion.
     *
     * @param type        Tipo de regla ({@link PointRule.RuleType#ACUMULACION} o
     *                    {@link PointRule.RuleType#REDENCION}).
     * @param description Descripcion legible de la regla.
     * @param pointsValue Puntos otorgados (acumulacion) o costo (redencion).
     * @param condition   Condicion que activa la regla.
     * @return La {@link PointRule} creada.
     */
    public PointRule addPointRule(PointRule.RuleType type, String description,
                                   int pointsValue, String condition) {
        PointRule rule = new PointRule(ruleIdCounter++, type, description, pointsValue, condition);
        pointRules.add(rule);
        return rule;
    }

    /**
     * Retorna una copia defensiva de todas las reglas registradas.
     *
     * @return Lista de reglas de puntos.
     */
    public ArrayList<PointRule> getListRules() {
        return new ArrayList<>(pointRules);
    }

    /**
     * Filtra las reglas por tipo.
     *
     * @param type Tipo de regla a filtrar.
     * @return Lista de reglas del tipo indicado.
     */
    public ArrayList<PointRule> getListRulesByType(PointRule.RuleType type) {
        ArrayList<PointRule> result = new ArrayList<>();
        for (PointRule r : pointRules) {
            if (r.getType() == type) result.add(r);
        }
        return result;
    }

    /**
     * Busca una regla por su ID.
     *
     * @param id ID de la regla.
     * @return La {@link PointRule} encontrada, o {@code null} si no existe.
     */
    public PointRule findRuleById(int id) {
        for (PointRule r : pointRules) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    // =========================================================
    //  HISTORIA 8 - Historial de movimientos
    // =========================================================

    /**
     * Devuelve todos los movimientos de puntos de una membresia especifica.
     *
     * @param membershipId ID de la membresia.
     * @return Lista de {@link PointMovement} asociados a esa membresia.
     */
    public ArrayList<PointMovement> getMovementsByMembership(int membershipId) {
        ArrayList<PointMovement> result = new ArrayList<>();
        for (PointMovement pm : pointMovements) {
            if (pm.getMembershipId() == membershipId) result.add(pm);
        }
        return result;
    }

    /**
     * Retorna una copia defensiva de todos los movimientos de puntos.
     *
     * @return Lista global de movimientos.
     */
    public ArrayList<PointMovement> getListMovements() {
        return new ArrayList<>(pointMovements);
    }

    // =========================================================
    //  HISTORIA 9  - Reporte de membresias activas/inactivas
    //  HISTORIA 10 - Reporte de puntos acumulados/redimidos
    // =========================================================

    /**
     * Imprime en consola un reporte tabular de todas las membresias,
     * indicando estado (Activa/Inactiva) y puntos actuales.
     * Al final muestra el total de activas e inactivas.
     */
    public void reportMemberships() {
        int active = 0, inactive = 0;
        System.out.println("\n========== REPORTE DE MEMBRESIAS ==========");
        System.out.printf("  %-4s %-12s %-10s %-10s %-8s%n",
                "ID", "Usuario", "Tipo", "Estado", "Puntos");
        System.out.println("  ------------------------------------------");
        for (Membership m : memberships) {
            User u = findUserById(m.getUserId());
            String userName = (u != null) ? u.getName() : "Desconocido";
            System.out.printf("  %-4d %-12s %-10s %-10s %-8d%n",
                    m.getId(), userName, m.getMembershipType(),
                    m.isActive() ? "Activa" : "Inactiva", m.getPoints());
            if (m.isActive()) active++; else inactive++;
        }
        System.out.println("  ------------------------------------------");
        System.out.printf("  Total Activas: %d | Total Inactivas: %d%n", active, inactive);
        System.out.println("============================================\n");
    }

    /**
     * Imprime en consola un reporte de puntos acumulados y redimidos
     * por cada membresia, junto con el saldo actual.
     */
    public void reportPoints() {
        System.out.println("\n========== REPORTE DE PUNTOS ==========");
        System.out.printf("  %-6s %-12s %-12s %-10s %-8s%n",
                "MembID", "Usuario", "Acumulados", "Redimidos", "Saldo");
        System.out.println("  ----------------------------------------");
        for (Membership m : memberships) {
            int accumulated = 0, redeemed = 0;
            for (PointMovement pm : pointMovements) {
                if (pm.getMembershipId() == m.getId()) {
                    if (pm.getType() == PointMovement.MovementType.ACUMULACION)
                        accumulated += pm.getPoints();
                    else
                        redeemed    += pm.getPoints();
                }
            }
            User u = findUserById(m.getUserId());
            String userName = (u != null) ? u.getName() : "Desconocido";
            System.out.printf("  %-6d %-12s %-12d %-10d %-8d%n",
                    m.getId(), userName, accumulated, redeemed, m.getPoints());
        }
        System.out.println("========================================\n");
    }
}
