package com.autobrand.service;

import com.autobrand.entity.Product;
import com.autobrand.repository.ProductRepository;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScrapingService {

    private final ProductRepository repository;

    private final CurrencyService currencyService;

    public void scrapeProducts() {

        stergeProduseGresite();

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium()
                    .launch(new BrowserType.LaunchOptions()
                            .setHeadless(false));

            Page pagina = browser.newPage();

            pagina.navigate("https://www.web-scraping.dev/products");
            pagina.waitForLoadState();
            pagina.waitForTimeout(3000);

            Locator carduriProduse = pagina.locator(
                    "article, .product, .card, li:has(img), div:has(img)"
            );

            int numarCarduri = carduriProduse.count();

            System.out.println("Carduri găsite: " + numarCarduri);

            for (int i = 0; i < numarCarduri; i++) {

                try {
                    Locator cardProdus = carduriProduse.nth(i);

                    String textCard = cardProdus.innerText().trim();

                    if (!esteCardValid(textCard)) {
                        continue;
                    }

                    String denumire = extrageDenumire(textCard);
                    Double pret = extragePret(textCard);
                    String moneda = extrageMoneda(textCard);
                    String descriere = extrageDescriere(textCard, denumire);
                    String urlImagine = extrageImagine(cardProdus);

                    if (denumire == null || denumire.isBlank() || pret == null) {
                        continue;
                    }

                    double cursValutar = rotunjeste(currencyService.getExchangeRate(moneda), 4);
                    double pretRon = rotunjeste(pret * cursValutar, 2);

                    Product produs = repository
                            .findByName(denumire)
                            .orElse(new Product());

                    produs.setName(denumire);
                    produs.setPrice(rotunjeste(pret, 2));
                    produs.setCurrency(moneda);
                    produs.setExchangeRate(cursValutar);
                    produs.setPriceRon(pretRon);
                    produs.setDescription(descriere);
                    produs.setImageUrl(urlImagine);

                    repository.save(produs);

                    System.out.println("Produs salvat: " + denumire);

                } catch (Exception exceptie) {
                    exceptie.printStackTrace();
                }
            }

            browser.close();

        } catch (Exception exceptie) {
            exceptie.printStackTrace();
        }
    }

    private boolean esteCardValid(String textCard) {

        if (textCard == null || textCard.isBlank()) {
            return false;
        }

        String textMic = textCard.toLowerCase();

        if (!textMic.matches("(?s).*\\d+[.,]\\d{2}.*")) {
            return false;
        }

        if (textMic.contains("page 1 of total")
                || textMic.contains("results in")
                || textMic.contains("ascending")
                || textMic.contains("descending")) {
            return false;
        }

        return textCard.length() <= 1500;
    }

    private String extrageDenumire(String textCard) {

        String[] linii = textCard.split("\\r?\\n");

        for (String linie : linii) {

            String textCurat = linie.trim();

            if (textCurat.isBlank()) {
                continue;
            }

            if (esteTextInvalid(textCurat)) {
                continue;
            }

            if (textCurat.matches(".*\\d+[.,]\\d{2}.*")) {
                continue;
            }

            return textCurat;
        }

        return null;
    }

    private Double extragePret(String textCard) {

        String[] linii = textCard.split("\\r?\\n");

        for (String linie : linii) {

            String textCurat = linie.trim();

            if (!textCurat.matches(".*\\d+[.,]\\d{2}.*")) {
                continue;
            }

            String textPret = textCurat
                    .replace("$", "")
                    .replace("€", "")
                    .replace("RON", "")
                    .replaceAll("[^0-9.,]", "")
                    .replace(",", ".");

            if (textPret.isBlank()) {
                continue;
            }

            return Double.parseDouble(textPret);
        }

        return null;
    }

    private String extrageMoneda(String textCard) {

        if (textCard.contains("€")) {
            return "EUR";
        }

        if (textCard.toUpperCase().contains("RON")) {
            return "RON";
        }

        if (textCard.contains("$")) {
            return "USD";
        }

        return "USD";
    }

    private String extrageDescriere(String textCard, String denumire) {

        String[] linii = textCard.split("\\r?\\n");

        StringBuilder descriere = new StringBuilder();

        for (String linie : linii) {

            String textCurat = linie.trim();

            if (textCurat.isBlank()) {
                continue;
            }

            if (denumire != null && textCurat.equals(denumire)) {
                continue;
            }

            if (textCurat.matches(".*\\d+[.,]\\d{2}.*")) {
                continue;
            }

            if (esteTextInvalid(textCurat)) {
                continue;
            }

            descriere.append(textCurat).append(" ");
        }

        String rezultat = descriere.toString().trim();

        if (rezultat.isBlank()) {
            return "Descriere indisponibilă.";
        }

        if (rezultat.length() > 300) {
            return rezultat.substring(0, 300) + "...";
        }

        return rezultat;
    }

    private String extrageImagine(Locator cardProdus) {

        try {
            Locator imagine = cardProdus.locator("img").first();

            if (imagine.count() == 0) {
                return "";
            }

            String urlImagine = imagine.getAttribute("src");

            if (urlImagine == null) {
                return "";
            }

            if (urlImagine.startsWith("/")) {
                return "https://www.web-scraping.dev" + urlImagine;
            }

            return urlImagine;

        } catch (Exception exceptie) {
            return "";
        }
    }

    private boolean esteTextInvalid(String text) {

        if (text == null) {
            return true;
        }

        String valoare = text.trim().toLowerCase();

        return valoare.equals("all")
                || valoare.equals("apparel")
                || valoare.equals("consumables")
                || valoare.equals("household")
                || valoare.contains("ascending")
                || valoare.contains("descending")
                || valoare.contains("page 1 of total")
                || valoare.contains("results in");
    }

    private void stergeProduseGresite() {

        repository.findByName("ALL").ifPresent(repository::delete);
        repository.findByName("APPAREL").ifPresent(repository::delete);
        repository.findByName("CONSUMABLES").ifPresent(repository::delete);
        repository.findByName("HOUSEHOLD").ifPresent(repository::delete);
    }

    private double rotunjeste(double valoare, int zecimale) {

        double factor = Math.pow(10, zecimale);

        return Math.round(valoare * factor) / factor;
    }
}