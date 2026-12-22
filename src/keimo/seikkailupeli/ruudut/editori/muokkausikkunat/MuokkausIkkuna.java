package keimo.seikkailupeli.ruudut.editori.muokkausikkunat;

import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.Teksti;
import keimo.keimoengine.grafiikat.guikomponentit.Nappi;
import keimo.keimoengine.grafiikat.guikomponentit.LabelKomponentti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.objektit.PeliObjekti;
import keimo.seikkailupeli.objektit.kenttäkohteet.avattavaEste.AvattavaEste;
import keimo.seikkailupeli.ruudut.editori.EditoriRuutu;

public class MuokkausIkkuna {

    private static Renderöitävä pohjaTekstuuri = Assets.annaTekstuuri("editori_popup_pohja");
    private static LabelKomponentti pohja = new LabelKomponentti(0.5f, 0.5f, 0, 0, pohjaTekstuuri);

    private static Teksti otsikkoTeksti;
    private static Teksti tiedotTeksti;
    private static LabelKomponentti otsikko = new LabelKomponentti(0.4f, 0.1f, 0, 0.4f, otsikkoTeksti);
    private static LabelKomponentti tiedot = new LabelKomponentti(0.4f, 0.4f, 0, -0.2f, tiedotTeksti);

    private static Nappi okNappi = new Nappi(0.166f, 0.05f, 0, -0.4f, Assets.annaTekstuuri("editori_nappi_ok"));
    private static PeliObjekti muokattavaObjekti;

    public static enum MuokkausIkkunanTyypit {
        VAKIO,
        PORTTI_MUOKKAUS;
    }
    public static MuokkausIkkunanTyypit muokkausIkkuna = MuokkausIkkunanTyypit.VAKIO;

    public static void avaaMuokkausIkkuna(PeliObjekti obj) {
        if (obj != null) {
            muokattavaObjekti = obj;
            EditoriRuutu.avaaMuokkausIkkuna(true);
            if (obj instanceof AvattavaEste) {
                muokkausIkkuna = MuokkausIkkunanTyypit.PORTTI_MUOKKAUS;
                PorttiMuokkausIkkuna.luoIkkunanTiedot((AvattavaEste)obj);
            }
            else {
                muokkausIkkuna = MuokkausIkkunanTyypit.VAKIO;
            }
        }
        else {
            EditoriRuutu.avaaMuokkausIkkuna(false);
        }
    }

    public static void tarkistaHover(int hiiriX, int hiiriY) {
        switch (muokkausIkkuna) {
            case PORTTI_MUOKKAUS -> {
                PorttiMuokkausIkkuna.tarkistaHover(hiiriX, hiiriY);
            }
            case null, default -> {
                okNappi.hiiriSisällä(hiiriX, hiiriY);
            }
        }
    }

    public static void tarkistaNapit(int hiiriX, int hiiriY) {
        switch (muokkausIkkuna) {
            case PORTTI_MUOKKAUS -> {
                PorttiMuokkausIkkuna.tarkistaNapit(hiiriX, hiiriY);
            }
            case null, default -> {
                if (okNappi.hiiriSisällä(hiiriX, hiiriY)) {
                    EditoriRuutu.avaaMuokkausIkkuna(false);
                    EditoriRuutu.estäVahinkoPainallukset = true;
                }
            }
        }
    }

    private static void alustaGrafiikat() {
        if (otsikkoTeksti == null) {
            otsikkoTeksti = new Teksti("Muokkaa objektia", Väri.white, 300, 48);
            tiedotTeksti = new Teksti("Tulossa myöhemmin", Väri.gray, 800, 200);
            otsikko.päivitäSisältö(otsikkoTeksti);
            tiedot.päivitäSisältö(tiedotTeksti);
        }
    }

    public static void renderöi(Shader shader, Ikkuna window) {
        switch (muokkausIkkuna) {
            case PORTTI_MUOKKAUS -> {
                PorttiMuokkausIkkuna.renderöi(shader, window);
            }
            case null, default -> {
                alustaGrafiikat();
                if (muokattavaObjekti == null) otsikkoTeksti.päivitäTeksti("Muokkaa", 1, 10);
                else otsikkoTeksti.päivitäTeksti("Muokkaa " + muokattavaObjekti.annaNimiSijamuodossa("partitiivi"), 1, 10);
                tiedotTeksti.päivitäTeksti("Tulossa myöhemmin");
                pohja.renderöi(shader, window);
                otsikko.renderöi(shader, window);
                tiedot.renderöi(shader, window);
                okNappi.renderöi(shader, window);
            }
        }
    }
}
