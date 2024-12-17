package pl.lucki.furniture_api.infrastructure.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

@Service
public class WebScrapingService {

    //todo dodac scheduler ktory raz w tygodniu pobierze ceny i zapisze w bazie
//przykladowa strona pobierajaca cene silownika gazowego
//        String url ="https://bimeb.pl/pl/p/Podnosnik-gazowy-GTV-50N-ze-spowalniaczem-antracyt/10872";
//        String selector= ".price";
//        webScrapingService.getPriceByFirstSelector(url, ".main-price");

    public String getPriceByFirstSelector(String url, String selector) {
        try {
            // Pobranie strony
            Document doc = Jsoup.connect(url).get();

            // Znalezienie elementu z ceną
            Element priceElement = doc.selectFirst(selector); // Dostosuj selektor CSS
            if (priceElement != null) {
                return priceElement.text();
            } else {
                return "Cena nie została znaleziona.";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Wystąpił błąd podczas pobierania danych.";
        }
    }
}