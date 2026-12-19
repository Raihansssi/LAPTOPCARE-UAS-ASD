package uas.laptopcare.structures;
import uas.laptopcare.model.*;
public class Rekursi {
    public static long totalBiaya(Servis[] a, int i) {
        if (i >= a.length) return 0; // base case
        return a[i].biaya() + totalBiaya(a, i + 1);
    }
    public static int hitungStatus(Servis[] a, String status, int i) {
        if (i >= a.length) return 0; // base case
        return (a[i].status().equals(status) ? 1 : 0) + hitungStatus(a, status, i + 1);
    }
}
