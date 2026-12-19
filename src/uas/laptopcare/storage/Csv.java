package uas.laptopcare.storage;
import java.io.*;
import java.nio.file.*;
import javax.swing.table.DefaultTableModel;

/** Baca/tulis tabel ke CSV. Koma tidak diizinkan di dalam isian. */
public class Csv {
    public static DefaultTableModel baca(Path f, String... kolom) {
        var m = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        try {
            if (!Files.exists(f)) { simpan(f, m); return m; }
            var baris = Files.readAllLines(f);
            for (int i = 1; i < baris.size(); i++)
                if (!baris.get(i).isBlank()) m.addRow(baris.get(i).split(",", -1));
        } catch (IOException e) { throw new UncheckedIOException(e); }
        return m;
    }
    public static void simpan(Path f, DefaultTableModel m) {
        var s = new StringBuilder();
        for (int c = 0; c < m.getColumnCount(); c++) s.append(c > 0 ? "," : "").append(m.getColumnName(c));
        for (int r = 0; r < m.getRowCount(); r++) {
            s.append('\n');
            for (int c = 0; c < m.getColumnCount(); c++) s.append(c > 0 ? "," : "").append(m.getValueAt(r, c));
        }
        try {
            Files.createDirectories(f.toAbsolutePath().getParent());
            Files.writeString(f, s.append('\n'));
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
