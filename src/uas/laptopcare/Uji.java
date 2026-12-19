package uas.laptopcare;
import uas.laptopcare.model.*;
import uas.laptopcare.structures.*;

public class Uji {
    static int gagal = 0;
    static void cek(String nama, Object hasil, Object harap) {
        boolean ok = String.valueOf(hasil).equals(String.valueOf(harap));
        if (!ok) gagal++;
        System.out.println((ok ? "LULUS " : "GAGAL ") + nama + " : " + hasil);
    }
    public static void main(String[] args) {
        var list = new LaptopLinkedList();
        list.insertBelakang(new Laptop("L2", "P1", "Asus"));
        list.insertDepan(new Laptop("L1", "P1", "Acer"));
        cek("LinkedList insert", list.display(), "L1 L2");
        list.delete("L1");
        cek("LinkedList delete+search", list.search("L1"), null);
        var r = new RotasiTeknisi();
        r.insert("A"); r.insert("B"); r.insert("C");
        cek("Rotasi", r.berikutnya() + r.berikutnya() + r.berikutnya() + r.berikutnya(), "ABCA");
        r.delete("B");
        cek("Rotasi setelah hapus", r.berikutnya() + r.berikutnya(), "CA");
        var st = new UndoStack<String>(1);
        st.push("x");
        cek("Stack penuh", st.push("y"), false);
        cek("Stack pop", st.pop(), "x");
        cek("Stack kosong", st.pop(), null);
        Servis a = new Servis("S2", "L1", 100000, "Selesai"), b = new Servis("S1", "L2", 50000, "Antre"),
               c = new Servis("S3", "L2", 75000, "Selesai");
        var q = new AntreanServis(2);
        q.enqueue(a); q.enqueue(b);
        cek("Queue penuh", q.enqueue(c), false);
        cek("Queue FIFO", q.dequeue().id(), "S2");
        q.enqueue(c);
        cek("Queue melingkar", q.print(), "S1 S3");
        q.clear();
        cek("Queue kosong", q.dequeue(), null);
        var t = new ServisBST();
        t.insert(a); t.insert(b); t.insert(c);
        cek("BST inorder", t.inorder(), "S1 S2 S3");
        cek("BST preorder", t.preorder(), "S2 S1 S3");
        cek("BST postorder", t.postorder(), "S1 S3 S2");
        cek("BST min/max", t.min().id() + t.max().id(), "S1S3");
        cek("BST tidak ditemukan", t.search("S9"), null);
        Servis[] data = {a, b, c};
        cek("Rekursi total", Rekursi.totalBiaya(data, 0), 225000);
        cek("Rekursi status", Rekursi.hitungStatus(data, "Selesai", 0), 2);
        var g = new GrafRute("A", "B", "C", "D");
        g.tambahEdge(0, 1, 4); g.tambahEdge(0, 2, 1); g.tambahEdge(2, 1, 2);
        cek("BFS", g.bfs(0), "A B C");
        cek("DFS", g.dfs(0), "A B C");
        cek("Dijkstra", g.dijkstra(0, 1), "A -> C -> B (3 km)");
        cek("Graf tidak terhubung", g.dijkstra(0, 3), "Tidak ada rute");
        System.out.println("Jumlah gagal: " + gagal);
    }
}
