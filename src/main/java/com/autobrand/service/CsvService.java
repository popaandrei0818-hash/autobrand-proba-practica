package com.autobrand.service;

import com.autobrand.entity.InvoiceItem;
import com.autobrand.entity.Product;
import com.opencsv.CSVWriter;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

@Service
public class CsvService {

    public File generate(List<InvoiceItem> items) throws Exception {

        File file = new File("invoice.csv");

        CSVWriter writer = new CSVWriter(new FileWriter(file));

        writer.writeNext(new String[]{
                "Cod produs",
                "Denumire produs",
                "Pret unitar",
                "Moneda",
                "Cantitate"
        });

        for (InvoiceItem item : items) {

            writer.writeNext(new String[]{
                    item.getCode(),
                    item.getName(),
                    String.valueOf(item.getPrice()),
                    item.getCurrency(),
                    String.valueOf(item.getQuantity())
            });
        }

        writer.close();

        return file;
    }

    public File generateProductsCsv(List<Product> products) throws Exception {

        File file = new File("products.csv");

        CSVWriter writer = new CSVWriter(new FileWriter(file));

        writer.writeNext(new String[]{
                "ID",
                "Denumire produs",
                "Pret",
                "Moneda",
                "Curs valutar",
                "Pret RON",
                "Descriere",
                "Imagine URL"
        });

        for (Product product : products) {

            writer.writeNext(new String[]{
                    product.getId() == null ? "" : String.valueOf(product.getId()),
                    product.getName() == null ? "" : product.getName(),
                    product.getPrice() == null ? "" : String.valueOf(product.getPrice()),
                    product.getCurrency() == null ? "" : product.getCurrency(),
                    product.getExchangeRate() == null ? "" : String.valueOf(product.getExchangeRate()),
                    product.getPriceRon() == null ? "" : String.valueOf(product.getPriceRon()),
                    product.getDescription() == null ? "" : product.getDescription(),
                    product.getImageUrl() == null ? "" : product.getImageUrl()
            });
        }

        writer.close();

        return file;
    }
}