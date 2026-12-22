package keimo.seikkailupeli.ruudut.editori.tarinaeditori;

import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.Teksti;
import keimo.keimoengine.grafiikat.guikomponentit.Nappi;
import keimo.keimoengine.grafiikat.guikomponentit.TooltipTeksti;
import keimo.keimoengine.grafiikat.guikomponentit.LabelKomponentti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.DialogiIkkunat;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.tarina.TarinaPätkä;
import keimo.seikkailupeli.ruudut.editori.tarinaeditori.TarinaEditoriIkkuna.Tilat;

public class TarinanSivunMuokkaus {
    private static Renderöitävä pohjaTekstuuri = Assets.annaTekstuuri("editori_lisäikkuna_pohja");
    private static LabelKomponentti pohja = new LabelKomponentti(0.9f, 0.75f, 0, -0.15f, pohjaTekstuuri);
    private static Renderöitävä tarinanKuvaTekstuuri;
    private static Nappi tarinanKuvaLabel = new Nappi(0.4f, 0.25f, 0f, 0.275f, tarinanKuvaTekstuuri, new TooltipTeksti("Valitse kuva"));
    private static Teksti tarinanTeksti;
    private static Nappi tarinanTekstiLabel = new Nappi(0.6f, 0.25f, 0f, -0.3f, tarinanTeksti , new TooltipTeksti("Muokkaa tekstiä"));
    
    private static Renderöitävä okTekstuuri = Assets.annaTekstuuri("editori_nappi_ok");
    private static Renderöitävä nuoliTekstuuri = Assets.annaTekstuuri("editori_nappi_nuoli");
    private static Renderöitävä uusiSivuTekstuuri = Assets.annaTekstuuri("editori_dialogi_uusi");
    private static Renderöitävä poistaSivuTekstuuri = Assets.annaTekstuuri("editori_dialogi_poista");
    private static Teksti sivunumeroTeksti;
    private static Renderöitävä poistaTarinaTekstuuri = Assets.annaTekstuuri("editori_tarina_poista");
    private static Nappi okNappi = new Nappi(0.15f, 0.05f, 0, -0.8f, okTekstuuri);
    private static Nappi nuoliVasemmalleNappi = new Nappi(0.08f, 0.1f, 0.4f, -0.7f, nuoliTekstuuri, new TooltipTeksti("Edellinen sivu"));
    private static Nappi nuoliOikealleNappi = new Nappi(0.08f, -0.1f, 0.8f, -0.7f, nuoliTekstuuri , new TooltipTeksti("Seuraava sivu"));
    private static Nappi uusiSivuNappi = new Nappi(0.08f, 0.1f, -0.725f, -0.7f, uusiSivuTekstuuri, new TooltipTeksti("Lisää sivu"));
    private static Nappi poistaSivuNappi = new Nappi(0.08f, 0.1f, -0.525f, -0.7f, poistaSivuTekstuuri, new TooltipTeksti("Poista sivu"));
    private static LabelKomponentti sivunumeroLabel = new LabelKomponentti(0.08f, 0.1f, 0.6f, -0.7f, sivunumeroTeksti);
    private static Nappi poistaTarinaNappi = new Nappi(0.08f, 0.1f, 0.625f, 0.475f, poistaTarinaTekstuuri, new TooltipTeksti("Poista tarinapätkä"));

    protected static TarinaPätkä muokattavaTarinaPätkä;
    protected static int muokattavaIndeksi = 0;

    public static void avaaTarinaPätkänMuokkaus(int tarinaPätkänId) {
        TarinaEditoriIkkuna.tarinaEditorinTila = Tilat.PÄTKÄN_VALINTA;
        muokattavaTarinaPätkä = TarinaEditoriIkkuna.editorinTarinaKartta.get(tarinaPätkänId);
        muokattavaIndeksi = 0;
    }

    public static void suljeTarinaPätkänMuokkaus() {
        TarinaEditoriIkkuna.tarinaEditorinTila = Tilat.VAKIO;
        muokattavaTarinaPätkä = null;
    }

    public static void tarkistaHover(int hiiriX, int hiiriY) {
        okNappi.hiiriSisällä(hiiriX, hiiriY);
        nuoliVasemmalleNappi.hiiriSisällä(hiiriX, hiiriY);
        nuoliOikealleNappi.hiiriSisällä(hiiriX, hiiriY);
        uusiSivuNappi.hiiriSisällä(hiiriX, hiiriY);
        poistaSivuNappi.hiiriSisällä(hiiriX, hiiriY);
        tarinanTekstiLabel.hiiriSisällä(hiiriX, hiiriY);
        tarinanKuvaLabel.hiiriSisällä(hiiriX, hiiriY);
        poistaTarinaNappi.hiiriSisällä(hiiriX, hiiriY);
    }

    public static void tarkistaNapit(int hiiriX, int hiiriY) {
        if (okNappi.hiiriSisällä(hiiriX, hiiriY)) {
            suljeTarinaPätkänMuokkaus();
        }
        else if (nuoliVasemmalleNappi.hiiriSisällä(hiiriX, hiiriY)) {
            if (muokattavaIndeksi > 0) {
                muokattavaIndeksi--;
            }
        }
        else if (nuoliOikealleNappi.hiiriSisällä(hiiriX, hiiriY)) {
            if (muokattavaIndeksi < muokattavaTarinaPätkä.annaPituus()-1) {
                muokattavaIndeksi++;
            }
        }
        else if (uusiSivuNappi.hiiriSisällä(hiiriX, hiiriY)) {
            muokattavaTarinaPätkä.lisääSivu();
            muokattavaIndeksi = muokattavaTarinaPätkä.annaPituus()-1;
        }
        else if (poistaSivuNappi.hiiriSisällä(hiiriX, hiiriY)) {
            if (DialogiIkkunat.viestiIkkuna("Poista sivu", "Haluatko poistaa sivun " + muokattavaIndeksi + "?", "yesno", "question", false)) {
                if (muokattavaTarinaPätkä.annaPituus() > 1) {
                    muokattavaTarinaPätkä.poistaSivu(muokattavaIndeksi);
                    if (muokattavaIndeksi > 0) muokattavaIndeksi--;
                }
                else {
                    boolean poista = DialogiIkkunat.viestiIkkuna("Poista sivu", "Tarinassa on oltava vähintään 1 sivu. Haluatko poistaa koko tarinapätkän?", "yesno", "question", false);
                    if (poista) {
                        TarinaEditoriIkkuna.editorinTarinaKartta.remove(muokattavaTarinaPätkä.annaId());
                        suljeTarinaPätkänMuokkaus();
                        TarinaEditoriIkkuna.korjaaDialogiIndeksit();
                        TarinaEditoriIkkuna.päivitäValikko = true;
                    }
                }
            }
        }
        else if (poistaTarinaNappi.hiiriSisällä(hiiriX, hiiriY)) {
            int poistettava = muokattavaTarinaPätkä.annaId();
            boolean poista = DialogiIkkunat.viestiIkkuna("Poista tarinapätkä", "Haluatko poistaa tarinapätkän " + muokattavaTarinaPätkä.annaNimi() + "?", "yesno", "question", false);
            if (poista) {
                TarinaEditoriIkkuna.editorinTarinaKartta.remove(poistettava);
                suljeTarinaPätkänMuokkaus();
                TarinaEditoriIkkuna.korjaaDialogiIndeksit();
                TarinaEditoriIkkuna.päivitäValikko = true;
            }
        }
        else if (tarinanTekstiLabel.hiiriSisällä(hiiriX, hiiriY)) {
            TekstinMuokkausIkkuna.avaaTekstinMuokkausIkkuna(tarinanTeksti.annaTeksti());
        }
        else if (tarinanKuvaLabel.hiiriSisällä(hiiriX, hiiriY)) {
            KuvanValintaIkkuna.avaaKuvanValintaIkkuna();
        }
    }

    private static void alustaGrafiikat() {
        if (tarinanTeksti == null) {
            tarinanTeksti = new Teksti("tarinan teksti", Väri.white, 1800, 500);
            tarinanTekstiLabel.päivitäSisältö(tarinanTeksti);
            sivunumeroTeksti = new Teksti("0/0", Väri.white, 400, 48);
            sivunumeroLabel.päivitäSisältö(sivunumeroTeksti);
        }
    }

    public static void renderöi(Shader shader, Ikkuna window) {
        try {
            alustaGrafiikat();
            pohja.renderöi(shader, window);
            if (muokattavaTarinaPätkä != null) {
                if (muokattavaTarinaPätkä.annaTekstit().length >= muokattavaIndeksi) {
                    tarinanTeksti.päivitäTeksti(muokattavaTarinaPätkä.annaTekstit()[muokattavaIndeksi], 2);
                    tarinanTekstiLabel.päivitäSisältö(tarinanTeksti);
                }
                if (muokattavaTarinaPätkä.annaKuvatiedostot().length >= muokattavaIndeksi) {
                    tarinanKuvaLabel.päivitäSisältö(Assets.annaTarinaTekstuuri(muokattavaTarinaPätkä.annaKuvatiedostot()[muokattavaIndeksi]));
                }
            }
            tarinanTekstiLabel.renderöi(shader, window);
            tarinanKuvaLabel.renderöi(shader, window);

            if (muokattavaIndeksi > 0) nuoliVasemmalleNappi.renderöiTekstuuriKääntö(shader, window, 270, false, false);
            if (muokattavaIndeksi < muokattavaTarinaPätkä.annaPituus()-1) {
                nuoliOikealleNappi.renderöiTekstuuriKääntö(shader, window, 90, false, false);
            }
            uusiSivuNappi.renderöi(shader, window);
            poistaSivuNappi.renderöi(shader, window);
            sivunumeroTeksti.päivitäTeksti((muokattavaIndeksi+1) + "/" + muokattavaTarinaPätkä.annaPituus(), 1, 2);
            sivunumeroLabel.renderöi(shader, window);
            poistaTarinaNappi.renderöi(shader, window);
            okNappi.renderöi(shader, window);

            tarinanKuvaLabel.renderöiTooltip(shader, window);
            tarinanTekstiLabel.renderöiTooltip(shader, window);
            nuoliVasemmalleNappi.renderöiTooltip(shader, window);
            nuoliOikealleNappi.renderöiTooltip(shader, window);
            uusiSivuNappi.renderöiTooltip(shader, window);
            poistaSivuNappi.renderöiTooltip(shader, window);
            poistaTarinaNappi.renderöiTooltip(shader, window);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
