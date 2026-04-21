package FieldProgram;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RestoranChill {

    JFrame frame;
    JTable tableOrder, tableMenu;
    DefaultTableModel modelOrder, modelMenu;

    String[][] dataMenu = {
        {"A001", "Nasi Goreng", "15000"},
        {"A002", "Nasi Kuning", "12000"},
        {"A003", "Nasi Lemak", "18000"},
        {"B001", "Mie Aceh", "15000"},
        {"B002", "Mie Nyemek", "12000"},
        {"B003", "Mie Bangladesh", "20000"},
        {"C001", "Udang Asam Manis", "18000"},
        {"C002", "Hiu Sambal Rica", "35000"},
        {"C003", "Patin Bakar", "25000"},
        {"D001", "Es Teh", "5000"},
        {"D002", "Es Sirup", "5000"},
        {"D003", "Es Jeruk Peras", "7000"}
    };

    public RestoranChill() {
        frame = new JFrame("Restoran Chill - Sistem Kasir");
        frame.setSize(800, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        modelMenu = new DefaultTableModel(new String[]{"Kode", "Nama", "Harga"}, 0);
        for (String[] item : dataMenu) {
            modelMenu.addRow(new Object[]{
                item[0],item[1],"Rp " + item[2]});
        }

        tableMenu = new JTable(modelMenu);
        JPanel panelMenu = new JPanel(new BorderLayout());
        panelMenu.setBorder(BorderFactory.createTitledBorder("Daftar Menu"));
        panelMenu.add(new JScrollPane(tableMenu), BorderLayout.CENTER);
        panelMenu.setPreferredSize(new Dimension(300, 0));
        frame.add(panelMenu, BorderLayout.WEST);

        modelOrder = new DefaultTableModel(new String[]{"Nama", "Menu", "Jumlah", "Total"}, 0);
        tableOrder = new JTable(modelOrder);

        JPanel panelOrder = new JPanel(new BorderLayout());
        panelOrder.setBorder(BorderFactory.createTitledBorder("Pesanan"));
        panelOrder.add(new JScrollPane(tableOrder), BorderLayout.CENTER);
        frame.add(panelOrder, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel();

        JButton btnPesan = new JButton("Tambah Pesanan");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBayar = new JButton("Bayar");

        btnPesan.addActionListener(e -> bukaFormPesan());

        btnHapus.addActionListener(e -> {
            int row = tableOrder.getSelectedRow();
            if (row != -1) {
                modelOrder.removeRow(row);
            } else {
                JOptionPane.showMessageDialog(frame, "Pilih data yang ingin dihapus!");
            }
        });

        btnBayar.addActionListener(e -> prosesPembayaran());

        panelBawah.add(btnPesan);
        panelBawah.add(btnHapus);
        panelBawah.add(btnBayar);

        frame.add(panelBawah, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public void bukaFormPesan() {
    JDialog dialog = new JDialog(frame, "Input Pesanan", true);
    dialog.setSize(300, 250);
    dialog.setLayout(new GridLayout(4, 2, 5, 5));

    JTextField txtNama = new JTextField();
    JTextField txtKode = new JTextField();
    JTextField txtJumlah = new JTextField();

    JButton btnSubmit = new JButton("Simpan");

    btnSubmit.addActionListener(e -> {
        String nama = txtNama.getText();
        String kode = txtKode.getText().toUpperCase();
        String jumlahStr = txtJumlah.getText();

        if (nama.trim().isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Mohon masukkan nama anda!");
            return;
        }else if (!nama.matches("[a-zA-Z ]+")) {
            JOptionPane.showMessageDialog(dialog, "Mohon hanya gunakan nama saja!");
            return;
        }
        
        if (!jumlahStr.matches("\\d+")) {
            JOptionPane.showMessageDialog(dialog, "Jumlah harus angka!");
            return;
        }

        String namaMenu = null;
        int harga = 0;
        boolean ditemukan = false;

        for (String[] item : dataMenu) {
            if (item[0].equalsIgnoreCase(kode)) {
                namaMenu = item[1];
                harga = Integer.parseInt(item[2]);
                ditemukan = true;
                break;
            }
        }

        if (!ditemukan) {
            JOptionPane.showMessageDialog(dialog, "Kode menu tidak tersedia!");
            return;
        }

        int jumlah = Integer.parseInt(jumlahStr);
        int total = harga * jumlah;

        modelOrder.addRow(new Object[]{nama,namaMenu,jumlah,"Rp " + total});

        dialog.dispose();
    });

    dialog.add(new JLabel("Nama:"));
    dialog.add(txtNama);
    dialog.add(new JLabel("Kode Menu:"));
    dialog.add(txtKode);
    dialog.add(new JLabel("Jumlah:"));
    dialog.add(txtJumlah);
    dialog.add(new JLabel());
    dialog.add(btnSubmit);

    dialog.setLocationRelativeTo(frame);
    dialog.setVisible(true);
}
    
    public void prosesPembayaran() {
    if (modelOrder.getRowCount() == 0) {
        JOptionPane.showMessageDialog(frame, "Pesanan masih kosong!");
        return;
    }

    int totalTagihan = 0;

    for (int i = 0; i < modelOrder.getRowCount(); i++) {
        String val = modelOrder.getValueAt(i, 3).toString();
        totalTagihan += Integer.parseInt(val.replace("Rp ", ""));
    }

    while (true) {
        String inputBayar = JOptionPane.showInputDialog(frame,"Total: Rp " + totalTagihan + "\nMasukkan uang:");

        if (inputBayar == null) return;

        if (!inputBayar.matches("\\d+")) {
            JOptionPane.showMessageDialog(frame, "Masukkan angka yang valid!");
            continue;
        }

        int bayar = Integer.parseInt(inputBayar);

        if (bayar < totalTagihan) {
            JOptionPane.showMessageDialog(frame,"Uang yang anda masukkan kurang, masukkan kembali nominal yang sesuai!");
        } else {
            int kembalian = bayar - totalTagihan;
            JOptionPane.showMessageDialog(frame,"Pembayaran berhasil!\nKembalian: Rp " + kembalian);

            modelOrder.setRowCount(0);
            break;
        }
    }
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RestoranChill::new);
    }
}