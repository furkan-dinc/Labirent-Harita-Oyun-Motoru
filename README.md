
# Labirent Kaçışı & Akıllı Navigasyon Motoru

**İstanbul Medeniyet Üniversitesi – Bilgisayar Mühendisliği Bölümü**  
**Ders:** Veri Yapıları ve Algoritmalar Final Projesi  
**Geliştirici:** Furkan Dinç (23120205051)

---

## Proje Hakkında
Bu proje, 2D ızgara (grid) tabanlı dinamik labirent ve harita ortamlarında en kısa ve en düşük maliyetli rotayı hesaplayan etkileşimli bir **Labirent Oyun Motoru ve Akıllı Navigasyon Sistemidir**. Sistemde Java'nın hazır koleksiyon veya sıralama kütüphaneleri (`Stack`, `Queue`, `PriorityQueue`, `TreeMap`, `Arrays.sort`) kullanılmamış; tüm temel veri yapıları ve algoritmalar sıfırdan kodlanmıştır.

### Temel Özellikler
* **Sıfırdan Veri Yapıları:** `CustomStack` (LIFO), `CustomQueue` (FIFO), `MinHeap` (Öncelik Kuyruğu) ve `AVLTree` (Dengeli İkili Arama Ağacı).
* **Yol Bulma ve Labirent Üretimi:** `A* (A-Star)`, `Dijkstra`, `BFS`, `DFS` ve `Randomized Prim` labirent üretme algoritması.
* **Etkileşimli Harita Düzenleme & Undo:** Harita hücrelerine tıklayarak dinamik olarak *Açık Yol*, *Duvar* ve *Bataklık (Maliyet: 5)* ekleme ve `Undo Stack` ile adım adım geri alma.
* **Skor Yönetimi, Sıralama ve Arama:** `AVLTree` üzerinde saklanan skor kayıtlarını `QuickSort` (Puana göre), `MergeSort` (Çalışma süresine göre) sıralama ve `Binary Search` ile ID üzerinden $O(\log n)$ sürede arama.
* **CSV Veri Kalıcılığı:** `data/maps.csv` ve `data/scores.csv` dosyaları üzerinden harita yükleme ve kalıcı skor kaydetme.

---

## Proje Mimarisi
```text
MazeGameEngine/
├── data/
│   ├── maps.csv             # Hazır labirent haritaları
│   └── scores.csv           # Kalıcı oyuncu ve algoritma skorları
├── src/
│   ├── model/               # Cell, MazeGrid, MoveAction, ScoreRecord
│   ├── datastructures/      # AVLTree, MinHeap, CustomStack, CustomQueue
│   ├── algorithms/          # PathFinder (A*, Dijkstra, BFS, DFS), MazeGenerator (Prim), SortAndSearch
│   ├── io/                  # CsvManager
│   ├── ui/                  # MazeFrame (Java Swing Arayüzü)
│   └── Main.java            # Uygulama giriş noktası
└── README.md
