package keimo.seikkailupeli.toiminnot;

import keimo.TarkistettavatArvot;
import keimo.TarkistettavatArvot.PelinLopetukset;
import keimo.keimoengine.fontit.KeimoFontit;
import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.*;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.Peli.SyötteenTila;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.TavoiteLista;
import keimo.seikkailupeli.assets.dialogi.VuoropuheDialogiPätkä;
import keimo.seikkailupeli.gui.toimintoIkkunat.DialogiValintaIkkuna;
import keimo.seikkailupeli.objektit.Pelaaja;
import keimo.seikkailupeli.objektit.kenttäkohteet.esine.Juomalasi;
import keimo.seikkailupeli.objektit.kenttäkohteet.kenttäNPC.Juhani;
import keimo.seikkailupeli.äänet.Äänet;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class Dialogit {

    public static Renderöitävä dialogiKuvake = Assets.annaDialogiTekstuuri("vakio");
    //public static Teksti dialogiTeksti;
    //public static TekstiAWT2 dialogiTeksti;
    public static Teksti dialogiNimi;
    public static Renderöitävä vakiokuva = Assets.annaDialogiTekstuuri("vakio");
    

    public static void luoTekstuurit() {
        //dialogiTeksti = new Teksti("teksti", Väri.black, 500, 80, KeimoFontit.fontti_keimo_12, false);
        //dialogiTeksti = new TekstiAWT2();
        dialogiNimi = new Teksti("nimi", 1500, 48);
    }

    /**
     * Avaa ruudun alareunassa näkyvä dialogilaatikko. Kaikki pelin varsinainen tekstisisältö näytetään tässä.
     * @param tekstuuri Puhuvan NPC:n / objektin kuva
     * @param teksti dialogiteksti
     * @param nimi puhujan nimi / otsikko
     */
    public static void avaaDialogi(Renderöitävä tekstuuri, String teksti, String nimi) {
        Peli.syötteenTila = SyötteenTila.DIALOGI;
        Peli.dialoginAvausViive = 5;
        dialogiTekstiString = teksti;
        tekstiäJäljellä = teksti.length();
        dialogiKuvake = tekstuuri;
        dialogiNimiString = nimi;
    }

    /**
     * Avaa ruudun alareunassa näkyvä dialogilaatikko. Kaikki pelin varsinainen tekstisisältö näytetään tässä.
     * Jos tekstuuria ei ole saatavilla, käyetään vakiona pelaaja_og-kuvaketta.
     * @param teksti dialogiteksti
     * @param nimi puhujan nimi / otsikko
     */
    public static void avaaDialogi(String teksti, String nimi) {
        avaaDialogi(vakiokuva, teksti, nimi);
    }

    public static int tekstiäJäljellä;
    public static boolean tekstiAuki = false;
    private static String dialogiNimiString = "";
    private static String dialogiTekstiString = "";
    static String kelattuTeksti = "";
    public static int dialogiaJäljellä = 0;
    public static boolean useitaRuutuja = false;
    public static boolean äläSuljeNuolilla = false;
    public static String valintaTulossa = null;
    public static String tulostettavaTeksti;

    public static void avaaPitkäDialogiRuutu(String vuoropuheRuudunTunniste) {
        if (PitkätDialogit.luoYksityiskohtainenVuoropuheRuutu(vuoropuheRuudunTunniste)) {
            avaaDialogi(Assets.annaDialogiTekstuuri(PitkätDialogit.dialogiKuvienTiedostoNimet[0]), PitkätDialogit.dialogiTekstit[0], PitkätDialogit.dialogiPuhujat[0]);
        }
    }

    /**
     * Kelatessa pelaaja voi aina ensimmäisellä painalluksella scrollata dialogin loppuun, jos scrollaus on kesken.
     * Jos scrollaus on valmis, painalluksella siirrytään seuraavaan ruutuun / suljetaan dialogi.
     */

    public static void kelaaDialogi() {
        if (tekstiäJäljellä <= 1) {
            edistäDialogia();
            Äänet.toistaSFX("Valinta");
        }
        else {
            tekstiäJäljellä = 1;
        }
    }

    /**
     * Tällä ohjataan dialogiruudun etenemistä.
     * Jos dialogiruutuja on useita, siirry seuraavaan ruutuun.
     * Jos dialogi on määritetty siirtymään valintaikkunaan ja viimeinen ruutu on auki, avaa valintaikkuna.
     * Jos dialogia on vain 1 ruutu tai viimeinen ruutu on auki eikä valintaa ole asetettu, sulje dialogi.
     */

    private static void edistäDialogia() {
        if (dialogiaJäljellä > 1) {
            PitkätDialogit.siirrySeuraavaanDialogiRuutuun(PitkätDialogit.dialoginPituus - dialogiaJäljellä + 1);
        }
        else if (valintaTulossa != null) {
            VuoropuheDialogiPätkä vdp = Peli.peliTiedosto.etsiDialogi(valintaTulossa);
            if (vdp != null) {
                if (vdp.onkoValinta()) {
                    DialogiValintaIkkuna.avaaToimintoIkkuna(valintaTulossa);
                    valintaTulossa = null;
                }
                else {
                    suljeDialogi();
                }
            }
            else {
                suljeDialogi();
            }
        }
        else {
            suljeDialogi();
        }
    }

    private static void suljeDialogi() {
        Peli.pauseDialogi = false;
        Peli.syötteenTila = SyötteenTila.PELI;
        tekstiAuki = false;
        useitaRuutuja = false;
        Peli.dialoginAvausViive = 5;
        dialogiNimiString = "";
        dialogiTekstiString = "";
        tulostettavaTeksti = "";
    }

    /**
     * Lisää dialogilaatikkoon tulostettavaan tekstipätkään 1 merkki kerrallaan.
     */

    public static void scrollaaDialogiTeksti() {
        if (Peli.syötteenTila == SyötteenTila.DIALOGI) {
            if (tekstiäJäljellä > 0) {
                tulostettavaTeksti = dialogiTekstiString.substring(0, dialogiTekstiString.length()-tekstiäJäljellä +1);
                tekstiäJäljellä--;
                Äänet.toistaSFX(haeDialogiÄäni(dialogiNimiString));
            }
        }
    }

    public static void renderöiDialogiTeksti() {
        dialogiNimi.päivitäTeksti(dialogiNimiString);
        //dialogiTeksti.päivitäTeksti(tulostettavaTeksti, 3);
        //dialogiTeksti.renderöiTeksti(tulostettavaTeksti, 30, null, null);
    }

    /**
     * Tulostetaan dialogilaatikkoon hieman kuvaavampi selitys sille, että jotain tavoitetta ei ole suoritettu.
     * @param tavoite puuttuvan tavoitteen nimi
     */

    public static void haeTavoiteVinkkiTeksti(String tavoite) {
        String tavoiteVinkki = "";
        switch (tavoite) {
            case "Sytytä nuotio" -> {
                switch (TavoiteLista.nykyinenTavoite) {
                    case "Löydä takaisin kotiin" -> {
                        tavoiteVinkki = "Koti ei ole tässä suunnassa.";
                    }
                    default -> {
                        tavoiteVinkki = "Nuotiopaikka ei ole tässä suunnassa.";
                    }
                }
            }
            case "Hae Pasi nuotiolle" -> {
                tavoiteVinkki = "Pitäisiköhän käväistä Pasin luona? (Pasi asuu Yo-kylässä.)";
            }
            case "Etsi Keimo-baari" -> {
                tavoiteVinkki = "Pitäisiköhän kuitenkin suunnata Keimo-baaria kohti ensin?";
            }
            case "Etsi Pasi" -> {
                tavoiteVinkki = "Pitäisiköhän etsiä Pasi ensin? Se on kuitenkin jossain päin Keimo-baaria.";
            }
            case "Avaa takahuone" -> {
                tavoiteVinkki = "Tästä ei pääse. Kuulemma joku metsän asukas osaisi ehkä neuvoa reitin metsän siimekseen...";
            }
            case "Etsi pesäpallomaila" -> {
                tavoiteVinkki = "Ota varmuuden vuoksi ase mukaan";
            }
            case "Löydä salahuone" -> {
                tavoiteVinkki = "Tänne ei vielä pääse. Ehkä jokin aktiviteetti pitää suorittaa ensin?";
            }
            default -> {
                tavoiteVinkki = "Huoneeseen warppaaminen vaatii tavoitteen " + tavoite;
            }
        }
        Dialogit.avaaDialogi(tavoiteVinkki, "Huone lukittu");
    }

    private static String haeDialogiÄäni(String puhuja) {
        switch (puhuja) {
            case "Keimo": return "dialogi1";
            case "Pasi": return "dialogi_pasi";
            case "Juhani": return "dialogi_juhani";
            case "Jumal Velho", "Velho": return "dialogi_velho";
            case "Jumal Yoda", "Yoda", "Goblin", "Goblini": return "dialogi_yoda";
            case "Kauppias", "ASS-Market kassa", "Keimo-baarin tarjoilija": return "dialogi_kauppias";
            case "Kuuhahmo1", "Kuuhahmo2", "Kuuhahmo3", "Kuu-baarin tarjoilija": return "dialogi2";
            case null, default: return "dialogi3";
        }
    }

    public class PitkätDialogit {

        protected static DecimalFormat df = new DecimalFormat("##.##");
        public static int dialoginPituus = 0;
        public static String[] dialogiKuvienTiedostoNimet;
        public static String[] dialogiTekstit;
        public static String[] dialogiPuhujat;
        public static String vuoropuheTunniste;
        public static boolean valinta = false;
        public static int vaihtoehtojenMäärä = 0;
        public static String valinnanNimi;
        public static String valinnanOtsikko;
        public static String[] valinnanVaihtoehdot;
        public static String[] valinnanVaihtoehtojenKohdeDialogit;
        public static String[] vaihtoehtojenTriggerit;

        public static void siirrySeuraavaanDialogiRuutuun(int ruudunNro) {
            if (ruudunNro >= 0) {
                if (dialogiKuvienTiedostoNimet.length > ruudunNro && dialogiTekstit.length > ruudunNro && dialogiPuhujat.length > ruudunNro) {
                    avaaDialogi(Assets.annaDialogiTekstuuri(dialogiKuvienTiedostoNimet[ruudunNro]), dialogiTekstit[ruudunNro], dialogiPuhujat[ruudunNro]);
                    dialogiaJäljellä--;
                }
            }
        }

        public static boolean luoYksityiskohtainenVuoropuheRuutu(String vuoropuheRuudunTunniste) {
            if (vuoropuheRuudunTunniste != null) {
                useitaRuutuja = true;
                vuoropuheTunniste = vuoropuheRuudunTunniste;
                if (Peli.peliTiedosto.etsiDialogi(vuoropuheRuudunTunniste) != null) {
                    // Hae dialogia dialogikartasta (kst-tiedostossa)
                    VuoropuheDialogiPätkä dp = Peli.peliTiedosto.etsiDialogi(vuoropuheRuudunTunniste);
                    if (dp != null) {
                        dialogiaJäljellä = dp.annaPituus();
                        dialoginPituus = dp.annaPituus();
                        dialogiKuvienTiedostoNimet = new String[dp.annaPituus()];
                        dialogiTekstit = new String[dp.annaPituus()];
                        dialogiPuhujat = new String[dp.annaPituus()];
                        for (int i = 0; i < dp.annaPituus(); i++) {
                            dialogiKuvienTiedostoNimet[i] = dp.annaKuvienTiedostoNimet()[i];
                            dialogiTekstit[i] = dp.annaTekstit()[i];
                            dialogiPuhujat[i] = dp.annaPuhujat()[i];
                        }
                        if (dp.onkoValinta()) {
                            valintaTulossa = dp.annaTunniste();
                        }
                    }
                    return true;
                }
                else {
                    // Hardkoodatut dialogit. Nääkin olis tavoitteena saada kst-tiedostoon.
                    switch (vuoropuheRuudunTunniste) {
                        case "kauppa_normaali":
                            dialoginPituus = 4;
                            dialogiaJäljellä = dialoginPituus;
                            dialogiKuvienTiedostoNimet = new String[dialoginPituus];
                            dialogiTekstit = new String[dialoginPituus];
                            dialogiPuhujat = new String[dialoginPituus];

                            dialogiKuvienTiedostoNimet[0] = "dialogi_kauppias";
                            dialogiKuvienTiedostoNimet[1] = "dialogi_kauppias";
                            dialogiKuvienTiedostoNimet[2] = "dialogi_keimo";
                            dialogiKuvienTiedostoNimet[3] = "dialogi_kauppias";

                            dialogiTekstit[0] = "Hyvää päivää!";
                            dialogiTekstit[1] = "Se tekisi " + df.format(Pelaaja.ostostenHintaYhteensä) + " euroa.";
                            dialogiTekstit[2] = "...";
                            dialogiTekstit[3] = "Kiitos. Näkemiin.";

                            dialogiPuhujat[0] = "ASS-Market kassa";
                            dialogiPuhujat[1] = "ASS-Market kassa";
                            dialogiPuhujat[2] = "Keimo";
                            dialogiPuhujat[3] = "ASS-Market kassa";
                        return true;
                        case "kauppa_eivaraa":
                            dialoginPituus = 4;
                            dialogiaJäljellä = dialoginPituus;
                            dialogiKuvienTiedostoNimet = new String[dialoginPituus];
                            dialogiTekstit = new String[dialoginPituus];
                            dialogiPuhujat = new String[dialoginPituus];

                            dialogiKuvienTiedostoNimet[0] = "dialogi_kauppias";
                            dialogiKuvienTiedostoNimet[1] = "dialogi_kauppias";
                            dialogiKuvienTiedostoNimet[2] = "dialogi_keimo";
                            dialogiKuvienTiedostoNimet[3] = "dialogi_kauppias";

                            dialogiTekstit[0] = "Hyvää päivää!";
                            dialogiTekstit[1] = "Se tekisi " + df.format(Pelaaja.ostostenHintaYhteensä) + " euroa.";
                            dialogiTekstit[2] = "No perhana eihän mulla oo varaa näihin.";
                            dialogiTekstit[3] = "Tervetuloa takaisin kun on varaa.";

                            dialogiPuhujat[0] = "ASS-Market kassa";
                            dialogiPuhujat[1] = "ASS-Market kassa";
                            dialogiPuhujat[2] = "Keimo";
                            dialogiPuhujat[3] = "ASS-Market kassa";
                        return true;
                        case null, default:
                            Dialogit.avaaDialogi("Dialogia \"" + vuoropuheRuudunTunniste + "\" ei löytynyt dialogikartasta eikä vakiodialogivalikoimasta. Onkohan kst-tiedostoa menty käpälöimään muuten kuin pelinsisäisellä editorilla? :(", "Dialogia ei löytynyt");
                        return false;
                    }
                }
            }
            else return false;
        }
    }

    public class DialogiTriggerit {

        /**
         * Määritetään, mitä tapahtuu dialogin mukana määritetystä triggeristä. Näitä käytetään valintaikkunoiden yhteydessä.
         * Triggerit löytyy kst-tiedostosta dialogin valinta-kohdasta
         * @param triggeri triggerin nimi
         */
        public static boolean suoritaDialogiTriggeri(String triggeri) {
            boolean keskeytä = false;
            switch (triggeri) {
                case "Avaa takahuone" -> {
                    TavoiteLista.suoritaTavoite("Avaa takahuone");
                }
                case "silta_hyppää" -> {
                    TarkistettavatArvot.pelinLoppuSyy = PelinLopetukset.KUOLEMA_SILLALTA_ALAS;
                    Pelaaja.hp = 0;
                }
                case "baari_juoma1" -> {
                    ArrayList<String> ominaisuusLista = new ArrayList<>();
                    ominaisuusLista.add("juoma=OLUT");
                    Juomalasi juomalasi = new Juomalasi(0, 0, ominaisuusLista);
                    if (Pelaaja.loputonRaha) {
                        Pelaaja.annaEsine(juomalasi);
                    }
                    else if (Pelaaja.raha > juomalasi.annaHinta()) {
                        Pelaaja.raha -= juomalasi.annaHinta();
                        Pelaaja.annaEsine(juomalasi);
                    }
                    else {
                        avaaDialogi("Sinulla ei ole varaa tilata olutta.", "Ei varaa");
                        keskeytä = true;
                    }
                }
                case "baari_juoma2" -> {
                    ArrayList<String> ominaisuusLista = new ArrayList<>();
                    ominaisuusLista.add("juoma=LONKERO");
                    Juomalasi juomalasi = new Juomalasi(0, 0, ominaisuusLista);
                    if (Pelaaja.loputonRaha) {
                        Pelaaja.annaEsine(juomalasi);
                    }
                    else if (Pelaaja.raha > juomalasi.annaHinta()) {
                        Pelaaja.raha -= juomalasi.annaHinta();
                        Pelaaja.annaEsine(juomalasi);
                    }
                    else {
                        avaaDialogi("Sinulla ei ole varaa tilata lonkeroa.", "Ei varaa");
                        keskeytä = true;
                    }
                }
                case "baari_juoma3" -> {
                    ArrayList<String> ominaisuusLista = new ArrayList<>();
                    ominaisuusLista.add("juoma=SIIDERI");
                    Juomalasi juomalasi = new Juomalasi(0, 0, ominaisuusLista);
                    if (Pelaaja.loputonRaha) {
                        Pelaaja.annaEsine(juomalasi);
                    }
                    else if (Pelaaja.raha > juomalasi.annaHinta()) {
                        Pelaaja.raha -= juomalasi.annaHinta();
                        Pelaaja.annaEsine(juomalasi);
                    }
                    else {
                        avaaDialogi("Sinulla ei ole varaa tilata siideriä.", "Ei varaa");
                        keskeytä = true;
                    }
                }
                case "juhani_huumeostettu" -> {
                    Juhani.annaHuume();
                }
            }
            return keskeytä;
        }
    }
}
