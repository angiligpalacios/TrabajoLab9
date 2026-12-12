/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parcelsystem.model;

/**
 *
 * @author ANGILI PALACIOS
 */
public enum DriverState {
    AVAILABLE("Disponible"),
    LOADING("Cargando"),
    ON_ROUTE("En ruta"),
    DELIVERING("Entregando"),
    RETURNING("Regresando"),
    OUT_OF_SERVICE("Fuera de servicio");
    
    private String text;
    private DriverState(String text) {
        this.text = text;
    }
    public String toString() {
        return text;
    }
}
