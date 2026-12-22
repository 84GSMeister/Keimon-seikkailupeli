package keimo;

import keimo.keimoengine.KeimoEngine;
import keimo.keimoengine.ikkuna.DialogiIkkunat;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.KeimoEngineSeikkailupeli;
import keimo.seikkailupeli.io.SyöteYhdistetty;

public class Sovellus {
    
    public static void käynnistä(String[] args) {
        boolean peli = false;
        for (String arg : args) {
            if (arg.contains("-peli")) {
                peli = true;
            }
        }
        if (peli) käynnistäPeli();
        else {
            String viesti = "Sovellus on yritetty käynnistää virheellisillä argumenteilla. Tämä voi tapahtua, jos sovellus on käynnistetty jar-tiedostosta suoraan.\n" +
                            "Versio 0.8.2:sta eteenpäin mukana tulee exe-tiedosto, joka käynnistää sovelluksen automaattisesti oikeilla argumenteilla.\n\n" +
                            "Peli on mahdollista käynnistää komentoriviltä vivulla \"-peli\", jos tiedät mitä teet (varaudu ongelmiin).\n" +
                            "Debug-käynnistystä varten mukana on myös bat-tiedosto.";
            String otsikko = "Virheelliset argumentit";
            DialogiIkkunat.viestiIkkuna(otsikko, viesti, "ok", "error", false);
        }
    }

    private static void käynnistäPeli() {
        Peli.uusiPeli();
        KeimoEngine engine = new KeimoEngineSeikkailupeli();
        engine.asetaIkkunanKoko(800, 600);
        engine.asetaIkkunaTeksti("Keimon seikkailupeli");
        engine.asetaIkkunanKuvake("tiedostot/kuvat/pelaaja_og.png");
        engine.asetaSyöte(new SyöteYhdistetty());
        engine.start();
        while (engine.glKäynnistetty) {
            try {
                Thread.sleep(100);
            }
            catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
