package Data;

import java.util.Date;

/**
 * Registra cada movimiento de puntos (acumulación o redención) de una membresía.
 * @author Julian Francisco Aguilar Salas
 */
public class PointMovement {

    public enum MovementType {
        ACUMULACION, REDENCION
    }

    private int id;
    private int membershipId;
    private MovementType type;
    private int points;
    private String description;
    private Date date;

    public PointMovement() {
    }

    public PointMovement(int id, int membershipId, MovementType type, int points, String description) {
        this.id = id;
        this.membershipId = membershipId;
        this.type = type;
        this.points = points;
        this.description = description;
        this.date = new Date();
    }

    // ---- Getters & Setters ----

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMembershipId() { return membershipId; }
    public void setMembershipId(int membershipId) { this.membershipId = membershipId; }

    public MovementType getType() { return type; }
    public void setType(MovementType type) { this.type = type; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    @Override
    public String toString() {
        return String.format("[ID: %d | Membresía: %d | Tipo: %s | Puntos: %d | Desc: %s | Fecha: %s]",
                id, membershipId, type, points, description, date);
    }
}
