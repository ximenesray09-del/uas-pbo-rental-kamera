package com.umk.rental.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.umk.rental.dao.LaporanDao.RekapBaris;
import com.umk.rental.model.DetailPenyewaan;
import com.umk.rental.model.Penyewaan;
import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/** Pembuat laporan PDF memakai OpenPDF: L1 bukti penyewaan dan L2 rekap periode. */
public final class LaporanPdf {
    private static final Font JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
    private static final Font TEBAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font BIASA = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font PUTIH = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

    private LaporanPdf() {
    }

    /** L1: bukti penyewaan per nomor transaksi (header + detail). */
    public static void buktiPenyewaan(Penyewaan p, File tujuan) throws IOException {
        try (FileOutputStream out = new FileOutputStream(tujuan)) {
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph("RENTAL KAMERA - BUKTI PENYEWAAN", JUDUL));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("No. Transaksi : " + p.getNo(), BIASA));
            doc.add(new Paragraph("Tanggal sewa  : " + Format.tanggal(p.getTanggal()), BIASA));
            doc.add(new Paragraph("Jatuh tempo   : " + Format.tanggal(p.getJatuhTempo()), BIASA));
            doc.add(new Paragraph("Penyewa       : " + p.getPenyewa().getNama() + " (" + p.getPenyewa().getJenis() + ")", BIASA));
            doc.add(new Paragraph("Petugas       : " + p.getPetugas().getNama(), BIASA));
            doc.add(new Paragraph("Status        : " + p.getStatus(), BIASA));
            doc.add(new Paragraph(" "));

            PdfPTable tabel = new PdfPTable(new float[] {1.2f, 3.2f, 1.2f, 1.2f, 2f, 1.6f});
            tabel.setWidthPercentage(100);
            kepala(tabel, "Kode", "Perlengkapan", "Jumlah", "Harga/hari", "Tgl kembali", "Denda");
            for (DetailPenyewaan d : p.getDetail()) {
                sel(tabel, d.getPerlengkapan().getKode(), Element.ALIGN_LEFT);
                sel(tabel, d.getPerlengkapan().getNama(), Element.ALIGN_LEFT);
                sel(tabel, String.valueOf(d.getJumlah()), Element.ALIGN_CENTER);
                sel(tabel, Format.rupiah(d.getPerlengkapan().getHargaSewa()), Element.ALIGN_RIGHT);
                sel(tabel, Format.tanggal(d.getTglKembali()), Element.ALIGN_CENTER);
                sel(tabel, Format.rupiah(d.getDenda()), Element.ALIGN_RIGHT);
            }
            doc.add(tabel);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Diskon " + p.getPenyewa().getJenis() + " : " + p.getPenyewa().getDiskonPersen() + "%", BIASA));
            doc.add(new Paragraph("Total sewa  : " + Format.rupiah(p.getTotalSewa()), TEBAL));
            doc.add(new Paragraph("Total denda : " + Format.rupiah(p.getTotalDenda()), TEBAL));
            doc.add(new Paragraph("Total bayar : " + Format.rupiah(p.getTotalSewa() + p.getTotalDenda()), TEBAL));
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
    }

    /** L2: rekap per periode (jumlah transaksi, unit, denda per penyewa). */
    public static void rekapPeriode(List<RekapBaris> data, LocalDate dari, LocalDate sampai, File tujuan)
            throws IOException {
        try (FileOutputStream out = new FileOutputStream(tujuan)) {
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph("RENTAL KAMERA - REKAP PENYEWAAN", JUDUL));
            doc.add(new Paragraph("Periode: " + Format.tanggal(dari) + " s/d " + Format.tanggal(sampai), BIASA));
            doc.add(new Paragraph(" "));

            PdfPTable tabel = new PdfPTable(new float[] {0.6f, 3.2f, 1.6f, 1.4f, 1.4f, 2f});
            tabel.setWidthPercentage(100);
            kepala(tabel, "No", "Penyewa", "Jenis", "Jml sewa", "Jml unit", "Total denda");
            int no = 1;
            int totalSewa = 0;
            int totalUnit = 0;
            int totalDenda = 0;
            for (RekapBaris r : data) {
                sel(tabel, String.valueOf(no++), Element.ALIGN_CENTER);
                sel(tabel, r.nama(), Element.ALIGN_LEFT);
                sel(tabel, r.jenis(), Element.ALIGN_LEFT);
                sel(tabel, String.valueOf(r.jumlahSewa()), Element.ALIGN_CENTER);
                sel(tabel, String.valueOf(r.jumlahUnit()), Element.ALIGN_CENTER);
                sel(tabel, Format.rupiah(r.totalDenda()), Element.ALIGN_RIGHT);
                totalSewa += r.jumlahSewa();
                totalUnit += r.jumlahUnit();
                totalDenda += r.totalDenda();
            }
            doc.add(tabel);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Total transaksi: " + totalSewa + " | Total unit: " + totalUnit
                    + " | Total denda: " + Format.rupiah(totalDenda), TEBAL));
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
    }

    /** Preview: membuka PDF dengan aplikasi PDF bawaan sistem. */
    public static void buka(File pdf) throws IOException {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Desktop.getDesktop().open(pdf);
        } else {
            throw new IOException("Preview tidak didukung di sistem ini. File tersimpan di: " + pdf.getAbsolutePath());
        }
    }

    private static void kepala(PdfPTable tabel, String... judul) {
        for (String j : judul) {
            PdfPCell cell = new PdfPCell(new Phrase(j, PUTIH));
            cell.setBackgroundColor(new Color(31, 78, 121));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            tabel.addCell(cell);
        }
    }

    private static void sel(PdfPTable tabel, String teks, int rata) {
        PdfPCell cell = new PdfPCell(new Phrase(teks, BIASA));
        cell.setHorizontalAlignment(rata);
        cell.setPadding(4);
        tabel.addCell(cell);
    }
}
