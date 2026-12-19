package uas.laptopcare.structures;
import uas.laptopcare.model.*;
public class ServisBST {
    private static class Node { Servis data; Node kiri, kanan; Node(Servis d) { data = d; } }
    private Node root;
    public void insert(Servis s) { root = insert(root, s); }
    private Node insert(Node n, Servis s) {
        if (n == null) return new Node(s);
        int c = s.id().compareTo(n.data.id());
        if (c < 0) n.kiri = insert(n.kiri, s);
        else if (c > 0) n.kanan = insert(n.kanan, s);
        else n.data = s; // ID sama: perbarui data
        return n;
    }
    public Servis search(String id) {
        Node n = root;
        while (n != null) {
            int c = id.compareTo(n.data.id());
            if (c == 0) return n.data;
            n = c < 0 ? n.kiri : n.kanan;
        }
        return null;
    }
    public Servis min() { Node n = root; while (n != null && n.kiri != null) n = n.kiri; return n == null ? null : n.data; }
    public Servis max() { Node n = root; while (n != null && n.kanan != null) n = n.kanan; return n == null ? null : n.data; }
    public String inorder() { return jalan(root, 1).trim(); }
    public String preorder() { return jalan(root, 0).trim(); }
    public String postorder() { return jalan(root, 2).trim(); }
    private String jalan(Node n, int mode) { // 0=pre, 1=in, 2=post
        if (n == null) return "";
        String a = jalan(n.kiri, mode), b = jalan(n.kanan, mode), x = n.data.id() + " ";
        return mode == 0 ? x + a + b : mode == 1 ? a + x + b : a + b + x;
    }
}
