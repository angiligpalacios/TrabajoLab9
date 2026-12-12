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
import parcelsystem.model.Driver;
import parcelsystem.model.DriverState;
import parcelsystem.model.Package;
public class DriverThread extends Thread{
   private Center center;
    private Driver driver;
    private Random random;
    public DriverThread(Center center, Driver driver) {
        this.center = center;
        this.driver = driver;
        this.random = new Random();
        setName(driver.getName());
    }
    public void run() {
        while (center.isRunning()) {
            while (center.isRunning() && !driver.isFull()) {
                Package parcel = center.loadDriver(driver);
                if (parcel == null) {
                    break;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    break;
                }
            }
            if (driver.getLoad() == 0) {
                break;
            }
            driver.setState(DriverState.ON_ROUTE);
            while (driver.getLoad() > 0) {
                driver.setState(DriverState.DELIVERING);
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ex) {
                    return;
                }
                if (random.nextInt(5) == 0) {
                    center.absent(driver);
                } else {
                    center.deliver(driver);
                }
            }
            driver.setState(DriverState.RETURNING);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                return;
            }
            center.markAvailable(driver);
        }
    } 
}
