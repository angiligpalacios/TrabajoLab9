/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parcelsystem.model;

/**
 *
 * @author ANGILI PALACIOS
 */
public class Package {
    private String code, client, address, city;
    private double weight;
    private Priority priority;
    private PackageState state;
    private String route;
    private int attempts;
    private long since;
    public Package(String code, String client, String address, String city, double weight, Priority priority) {
        this.code = code;
        this.client = client;
        this.address = address;
        this.city = city;
        this.weight = weight;
        this.priority = priority;
        this.state = PackageState.RECEIVED;
        this.route = "Sin ruta";
        this.attempts = 0;
    }
    public String getCode() {
        return code;
    }
    public String getClient() {
        return client;
    }
    public String getAddress() {
        return address;
    }
    public String getCity() {
        return city;
    }
    public double getWeight() {
        return weight;
    }
    public Priority getPriority() {
        return priority;
    }
    public PackageState getState() {
        return state;
    }
    public void setState(PackageState state) {
        this.state = state;
    }
    public String getRoute() {
        return route;
    }
    public void setRoute(String route) {
        this.route = route;
    }
    public int getAttempts() {
        return attempts;
    }
    public void addAttempt() {
        attempts++;
    }
    public void markNow() {
        since = System.currentTimeMillis();
    }
    public boolean stayed() {
        return System.currentTimeMillis() - since >= 2500;
    }
    public String getInfo() {
        return "Código: " + code
                + "\nCliente: " + client
                + "\nDireccion: " + address
                + "\nCiudad: " + city
                + "\nPeso: " + weight + " kg"
                + "\nPrioridad: " + priority
                + "\nEstado: " + state
                + "\nRuta: " + route
                + "\nIntentos: " + attempts;
    }

    public String toString() {
        return code;
    }

    public boolean equals(Object other) {
        if (other instanceof Package) {
            Package parcel = (Package) other;
            return code.equals(parcel.code);
        }
        return false;
    }
}