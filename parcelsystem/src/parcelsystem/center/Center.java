package parcelsystem.center;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author ANGILI PALACIOS
 */
import java.time.LocalTime;
import parcelsystem.list.LinkedList;
import parcelsystem.model.Driver;
import parcelsystem.model.DriverState;
import parcelsystem.model.Package;
import parcelsystem.model.PackageState;
public class Center {
    public static final int RECEPTION_MAX = 10,STORAGE_MAX = 20, CLASSIFY_MAX = 10,PACKING_MAX = 8,DISPATCH_MAX = 15;
   private LinkedList<Package> reception, storage, classification, packing, dispatch, delivery, delivered;
    private LinkedList<Package> returned;
    private LinkedList<Driver> drivers;
    private LinkedList<String> log;
    private boolean running;
    private boolean paused;
    private int generated;

    public Center() {
        reception = new LinkedList<Package>();
        storage = new LinkedList<Package>();
        classification = new LinkedList<Package>();
        packing = new LinkedList<Package>();
        dispatch = new LinkedList<Package>();
        delivery = new LinkedList<Package>();
        delivered = new LinkedList<Package>();
        returned = new LinkedList<Package>();
        log = new LinkedList<String>();
        running = false;
        paused = false;
        generated = 0;
        createDrivers();
    }

    private void createDrivers() {
        drivers = new LinkedList<Driver>();
        drivers.add(new Driver(1, "Repartidor 1", 5, "Ruta 1"));
        drivers.add(new Driver(2, "Repartidor 2", 4, "Ruta 2"));
        drivers.add(new Driver(3, "Repartidor 3", 6, "Ruta 3"));
        drivers.add(new Driver(4, "Repartidor 4", 5, "Ruta 4"));
    }

    public synchronized void start() {
        running = true;
        paused = false;
        notifyAll();
    }

    public synchronized void pause() {
        paused = true;
    }

    public synchronized void resume() {
        paused = false;
        notifyAll();
    }

    public synchronized void stop() {
        running = false;
        paused = false;
        notifyAll();
    }

    public synchronized void restart() {
        running = false;
        paused = false;
        reception.clear();
        storage.clear();
        classification.clear();
        packing.clear();
        dispatch.clear();
        delivery.clear();
        delivered.clear();
        returned.clear();
        log.clear();
        generated = 0;
        createDrivers();
        notifyAll();
    }

    public synchronized boolean isRunning() {
        return running;
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    public synchronized boolean receive(Package parcel) {
        try {
            while (running && (paused || reception.size() >= RECEPTION_MAX)) {
                wait();
            }
            if (!running) {
                return false;
            }
            parcel.markNow();
            reception.add(parcel);
            generated++;
            addLog(parcel.getCode() + " recibido");
            notifyAll();
            return true;
        } catch (InterruptedException ex) {
            return false;
        }
    }

    public synchronized boolean storeNext() {
        try {
            while (running && (paused || reception.isEmpty() || !firstStayed(reception) || storage.size() >= STORAGE_MAX)) {
                wait(300);
            }
            if (!running || reception.isEmpty() || !firstStayed(reception)) {
                return false;
            }
            Package parcel = reception.removeFirst();
            if (!canChange(parcel.getState(), PackageState.STORED)) {
                reception.add(parcel);
                addLog("Transicion no valida: " + parcel.getCode());
                return false;
            }
            parcel.setState(PackageState.STORED);
            parcel.markNow();
            storage.add(parcel);
            addLog(parcel.getCode() + " almacenado");
            notifyAll();
            return true;
        } catch (InterruptedException ex) {
            return false;
        }
    }

    public synchronized Package startClassify(String worker) {
        try {
            while (running && (paused || !hasStayed(storage))) {
                wait(300);
            }
            if (!running || !hasStayed(storage)) {
                return null;
            }
            Package parcel = takeStayed(storage);
            if (parcel == null) {
                return null;
            }
            if (!canChange(parcel.getState(), PackageState.CLASSIFYING)) {
                parcel.markNow();
                storage.add(parcel);
                addLog("Transicion no valida: " + parcel.getCode());
                return null;
            }
            parcel.setState(PackageState.CLASSIFYING);
            addLog(parcel.getCode() + " tomado por " + worker);
            notifyAll();
            return parcel;
        } catch (InterruptedException ex) {
            return null;
        }
    }

    public synchronized boolean finishClassify(Package parcel, String worker) {
        try {
            while (running && (paused || classification.size() >= CLASSIFY_MAX)) {
                wait();
            }
            if (!running) {
                return false;
            }
            if (!canChange(parcel.getState(), PackageState.CLASSIFIED)) {
                addLog("Transicion no valida: " + parcel.getCode());
                return false;
            }
            parcel.setRoute(routeFor(parcel.getCity()));
            parcel.setState(PackageState.CLASSIFIED);
            parcel.markNow();
            classification.add(parcel);
            addLog(parcel.getCode() + " clasificado: " + parcel.getRoute());
            notifyAll();
            return true;
        } catch (InterruptedException ex) {
            return false;
        }
    }

    public synchronized Package startPack(String worker) {
        try {
            while (running && (paused || !hasStayed(classification))) {
                wait(300);
            }
            if (!running || !hasStayed(classification)) {
                return null;
            }
            Package parcel = takeStayed(classification);
            if (parcel == null) {
                return null;
            }
            if (!canChange(parcel.getState(), PackageState.PACKING)) {
                parcel.markNow();
                classification.add(parcel);
                addLog("Transicion no valida: " + parcel.getCode());
                return null;
            }
            parcel.setState(PackageState.PACKING);
            addLog(parcel.getCode() + " empaquetando");
            notifyAll();
            return parcel;
        } catch (InterruptedException ex) {
            return null;
        }
    }

    public synchronized boolean finishPack(Package parcel) {
        try {
            while (running && (paused || packing.size() >= PACKING_MAX)) {
                wait();
            }
            if (!running) {
                return false;
            }
            if (!canChange(parcel.getState(), PackageState.PACKED)) {
                addLog("Transición no válida: " + parcel.getCode());
                return false;
            }
            parcel.setState(PackageState.PACKED);
            parcel.markNow();
            packing.add(parcel);
            addLog(parcel.getCode() + " empaquetado");
            notifyAll();
            return true;
        } catch (InterruptedException ex) {
            return false;
        }
    }

    public synchronized boolean sendNext() {
        try {
            while (running && (paused || !hasStayed(packing) || dispatch.size() >= DISPATCH_MAX)) {
                wait(300);
            }
            if (!running || !hasStayed(packing)) {
                return false;
            }
            Package parcel = takeStayed(packing);
            if (parcel == null) {
                return false;
            }
            if (!canChange(parcel.getState(), PackageState.IN_DISPATCH)) {
                parcel.markNow();
                packing.add(parcel);
                addLog("Transicion no valida: " + parcel.getCode());
                return false;
            }
            parcel.setState(PackageState.IN_DISPATCH);
            parcel.markNow();
            dispatch.add(parcel);
            addLog(parcel.getCode() + " en expedicion");
            notifyAll();
            return true;
        } catch (InterruptedException ex) {
            return false;
        }
    }

    public synchronized Package loadDriver(Driver driver) {
        try {
            if (driver.isFull()) {
                driver.setState(DriverState.ON_ROUTE);
                return null;
            }
            int tries = 0;
            while (running && (paused || !routeStayed(driver.getRoute()))) {
                if (driver.getLoad() > 0 && tries >= 8) {
                    return null;
                }
                wait(300);
                tries++;
            }
            if (!running || driver.isFull() || !routeStayed(driver.getRoute())) {
                return null;
            }
            Package parcel = takeStayedRoute(driver.getRoute());
            if (parcel == null) {
                return null;
            }
            if (!canChange(parcel.getState(), PackageState.ON_ROUTE)) {
                parcel.markNow();
                dispatch.add(parcel);
                addLog("Transición no válida: " + parcel.getCode());
                return null;
            }
            parcel.setState(PackageState.ON_ROUTE);
            parcel.markNow();
            delivery.add(parcel);
            driver.addPackage(parcel);
            if (driver.isFull()) {
                driver.setState(DriverState.ON_ROUTE);
            } else {
                driver.setState(DriverState.LOADING);
            }
            addLog(parcel.getCode() + " asignado a " + driver.getName());
            notifyAll();
            return parcel;
        } catch (InterruptedException ex) {
            return null;
        }
    }

    public synchronized boolean deliver(Driver driver) {
        Package parcel = driver.takePackage();
        if (parcel == null) {
            return false;
        }
        if (!canChange(parcel.getState(), PackageState.DELIVERED)) {
            driver.addPackage(parcel);
            addLog("Transición no válida: " + parcel.getCode());
            return false;
        }
        delivery.remove(parcel);
        parcel.setState(PackageState.DELIVERED);
        delivered.addFirst(parcel);
        driver.addDelivered();
        addLog(parcel.getCode() + " entregado");
        if (driver.getLoad() == 0) {
            driver.setState(DriverState.RETURNING);
        }
        notifyAll();
        return true;
    }

    public synchronized boolean absent(Driver driver) {
        Package parcel = driver.takePackage();
        if (parcel == null) {
            return false;
        }
        delivery.remove(parcel);
        parcel.addAttempt();
        if (parcel.getAttempts() >= 3) {
            parcel.setState(PackageState.RETURNED);
            returned.addFirst(parcel);
            addLog(parcel.getCode() + " devuelto");
        } else {
            parcel.setState(PackageState.NEW_ATTEMPT);
            addLog(parcel.getCode() + " intento " + parcel.getAttempts() + " -> Cliente ausente");
            parcel.setState(PackageState.ON_ROUTE);
            delivery.add(parcel);
            driver.addPackage(parcel);
        }
        if (driver.getLoad() == 0) {
            driver.setState(DriverState.RETURNING);
        }
        notifyAll();
        return true;
    }

    public synchronized void markAvailable(Driver driver) {
        driver.setState(DriverState.AVAILABLE);
        notifyAll();
    }

    public int packSeconds(Package parcel) {
        if (parcel.getWeight() <= 2) {
            return 1;
        }
        if (parcel.getWeight() <= 5) {
            return 2;
        }
        return 3;
    }

    public String routeFor(String city) {
        if (city.equals("San Pedro Sula") || city.equals("La Lima")) {
            return "Ruta 1";
        }
        if (city.equals("El Progreso")) {
            return "Ruta 2";
        }
        if (city.equals("Siguatepeque")) {
            return "Ruta 3";
        }
        if (city.equals("Santa Barbara")) {
            return "Ruta 4";
        }
        return "Ruta 1";
    }

    public synchronized int getGenerated() {
        return generated;
    }

    public synchronized int getDriverCount() {
        return drivers.size();
    }

    public synchronized Driver getDriver(int index) {
        return drivers.get(index);
    }

    public synchronized String getReceptionText() {
        return reception.show();
    }

    public synchronized String getStorageText() {
        return storage.show();
    }

    public synchronized String getClassificationText() {
        return classification.show();
    }

    public synchronized String getPackingText() {
        return packing.show();
    }

    public synchronized String getDispatchText() {
        return dispatch.show();
    }

    public synchronized String getRouteText(String route) {
        String text = "";
        int i = 0;
        while (i < dispatch.size()) {
            Package parcel = dispatch.get(i);
            if (parcel.getRoute().equals(route)) {
                if (!text.equals("")) {
                    text = text + "\n";
                }
                text = text + parcel.getCode();
            }
            i++;
        }
        return text;
    }

    public synchronized String getDeliveryText() {
        return delivery.show();
    }

    public synchronized String getDeliveredText() {
        return delivered.show();
    }

    public synchronized String getReturnedText() {
        return returned.show();
    }

    public synchronized String getDriversText() {
        String text = "";
        int i = 0;
        while (i < drivers.size()) {
            if (i > 0) {
                text = text + "\n\n";
            }
            text = text + drivers.get(i).getInfo();
            i++;
        }
        return text;
    }

    public synchronized String getLogText() {
        return log.show();
    }

    public synchronized String getStats() {
        int inProcess = reception.size() + storage.size() + classification.size()
                + packing.size() + dispatch.size() + delivery.size();
        String text = "Paquetes generados: " + generated
                + "\nEntregados: " + delivered.size()
                + "\nDevueltos: " + returned.size()
                + "\nEn proceso: " + inProcess
                + "\nPendientes: " + reception.size();
        int i = 0;
        while (i < drivers.size()) {
            Driver driver = drivers.get(i);
            text = text + "\n" + driver.getName() + ": " + driver.getDelivered();
            i++;
        }
        return text;
    }

    public synchronized int getReceptionSize() {
        return reception.size();
    }

    public synchronized int getStorageSize() {
        return storage.size();
    }

    public synchronized int getClassificationSize() {
        return classification.size();
    }

    public synchronized int getPackingSize() {
        return packing.size();
    }

    public synchronized int getDispatchSize() {
        return dispatch.size();
    }

    private Package takeBest(LinkedList<Package> list) {
        Package best = list.get(0);
        int i = 1;
        while (i < list.size()) {
            Package current = list.get(i);
            if (current.getPriority().getLevel() < best.getPriority().getLevel()) {
                best = current;
            }
            i++;
        }
        list.remove(best);
        return best;
    }

    private Package takeBestRoute(LinkedList<Package> list, String route) {
        Package best = null;
        int i = 0;
        while (i < list.size()) {
            Package current = list.get(i);
            if (current.getRoute().equals(route)) {
                if (best == null || current.getPriority().getLevel() < best.getPriority().getLevel()) {
                    best = current;
                }
            }
            i++;
        }
        if (best != null) {
            list.remove(best);
        }
        return best;
    }

    private boolean hasRoute(String route) {
        int i = 0;
        while (i < dispatch.size()) {
            if (dispatch.get(i).getRoute().equals(route)) {
                return true;
            }
            i++;
        }
        return false;
    }

    private boolean firstStayed(LinkedList<Package> list) {
        if (list.isEmpty()) {
            return false;
        }
        return list.get(0).stayed();
    }

    private boolean hasStayed(LinkedList<Package> list) {
        int i = 0;
        while (i < list.size()) {
            if (list.get(i).stayed()) {
                return true;
            }
            i++;
        }
        return false;
    }

    private Package takeStayed(LinkedList<Package> list) {
        Package best = null;
        int i = 0;
        while (i < list.size()) {
            Package current = list.get(i);
            if (current.stayed()) {
                if (best == null || current.getPriority().getLevel() < best.getPriority().getLevel()) {
                    best = current;
                }
            }
            i++;
        }
        if (best != null) {
            list.remove(best);
        }
        return best;
    }

    private boolean routeStayed(String route) {
        int i = 0;
        while (i < dispatch.size()) {
            Package current = dispatch.get(i);
            if (current.getRoute().equals(route) && current.stayed()) {
                return true;
            }
            i++;
        }
        return false;
    }

    private Package takeStayedRoute(String route) {
        Package best = null;
        int i = 0;
        while (i < dispatch.size()) {
            Package current = dispatch.get(i);
            if (current.getRoute().equals(route) && current.stayed()) {
                if (best == null || current.getPriority().getLevel() < best.getPriority().getLevel()) {
                    best = current;
                }
            }
            i++;
        }
        if (best != null) {
            dispatch.remove(best);
        }
        return best;
    }

    private boolean canChange(PackageState from, PackageState to) {
        if (from == PackageState.RECEIVED && to == PackageState.STORED) {
            return true;
        }
        if (from == PackageState.STORED && to == PackageState.CLASSIFYING) {
            return true;
        }
        if (from == PackageState.CLASSIFYING && to == PackageState.CLASSIFIED) {
            return true;
        }
        if (from == PackageState.CLASSIFIED && to == PackageState.PACKING) {
            return true;
        }
        if (from == PackageState.PACKING && to == PackageState.PACKED) {
            return true;
        }
        if (from == PackageState.PACKED && to == PackageState.IN_DISPATCH) {
            return true;
        }
        if (from == PackageState.IN_DISPATCH && to == PackageState.ON_ROUTE) {
            return true;
        }
        if (from == PackageState.ON_ROUTE && to == PackageState.DELIVERED) {
            return true;
        }
        if (from == PackageState.ON_ROUTE && to == PackageState.NEW_ATTEMPT) {
            return true;
        }
        if (from == PackageState.NEW_ATTEMPT && to == PackageState.ON_ROUTE) {
            return true;
        }
        if (from == PackageState.ON_ROUTE && to == PackageState.RETURNED) {
            return true;
        }
        if (from == PackageState.NEW_ATTEMPT && to == PackageState.RETURNED) {
            return true;
        }
        return false;
    }

    private void addLog(String text) {
        String clock = LocalTime.now().withNano(0).toString();
        log.add(clock + " - " + text);
    }
}