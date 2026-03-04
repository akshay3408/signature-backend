package com.akshay.signatureapp.pdf; 

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class PdfSignatureService { 
     public String signPdf(
            String originalPdfPath,
            String signatureImagePath,
            float x,
            float y,
            int pageNumber
    ) throws IOException {

        File file = new File(originalPdfPath);
        PDDocument document = PDDocument.load(file);

        PDPage page = document.getPage(pageNumber - 1);

        PDImageXObject signature =
                PDImageXObject.createFromFile(signatureImagePath, document);

        PDPageContentStream contentStream =
                new PDPageContentStream(
                        document,
                        page,
                        PDPageContentStream.AppendMode.APPEND,
                        true
                );

        contentStream.drawImage(signature, x, y, 150, 50);

        contentStream.close();

        String signedPdfPath =
                originalPdfPath.replace(".pdf", "_SIGNED.pdf");

        document.save(signedPdfPath);
        document.close();

        return signedPdfPath;
    }
} 