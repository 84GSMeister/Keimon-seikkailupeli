package keimo.seikkailupeli.gui.hud;

import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.*;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.assets.Assets;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public class TavoitePopup {
    private static Teksti tavoiteTeksti = new Teksti("tavoite", Väri.black, 1200, 48);
    private static Shader shader = Assets.annaShader("hud_tavoite");
    private static Renderöitävä tavoiteKehysTekstuuri = Assets.annaTekstuuri("hud_tavoite_popup");
    
    public static String suoritettuTavoite = "";
    public static int popupAjastin = 0;

    public static void renderöiTavoitePopup(Ikkuna window) {
        if (popupAjastin > 0) {
            float scaleXPohja = window.getWidth()/4;
            float scaleYPohja = window.getHeight()/16;
            Matrix4f matDialogiPohja = new Matrix4f();
            window.getView().scale(1, matDialogiPohja);
            matDialogiPohja.translate(0, window.getHeight()/2 -4*scaleYPohja, 0);
            matDialogiPohja.scale(scaleXPohja, scaleYPohja, 0);

            shader.bind();
            shader.asetaSijainti(matDialogiPohja);
            if (popupAjastin < 50) shader.setUniform("subcolor", new Vector4f(0, 0, 0, 1f - popupAjastin/50f));
            else shader.setUniform("subcolor", new Vector4f(0, 0, 0, 0f));
            tavoiteKehysTekstuuri.bind(0);
            Assets.getModel().render();

            float scaleXTeksti = scaleXPohja;
            float scaleYTeksti = scaleYPohja * (2.5f/4f);
            float offsetXTeksti = 0;
            float offsetYTeksti = scaleYPohja * (2f/4f);

            Matrix4f matTavoiteTeksti = new Matrix4f();
            window.getView().scale(1, matTavoiteTeksti);
            matTavoiteTeksti.translate(offsetXTeksti, window.getHeight()/2 -4*scaleYPohja - offsetYTeksti, 0);
            matTavoiteTeksti.scale(scaleXTeksti, scaleYTeksti, 0);
            
            shader.asetaSijainti(matTavoiteTeksti);
            if (popupAjastin < 50) shader.setUniform("subcolor", new Vector4f(0, 0, 0, 1f - popupAjastin/50f));
            else shader.setUniform("subcolor", new Vector4f(0, 0, 0, 0f));
            tavoiteTeksti.päivitäTeksti(suoritettuTavoite, 0, 36, Väri.black);
            tavoiteTeksti.bind(0);
            Assets.getModel().render();

            popupAjastin--;
        }
    }
}

