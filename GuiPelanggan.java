import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GuiPelanggan extends JFrame {
    private final PelangganDAO dao = new PelangganDAO();

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtNama, txtSaldo;
    private JButton btnTambah, btnUpdate, btnHapus, btnReset, btnRefresh;
    private JLabel lblStatus;

    private String selectedId = null;

    public GuiPelanggan() {
        setTitle("Data Pelanggan - GadgetInStore");
        setSize(760, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header
        JLabel lblHeader = new JLabel("DATA PELANGGAN GADGETINSTORE", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblHeader, BorderLayout.NORTH);

        // Tabel Data (sel tidak bisa diedit langsung, edit lewat form + tombol Update)
        tableModel = new DefaultTableModel(new String[]{"ID Pelanggan", "Nama Pelanggan", "Saldo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel Form dan Tombol
        JPanel panelBottom = new JPanel(new BorderLayout(10, 10));
        panelBottom.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelForm = new JPanel(new GridLayout(3, 2, 8, 8));
        panelForm.add(new JLabel("ID Pelanggan:"));
        txtId = new JTextField();
        panelForm.add(txtId);

        panelForm.add(new JLabel("Nama Pelanggan:"));
        txtNama = new JTextField();
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Saldo:"));
        txtSaldo = new JTextField();
        panelForm.add(txtSaldo);

        panelBottom.add(panelForm, BorderLayout.CENTER);

        // Baris bawah: label status di kiri, tombol aksi di kanan
        JPanel panelFooter = new JPanel(new BorderLayout(10, 0));
        lblStatus = new JLabel("Status: Ready");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        panelFooter.add(lblStatus, BorderLayout.WEST);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnTambah = new JButton("Tambah");
        btnUpdate = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");
        btnRefresh = new JButton("Refresh Data");

        panelBtn.add(btnTambah);
        panelBtn.add(btnUpdate);
        panelBtn.add(btnHapus);
        panelBtn.add(btnReset);
        panelBtn.add(btnRefresh);

        panelFooter.add(panelBtn, BorderLayout.EAST);
        panelBottom.add(panelFooter, BorderLayout.SOUTH);
        add(panelBottom, BorderLayout.SOUTH);

        // Listener pilih baris tabel untuk Update / Hapus
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    Object idObj = tableModel.getValueAt(row, 0);
                    Object namaObj = tableModel.getValueAt(row, 1);
                    Object saldoObj = tableModel.getValueAt(row, 2);

                    selectedId = idObj != null ? idObj.toString() : "";
                    txtId.setText(selectedId);
                    txtNama.setText(namaObj != null ? namaObj.toString() : "");
                    txtSaldo.setText(saldoObj != null ? saldoObj.toString() : "");
                    txtId.setEditable(false);
                }
            }
        });

        // Listener Tombol
        btnTambah.addActionListener(e -> tambahData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
        btnRefresh.addActionListener(e -> muatData());

        // Muat data awal saat aplikasi dibuka
        muatData();
    }

    private void setBusy(boolean busy, String status) {
        btnTambah.setEnabled(!busy);
        btnUpdate.setEnabled(!busy);
        btnHapus.setEnabled(!busy);
        btnReset.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
        table.setEnabled(!busy);
        lblStatus.setText("Status: " + status);
    }

    private void updateTable(List<Pelanggan> list) {
        tableModel.setRowCount(0);
        for (Pelanggan p : list) {
            tableModel.addRow(new Object[]{
                p.getIdPelanggan(),
                p.getNamaPelanggan(),
                p.getSaldoPoin()
            });
        }
    }

    private void resetForm() {
        selectedId = null;
        txtId.setText("");
        txtNama.setText("");
        txtSaldo.setText("");
        txtId.setEditable(true);
        table.clearSelection();
    }

    // READ: DB on thread -> invokeLater -> update GUI
    private void muatData() {
        setBusy(true, "Loading...");
        new Thread(() -> {
            try {
                List<Pelanggan> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    setBusy(false, "Data dimuat (" + list.size() + " baris)");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Gagal memuat data");
                    JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    // CREATE: disable button -> show "Saving..." -> DB on thread -> invokeLater -> update GUI
    private void tambahData() {
        if (selectedId != null) {
            JOptionPane.showMessageDialog(this, "Klik tombol Reset terlebih dahulu sebelum menambah data baru.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        String saldo = txtSaldo.getText().trim();

        if (id.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID dan Nama Pelanggan wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true, "Saving...");
        new Thread(() -> {
            try {
                //Thread.sleep(4000);
                dao.insert(new Pelanggan(id, nama, saldo));
                List<Pelanggan> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    resetForm();
                    setBusy(false, "Data berhasil ditambahkan");
                    JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan!");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Gagal menambah data");
                    JOptionPane.showMessageDialog(this, "Gagal menambah data: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    // UPDATE: disable button -> show "Updating..." -> DB on thread -> invokeLater -> update GUI
    private void updateData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris pada tabel yang ingin diubah terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = selectedId;
        String nama = txtNama.getText().trim();
        String saldo = txtSaldo.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama Pelanggan wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true, "Updating...");
        new Thread(() -> {
            try {
                boolean updated = dao.update(new Pelanggan(id, nama, saldo));
                List<Pelanggan> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    resetForm();
                    if (updated) {
                        setBusy(false, "Data berhasil diperbarui");
                        JOptionPane.showMessageDialog(this, "Data berhasil diperbarui!");
                    } else {
                        setBusy(false, "Data tidak ditemukan");
                        JOptionPane.showMessageDialog(this, "Data pelanggan " + id + " tidak ditemukan.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Gagal memperbarui data");
                    JOptionPane.showMessageDialog(this, "Gagal memperbarui data: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    // DELETE: disable button -> show "Deleting..." -> DB on thread -> invokeLater -> update GUI
    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris pada tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = selectedId;
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus data pelanggan " + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true, "Deleting...");
        new Thread(() -> {
            try {
                boolean deleted = dao.delete(id);
                List<Pelanggan> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    resetForm();
                    if (deleted) {
                        setBusy(false, "Data berhasil dihapus");
                        JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                    } else {
                        setBusy(false, "Data tidak ditemukan");
                        JOptionPane.showMessageDialog(this, "Data pelanggan " + id + " tidak ditemukan.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Gagal menghapus data");
                    JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiPelanggan().setVisible(true));
    }
}