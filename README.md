# Autobrand - Proba practică Java

Proiect realizat pentru proba practică Autobrand.

Aplicația este făcută în Java Spring Boot și include partea de web scraping, salvare produse în baza de date, interfață web, procesare PDF și generare CSV.

## Tehnologii folosite

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- Thymeleaf
- PostgreSQL
- Docker
- Playwright Java
- Apache PDFBox
- OpenCSV
- Maven

## Funcționalități

Aplicația permite:

- preluarea produselor de pe site-ul web-scraping.dev;
- salvarea produselor în PostgreSQL;
- afișarea produselor într-o interfață web;
- editarea și ștergerea produselor;
- filtrarea și sortarea produselor;
- exportul produselor în CSV;
- încărcarea unei facturi PDF;
- extragerea produsului din factură;
- generarea unui CSV cu datele extrase din PDF;
- calcularea prețului în RON folosind curs valutar;
- autentificare simplă.

## Web scraping

Pentru produsele preluate de pe site se salvează:

- imagine;
- denumire;
- preț;
- monedă;
- descriere;
- curs valutar;
- preț în RON.

Produsele sunt salvate fără duplicate, folosind denumirea ca identificator.

## Procesare PDF

Aplicația permite încărcarea facturii PDF primite în probă.

Din factură se extrag:

- cod produs;
- denumire produs;
- preț unitar;
- monedă;
- cantitate.

La final se descarcă automat un fișier CSV cu informațiile extrase.

## Autentificare

Date de test:

```text
Utilizator: admin
Parolă: admin123
