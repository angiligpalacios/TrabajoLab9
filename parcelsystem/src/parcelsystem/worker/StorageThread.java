/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parcelsystem.worker;

/**
 *
 * @author ANGILI PALACIOS
 */
import parcelsystem.center.Center;
public class StorageThread extends Thread{
 private Center center;
    private int seconds;

    public StorageThread(Center center) {
        this.center = center;
        this.seconds = 1;
        setName("Almacen");
    }
    public void run() {
        while (center.isRunning()) {
            if (!center.storeNext()) {
                break;
            }
            try {
                Thread.sleep(seconds * 1000);
            } catch (InterruptedException ex) {
                break;
            }
        }
    }   
}
