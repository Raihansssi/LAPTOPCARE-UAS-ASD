package uas.laptopcare.structures;
import uas.laptopcare.model.*;
/** Queue FIFO memakai array melingkar. */
public class AntreanServis {
    private final Servis[] data;
    private int depan, jumlah;
    public AntreanServis(int kapasitas) { data = new Servis[kapasitas]; }
    public boolean enqueue(Servis s) {
        if (isFull()) return false;
        data[(depan + jumlah++) % data.length] = s;
        return true;
    }
    public Servis dequeue() {
        if (isEmpty()) return null;
        Servis s = data[depan];
        data[depan] = null;
        depan = (depan + 1) % data.length;
        jumlah--;
        return s;
    }
    public boolean isEmpty() { return jumlah == 0; }
    public boolean isFull() { return jumlah == data.length; }
    public void clear() { while (!isEmpty()) dequeue(); }
    public String print() {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < jumlah; i++) s.append(data[(depan + i) % data.length].id()).append(' ');
        return s.toString().trim();
    }
}
