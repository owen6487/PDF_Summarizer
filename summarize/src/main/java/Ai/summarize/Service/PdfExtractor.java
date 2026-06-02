package Ai.summarize.Service;


import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.Loader;


@Service

public class PdfExtractor {
    public String extractText(MultipartFile file) {
        if(file.isEmpty()){
            throw new IllegalArgumentException("File is empty");
        }
        String originalFilename = file.getOriginalFilename();
        if(originalFilename==null || !originalFilename.endsWith(".pdf")){
            throw new IllegalArgumentException("Filename is empty");
        }

        try ( PDDocument document = Loader.loadPDF(file.getBytes())){
            if (document.isEncrypted()){
                throw new IllegalArgumentException("Document is encrypted");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            if(text.isEmpty()){
                throw new IllegalArgumentException("Extracted text is empty");
            }
            return text.trim();
        }
        catch (Exception e){
            throw new RuntimeException("Failed to extract text from PDF", e);
        }
    }
}
