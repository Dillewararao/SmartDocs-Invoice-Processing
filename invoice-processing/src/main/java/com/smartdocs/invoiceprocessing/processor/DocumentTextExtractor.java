
package com.smartdocs.invoiceprocessing.processor;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Locale;

@Component
public class DocumentTextExtractor {

    private final String tessdataPath;

    public DocumentTextExtractor(
            @Value("${app.ocr.tessdata-path}")
            String tessdataPath) {

        this.tessdataPath = tessdataPath;
    }

    public String extractText(MultipartFile file)
            throws IOException, TesseractException {

        String filename = file.getOriginalFilename();

        if (filename == null) {
            throw new IllegalArgumentException(
                    "Filename is missing"
            );
        }

        String extension = filename
                .substring(filename.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT);

        if ("pdf".equals(extension)) {
            return extractPdfText(file);
        }

        if (extension.equals("png") ||
                extension.equals("jpg") ||
                extension.equals("jpeg") ||
                extension.equals("tif") ||
                extension.equals("tiff")) {

            return extractImageText(file);
        }

        throw new IllegalArgumentException(
                "Unsupported file format"
        );
    }

    private String extractPdfText(MultipartFile file)
            throws IOException, TesseractException {

        try (PDDocument document =
                     Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);

            // If PDF contains selectable text, use it.
            if (text != null && !text.isBlank()) {
                return text;
            }

            // Otherwise, perform OCR.
            PDFRenderer renderer = new PDFRenderer(document);

            StringBuilder extractedText = new StringBuilder();

            for (int page = 0;
                 page < document.getNumberOfPages();
                 page++) {

                BufferedImage image =
                        renderer.renderImageWithDPI(page, 300);

                extractedText.append(performOcr(image));
                extractedText.append("\n");
            }

            return extractedText.toString();
        }
    }

    private String extractImageText(MultipartFile file)
            throws IOException, TesseractException {

        BufferedImage image =
                ImageIO.read(file.getInputStream());

        if (image == null) {
            throw new IllegalArgumentException(
                    "Unable to read image file"
            );
        }

        return performOcr(image);
    }

    private String performOcr(BufferedImage image)
            throws TesseractException {

        Tesseract tesseract = new Tesseract();

        tesseract.setDatapath(tessdataPath);
        tesseract.setLanguage("eng");

        return tesseract.doOCR(image);
    }
}

