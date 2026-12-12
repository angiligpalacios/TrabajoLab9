/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parcelsystem.model;

/**
 *
 * @author ANGILI PALACIOS
 */
public enum Priority {
    URGENT(1, "Urgente"),
    HIGH(2, "Alta"),
    NORMAL(3, "Normal"),
    LOW(4, "Baja");

    private int level;
    private String text;

    private Priority(int level, String text) {
        this.level = level;
        this.text = text;
    }

    public int getLevel() {
        return level;
    }

    public String toString() {
        return text;
    }
}
