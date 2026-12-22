import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

/**
 * Data Access Object (DAO) untuk operasi CRUD pada database Perpustakaan.
 */
public class PerpustakaanDAO {

    /**
     * Item pilihan untuk ComboBox foreign key (id + label deskriptif).
     */
    public static class ComboItem {
        private final int id;
        private final String label;

        public ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return id + " - " + label;
        }
    }

    public void insertBuku(String nama, String penulis, Date tanggalPublikasi) throws SQLException {
        String sql = "INSERT INTO Buku (nama, penulis, tanggal_publikasi) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, penulis);
            ps.setDate(3, tanggalPublikasi);
            ps.executeUpdate();
        }
    }

    public void insertPengunjung(String nama, String noTelpon) throws SQLException {
        String sql = "INSERT INTO Pengunjung (nama, no_telpon) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, noTelpon);
            ps.executeUpdate();
        }
    }

    public void insertPenjaga(String nama, String noTelpon, String jadwalShift) throws SQLException {
        String sql = "INSERT INTO Penjaga (nama, no_telpon, jadwal_shift) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, noTelpon);
            ps.setString(3, jadwalShift);
            ps.executeUpdate();
        }
    }

    public void insertPeminjaman(
            int bukuId,
            int pengunjungId,
            int penjagaId,
            Date tanggalDipinjam,
            Date tanggalHarusDikembalikan,
            String status) throws SQLException {
        String sql = "INSERT INTO Peminjaman "
                + "(buku_id, pengunjung_id, penjaga_id, tanggal_dipinjam, tanggal_harus_dikembalikan, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bukuId);
            ps.setInt(2, pengunjungId);
            ps.setInt(3, penjagaId);
            ps.setDate(4, tanggalDipinjam);
            ps.setDate(5, tanggalHarusDikembalikan);
            ps.setString(6, status);
            ps.executeUpdate();
        }
    }

    private String validateTableName(String tableName) {
        switch (tableName) {
            case "Buku":
            case "Pengunjung":
            case "Penjaga":
            case "Peminjaman":
                return tableName;
            default:
                throw new IllegalArgumentException("Tabel tidak dikenal: " + tableName);
        }
    }

    public Map<String, Object> getRowValuesById(String tableName, int id) throws SQLException {
        String validatedTable = validateTableName(tableName);
        String sql = "SELECT * FROM " + validatedTable + " WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Data dengan ID " + id + " tidak ditemukan di tabel " + validatedTable);
                }
                ResultSetMetaData meta = rs.getMetaData();
                Map<String, Object> values = new HashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    values.put(meta.getColumnName(i), rs.getObject(i));
                }
                return values;
            }
        }
    }

    public void updateBuku(int id, String nama, String penulis, Date tanggalPublikasi) throws SQLException {
        String sql = "UPDATE Buku SET nama = ?, penulis = ?, tanggal_publikasi = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, penulis);
            ps.setDate(3, tanggalPublikasi);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void updatePengunjung(int id, String nama, String noTelpon) throws SQLException {
        String sql = "UPDATE Pengunjung SET nama = ?, no_telpon = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, noTelpon);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void updatePenjaga(int id, String nama, String noTelpon, String jadwalShift) throws SQLException {
        String sql = "UPDATE Penjaga SET nama = ?, no_telpon = ?, jadwal_shift = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, noTelpon);
            ps.setString(3, jadwalShift);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void updatePeminjaman(
            int id,
            int bukuId,
            int pengunjungId,
            int penjagaId,
            Date tanggalDipinjam,
            Date tanggalHarusDikembalikan,
            String status) throws SQLException {
        String sql = "UPDATE Peminjaman "
                + "SET buku_id = ?, pengunjung_id = ?, penjaga_id = ?, "
                + "tanggal_dipinjam = ?, tanggal_harus_dikembalikan = ?, status = ? "
                + "WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bukuId);
            ps.setInt(2, pengunjungId);
            ps.setInt(3, penjagaId);
            ps.setDate(4, tanggalDipinjam);
            ps.setDate(5, tanggalHarusDikembalikan);
            ps.setString(6, status);
            ps.setInt(7, id);
            ps.executeUpdate();
        }
    }

    public void deleteRowById(String tableName, int id) throws SQLException {
        String validatedTable = validateTableName(tableName);
        String sql = "DELETE FROM " + validatedTable + " WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<ComboItem> getLookupItems(String tableName) throws SQLException {
        String sql;
        switch (tableName) {
            case "Buku":
                sql = "SELECT id, CONCAT(nama, ' (', penulis, ')') AS label FROM Buku ORDER BY id";
                break;
            case "Pengunjung":
                sql = "SELECT id, CONCAT(nama, ' - ', no_telpon) AS label FROM Pengunjung ORDER BY id";
                break;
            case "Penjaga":
                sql = "SELECT id, CONCAT(nama, ' [', jadwal_shift, ']') AS label FROM Penjaga ORDER BY id";
                break;
            default:
                throw new IllegalArgumentException("Tabel lookup tidak dikenal: " + tableName);
        }

        List<ComboItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                items.add(new ComboItem(rs.getInt("id"), rs.getString("label")));
            }
        }
        return items;
    }

    public DefaultTableModel getTableModel(String tableName) throws SQLException {
        String sql;
        switch (tableName) {
            case "Buku":
                sql = "SELECT id, nama, penulis, tanggal_publikasi FROM Buku ORDER BY id";
                break;
            case "Pengunjung":
                sql = "SELECT id, nama, no_telpon FROM Pengunjung ORDER BY id";
                break;
            case "Penjaga":
                sql = "SELECT id, nama, no_telpon, jadwal_shift FROM Penjaga ORDER BY id";
                break;
            case "Peminjaman":
                sql = "SELECT p.id, b.nama AS buku, pg.nama AS pengunjung, pj.nama AS penjaga, "
                        + "p.tanggal_dipinjam, p.tanggal_harus_dikembalikan, p.status "
                        + "FROM Peminjaman p "
                        + "JOIN Buku b ON p.buku_id = b.id "
                        + "JOIN Pengunjung pg ON p.pengunjung_id = pg.id "
                        + "JOIN Penjaga pj ON p.penjaga_id = pj.id "
                        + "ORDER BY p.id";
                break;
            default:
                throw new IllegalArgumentException("Tabel tidak dikenal: " + tableName);
        }

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            Vector<String> columnNames = new Vector<>();
            for (int i = 1; i <= colCount; i++) {
                columnNames.add(meta.getColumnLabel(i));
            }

            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= colCount; i++) {
                    row.add(rs.getObject(i));
                }
                data.add(row);
            }

            return new DefaultTableModel(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
        }
    }
}
