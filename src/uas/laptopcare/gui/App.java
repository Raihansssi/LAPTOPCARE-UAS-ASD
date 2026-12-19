package uas.laptopcare.gui;
import java.awt.*;
import javax.swing.*;
import uas.laptopcare.service.Bengkel;

public class App extends JFrame {
    private static final Color BG = new Color(0xF5F7FA), BIRU = new Color(0x2563EB), GELAP = new Color(0x172033),
        HIJAU = new Color(0x16A34A), MERAH = new Color(0xDC2626);
    private final Bengkel b;
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final JTextArea dashboard = area();

    public App(Bengkel b) {
        super("LaptopCare");
        this.b = b;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 650);
        setLocationRelativeTo(null);
        var menu = new JPanel(new GridLayout(10, 1, 0, 6));
        menu.setBackground(GELAP);
        menu.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        String[] nama = {"Dashboard", "Pelanggan", "Laptop", "Teknisi", "Servis", "Riwayat", "Rute"};
        JPanel[] halaman = {halaman(dashboard), data(0), data(1), data(2), data(3), halaman(new JTable(b.t[4])), rute()};
        for (int i = 0; i < nama.length; i++) {
            String n = nama[i];
            isi.add(halaman[i], n);
            menu.add(tombol(n, BIRU, () -> kartu.show(isi, n)));
        }
        menu.add(tombol("Undo", MERAH, () -> b.undo()));
        add(menu, BorderLayout.WEST);
        add(isi);
        segarkan();
    }
    private static JTextArea area() {
        var a = new JTextArea();
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(new Font("SansSerif", Font.PLAIN, 18));
        a.setMargin(new Insets(16, 16, 16, 16));
        return a;
    }
    private JButton tombol(String teks, Color warna, Runnable aksi) {
        var x = new JButton(teks);
        x.setBackground(warna);
        x.setForeground(Color.WHITE);
        x.setOpaque(true);
        x.setBorderPainted(false);
        x.addActionListener(e -> {
            try { aksi.run(); segarkan(); }
            catch (RuntimeException ex) { pesan(ex.getMessage()); }
        });
        return x;
    }
    private void segarkan() { dashboard.setText(b.ringkasan()); }
    private void pesan(String s) { JOptionPane.showMessageDialog(this, s); }
    private JPanel halaman(JComponent c) {
        var p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.add(new JScrollPane(c));
        return p;
    }
    private String[] form(int tabel, int baris) {
        var m = b.t[tabel];
        var f = new JTextField[m.getColumnCount()];
        var p = new JPanel(new GridLayout(0, 2, 6, 6));
        for (int c = 0; c < f.length; c++) {
            f[c] = new JTextField(baris < 0 ? "" : String.valueOf(m.getValueAt(baris, c)), 16);
            if (tabel == 3 && baris < 0 && c == 4) f[c].setText("Antre");
            if (tabel == 3 && baris < 0 && c == 5) f[c].setText("-");
            p.add(new JLabel(m.getColumnName(c)));
            p.add(f[c]);
        }
        if (JOptionPane.showConfirmDialog(this, p, "Isi data", JOptionPane.OK_CANCEL_OPTION) != 0) return null;
        var d = new String[f.length];
        for (int c = 0; c < f.length; c++) d[c] = f[c].getText().trim();
        return d;
    }
    private void isiData(int tabel, int baris, boolean depan) {
        var d = form(tabel, baris);
        if (d == null) return;
        b.simpan(tabel, baris, d, depan);
        pesan("Data tersimpan");
    }
    private static int terpilih(JTable tb) {
        if (tb.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris dulu");
        return tb.getSelectedRow();
    }
    private JPanel data(int tabel) {
        var tb = new JTable(b.t[tabel]);
        tb.setRowHeight(26);
        var p = halaman(tb);
        var bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(tombol("Tambah", HIJAU, () -> isiData(tabel, -1, false)));
        bar.add(tombol("Edit", BIRU, () -> isiData(tabel, terpilih(tb), false)));
        bar.add(tombol("Hapus", MERAH, () -> {
            int r = terpilih(tb);
            if (JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == 0) b.hapus(tabel, r);
        }));
        if (tabel == 1) {
            bar.add(tombol("Tambah di Depan", HIJAU, () -> isiData(1, -1, true)));
            bar.add(tombol("Cari ID", GELAP, () -> {
                var x = b.laptop.search(JOptionPane.showInputDialog(this, "ID laptop"));
                pesan(x == null ? "Tidak ditemukan" : x.toString());
            }));
        }
        if (tabel == 3) {
            bar.add(tombol("Proses Antrean", GELAP, () -> pesan(b.proses())));
            bar.add(tombol("Lihat Antrean", GELAP, () -> pesan(b.antrean.isEmpty() ? "Antrean kosong" : b.antrean.print())));
            bar.add(tombol("Cari ID (BST)", GELAP, () -> {
                String id = JOptionPane.showInputDialog(this, "ID servis");
                if (id == null) return;
                var x = b.bst.search(id.trim());
                pesan(x == null ? "Tidak ditemukan" : x.toString());
            }));
            bar.add(tombol("Info BST", GELAP, () -> {
                if (b.bst.min() == null) { pesan("Data kosong"); return; }
                var a = area();
                a.setText("Inorder: " + b.bst.inorder() + "\nPreorder: " + b.bst.preorder() + "\nPostorder: "
                    + b.bst.postorder() + "\nMin: " + b.bst.min().id() + "\nMax: " + b.bst.max().id());
                var s = new JScrollPane(a);
                s.setPreferredSize(new Dimension(500, 250));
                JOptionPane.showMessageDialog(this, s);
            }));
        }
        p.add(bar, BorderLayout.NORTH);
        return p;
    }
    private JPanel rute() {
        var hasil = area();
        var p = halaman(hasil);
        var dari = new JComboBox<>(Bengkel.LOKASI);
        var ke = new JComboBox<>(Bengkel.LOKASI);
        var bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(dari);
        bar.add(ke);
        bar.add(tombol("Cari Rute", HIJAU, () -> {
            int a = dari.getSelectedIndex();
            hasil.setText("Dijkstra: " + b.graf.dijkstra(a, ke.getSelectedIndex())
                + "\n\nBFS: " + b.graf.bfs(a) + "\n\nDFS: " + b.graf.dfs(a));
        }));
        p.add(bar, BorderLayout.NORTH);
        return p;
    }
}
