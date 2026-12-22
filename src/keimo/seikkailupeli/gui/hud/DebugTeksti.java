package keimo.seikkailupeli.gui.hud;

import keimo.keimoengine.KeimoEngine;
import keimo.keimoengine.Kello;
import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.Teksti;
import keimo.keimoengine.grafiikat.guikomponentit.TekstiKomponentti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.kenttä.Maailma;
import keimo.seikkailupeli.objektit.Pelaaja;

import java.text.DecimalFormat;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public class DebugTeksti {

    static Shader peliShader = Assets.annaShader("vakio");
    static float skaalaX = 0.4f, skaalaY = 0.025f;
    static float offsetX = -0.25f, offsetY = 0.035f;

    static TekstiKomponentti versioInfoTeksti = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 23*offsetY);
    static TekstiKomponentti näppäinInfoTeksti1 = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 22*offsetY);
    static TekstiKomponentti näppäinInfoTeksti2 = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 21*offsetY);

    static TekstiKomponentti debugInfoTekstiFPS = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 19*offsetY);
    static TekstiKomponentti debugInfoTekstiMaailmaMs = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 18*offsetY);
    static TekstiKomponentti debugInfoTekstiPelaajaMs = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 17*offsetY);
    static TekstiKomponentti debugInfoTekstiHudMs = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 16*offsetY);
    static TekstiKomponentti debugInfoTekstiGlobaaliTickit = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 15*offsetY);
    static TekstiKomponentti debugInfoTekstiHuone = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 13*offsetY);
    static TekstiKomponentti debugInfoTekstiSijX = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 12*offsetY);
    static TekstiKomponentti debugInfoTekstiSijY = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 11*offsetY);
    static TekstiKomponentti debugInfoTekstiTileMäärä = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 9*offsetY);
    static TekstiKomponentti debugInfoTekstiObjektiMäärä = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 8*offsetY);
    static TekstiKomponentti debugInfoTekstiEntityMäärä = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 7*offsetY);
    static TekstiKomponentti debugInfoTekstiKeimonToiminto = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 5*offsetY);
    static TekstiKomponentti debugInfoTekstiKeimonKylläisyys = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 4*offsetY);
    static TekstiKomponentti debugInfoTekstiKeimonTerveys = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 3*offsetY);
    static TekstiKomponentti debugInfoTekstiKeimonSuunta = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 2*offsetY);
    static TekstiKomponentti debugInfoTekstiReaktioaika = new TekstiKomponentti(skaalaX, skaalaY, offsetX, offsetY);
    static TekstiKomponentti debugInfoTekstiKuolemattomuusaika = new TekstiKomponentti(skaalaX, skaalaY, offsetX, 0);
    static TekstiKomponentti debugInfoTekstiKänniKuolemattomuus = new TekstiKomponentti(skaalaX, skaalaY, offsetX, -1*offsetY);
    static TekstiKomponentti debugInfoTekstiKänninVoimakkuus = new TekstiKomponentti(skaalaX, skaalaY, offsetX, -2*offsetY);

    static Teksti huijauskoodiTeksti1 = new Teksti("koodi", Väri.orange, 1000, 48);
    static Teksti huijauskoodiTeksti2 = new Teksti("koodi", Väri.orange, 1000, 48);
    static Teksti huijauskoodiTeksti3 = new Teksti("koodi", Väri.orange, 1000, 48);
    static Teksti huijauskoodiTeksti4 = new Teksti("koodi", Väri.orange, 1000, 48);

    static DecimalFormat kaksiDesimaalia = new DecimalFormat("##.##");
	static DecimalFormat neljäDesimaalia = new DecimalFormat("##.####");
    
    public static void renderöiDebugTeksti(double tileAika, double pelaajaAika, double hudAika, Ikkuna window) {
        try {
            versioInfoTeksti.renderöiTeksti("Keimon seikkailupeli v1.2.5 Alfa", window, 40, 1, Väri.syaani);
            näppäinInfoTeksti1.renderöiTeksti("F1: Käynistä uudelleen, F2: Kaada peli", window, 40, 1, Väri.valkoinen);
            näppäinInfoTeksti2.renderöiTeksti("F3: Debug, F5: Huijauskoodit", window, 40, 1, Väri.valkoinen);

            debugInfoTekstiFPS.renderöiTeksti("fps: " + kaksiDesimaalia.format(1d /KeimoEngine.keskivertoFrameAika), window, 40, 1, Väri.punainen);
            debugInfoTekstiMaailmaMs.renderöiTeksti("maailma: " + kaksiDesimaalia.format(tileAika/1_000_000d) + " ms", window, 40, 1, Väri.punainen);
            debugInfoTekstiPelaajaMs.renderöiTeksti("pelaaja: " + kaksiDesimaalia.format(pelaajaAika/1_000_000d) + " ms", window, 40, 1, Väri.punainen);
            debugInfoTekstiHudMs.renderöiTeksti("hud: " + kaksiDesimaalia.format(hudAika/1_000_000d) + " ms", window, 40, 1, Väri.punainen);
            debugInfoTekstiGlobaaliTickit.renderöiTeksti("globaali ajastin: " + Kello.globaaliTickit(), window, 40, 1, Väri.punainen);

            debugInfoTekstiHuone.renderöiTeksti("Huone: " + Peli.huone.annaId() + " (" + Peli.huone.annaNimi() + ")", window, 40, 1, Väri.punainen);
            debugInfoTekstiSijX.renderöiTeksti("sij X: " + Pelaaja.sijX + " (" + Pelaaja.hitbox.getCenterX() + ")", window, 40, 1, Väri.punainen);
            debugInfoTekstiSijY.renderöiTeksti("sij Y: " + Pelaaja.sijY + " (" + Pelaaja.hitbox.getCenterY() + ")", window, 40, 1, Väri.punainen);

            debugInfoTekstiTileMäärä.renderöiTeksti("Tilejä: " + Maailma.tileMäärä, window, 40, 1, Väri.punainen);
            debugInfoTekstiObjektiMäärä.renderöiTeksti("Objekteja: " + Maailma.objektiMäärä, window, 40, 1, Väri.punainen);
            debugInfoTekstiEntityMäärä.renderöiTeksti("Entityjä: " + Maailma.entityMäärä, window, 40, 1, Väri.punainen);

            debugInfoTekstiKeimonToiminto.renderöiTeksti("Keimon toiminto: " + Pelaaja.keimonState, window, 40, 1, Väri.punainen);
            debugInfoTekstiKeimonKylläisyys.renderöiTeksti("Keimon kylläisyys: " + Pelaaja.keimonKylläisyys, window, 40, 1, Väri.punainen);
            debugInfoTekstiKeimonTerveys.renderöiTeksti("Keimon terveys: " + Pelaaja.keimonTerveys, window, 40, 1, Väri.punainen);
            debugInfoTekstiKeimonSuunta.renderöiTeksti("Keimon suunta: " + Pelaaja.keimonSuunta + " (" + Pelaaja.keimonSuuntaVasenOikea + ")", window, 40, 1, Väri.punainen);
            debugInfoTekstiReaktioaika.renderöiTeksti("Reaktioaika: " + Pelaaja.reaktioAika, window, 40, 1, Väri.punainen);
            debugInfoTekstiKuolemattomuusaika.renderöiTeksti("Kuolemattomuusaika: " + Pelaaja.kuolemattomuusAika, window, 40, 1, Väri.punainen);
            debugInfoTekstiKänniKuolemattomuus.renderöiTeksti("Kännikuolemattomuus: " + Pelaaja.känniKuolemattomuus, window, 40, 1, Väri.punainen);
            debugInfoTekstiKänninVoimakkuus.renderöiTeksti("Kännin voimakkuus: " + kaksiDesimaalia.format(Pelaaja.känninVoimakkuusFloat) + " (" + kaksiDesimaalia.format(Pelaaja.känninVoimakkuusFloat*(1.5f/4f)) + " ‰)", window, 40, 1, Väri.punainen);
        }
        catch (NullPointerException npe) {
            System.out.println("Debug-tekstin näyttämisessä virhe");
            npe.printStackTrace();
        }
    }

    public static void renderöiLisäMoodiTekstit(Ikkuna window) {
        int sijx = (int)(window.getWidth()/1.6);
        int sijy = (int)(window.getHeight()/8f);
        int sijyOffset = (int)(window.getHeight()/54f);
        if (Pelaaja.noclip) {
            huijauskoodiTeksti1.päivitäTeksti("Noclip");
            renderöiTeksti(huijauskoodiTeksti1, sijx, sijy, window);
        }
        if (Pelaaja.ohitaTavoitteet) {
            huijauskoodiTeksti2.päivitäTeksti("Ohita tavoitteet");
            renderöiTeksti(huijauskoodiTeksti2, sijx, sijy + sijyOffset, window);
        }
        if (Pelaaja.loputonRaha) {
            huijauskoodiTeksti3.päivitäTeksti("Loputon raha");
            renderöiTeksti(huijauskoodiTeksti3, sijx, sijy + 2*sijyOffset, window);
        }
        if (Pelaaja.vapaaWarp) {
            huijauskoodiTeksti4.päivitäTeksti("Warp (Numpad +/-)");
            renderöiTeksti(huijauskoodiTeksti4, sijx, sijy + 3*sijyOffset, window);
        }
    }

    public static void renderöiTeksti(Teksti teksti, int sijX, int sijY, Ikkuna window) {
        peliShader.bind();
        peliShader.setUniform("color", new Vector4f(1f, 1f, 1f, 1f));
        
        peliShader.bind();
        float scaleX = window.getWidth()/6;
        float scaleY = window.getHeight()/60;
        float offsetX = sijX;
        float offsetY = sijY;

        Matrix4f matAika = new Matrix4f();
        window.getView().scale(1, matAika);
        matAika.translate(-window.getWidth()/2+scaleX + offsetX, window.getHeight()/2 - offsetY, 0);
        matAika.scale(scaleX, scaleY, 0);

        teksti.bind(0);
        peliShader.asetaSijainti(matAika);
        Assets.getModel().render();
    }
}
