package com.autobrand.service;

import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.net.URI;

@Service
public class CurrencyService {

    public double getExchangeRate(String moneda) {

        if (moneda == null || moneda.equalsIgnoreCase("RON")) {
            return 1.0;
        }

        try {
            Document document = DocumentBuilderFactory
                    .newInstance()
                    .newDocumentBuilder()
                    .parse(URI.create("https://www.bnr.ro/nbrfxrates.xml").toURL().openStream());

            NodeList cursuri = document.getElementsByTagName("Rate");

            for (int i = 0; i < cursuri.getLength(); i++) {

                String monedaCurenta = cursuri.item(i)
                        .getAttributes()
                        .getNamedItem("currency")
                        .getNodeValue();

                if (monedaCurenta.equalsIgnoreCase(moneda)) {
                    return Double.parseDouble(
                            cursuri.item(i)
                                    .getTextContent()
                                    .replace(",", ".")
                    );
                }
            }

        } catch (Exception exceptie) {
            exceptie.printStackTrace();
        }

        return 1.0;
    }
}