# GadgetInStore-Java# Java Coding Practice - Thread and Database (GadgetInStore)
**Nama:** Andika Ramdhanu | **NIM:** F1D02510104 | **Kelas:** 3D

Aplikasi GUI Java Swing CRUD tabel `pelanggan` (database `gadgetinstore`) dengan pola `Thread` -> `SwingUtilities.invokeLater` -> GUI dan kelas DAO (`PreparedStatement`, transaksi, `ResultSet`).

- `KoneksiDatabase.java`: koneksi JDBC MySQL
- `Pelanggan.java`: model data pelanggan
- `PelangganDAO.java`: operasi CRUD & transaksi
- `GuiPelanggan.java`: GUI Swing, thread, & status `"Saving..."`
- `TesKoneksi.java`: cek koneksi database

## Screenshot
![Saving State](screenshots/NotifBerhasil.png)
![Hasil CRUD](screenshots/TambahData.png)
