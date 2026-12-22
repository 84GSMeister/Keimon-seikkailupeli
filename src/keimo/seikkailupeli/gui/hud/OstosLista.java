package keimo.seikkailupeli.gui.hud;

import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.*;
import keimo.keimoengine.grafiikat.guikomponentit.LabelKomponentti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.objektit.Pelaaja;

import java.text.DecimalFormat;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public class OstosLista {

    private static Teksti otsikkoTeksti = new Teksti("Ostoskori", Väri.black, 360, 96);
    private static Renderöitävä tyhjäTekstuuri = Assets.annaTekstuuri("tyhjä");
    private static Teksti esineenNimiTeksti = new Teksti("Esine", Väri.black, 480, 96);
    private static Teksti hintaTeksti = new Teksti("Yht.", Väri.black, 450, 96);
    private static DecimalFormat kaksiDesimaalia = new DecimalFormat("##.##");
    private static Shader shader1 = Assets.annaShader("hud_ostoslista");
    private static LabelKomponentti otsikkoLabel = new LabelKomponentti(1/7f, 1/12f, 6/7f, 11/60f, otsikkoTeksti);
    private static LabelKomponentti hintaLabel = new LabelKomponentti(1/7f, 1/12f, 6/7f, -4/15f, hintaTeksti);

    // Ostoskoriin lisäysanimaatio
    private static int animAjastin = 0;
    private static float animSijX = 0, animSijY = 0;
    private static float animKohdeX = -11f/12f, animKohdeY = -9f/15f;
    private static LabelKomponentti kerättyEsineLabel = new LabelKomponentti(1f/24f, 1f/15f, animKohdeX, animKohdeY);

    public static void render(Shader shader, Ikkuna window) {
        shader1.bind();
        shader1.nollaaShaderEfektit();
        shader1.setUniform("subcolor", new Vector4f(0, 0, 0, 0));
        shader1.setUniform("color", new Vector4f(0, 0, 0, 1));

        float scaleXKuvake = window.getWidth()/60f;
        float scaleXTeksti = window.getWidth()/25f;
        float scaleY = window.getHeight()/40f;
        float keskitysX = window.getWidth()/12f;
        float keskitysY = window.getHeight()/15f;
        float offsetY = window.getHeight()/40f;

        otsikkoLabel.renderöi(shader, window);

        for (int i = 0; i < Pelaaja.ostosKori.size(); i++) {
            Matrix4f matKuvake = new Matrix4f();
            window.getView().scale(1, matKuvake);
            matKuvake.translate(window.getWidth()/2 - scaleXTeksti - keskitysX, keskitysY - i*offsetY, 0);
            matKuvake.scale(scaleXKuvake, scaleY, 0);
            shader1.asetaSijainti(matKuvake);
            if (Pelaaja.ostosKori.get(i) != null) Pelaaja.ostosKori.get(i).annaDialogiTekstuuri().bind(0);
            else tyhjäTekstuuri.bind(0);
            Assets.getModel().render();
        }

        for (int i = 0; i < Pelaaja.ostosKori.size(); i++) {
            Matrix4f matNimi = new Matrix4f();
            window.getView().scale(1, matNimi);
            matNimi.translate(window.getWidth()/2 + scaleXKuvake - keskitysX, keskitysY - i*offsetY, 0);
            matNimi.scale(scaleXTeksti, scaleY, 0);
            shader1.asetaSijainti(matNimi);
            if (Pelaaja.ostosKori.get(i) != null) {
                esineenNimiTeksti.päivitäTeksti(Pelaaja.ostosKori.get(i).annaNimi());
                esineenNimiTeksti.bind(0);
            }
            else tyhjäTekstuuri.bind(0);
            Assets.getModel().render();
        }

        hintaTeksti.päivitäTeksti("Yht. " + kaksiDesimaalia.format(Pelaaja.ostostenHintaYhteensä) + "€");
        hintaLabel.renderöi(shader, window);

        renderöiOstoskoriinLisäysAnimaatio(shader, window);
    }

    public static void keräysAnimaatio(int ostoskoriPaikka, Renderöitävä tekstuuri) {
        animAjastin = 100;
        animSijX = 0;
        animSijY = 0;
        kerättyEsineLabel.muutaOffsetX(animKohdeX);
        kerättyEsineLabel.muutaOffsetY(animSijY);
        kerättyEsineLabel.päivitäSisältö(tekstuuri);
        animKohdeX = 13/15f;
        animKohdeY = -2/15f + ostoskoriPaikka*(1/20f);
    }

    private static void renderöiOstoskoriinLisäysAnimaatio(Shader shader, Ikkuna ikkuna) {
        if (animAjastin > 0) {
            float nopeusKerroin = 0.05f;
            float etäisyysX = Math.abs(animKohdeX - animSijX);
            float etäisyysY = Math.abs(animKohdeY - animSijY);
            float hypotenuusa = (float)Math.sqrt(Math.pow(etäisyysX, 2) + Math.pow(etäisyysY, 2));
            float animNopeusX = (etäisyysX/hypotenuusa) * nopeusKerroin;
            float animNopeusY = (etäisyysY/hypotenuusa) * nopeusKerroin;

            if (animSijX > animKohdeX) animSijX -= animNopeusX;
            else animSijX += animNopeusX;
            if (animSijY > animKohdeY) animSijY -= animNopeusY;
            else animSijY += animNopeusY;

            kerättyEsineLabel.muutaKokoa(1f/24f, 1f/15f, animSijX, animSijY);
            kerättyEsineLabel.renderöi(shader, ikkuna);

            if (Math.abs(animSijX - animKohdeX) <= animNopeusX) {
                animSijX = animKohdeX;
            }
            if (Math.abs(animSijY - animKohdeY) <= animNopeusY) {
                animSijY = animKohdeY;
            }
            if (animSijX == animKohdeX && animSijY == animKohdeY) {
                animAjastin = 16;
            }
            animAjastin--;
        }
    }
}
