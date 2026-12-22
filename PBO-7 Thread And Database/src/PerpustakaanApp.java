import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * Aplikasi GUI Interaktif Perpustakaan (Thread & Database).
 * Menyediakan menu pilihan tabel untuk menambahkan data beserta tampilan isi tabel.
 */
public class PerpustakaanApp extends JFrame {
    private static final String[] TABLES = {"Buku", "Pengunjung", "Penjaga", "Peminjaman"};

    private enum RowActionMode {
        NONE,
        DELETE,
        UPDATE
    }

    private final PerpustakaanDAO dao = new PerpustakaanDAO();
    private final JTable dataTable = new JTable();
    private final JLabel activeTableLabel = new JLabel("Data Tabel: Buku");
    private final JLabel connectionStatusLabel = new JLabel("Status: Menghubungkan...");
    private final JPanel rowActionPanel = new JPanel(new BorderLayout(8, 8));
    private final JLabel rowActionPromptLabel = new JLabel();
    private final JButton rowActionCancelButton = new JButton("Cancel");
    private final JButton rowActionOkButton = new JButton("OK");
    private RowActionMode currentActionMode = RowActionMode.NONE;
    private String currentPreviewTable = "Buku";

    public PerpustakaanApp() {
        super("Sistem Database Perpustakaan - Interactive GUI");
        initUI();
        refreshTableData(currentPreviewTable);
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 560);
        setMinimumSize(new Dimension(720, 460));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        setJMenuBar(createMenuBar());

        // Panel atas: Judul + Menu Pilihan Tabel untuk Ditambahkan
        JPanel topPanel = new JPanel(new BorderLayout(8, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 4, 16));

        JLabel headerLabel = new JLabel("Menu Tambah Data Tabel Perpustakaan");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel, BorderLayout.NORTH);

        JPanel menuButtonPanel = new JPanel(new GridLayout(1, TABLES.length, 10, 10));
        for (String table : TABLES) {
            JButton btn = new JButton("+ Tambah " + table);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btn.setFocusPainted(false);
            btn.setPreferredSize(new Dimension(150, 42));
            btn.addActionListener(e -> openAddDialog(table));
            menuButtonPanel.add(btn);
        }
        topPanel.add(menuButtonPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Panel tengah: Pratinjau data tabel dari database
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(4, 16, 4, 16));

        JPanel tableToolbar = new JPanel(new BorderLayout());
        activeTableLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tableToolbar.add(activeTableLabel, BorderLayout.WEST);

        JPanel viewSwitchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        for (String table : TABLES) {
            JButton viewBtn = new JButton("Lihat " + table);
            viewBtn.setFocusPainted(false);
            viewBtn.addActionListener(e -> refreshTableData(table));
            viewSwitchPanel.add(viewBtn);
        }
        JButton updateModeBtn = new JButton("Update Baris");
        updateModeBtn.setFocusPainted(false);
        updateModeBtn.setForeground(new Color(25, 118, 210));
        updateModeBtn.addActionListener(e -> enterRowActionMode(RowActionMode.UPDATE));
        viewSwitchPanel.add(updateModeBtn);

        JButton deleteModeBtn = new JButton("- Hapus Baris");
        deleteModeBtn.setFocusPainted(false);
        deleteModeBtn.setForeground(new Color(183, 28, 28));
        deleteModeBtn.addActionListener(e -> enterRowActionMode(RowActionMode.DELETE));
        viewSwitchPanel.add(deleteModeBtn);
        tableToolbar.add(viewSwitchPanel, BorderLayout.EAST);

        centerPanel.add(tableToolbar, BorderLayout.NORTH);

        dataTable.setRowHeight(24);
        dataTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dataTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        dataTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dataTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && currentActionMode != RowActionMode.NONE) {
                updateRowActionSelectionState();
            }
        });
        centerPanel.add(new JScrollPane(dataTable), BorderLayout.CENTER);

        // Panel konfirmasi aksi baris (Update / Hapus) dengan Cancel / OK
        rowActionPromptLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        rowActionPanel.add(rowActionPromptLabel, BorderLayout.CENTER);

        JPanel actionBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtnPanel.setOpaque(false);
        rowActionCancelButton.setFocusPainted(false);
        rowActionOkButton.setFocusPainted(false);
        rowActionCancelButton.addActionListener(e -> exitRowActionMode());
        rowActionOkButton.addActionListener(e -> handleRowActionOk());
        actionBtnPanel.add(rowActionCancelButton);
        actionBtnPanel.add(rowActionOkButton);
        rowActionPanel.add(actionBtnPanel, BorderLayout.EAST);
        rowActionPanel.setVisible(false);

        centerPanel.add(rowActionPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Panel bawah: Status koneksi database
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBorder(BorderFactory.createEmptyBorder(4, 16, 10, 16));
        connectionStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerPanel.add(connectionStatusLabel, BorderLayout.WEST);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu tambahMenu = new JMenu("Tambah Data");

        for (String table : TABLES) {
            JMenuItem item = new JMenuItem("Tambah Tabel " + table);
            item.addActionListener(e -> openAddDialog(table));
            tambahMenu.add(item);
        }

        menuBar.add(tambahMenu);

        JMenu updateMenu = new JMenu("Update Data");
        JMenuItem updateBarisItem = new JMenuItem("Update Baris dari Tabel Aktif");
        updateBarisItem.addActionListener(e -> enterRowActionMode(RowActionMode.UPDATE));
        updateMenu.add(updateBarisItem);
        menuBar.add(updateMenu);

        JMenu hapusMenu = new JMenu("Hapus Data");
        JMenuItem hapusBarisItem = new JMenuItem("Hapus Baris dari Tabel Aktif");
        hapusBarisItem.addActionListener(e -> enterRowActionMode(RowActionMode.DELETE));
        hapusMenu.add(hapusBarisItem);
        menuBar.add(hapusMenu);

        return menuBar;
    }

    private void openAddDialog(String tableName) {
        TableInputDialog dialog = new TableInputDialog(
                this,
                tableName,
                dao,
                () -> refreshTableData(tableName)
        );
        dialog.setVisible(true);
    }

    private void enterRowActionMode(RowActionMode mode) {
        currentActionMode = mode;
        boolean isDelete = mode == RowActionMode.DELETE;
        Color borderColor = isDelete ? new Color(229, 115, 115) : new Color(100, 181, 246);
        Color bgColor = isDelete ? new Color(255, 245, 245) : new Color(240, 248, 255);
        Color textColor = isDelete ? new Color(183, 28, 28) : new Color(21, 101, 192);

        rowActionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        rowActionPanel.setBackground(bgColor);
        rowActionPromptLabel.setForeground(textColor);
        rowActionPanel.setVisible(true);
        rowActionCancelButton.setEnabled(true);
        updateRowActionSelectionState();
        revalidate();
        repaint();
    }

    private void exitRowActionMode() {
        currentActionMode = RowActionMode.NONE;
        dataTable.clearSelection();
        rowActionPanel.setVisible(false);
        revalidate();
        repaint();
    }

    private void updateRowActionSelectionState() {
        String actionVerb = currentActionMode == RowActionMode.DELETE ? "dihapus" : "diupdate";
        int selectedRow = dataTable.getSelectedRow();
        if (selectedRow >= 0) {
            Object idVal = dataTable.getValueAt(selectedRow, 0);
            rowActionPromptLabel.setText(
                    "Baris dipilih untuk " + actionVerb + ": ID " + idVal
                            + " (Tabel " + currentPreviewTable + "). Tekan OK atau Cancel.");
            rowActionOkButton.setEnabled(true);
        } else {
            rowActionPromptLabel.setText(
                    "Klik baris pada tabel " + currentPreviewTable
                            + " yang ingin " + actionVerb + ", lalu tekan OK atau Cancel.");
            rowActionOkButton.setEnabled(false);
        }
    }

    private void handleRowActionOk() {
        int selectedRow = dataTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Silakan klik baris yang ingin diproses terlebih dahulu.",
                    "Pilih Baris",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int id = ((Number) dataTable.getValueAt(selectedRow, 0)).intValue();
        if (currentActionMode == RowActionMode.UPDATE) {
            TableInputDialog dialog = new TableInputDialog(
                    this,
                    currentPreviewTable,
                    id,
                    dao,
                    () -> {
                        refreshTableData(currentPreviewTable);
                        exitRowActionMode();
                    }
            );
            dialog.setVisible(true);
            return;
        }

        if (currentActionMode == RowActionMode.DELETE) {
            confirmAndDeleteSelectedRow(id);
        }
    }

    private void confirmAndDeleteSelectedRow(int id) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Konfirmasi tambahan: Apakah Anda yakin ingin menghapus baris dengan ID "
                        + id + " dari tabel " + currentPreviewTable + "?",
                "Konfirmasi Hapus Baris",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        rowActionOkButton.setEnabled(false);
        rowActionCancelButton.setEnabled(false);
        rowActionPromptLabel.setText("Menyimpan perubahan...");

        String targetTable = currentPreviewTable;
        Thread deleteThread = new Thread(() -> {
            try {
                dao.deleteRowById(targetTable, id);
                Thread.sleep(1000);

                SwingUtilities.invokeLater(() -> {
                    rowActionPromptLabel.setText("Perubahan tersimpan!");
                    refreshTableData(targetTable);
                    JOptionPane.showMessageDialog(
                            this,
                            "Perubahan tersimpan! Baris ID " + id + " telah dihapus.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    exitRowActionMode();
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    rowActionCancelButton.setEnabled(true);
                    updateRowActionSelectionState();
                    JOptionPane.showMessageDialog(
                            this,
                            "Gagal menghapus baris:\n" + ex.getMessage(),
                            "Error Database",
                            JOptionPane.ERROR_MESSAGE
                    );
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> {
                    rowActionCancelButton.setEnabled(true);
                    updateRowActionSelectionState();
                });
            }
        });
        deleteThread.setDaemon(true);
        deleteThread.start();
    }

    private void refreshTableData(String tableName) {
        currentPreviewTable = tableName;
        activeTableLabel.setText("Data Tabel: " + tableName);
        if (currentActionMode != RowActionMode.NONE) {
            updateRowActionSelectionState();
        }

        Thread loadThread = new Thread(() -> {
            try {
                DefaultTableModel model = dao.getTableModel(tableName);
                SwingUtilities.invokeLater(() -> {
                    dataTable.setModel(model);
                    connectionStatusLabel.setForeground(new Color(46, 125, 50));
                    connectionStatusLabel.setText("Status: Terhubung ke database Perpustakaan (" + model.getRowCount() + " baris)");
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    dataTable.setModel(new DefaultTableModel());
                    connectionStatusLabel.setForeground(new Color(198, 40, 40));
                    connectionStatusLabel.setText("Status: Gagal terhubung ke MySQL (" + ex.getMessage() + ")");
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan LookAndFeel default jika sistem L&F tidak tersedia
            }
            new PerpustakaanApp().setVisible(true);
        });
    }
}
