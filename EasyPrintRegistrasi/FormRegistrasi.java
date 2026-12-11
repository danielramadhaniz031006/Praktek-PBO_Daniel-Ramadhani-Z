import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.*;
import java.util.Base64;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Form Registrasi Pelanggan EasyPrint.
 * Data pelanggan dibaca dan disimpan ke PostgreSQL.
 */
public class FormRegistrasi {

    // KONFIGURASI DATABASE
    private static final String DB_URL = "jdbc:postgresql://127.0.0.1:5432/easyprint_registrasi";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "ramadanbanda123";

    private static final Color BLUE = new Color(31, 111, 177);
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color TEXT = new Color(45, 55, 65);

    private JTextField txtNama;
    private JTextField txtEmail;
    private JTextField txtTelepon;

    private JPasswordField txtPassword;
    private JPasswordField txtKonfirmasi;

    private JButton btnLihatPassword;
    private JButton btnLihatKonfirmasi;

    private char echoPassword;
    private char echoKonfirmasi;

    private JCheckBox chkSetuju;

    private JTable tabel;
    private DefaultTableModel model;

    private JButton btnTambah;
    private JButton btnEdit;
    private JButton btnUpdate;
    private JButton btnHapus;
    private JButton btnReset;

    private Integer selectedId = null;
    private JFrame frame;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new FormRegistrasi().buatTampilan()
        );
    }

    // KONEKSI POSTGRESQL
    private Connection koneksi() throws SQLException {

        try {
            Class.forName("org.postgresql.Driver");

        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Driver PostgreSQL belum ditambahkan ke project Java.", e
            );
        }

        return DriverManager.getConnection(
                DB_URL, DB_USER, DB_PASSWORD
        );
    }

    // MEMBUAT TAMPILAN UTAMA
    private void buatTampilan() {

        frame = new JFrame("EasyPrint - Registrasi Pelanggan");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1300, 850);
        frame.setMinimumSize(new Dimension(1000, 700));
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        frame.add(buatHeader(), BorderLayout.NORTH);

        JPanel halaman = new JPanel();

        halaman.setBackground(BACKGROUND);
        halaman.setBorder(new EmptyBorder(18, 22, 18, 22));
        halaman.setLayout(
                new BoxLayout(halaman, BoxLayout.Y_AXIS)
        );

        halaman.add(buatPanelForm());
        halaman.add(Box.createVerticalStrut(12));
        halaman.add(buatPanelTombol());
        halaman.add(Box.createVerticalStrut(18));
        halaman.add(buatPanelTabel());

        JScrollPane scroll = new JScrollPane(halaman);

        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        frame.add(scroll, BorderLayout.CENTER);

        frame.setVisible(true);

        muatData();
    }

    // HEADER APLIKASI
    private JPanel buatHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(BLUE);
        header.setBorder(
                new EmptyBorder(15, 24, 15, 24)
        );

        header.setPreferredSize(new Dimension(100, 88));

        JPanel kiri = new JPanel();

        kiri.setOpaque(false);
        kiri.setLayout(
                new BoxLayout(kiri, BoxLayout.Y_AXIS)
        );

        JLabel judul = new JLabel(
                "EasyPrint | Registrasi Pelanggan"
        );

        judul.setFont(
                new Font("Arial", Font.BOLD, 25)
        );

        judul.setForeground(Color.WHITE);

        JLabel subjudul = new JLabel(
                "Pendaftaran akun pelanggan dan pengelolaan data pelanggan"
        );

        subjudul.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        subjudul.setForeground(
                new Color(230, 240, 250)
        );

        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(5));
        kiri.add(subjudul);

        JLabel keterangan = new JLabel(
                "Data pelanggan diambil dari PostgreSQL"
        );

        keterangan.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        keterangan.setForeground(Color.WHITE);

        header.add(kiri, BorderLayout.WEST);
        header.add(keterangan, BorderLayout.EAST);

        return header;
    }

    // FORM REGISTRASI
    private JPanel buatPanelForm() {

        JPanel panel = new JPanel(
                new BorderLayout(8, 10)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                "Informasi Registrasi Pelanggan"
                        ),
                        new EmptyBorder(8, 8, 10, 8)
                )
        );

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel grid = new JPanel(
                new GridLayout(0, 2, 16, 12)
        );

        grid.setBackground(Color.WHITE);

        txtNama = new JTextField();
        txtEmail = new JTextField();
        txtTelepon = new JTextField();

        pasangFilterTelepon();

        txtPassword = new JPasswordField();
        txtKonfirmasi = new JPasswordField();

        echoPassword = txtPassword.getEchoChar();
        echoKonfirmasi = txtKonfirmasi.getEchoChar();

        grid.add(
                buatField("Nama Lengkap", txtNama)
        );

        grid.add(
                buatField("Email", txtEmail)
        );

        grid.add(
                buatField("No. Telepon / WhatsApp", txtTelepon)
        );

        grid.add(
                buatFieldPassword(
                        "Password", txtPassword, false
                )
        );

        grid.add(
                buatFieldPassword(
                        "Konfirmasi Password", txtKonfirmasi, true
                )
        );

        chkSetuju = new JCheckBox(
                "Saya menyetujui ketentuan penggunaan EasyPrint."
        );

        chkSetuju.setBackground(Color.WHITE);
        chkSetuju.setForeground(TEXT);

        chkSetuju.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        panel.add(grid, BorderLayout.CENTER);
        panel.add(chkSetuju, BorderLayout.SOUTH);

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 300)
        );

        return panel;
    }

    // FILTER NOMOR TELEPON
    // Hanya menerima angka dan diawali 08.
    private void pasangFilterTelepon() {

        ((AbstractDocument) txtTelepon.getDocument())
                .setDocumentFilter(new DocumentFilter() {

            @Override
            public void insertString(
                    FilterBypass fb,
                    int offset,
                    String teks,
                    AttributeSet attrs
            ) throws BadLocationException {

                replace(fb, offset, 0, teks, attrs);
            }

            @Override
            public void replace(
                    FilterBypass fb,
                    int offset,
                    int length,
                    String teks,
                    AttributeSet attrs
            ) throws BadLocationException {

                String pengganti =
                        (teks == null) ? "" : teks;

                String saatIni = fb.getDocument().getText(
                        0,
                        fb.getDocument().getLength()
                );

                String calon =
                        saatIni.substring(0, offset)
                        + pengganti
                        + saatIni.substring(offset + length);

                if (calon.isEmpty()
                        || calon.equals("0")
                        || calon.matches("08[0-9]{0,11}")) {

                    fb.replace(
                            offset, length, pengganti, attrs
                    );
                }
            }
        });
    }

    // SHOW / HIDE PASSWORD
    private JPanel buatFieldPassword(
            String label,
            JPasswordField input,
            boolean konfirmasi
    ) {

        JPanel inputPanel = new JPanel(
                new BorderLayout(5, 0)
        );

        inputPanel.setBackground(Color.WHITE);

        JButton tombolLihat = new JButton("Lihat");

        tombolLihat.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        tombolLihat.setForeground(TEXT);

        tombolLihat.setBackground(
                new Color(235, 240, 245)
        );

        tombolLihat.setFocusPainted(false);

        tombolLihat.setPreferredSize(
                new Dimension(92, 36)
        );

        tombolLihat.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        if (konfirmasi) {
            btnLihatKonfirmasi = tombolLihat;
        } else {
            btnLihatPassword = tombolLihat;
        }

        char karakterSensor = input.getEchoChar();

        tombolLihat.addActionListener(e -> {

            boolean sedangTerlihat =
                    input.getEchoChar() == 0;

            if (sedangTerlihat) {

                // Sembunyikan password
                input.setEchoChar(karakterSensor);

                tombolLihat.setText("Lihat");

            } else {

                // Tampilkan password
                input.setEchoChar((char) 0);

                tombolLihat.setText("Sembunyikan");
            }

            input.requestFocusInWindow();
        });

        inputPanel.add(input, BorderLayout.CENTER);
        inputPanel.add(tombolLihat, BorderLayout.EAST);

        return buatField(label, inputPanel);
    }

    // RESET SHOW/HIDE PASSWORD KE KONDISI TERSEMBUNYI
    private void sembunyikanPassword() {

        if (txtPassword != null
                && btnLihatPassword != null) {

            txtPassword.setEchoChar(echoPassword);

            btnLihatPassword.setText("Lihat");
        }

        if (txtKonfirmasi != null
                && btnLihatKonfirmasi != null) {

            txtKonfirmasi.setEchoChar(echoKonfirmasi);

            btnLihatKonfirmasi.setText("Lihat");
        }
    }

    // MEMBUAT FIELD FORM
    private JPanel buatField(
            String label,
            JComponent input
    ) {

        JPanel panel = new JPanel(
                new BorderLayout(4, 5)
        );

        panel.setBackground(Color.WHITE);

        JLabel lbl = new JLabel(label);

        lbl.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        lbl.setForeground(TEXT);

        input.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        input.setPreferredSize(
                new Dimension(180, 36)
        );

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);

        return panel;
    }

    // TOMBOL CRUD
    private JPanel buatPanelTombol() {

        JPanel panel = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER, 12, 2
                )
        );

        panel.setOpaque(false);

        btnTambah = buatTombol("Tambah", BLUE);

        btnEdit = buatTombol(
                "Edit", new Color(105, 145, 190)
        );

        btnUpdate = buatTombol(
                "Update", new Color(120, 130, 140)
        );

        btnHapus = buatTombol(
                "Hapus", new Color(190, 75, 75)
        );

        btnReset = buatTombol(
                "Reset", new Color(105, 120, 135)
        );

        btnUpdate.setEnabled(false);

        btnTambah.addActionListener(
                e -> tambahData()
        );

        btnEdit.addActionListener(
                e -> editData()
        );

        btnUpdate.addActionListener(
                e -> updateData()
        );

        btnHapus.addActionListener(
                e -> hapusData()
        );

        btnReset.addActionListener(
                e -> resetForm()
        );

        panel.add(btnTambah);
        panel.add(btnEdit);
        panel.add(btnUpdate);
        panel.add(btnHapus);
        panel.add(btnReset);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    // DESAIN TOMBOL
    private JButton buatTombol(
            String teks,
            Color warna
    ) {

        JButton tombol = new JButton(teks);

        tombol.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        tombol.setForeground(Color.WHITE);
        tombol.setBackground(warna);
        tombol.setFocusPainted(false);

        tombol.setBorder(
                BorderFactory.createEmptyBorder(
                        9, 22, 9, 22
                )
        );

        tombol.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        return tombol;
    }

    // TABEL PELANGGAN
    private JPanel buatPanelTabel() {

        JPanel panel = new JPanel(
                new BorderLayout(5, 8)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                "Daftar Pelanggan Terdaftar"
                        ),
                        new EmptyBorder(8, 8, 8, 8)
                )
        );

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel keterangan = new JLabel(
                "Data pelanggan dari tabel public.users"
        );

        keterangan.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        keterangan.setForeground(
                new Color(100, 110, 120)
        );

        String[] kolom = {
                "ID",
                "Nama Pelanggan",
                "Email",
                "No. Telepon",
                "Role"
        };

        model = new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return false;
            }
        };

        tabel = new JTable(model);

        tabel.setRowHeight(30);

        tabel.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        tabel.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        tabel.getTableHeader().setBackground(
                new Color(232, 239, 247)
        );

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setAutoCreateRowSorter(true);

        JScrollPane scrollTabel = new JScrollPane(tabel);

        scrollTabel.setPreferredSize(
                new Dimension(1000, 290)
        );

        panel.add(keterangan, BorderLayout.NORTH);
        panel.add(scrollTabel, BorderLayout.CENTER);

        panel.setPreferredSize(
                new Dimension(1100, 360)
        );

        return panel;
    }

    // SELECT DATA DARI POSTGRESQL
    private void muatData() {

        model.setRowCount(0);

        String sql =
                "SELECT id, nama, email, no_telepon, role "
                + "FROM public.users "
                + "WHERE role = 'pelanggan' ORDER BY id";

        try (
                Connection conn = koneksi();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("email"),
                        rs.getString("no_telepon"),
                        rs.getString("role")

                });
            }

        } catch (SQLException e) {

            tampilkanErrorDatabase(e);
        }
    }

    // INSERT DATA PELANGGAN
    private void tambahData() {

        if (!validasiInput(true)) {
            return;
        }

        String sql =
                "INSERT INTO public.users "
                + "(nama, email, password, no_telepon, role, created_at) "
                + "VALUES (?, ?, ?, ?, 'pelanggan', CURRENT_TIMESTAMP)";

        try (
                Connection conn = koneksi();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(
                    1, txtNama.getText().trim()
            );

            ps.setString(
                    2,
                    txtEmail.getText().trim().toLowerCase(Locale.ROOT)
            );

            ps.setString(
                    3,
                    hashPassword(
                            new String(txtPassword.getPassword())
                    )
            );

            ps.setString(
                    4, txtTelepon.getText().trim()
            );

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    frame,
                    "Data pelanggan berhasil disimpan ke PostgreSQL.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            resetForm();
            muatData();

        } catch (SQLException e) {

            tampilkanErrorDatabase(e);
        }
    }

    // EDIT DATA PELANGGAN
    private void editData() {

        int viewRow = tabel.getSelectedRow();

        if (viewRow < 0) {

            tampilkanPesan(
                    "Pilih data pelanggan pada tabel terlebih dahulu."
            );

            return;
        }

        int row = tabel.convertRowIndexToModel(viewRow);

        selectedId = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        txtNama.setText(
                model.getValueAt(row, 1).toString()
        );

        txtEmail.setText(
                model.getValueAt(row, 2).toString()
        );

        txtTelepon.setText(
                model.getValueAt(row, 3).toString()
        );

        txtPassword.setText("");
        txtKonfirmasi.setText("");

        sembunyikanPassword();

        chkSetuju.setSelected(true);

        btnTambah.setEnabled(false);
        btnEdit.setEnabled(false);
        btnUpdate.setEnabled(true);
    }

    // UPDATE DATA PELANGGAN
    private void updateData() {

        if (selectedId == null
                || !validasiInput(false)) {

            return;
        }

        String passwordBaru =
                new String(txtPassword.getPassword());

        String sql;

        if (passwordBaru.isEmpty()) {

            sql =
                    "UPDATE public.users "
                    + "SET nama = ?, email = ?, no_telepon = ? "
                    + "WHERE id = ? AND role = 'pelanggan'";

        } else {

            sql =
                    "UPDATE public.users "
                    + "SET nama = ?, email = ?, no_telepon = ?, password = ? "
                    + "WHERE id = ? AND role = 'pelanggan'";
        }

        try (
                Connection conn = koneksi();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(
                    1, txtNama.getText().trim()
            );

            ps.setString(
                    2,
                    txtEmail.getText().trim().toLowerCase(Locale.ROOT)
            );

            ps.setString(
                    3, txtTelepon.getText().trim()
            );

            if (passwordBaru.isEmpty()) {

                ps.setInt(4, selectedId);

            } else {

                ps.setString(
                        4, hashPassword(passwordBaru)
                );

                ps.setInt(5, selectedId);
            }

            int berubah = ps.executeUpdate();

            if (berubah == 0) {

                tampilkanPesan(
                        "Data pelanggan tidak ditemukan atau bukan akun pelanggan."
                );

            } else {

                JOptionPane.showMessageDialog(
                        frame,
                        "Data pelanggan berhasil diperbarui di PostgreSQL.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

                resetForm();
                muatData();
            }

        } catch (SQLException e) {

            tampilkanErrorDatabase(e);
        }
    }

    // DELETE DATA PELANGGAN
    private void hapusData() {

        int viewRow = tabel.getSelectedRow();

        if (viewRow < 0) {

            tampilkanPesan(
                    "Pilih data pelanggan yang ingin dihapus."
            );

            return;
        }

        int row = tabel.convertRowIndexToModel(viewRow);

        int id = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        int pilihan = JOptionPane.showConfirmDialog(
                frame,
                "Yakin ingin menghapus data pelanggan ini dari database?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {

            String sql =
                    "DELETE FROM public.users "
                    + "WHERE id = ? AND role = 'pelanggan'";

            try (
                    Connection conn = koneksi();
                    PreparedStatement ps = conn.prepareStatement(sql)
            ) {

                ps.setInt(1, id);

                ps.executeUpdate();

                resetForm();
                muatData();

                JOptionPane.showMessageDialog(
                        frame,
                        "Data pelanggan berhasil dihapus dari PostgreSQL.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (SQLException e) {

                tampilkanErrorDatabase(e);
            }
        }
    }

    // VALIDASI SELURUH INPUT
    private boolean validasiInput(
            boolean perluPassword
    ) {

        String nama =
                txtNama.getText().trim();

        String email =
                txtEmail.getText().trim();

        String telepon =
                txtTelepon.getText().trim();

        String password =
                new String(txtPassword.getPassword());

        String konfirmasi =
                new String(txtKonfirmasi.getPassword());

        // VALIDASI NAMA
        if (nama.isEmpty()) {

            tampilkanPesan(
                    "Nama lengkap wajib diisi."
            );

            return false;
        }

        if (nama.length() < 3) {

            tampilkanPesan(
                    "Nama lengkap minimal 3 karakter."
            );

            return false;
        }

        if (nama.length() > 100) {

            tampilkanPesan(
                    "Nama lengkap maksimal 100 karakter."
            );

            return false;
        }

        // VALIDASI EMAIL
        if (email.isEmpty()) {

            tampilkanPesan(
                    "Email wajib diisi."
            );

            return false;
        }

        String polaEmail =
                "^[A-Za-z0-9][A-Za-z0-9._%+-]*@[A-Za-z0-9]"
                + "[A-Za-z0-9-]*(?:\\.[A-Za-z0-9][A-Za-z0-9-]*)+$";

        if (email.length() > 100
                || email.contains("..")
                || !email.matches(polaEmail)) {

            tampilkanPesan(
                    "Format email tidak valid atau melebihi 100 karakter. "
                    + "Contoh: nama@gmail.com."
            );

            return false;
        }

        // VALIDASI NOMOR TELEPON
        if (telepon.isEmpty()) {

            tampilkanPesan(
                    "Nomor telepon wajib diisi."
            );

            return false;
        }

        if (!telepon.matches("08[0-9]{8,11}")) {

            tampilkanPesan(
                    "Nomor telepon harus diawali 08 "
                    + "dan terdiri dari 10 sampai 13 digit."
            );

            return false;
        }

        // VALIDASI PASSWORD
        if (perluPassword
                || !password.isEmpty()
                || !konfirmasi.isEmpty()) {

            if (password.length() < 8) {

                tampilkanPesan(
                        "Password minimal 8 karakter."
                );

                return false;
            }

            if (!password.equals(konfirmasi)) {

                tampilkanPesan(
                        "Konfirmasi password tidak sama."
                );

                return false;
            }
        }

        // VALIDASI PERSETUJUAN
        if (perluPassword && !chkSetuju.isSelected()) {

            tampilkanPesan(
                    "Centang persetujuan ketentuan penggunaan terlebih dahulu."
            );

            return false;
        }

        // VALIDASI EMAIL DUPLIKAT
        try {

            if (emailSudahTerdaftar(email)) {

                tampilkanPesan(
                        "Email sudah terdaftar. Silakan gunakan email lain."
                );

                return false;
            }

        } catch (SQLException e) {

            tampilkanErrorDatabase(e);

            return false;
        }

        return true;
    }

    // MEMERIKSA EMAIL DUPLIKAT
    private boolean emailSudahTerdaftar(
            String email
    ) throws SQLException {

        String sql =
                "SELECT 1 FROM public.users "
                + "WHERE LOWER(email) = LOWER(?)";

        if (selectedId != null) {

            sql += " AND id <> ?";
        }

        sql += " LIMIT 1";

        try (
                Connection conn = koneksi();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, email);

            if (selectedId != null) {

                ps.setInt(2, selectedId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    // HASH PASSWORD MENGGUNAKAN PBKDF2
    private String hashPassword(
            String password
    ) {

        try {

            int iterations = 65536;

            byte[] salt = new byte[16];

            new SecureRandom().nextBytes(salt);

            char[] chars = password.toCharArray();

            KeySpec spec = new PBEKeySpec(
                    chars,
                    salt,
                    iterations,
                    256
            );

            byte[] hash = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

            ((PBEKeySpec) spec).clearPassword();

            return "pbkdf2_sha256$"
                    + iterations + "$"
                    + Base64.getEncoder().encodeToString(salt)
                    + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Gagal mengamankan password.", e
            );
        }
    }

    // PESAN ERROR DATABASE
    private void tampilkanErrorDatabase(
            SQLException e
    ) {

        String pesan =
                "Tidak dapat memproses database PostgreSQL.\n\n"
                + e.getMessage();

        JOptionPane.showMessageDialog(
                frame,
                pesan,
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // PESAN VALIDASI
    private void tampilkanPesan(
            String pesan
    ) {

        JOptionPane.showMessageDialog(
                frame,
                pesan,
                "Periksa Data",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // RESET FORM
    private void resetForm() {

        txtNama.setText("");
        txtEmail.setText("");
        txtTelepon.setText("");

        txtPassword.setText("");
        txtKonfirmasi.setText("");

        sembunyikanPassword();

        chkSetuju.setSelected(false);

        selectedId = null;

        tabel.clearSelection();

        btnTambah.setEnabled(true);
        btnEdit.setEnabled(true);
        btnUpdate.setEnabled(false);
    }
}