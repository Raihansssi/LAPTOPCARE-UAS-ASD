package uas.laptopcare.structures;
import uas.laptopcare.model.*;
public class LaptopLinkedList {
    private static class Node { Laptop data; Node next; Node(Laptop d) { data = d; } }
    private Node head;
    public void insertDepan(Laptop d) { Node n = new Node(d); n.next = head; head = n; }
    public void insertBelakang(Laptop d) {
        if (head == null) { head = new Node(d); return; }
        Node p = head;
        while (p.next != null) p = p.next;
        p.next = new Node(d);
    }
    public boolean delete(String id) {
        Node sebelum = null;
        for (Node p = head; p != null; sebelum = p, p = p.next) {
            if (p.data.id().equals(id)) {
                if (sebelum == null) head = p.next; else sebelum.next = p.next;
                return true;
            }
        }
        return false;
    }
    public Laptop search(String id) {
        for (Node p = head; p != null; p = p.next)
            if (p.data.id().equals(id)) return p.data;
        return null;
    }
    public String display() {
        StringBuilder s = new StringBuilder();
        for (Node p = head; p != null; p = p.next) s.append(p.data.id()).append(' ');
        return s.toString().trim();
    }
}
