package com.goodsmanagement.service;

import com.goodsmanagement.model.OrderDetails;
import com.goodsmanagement.model.OrderItem;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import org.springframework.stereotype.Service;

/**
 * Generates downloadable PDF invoices on demand in memory using iText.
 */
@Service
public class PdfBillService {

    private static final BaseColor HEADER_BG = new BaseColor(255, 204, 51);

    public byte[] generateOrderBillPdf(OrderDetails order) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, output);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

            Paragraph title = new Paragraph("Goods Management System", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            Paragraph divider = new Paragraph("****************************************************************************************************", normalFont);
            divider.setSpacingBefore(6);
            divider.setSpacingAfter(8);
            doc.add(divider);

            Paragraph details = new Paragraph(
                    "Order ID: " + order.getOrderId() + "\n"
                            + "Date: " + order.getOrderDate() + "\n"
                            + "Customer: " + order.getCustomer().getName()
                            + " (" + order.getCustomer().getMobileNumber() + ", " + order.getCustomer().getEmail() + ")\n"
                            + "Total Paid: " + order.getTotalPaid(),
                    normalFont);
            doc.add(details);
            doc.add(divider);

            PdfPTable table = new PdfPTable(new float[]{2.2f, 3.0f, 1.5f, 1.2f, 1.6f});
            table.setWidthPercentage(100);

            addHeaderCell(table, "Name", boldFont);
            addHeaderCell(table, "Description", boldFont);
            addHeaderCell(table, "Price Per Unit", boldFont);
            addHeaderCell(table, "Quantity", boldFont);
            addHeaderCell(table, "Sub Total Price", boldFont);

            for (OrderItem item : order.getItems()) {
                table.addCell(new Phrase(item.getProductName(), normalFont));
                table.addCell(new Phrase(item.getProductDescription(), normalFont));
                table.addCell(new Phrase(String.valueOf(item.getUnitPrice()), normalFont));
                table.addCell(new Phrase(String.valueOf(item.getQuantity()), normalFont));
                table.addCell(new Phrase(String.valueOf(item.getSubTotal()), normalFont));
            }

            doc.add(table);
            doc.add(divider);

            Paragraph thanks = new Paragraph("Thank You, Please Visit Again.", boldFont);
            thanks.setAlignment(Element.ALIGN_CENTER);
            doc.add(thanks);
        } catch (DocumentException ex) {
            throw new IllegalStateException("Failed to generate invoice PDF for order " + order.getOrderId(), ex);
        } finally {
            if (doc.isOpen()) {
                doc.close();
            }
        }
        return output.toByteArray();
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(HEADER_BG);
        cell.setPadding(6);
        table.addCell(cell);
    }
}
