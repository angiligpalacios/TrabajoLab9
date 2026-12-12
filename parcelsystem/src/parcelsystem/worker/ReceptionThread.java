/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parcelsystem.worker;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.util.Random;
import parcelsystem.center.Center;
import parcelsystem.model.Package;
import parcelsystem.model.Priority;
public class ReceptionThread extends Thread{
    private Center center;
    private int seconds;
    private int next;
    private Random random;
    private String[] clients = {
        "Carlos Lopez",
        "Angili Palacios",
        "Luis Martín",
        "Marta Ruiz",
        "Elena Torres",
        "Jorge Diaz",
        "Lucia Romero",
        "Pablo Navarro"
    };
    private String[] cities = {
        "San Pedro Sula",
        "El Progreso",
        "La Lima",
        "Siguatepeque",
        "Santa Barbara"
    };
    private String[] streets = {
        "Calle Mayor",
        "Avenida Diagonal",
        "Calle Mallorca",
        "Paseo de Gracia",
        "Calle Badal"
    };
    public ReceptionThread(Center center) {
        this.center = center;
        this.seconds = 2;
        this.next = 1;
        this.random = new Random();
        setName("Recepcion");
    }
    public void run() {
        while (center.isRunning()) {
            Package parcel = makePackage();
            if (!center.receive(parcel)) {
                break;
            }
            try {
                Thread.sleep(seconds * 1000);
            } catch (InterruptedException ex) {
                break;
            }
        }
    }
    private Package makePackage() {
        String code = "PKG-" + String.format("%03d", next);
        next++;

        String client = clients[random.nextInt(clients.length)];
        String city = cities[random.nextInt(cities.length)];
        String address = streets[random.nextInt(streets.length)] + " " + (1 + random.nextInt(120));
        double weight = (5 + random.nextInt(76)) / 10.0;

        int pick = random.nextInt(4);
        Priority priority = Priority.LOW;
        if (pick == 0) {
            priority = Priority.URGENT;
        } else if (pick == 1) {
            priority = Priority.HIGH;
        } else if (pick == 2) {
            priority = Priority.NORMAL;
        }
        return new Package(code, client, address, city, weight, priority);
    }
}
