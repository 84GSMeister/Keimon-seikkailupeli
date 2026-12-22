package keimo.seikkailupeli.ruudut.editori.gui.yläpalkki;

import keimo.keimoengine.grafiikat.guikomponentit.Nappi;
import keimo.keimoengine.grafiikat.guikomponentit.TooltipTeksti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.keimoengine.ikkuna.DialogiIkkunat;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.PeliTiedosto;
import keimo.seikkailupeli.assets.huone.Huone;
import keimo.seikkailupeli.objektit.Pelaaja;
import keimo.seikkailupeli.ruudut.editori.EditoriRuutu;
import keimo.seikkailupeli.ruudut.editori.EditoriRuutu.EditorinTilat;
import keimo.seikkailupeli.ruudut.editori.dialogieditori.DialogiEditoriRuutu;
import keimo.seikkailupeli.ruudut.editori.gui.LatausIkkuna;
import keimo.seikkailupeli.ruudut.editori.tarinaeditori.TarinaEditoriIkkuna;
import keimo.utility.KSTLoader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.util.Scanner;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;

public class YläpalkkiTiedosto {

    private static Nappi uusiTiedostoNappi = new Nappi(0.05f, 0.05f, -0.3f, 0.8f, Assets.annaTekstuuri("editori_tiedosto_uusi"), new TooltipTeksti("Uusi kenttä"));
    private static Nappi avaaTiedostoNappi = new Nappi(0.05f, 0.05f, -0.2f, 0.8f, Assets.annaTekstuuri("editori_tiedosto_avaa"), new TooltipTeksti("Avaa tiedosto"));
    private static Nappi tallennaTiedostoNappi = new Nappi(0.05f, 0.05f, -0.1f, 0.8f, Assets.annaTekstuuri("editori_tiedosto_tallenna"), new TooltipTeksti("Tallenna tiedosto"));
    
    protected static void alustaGrafiikat() {

    }

    public static void tarkistaHover(int hiiriX, int hiiriY) {
        uusiTiedostoNappi.hiiriSisällä(hiiriX, hiiriY);
        avaaTiedostoNappi.hiiriSisällä(hiiriX, hiiriY);
        tallennaTiedostoNappi.hiiriSisällä(hiiriX, hiiriY);
    }

    public static void tarkistaPainetutNapit(int hiiriX, int hiiriY) {
        if (uusiTiedostoNappi.hiiriSisällä(hiiriX, hiiriY)) {
            // Tähän joku varmistus. Pitää suunnitella dialogiboksi tätä varten.
            if (DialogiIkkunat.viestiIkkuna("Uusi kenttä", "Haluatko luoda uuden kentän? Kaikki huoneet poistetaan.", "yesno", "question", true)) {
                EditoriRuutu.editorinHuoneKartta.clear();
                EditoriRuutu.editorinHuoneKartta.put(0, new Huone(0, 10, "uusi huone", "", "uusi alue", null, null, null, "", "", ""));
                EditoriRuutu.lataaHuone(0);
            }
        }
        else if (avaaTiedostoNappi.hiiriSisällä(hiiriX, hiiriY)) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = stack.mallocPointer(1);
                filters.put(stack.UTF8("*.kst"));
                filters.flip();
                String tiedostoPolku = DialogiIkkunat.tiedostoSelainAvaa("Avaa tiedosto", "tiedostot/pelitiedostot/", filters, "Keimon seikkailupelin tiedostot (.kst)", false);
                if (tiedostoPolku != null && tiedostoPolku != "") {
                    EditoriRuutu.aktiivinenKomponentti = EditorinTilat.LATAUS;
                    LatausIkkuna.päivitäTila("Ladataan tiedostoa...");
                    lueLadatutArvotKST(tiedostoPolku);
                    EditoriRuutu.lataaHuone(0);
                    EditoriRuutu.aktiivinenKomponentti = EditorinTilat.MAAILMA;
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                DialogiIkkunat.viestiIkkuna("Virhe", "Tiedoston avaaminen epäonnistui", "ok", "error", false);
                EditoriRuutu.aktiivinenKomponentti = EditorinTilat.MAAILMA;
            }
        }
        else if (tallennaTiedostoNappi.hiiriSisällä(hiiriX, hiiriY)) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = stack.mallocPointer(1);
                filters.put(stack.UTF8("*.kst"));
                filters.flip();
                String tiedostoPolku = DialogiIkkunat.tiedostoSelainTallenna("Tallenna tiedosto", "tiedostot/pelitiedostot/", filters, "Keimon seikkailupelin tiedostot (.kst)");
                if (tiedostoPolku != null) {
                    EditoriRuutu.aktiivinenKomponentti = EditorinTilat.LATAUS;
                    LatausIkkuna.päivitäTila("Tallennetaan tiedostoa...");
                    File tiedosto = new File(tiedostoPolku);
                    if (tiedosto != null) {
                        String kokoTiedostoString = KSTLoader.luoMerkkijonotHuonekartasta(EditoriRuutu.editorinHuoneKartta, TarinaEditoriIkkuna.editorinTarinaKartta, DialogiEditoriRuutu.editorinDialogiKartta);
                        FileWriter writer = new FileWriter(tiedosto);
                        writer.write(kokoTiedostoString);
                        writer.close();
                        EditoriRuutu.aktiivinenKomponentti = EditorinTilat.MAAILMA;
                    }
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                DialogiIkkunat.viestiIkkuna("Virhe", "Tiedoston tallentaminen epäonnistui", "ok", "error", false);
                EditoriRuutu.aktiivinenKomponentti = EditorinTilat.MAAILMA;
            }
        }
    }

    public static void renderöi(Shader shader, Ikkuna ikkuna) {
        renderöiTyökaluValikko(shader, ikkuna);
        if (EditoriRuutu.tooltipitNäkyvissä) renderöiTooltipTekstit(shader, ikkuna);
    }

    private static void renderöiTyökaluValikko(Shader shader, Ikkuna ikkuna) {
        uusiTiedostoNappi.renderöi(shader, ikkuna);
        avaaTiedostoNappi.renderöi(shader, ikkuna);
        tallennaTiedostoNappi.renderöi(shader, ikkuna);
    }

    private static void renderöiTooltipTekstit(Shader shader, Ikkuna ikkuna) {
        uusiTiedostoNappi.renderöiTooltip(shader, ikkuna);
        avaaTiedostoNappi.renderöiTooltip(shader, ikkuna);
        tallennaTiedostoNappi.renderöiTooltip(shader, ikkuna);
    }

    private static void lueLadatutArvotKST(String tiedostoPolku) {
        try {
            if (tiedostoPolku.endsWith(".kst")) {
                String tiedostonSisältö = KSTLoader.lataaKST(tiedostoPolku);
                PeliTiedosto ladattuPeliTiedosto = KSTLoader.lataaPelitiedosto(tiedostonSisältö);
                EditoriRuutu.editorinHuoneKartta = ladattuPeliTiedosto.annaHuoneKartta();
                TarinaEditoriIkkuna.editorinTarinaKartta = ladattuPeliTiedosto.annaTarinaKartta();
                DialogiEditoriRuutu.editorinDialogiKartta = ladattuPeliTiedosto.annaDialogiKartta();

            
                BufferedReader read = new BufferedReader(new StringReader(tiedostonSisältö));
                String tarkastettavaRivi = read.readLine();
                String asetuksetString = "";
                while ((tarkastettavaRivi != null)) {
                    if (tarkastettavaRivi.startsWith("Asetukset")) {
                        while (tarkastettavaRivi != null) {
                            asetuksetString += tarkastettavaRivi + "\n";
                            if (tarkastettavaRivi.startsWith("/Asetukset")) {
                                break;
                            }
                            tarkastettavaRivi = read.readLine();
                        }
                    }
                    else {
                        tarkastettavaRivi = read.readLine();
                    }
                }
                read.close();
                Scanner sc = new Scanner(asetuksetString);
                while (sc.hasNextLine()) {
                    tarkastettavaRivi = sc.nextLine();
                    if (tarkastettavaRivi.contains("#alkuhuone: ")) {
                        Pelaaja.alkuHuone = Integer.parseInt(tarkastettavaRivi.substring(tarkastettavaRivi.indexOf("#alkuhuone: ") + 12, tarkastettavaRivi.length()-1));
                        Peli.uusiHuone = Pelaaja.alkuHuone;
                    }
                    else if (tarkastettavaRivi.contains("#alkuX: ")) {
                        Pelaaja.alkuSijX = Integer.parseInt(tarkastettavaRivi.substring(tarkastettavaRivi.indexOf("#alkuX: ") + 8, tarkastettavaRivi.length()-1));
                    }
                    else if (tarkastettavaRivi.contains("#alkuY: ")) {
                        Pelaaja.alkuSijY = Integer.parseInt(tarkastettavaRivi.substring(tarkastettavaRivi.indexOf("#alkuY: ") + 8, tarkastettavaRivi.length()-1));
                    }
                }
                sc.close();
            }
            else {
                DialogiIkkunat.viestiIkkuna("Ei-tuettu tiedosto", "Ei-tuettu tiedostotyyppi.", "ok", "error", false);
            }
        }
        catch (NumberFormatException nfe) {
            System.out.println("Virhe ladatessa asetuksia");
            nfe.printStackTrace();
        }
        catch (IOException ioe) {
            System.out.println("Virhe ladatessa asetuksia");
            ioe.printStackTrace();
        }
    }
}
