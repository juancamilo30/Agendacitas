package reporte;

import modelo.Cita;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReporteCitasPDF {

    private static final String EMPRESA = "AgendaCitas";

    private static final Color AZUL = new Color(41, 128, 185);
    private static final Color TEXTO = new Color(44, 62, 80);
    private static final Color GRIS = new Color(127, 140, 141);
    private static final Color FILA_ALTERNA = new Color(245, 247, 249);

    public static void generar(List<Cita> citas, File archivo, String filtro)
            throws IOException, DocumentException {

        Font fEmpresa = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.BOLD, AZUL);
        Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA, 24, Font.BOLD, TEXTO);
        Font fInfo = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, GRIS);
        Font fEncabezado = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.BOLD, Color.WHITE);
        Font fCuerpo = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, TEXTO);
        Font fCuerpoNegrita = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, TEXTO);
        Font fResumen = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.BOLD, TEXTO);

        Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);

        try (FileOutputStream fos = new FileOutputStream(archivo)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            try {
                // ---------- Encabezado ----------
                doc.add(new Paragraph(EMPRESA.toUpperCase(), fEmpresa));

                Paragraph titulo = new Paragraph("Reporte de Citas", fTitulo);
                titulo.setSpacingAfter(2);
                doc.add(titulo);

                String fecha = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                Paragraph info = new Paragraph("Generado el " + fecha
                        + "   |   Filtro: " + filtro
                        + "   |   Total: " + citas.size() + " cita(s)", fInfo);
                info.setSpacingAfter(14);
                doc.add(info);

                // ---------- Tabla ----------
                PdfPTable tabla = new PdfPTable(6);
                tabla.setWidthPercentage(100);
                tabla.setWidths(new float[]{0.6f, 3f, 1.5f, 1f, 3.2f, 1.6f});
                tabla.setHeaderRows(1);   // el encabezado se repite en cada página

                String[] encabezados = {"ID", "Persona", "Fecha", "Hora", "Motivo", "Estado"};
                for (String e : encabezados) {
                    tabla.addCell(celda(e, fEncabezado, AZUL, Element.ALIGN_CENTER));
                }

                Map<String, Integer> conteo = new LinkedHashMap<>();
                boolean alterna = false;

                for (Cita c : citas) {
                    Color fondo = alterna ? FILA_ALTERNA : Color.WHITE;

                    tabla.addCell(celda(String.valueOf(c.getId()), fCuerpo, fondo, Element.ALIGN_CENTER));
                    tabla.addCell(celda(c.getNombrePersona(), fCuerpo, fondo, Element.ALIGN_LEFT));
                    tabla.addCell(celda(formatearFecha(c.getFecha()), fCuerpo, fondo, Element.ALIGN_CENTER));
                    tabla.addCell(celda(c.getHora(), fCuerpo, fondo, Element.ALIGN_CENTER));
                    tabla.addCell(celda(c.getMotivo(), fCuerpo, fondo, Element.ALIGN_LEFT));
                    tabla.addCell(celda(c.getEstado(), fCuerpoNegrita,
                            colorEstado(c.getEstado()), Element.ALIGN_CENTER));

                    conteo.merge(c.getEstado() == null ? "Sin estado" : c.getEstado(), 1, Integer::sum);
                    alterna = !alterna;
                }
                doc.add(tabla);

                // ---------- Resumen ----------
                StringBuilder sb = new StringBuilder("Resumen:  ");
                for (Map.Entry<String, Integer> e : conteo.entrySet()) {
                    sb.append(e.getKey()).append(": ").append(e.getValue()).append("     ");
                }
                Paragraph resumen = new Paragraph(sb.toString().trim(), fResumen);
                resumen.setSpacingBefore(14);
                doc.add(resumen);

                Paragraph pie = new Paragraph("Documento generado por " + EMPRESA, fInfo);
                pie.setSpacingBefore(8);
                doc.add(pie);

            } finally {
                doc.close();
            }
        }
    }

    // ---------- Utilidades ----------
    private static PdfPCell celda(String texto, Font fuente, Color fondo, int alineacion) {
        PdfPCell cell = new PdfPCell(new Phrase(texto == null ? "" : texto, fuente));
        cell.setBackgroundColor(fondo);
        cell.setHorizontalAlignment(alineacion);
        cell.setPadding(6);
        cell.setBorderColor(new Color(220, 224, 228));
        return cell;
    }

    private static Color colorEstado(String estado) {
        if (estado == null) {
            return Color.WHITE;
        }
        switch (estado) {
            case "Pendiente":  return new Color(255, 243, 205);   // amarillo claro
            case "Confirmada": return new Color(209, 236, 241);   // azul claro
            case "Completada": return new Color(212, 237, 218);   // verde claro
            case "Cancelada":  return new Color(248, 215, 218);   // rojo claro
            default:           return Color.WHITE;
        }
    }

    // Convierte 2026-11-05 en 05/11/2026
    private static String formatearFecha(String fecha) {
        try {
            return LocalDate.parse(fecha).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            return fecha == null ? "" : fecha;
        }
    }
}