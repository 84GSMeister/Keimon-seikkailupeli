package keimo.seikkailupeli.ruudut.editori.muokkausikkunat;

import keimo.keimoengine.collision.Piste;
import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.Teksti;
import keimo.keimoengine.grafiikat.guikomponentit.LabelKomponentti;
import keimo.keimoengine.grafiikat.guikomponentit.Nappi;
import keimo.keimoengine.grafiikat.guikomponentit.TooltipTeksti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.huone.Huone;
import keimo.seikkailupeli.objektit.kenttäkohteet.KenttäKohde;
import keimo.seikkailupeli.objektit.kenttäkohteet.avattavaEste.AvattavaEste;
import keimo.seikkailupeli.objektit.kenttäkohteet.triggeri.Triggeri;
import keimo.seikkailupeli.ruudut.editori.EditoriRuutu;

import java.util.HashMap;
import java.util.List;

public class PorttiMuokkausIkkuna {
    
    private static Renderöitävä pohjaTekstuuri = Assets.annaTekstuuri("editori_popup_pohja");
    private static LabelKomponentti pohja = new LabelKomponentti(0.5f, 0.5f, 0, 0, pohjaTekstuuri);

    private static Teksti otsikkoTeksti;
    private static Teksti triggeritTeksti;
    private static LabelKomponentti otsikko = new LabelKomponentti(0.45f, 0.1f, 0, 0.4f, otsikkoTeksti);
    private static Nappi triggeritValinta = new Nappi(0.45f, 0.1f, 0, 0, triggeritTeksti, new TooltipTeksti("Valitut triggerit"));
    private static Nappi okNappi = new Nappi(0.15f, 0.05f, -0.2f, -0.4f, Assets.annaTekstuuri("editori_nappi_ok"));
    private static Nappi peruutaNappi = new Nappi(0.15f, 0.05f, 0.2f, -0.4f, Assets.annaTekstuuri("editori_nappi_peruuta"));

    private static AvattavaEste avattavaEste;
    private static String triggeritString = "";

    private static enum MuokkausTilat {
        VAKIO,
        TRIGGERI_VALINTA;
    }
    private static MuokkausTilat muokkausTila = MuokkausTilat.VAKIO;

    public static void luoIkkunanTiedot(AvattavaEste obj) {
        avattavaEste = obj;
        triggeritString = "";
        List<Piste> triggerit = avattavaEste.annaVaaditutTriggerit();
        if (triggerit.size() > 0) {
            for (Piste p : triggerit) {
                triggeritString += p.x + "_" + p.y + "; ";
            }
        }
        else {
            triggeritString = "Ei valittuja triggereitä";
        }
    }

    public static void tarkistaHover(int hiiriX, int hiiriY) {
        switch (muokkausTila) {
            case TRIGGERI_VALINTA -> {
                TriggerinValintaIkkuna.tarkistaHover(hiiriX, hiiriY);
            }
            case null, default -> {
                triggeritValinta.hiiriSisällä(hiiriX, hiiriY);
                okNappi.hiiriSisällä(hiiriX, hiiriY);
                peruutaNappi.hiiriSisällä(hiiriX, hiiriY);
            }
        }
    }

    public static void tarkistaNapit(int hiiriX, int hiiriY) {
        switch (muokkausTila) {
            case TRIGGERI_VALINTA -> {
                TriggerinValintaIkkuna.tarkistaNapit(hiiriX, hiiriY);
            }
            case null, default -> {
                if (okNappi.hiiriSisällä(hiiriX, hiiriY)) {
                    tallennaMuutokset();
                }
                else if (peruutaNappi.hiiriSisällä(hiiriX, hiiriY)) {
                    EditoriRuutu.avaaMuokkausIkkuna(false);
                    EditoriRuutu.estäVahinkoPainallukset = true;
                }
                else if (triggeritValinta.hiiriSisällä(hiiriX, hiiriY)) {
                    TriggerinValintaIkkuna.avaaTriggerinValintaIkkuna();
                }
            }
        }
    }

    private static void tallennaMuutokset() {
        try {
            String[] triggeriListaString = triggeritString.split("; ");
            for (String s : triggeriListaString) {
                String[] xy = s.split("_");
                String xString = xy[0];
                String yString = xy[1];
                int x = Integer.parseInt(xString);
                int y = Integer.parseInt(yString);
                avattavaEste.lisääTriggeri(x, y);
                avattavaEste.päivitäLisäOminaisuudet();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            EditoriRuutu.avaaMuokkausIkkuna(false);
            EditoriRuutu.estäVahinkoPainallukset = true;
        }
    }

    private static void alustaGrafiikat() {
        if (otsikkoTeksti == null) {
            otsikkoTeksti = new Teksti("Otsikko", Väri.white, 800, 48);
            otsikko.päivitäSisältö(otsikkoTeksti);
            triggeritTeksti = new Teksti("Alaotsikko", Väri.white, 2800, 48);
            triggeritValinta.päivitäSisältö(triggeritTeksti);
        }
    }

    public static void renderöi(Shader shader, Ikkuna window) {
        switch (muokkausTila) {
            case TRIGGERI_VALINTA -> {
                TriggerinValintaIkkuna.renderöi(shader, window);
            }
            case null, default -> {
                alustaGrafiikat();
                if (avattavaEste != null) {
                    otsikkoTeksti.päivitäTeksti("Muokkaa " + avattavaEste.annaNimiSijamuodossa("partitiivi"), 1, 10);
                    triggeritTeksti.päivitäTeksti(triggeritString, 1, 5);
                }
                pohja.renderöi(shader, window);
                otsikko.renderöi(shader, window);
                triggeritValinta.renderöi(shader, window);
                okNappi.renderöi(shader, window);
                peruutaNappi.renderöi(shader, window);
                renderöiTooltipit(shader, window);
            }
        }
    }

    private static void renderöiTooltipit(Shader shader, Ikkuna window) {
        triggeritValinta.renderöiTooltip(shader, window);
    }

    private static class TriggerinValintaIkkuna {
    
        private static Renderöitävä pohjaTekstuuri = Assets.annaTekstuuri("editori_lisäikkuna_pohja");
        private static LabelKomponentti pohja = new LabelKomponentti(0.6f, 0.6f, 0, -0.15f, pohjaTekstuuri);
        private static HashMap<Nappi, String> triggeriVaihtoehdot = new HashMap<>();
        private static Teksti eiTriggereitäTeksti;
        private static LabelKomponentti eiTriggereitäLabel = new LabelKomponentti(0.4f, 0.3f, 0, 0, eiTriggereitäTeksti);

        private static Renderöitävä peruutaTekstuuri = Assets.annaTekstuuri("editori_nappi_peruuta");
        private static Renderöitävä nuoliTekstuuri = Assets.annaTekstuuri("editori_nappi_nuoli");
        private static Nappi peruutaNappi = new Nappi(0.15f, 0.05f, 0f, -0.65f, peruutaTekstuuri);
        private static Nappi nuoliYlösNappi = new Nappi(0.08f, 0.1f, 0.525f, 0.35f, nuoliTekstuuri);
        private static Nappi nuoliAlasNappi = new Nappi(0.08f, -0.1f, 0.525f, -0.65f, nuoliTekstuuri);

        private static int sarakkeet = 3;
        private static int rivit = 3;
        private static int scroll = 0;
        private static int maxScroll = 0;

        private static void avaaTriggerinValintaIkkuna() {
            muokkausTila = MuokkausTilat.TRIGGERI_VALINTA;
            triggeriVaihtoehdot.clear();
            maxScroll = 0;
            int i = 0;
            Huone h = EditoriRuutu.ladattuHuone;
            for (KenttäKohde[] kk : h.annaHuoneenKenttäSisältö()) {
                for (KenttäKohde k : kk) {
                    if (k instanceof Triggeri) {
                        Triggeri t = (Triggeri)k;
                        String xy = "" + t.annaSijX() + "_" + t.annaSijY();
                        Renderöitävä tekstuuri = t.annaTekstuuri();
                        triggeriVaihtoehdot.put(new Nappi(1/6f, 1/8f, 0, 0, tekstuuri, new TooltipTeksti(xy)), xy);
                        i++;
                        if (i % rivit == 0 && i > 0) maxScroll++;
                    }
                }
            }
        }

        private static void suljeTriggerinValintaIkkuna() {
            muokkausTila = MuokkausTilat.VAKIO;
        }

        private static void tarkistaHover(int hiiriX, int hiiriY) {
            peruutaNappi.hiiriSisällä(hiiriX, hiiriY);
            nuoliYlösNappi.hiiriSisällä(hiiriX, hiiriY);
            nuoliAlasNappi.hiiriSisällä(hiiriX, hiiriY);
            for (Nappi n : triggeriVaihtoehdot.keySet()) {
                n.hiiriSisällä(hiiriX, hiiriY);
            }
        }

        private static void tarkistaNapit(int hiiriX, int hiiriY) {
            if (peruutaNappi.hiiriSisällä(hiiriX, hiiriY)) {
                suljeTriggerinValintaIkkuna();
            }
            else if (nuoliYlösNappi.hiiriSisällä(hiiriX, hiiriY)) {
                if (scroll > 0) scroll--;
            }
            else if (nuoliAlasNappi.hiiriSisällä(hiiriX, hiiriY)) {
                if (scroll < maxScroll) scroll++;
            }
            else {
                try {
                    for (Nappi n : triggeriVaihtoehdot.keySet()) {
                        if (n.hiiriSisällä(hiiriX, hiiriY)) {
                            if (triggeritString.contains("Ei valittuja")) {
                                triggeritString = "";
                            }
                            if (!triggeritString.contains(triggeriVaihtoehdot.get(n) + "; ")) {
                                triggeritString += triggeriVaihtoehdot.get(n) + "; ";
                            }
                            suljeTriggerinValintaIkkuna();
                            break;
                        }
                    }
                    
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private static void scroll(int scrollY) {
            if (scrollY > 0) {
                if (scroll > 0) scroll--;
            }
            else if (scrollY < 0) {
                if (scroll < maxScroll) scroll++;
            }
        }

        private static void alustaGrafiikat() {
            if (eiTriggereitäTeksti == null) {
                eiTriggereitäTeksti = new Teksti("Ei triggeriä", Väri.white, 800, 224);
                eiTriggereitäLabel.päivitäSisältö(eiTriggereitäTeksti);
            }
        }

        private static void renderöi(Shader shader, Ikkuna window) {
            try {
                alustaGrafiikat();
                pohja.renderöi(shader, window);
                int indeksi = 0;
                if (triggeriVaihtoehdot.size() > 0) {
                    for (Nappi n : triggeriVaihtoehdot.keySet()) {
                        if (!(indeksi/sarakkeet < scroll) && !((indeksi/sarakkeet) > (rivit + scroll))) {
                            float offsetX = (indeksi % sarakkeet) * (1/3f) - (1/3f);
                            float offsetY = scroll * 0.2f - (indeksi/sarakkeet) * 0.2f + 0.2f;
                            n.muutaOffsetX(offsetX);
                            n.muutaOffsetY(offsetY);
                            n.renderöi(shader, window);
                        }
                        indeksi++;
                    }
                    nuoliYlösNappi.renderöi(shader, window);
                    nuoliAlasNappi.renderöi(shader, window);
                }
                else {
                    eiTriggereitäTeksti.päivitäTeksti("Kentältä ei löytynyt yhtäkään triggeriä.\n\nKokeile lisätä kentälle nappeja tai painelaattoja.", 2);
                    eiTriggereitäLabel.päivitäSisältö(eiTriggereitäTeksti);
                    eiTriggereitäLabel.renderöi(shader, window);
                }
                peruutaNappi.renderöi(shader, window);
                renderöiTooltipit(shader, window);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

        private static void renderöiTooltipit(Shader shader, Ikkuna window) {
            for (Nappi n : triggeriVaihtoehdot.keySet()) {
                n.renderöiTooltip(shader, window);
            }
        }
    }
}
