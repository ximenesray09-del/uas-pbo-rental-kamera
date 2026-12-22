package com.umk.rental.view;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.JFileChooser;

/** Aksi bersama untuk PDF: tawarkan penyimpanan salinan setelah preview (dipakai FormTransaksi dan FormLaporan). */
final class PdfAksi {
    private PdfAksi() {
    }

    static void tawarkanSimpan(Component induk, File sumber, String namaDefault) throws IOException {
        if (!Tampilan.konfirmasi(induk, "Simpan salinan PDF?")) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(namaDefault));
        if (fc.showSaveDialog(induk) == JFileChooser.APPROVE_OPTION) {
            Files.copy(sumber.toPath(), fc.getSelectedFile().toPath(), StandardCopyOption.REPLACE_EXISTING);
            Tampilan.info(induk, "PDF disimpan di " + fc.getSelectedFile().getAbsolutePath());
        }
    }
}
