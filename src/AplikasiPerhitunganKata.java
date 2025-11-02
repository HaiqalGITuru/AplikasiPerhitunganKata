/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class AplikasiPerhitunganKata extends javax.swing.JFrame {

    /**
     * Creates new form AplikasiPerhitunganKata
     */
    public AplikasiPerhitunganKata() {
        initComponents();
        setupRealTimeCalculation();
        setupSearchFieldPlaceholder();
    }

    private void setupRealTimeCalculation() {
        textAreaInput.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                hitungOtomatis();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitungOtomatis();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitungOtomatis();
            }
        });
    }

    private void setupSearchFieldPlaceholder() {
        fieldCari.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (fieldCari.getText().equals("Masukkan kata yang ingin dicari...")) {
                    fieldCari.setText("");
                    fieldCari.setForeground(java.awt.Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (fieldCari.getText().isEmpty()) {
                    fieldCari.setText("Masukkan kata yang ingin dicari...");
                    fieldCari.setForeground(new java.awt.Color(204, 204, 204));
                }
            }
        });
    }

    private void hitungOtomatis() {
        String teks = textAreaInput.getText();

        // Hitung jumlah karakter (termasuk spasi)
        int jumlahKarakter = teks.length();
        fieldJumlahKarakter.setText(String.valueOf(jumlahKarakter));

        // Hitung jumlah kata
        int jumlahKata = hitungKata(teks);
        fieldJumlahKata.setText(String.valueOf(jumlahKata));

        // Hitung jumlah kalimat
        int jumlahKalimat = hitungKalimat(teks);
        fieldJumlahKalimat.setText(String.valueOf(jumlahKalimat));

        // Hitung jumlah paragraf
        int jumlahParagraf = hitungParagraf(teks);
        fieldJumlahParagraf.setText(String.valueOf(jumlahParagraf));
    }

    // TAMBAHAN: Metode untuk menghitung jumlah kata
    private int hitungKata(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return 0;
        }
        String[] kata = teks.trim().split("\\s+");
        return kata.length;
    }

    // TAMBAHAN: Metode untuk menghitung jumlah kalimat
    private int hitungKalimat(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return 0;
        }
        String[] kalimat = teks.split("[.!?]+");
        int jumlah = 0;
        for (String s : kalimat) {
            if (!s.trim().isEmpty()) {
                jumlah++;
            }
        }
        return jumlah;
    }

    private int hitungParagraf(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return 0;
        }
        String[] paragraf = teks.split("\\n\\s*\\n");
        int jumlah = 0;
        for (String p : paragraf) {
            if (!p.trim().isEmpty()) {
                jumlah++;
            }
        }
        if (jumlah == 0 && !teks.trim().isEmpty()) {
            jumlah = 1;
        }
        return jumlah;
    }

    private void cariKata() {
        String kataCari = fieldCari.getText().trim();

        if (kataCari.isEmpty() || kataCari.equals("Masukkan kata yang ingin dicari...")) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan kata yang ingin dicari!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String teks = textAreaInput.getText();

        if (teks.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada teks untuk dicari!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jumlahKemunculan = 0;
        String teksLowerCase = teks.toLowerCase();
        String kataCariLowerCase = kataCari.toLowerCase();
        String[] kataArray = teksLowerCase.split("\\s+");

        for (String kata : kataArray) {
            String kataBersih = kata.replaceAll("[^a-zA-Z0-9]", "");
            if (kataBersih.equals(kataCariLowerCase)) {
                jumlahKemunculan++;
            }
        }

        fieldCariKataDapat.setText(kataCari);
        fieldBanyakKataCari.setText(String.valueOf(jumlahKemunculan));

        if (jumlahKemunculan == 0) {
            JOptionPane.showMessageDialog(this,
                    "Kata \"" + kataCari + "\" tidak ditemukan!",
                    "Hasil Pencarian",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void simpanFile() {
        String teks = textAreaInput.getText();

        if (teks.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada teks untuk disimpan!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan File");
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();

            if (!fileToSave.getName().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".txt");
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) {
                writer.write(teks);
                writer.newLine();
                writer.newLine();
                writer.write("========== STATISTIK ==========");
                writer.newLine();
                writer.write("Jumlah Kata: " + fieldJumlahKata.getText());
                writer.newLine();
                writer.write("Jumlah Karakter: " + fieldJumlahKarakter.getText());
                writer.newLine();
                writer.write("Jumlah Kalimat: " + fieldJumlahKalimat.getText());
                writer.newLine();
                writer.write("Jumlah Paragraf: " + fieldJumlahParagraf.getText());
                writer.newLine();

                JOptionPane.showMessageDialog(this,
                        "File berhasil disimpan!\n" + fileToSave.getAbsolutePath(),
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan file: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelInputKata = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        textAreaInput = new javax.swing.JTextArea();
        btnHitung = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        panelJumlahKata = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        fieldJumlahKata = new javax.swing.JTextField();
        panelJumlahKarakter = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        fieldJumlahKarakter = new javax.swing.JTextField();
        panelJumlahKalimat = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        fieldJumlahKalimat = new javax.swing.JTextField();
        jPanel6 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        fieldJumlahParagraf = new javax.swing.JTextField();
        panelPencarianKata = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        fieldCari = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        btnCari = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        fieldCariKataDapat = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        fieldBanyakKataCari = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        panelSimpan = new javax.swing.JPanel();
        btnSimpanFile = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        panelInputKata.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED), "Aplikasi Perhitungan Kata", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 24))); // NOI18N

        jLabel1.setText("Masukkan Kata :");

        textAreaInput.setColumns(20);
        textAreaInput.setRows(5);
        jScrollPane1.setViewportView(textAreaInput);

        btnHitung.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnHitung.setText("Hitung");
        btnHitung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHitungActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelInputKataLayout = new javax.swing.GroupLayout(panelInputKata);
        panelInputKata.setLayout(panelInputKataLayout);
        panelInputKataLayout.setHorizontalGroup(
            panelInputKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInputKataLayout.createSequentialGroup()
                .addGroup(panelInputKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelInputKataLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(panelInputKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1013, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panelInputKataLayout.createSequentialGroup()
                        .addGap(405, 405, 405)
                        .addComponent(btnHitung, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(49, Short.MAX_VALUE))
        );
        panelInputKataLayout.setVerticalGroup(
            panelInputKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInputKataLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnHitung)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        panelJumlahKata.setBackground(new java.awt.Color(255, 255, 255));
        panelJumlahKata.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel2.setText("Jumlah Kata");

        fieldJumlahKata.setEditable(false);
        fieldJumlahKata.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        fieldJumlahKata.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        fieldJumlahKata.setText("0");

        javax.swing.GroupLayout panelJumlahKataLayout = new javax.swing.GroupLayout(panelJumlahKata);
        panelJumlahKata.setLayout(panelJumlahKataLayout);
        panelJumlahKataLayout.setHorizontalGroup(
            panelJumlahKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJumlahKataLayout.createSequentialGroup()
                .addGroup(panelJumlahKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelJumlahKataLayout.createSequentialGroup()
                        .addGap(157, 157, 157)
                        .addComponent(jLabel2))
                    .addGroup(panelJumlahKataLayout.createSequentialGroup()
                        .addGap(63, 63, 63)
                        .addComponent(fieldJumlahKata, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(59, Short.MAX_VALUE))
        );
        panelJumlahKataLayout.setVerticalGroup(
            panelJumlahKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJumlahKataLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(fieldJumlahKata, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(31, Short.MAX_VALUE))
        );

        panelJumlahKarakter.setBackground(new java.awt.Color(255, 255, 255));
        panelJumlahKarakter.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel3.setText("Jumlah Karakter");

        fieldJumlahKarakter.setEditable(false);
        fieldJumlahKarakter.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        fieldJumlahKarakter.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        fieldJumlahKarakter.setText("0");

        javax.swing.GroupLayout panelJumlahKarakterLayout = new javax.swing.GroupLayout(panelJumlahKarakter);
        panelJumlahKarakter.setLayout(panelJumlahKarakterLayout);
        panelJumlahKarakterLayout.setHorizontalGroup(
            panelJumlahKarakterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJumlahKarakterLayout.createSequentialGroup()
                .addGap(166, 166, 166)
                .addComponent(jLabel3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelJumlahKarakterLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(fieldJumlahKarakter, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(77, 77, 77))
        );
        panelJumlahKarakterLayout.setVerticalGroup(
            panelJumlahKarakterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJumlahKarakterLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(fieldJumlahKarakter, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(32, Short.MAX_VALUE))
        );

        panelJumlahKalimat.setBackground(new java.awt.Color(255, 255, 255));
        panelJumlahKalimat.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel4.setText("Jumlah Kalimat");

        fieldJumlahKalimat.setEditable(false);
        fieldJumlahKalimat.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        fieldJumlahKalimat.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        fieldJumlahKalimat.setText("0");

        javax.swing.GroupLayout panelJumlahKalimatLayout = new javax.swing.GroupLayout(panelJumlahKalimat);
        panelJumlahKalimat.setLayout(panelJumlahKalimatLayout);
        panelJumlahKalimatLayout.setHorizontalGroup(
            panelJumlahKalimatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJumlahKalimatLayout.createSequentialGroup()
                .addGroup(panelJumlahKalimatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelJumlahKalimatLayout.createSequentialGroup()
                        .addGap(142, 142, 142)
                        .addComponent(jLabel4))
                    .addGroup(panelJumlahKalimatLayout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(fieldJumlahKalimat, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelJumlahKalimatLayout.setVerticalGroup(
            panelJumlahKalimatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJumlahKalimatLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fieldJumlahKalimat, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel5.setText("Jumlah Paragraf");

        fieldJumlahParagraf.setEditable(false);
        fieldJumlahParagraf.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        fieldJumlahParagraf.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        fieldJumlahParagraf.setText("0");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(164, 164, 164)
                        .addComponent(jLabel5))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(81, 81, 81)
                        .addComponent(fieldJumlahParagraf, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(72, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fieldJumlahParagraf, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(85, 85, 85)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelJumlahKata, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelJumlahKalimat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelJumlahKarakter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(94, 94, 94))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelJumlahKata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelJumlahKarakter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelJumlahKalimat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelPencarianKata.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel6.setText("Pencarian Kata");

        fieldCari.setForeground(new java.awt.Color(204, 204, 204));
        fieldCari.setText("Masukkan kata yang ingin dicari...");

        jLabel7.setText("Cari :");

        btnCari.setText("Cari");
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });

        jLabel8.setText("Kata");

        fieldCariKataDapat.setEditable(false);
        fieldCariKataDapat.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        jLabel9.setText("ditemukan sebanyak : ");

        fieldBanyakKataCari.setEditable(false);

        jLabel10.setText("Kali");

        javax.swing.GroupLayout panelPencarianKataLayout = new javax.swing.GroupLayout(panelPencarianKata);
        panelPencarianKata.setLayout(panelPencarianKataLayout);
        panelPencarianKataLayout.setHorizontalGroup(
            panelPencarianKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPencarianKataLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelPencarianKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addGroup(panelPencarianKataLayout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(18, 18, 18)
                        .addGroup(panelPencarianKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelPencarianKataLayout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(fieldCariKataDapat, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(fieldBanyakKataCari, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel10))
                            .addGroup(panelPencarianKataLayout.createSequentialGroup()
                                .addComponent(fieldCari, javax.swing.GroupLayout.PREFERRED_SIZE, 778, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelPencarianKataLayout.setVerticalGroup(
            panelPencarianKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPencarianKataLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addGroup(panelPencarianKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(fieldCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(btnCari))
                .addGap(18, 18, 18)
                .addGroup(panelPencarianKataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(fieldCariKataDapat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9)
                    .addComponent(fieldBanyakKataCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addContainerGap(30, Short.MAX_VALUE))
        );

        panelSimpan.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        btnSimpanFile.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        btnSimpanFile.setText("SIMPAN FILE");
        btnSimpanFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanFileActionPerformed(evt);
            }
        });

        jLabel11.setForeground(new java.awt.Color(153, 153, 153));
        jLabel11.setText("Program akan menghitung secara otomatis (real-time) saat Anda mengetik");

        javax.swing.GroupLayout panelSimpanLayout = new javax.swing.GroupLayout(panelSimpan);
        panelSimpan.setLayout(panelSimpanLayout);
        panelSimpanLayout.setHorizontalGroup(
            panelSimpanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSimpanLayout.createSequentialGroup()
                .addGap(457, 457, 457)
                .addComponent(btnSimpanFile)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelSimpanLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel11)
                .addGap(261, 261, 261))
        );
        panelSimpanLayout.setVerticalGroup(
            panelSimpanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSimpanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnSimpanFile)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 19, Short.MAX_VALUE)
                .addComponent(jLabel11)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelInputKata, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelPencarianKata, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelInputKata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(panelPencarianKata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnHitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHitungActionPerformed
        hitungOtomatis();
        JOptionPane.showMessageDialog(this,
                "Perhitungan selesai!",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnHitungActionPerformed

    private void btnSimpanFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanFileActionPerformed
        simpanFile();
    }//GEN-LAST:event_btnSimpanFileActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        cariKata();
    }//GEN-LAST:event_btnCariActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AplikasiPerhitunganKata().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHitung;
    private javax.swing.JButton btnSimpanFile;
    private javax.swing.JTextField fieldBanyakKataCari;
    private javax.swing.JTextField fieldCari;
    private javax.swing.JTextField fieldCariKataDapat;
    private javax.swing.JTextField fieldJumlahKalimat;
    private javax.swing.JTextField fieldJumlahKarakter;
    private javax.swing.JTextField fieldJumlahKata;
    private javax.swing.JTextField fieldJumlahParagraf;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panelInputKata;
    private javax.swing.JPanel panelJumlahKalimat;
    private javax.swing.JPanel panelJumlahKarakter;
    private javax.swing.JPanel panelJumlahKata;
    private javax.swing.JPanel panelPencarianKata;
    private javax.swing.JPanel panelSimpan;
    private javax.swing.JTextArea textAreaInput;
    // End of variables declaration//GEN-END:variables
}
