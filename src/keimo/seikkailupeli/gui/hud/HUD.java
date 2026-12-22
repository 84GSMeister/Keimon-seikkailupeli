package keimo.seikkailupeli.gui.hud;

import keimo.keimoengine.Kello;
import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.guikomponentit.LabelKomponentti;
import keimo.keimoengine.grafiikat.guikomponentit.TekstiKomponentti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Kamera;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.PelinAsetukset;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.KuvaObjekti;
import keimo.seikkailupeli.assets.TavoiteLista;
import keimo.seikkailupeli.gui.toimintoIkkunat.PullonPalautusIkkuna;
import keimo.seikkailupeli.gui.toimintoIkkunat.ÄmpäriJonoIkkuna;
import keimo.seikkailupeli.objektit.Pelaaja;
import keimo.seikkailupeli.objektit.kenttäkohteet.kerättävä.Kerättävä;
import keimo.seikkailupeli.objektit.kenttäkohteet.kerättävä.Kolikko;
import keimo.seikkailupeli.toiminnot.Dialogit;

import java.text.DecimalFormat;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public class HUD {

    private static Shader guiShader = Assets.annaShader("hud_staattinen");
    private static DecimalFormat kaksiDesimaalia = new DecimalFormat("##.##");
    public static boolean hudGrafiikatAlustettu = false;

    // Pohja
    private static Renderöitävä taustaOhjeTekstuuri = Assets.annaTekstuuri("hud_paneeli_tyhjä");
    private static Renderöitävä taustaTavaraluetteloTekstuuri = Assets.annaTekstuuri("hud_paneeli_tavaraluettelo");
    private static LabelKomponentti hudPohjaVasenYläLabel = new LabelKomponentti(1f/6f, 1f/3f, -5f/6f, 2f/3f, taustaOhjeTekstuuri);
    private static LabelKomponentti hudPohjaVasenKeskiLabel = new LabelKomponentti(1f/6f, 1f/3f, -5f/6f, 0, taustaOhjeTekstuuri);
    private static LabelKomponentti hudPohjaVasenAlaLabel = new LabelKomponentti(1f/6f, 1f/3f, -5f/6f, -2f/3f, taustaTavaraluetteloTekstuuri);
    private static LabelKomponentti hudPohjaOikeaYläLabel = new LabelKomponentti(1f/6f, 1f/3f, 5f/6f, 2f/3f, taustaOhjeTekstuuri);
    private static LabelKomponentti hudPohjaOikeaKeskiLabel = new LabelKomponentti(1f/6f, 1f/3f, 5f/6f, 0, taustaOhjeTekstuuri);
    private static LabelKomponentti hudPohjaOikeaAlaLabel = new LabelKomponentti(1f/6f, 1f/3f, 5f/6f, -2f/3f, taustaOhjeTekstuuri);

    // HP & Juomat
    private static Renderöitävä hpTekstuuri = Assets.annaTekstuuri("hud_hp");
    private static Renderöitävä juomatTekstuuri = Assets.annaTekstuuri("hud_juomat");
    private static Renderöitävä ruokaTekstuuri = Assets.annaTekstuuri("hud_ruoka");
    private static Renderöitävä pelaajaStatus0Tekstuuri = Assets.annaTekstuuri("hud_pelaaja0");
    private static Renderöitävä pelaajaStatus1Tekstuuri = Assets.annaTekstuuri("hud_pelaaja1");
    private static Renderöitävä pelaajaStatus2Tekstuuri = Assets.annaTekstuuri("hud_pelaaja2");
    private static Renderöitävä pelaajaStatus3Tekstuuri = Assets.annaTekstuuri("hud_pelaaja3");
    private static Renderöitävä pelaajaStatus4Tekstuuri = Assets.annaTekstuuri("hud_pelaaja_ylensyönti");
    private static LabelKomponentti hpKuvakeLabel = new LabelKomponentti(1f/24f, 1f/15f, -22f/24f, 5f/6f, hpTekstuuri);
    private static TekstiKomponentti hpMäärä = new TekstiKomponentti(1f/12f, 1f/15f, -19f/24f, 5f/6f);
    private static LabelKomponentti juomatKuvakeLabel = new LabelKomponentti(1f/24f, 1f/15f, -22f/24f, 4f/6f, juomatTekstuuri);
    private static TekstiKomponentti juomaMäärä = new TekstiKomponentti(1f/12f, 1f/15f, -19f/24f, 4f/6f);
    private static LabelKomponentti pelaajaKuvakeLabel = new LabelKomponentti(1f/24f, 1f/15f, -22f/24f, 3f/6f, pelaajaStatus0Tekstuuri);
    private static LabelKomponentti ruokaKuvakeLabel = new LabelKomponentti(1f/24f, 1f/15f, -22f/24f, 3f/6f, ruokaTekstuuri);
    private static TekstiKomponentti ruokaMäärä = new TekstiKomponentti(1f/12f, 1f/15f, -19f/24f, 3f/6f);

    // Statsit
    private static Renderöitävä aikaTekstuuri = Assets.annaTekstuuri("hud_aika");
    private static Renderöitävä rahaTekstuuri = Assets.annaTekstuuri("hud_rahet");
    private static Renderöitävä tölksTekstuuri = Assets.annaTekstuuri("hud_tölks");
    private static LabelKomponentti aikaKuvakeLabel = new LabelKomponentti(1f/24f, 1f/15f, -22f/24f, 1f/6f, aikaTekstuuri);
    private static TekstiKomponentti aika = new TekstiKomponentti(1f/12f, 1f/30f, -19f/24f, 1f/6f);
    private static LabelKomponentti rahetKuvakeLabel = new LabelKomponentti(1f/15f, 1f/15f, -27f/30f, 0, rahaTekstuuri);
    private static TekstiKomponentti rahet = new TekstiKomponentti(1f/15f, 1f/30f, -23f/30f, 0);
    private static LabelKomponentti tölksKuvakeLabel = new LabelKomponentti(1f/15f, 1f/15f, -27f/30f, -1f/6f, tölksTekstuuri);
    private static TekstiKomponentti tölks = new TekstiKomponentti(1f/30f, 1f/30f, -23f/30f, -1f/6f);

    // Tavaraluettelo
    private static Renderöitävä tyhjäTekstuuri = Assets.annaTekstuuri("menu_tyhjä");
    private static Renderöitävä valittuSlotTekstuuri = Assets.annaTekstuuri("hud_tavarapaikka_valittu");
    private static Renderöitävä yhdistettäväSlotTekstuuri = Assets.annaTekstuuri("hud_tavarapaikka_yhdistettävä");
    private static Renderöitävä tavarapaikka1Tekstuuri1 = Assets.annaTekstuuri("hud_tavarapaikka_1");
    private static Renderöitävä tavarapaikka1Tekstuuri2 = Assets.annaTekstuuri("hud_tavarapaikka_2");
    private static Renderöitävä tavarapaikka1Tekstuuri3 = Assets.annaTekstuuri("hud_tavarapaikka_3");
    private static Renderöitävä tavarapaikka1Tekstuuri4 = Assets.annaTekstuuri("hud_tavarapaikka_4");
    private static Renderöitävä tavarapaikka1Tekstuuri5 = Assets.annaTekstuuri("hud_tavarapaikka_5");
    private static Renderöitävä tavarapaikka1Tekstuuri6 = Assets.annaTekstuuri("hud_tavarapaikka_6");
    private static TekstiKomponentti tavaraluetteloOtsikko = new TekstiKomponentti(1f/7.5f, 1f/18f, -5f/6f, -4f/9f);
    private static TekstiKomponentti valittuEsineTeksti = new TekstiKomponentti(1f/7.5f, 1f/18f, -5f/6f, -8f/9f);
    private static LabelKomponentti tavarapaikka1Label = new LabelKomponentti(1f/24f, 1f/15f, -11f/12f, -9f/15f, tavarapaikka1Tekstuuri1);
    private static LabelKomponentti tavarapaikka2Label = new LabelKomponentti(1f/24f, 1f/15f, -5f/6f, -9f/15f, tavarapaikka1Tekstuuri2);
    private static LabelKomponentti tavarapaikka3Label = new LabelKomponentti(1f/24f, 1f/15f, -3f/4f, -9f/15f, tavarapaikka1Tekstuuri3);
    private static LabelKomponentti tavarapaikka4Label = new LabelKomponentti(1f/24f, 1f/15f, -11f/12f, -11f/15f, tavarapaikka1Tekstuuri4);
    private static LabelKomponentti tavarapaikka5Label = new LabelKomponentti(1f/24f, 1f/15f, -5f/6f, -11f/15f, tavarapaikka1Tekstuuri5);
    private static LabelKomponentti tavarapaikka6Label = new LabelKomponentti(1f/24f, 1f/15f, -3f/4f, -11f/15f, tavarapaikka1Tekstuuri6);
    private static LabelKomponentti valittuTavarapaikkaLabel = new LabelKomponentti(1f/24f, 1f/12f, 0, 0, valittuSlotTekstuuri);
    private static LabelKomponentti yhdistettäväTavarapaikkaLabel = new LabelKomponentti(1f/24f, 1f/12f, 0, 0, yhdistettäväSlotTekstuuri);
    private static int keräysAnimaatioAjastin = 0;
    private static float keräysSijX = 0, keräysSijY = 0;
    private static float keräysKohdeX = -11f/12f, keräysKohdeY = -9f/15f;
    private static int viimeisinKerättyTavarapaikka = 0;
    private static LabelKomponentti kerättyEsineLabel = new LabelKomponentti(1f/24f, 1f/15f, keräysKohdeX, keräysKohdeY);
    private static Kerättävä kerättävä;

    // Kartta
    private static Renderöitävä karttaTekstuuri;
    private static Renderöitävä pelaajaKartallaKuvake = Assets.annaTekstuuri("kartta_pelaajakuvake");
    private static Renderöitävä karttaAsuintalotTekstuuri = Assets.annaTekstuuri("kartta_asuintalot");
    private static Renderöitävä karttaBaariTekstuuri = Assets.annaTekstuuri("kartta_baari");
    private static Renderöitävä karttaBaariSalahuoneTekstuuri = Assets.annaTekstuuri("kartta_baari_salahuone");
    private static Renderöitävä karttaKauppaTekstuuri = Assets.annaTekstuuri("kartta_kauppa");
    private static Renderöitävä karttaKotiTekstuuri = Assets.annaTekstuuri("kartta_koti");
    private static Renderöitävä karttaKuuTekstuuri = Assets.annaTekstuuri("kartta_kuu");
    private static Renderöitävä karttaMetsäTekstuuri = Assets.annaTekstuuri("kartta_metsä");
    private static Renderöitävä karttaMetsäBossTekstuuri = Assets.annaTekstuuri("kartta_metsä_boss");
    private static Renderöitävä karttaPeltoTekstuuri = Assets.annaTekstuuri("kartta_pelto");
    private static Renderöitävä karttaPuistoTekstuuri = Assets.annaTekstuuri("kartta_puisto");
    private static Renderöitävä karttaTemppeliTekstuuri = Assets.annaTekstuuri("kartta_temppeli");
    private static Renderöitävä karttaTemppeliBossTekstuuri = Assets.annaTekstuuri("kartta_temppeli_boss");
    private static Renderöitävä karttaYokyläTekstuuri = Assets.annaTekstuuri("kartta_yo-kylä");
    private static Renderöitävä eiKarttaaTekstuuri = Assets.annaTekstuuri("kartta_eikarttaa");
    private static LabelKomponentti karttaLabel = new LabelKomponentti(1f/7.5f, 1f/6f, 5f/6f, 2f/3f, karttaTekstuuri);
    private static TekstiKomponentti alueLabel = new TekstiKomponentti(1f/7.5f, 1f/18f, 5f/6f, 8f/9f);
    private static TekstiKomponentti huoneLabel = new TekstiKomponentti(1f/7.5f, 1f/18f, 5f/6f, 4f/9f);
    private static LabelKomponentti pelaajanKuvakeLabel = new LabelKomponentti(1f/32f, 1f/32f, 5f/6f, 2f/3f, pelaajaKartallaKuvake);

    // Tavoitelaatikko
    private static Renderöitävä taustaTavoitelistaTekstuuri = Assets.annaTekstuuri("hud_seuraava_tavoite");
    private static LabelKomponentti tavoitelaatikkoKehysLabel = new LabelKomponentti(2f/3f, 1f/12f, 0, 11f/12f, taustaTavoitelistaTekstuuri);
    //private static TekstiKomponentti seuraavaTavoiteLabel = new TekstiKomponentti(1.75f/3f, 1f/27.5f, 0, 8f/9f);
    private static TekstiKomponentti seuraavaTavoiteLabel = new TekstiKomponentti(1.75f/3f, 1f/28f, 0, 8f/9f);

    // Dialogilaatikko
    private static Renderöitävä dialogiKuvakeKehysTekstuuri = Assets.annaTekstuuri("dialogi_kuvake_kehys");
    private static Renderöitävä dialogiTekstiKehysTekstuuri = Assets.annaTekstuuri("dialogi_teksti_kehys");
    private static Renderöitävä dialogiNimiKehysTekstuuri = Assets.annaTekstuuri("dialogi_nimi_kehys");
    private static LabelKomponentti dialogiPohjaLabel = new LabelKomponentti(2f/3f, 1f/6f, 0, -5f/6f, tyhjäTekstuuri);
    private static LabelKomponentti dialogiKuvakeKehysLabel = new LabelKomponentti(1f/6f, 1f/6f, -1f/2f, -5f/6f, dialogiKuvakeKehysTekstuuri);
    private static LabelKomponentti dialogiKuvakeLabel = new LabelKomponentti(3f/20f, 3f/20f, -1f/2f, -5f/6f);
    private static LabelKomponentti dialogiTekstiKehysLabel = new LabelKomponentti(1f/2f, 1f/8f, 1f/6f, -7f/8f, dialogiTekstiKehysTekstuuri);
    private static LabelKomponentti dialogiPuhujaKehysLabel = new LabelKomponentti(1f/2f, 1f/24f, 1f/6f, -17/24f, dialogiNimiKehysTekstuuri);
    private static LabelKomponentti dialogiPuhujaLabel = new LabelKomponentti(29f/60f, 3f/80f, 1f/6f, -17f/24f);
    private static TekstiKomponentti dialogiTeksti = new TekstiKomponentti(29f/60f, 9f/80f, 1f/6f, -7f/8f);

    private static void alustaHUDGrafiikat() {
        if (!hudGrafiikatAlustettu) {
            ÄmpäriJonoIkkuna.alustaGrafiikat();
            PullonPalautusIkkuna.alustaGrafiikat();
            hudGrafiikatAlustettu = true;
        }
    }

    // public static void renderöiTeksti(String teksti, int sijX, int sijY, int leveys, int korkeus, Kamera camera, Ikkuna window) {
    //     peliShader.bind();
    //     peliShader.setUniform("color", new Vector4f(1f, 1f, 1f, 1f));

    //     Matrix4f tekstiAlue = new Matrix4f();
    //     camera.getUntransformedProjection().scale(1, tekstiAlue);
    //     tekstiAlue.translate(-window.getWidth()/2+sijX + leveys, window.getHeight()/2-sijY, 0);
    //     tekstiAlue.scale(leveys, korkeus, 0);
    //     peliShader.asetaSijainti(tekstiAlue);
        
    //     Teksti text = new Teksti(teksti, leveys, korkeus);

    //     text.bind(0);
    //     Assets.getModel().render();
    // }

    

    public static void renderöiHUD(Ikkuna window, Kamera kamera) {
        alustaHUDGrafiikat();
        guiShader.bind();
        guiShader.setUniform("color", new Vector4f(0f, 0f, 0f, 0f));
        renderöiPohja(guiShader, window);
        renderöiHp(guiShader, window);
        renderöiStatsit(guiShader, window);
        renderöiTavaraluettelo(guiShader, window);
        renderöiKartta(guiShader, window);
        renderöiTavoiteLaatikko(guiShader, window);
        renderöiEsineenKeräysAnimaatio(guiShader, window);
        HUD.renderöiKerättävänKeräysAnimaatio(guiShader, window, kamera);
    }

    private static void renderöiPohja(Shader shader, Ikkuna window) {
        hudPohjaVasenYläLabel.renderöi(shader, window);
        hudPohjaVasenKeskiLabel.renderöi(shader, window);
        hudPohjaVasenAlaLabel.renderöi(shader, window);
        hudPohjaOikeaYläLabel.renderöi(shader, window);
        hudPohjaOikeaKeskiLabel.renderöi(shader, window);
        hudPohjaOikeaAlaLabel.renderöi(shader, window);
    }

    private static void renderöiHp(Shader shader, Ikkuna window) {
        shader.bind();
        hpKuvakeLabel.renderöi(shader, window);
        juomatKuvakeLabel.renderöi(shader, window);
        ruokaKuvakeLabel.renderöi(shader, window);
        switch (Pelaaja.syödytRuoat) {
            case 0: pelaajaKuvakeLabel.päivitäSisältö(pelaajaStatus0Tekstuuri); break;
            case 1: pelaajaKuvakeLabel.päivitäSisältö(pelaajaStatus1Tekstuuri); break;
            case 2: pelaajaKuvakeLabel.päivitäSisältö(pelaajaStatus2Tekstuuri); break;
            case 3: pelaajaKuvakeLabel.päivitäSisältö(pelaajaStatus3Tekstuuri); break;
            case 4: pelaajaKuvakeLabel.päivitäSisältö(pelaajaStatus4Tekstuuri); break;
        }
        pelaajaKuvakeLabel.renderöi(shader, window);

        hpMäärä.renderöiTeksti("" + Pelaaja.hp, window);
        juomaMäärä.renderöiTeksti(kaksiDesimaalia.format(Pelaaja.känninVoimakkuusFloat*(1.5f/4f)) + "‰", window);
        ruokaMäärä.renderöiTeksti("" + Pelaaja.syödytRuoat + "/3", window);
        shader.bind();
    }

    private static void renderöiStatsit(Shader shader, Ikkuna window) {
        aikaKuvakeLabel.renderöi(shader, window);
        rahetKuvakeLabel.renderöi(shader, window);
        tölksKuvakeLabel.renderöi(shader, window);

        aika.renderöiTeksti(Kello.päivitäAika(), window);
        rahet.renderöiTeksti("" + Pelaaja.raha, window);
        tölks.renderöiTeksti("" + Pelaaja.kuparit, window);
    }

    private static void renderöiTavaraluettelo(Shader shader, Ikkuna window) {
        tavaraluetteloOtsikko.renderöiTeksti("Tavaraluettelo", window);
        try {
            valittuEsineTeksti.renderöiTeksti(Peli.valittuEsine.annaNimi(), window);
        }
        catch (NullPointerException npe) {
            valittuEsineTeksti.renderöiTeksti("", window);
        }

        shader.bind();
        tavarapaikka1Label.päivitäSisältö((Pelaaja.esineet[0] != null && (keräysAnimaatioAjastin <= 0 || viimeisinKerättyTavarapaikka != 0)) ? Pelaaja.esineet[0].annaTekstuuri() : tyhjäTekstuuri);
        tavarapaikka1Label.renderöi(shader, window);
        tavarapaikka1Label.päivitäSisältö(tavarapaikka1Tekstuuri1);
        tavarapaikka1Label.renderöi(shader, window);
        tavarapaikka2Label.päivitäSisältö((Pelaaja.esineet[1] != null && (keräysAnimaatioAjastin <= 0 || viimeisinKerättyTavarapaikka != 1)) ? Pelaaja.esineet[1].annaTekstuuri() : tyhjäTekstuuri);
        tavarapaikka2Label.renderöi(shader, window);
        tavarapaikka2Label.päivitäSisältö(tavarapaikka1Tekstuuri2);
        tavarapaikka2Label.renderöi(shader, window);
        tavarapaikka3Label.päivitäSisältö((Pelaaja.esineet[2] != null && (keräysAnimaatioAjastin <= 0 || viimeisinKerättyTavarapaikka != 2)) ? Pelaaja.esineet[2].annaTekstuuri() : tyhjäTekstuuri);
        tavarapaikka3Label.renderöi(shader, window);
        tavarapaikka3Label.päivitäSisältö(tavarapaikka1Tekstuuri3);
        tavarapaikka3Label.renderöi(shader, window);
        tavarapaikka4Label.päivitäSisältö((Pelaaja.esineet[3] != null && (keräysAnimaatioAjastin <= 0 || viimeisinKerättyTavarapaikka != 3)) ? Pelaaja.esineet[3].annaTekstuuri() : tyhjäTekstuuri);
        tavarapaikka4Label.renderöi(shader, window);
        tavarapaikka4Label.päivitäSisältö(tavarapaikka1Tekstuuri4);
        tavarapaikka4Label.renderöi(shader, window);
        tavarapaikka5Label.päivitäSisältö((Pelaaja.esineet[4] != null && (keräysAnimaatioAjastin <= 0 || viimeisinKerättyTavarapaikka != 4)) ? Pelaaja.esineet[4].annaTekstuuri() : tyhjäTekstuuri);
        tavarapaikka5Label.renderöi(shader, window);
        tavarapaikka5Label.päivitäSisältö(tavarapaikka1Tekstuuri5);
        tavarapaikka5Label.renderöi(shader, window);
        tavarapaikka6Label.päivitäSisältö((Pelaaja.esineet[5] != null && (keräysAnimaatioAjastin <= 0 || viimeisinKerättyTavarapaikka != 5)) ? Pelaaja.esineet[5].annaTekstuuri() : tyhjäTekstuuri);
        tavarapaikka6Label.renderöi(shader, window);
        tavarapaikka6Label.päivitäSisältö(tavarapaikka1Tekstuuri6);
        tavarapaikka6Label.renderöi(shader, window);

        if (Peli.esineValInt % 3 == 0) valittuTavarapaikkaLabel.muutaOffsetX(-11f/12f);
        else if (Peli.esineValInt % 3 == 1) valittuTavarapaikkaLabel.muutaOffsetX(-5f/6f);
        else if (Peli.esineValInt % 3 == 2) valittuTavarapaikkaLabel.muutaOffsetX(-3f/4f);
        if (Peli.esineValInt / 3 == 0) valittuTavarapaikkaLabel.muutaOffsetY(-7f/12f);
        else if (Peli.esineValInt / 3 == 1) valittuTavarapaikkaLabel.muutaOffsetY(-3f/4f);
        
        if (Peli.yhdistettäväTavarapaikka % 3 == 0) yhdistettäväTavarapaikkaLabel.muutaOffsetX(-11f/12f);
        else if (Peli.yhdistettäväTavarapaikka % 3 == 1) yhdistettäväTavarapaikkaLabel.muutaOffsetX(-5f/6f);
        else if (Peli.yhdistettäväTavarapaikka % 3 == 2) yhdistettäväTavarapaikkaLabel.muutaOffsetX(-3f/4f);
        if (Peli.yhdistettäväTavarapaikka / 3 == 0) yhdistettäväTavarapaikkaLabel.muutaOffsetY(-7f/12f);
        else if (Peli.yhdistettäväTavarapaikka / 3 == 1) yhdistettäväTavarapaikkaLabel.muutaOffsetY(-3f/4f);

        valittuTavarapaikkaLabel.renderöi(shader, window);
        if (Peli.yhdistäminenKäynnissä) yhdistettäväTavarapaikkaLabel.renderöi(shader, window);
    }

    private static void renderöiKartta(Shader shader, Ikkuna window) {
        alueLabel.renderöiTeksti(Peli.huone.annaAlue(), window);
        huoneLabel.renderöiTeksti(Peli.huone.annaNimi(), window);

        switch (Peli.huone.annaNimi()) {
            case "Asuintalot": karttaTekstuuri = karttaAsuintalotTekstuuri; break;
            case "Baari_salahuone": karttaTekstuuri = karttaBaariSalahuoneTekstuuri; break;
            case "Jatkuva_puisto": karttaTekstuuri = karttaPuistoTekstuuri; break;
            case "Kauppa": karttaTekstuuri = karttaKauppaTekstuuri; break;
            case "Keimo-baari": karttaTekstuuri = karttaBaariTekstuuri; break;
            case "Koti": karttaTekstuuri = karttaKotiTekstuuri; break;
            case "Kuu": karttaTekstuuri = karttaKuuTekstuuri; break;
            case "Metsä": karttaTekstuuri = karttaMetsäTekstuuri; break;
            case "Metsä_boss": karttaTekstuuri = karttaMetsäBossTekstuuri; break;
            case "Pelto": karttaTekstuuri = karttaPeltoTekstuuri; break;
            case "Temppeli": karttaTekstuuri = karttaTemppeliTekstuuri; break;
            case "Temppeli_boss": karttaTekstuuri = karttaTemppeliBossTekstuuri; break;
            case "Yo-kylä_Itä": karttaTekstuuri = karttaYokyläTekstuuri; break;
            default: karttaTekstuuri = eiKarttaaTekstuuri; break;
        }
        shader.bind();
        karttaLabel.päivitäSisältö(karttaTekstuuri);
        karttaLabel.renderöi(shader, window);

        float pelaajanSijXRelatiivinen = (float)(Pelaaja.hitbox.getCenterX() - Peli.huone.annaKoko() * 32f);
        float pelaajanSijYRelatiivinen = (float)(Pelaaja.hitbox.getCenterY() - Peli.huone.annaKoko() * 32f);
        pelaajanKuvakeLabel.muutaOffsetX(5f/6f + pelaajanSijXRelatiivinen/(float)Peli.huone.annaKoko()/64f /4f);
        pelaajanKuvakeLabel.muutaOffsetY(2f/3f - pelaajanSijYRelatiivinen/(float)Peli.huone.annaKoko()/64f /3f);
        pelaajanKuvakeLabel.renderöi(shader, window);
    }

    private static void renderöiTavoiteLaatikko(Shader shader, Ikkuna window) {
        shader.bind();
        tavoitelaatikkoKehysLabel.renderöi(shader, window);
        seuraavaTavoiteLabel.renderöiTeksti(TavoiteLista.nykyinenTavoite, window, TavoiteLista.nykyinenTavoite.length(), 1, Väri.musta, false);
        shader.bind();
    }

    public static void renderöiDialogiLaatikko(Shader shader, Ikkuna window) {
        shader.bind();
        shader.setUniform("addcolor", new Vector4f(0.85f, 0.85f, 0.85f, 0.7f));
        dialogiPohjaLabel.renderöi(shader, window);
        shader.setUniform("addcolor", new Vector4f(0f, 0f, 0f, 0f));
        
        Dialogit.renderöiDialogiTeksti();

        dialogiKuvakeKehysLabel.renderöi(shader, window);
        dialogiKuvakeLabel.päivitäSisältö(Dialogit.dialogiKuvake);
        dialogiKuvakeLabel.renderöi(shader, window);

        dialogiPuhujaKehysLabel.renderöi(shader, window);
        dialogiPuhujaLabel.päivitäSisältö(Dialogit.dialogiNimi);
        dialogiPuhujaLabel.renderöi(shader, window);

        dialogiTekstiKehysLabel.renderöi(shader, window);
        dialogiTeksti.renderöiTeksti(Dialogit.tulostettavaTeksti, window, 42, 6, Väri.musta);
    }

    public static void keräysAnimaatio(int tavarapaikka, Renderöitävä tekstuuri) {
        keräysAnimaatioAjastin = 100;
        viimeisinKerättyTavarapaikka = tavarapaikka;
        keräysSijX = 0;
        keräysSijY = 0;
        kerättyEsineLabel.muutaOffsetX(keräysSijX);
        kerättyEsineLabel.muutaOffsetY(keräysSijY);
        kerättyEsineLabel.päivitäSisältö(tekstuuri);
        switch (tavarapaikka) {
            default -> {
                keräysKohdeX = -11/12f;
                keräysKohdeY = -9/15f;
            }
            case 1 -> {
                keräysKohdeX = -5/6f;
                keräysKohdeY = -9/15f;
            }
            case 2 -> {
                keräysKohdeX = -3/4f;
                keräysKohdeY = -9/15f;
            }
            case 3 -> {
                keräysKohdeX = -11/12f;
                keräysKohdeY = -11/15f;
            }
            case 4 -> {
                keräysKohdeX = -5/6f;
                keräysKohdeY = -11/15f;
            }
            case 5 -> {
                keräysKohdeX = -3/4f;
                keräysKohdeY = -11/15f;
            }
        }
    }

    private static void renderöiEsineenKeräysAnimaatio(Shader shader, Ikkuna ikkuna) {
        if (keräysAnimaatioAjastin > 15) {
            float nopeusKerroin = 0.05f;
            float etäisyysX = Math.abs(keräysKohdeX - keräysSijX);
            float etäisyysY = Math.abs(keräysKohdeY - keräysSijY);
            float hypotenuusa = (float)Math.sqrt(Math.pow(etäisyysX, 2) + Math.pow(etäisyysY, 2));
            float animNopeusX = (etäisyysX/hypotenuusa) * nopeusKerroin;
            float animNopeusY = (etäisyysY/hypotenuusa) * nopeusKerroin;

            if (keräysSijX > keräysKohdeX) keräysSijX -= animNopeusX;
            else keräysSijX += animNopeusX;
            if (keräysSijY > keräysKohdeY) keräysSijY -= animNopeusY;
            else keräysSijY += animNopeusY;

            kerättyEsineLabel.muutaKokoa(1f/24f, 1f/15f, keräysSijX, keräysSijY);
            kerättyEsineLabel.renderöi(shader, ikkuna);

            if (Math.abs(keräysSijX - keräysKohdeX) <= animNopeusX) {
                keräysSijX = keräysKohdeX;
            }
            if (Math.abs(keräysSijY - keräysKohdeY) <= animNopeusY) {
                keräysSijY = keräysKohdeY;
            }
            if (keräysSijX == keräysKohdeX && keräysSijY == keräysKohdeY) {
                keräysAnimaatioAjastin = 16;
            }
            keräysAnimaatioAjastin--;
        }
        else if (keräysAnimaatioAjastin > 0) {
            float skaalaX = (15f-keräysAnimaatioAjastin)/15f * (1f/24f);
            float skaalaY = (15f-keräysAnimaatioAjastin)/15f * (1f/15f);
            kerättyEsineLabel.muutaKokoa(skaalaX, skaalaY, keräysSijX, keräysSijY);
            kerättyEsineLabel.renderöi(shader, ikkuna);
            keräysAnimaatioAjastin--;
        }
    }

    public static void luoKerätävänKeräysAnimaatio(Kerättävä k) {
        kerättävä = k;
    }

    public static void renderöiKerättävänKeräysAnimaatio(Shader shader, Ikkuna ikkuna, Kamera kamera) {
        if (kerättävä != null) {
            if (kerättävä.annaKeräysAnimaatioAika() > 20) {
                if (kerättävä.annaTekstuuri() != null) kerättävä.annaTekstuuri().bind(0);
                //else virheTekstuuri.bind(0);
                
                //Matrix4f objektinSijainti = new Matrix4f().translate(new Vector3f(kerättävä.annaSijX() * 2, -kerättävä.annaSijY() * 2, 1));
                Matrix4f objektinSijainti = new Matrix4f();
                Matrix4f cameraMatrix = kamera.getPerspectiveView(ikkuna, PelinAsetukset.zoom);
                Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
                resultMatrix.mul(objektinSijainti);

                kerättävä.liikeY += kerättävä.annaLiikeNopeus();
                kerättävä.annaTransform().getRotation().rotateAxis((float)Math.toRadians(32), 0, 1, 0);
                kerättävä.annaTransform().getPosition().add(0, -1f, 0);
                if (kerättävä.annaKeräysAnimaatioAika() < 40) kerättävä.annaTransform().getScale().sub(0.05f, 0.05f, 0.05f);
                resultMatrix.mul(kerättävä.annaTransform().getTransformation());

                shader.bind();
                shader.nollaaShaderEfektit();
                shader.asetaSampler(0);
                shader.asetaSijainti(resultMatrix);
                shader.setUniform("subcolor", new Vector4f(0f, 0f, 0f, 0f));
                kerättävä.vähennäKeräysAnimaatioAikaa();

                if (Assets.getModel3D(kerättävä.anna3dMallinTunniste()) != null) {
                    Assets.getModel3D(kerättävä.anna3dMallinTunniste()).draw();
                }
                else Assets.getModel().render();
            }
            else if (kerättävä.annaKeräysAnimaatioAika() > 0 && kerättävä instanceof Kolikko) {
                KuvaObjekti obj = kerättävä.annaKeräysEfektiKuvaObjekti();
                if (obj != null) {
                    obj.bind(0);
                    Matrix4f objektinSijainti = new Matrix4f().translate(0, 7f, 0);
                    Matrix4f cameraMatrix = kamera.getPerspectiveView(ikkuna, PelinAsetukset.zoom);
                    Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
                    resultMatrix.mul(objektinSijainti);
                    shader.asetaSijainti(resultMatrix);
                    kerättävä.vähennäKeräysAnimaatioAikaa();
                    Assets.getModel().render();
                }
            }
        }
    }
}
