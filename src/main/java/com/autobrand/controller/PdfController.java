package com.autobrand.controller;

import com.autobrand.entity.InvoiceItem;
import com.autobrand.entity.Product;
import com.autobrand.repository.ProductRepository;
import com.autobrand.service.CsvService;
import com.autobrand.service.PdfService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class PdfController {

    private final PdfService pdfService;

    private final CsvService csvService;

    private final ProductRepository productRepository;

    @PostMapping("/upload")
    public ResponseEntity<InputStreamResource> incarcaFactura(
            @RequestParam("file") MultipartFile fisier
    ) throws Exception {

        File fisierTemporar = File.createTempFile("factura-", ".pdf");

        fisier.transferTo(fisierTemporar);

        List<InvoiceItem> articoleFactura = pdfService.extract(fisierTemporar);

        for (InvoiceItem articol : articoleFactura) {

            Product produs = productRepository
                    .findByName(articol.getName())
                    .orElse(new Product());

            produs.setName(articol.getName());
            produs.setPrice(articol.getPrice());
            produs.setCurrency(articol.getCurrency());
            produs.setExchangeRate(1.0);
            produs.setPriceRon(articol.getPrice());
            produs.setDescription("Produs importat din factura PDF. Cod produs: " + articol.getCode());
            produs.setImageUrl("");

            productRepository.save(produs);

            System.out.println("Produs salvat din PDF: " + articol.getName());
        }

        File fisierCsv = csvService.generate(articoleFactura);

        InputStreamResource resursa =
                new InputStreamResource(new FileInputStream(fisierCsv));

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=factura.csv"
                )
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resursa);
    }
}