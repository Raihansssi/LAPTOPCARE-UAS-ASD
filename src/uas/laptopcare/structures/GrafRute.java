package uas.laptopcare.structures;
import uas.laptopcare.model.*;
/** Graf berbobot tak berarah dengan adjacency matrix. Bobot 0 = tidak terhubung. */
public class GrafRute {
    private final String[] nama;
    private final int[][] w;
    public GrafRute(String... lokasi) { nama = lokasi; w = new int[lokasi.length][lokasi.length]; }
    public void tambahEdge(int a, int b, int jarak) { w[a][b] = w[b][a] = jarak; }
    public String bfs(int awal) {
        int[] q = new int[nama.length];
        boolean[] lihat = new boolean[nama.length];
        int depan = 0, belakang = 0;
        q[belakang++] = awal; lihat[awal] = true;
        StringBuilder s = new StringBuilder();
        while (depan < belakang) {
            int u = q[depan++];
            s.append(nama[u]).append(' ');
            for (int v = 0; v < nama.length; v++)
                if (w[u][v] > 0 && !lihat[v]) { lihat[v] = true; q[belakang++] = v; }
        }
        return s.toString().trim();
    }
    public String dfs(int awal) { return dfs(awal, new boolean[nama.length]).trim(); }
    private String dfs(int u, boolean[] lihat) {
        lihat[u] = true;
        String s = nama[u] + " ";
        for (int v = 0; v < nama.length; v++)
            if (w[u][v] > 0 && !lihat[v]) s += dfs(v, lihat);
        return s;
    }
    public String dijkstra(int awal, int tujuan) {
        int n = nama.length;
        int[] jarak = new int[n], asal = new int[n];
        boolean[] selesai = new boolean[n];
        java.util.Arrays.fill(jarak, Integer.MAX_VALUE);
        java.util.Arrays.fill(asal, -1);
        jarak[awal] = 0;
        for (int k = 0; k < n; k++) {
            int u = -1;
            for (int i = 0; i < n; i++)
                if (!selesai[i] && (u < 0 || jarak[i] < jarak[u])) u = i;
            if (jarak[u] == Integer.MAX_VALUE) break;
            selesai[u] = true;
            for (int v = 0; v < n; v++)
                if (w[u][v] > 0 && jarak[u] + w[u][v] < jarak[v]) { jarak[v] = jarak[u] + w[u][v]; asal[v] = u; }
        }
        if (jarak[tujuan] == Integer.MAX_VALUE) return "Tidak ada rute";
        String rute = nama[tujuan];
        for (int v = asal[tujuan]; v >= 0; v = asal[v]) rute = nama[v] + " -> " + rute;
        return rute + " (" + jarak[tujuan] + " km)";
    }
}
