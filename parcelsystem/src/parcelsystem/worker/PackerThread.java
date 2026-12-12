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
import parcelsystem.model.Package;
public class PackerThread extends Thread{
   private Center center;
    private String worker;

    public PackerThread(Center center, int number) {
        this.center = center;
        this.worker = "Empaquetador " + number;
        setName(worker);
    }
    public void run() {
        while (center.isRunning()) {
            Package parcel = center.startPack(worker);
            if (parcel == null) {
                break;
            }
            try {
                Thread.sleep(center.packSeconds(parcel) * 1000);
            } catch (InterruptedException ex) {
                center.finishPack(parcel);
                break;
            }
            if (!center.finishPack(parcel)) {
                break;
            }
        }
    } 
}
