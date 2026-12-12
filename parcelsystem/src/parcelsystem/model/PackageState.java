/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parcelsystem.model;

/**
 *
 * @author ANGILI PALACIOS
 */
public enum PackageState {
   RECEIVED("Recibido"),
    STORED("Almacenado"),
    CLASSIFYING("Clasificando"),
    CLASSIFIED("Clasificado"),
    PACKING("Empaquetando"),
    PACKED("Empaquetado"),
    IN_DISPATCH("En expedición"),
    ON_ROUTE("En reparto"),
    DELIVERED("Entregado"),
    NEW_ATTEMPT("Nuevo intento"),
    RETURNED("Devuelto");

    private String text;
    private PackageState(String text) {
        this.text = text;
    }
    public String toString() {
        return text;
    }
}