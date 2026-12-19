package uas.laptopcare.structures;
import uas.laptopcare.model.*;
/** Circular linked list: tail.next selalu menunjuk ke teknisi pertama. */
public class RotasiTeknisi {
    private static class Node { String nama; Node next; Node(String n) { nama = n; } }
    private Node tail; // giliran berikutnya adalah tail.next
    public void insert(String nama) {
        Node n = new Node(nama);
        if (tail == null) n.next = n;
        else { n.next = tail.next; tail.next = n; }
        tail = n;
    }
    public boolean delete(String nama) {
        if (tail == null) return false;
        Node p = tail;
        do {
            if (p.next.nama.equals(nama)) {
                if (p.next == p) tail = null;
                else { if (p.next == tail) tail = p; p.next = p.next.next; }
                return true;
            }
            p = p.next;
        } while (p != tail);
        return false;
    }
    public String berikutnya() {
        if (tail == null) return null;
        tail = tail.next;
        return tail.nama;
    }
}
