/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parcelsystem.model;

/**
 *
 * @author ANGILI PALACIOS
 */
import parcelsystem.list.LinkedList;
public class Driver {
    private int id, capacity, delivered;
    private String name, route;
    private DriverState state;
    private LinkedList<Package> load;

    public Driver(int id, String name, int capacity, String route) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.route = route;
        this.state = DriverState.AVAILABLE;
        this.delivered = 0;
        this.load = new LinkedList<Package>();
    }

    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public int getCapacity() {
        return capacity;
    }
    public String getRoute() {
        return route;
    }
    public DriverState getState() {
        return state;
    }
    public void setState(DriverState state) {
        this.state = state;
    }
    public int getDelivered() {
        return delivered;
    }
    public void addDelivered() {
        delivered++;
    }
    public int getLoad() {
        return load.size();
    }
    public boolean isFull() {
        return load.size() >= capacity;
    }
    public boolean addPackage(Package parcel) {
        if (isFull()) {
            return false;
        }
        load.add(parcel);
        return true;
    }
    public Package takePackage() {
        return load.removeFirst();
    }
    public String getLoadText() {
        return load.show();
    }
    public String getInfo() {
        String full = "";
        if (isFull()) {
            full = "Lleno";
        }
        return name
                + "\nEstado: " + state
                + "\nRuta: " + route
                + "\nPaquetes: " + load.size()
                + "\nCapacidad: " + load.size() + "/" + capacity + full
                + "\nEntregados: " + delivered;
    }
    public String toString() {
        return name;
    }
}
