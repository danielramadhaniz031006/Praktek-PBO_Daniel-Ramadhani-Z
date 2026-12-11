import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

/**
 * EasyPrint - Stok Bahan Baku
 * Java Swing + PostgreSQL.
 *
 * Asumsi struktur tabel public.bahan_baku:
 * id, nama_bahan, stok, satuan, reorder_point.
 * Riwayat restock/koreksi disimpan di public.riwayat_stok.
 */
public class StokBahanBaku {

    // KONFIGURASI DATABASE
    private static final String DB_URL ="";

    private static final String DB_USER = "";

    private static final String DB_PASSWORD = "";

    // WARNA APLIKASI
    private static final Color BLUE = new Color(91, 119, 211);
    private static final Color BG = new Color(241, 245, 255);
    private static final Color TEXT = new Color(31, 43, 65);
    private static final Color MUTED = new Color(105, 116, 137);
    private static final Color RED = new Color(207, 91, 104);
    private static final Color GREEN = new Color(54, 159, 121);

    // KOMPONEN UTAMA
    private JFrame frame;
    private JTextField txtCari;
    private JTable tabel;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    private JLabel lblKritis;
    private JLabel lblTotal;
    private JLabel lblMasuk;

    private JTextArea areaLog;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new StokBahanBaku().buatTampilan()
        );
    }

    // KONEKSI POSTGRESQL
    private Connection koneksi() throws SQLException {

        try {
            Class.forName("org.postgresql.Driver");

        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Driver PostgreSQL belum ditambahkan ke project Maven.",
                    e
            );
        }

        return DriverManager.getConnection(
                DB_URL,
                DB_USER,
                DB_PASSWORD
        );
    }

    // MEMBUAT TAMPILAN UTAMA
    private void buatTampilan() {

        frame = new JFrame("EasyPrint - Stok Bahan Baku");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(1450, 900);
        frame.setMinimumSize(new Dimension(1100, 700));
        frame.setLocationRelativeTo(null);

        JPanel halaman = new JPanel();

        halaman.setBackground(BG);
        halaman.setBorder(
                new EmptyBorder(25, 32, 28, 32)
        );

        halaman.setLayout(
                new BoxLayout(halaman, BoxLayout.Y_AXIS)
        );

        halaman.add(buatHeader());
        halaman.add(Box.createVerticalStrut(28));

        halaman.add(buatKartuRingkasan());
        halaman.add(Box.createVerticalStrut(30));

        halaman.add(buatPanelInventaris());
        halaman.add(Box.createVerticalStrut(22));

        halaman.add(buatPanelLog());

        JScrollPane scroll = new JScrollPane(halaman);

        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(BG);

        frame.setContentPane(scroll);
        frame.setVisible(true);

        muatData();
        muatLog();
    }

    // HEADER APLIKASI
    private JPanel buatHeader() {

        JPanel panel = new JPanel(
                new BorderLayout()
        );

        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kiri = new JPanel();

        kiri.setOpaque(false);
        kiri.setLayout(
                new BoxLayout(kiri, BoxLayout.Y_AXIS)
        );

        JLabel judul = new JLabel("Stok Bahan Baku");

        judul.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        judul.setForeground(TEXT);

        JLabel subjudul = new JLabel(
                "Pantau kertas, tinta, dan bahan operasional."
        );

        subjudul.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        subjudul.setForeground(MUTED);

        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(6));
        kiri.add(subjudul);

        JPanel kanan = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        kanan.setOpaque(false);

        JButton notifikasi = new JButton("♧");

        gayaIkon(notifikasi);

        JLabel avatar = new JLabel(
                "OR",
                SwingConstants.CENTER
        );

        avatar.setOpaque(true);
        avatar.setBackground(new Color(224, 231, 250));
        avatar.setForeground(TEXT);

        avatar.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        avatar.setPreferredSize(
                new Dimension(34, 34)
        );

        kanan.add(notifikasi);
        kanan.add(avatar);

        panel.add(kiri, BorderLayout.WEST);
        panel.add(kanan, BorderLayout.EAST);

        return panel;
    }

    // STYLE IKON
    private void gayaIkon(JButton tombol) {

        tombol.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        tombol.setForeground(TEXT);
        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);

        tombol.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        tombol.setToolTipText("Notifikasi");
    }

    // KARTU RINGKASAN
    private JPanel buatKartuRingkasan() {

        JPanel baris = new JPanel(
                new GridLayout(1, 3, 18, 0)
        );

        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);

        baris.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 130)
        );

        lblKritis = new JLabel("0 item");
        lblTotal = new JLabel("0 SKU");
        lblMasuk = new JLabel("0 unit");

        baris.add(
                kartu("Bahan kritis", lblKritis, "Perlu restock", RED)
        );

        baris.add(
                kartu("Total item", lblTotal, null, BLUE)
        );

        baris.add(
                kartu("Stok masuk", lblMasuk, "Bulan ini", GREEN)
        );

        return baris;
    }

    // MEMBUAT KARTU
    private JPanel kartu(
            String judul,
            JLabel nilai,
            String badge,
            Color warna
    ) {

        JPanel kartu = new RoundedPanel(
                Color.WHITE,
                22
        );

        kartu.setLayout(
                new BorderLayout(4, 5)
        );

        kartu.setBorder(
                new EmptyBorder(15, 19, 13, 19)
        );

        kartu.setPreferredSize(
                new Dimension(250, 125)
        );

        JPanel isi = new JPanel();

        isi.setOpaque(false);

        isi.setLayout(
                new BoxLayout(isi, BoxLayout.Y_AXIS)
        );

        JLabel labelJudul = new JLabel(judul);

        labelJudul.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        labelJudul.setForeground(MUTED);

        nilai.setFont(
                new Font("Arial", Font.BOLD, 27)
        );

        nilai.setForeground(TEXT);

        isi.add(labelJudul);
        isi.add(Box.createVerticalStrut(5));
        isi.add(nilai);

        if (badge != null) {

            JLabel labelBadge = new JLabel(badge);

            labelBadge.setOpaque(true);
            labelBadge.setBackground(
                    new Color(229, 235, 252)
            );

            labelBadge.setForeground(TEXT);

            labelBadge.setFont(
                    new Font("Arial", Font.BOLD, 11)
            );

            labelBadge.setBorder(
                    new EmptyBorder(5, 13, 5, 13)
            );

            labelBadge.setAlignmentX(
                    Component.LEFT_ALIGNMENT
            );

            isi.add(Box.createVerticalStrut(8));
            isi.add(labelBadge);
        }

        JLabel ikon = new JLabel(
                "▥",
                SwingConstants.CENTER
        );

        ikon.setOpaque(true);
        ikon.setBackground(warna);
        ikon.setForeground(Color.WHITE);

        ikon.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        ikon.setPreferredSize(
                new Dimension(30, 30)
        );

        ikon.setMaximumSize(
                new Dimension(30, 30)
        );

        kartu.add(isi, BorderLayout.CENTER);
        kartu.add(ikon, BorderLayout.EAST);

        return kartu;
    }

    // PANEL INVENTARIS
    private JPanel buatPanelInventaris() {

        JPanel bagian = new JPanel();

        bagian.setOpaque(false);
        bagian.setAlignmentX(Component.LEFT_ALIGNMENT);

        bagian.setLayout(
                new BoxLayout(bagian, BoxLayout.Y_AXIS)
        );

        JLabel judul = new JLabel("Inventaris");

        judul.setFont(
                new Font("Arial", Font.BOLD, 23)
        );

        judul.setForeground(TEXT);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel alat = new JPanel(
                new BorderLayout(15, 0)
        );

        alat.setOpaque(false);

        alat.setBorder(
                new EmptyBorder(16, 0, 18, 0)
        );

        alat.setAlignmentX(Component.LEFT_ALIGNMENT);

        // PENCARIAN
        txtCari = new JTextField();

        txtCari.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        txtCari.setPreferredSize(
                new Dimension(300, 42)
        );

        txtCari.setMaximumSize(
                new Dimension(340, 42)
        );

        txtCari.setToolTipText("Cari nama bahan...");

        txtCari.putClientProperty(
                "JTextField.placeholderText",
                "Cari bahan..."
        );

        txtCari.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e
                    ) {
                        filterTabel();
                    }

                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e
                    ) {
                        filterTabel();
                    }

                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e
                    ) {
                        filterTabel();
                    }
                }
        );

        JPanel cariPanel = new JPanel(
                new BorderLayout()
        );

        cariPanel.setOpaque(false);

        JLabel ikonCari = new JLabel("⌕  ");

        ikonCari.setFont(
                new Font("Arial", Font.PLAIN, 24)
        );

        ikonCari.setForeground(MUTED);

        ikonCari.setBorder(
                new EmptyBorder(0, 10, 0, 4)
        );

        cariPanel.add(ikonCari, BorderLayout.WEST);
        cariPanel.add(txtCari, BorderLayout.CENTER);

        cariPanel.setPreferredSize(
                new Dimension(320, 42)
        );

        // TOMBOL RESTOCK UTAMA
        JButton btnRestock = new JButton("+ Restock");

        btnRestock.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        btnRestock.setForeground(Color.WHITE);
        btnRestock.setBackground(BLUE);
        btnRestock.setFocusPainted(false);

        btnRestock.setBorder(
                new EmptyBorder(11, 34, 11, 34)
        );

        btnRestock.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        btnRestock.addActionListener(
                e -> restockDariTombolUtama()
        );

        alat.add(cariPanel, BorderLayout.WEST);
        alat.add(btnRestock, BorderLayout.EAST);

        // WADAH TABEL
        JPanel wadahTabel = new RoundedPanel(
                Color.WHITE,
                20
        );

        wadahTabel.setLayout(
                new BorderLayout()
        );

        wadahTabel.setBorder(
                new EmptyBorder(15, 17, 12, 17)
        );

        wadahTabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        wadahTabel.setPreferredSize(
                new Dimension(1200, 430)
        );

        wadahTabel.setMinimumSize(
                new Dimension(700, 300)
        );

        String[] kolom = {
                "ID",
                "Nama bahan",
                "Stok",
                "Satuan",
                "Reorder point",
                "Status",
                "Aksi"
        };

        model = new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return column == 6;
            }
        };

        tabel = new JTable(model);

        tabel.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        tabel.setForeground(TEXT);
        tabel.setRowHeight(52);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);

        tabel.setGridColor(
                new Color(224, 229, 240)
        );

        tabel.setIntercellSpacing(
                new Dimension(0, 1)
        );

        tabel.setSelectionBackground(
                new Color(238, 243, 255)
        );

        tabel.setSelectionForeground(TEXT);
        tabel.setFillsViewportHeight(true);

        tabel.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        tabel.getTableHeader().setForeground(MUTED);
        tabel.getTableHeader().setBackground(Color.WHITE);

        tabel.getTableHeader().setPreferredSize(
                new Dimension(100, 40)
        );

        tabel.setAutoCreateRowSorter(true);

        sorter = new TableRowSorter<>(model);

        tabel.setRowSorter(sorter);

        // STATUS DAN AKSI
        tabel.getColumnModel()
                .getColumn(5)
                .setCellRenderer(new StatusRenderer());

        tabel.getColumnModel()
                .getColumn(6)
                .setCellRenderer(new ActionRenderer());

        tabel.getColumnModel()
                .getColumn(6)
                .setCellEditor(new ActionEditor());

        // Sembunyikan ID dari tampilan, tetapi tetap ada di model.
        tabel.getColumnModel().removeColumn(
                tabel.getColumnModel().getColumn(0)
        );

        tabel.getColumnModel().getColumn(0).setPreferredWidth(290);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(105);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(145);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(210);

        JScrollPane scroll = new JScrollPane(tabel);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        wadahTabel.add(
                scroll,
                BorderLayout.CENTER
        );

        bagian.add(judul);
        bagian.add(alat);
        bagian.add(wadahTabel);

        return bagian;
    }

    // PANEL LOG OTOMATIS
    private JPanel buatPanelLog() {

        JPanel panel = new RoundedPanel(
                Color.WHITE,
                20
        );

        panel.setLayout(
                new BorderLayout(8, 8)
        );

        panel.setBorder(
                new EmptyBorder(15, 18, 15, 18)
        );

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel judul = new JLabel("Log otomatis");

        judul.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        judul.setForeground(MUTED);

        areaLog = new JTextArea(5, 30);

        areaLog.setEditable(false);

        areaLog.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        areaLog.setForeground(TEXT);
        areaLog.setBackground(Color.WHITE);
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(areaLog);

        scroll.setBorder(null);

        scroll.setPreferredSize(
                new Dimension(1000, 115)
        );

        panel.add(judul, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        panel.setPreferredSize(
                new Dimension(1200, 155)
        );

        return panel;
    }

    // FILTER PENCARIAN
    private void filterTabel() {

        if (sorter == null) {
            return;
        }

        String teks = txtCari.getText().trim();

        if (teks.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(teks),
                            1
                    )
            );
        }
    }

    // MEMUAT DATA INVENTARIS
    private void muatData() {

        model.setRowCount(0);

        int jumlahKritis = 0;
        int totalItem = 0;

        String sql =
                "SELECT id, nama_bahan, stok, satuan, reorder_point "
                + "FROM public.bahan_baku ORDER BY nama_bahan";

        try (
                Connection conn = koneksi();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                int id = rs.getInt("id");
                String nama = rs.getString("nama_bahan");
                int stok = rs.getInt("stok");
                String satuan = rs.getString("satuan");
                int reorder = rs.getInt("reorder_point");

                String status =
                        stok <= reorder ? "Kritis" : "Aman";

                if (stok <= reorder) {
                    jumlahKritis++;
                }

                totalItem++;

                model.addRow(new Object[]{
                        id,
                        nama,
                        stok,
                        satuan,
                        reorder,
                        status,
                        "Aksi"
                });
            }

            lblKritis.setText(
                    jumlahKritis + " item"
            );

            lblTotal.setText(
                    totalItem + " SKU"
            );

            lblMasuk.setText(
                    hitungStokMasukBulanIni(conn) + " unit"
            );

        } catch (SQLException e) {

            tampilkanError(
                    "Gagal memuat data bahan baku. "
                    + "Periksa nama tabel/kolom dan koneksi database.\n\n"
                    + e.getMessage()
            );
        }
    }

    // MENGHITUNG STOK MASUK BULAN INI
    private int hitungStokMasukBulanIni(Connection conn) {

        String sql =
                "SELECT COALESCE(SUM(jumlah), 0) "
                + "FROM public.riwayat_stok "
                + "WHERE tipe = 'RESTOCK' "
                + "AND created_at >= date_trunc('month', CURRENT_DATE)";

        try (
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            // Tabel riwayat belum tersedia atau belum dapat diakses.
        }

        return 0;
    }

    // MEMUAT LOG AKTIVITAS
    private void muatLog() {

        if (areaLog == null) {
            return;
        }

        areaLog.setText("");

        String sql =
                "SELECT created_at, nama_bahan, tipe, jumlah, catatan "
                + "FROM public.riwayat_stok ORDER BY id DESC LIMIT 10";

        try (
                Connection conn = koneksi();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            SimpleDateFormat format =
                    new SimpleDateFormat("dd-MM-yyyy HH:mm");

            while (rs.next()) {

                Timestamp waktu = rs.getTimestamp("created_at");

                String tanggal = waktu == null
                        ? "-"
                        : format.format(new Date(waktu.getTime()));

                areaLog.append(
                        "• " + tanggal + " | "
                        + rs.getString("nama_bahan") + " | "
                        + rs.getString("tipe") + " | jumlah: "
                        + rs.getInt("jumlah") + " | "
                        + (
                                rs.getString("catatan") == null
                                        ? "-"
                                        : rs.getString("catatan")
                        )
                        + "\n"
                );
            }

            if (areaLog.getText().isEmpty()) {
                areaLog.setText("Belum ada aktivitas stok.");
            }

        } catch (SQLException e) {

            areaLog.setText(
                    "Tabel public.riwayat_stok belum tersedia. "
                    + "Jalankan SQL setup riwayat stok terlebih dahulu."
            );
        }
    }

    // RESTOCK DARI TOMBOL UTAMA
    private void restockDariTombolUtama() {

        if (model.getRowCount() == 0) {

            tampilkanPesan(
                    "Belum ada bahan baku yang dapat direstock."
            );

            return;
        }

        Vector<String> pilihanBahan = new Vector<>();
        Vector<Integer> daftarId = new Vector<>();

        for (int i = 0; i < model.getRowCount(); i++) {

            daftarId.add(
                    Integer.parseInt(
                            model.getValueAt(i, 0).toString()
                    )
            );

            pilihanBahan.add(
                    model.getValueAt(i, 1).toString()
            );
        }

        JComboBox<String> comboBahan =
                new JComboBox<>(pilihanBahan);

        JTextField txtJumlah = new JTextField();
        JTextField txtKeterangan = new JTextField();

        JPanel form = buatPanelDialog(
                new String[]{
                        "Bahan",
                        "Jumlah tambahan",
                        "Keterangan"
                },
                new JComponent[]{
                        comboBahan,
                        txtJumlah,
                        txtKeterangan
                }
        );

        int hasil = JOptionPane.showConfirmDialog(
                frame,
                form,
                "Restock Bahan",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        int index = comboBahan.getSelectedIndex();

        if (index < 0 || index >= daftarId.size()) {

            tampilkanPesan(
                    "Pilih bahan baku terlebih dahulu."
            );

            return;
        }

        prosesRestock(
                daftarId.get(index),
                txtJumlah.getText(),
                txtKeterangan.getText()
        );
    }

    // MEMBUAT PANEL DIALOG
    private JPanel buatPanelDialog(
            String[] label,
            JComponent[] input
    ) {

        JPanel panel = new JPanel(
                new GridLayout(label.length, 2, 8, 10)
        );

        panel.setBorder(
                new EmptyBorder(8, 8, 8, 8)
        );

        for (int i = 0; i < label.length; i++) {

            panel.add(new JLabel(label[i]));
            panel.add(input[i]);
        }

        return panel;
    }

    // VALIDASI RESTOCK
    private void prosesRestock(
            int id,
            String teksJumlah,
            String teksKeterangan
    ) {

        String inputJumlah = teksJumlah == null
                ? ""
                : teksJumlah.trim();

        if (inputJumlah.isEmpty()) {

            tampilkanPesan(
                    "Jumlah tambahan wajib diisi."
            );

            return;
        }

        final int jumlah;

        try {

            jumlah = Integer.parseInt(inputJumlah);

        } catch (NumberFormatException e) {

            tampilkanPesan(
                    "Jumlah tambahan harus berupa angka bulat."
            );

            return;
        }

        if (jumlah < 1) {

            tampilkanPesan(
                    "Jumlah tambahan minimal 1."
            );

            return;
        }

        String keterangan = teksKeterangan == null
                ? ""
                : teksKeterangan.trim();

        if (keterangan.length() > 200) {

            tampilkanPesan(
                    "Keterangan maksimal 200 karakter."
            );

            return;
        }

        simpanPerubahanStok(
                id,
                "RESTOCK",
                jumlah,
                keterangan.isEmpty() ? null : keterangan
        );
    }

    // RESTOCK DARI TOMBOL SETIAP BARIS
    private void restockItem(int viewRow) {

        int modelRow = tabel.convertRowIndexToModel(viewRow);

        int id = Integer.parseInt(
                model.getValueAt(modelRow, 0).toString()
        );

        String nama = model.getValueAt(
                modelRow,
                1
        ).toString();

        JTextField txtJumlah = new JTextField();
        JTextField txtKeterangan = new JTextField();

        JPanel form = buatPanelDialog(
                new String[]{
                        "Bahan",
                        "Jumlah tambahan",
                        "Keterangan"
                },
                new JComponent[]{
                        new JLabel(nama),
                        txtJumlah,
                        txtKeterangan
                }
        );

        int hasil = JOptionPane.showConfirmDialog(
                frame,
                form,
                "Restock Bahan",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        prosesRestock(
                id,
                txtJumlah.getText(),
                txtKeterangan.getText()
        );
    }

    // KOREKSI STOK
    private void koreksiItem(int viewRow) {

        int modelRow = tabel.convertRowIndexToModel(viewRow);

        int id = Integer.parseInt(
                model.getValueAt(modelRow, 0).toString()
        );

        String nama = model.getValueAt(
                modelRow,
                1
        ).toString();

        int stokSaatIni = Integer.parseInt(
                model.getValueAt(modelRow, 2).toString()
        );

        JTextField txtStokBaru = new JTextField(
                String.valueOf(stokSaatIni)
        );

        JTextField txtAlasan = new JTextField();

        JPanel form = buatPanelDialog(
                new String[]{
                        "Bahan",
                        "Stok baru",
                        "Alasan koreksi"
                },
                new JComponent[]{
                        new JLabel(nama),
                        txtStokBaru,
                        txtAlasan
                }
        );

        int hasil = JOptionPane.showConfirmDialog(
                frame,
                form,
                "Koreksi Stok",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        String inputStok = txtStokBaru.getText().trim();

        if (inputStok.isEmpty()) {

            tampilkanPesan(
                    "Stok baru wajib diisi."
            );

            return;
        }

        final int stokBaru;

        try {

            stokBaru = Integer.parseInt(inputStok);

        } catch (NumberFormatException e) {

            tampilkanPesan(
                    "Stok baru harus berupa angka bulat."
            );

            return;
        }

        if (stokBaru < 0) {

            tampilkanPesan(
                    "Stok baru tidak boleh negatif."
            );

            return;
        }

        String alasan = txtAlasan.getText().trim();

        if (alasan.isEmpty()) {

            tampilkanPesan(
                    "Alasan koreksi wajib diisi."
            );

            return;
        }

        if (alasan.length() > 200) {

            tampilkanPesan(
                    "Alasan koreksi maksimal 200 karakter."
            );

            return;
        }

        if (stokBaru == stokSaatIni) {

            tampilkanPesan(
                    "Stok baru sama dengan stok saat ini. Tidak ada perubahan."
            );

            return;
        }

        simpanPerubahanStok(
                id,
                "KOREKSI",
                stokBaru,
                alasan
        );
    }

    /**
     * Untuk RESTOCK, nilai adalah jumlah masuk.
     * Untuk KOREKSI, nilai adalah jumlah stok akhir yang benar.
     */
    private void simpanPerubahanStok(
            int id,
            String tipe,
            int nilai,
            String catatan
    ) {

        String ambil =
                "SELECT nama_bahan, stok "
                + "FROM public.bahan_baku "
                + "WHERE id = ? FOR UPDATE";

        String update =
                "UPDATE public.bahan_baku SET stok = ? WHERE id = ?";

        String insertLog =
                "INSERT INTO public.riwayat_stok "
                + "(bahan_baku_id, nama_bahan, tipe, jumlah, "
                + "stok_sebelum, stok_sesudah, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = koneksi()) {

            conn.setAutoCommit(false);

            try {

                String nama;
                int sebelum;

                try (
                        PreparedStatement ps = conn.prepareStatement(ambil)
                ) {

                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            throw new SQLException(
                                    "Data bahan baku tidak ditemukan."
                            );
                        }

                        nama = rs.getString("nama_bahan");
                        sebelum = rs.getInt("stok");
                    }
                }

                final int sesudah;

                try {

                    sesudah = "RESTOCK".equals(tipe)
                            ? Math.addExact(sebelum, nilai)
                            : nilai;

                } catch (ArithmeticException e) {

                    throw new SQLException(
                            "Jumlah stok melebihi batas angka yang dapat disimpan.",
                            e
                    );
                }

                int jumlahLog = "RESTOCK".equals(tipe)
                        ? nilai
                        : sesudah - sebelum;

                // UPDATE STOK
                try (
                        PreparedStatement ps = conn.prepareStatement(update)
                ) {

                    ps.setInt(1, sesudah);
                    ps.setInt(2, id);

                    ps.executeUpdate();
                }

                // INSERT RIWAYAT
                try (
                        PreparedStatement ps = conn.prepareStatement(insertLog)
                ) {

                    ps.setInt(1, id);
                    ps.setString(2, nama);
                    ps.setString(3, tipe);
                    ps.setInt(4, jumlahLog);
                    ps.setInt(5, sebelum);
                    ps.setInt(6, sesudah);

                    ps.setString(
                            7,
                            catatan == null || catatan.isEmpty()
                                    ? null
                                    : catatan
                    );

                    ps.executeUpdate();
                }

                conn.commit();

                JOptionPane.showMessageDialog(
                        frame,
                        "Stok " + nama + " berhasil diperbarui.\n"
                                + "Stok sebelumnya: " + sebelum + "\n"
                                + "Stok sekarang: " + sesudah,
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

                muatData();
                muatLog();

            } catch (SQLException e) {

                conn.rollback();
                throw e;

            } finally {

                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {

            tampilkanError(
                    "Gagal memperbarui stok. "
                    + "Pastikan tabel dan kolom database sudah sesuai.\n\n"
                    + e.getMessage()
            );
        }
    }

    // RENDERER STATUS
    private class StatusRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {

            JLabel label = new JLabel(
                    value == null ? "" : value.toString(),
                    SwingConstants.CENTER
            );

            label.setOpaque(true);

            label.setFont(
                    new Font("Arial", Font.BOLD, 12)
            );

            label.setBorder(
                    new EmptyBorder(6, 15, 6, 15)
            );

            if ("Kritis".equals(value)) {

                label.setBackground(
                        new Color(252, 229, 233)
                );

                label.setForeground(RED);

            } else {

                label.setBackground(
                        new Color(225, 243, 235)
                );

                label.setForeground(GREEN);
            }

            if (isSelected) {

                label.setBorder(
                        BorderFactory.createLineBorder(
                                new Color(190, 205, 240)
                        )
                );
            }

            return label;
        }
    }

    // RENDERER TOMBOL AKSI
    private class ActionRenderer
            implements TableCellRenderer {

        private final JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 7)
        );

        private final JButton restock =
                new JButton("Restock");

        private final JButton koreksi =
                new JButton("Koreksi");

        ActionRenderer() {

            panel.setOpaque(true);

            restock.setFocusable(false);
            koreksi.setFocusable(false);

            gayaTombolAksi(restock, true);
            gayaTombolAksi(koreksi, false);

            panel.add(restock);
            panel.add(koreksi);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {

            panel.setBackground(
                    isSelected
                            ? table.getSelectionBackground()
                            : Color.WHITE
            );

            return panel;
        }
    }

    // EDITOR TOMBOL AKSI
    private class ActionEditor
            extends AbstractCellEditor
            implements TableCellEditor {

        private final JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 7)
        );

        private final JButton restock =
                new JButton("Restock");

        private final JButton koreksi =
                new JButton("Koreksi");

        private int viewRow;

        ActionEditor() {

            panel.setBackground(Color.WHITE);

            gayaTombolAksi(restock, true);
            gayaTombolAksi(koreksi, false);

            restock.addActionListener(e -> {

                int row = viewRow;

                fireEditingStopped();

                restockItem(row);
            });

            koreksi.addActionListener(e -> {

                int row = viewRow;

                fireEditingStopped();

                koreksiItem(row);
            });

            panel.add(restock);
            panel.add(koreksi);
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table,
                Object value,
                boolean isSelected,
                int row,
                int column
        ) {

            viewRow = row;

            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "Aksi";
        }
    }

    // STYLE TOMBOL AKSI
    private void gayaTombolAksi(
            JButton tombol,
            boolean utama
    ) {

        tombol.setFont(
                new Font("Arial", Font.BOLD, 11)
        );

        tombol.setFocusPainted(false);

        tombol.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        tombol.setBorder(
                new EmptyBorder(6, 12, 6, 12)
        );

        if (utama) {

            tombol.setBackground(BLUE);
            tombol.setForeground(Color.WHITE);

        } else {

            tombol.setBackground(Color.WHITE);
            tombol.setForeground(TEXT);

            tombol.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(225, 229, 238)
                            ),
                            new EmptyBorder(5, 11, 5, 11)
                    )
            );
        }
    }

    // PESAN VALIDASI
    private void tampilkanPesan(String pesan) {

        JOptionPane.showMessageDialog(
                frame,
                pesan,
                "Periksa Data",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // PESAN ERROR
    private void tampilkanError(String pesan) {

        JOptionPane.showMessageDialog(
                frame,
                pesan,
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // PANEL DENGAN SUDUT MEMBULAT
    private static class RoundedPanel extends JPanel {

        private final Color warna;
        private final int radius;

        RoundedPanel(
                Color warna,
                int radius
        ) {

            this.warna = warna;
            this.radius = radius;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(warna);

            g2.fillRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radius,
                    radius
            );

            g2.setColor(
                    new Color(229, 234, 245)
            );

            g2.drawRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radius,
                    radius
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}