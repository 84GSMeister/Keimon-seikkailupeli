package keimo.seikkailupeli.ruudut.editori.dialogieditori;

import java.util.HashMap;

import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.Teksti;
import keimo.keimoengine.grafiikat.guikomponentit.LabelKomponentti;
import keimo.keimoengine.grafiikat.guikomponentit.Nappi;
import keimo.keimoengine.grafiikat.guikomponentit.ObjektiListaNappi;
import keimo.keimoengine.grafiikat.guikomponentit.TooltipTeksti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.DialogiIkkunat;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.ruudut.editori.dialogieditori.DialogiEditoriRuutu.Tilat;

public class DialogiValinnanMuokkaus {

    private static Renderöitävä pohjaTekstuuri = Assets.annaTekstuuri("editori_lisäikkuna_pohja");
    private static LabelKomponentti pohja = new LabelKomponentti(0.9f, 0.75f, 0, -0.15f, pohjaTekstuuri);
    private static Teksti otsikkoTeksti;
    private static Nappi otsikko = new Nappi(0.45f, 0.1f, 0, 0.4f, otsikkoTeksti, new TooltipTeksti("Valinnan otsikko"));
    private static Teksti dialogiEnsimmäinenRiviTeksti;
    private static Teksti lisäysTeksti;
    private static Nappi lisäysNappi = new Nappi(0.25f, 0.05f, 0, 0.4f, lisäysTeksti);

    private static Renderöitävä okTekstuuri = Assets.annaTekstuuri("editori_nappi_ok");
    private static Nappi okNappi = new Nappi(0.15f, 0.05f, 0f, -0.8f, okTekstuuri);

    private static int scroll;
    private static boolean päivitäValintaValikko = true;
    protected static HashMap<Integer, ObjektiListaNappi> dialogiVaihtoehtoValikko = new HashMap<>();
    private static Renderöitävä osoitinTekstuuri = Assets.annaTekstuuri("menu_osoitin");
    private static LabelKomponentti[] osoitinKuvakkeet;
    
    protected static void avaaDialogiValinnanMuokkaus() {
        DialogiEditoriRuutu.dialogiEditorinTila = Tilat.VALINNAN_MUOKKAUS;
        päivitäValintaValikko = true;
    }

    protected static void suljeDialogiValinnanMuokkaus() {
        DialogiEditoriRuutu.dialogiEditorinTila = Tilat.PÄTKÄN_VALINTA;
        DialogiPätkänMuokkaus.päivitäDialogiTekstit = true;
    }

    protected static void tarkistaHover(int hiiriX, int hiiriY) {
        otsikko.hiiriSisällä(hiiriX, hiiriY);
        okNappi.hiiriSisällä(hiiriX, hiiriY);
        for (Nappi n : dialogiVaihtoehtoValikko.values()) {
            n.hiiriSisällä(hiiriX, hiiriY);
        }
        lisäysNappi.hiiriSisällä(hiiriX, hiiriY);
    }

    protected static void tarkistaNapit(int hiiriX, int hiiriY) {
        if (okNappi.hiiriSisällä(hiiriX, hiiriY)) {
            suljeDialogiValinnanMuokkaus();
        }
        for (int i = 0; i < dialogiVaihtoehtoValikko.size(); i++) {
            Nappi n = dialogiVaihtoehtoValikko.get(i);
            if (n.hiiriSisällä(hiiriX, hiiriY)) {
                String tiedot = DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanVaihtoehdot()[i];
                String tiedotKohde = DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanVaihtoehtojenKohdeDialogit()[i];
                String tiedotTriggeri = DialogiPätkänMuokkaus.muokattavaVdp.annaTriggerit()[i];
                String viesti = "Vaihtoehdon muokkaus tulossa.\n\nVaihtoehto: " + tiedot + "\nTriggeri: " + tiedotTriggeri + "\nKohdedialogi: " + tiedotKohde;
                DialogiIkkunat.viestiIkkuna("Ominaisuus tulossa", viesti, "ok", "info", false);
            }
        }
        if (lisäysNappi.hiiriSisällä(hiiriX, hiiriY)) {
            DialogiIkkunat.viestiIkkuna("Ominaisuus tulossa", "Vaihtoehtojen lisääminen tulossa.", "ok", "info", false);
        }
    }

    private static void luoDialogiValintaValikko() {
        dialogiVaihtoehtoValikko.clear();
        int vaihtoehdot = DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanVaihtoehdot().length;
        osoitinKuvakkeet = new LabelKomponentti[vaihtoehdot];
        if (DialogiPätkänMuokkaus.muokattavaVdp.onkoValinta()) {
            for (int i = 0; i < vaihtoehdot; i++) {
                Teksti teksti = new Teksti(i + ": " + DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanVaihtoehdot()[i], Väri.white, 2000, 48);
                dialogiVaihtoehtoValikko.put(i, new ObjektiListaNappi(i, DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanNimi(), 0.75f, 0.05f, 0.05f, 0.1f*(i+1), teksti));
                osoitinKuvakkeet[i] = new LabelKomponentti(0.05f, 0.05f, -0.75f, 0.1f*(i+1), osoitinTekstuuri);
            }
        }
    }

    private static void alustaGrafiikat() {
        if (otsikkoTeksti == null) {
            otsikkoTeksti = new Teksti("Otsikko", Väri.white, 400, 48);
            otsikko.päivitäSisältö(otsikkoTeksti);
            dialogiEnsimmäinenRiviTeksti = new Teksti("vaihtoehto 1", Väri.white, 1000, 48);
            lisäysTeksti = new Teksti("Lisää", Väri.white, 400, 48);
            lisäysNappi.päivitäSisältö(lisäysTeksti);
        }
        if (päivitäValintaValikko) {
            luoDialogiValintaValikko();
            päivitäValintaValikko = false;
        }
    }

    protected static void renderöi(Shader shader, Ikkuna window) {
        try {
            alustaGrafiikat();
            pohja.renderöi(shader, window);
            if (DialogiPätkänMuokkaus.muokattavaVdp.onkoValinta()) {
                otsikkoTeksti.päivitäTeksti(DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanOtsikko(), 1, 5);
            }

            for (int i = 0; i < osoitinKuvakkeet.length; i++) {
                LabelKomponentti l = osoitinKuvakkeet[i];
                l.muutaOffsetY(0.275f -0.075f*(i-scroll));
                l.renderöi(shader, window);
            }
            for (int i = 0; i < dialogiVaihtoehtoValikko.size(); i++) {
                if (i < DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanVaihtoehdot().length) {
                    Nappi nappi = dialogiVaihtoehtoValikko.get(i);
                    String vaihtoehto = DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanVaihtoehdot()[i];
                    String triggeri = (DialogiPätkänMuokkaus.muokattavaVdp.annaTriggerit()[i] != "") ? DialogiPätkänMuokkaus.muokattavaVdp.annaTriggerit()[i] : "Triggeri";
                    String kohde = (DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanVaihtoehtojenKohdeDialogit()[i] != "") ? DialogiPätkänMuokkaus.muokattavaVdp.annaValinnanVaihtoehtojenKohdeDialogit()[i] : "Kohde";
                    dialogiEnsimmäinenRiviTeksti.päivitäTeksti(i + ". " + vaihtoehto + " -> [" + triggeri + "] -> " + kohde, 1, 5);
                    nappi.päivitäSisältö(dialogiEnsimmäinenRiviTeksti);
                    nappi.muutaOffsetY(0.275f -0.075f*(i-scroll));
                    nappi.renderöiTekstuuriKääntö(shader, window, 0, false, false);
                }
            }
            lisäysTeksti.päivitäTeksti("Lisää vaihtoehto", 1, 5);
            lisäysNappi.muutaOffsetY(0.275f -0.075f*(dialogiVaihtoehtoValikko.size() +1 -scroll));
            lisäysNappi.renderöi(shader, window);

            otsikko.renderöi(shader, window);

            okNappi.renderöi(shader, window);

            otsikko.renderöiTooltip(shader, window);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
