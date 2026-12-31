package com.marketplace.util;

import java.io.FileOutputStream;
import java.util.ArrayList;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import com.marketplace.model.Transaction;

// Utility class: generates the seller's sales report PDF using OpenPDF
// (same library as the buyer's receipt).
// File name pattern: salesreport_<seller_id>.pdf saved in the project folder.
// Layout: header (seller + date), ITEMS SOLD table (one row per sale),
// SALES SUMMARY (total items sold + total earnings).
public class SalesReportPdfGenerator {

    // Small font style helpers (same approach as ReceiptPdfGenerator)
    private Font titleFont;
    private Font normalFont;
    private Font boldFont;

    public SalesReportPdfGenerator() {
        this.titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
        this.normalFont = new Font(Font.HELVETICA, 12, Font.NORMAL);
        this.boldFont = new Font(Font.HELVETICA, 12, Font.BOLD);
    }

    // Generates salesreport_<sellerId>.pdf and returns the file name.
    // salesList = the seller's sales (same data as the My Sales table).
    // Returns null when the PDF could not be written.
    public String generateSalesReport(int sellerId, String sellerName,
            ArrayList<Transaction> salesList, int totalItemsSold, double totalEarnings) {

        // File name pattern: salesreport_<seller_id>.pdf
        String fileName = "salesreport_" + sellerId + ".pdf";

        Document document = new Document();
        try {
            // Open the PDF file for writing
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // ---------- REPORT HEADER ----------
            Paragraph title = new Paragraph("Pre-Loved Marketplace - Sales Report", titleFont);
            document.add(title);
            document.add(new Paragraph(" ")); // spacer line
            document.add(new Paragraph("Seller : " + sellerName, normalFont));
            document.add(new Paragraph("Generated at: " + new java.text.SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss").format(new java.util.Date()), normalFont));
            document.add(new Paragraph(" ")); // spacer line

            // ---------- ITEMS SOLD (one row per sale) ----------
            document.add(new Paragraph("-------------- ITEMS SOLD --------------", boldFont));
            document.add(new Paragraph(" ")); // spacer line

            // Real PDF table: 6 columns, one row per sold item
            PdfPTable table = new PdfPTable(6);
            table.addCell("Sale ID");
            table.addCell("Item");
            table.addCell("Buyer");
            table.addCell("Price (RM)");
            table.addCell("Paid (RM)");
            table.addCell("Date & Time");

            for (int i = 0; i < salesList.size(); i++) {
                Transaction sale = salesList.get(i);
                table.addCell(String.valueOf(sale.getTxId()));
                table.addCell(sale.getTxTitle());
                table.addCell(sale.getBuyerName());
                table.addCell(String.format("%.2f", sale.getOriginalPrice()));
                table.addCell(String.format("%.2f", sale.getFinalPrice()));
                table.addCell(sale.getTxDate());
            }
            document.add(table);
            document.add(new Paragraph(" ")); // spacer line

            // ---------- SALES SUMMARY ----------
            document.add(new Paragraph("============== SALES SUMMARY ==============", boldFont));
            document.add(new Paragraph(" ")); // spacer line
            document.add(new Paragraph("Total items sold : " + totalItemsSold, boldFont));
            document.add(new Paragraph("Total earnings   : RM"
                    + String.format("%.2f", totalEarnings), boldFont));
            document.add(new Paragraph(" ")); // spacer line

            document.add(new Paragraph("Thank you for selling with us!", normalFont));

            document.close();
        } catch (Exception e) {
            System.out.println("SalesReportPdfGenerator error: " + e.getMessage());
            return null;
        }
        return fileName;
    }
}
