package com.siplab.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import javax.swing.table.TableModel;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/** Membuat file PDF laporan (L1 dan L2) dari isi tabel yang sedang dipratinjau. */
public final class LaporanPdf {
    private LaporanPdf() {
    }

    public static void buat(File file, String judul, String keterangan, TableModel data, String penutup)
            throws IOException {
        // try-with-resources: file pasti ditutup walaupun terjadi error
        try (OutputStream out = new FileOutputStream(file)) {
            Document dok = new Document(PageSize.A4);
            PdfWriter.getInstance(dok, out);
            dok.open();

            Paragraph kop = new Paragraph("SIPLab - Peminjaman Alat Laboratorium\n" + judul,
                    new Font(Font.HELVETICA, 14, Font.BOLD));
            kop.setAlignment(Element.ALIGN_CENTER);
            dok.add(kop);
            dok.add(new Paragraph("\n" + keterangan + "\n\n"));

            PdfPTable tabel = new PdfPTable(data.getColumnCount());
            tabel.setWidthPercentage(100);
            for (int k = 0; k < data.getColumnCount(); k++) {
                tabel.addCell(new PdfPCell(new Phrase(data.getColumnName(k),
                        new Font(Font.HELVETICA, 11, Font.BOLD))));
            }
            for (int b = 0; b < data.getRowCount(); b++) {
                for (int k = 0; k < data.getColumnCount(); k++) {
                    tabel.addCell(String.valueOf(data.getValueAt(b, k)));
                }
            }
            dok.add(tabel);
            dok.add(new Paragraph("\n" + penutup));
            dok.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
    }
}
