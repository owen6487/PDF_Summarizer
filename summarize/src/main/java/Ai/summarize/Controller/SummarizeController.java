package Ai.summarize.Controller;

import Ai.summarize.Service.GroqService;
import Ai.summarize.Service.PdfExtractor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;



@RestController
@RequestMapping("/api")
public class SummarizeController {
    private final GroqService groqService;
    private final PdfExtractor pdfextractor;

    public SummarizeController(GroqService groqService, PdfExtractor pdfextractor) {
        this.groqService = groqService;
        this.pdfextractor = pdfextractor;
    }


    @PostMapping("/summarize")
    public ResponseEntity<String> summarizePdf(@RequestParam("file") MultipartFile file) {
        try {
            String extractedtext = pdfextractor.extractText(file);
            String summary = groqService.summarizeText(extractedtext);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error occurred while summarizing the PDF.");
        }
    }
}