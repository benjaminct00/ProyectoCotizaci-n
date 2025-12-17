package org.uv.miniquote.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import org.uv.miniquote.entity.Cotizacion;
import org.uv.miniquote.entity.CotizacionDetalle;

import java.io.ByteArrayOutputStream;
import java.text.DecimalFormat;

@Service
public class PdfService {

    public byte[] generarPdfCotizacion(Cotizacion cotizacion) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.LETTER);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font bold = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font normal = new Font(Font.HELVETICA, 12, Font.NORMAL);

            document.add(new Paragraph("MiniQuote - Cotización", titleFont));
            document.add(new Paragraph(" ", normal));

            document.add(new Paragraph("Cotización ID: " + cotizacion.getId(), bold));
            document.add(new Paragraph("Fecha: " + cotizacion.getFecha(), normal));
            document.add(new Paragraph("Estado: " + cotizacion.getEstado(), normal));
            document.add(new Paragraph("Cliente (correo): " + cotizacion.getClienteUsuario().getCorreo(), normal));
            document.add(new Paragraph(" ", normal));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2.5f, 1.2f, 1.2f, 1.2f, 1.2f});

            table.addCell(header("Producto"));
            table.addCell(header("Cantidad"));
            table.addCell(header("P.Unit"));
            table.addCell(header("Total"));
            table.addCell(header("ID"));

            for (CotizacionDetalle d : cotizacion.getDetalles()) {
                table.addCell(cell(d.getProducto().getDescripcion()));
                table.addCell(cell(String.valueOf(d.getCantidad())));
                table.addCell(cell(money(d.getPrecioUnitario().doubleValue())));
                table.addCell(cell(money(d.getTotalLinea().doubleValue())));
                table.addCell(cell(String.valueOf(d.getProducto().getId())));
            }

            document.add(table);
            document.add(new Paragraph(" ", normal));

            document.add(new Paragraph("Subtotal: " + money(cotizacion.getSubtotal().doubleValue()), bold));
            document.add(new Paragraph("IVA: " + money(cotizacion.getIva().doubleValue()), bold));
            document.add(new Paragraph("Total: " + money(cotizacion.getTotal().doubleValue()), bold));

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF: " + e.getMessage());
        }
    }

    private PdfPCell header(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.HELVETICA, 12, Font.BOLD)));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(6);
        return c;
    }

    private PdfPCell cell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.HELVETICA, 11, Font.NORMAL)));
        c.setPadding(6);
        return c;
    }

    private String money(double value) {
        return "$" + new DecimalFormat("#,##0.00").format(value);
    }
}
