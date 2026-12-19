# LaptopCare (UAS Analisis Struktur Data)
Java 17+, Swing, CSV, tanpa database.

## Menjalankan
VS Code: pasang Extension Pack for Java, buka folder ini, buka `Main.java`, klik Run.
Terminal (PowerShell):
    javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
    java -cp out uas.laptopcare.Main
Uji struktur data: `java -cp out uas.laptopcare.Uji`

## Struktur data dan kompleksitas
| Struktur | Dipakai untuk | Big-O |
|---|---|---|
| Linked list | data laptop | insert depan O(1); belakang, delete, search, display O(n) |
| Circular linked list | giliran teknisi | insert, putar O(1); delete O(n) |
| Stack (array) | undo | push, pop, peek O(1); clear O(n) |
| Queue (array melingkar) | antrean servis | enqueue, dequeue O(1); print, clear O(n) |
| BST (tidak seimbang) | cari servis | insert, search, min, max O(h): rata-rata O(log n), terburuk O(n), terjadi jika ID masuk berurutan |
| Rekursi | total biaya, hitung status | waktu O(n), memori stack O(n) |
| Graf (matrix) | rute | BFS, DFS, Dijkstra O(V^2) |

Traversal BST menyambung String sehingga bisa mencapai O(n^2) karakter yang disalin.

## Unggah ke GitHub (buat repository kosong dulu)
    git init
    git add .
    git commit -m "LaptopCare"
    git branch -M main
    git remote add origin URL_REPOSITORY
    git push -u origin main
