import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganDAO {

    public List<Pelanggan> getAll() throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT id_pelanggan, nama_pelanggan, saldo_poin FROM pelanggan ORDER BY id_pelanggan ASC";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Pelanggan(
                    rs.getString("id_pelanggan"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("saldo_poin")
                ));
            }
        }
        return list;
    }

    public void insert(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, saldo_poin) VALUES (?, ?, ?)";

        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getIdPelanggan());
                ps.setString(2, p.getNamaPelanggan());
                String saldo = p.getSaldoPoin();
                ps.setString(3, (saldo == null || saldo.isEmpty()) ? null : saldo);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        }
    }

    public boolean update(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama_pelanggan = ?, saldo_poin = ? WHERE id_pelanggan = ?";

        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getNamaPelanggan());
                String saldo = p.getSaldoPoin();
                ps.setString(2, (saldo == null || saldo.isEmpty()) ? null : saldo);
                ps.setString(3, p.getIdPelanggan());
                int affected = ps.executeUpdate();
                conn.commit();
                return affected > 0;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        }
    }

    public boolean delete(String idPelanggan) throws SQLException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idPelanggan);
                int affected = ps.executeUpdate();
                conn.commit();
                return affected > 0;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        }
    }
}