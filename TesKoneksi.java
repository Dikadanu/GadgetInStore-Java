import java.sql.*;

public class TesKoneksi {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/gadgetinstore";
        String user = "root";
        String password = ""; 

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM pelanggan")) {

            System.out.println("Koneksi ke MySQL BERHASIL!");
            while (rs.next()) {
                System.out.println("ID: " + rs.getString("id_pelanggan") + " | Nama: " + rs.getString("nama_pelanggan") + " | Saldo: " + rs.getString("saldo_poin"));
            }

        } catch (SQLException e) {
            System.out.println("Gagal koneksi: " + e.getMessage());
        }
    }
}



