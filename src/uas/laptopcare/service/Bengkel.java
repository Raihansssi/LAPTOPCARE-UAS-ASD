package uas.laptopcare.service;
import java.nio.file.Path;
import javax.swing.table.DefaultTableModel;
import uas.laptopcare.model.*;
import uas.laptopcare.storage.Csv;
import uas.laptopcare.structures.*;

public class Bengkel {
    public static final int PELANGGAN = 0, LAPTOP = 1, TEKNISI = 2, SERVIS = 3;
    private static final String[] NAMA = {"pelanggan", "laptop", "teknisi", "servis", "riwayat"};
    public final DefaultTableModel[] t = new DefaultTableModel[5];
    public static final String[] LOKASI = {"Toko", "Kampus", "Pasar", "Stasiun", "Taman", "Perumahan", "Kantor", "Sekolah"};
    public final GrafRute graf = new GrafRute(LOKASI);
    public LaptopLinkedList laptop;
    public AntreanServis antrean;
    public ServisBST bst;
    private RotasiTeknisi rotasi;
    private final UndoStack<String[][][]> undo = new UndoStack<>(20);
    private final Path dir;

    public Bengkel(Path dir) {
        this.dir = dir;
        String[][] kolom = {{"id", "nama", "telepon"}, {"id", "idPelanggan", "merek"}, {"id", "nama"},
            {"id", "idLaptop", "kerusakan", "biaya", "status", "teknisi"}, {"no", "aktivitas"}};
        for (int i = 0; i < 5; i++) t[i] = Csv.baca(dir.resolve(NAMA[i] + ".csv"), kolom[i]);
        int[][] e = {{0,1,4},{0,2,2},{2,1,1},{1,3,5},{2,4,7},{3,4,2},{3,5,6},{4,5,3},{4,6,4},{5,7,2},{6,7,3},{0,6,12}};
        for (int[] x : e) graf.tambahEdge(x[0], x[1], x[2]);
        bangun();
    }
    private String v(int tabel, int r, int c) { return String.valueOf(t[tabel].getValueAt(r, c)); }
    private int cari(int tabel, String id) {
        for (int r = 0; r < t[tabel].getRowCount(); r++) if (v(tabel, r, 0).equals(id)) return r;
        return -1;
    }
    public Servis[] servis() {
        var a = new Servis[t[SERVIS].getRowCount()];
        for (int r = 0; r < a.length; r++)
            a[r] = new Servis(v(SERVIS, r, 0), v(SERVIS, r, 1), Long.parseLong(v(SERVIS, r, 3)), v(SERVIS, r, 4));
        return a;
    }
    /** Mengisi ulang struktur data dari isi tabel. */
    private void bangun() {
        laptop = new LaptopLinkedList();
        for (int r = 0; r < t[LAPTOP].getRowCount(); r++)
            laptop.insertBelakang(new Laptop(v(LAPTOP, r, 0), v(LAPTOP, r, 1), v(LAPTOP, r, 2)));
        rotasi = new RotasiTeknisi();
        for (int r = 0; r < t[TEKNISI].getRowCount(); r++) rotasi.insert(v(TEKNISI, r, 1));
        // lanjutkan giliran setelah teknisi yang terakhir ditugaskan
        String terakhir = "";
        int n = t[TEKNISI].getRowCount();
        for (int r = 0; r < t[4].getRowCount(); r++)
            if (v(4, r, 1).startsWith("Tugas ")) terakhir = v(4, r, 1).substring(v(4, r, 1).indexOf(": ") + 2);
        for (int i = 0; i < n; i++) if (terakhir.equals(rotasi.berikutnya())) break;
        antrean = new AntreanServis(50);
        bst = new ServisBST();
        for (Servis s : servis()) {
            bst.insert(s);
            if (s.status().equals("Antre")) antrean.enqueue(s);
        }
    }
    private void potret() {
        var p = new String[4][][];
        for (int i = 0; i < 4; i++) {
            p[i] = new String[t[i].getRowCount()][t[i].getColumnCount()];
            for (int r = 0; r < p[i].length; r++)
                for (int c = 0; c < p[i][r].length; c++) p[i][r][c] = v(i, r, c);
        }
        if (undo.isFull()) undo.clear();
        undo.push(p);
    }
    private void selesaiUbah(String aktivitas) {
        t[4].addRow(new Object[]{t[4].getRowCount() + 1, aktivitas});
        for (int i = 0; i < 5; i++) Csv.simpan(dir.resolve(NAMA[i] + ".csv"), t[i]);
        bangun();
    }
    private static void wajib(boolean syarat, String pesan) {
        if (!syarat) throw new IllegalArgumentException(pesan);
    }
    /** baris < 0 berarti tambah data; depan hanya berpengaruh pada laptop. */
    public void simpan(int tabel, int baris, String[] d, boolean depan) {
        for (String x : d) wajib(!x.isBlank() && !x.contains(","), "Semua isian wajib, tanpa koma");
        int ada = cari(tabel, d[0]);
        wajib(ada < 0 || ada == baris, "ID sudah dipakai");
        wajib(baris < 0 || v(tabel, baris, 0).equals(d[0]), "ID tidak boleh diubah");
        if (tabel == LAPTOP) wajib(cari(PELANGGAN, d[1]) >= 0, "ID pelanggan tidak ditemukan");
        if (tabel == SERVIS) {
            wajib(cari(LAPTOP, d[1]) >= 0, "ID laptop tidak ditemukan");
            wajib(d[3].matches("\\d{1,12}"), "Biaya harus angka");
            wajib(d[4].matches("Antre|Dikerjakan|Selesai"), "Status: Antre, Dikerjakan, atau Selesai");
            boolean masukAntrean = d[4].equals("Antre") && (baris < 0 || !v(SERVIS, baris, 4).equals("Antre"));
            wajib(!masukAntrean || !antrean.isFull(), "Antrean penuh");
        }
        potret();
        if (baris < 0) {
            if (tabel == LAPTOP && depan) {
                laptop.insertDepan(new Laptop(d[0], d[1], d[2]));
                t[tabel].insertRow(0, d);
            } else t[tabel].addRow(d);
        } else for (int c = 0; c < d.length; c++) t[tabel].setValueAt(d[c], baris, c);
        selesaiUbah((baris < 0 ? "Tambah " : "Ubah ") + NAMA[tabel] + " " + d[0]);
    }
    public void hapus(int tabel, int baris) {
        String id = v(tabel, baris, 0);
        if (tabel == PELANGGAN || tabel == LAPTOP)
            for (int r = 0; r < t[tabel + (tabel == 0 ? 1 : 2)].getRowCount(); r++)
                wajib(!v(tabel == 0 ? LAPTOP : SERVIS, r, 1).equals(id), "Data masih dipakai data lain");
        potret();
        t[tabel].removeRow(baris);
        selesaiUbah("Hapus " + NAMA[tabel] + " " + id);
    }
    public String proses() {
        wajib(!antrean.isEmpty(), "Antrean kosong");
        wajib(t[TEKNISI].getRowCount() > 0, "Belum ada teknisi");
        String teknisi = rotasi.berikutnya();
        Servis s = antrean.dequeue();
        int r = cari(SERVIS, s.id());
        potret();
        t[SERVIS].setValueAt("Dikerjakan", r, 4);
        t[SERVIS].setValueAt(teknisi, r, 5);
        selesaiUbah("Tugas " + s.id() + ": " + teknisi);
        return s.id() + " dikerjakan oleh " + teknisi;
    }
    public void undo() {
        wajib(!undo.isEmpty(), "Tidak ada yang bisa dibatalkan");
        var p = undo.pop();
        for (int i = 0; i < 4; i++) {
            t[i].setRowCount(0);
            for (String[] r : p[i]) t[i].addRow(r);
        }
        selesaiUbah("Undo");
    }
    public String ringkasan() {
        Servis[] a = servis();
        Servis[] lunas = java.util.Arrays.stream(a).filter(s -> s.status().equals("Selesai")).toArray(Servis[]::new);
        return "Pelanggan: " + t[0].getRowCount() + "\nLaptop: " + t[1].getRowCount() + "\nTransaksi servis: " + a.length
            + "\nDalam antrean: " + Rekursi.hitungStatus(a, "Antre", 0)
            + "\nSedang dikerjakan: " + Rekursi.hitungStatus(a, "Dikerjakan", 0)
            + "\nSelesai: " + Rekursi.hitungStatus(a, "Selesai", 0)
            + "\nPendapatan (servis selesai): Rp" + Rekursi.totalBiaya(lunas, 0);
    }
}
