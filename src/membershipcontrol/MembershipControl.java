package membershipcontrol;

import Data.*;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * 
 * @author Julian Francisco Aguilar Salas
 */
public class MembershipControl {

    static Scanner scanner = new Scanner(System.in);
    static Service service = Service.getInstance();
    static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("=============================================");
        System.out.println("   BIENVENIDO AL SISTEMA MEMBERSHIPCONTROL  ");
        System.out.println("=============================================");

        login();

        if (currentUser == null) {
            System.out.println("Acceso denegado. Cerrando sistema.");
            return;
        }

        if (currentUser.getPerm() == 0) {
            menuAdmin();
        } else {
            menuUser();
        }
    }

    // =========================================================
    //  LOGIN
    // =========================================================
    static void login() {
        int attempts = 0;
        while (attempts < 3) {
            System.out.print("\nNombre de usuario: ");
            String name = scanner.nextLine().trim();
            System.out.print("Contraseña: ");
            String pass = scanner.nextLine().trim();

            currentUser = service.findUserByNameAndPass(name, pass);
            if (currentUser != null) {
                System.out.println("\nAcceso concedido. Bienvenido, " + currentUser.getName() + "!");
                return;
            }
            attempts++;
            System.out.println("Credenciales incorrectas. Intentos restantes: " + (3 - attempts));
        }
    }

    // =========================================================
    //  MENÚ ADMINISTRADOR
    // =========================================================
    static void menuAdmin() {
        int option;
        do {
            System.out.println("\n========== MENÚ ADMINISTRADOR ==========");
            System.out.println("  1. Registrar nueva membresía            (H1)");
            System.out.println("  2. Activar / Desactivar membresía       (H2)");
            System.out.println("  3. Definir regla de acumulación         (H6)");
            System.out.println("  4. Definir regla de redención           (H7)");
            System.out.println("  5. Ver todas las reglas");
            System.out.println("  6. Reporte de membresías activas/inact. (H9)");
            System.out.println("  7. Reporte de puntos                    (H10)");
            System.out.println("  8. Listar usuarios");
            System.out.println("  9. Registrar nuevo usuario");
            System.out.println("  0. Salir");
            System.out.println("=========================================");
            System.out.print("Opción: ");
            option = readInt();

            switch (option) {
                case 1: adminRegisterMembership(); break;
                case 2: adminToggleMembership();   break;
                case 3: adminAddRule(PointRule.RuleType.ACUMULACION); break;
                case 4: adminAddRule(PointRule.RuleType.REDENCION);   break;
                case 5: adminListRules();           break;
                case 6: service.reportMemberships(); break;
                case 7: service.reportPoints();      break;
                case 8: adminListUsers();            break;
                case 9: adminRegisterUser();         break;
                case 0: System.out.println("Sesión cerrada. ¡Hasta luego!"); break;
                default: System.out.println("Opción inválida.");
            }
        } while (option != 0);
    }

    // ---- Historia 1: Registrar membresía ----
    static void adminRegisterMembership() {
        System.out.println("\n-- Registrar nueva membresía --");
        adminListUsers();
        System.out.print("ID del usuario: ");
        int userId = readInt();
        User u = service.findUserById(userId);
        if (u == null) { System.out.println("Usuario no encontrado."); return; }

        System.out.print("Tipo de membresía (ej. Basic / Silver / Gold / Platinum): ");
        String type = scanner.nextLine().trim();

        Membership m = service.addMembership(userId, type);
        System.out.println("Membresía registrada exitosamente: " + m);
    }

    // ---- Historia 2: Activar/Desactivar membresía ----
    static void adminToggleMembership() {
        System.out.println("\n-- Activar / Desactivar membresía --");
        service.reportMemberships();
        System.out.print("ID de la membresía: ");
        int id = readInt();
        System.out.print("¿Activar (1) o Desactivar (0)? ");
        int action = readInt();
        boolean result = service.setMembershipStatus(id, action == 1);
        if (result) {
            System.out.println("Estado actualizado correctamente.");
        } else {
            System.out.println("No se encontró la membresía.");
        }
    }

    // ---- Historias 6 y 7: Definir reglas ----
    static void adminAddRule(PointRule.RuleType type) {
        System.out.println("\n-- Definir regla de " + type + " --");
        System.out.print("Descripción: ");
        String desc = scanner.nextLine().trim();
        System.out.print("Puntos: ");
        int points = readInt();
        System.out.print("Condición: ");
        String condition = scanner.nextLine().trim();

        PointRule rule = service.addPointRule(type, desc, points, condition);
        System.out.println("Regla creada: " + rule);
    }

    static void adminListRules() {
        System.out.println("\n-- Reglas de Acumulación --");
        for (PointRule r : service.getListRulesByType(PointRule.RuleType.ACUMULACION)) {
            System.out.println("  " + r);
        }
        System.out.println("\n-- Reglas de Redención --");
        for (PointRule r : service.getListRulesByType(PointRule.RuleType.REDENCION)) {
            System.out.println("  " + r);
        }
    }

    static void adminListUsers() {
        System.out.println("\n-- Usuarios registrados --");
        for (User u : service.getListUsers()) {
            System.out.printf("  ID: %d | Nombre: %s | Rol: %s%n",
                    u.getId(), u.getName(), u.getPerm() == 0 ? "Admin" : "Usuario");
        }
    }

    static void adminRegisterUser() {
        System.out.println("\n-- Registrar nuevo usuario --");
        System.out.print("Nombre: ");
        String name = scanner.nextLine().trim();
        System.out.print("Contraseña: ");
        String pass = scanner.nextLine().trim();
        System.out.print("Rol (0=Admin, 1=Usuario): ");
        int perm = readInt();

        User u = new User(0, name, pass, perm);
        service.addUser(u);
        System.out.println("Usuario creado con ID: " + u.getId());
    }

    // =========================================================
    //  MENÚ USUARIO
    // =========================================================
    static void menuUser() {
        int option;
        do {
            System.out.println("\n========== MENÚ USUARIO ==========");
            System.out.println("  1. Consultar estado de mi membresía    (H3)");
            System.out.println("  2. Acumular puntos                     (H4)");
            System.out.println("  3. Redimir puntos                      (H5)");
            System.out.println("  4. Ver historial de movimientos        (H8)");
            System.out.println("  0. Salir");
            System.out.println("===================================");
            System.out.print("Opción: ");
            option = readInt();

            switch (option) {
                case 1: userCheckMembership();   break;
                case 2: userAccumulatePoints();  break;
                case 3: userRedeemPoints();      break;
                case 4: userViewHistory();       break;
                case 0: System.out.println("Sesión cerrada. ¡Hasta luego!"); break;
                default: System.out.println("Opción inválida.");
            }
        } while (option != 0);
    }

    // ---- Historia 3: Consultar estado ----
    static void userCheckMembership() {
        Membership m = service.getMembershipByUserId(currentUser.getId());
        if (m == null) {
            System.out.println("No tiene una membresía registrada.");
        } else {
            System.out.println("\n-- Estado de su membresía --");
            System.out.println("  " + m);
        }
    }

    // ---- Historia 4: Acumular puntos ----
    static void userAccumulatePoints() {
        Membership m = service.getMembershipByUserId(currentUser.getId());
        if (m == null) { System.out.println("No tiene membresía registrada."); return; }
        if (!m.isActive()) { System.out.println("Su membresía está inactiva."); return; }

        System.out.println("\n-- Reglas de acumulación disponibles --");
        ArrayList<PointRule> rules = service.getListRulesByType(PointRule.RuleType.ACUMULACION);
        for (PointRule r : rules) System.out.println("  " + r);

        System.out.print("ID de la regla a aplicar: ");
        int ruleId = readInt();
        PointRule rule = service.findRuleById(ruleId);
        if (rule == null || rule.getType() != PointRule.RuleType.ACUMULACION) {
            System.out.println("Regla de acumulación no encontrada.");
            return;
        }

        boolean ok = service.accumulatePoints(m.getId(), rule.getPointsValue(), rule.getDescription());
        if (ok) {
            System.out.printf("Se acumularon %d puntos. Saldo actual: %d%n",
                    rule.getPointsValue(), m.getPoints());
        } else {
            System.out.println("No se pudo acumular puntos.");
        }
    }

    // ---- Historia 5: Redimir puntos ----
    static void userRedeemPoints() {
        Membership m = service.getMembershipByUserId(currentUser.getId());
        if (m == null) { System.out.println("No tiene membresía registrada."); return; }
        if (!m.isActive()) { System.out.println("Su membresía está inactiva."); return; }

        System.out.println("\n-- Beneficios disponibles para redimir --");
        ArrayList<PointRule> rules = service.getListRulesByType(PointRule.RuleType.REDENCION);
        for (PointRule r : rules) System.out.println("  " + r);

        System.out.printf("Puntos actuales: %d%n", m.getPoints());
        System.out.print("ID del beneficio a redimir: ");
        int ruleId = readInt();

        boolean ok = service.redeemPoints(m.getId(), ruleId);
        if (ok) {
            System.out.println("Redención exitosa. Saldo actual: " + m.getPoints());
        } else {
            System.out.println("No se pudo redimir. Verifique que tenga puntos suficientes.");
        }
    }

    // ---- Historia 8: Historial ----
    static void userViewHistory() {
        Membership m = service.getMembershipByUserId(currentUser.getId());
        if (m == null) { System.out.println("No tiene membresía registrada."); return; }

        ArrayList<PointMovement> history = service.getMovementsByMembership(m.getId());
        if (history.isEmpty()) {
            System.out.println("No hay movimientos registrados.");
            return;
        }
        System.out.println("\n-- Historial de movimientos --");
        for (PointMovement pm : history) {
            System.out.println("  " + pm);
        }
    }

    // =========================================================
    //  UTILIDAD – Leer entero de forma segura
    // =========================================================
    static int readInt() {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Por favor ingrese un número válido: ");
            }
        }
    }
}
