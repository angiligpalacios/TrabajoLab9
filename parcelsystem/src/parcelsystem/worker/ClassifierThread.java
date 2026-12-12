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
public class ClassifierThread extends Thread{
    private Center center;
    private String worker;
    private int seconds;

    public ClassifierThread(Center center, int number) {
        this.center = center;
        this.worker = "Clasificador " + number;
        this.seconds = 1;
        setName(worker);
    }

    public void run() {
        while (center.isRunning()) {
            Package parcel = center.startClassify(worker);
            if (parcel == null) {
                break;
            }
            try {
                Thread.sleep(seconds * 1000);
            } catch (InterruptedException ex) {
                center.finishClassify(parcel, worker);
                break;
            }
            if (!center.finishClassify(parcel, worker)) {
                break;
            }
        }
    }
}
