package Data;

import java.util.Date;

/**
 * @author Julian Francisco Aguilar Salas
 */
public class Membership {

    private int id;
    private int userId;
    private String membershipType;
    private boolean active;
    private int points;
    private Date createdAt;

    public Membership() {
    }

    public Membership(int id, int userId, String membershipType) {
        this.id = id;
        this.userId = userId;
        this.membershipType = membershipType;
        this.active = true;
        this.points = 0;
        this.createdAt = new Date();
    }

    // ---- Getters & Setters ----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(String membershipType) {
        this.membershipType = membershipType;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

}
