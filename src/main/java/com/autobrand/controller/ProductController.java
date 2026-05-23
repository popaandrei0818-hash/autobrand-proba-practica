package com.autobrand.controller;

import com.autobrand.entity.Product;
import com.autobrand.repository.ProductRepository;
import com.autobrand.service.CsvService;
import com.autobrand.service.ScrapingService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository repository;

    private final ScrapingService scrapingService;

    private final CsvService csvService;

    @GetMapping("/")
    public String afiseazaProduse(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model
    ) {

        List<Product> produse;

        Sort sortare = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        if (keyword != null && !keyword.trim().isEmpty()) {
            produse = repository.findByNameContainingIgnoreCase(keyword.trim());
        } else {
            produse = repository.findAll(sortare);
        }

        model.addAttribute("products", produse);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "index";
    }

    @GetMapping("/scrape")
    public String preiaProduseDePeSite() {

        scrapingService.scrapeProducts();

        return "redirect:/";
    }

    @GetMapping("/export-products")
    public ResponseEntity<InputStreamResource> exportaProduseCsv() throws Exception {

        File fisierCsv = csvService.generateProductsCsv(repository.findAll());

        InputStreamResource resursa =
                new InputStreamResource(new FileInputStream(fisierCsv));

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=produse.csv"
                )
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resursa);
    }

    @GetMapping("/edit/{id}")
    public String formularEditare(
            @PathVariable Long id,
            Model model
    ) {

        Product produs = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produsul nu există"));

        model.addAttribute("product", produs);

        return "edit";
    }

    @PostMapping("/edit/{id}")
    public String actualizeazaProdus(
            @PathVariable Long id,
            @ModelAttribute Product produsActualizat
    ) {

        Product produs = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produsul nu există"));

        produs.setName(produsActualizat.getName());
        produs.setPrice(rotunjeste(produsActualizat.getPrice(), 2));
        produs.setCurrency(produsActualizat.getCurrency());
        produs.setExchangeRate(rotunjeste(produsActualizat.getExchangeRate(), 4));

        if (produsActualizat.getPrice() != null && produsActualizat.getExchangeRate() != null) {
            produs.setPriceRon(
                    rotunjeste(
                            produsActualizat.getPrice() * produsActualizat.getExchangeRate(),
                            2
                    )
            );
        } else {
            produs.setPriceRon(produsActualizat.getPriceRon());
        }

        produs.setDescription(produsActualizat.getDescription());
        produs.setImageUrl(produsActualizat.getImageUrl());

        repository.save(produs);

        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String stergeProdus(@PathVariable Long id) {

        repository.deleteById(id);

        return "redirect:/";
    }

    private double rotunjeste(Double valoare, int zecimale) {

        if (valoare == null) {
            return 0.0;
        }

        double factor = Math.pow(10, zecimale);

        return Math.round(valoare * factor) / factor;
    }
}