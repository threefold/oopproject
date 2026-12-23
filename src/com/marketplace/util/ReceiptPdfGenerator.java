package com.marketplace.util;

import java.io.FileOutputStream;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import com.marketplace.model.Transaction;

// Utility class: generates the PDF receipt using the OpenPDF library
// (the openpdf jar in the lib/ folder).
// File name pattern: receipt_<tx_id>.pdf saved in the project folder.
public class ReceiptPdfGenerator {

    // Small font style helpers (plain text only, no fancy layout)
    private Font titleFont;
    private Font normalFont;
    private Font boldFont;

    public ReceiptPdfGenerator() {
        this.titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
        this.normalFont = new Font(Font.HELVETICA, 12, Font.NORMAL);
        this.boldFont = new Font(Font.HELVETICA, 12, Font.BOLD);
    }

    // Generates receipt_<tx_id>.pdf and returns the file name.
    // Returns null when the PDF could not be written.
    public String generateReceipt(Transaction transaction, String buyerName) {

        // File name pattern: receipt_<tx_id>.pdf (change it here if needed)
        String fileName = "receipt_" + transaction.getTxId() + ".pdf";

        Document document = new Document();
        try {
            // Open the PDF file for writing
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // ---------- RECEIPT HEADER ----------
            Paragraph title = new Paragraph("Pre-Loved Marketplace - Official Receipt", titleFont);
            document.add(title);
            document.add(new Paragraph(" ")); // spacer line

            // ---------- RECEIPT DETAILS ----------
            document.add(new Paragraph("Transaction ID : " + transaction.getTxId(), normalFont));
            document.add(new Paragraph("Date          : " + transaction.getTxDate(), normalFont));
            document.add(new Paragraph("Buyer         : " + buyerName, normalFont));
            document.add(new Paragraph("Item ID       : " + transaction.getItemId(), normalFont));
            document.add(new Paragraph(" ")); // spacer line

            // ---------- PRICE BREAKDOWN ----------
            document.add(new Paragraph("Original Price : RM"
                    + String.format("%.2f", transaction.getOriginalPrice()), normalFont));
            document.add(new Paragraph("Points Redeemed : "
                    + transaction.getPointsRedeemed(), normalFont));
            document.add(new Paragraph("Discount        : RM"
                    + String.format("%.2f", transaction.getDiscountAmount()), normalFont));
            document.add(new Paragraph("Final Price     : RM"
                    + String.format("%.2f", transaction.getFinalPrice()), boldFont));
            document.add(new Paragraph("Points Earned   : "
                    + transaction.getPointsEarned(), boldFont));
            document.add(new Paragraph(" ")); // spacer line

            document.add(new Paragraph("Thank you for shopping with us!", normalFont));

            document.close();
        } catch (Exception e) {
            System.out.println("ReceiptPdfGenerator error: " + e.getMessage());
            return null;
        }
        return fileName;
    }
}
