import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Dialog input dinamis untuk menambahkan data ke tabel yang dipilih
 * (semua atribut kecuali id), lengkap dengan tombol Cancel/OK dan proses Thread.
 */
public class TableInputDialog extends JDialog {
    private final String tableName;
    private final Integer editId;
    private final PerpustakaanDAO dao;
    private final Runnable onSaveSuccess;

    private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JButton cancelButton = new JButton("Cancel");
    private final JButton okButton = new JButton("OK");

    // Field untuk Buku
    private JTextField bukuNamaField;
    private JTextField bukuPenulisField;
    private JTextField bukuTanggalField;

    // Field untuk Pengunjung
    private JTextField pengunjungNamaField;
    private JTextField pengunjungTelponField;

    // Field untuk Penjaga
    private JTextField penjagaNamaField;
    private JTextField penjagaTelponField;
    private JComboBox<String> penjagaShiftBox;

    // Field untuk Peminjaman
    private JComboBox<PerpustakaanDAO.ComboItem> peminjamanBukuBox;
    private JComboBox<PerpustakaanDAO.ComboItem> peminjamanPengunjungBox;
    private JComboBox<PerpustakaanDAO.ComboItem> peminjamanPenjagaBox;
    private JTextField peminjamanTglPinjamField;
    private JTextField peminjamanTglKembaliField;
    private JComboBox<String> peminjamanStatusBox;

    public TableInputDialog(Frame owner, String tableName, PerpustakaanDAO dao, Runnable onSaveSuccess) {
        this(owner, tableName, null, dao, onSaveSuccess);
    }

    public TableInputDialog(
            Frame owner,
            String tableName,
            Integer editId,
            PerpustakaanDAO dao,
            Runnable onSaveSuccess) {
        super(owner,
                (editId == null ? "Tambah Data - Tabel " : "Update Data - Tabel ") + tableName,
                true);
        this.tableName = tableName;
        this.editId = editId;
        this.dao = dao;
        this.onSaveSuccess = onSaveSuccess;

        initUI();
        if (editId != null) {
            loadExistingValues();
        }
        pack();
        setMinimumSize(new Dimension(460, getPreferredSize().height));
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        String headerText = editId == null
                ? "Input Data Tabel " + tableName
                : "Update Data Tabel " + tableName + " (ID: " + editId + ")";
        JLabel titleLabel = new JLabel(headerText);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(14, 16, 4, 16));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        buildFormFields(formPanel, gbc);
        add(formPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(6, 6));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 14, 16));

        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setForeground(new Color(25, 118, 210));
        bottomPanel.add(statusLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        cancelButton.setPreferredSize(new Dimension(95, 32));
        okButton.setPreferredSize(new Dimension(95, 32));

        cancelButton.addActionListener(e -> dispose());
        okButton.addActionListener(e -> handleSave());

        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(okButton);
    }

    private void buildFormFields(JPanel panel, GridBagConstraints gbc) {
        int row = 0;
        switch (tableName) {
            case "Buku":
                bukuNamaField = new JTextField(22);
                bukuPenulisField = new JTextField(22);
                bukuTanggalField = new JTextField(LocalDate.now().toString(), 22);
                addFormRow(panel, gbc, row++, "Nama Buku:", bukuNamaField);
                addFormRow(panel, gbc, row++, "Penulis:", bukuPenulisField);
                addFormRow(panel, gbc, row, "Tanggal Publikasi (YYYY-MM-DD):", bukuTanggalField);
                break;

            case "Pengunjung":
                pengunjungNamaField = new JTextField(22);
                pengunjungTelponField = new JTextField(22);
                addFormRow(panel, gbc, row++, "Nama Pengunjung:", pengunjungNamaField);
                addFormRow(panel, gbc, row, "No. Telepon:", pengunjungTelponField);
                break;

            case "Penjaga":
                penjagaNamaField = new JTextField(22);
                penjagaTelponField = new JTextField(22);
                penjagaShiftBox = new JComboBox<>(new String[]{"PAGI", "SIANG", "MALAM"});
                addFormRow(panel, gbc, row++, "Nama Penjaga:", penjagaNamaField);
                addFormRow(panel, gbc, row++, "No. Telepon:", penjagaTelponField);
                addFormRow(panel, gbc, row, "Jadwal Shift:", penjagaShiftBox);
                break;

            case "Peminjaman":
                peminjamanBukuBox = new JComboBox<>();
                peminjamanPengunjungBox = new JComboBox<>();
                peminjamanPenjagaBox = new JComboBox<>();
                peminjamanTglPinjamField = new JTextField(LocalDate.now().toString(), 22);
                peminjamanTglKembaliField = new JTextField(LocalDate.now().plusDays(7).toString(), 22);
                peminjamanStatusBox = new JComboBox<>(
                        new String[]{"Dipinjam", "Melewati masa tanggal", "Sudah dikembalikan"});

                loadForeignKeyOptions();

                addFormRow(panel, gbc, row++, "Buku:", peminjamanBukuBox);
                addFormRow(panel, gbc, row++, "Pengunjung:", peminjamanPengunjungBox);
                addFormRow(panel, gbc, row++, "Penjaga:", peminjamanPenjagaBox);
                addFormRow(panel, gbc, row++, "Tanggal Dipinjam (YYYY-MM-DD):", peminjamanTglPinjamField);
                addFormRow(panel, gbc, row++, "Tanggal Harus Dikembalikan (YYYY-MM-DD):", peminjamanTglKembaliField);
                addFormRow(panel, gbc, row, "Status:", peminjamanStatusBox);
                break;

            default:
                throw new IllegalArgumentException("Tabel tidak didukung: " + tableName);
        }
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void loadForeignKeyOptions() {
        try {
            fillComboBox(peminjamanBukuBox, dao.getLookupItems("Buku"));
            fillComboBox(peminjamanPengunjungBox, dao.getLookupItems("Pengunjung"));
            fillComboBox(peminjamanPenjagaBox, dao.getLookupItems("Penjaga"));
        } catch (SQLException ex) {
            statusLabel.setForeground(new Color(198, 40, 40));
            statusLabel.setText("Gagal memuat referensi dari database.");
        }
    }

    private void fillComboBox(JComboBox<PerpustakaanDAO.ComboItem> box, List<PerpustakaanDAO.ComboItem> items) {
        box.removeAllItems();
        for (PerpustakaanDAO.ComboItem item : items) {
            box.addItem(item);
        }
    }

    private void loadExistingValues() {
        try {
            Map<String, Object> row = dao.getRowValuesById(tableName, editId);
            switch (tableName) {
                case "Buku":
                    bukuNamaField.setText(String.valueOf(row.get("nama")));
                    bukuPenulisField.setText(String.valueOf(row.get("penulis")));
                    bukuTanggalField.setText(String.valueOf(row.get("tanggal_publikasi")));
                    break;
                case "Pengunjung":
                    pengunjungNamaField.setText(String.valueOf(row.get("nama")));
                    pengunjungTelponField.setText(String.valueOf(row.get("no_telpon")));
                    break;
                case "Penjaga":
                    penjagaNamaField.setText(String.valueOf(row.get("nama")));
                    penjagaTelponField.setText(String.valueOf(row.get("no_telpon")));
                    penjagaShiftBox.setSelectedItem(String.valueOf(row.get("jadwal_shift")));
                    break;
                case "Peminjaman":
                    selectComboItemById(peminjamanBukuBox, ((Number) row.get("buku_id")).intValue());
                    selectComboItemById(peminjamanPengunjungBox, ((Number) row.get("pengunjung_id")).intValue());
                    selectComboItemById(peminjamanPenjagaBox, ((Number) row.get("penjaga_id")).intValue());
                    peminjamanTglPinjamField.setText(String.valueOf(row.get("tanggal_dipinjam")));
                    peminjamanTglKembaliField.setText(String.valueOf(row.get("tanggal_harus_dikembalikan")));
                    peminjamanStatusBox.setSelectedItem(String.valueOf(row.get("status")));
                    break;
                default:
                    break;
            }
        } catch (SQLException ex) {
            statusLabel.setForeground(new Color(198, 40, 40));
            statusLabel.setText("Gagal memuat data baris untuk diupdate.");
        }
    }

    private void selectComboItemById(JComboBox<PerpustakaanDAO.ComboItem> box, int targetId) {
        for (int i = 0; i < box.getItemCount(); i++) {
            PerpustakaanDAO.ComboItem item = box.getItemAt(i);
            if (item.getId() == targetId) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void handleSave() {
        try {
            Runnable insertTask = prepareInsertTask();

            // Tampilkan status "Menyimpan perubahan..." dan jalankan proses simpan pada Thread terpisah
            setControlsEnabled(false);
            statusLabel.setForeground(new Color(25, 118, 210));
            statusLabel.setText("Menyimpan perubahan...");

            Thread saveThread = new Thread(() -> {
                try {
                    insertTask.run();
                    Thread.sleep(1000);

                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setForeground(new Color(46, 125, 50));
                        statusLabel.setText("Perubahan tersimpan!");
                        if (onSaveSuccess != null) {
                            onSaveSuccess.run();
                        }
                        JOptionPane.showMessageDialog(
                                this,
                                "Perubahan tersimpan!",
                                "Sukses",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        dispose();
                    });
                } catch (RuntimeException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    SwingUtilities.invokeLater(() -> showSaveError(cause.getMessage()));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    SwingUtilities.invokeLater(() -> showSaveError("Proses penyimpanan terhenti."));
                }
            });
            saveThread.setDaemon(true);
            saveThread.start();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Runnable prepareInsertTask() {
        switch (tableName) {
            case "Buku": {
                String nama = requireText(bukuNamaField, "Nama Buku");
                String penulis = requireText(bukuPenulisField, "Penulis");
                Date tanggal = parseDate(bukuTanggalField, "Tanggal Publikasi");
                return () -> {
                    try {
                        if (editId == null) {
                            dao.insertBuku(nama, penulis, tanggal);
                        } else {
                            dao.updateBuku(editId, nama, penulis, tanggal);
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                };
            }
            case "Pengunjung": {
                String nama = requireText(pengunjungNamaField, "Nama Pengunjung");
                String telpon = requireText(pengunjungTelponField, "No. Telepon");
                return () -> {
                    try {
                        if (editId == null) {
                            dao.insertPengunjung(nama, telpon);
                        } else {
                            dao.updatePengunjung(editId, nama, telpon);
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                };
            }
            case "Penjaga": {
                String nama = requireText(penjagaNamaField, "Nama Penjaga");
                String telpon = requireText(penjagaTelponField, "No. Telepon");
                String shift = (String) penjagaShiftBox.getSelectedItem();
                return () -> {
                    try {
                        if (editId == null) {
                            dao.insertPenjaga(nama, telpon, shift);
                        } else {
                            dao.updatePenjaga(editId, nama, telpon, shift);
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                };
            }
            case "Peminjaman": {
                PerpustakaanDAO.ComboItem buku = requireSelection(peminjamanBukuBox, "Buku");
                PerpustakaanDAO.ComboItem pengunjung = requireSelection(peminjamanPengunjungBox, "Pengunjung");
                PerpustakaanDAO.ComboItem penjaga = requireSelection(peminjamanPenjagaBox, "Penjaga");
                Date tglPinjam = parseDate(peminjamanTglPinjamField, "Tanggal Dipinjam");
                Date tglKembali = parseDate(peminjamanTglKembaliField, "Tanggal Harus Dikembalikan");
                String status = (String) peminjamanStatusBox.getSelectedItem();
                return () -> {
                    try {
                        if (editId == null) {
                            dao.insertPeminjaman(
                                    buku.getId(),
                                    pengunjung.getId(),
                                    penjaga.getId(),
                                    tglPinjam,
                                    tglKembali,
                                    status
                            );
                        } else {
                            dao.updatePeminjaman(
                                    editId,
                                    buku.getId(),
                                    pengunjung.getId(),
                                    penjaga.getId(),
                                    tglPinjam,
                                    tglKembali,
                                    status
                            );
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                };
            }
            default:
                throw new IllegalArgumentException("Tabel tidak didukung: " + tableName);
        }
    }

    private String requireText(JTextField field, String fieldName) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong.");
        }
        return value;
    }

    private Date parseDate(JTextField field, String fieldName) {
        String value = requireText(field, fieldName);
        try {
            return Date.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(fieldName + " harus menggunakan format YYYY-MM-DD (contoh: 2026-12-22).");
        }
    }

    private PerpustakaanDAO.ComboItem requireSelection(JComboBox<PerpustakaanDAO.ComboItem> box, String fieldName) {
        PerpustakaanDAO.ComboItem item = (PerpustakaanDAO.ComboItem) box.getSelectedItem();
        if (item == null) {
            throw new IllegalArgumentException("Data " + fieldName + " belum tersedia atau belum dipilih.");
        }
        return item;
    }

    private void setControlsEnabled(boolean enabled) {
        okButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
    }

    private void showSaveError(String message) {
        setControlsEnabled(true);
        statusLabel.setForeground(new Color(198, 40, 40));
        statusLabel.setText("Gagal menyimpan perubahan.");
        JOptionPane.showMessageDialog(
                this,
                "Terjadi kesalahan saat menyimpan ke database:\n" + message,
                "Error Database",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
