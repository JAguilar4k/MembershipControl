package Data;

/**
 * Define una regla de acumulación o redención de puntos.
 * @author Julian Francisco Aguilar Salas
 */
public class PointRule {

    public enum RuleType {
        ACUMULACION, REDENCION
    }

    private int id;
    private RuleType type;
    private String description;
    private int pointsValue;   // Puntos a otorgar (acumulación) o costo (redención)
    private String condition;  // Descripción de la condición para aplicar la regla

    public PointRule() {
    }

    public PointRule(int id, RuleType type, String description, int pointsValue, String condition) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.pointsValue = pointsValue;
        this.condition = condition;
    }

    // ---- Getters & Setters ----

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public RuleType getType() { return type; }
    public void setType(RuleType type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getPointsValue() { return pointsValue; }
    public void setPointsValue(int pointsValue) { this.pointsValue = pointsValue; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    @Override
    public String toString() {
        return String.format("[ID: %d | Tipo: %s | Descripción: %s | Puntos: %d | Condición: %s]",
                id, type, description, pointsValue, condition);
    }
}
