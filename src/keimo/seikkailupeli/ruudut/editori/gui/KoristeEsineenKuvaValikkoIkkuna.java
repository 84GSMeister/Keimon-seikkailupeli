package keimo.seikkailupeli.ruudut.editori.gui;

import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.Teksti;
import keimo.keimoengine.grafiikat.guikomponentit.Nappi;
import keimo.keimoengine.grafiikat.guikomponentit.ObjektiListaNappi;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.objektit.PeliObjekti;
import keimo.seikkailupeli.objektit.kenttäkohteet.KenttäKohde;
import keimo.seikkailupeli.ruudut.editori.EditoriRuutu;
import keimo.seikkailupeli.ruudut.editori.gui.yläpalkki.Yläpalkki;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.imageio.ImageIO;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public class KoristeEsineenKuvaValikkoIkkuna {
    
    private static float scaleX = 0.75f;
    private static float scaleY = 0.5f;
    private static int objektienMäärä = KenttäKohde.kenttäkohdeLista.length;
    private static int sarakkeet = 4;
    private static int rivit = (objektienMäärä+sarakkeet-1) / sarakkeet;
    private static float scaleXObjekti = scaleX / sarakkeet;
    private static float scaleYObjekti = scaleY / rivit;
    private static float scaleYPohja = 0.8f;

    private static Renderöitävä objektiValikkoPohjaTekstuuri = Assets.annaTekstuuri("editori_objektivalikko_pohja");

    private static HashMap<Integer, ObjektiListaNappi> koristeEsineValikko = new HashMap<>();
    private static HashMap<String, KoristeEsineenKuva> koristeEsineKuvat = new HashMap<>();
    private static List<KoristeEsineenKuva> kuvaLista = new ArrayList<>();
    protected static boolean uudelleenLuoLista = false;
    private static Object lukko = new Object();

    public static void luoKoristeEsineenKuvaValikko() {
        kuvaLista = listaaMaastoKuvat("tiedostot/kuvat/kenttäkohteet/visuaaliset_objektit");
        for (int i = 0; i < kuvaLista.size(); i++) {
            String objNimi = kuvaLista.get(i).annaNimi();
            int objSijX = i % 4;
            int objSijY = (i) / 4;
            if (objSijY < 0) objSijY = 0;
            float offsetX = scaleXObjekti * (objSijX - sarakkeet/2) * 1.5f;
            float offsetY = scaleYObjekti * (-objSijY + rivit/2) * 2;
            String objNimiIlmanTiedostopäätettä = objNimi.substring(0, objNimi.length()-4);
            Teksti objektinNimiTeksti = new Teksti(objNimiIlmanTiedostopäätettä, Väri.white, 800, 48);
            Renderöitävä objektinKuvake = Assets.annaKoristeEsineTekstuuri(objNimiIlmanTiedostopäätettä);
            koristeEsineValikko.put(i, new ObjektiListaNappi(i, objNimi, scaleXObjekti, scaleYObjekti, offsetX, offsetY, objektinNimiTeksti, objektinKuvake));
            koristeEsineKuvat.put(kuvaLista.get(i).annaNimi(), kuvaLista.get(i));
        }
    }
    
    public static void tarkistaListaHover(int hiiriX, int hiiriY) {
        synchronized(lukko) {
            for (Nappi nappi : koristeEsineValikko.values()) {
                nappi.hiiriSisällä(hiiriX, hiiriY);
            }
        }
    }

    public static void tarkistaKlikkaus(int hiiriX, int hiiriY) {
        synchronized(lukko) {
            String valittuKoristeKuva = valitseObjekti(hiiriX, hiiriY);
            if (valittuKoristeKuva != null && valittuKoristeKuva != "") {
                String[] ominaisuudet = {"kuva=" + valittuKoristeKuva};
                List<String> ominaisuusLista1 = List.of(ominaisuudet);
                ArrayList<String> ominaisuusLista = new ArrayList<>(ominaisuusLista1);
                PeliObjekti valittuPeliObjekti = KenttäKohde.luoObjektiTiedoilla("Koriste-esine", 0, 0, ominaisuusLista);
                EditoriRuutu.valittuEsine = valittuPeliObjekti;
                EditoriRuutu.kopioidunEsineenOminaisuudet = valittuPeliObjekti.annaLisäOminaisuudet();
                EditoriRuutu.kopioitu = false;
                ObjektiValikkoIkkuna.tila = ObjektiValikkoIkkuna.Tilat.VAKIO;
                Yläpalkki.asetaValittuObjekti(valittuPeliObjekti);
                EditoriRuutu.avaaObjektiValikko(false);
            }
        }
        EditoriRuutu.estäVahinkoPainallukset = true;
    }

    public static void renderöi(Shader shader, Ikkuna window) {
        synchronized(lukko) {
            if (uudelleenLuoLista) {
                luoKoristeEsineenKuvaValikko();
                uudelleenLuoLista = false;
            }

            // Pohja
            Matrix4f objektiValikonSijainti = new Matrix4f();
            objektiValikonSijainti.scale(scaleX, scaleYPohja, 1);
            shader.bind();
            shader.asetaSijainti(objektiValikonSijainti);
            shader.setUniform("subcolor", new Vector4f(1, 1, 1, 0.25f));
            objektiValikkoPohjaTekstuuri.bind(0);
            Assets.getModel().render();

            // Valikon sisältö
            shader.setUniform("subcolor", new Vector4f(0, 0, 0, 0f));

            for (Nappi nappi : koristeEsineValikko.values()) {
                nappi.renderöi(shader, window);
            }
        }
    }

    private static String valitseObjekti(int hiiriX, int hiiriY) {
        String koristeKuvanNimi = "";
        for (int i = 0; i < koristeEsineValikko.size(); i++) {
            if (koristeEsineValikko.get(i).hiiriSisällä(hiiriX, hiiriY)) {
                koristeKuvanNimi = koristeEsineValikko.get(i).annaNimi();
            }
        }
        return koristeKuvanNimi;
    }

    private static List<KoristeEsineenKuva> listaaMaastoKuvat(String dir) {
        List<KoristeEsineenKuva> kuvaLista = new ArrayList<>();
        File[] tiedostot = new File(dir).listFiles();
        for (File file : tiedostot) {
            if (!file.isDirectory() && (file.getName().endsWith(".png") || file.getName().endsWith(".jpg") || file.getName().endsWith(".gif"))) {
                try {
                    BufferedImage kuva = ImageIO.read(file);
                    if (kuva.getWidth() % 64 == 0 && kuva.getHeight() % 64 == 0) {
                        String nimi = file.getName();
                        int leveys = kuva.getWidth() / 64;
                        int korkeus = kuva.getHeight() / 64;
                        kuvaLista.add(new KoristeEsineenKuva(nimi, leveys, korkeus));
                    }
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }   
        return kuvaLista;
    }

    private static class KoristeEsineenKuva {
        private String nimi;

        public KoristeEsineenKuva(String nimi, int leveys, int korkeus) {
            this.nimi = nimi;
        }

        public String annaNimi() {
            return nimi;
        }
    }
}
