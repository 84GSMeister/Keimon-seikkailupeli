package keimo.utility;

import keimo.keimoengine.ikkuna.DialogiIkkunat;
import keimo.seikkailupeli.assets.huone.Huone;
import keimo.seikkailupeli.objektit.Suunnallinen.Suunta;
import keimo.seikkailupeli.objektit.entityt.Entity;
import keimo.seikkailupeli.objektit.kenttäkohteet.KenttäKohde;
import keimo.seikkailupeli.objektit.maastot.Maasto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Legacya.
 * KSH-tiedostoja (Keimon Seikkailupelin huone) ei enää tueta. Tätä koodia voi kuitenkin käyttää KSH-tiedostojen lukemiseen,
 * jos halutaan tuoda yksittäisiä huoneita vanhasta editorista.
 */

public class KSHLoader {

    public static Huone luoHuoneMerkkijonosta(String merkkijono, int id) {
        int uusiHuoneenId = id;
        int uusiHuoneenKoko = 10;
        String uusiHuoneenNimi = "";
        String uusiHuoneenAlue = "";
        String uusiHuoneenTaustanPolku = "";
        String uusiHuoneenTarinanTunniste = null;
        String uusiHuoneenVaadittuTavoite = null;
        String uusiMusa = null;

        String luotavaObjekti = "";
        int luotavanObjektinX = 0;
        int luotavanObjektinY = 0;
        ArrayList<String> luotavanObjektinOminaisuusLista = new ArrayList<>();
        ArrayList<KenttäKohde> uusiObjektiLista = new ArrayList<>();

        String luotavaMaasto = "";
        int luotavanMaastonX = 0;
        int luotavanMaastonY = 0;
        ArrayList<String> luotavanMaastonOminaisuusLista = new ArrayList<>();
        ArrayList<Maasto> uusiMaastoLista = new ArrayList<>();

        String luotavaNPC = "";
        int luotavanNPCnX = 0;
        int luotavanNPCnY = 0;
        ArrayList<String> luotavanNPCnOminaisuusLista = new ArrayList<>();
        ArrayList<Entity> uusiNPCLista = new ArrayList<>();

        boolean uusiWarpVasen = false;
        int uusiWarpVasenHuoneId = 0;
        boolean uusiWarpOikea = false;
        int uusiWarpOikeaHuoneId = 0;
        boolean uusiWarpAlas = false;
        int uusiWarpAlasHuoneId = 0;
        boolean uusiWarpYlös = false;
        int uusiWarpYlösHuoneId = 0;

        int rivejäTarkastettu = 0;
        try {
            KenttäKohde.nollaaObjektiId();
            Scanner sc = new Scanner(merkkijono);
            while (sc.hasNextLine()) {
                String tarkastettavaRivi = sc.nextLine();
                rivejäTarkastettu++;
                if (tarkastettavaRivi.startsWith("Huone")) {

                }
                else if (tarkastettavaRivi.contains("#koko:")) {
                    try {
                        uusiHuoneenKoko = Integer.parseInt(tarkastettavaRivi.substring(11, tarkastettavaRivi.length() -1));
                    }
                    catch (NumberFormatException nfe) {
                        System.out.println("Virheellinen koko. Asetetaan huoneen " + uusiHuoneenId + " kooksi 10.");
                        uusiHuoneenKoko = 10;
                    }
                }
                else if (tarkastettavaRivi.contains("#nimi:")) {
                    uusiHuoneenNimi = tarkastettavaRivi.substring(11, tarkastettavaRivi.length() -1);
                }
                else if (tarkastettavaRivi.contains("#alue:")) {
                    uusiHuoneenAlue = tarkastettavaRivi.substring(11, tarkastettavaRivi.length() -1);
                }
                else if (tarkastettavaRivi.contains("#tausta:")) {
                    uusiHuoneenTaustanPolku = tarkastettavaRivi.substring(13, tarkastettavaRivi.length() -1);
                }
                else if (tarkastettavaRivi.contains("#musa:")) {
                    uusiMusa = tarkastettavaRivi.substring(11, tarkastettavaRivi.length() -1);
                }

                else if (tarkastettavaRivi.contains("#warp_vasen:")) {
                    try {
                        uusiWarpVasenHuoneId = Integer.parseInt(tarkastettavaRivi.substring(17, tarkastettavaRivi.length() -1));
                        uusiWarpVasen = true;
                    }
                    catch (NumberFormatException e) {
                        uusiWarpVasen = false;
                    }
                    catch (StringIndexOutOfBoundsException e) {
                        uusiWarpVasen = false;
                    }
                }
                else if (tarkastettavaRivi.contains("#warp_oikea:")) {
                    try {
                        uusiWarpOikeaHuoneId = Integer.parseInt(tarkastettavaRivi.substring(17, tarkastettavaRivi.length() -1));
                        uusiWarpOikea = true;
                    }
                    catch (NumberFormatException e) {
                        uusiWarpOikea = false;
                    }
                    catch (StringIndexOutOfBoundsException e) {
                        uusiWarpOikea = false;
                    }
                }
                else if (tarkastettavaRivi.contains("#warp_alas:")) {
                    try {
                        uusiWarpAlasHuoneId = Integer.parseInt(tarkastettavaRivi.substring(16, tarkastettavaRivi.length() -1));
                        uusiWarpAlas = true;
                    }
                    catch (NumberFormatException e) {
                        uusiWarpAlas = false;
                    }
                    catch (StringIndexOutOfBoundsException e) {
                        uusiWarpAlas = false;
                    }
                }
                else if (tarkastettavaRivi.contains("#warp_ylös:")) {
                    try {
                        uusiWarpYlösHuoneId = Integer.parseInt(tarkastettavaRivi.substring(16, tarkastettavaRivi.length() -1));
                        uusiWarpYlös = true;
                    }
                    catch (NumberFormatException e) {
                        uusiWarpYlös = false;
                    }
                    catch (StringIndexOutOfBoundsException e) {
                        uusiWarpYlös = false;
                    }
                }
                else if (tarkastettavaRivi.contains("#tarina:")) {
                    try {
                        uusiHuoneenTarinanTunniste = tarkastettavaRivi.substring(13, tarkastettavaRivi.length() -1);
                        if (uusiHuoneenTarinanTunniste == null || uusiHuoneenTarinanTunniste == "") {
                            uusiHuoneenTarinanTunniste = null;
                        }
                    }
                    catch (IndexOutOfBoundsException e) {
                        uusiHuoneenTarinanTunniste = null;
                    }
                }
                else if (tarkastettavaRivi.contains("#tavoite:")) {
                    try {
                        uusiHuoneenVaadittuTavoite = tarkastettavaRivi.substring(14, tarkastettavaRivi.length() -1);
                        if (uusiHuoneenVaadittuTavoite == null || uusiHuoneenVaadittuTavoite == "") {
                            uusiHuoneenVaadittuTavoite = null;
                        }
                    }
                    catch (IndexOutOfBoundsException e) {
                        uusiHuoneenVaadittuTavoite = null;
                    }
                }

                if (tarkastettavaRivi.contains("#kenttä:")) {
                    if (tarkastettavaRivi.contains("{")) {
                        tarkastettavaRivi = sc.nextLine();
                        rivejäTarkastettu++;
                        while (!tarkastettavaRivi.contains("}")) {
                            luotavaObjekti = "";
                            luotavanObjektinX = 0;
                            luotavanObjektinY = 0;
                            if (tarkastettavaRivi.startsWith("        ")) {
                                if (luotavanObjektinOminaisuusLista.size() > 0) luotavanObjektinOminaisuusLista.clear();
                                if (tarkastettavaRivi.contains("_")) {
                                    luotavaObjekti = tarkastettavaRivi.substring(8, tarkastettavaRivi.indexOf("_"));
                                    int xAlkuIndeksi = tarkastettavaRivi.indexOf("_") +1;
                                    int xLoppuIndeksi = tarkastettavaRivi.indexOf("_", xAlkuIndeksi);
                                    luotavanObjektinX = Integer.parseInt(tarkastettavaRivi.substring(xAlkuIndeksi, xLoppuIndeksi));
                                    int yAlkuIndeksi = xLoppuIndeksi +1;
                                    int yLoppuIndeksi = tarkastettavaRivi.indexOf("+", yAlkuIndeksi);
                                    if (yLoppuIndeksi == -1) {
                                        yLoppuIndeksi = tarkastettavaRivi.indexOf(",", yAlkuIndeksi);
                                        if (yLoppuIndeksi == -1) {
                                            yLoppuIndeksi = tarkastettavaRivi.indexOf(";", yAlkuIndeksi);
                                        }
                                    }
                                    luotavanObjektinY = Integer.parseInt(tarkastettavaRivi.substring(yAlkuIndeksi, yLoppuIndeksi));
                                    if (tarkastettavaRivi.contains("+ominaisuudet:")) {
                                        String ominaisuudetMerkkijonona = tarkastettavaRivi.substring(tarkastettavaRivi.indexOf("[") +1, tarkastettavaRivi.indexOf("]"));
                                        for (int i = 0; i < tarkastettavaRivi.length()-1; i++) {
                                            if (tarkastettavaRivi.charAt(i) == ']') {
                                                break;
                                            }
                                        }
                                        String[] ominaisuudetArray = ominaisuudetMerkkijonona.split(",");
                                        for (String ominaisuus : ominaisuudetArray) luotavanObjektinOminaisuusLista.add(ominaisuus);
                                        uusiObjektiLista.add(luoObjektiTiedoilla(luotavaObjekti, luotavanObjektinX, luotavanObjektinY, true, luotavanObjektinOminaisuusLista));
                                    }
                                    else {
                                        uusiObjektiLista.add(luoObjektiTiedoilla(luotavaObjekti, luotavanObjektinX, luotavanObjektinY, false, null));
                                    }
                                }
                                else {
                                    System.out.println("virheellinen objekti: " + tarkastettavaRivi);
                                }
                            }
                            if (sc.hasNextLine()) {
                                tarkastettavaRivi = sc.nextLine();
                                rivejäTarkastettu++;
                            }
                            else {
                                break;
                            }
                        }
                    }
                }
                else if (tarkastettavaRivi.contains("#maasto:")) {
                    if (tarkastettavaRivi.contains("{")) {
                        tarkastettavaRivi = sc.nextLine();
                        rivejäTarkastettu++;
                        while (!tarkastettavaRivi.contains("}")) {
                            luotavaMaasto = "";
                            luotavanMaastonX = 0;
                            luotavanMaastonY = 0;
                            if (tarkastettavaRivi.startsWith("        ")) {
                                if (luotavanMaastonOminaisuusLista.size() > 0) luotavanMaastonOminaisuusLista.clear();
                                if (tarkastettavaRivi.contains("_")) {
                                    luotavaMaasto = tarkastettavaRivi.substring(8, tarkastettavaRivi.indexOf("_"));
                                    int xAlkuIndeksi = tarkastettavaRivi.indexOf("_") +1;
                                    int xLoppuIndeksi = tarkastettavaRivi.indexOf("_", xAlkuIndeksi);
                                    luotavanMaastonX = Integer.parseInt(tarkastettavaRivi.substring(xAlkuIndeksi, xLoppuIndeksi));
                                    int yAlkuIndeksi = xLoppuIndeksi +1;
                                    int yLoppuIndeksi = tarkastettavaRivi.indexOf("+", yAlkuIndeksi);
                                    if (yLoppuIndeksi == -1) {
                                        yLoppuIndeksi = tarkastettavaRivi.indexOf(",", yAlkuIndeksi);
                                        if (yLoppuIndeksi == -1) {
                                            yLoppuIndeksi = tarkastettavaRivi.indexOf(";", yAlkuIndeksi);
                                        }
                                    }
                                    luotavanMaastonY = Integer.parseInt(tarkastettavaRivi.substring(yAlkuIndeksi, yLoppuIndeksi));
                                    if (tarkastettavaRivi.contains("+ominaisuudet:")) {
                                        String ominaisuudetMerkkijonona = tarkastettavaRivi.substring(tarkastettavaRivi.indexOf("[") +1, tarkastettavaRivi.indexOf("]"));
                                        for (int i = 0; i < tarkastettavaRivi.length()-1; i++) {
                                            if (tarkastettavaRivi.charAt(i) == ']') {
                                                break;
                                            }
                                        }
                                        String[] ominaisuudetArray = ominaisuudetMerkkijonona.split(",");
                                        for (String ominaisuus : ominaisuudetArray) luotavanMaastonOminaisuusLista.add(ominaisuus);
                                        uusiMaastoLista.add(luoMaastoTiedoilla(luotavaMaasto, luotavanMaastonX, luotavanMaastonY, true, luotavanMaastonOminaisuusLista));
                                    }
                                    else {
                                        uusiMaastoLista.add(luoMaastoTiedoilla(luotavaMaasto, luotavanMaastonX, luotavanMaastonY, false, null));
                                    }
                                }
                                else {
                                    System.out.println("virheellinen tile: " + tarkastettavaRivi);
                                }
                            }
                            if (sc.hasNextLine()) {
                                tarkastettavaRivi = sc.nextLine();
                                rivejäTarkastettu++;
                            }
                            else {
                                break;
                            }
                        }
                    }
                }
                else if (tarkastettavaRivi.contains("#npc:")) {
                    if (tarkastettavaRivi.contains("{")) {
                        tarkastettavaRivi = sc.nextLine();
                        rivejäTarkastettu++;
                        while (!tarkastettavaRivi.contains("}")) {
                            luotavaNPC = "";
                            luotavanNPCnX = 0;
                            luotavanNPCnY = 0;
                            if (tarkastettavaRivi.startsWith("        ")) {
                                if (luotavanNPCnOminaisuusLista.size() > 0) luotavanNPCnOminaisuusLista.clear();
                                if (tarkastettavaRivi.contains("_")) {
                                    luotavaNPC = tarkastettavaRivi.substring(8, tarkastettavaRivi.indexOf("_"));
                                    int xAlkuIndeksi = tarkastettavaRivi.indexOf("_") +1;
                                    int xLoppuIndeksi = tarkastettavaRivi.indexOf("_", xAlkuIndeksi);
                                    luotavanNPCnX = Integer.parseInt(tarkastettavaRivi.substring(xAlkuIndeksi, xLoppuIndeksi));
                                    int yAlkuIndeksi = xLoppuIndeksi +1;
                                    int yLoppuIndeksi = tarkastettavaRivi.indexOf("+", yAlkuIndeksi);
                                    if (yLoppuIndeksi == -1) {
                                        yLoppuIndeksi = tarkastettavaRivi.indexOf(",", yAlkuIndeksi);
                                        if (yLoppuIndeksi == -1) {
                                            yLoppuIndeksi = tarkastettavaRivi.indexOf(";", yAlkuIndeksi);
                                        }
                                    }
                                    luotavanNPCnY = Integer.parseInt(tarkastettavaRivi.substring(yAlkuIndeksi, yLoppuIndeksi));
                                    if (tarkastettavaRivi.contains("+ominaisuudet:")) {
                                        String ominaisuudetMerkkijonona = tarkastettavaRivi.substring(tarkastettavaRivi.indexOf("[") +1, tarkastettavaRivi.indexOf("]"));
                                        for (int i = 0; i < tarkastettavaRivi.length()-1; i++) {
                                            if (tarkastettavaRivi.charAt(i) == ']') {
                                                break;
                                            }
                                        }
                                        String[] ominaisuudetArray = ominaisuudetMerkkijonona.split(",");
                                        for (String ominaisuus : ominaisuudetArray) luotavanNPCnOminaisuusLista.add(ominaisuus);
                                        uusiNPCLista.add(luoNPCTiedoilla(luotavaNPC, luotavanNPCnX, luotavanNPCnY, true, luotavanNPCnOminaisuusLista));
                                    }
                                    else {
                                        uusiNPCLista.add(luoNPCTiedoilla(luotavaNPC, luotavanNPCnX, luotavanNPCnY, false, null));
                                    }
                                }
                                else {
                                    System.out.println("virheellinen entity: " + tarkastettavaRivi);
                                }
                            }
                            if (sc.hasNextLine()) {
                                tarkastettavaRivi = sc.nextLine();
                                rivejäTarkastettu++;
                            }
                            else {
                                break;
                            }
                        }
                    }
                }
            }
            Huone huone = new Huone(uusiHuoneenId, uusiHuoneenKoko, uusiHuoneenNimi, uusiHuoneenTaustanPolku, uusiHuoneenAlue, uusiObjektiLista, uusiMaastoLista, uusiNPCLista, uusiMusa, uusiHuoneenTarinanTunniste, uusiHuoneenVaadittuTavoite);
            huone.päivitäReunawarppienTiedot(uusiWarpVasen, uusiWarpVasenHuoneId, uusiWarpOikea, uusiWarpOikeaHuoneId, uusiWarpAlas, uusiWarpAlasHuoneId, uusiWarpYlös, uusiWarpYlösHuoneId);
            uusiObjektiLista.clear();
            uusiMaastoLista.clear();
            uusiNPCLista.clear();
            uusiWarpVasen = false;
            uusiWarpOikea = false;
            uusiWarpAlas = false;
            uusiWarpYlös = false;
            sc.close();
            return huone;
        }
        catch (Exception e) {
            e.printStackTrace();
            rivejäTarkastettu += 2;
            String virheViesti = "";
            virheViesti += ("Virheellinen rivi: " + rivejäTarkastettu + "\n\n");
            virheViesti += ("huone: " + uusiHuoneenId + "\n");
            virheViesti += ("nimi: " + uusiHuoneenNimi + "\n");
            virheViesti += ("alue: " + uusiHuoneenAlue + "\n\n");
            virheViesti += ("Virhe on todennäköisesti jossakin näistä: " + "\n");
            virheViesti += ("viimeisin ladattu objekti: " + luotavaObjekti + "\n");
            virheViesti += ("objektin X: " + luotavanObjektinX + "\n");
            virheViesti += ("objektin Y: " + luotavanObjektinY + "\n");
            virheViesti += ("viimeisin ladattu maasto: " + luotavaMaasto + "\n");
            virheViesti += ("maaston X: " + luotavanMaastonX + "\n");
            virheViesti += ("maaston Y: " + luotavanMaastonY + "\n");
            virheViesti += ("viimeisin ladattu npc: " + luotavaNPC + "\n");
            virheViesti += ("npc:n X: " + luotavanNPCnX + "\n");
            virheViesti += ("npc:n Y: " + luotavanNPCnY + "\n\n");
            virheViesti += ("^^Tyhjä, 0, 0 -> todennäköinen virhe");
            System.out.println(virheViesti);
            DialogiIkkunat.viestiIkkuna("Virhe ladatessa tiedostoa.", "Tiedostossa on virheellinen asettelu eikä kaikkia elementtejä voitu ladata.\nTämä johtuu todennäköisesti siitä, että tiedostoa on muokattu muuten kuin pelinsisäisellä editorilla tai tiedosto on yhteensopimaton nykyisen pelin/editorin version kanssa.\n\n" + virheViesti, "ok", "error", false);
            return null;
        }
    }
    
    public static String luoMerkkijonoHuoneesta(HashMap<Integer, Huone> huoneKartta, int id) {
        String kokoTiedostoMerkkijonona = "";
        kokoTiedostoMerkkijonona += "<KEIMO>\n\n";
        String huoneetMerkkijonoina = "";
        huoneetMerkkijonoina = "";
        huoneetMerkkijonoina += "Huone " + huoneKartta.get(id).annaId() + ":" + "\n    ";
        huoneetMerkkijonoina += "#koko: " + huoneKartta.get(id).annaKoko() + ";" + "\n    ";
        huoneetMerkkijonoina += "#nimi: " + huoneKartta.get(id).annaNimi() + ";" + "\n    ";
        huoneetMerkkijonoina += "#alue: " + huoneKartta.get(id).annaAlue() + ";" + "\n    ";
        huoneetMerkkijonoina += "#tausta: " + huoneKartta.get(id).annaTaustanPolku() + ";" + "\n    ";
        huoneetMerkkijonoina += "#musa: " + huoneKartta.get(id).annaHuoneenMusa() + ";" + "\n    ";

        if (huoneKartta.get(id).annaReunaWarppiTiedot(Suunta.VASEN)) {
            huoneetMerkkijonoina += "#warp_vasen: " + huoneKartta.get(id).annaReunaWarpinKohdeId(Suunta.VASEN) + ";" + "\n    ";
        }
        else {
            huoneetMerkkijonoina += "#warp_vasen: " + ";" + "\n    ";
        }
        if (huoneKartta.get(id).annaReunaWarppiTiedot(Suunta.OIKEA)) {
            huoneetMerkkijonoina += "#warp_oikea: " + huoneKartta.get(id).annaReunaWarpinKohdeId(Suunta.OIKEA) + ";" + "\n    ";
        }
        else {
            huoneetMerkkijonoina += "#warp_oikea: " + ";" + "\n    ";
        }
        if (huoneKartta.get(id).annaReunaWarppiTiedot(Suunta.ALAS)) {
            huoneetMerkkijonoina += "#warp_alas: " + huoneKartta.get(id).annaReunaWarpinKohdeId(Suunta.ALAS) + ";" + "\n    ";
        }
        else {
            huoneetMerkkijonoina += "#warp_alas: " + ";" + "\n    ";
        }
        if (huoneKartta.get(id).annaReunaWarppiTiedot(Suunta.YLÖS)) {
            huoneetMerkkijonoina += "#warp_ylös: " + huoneKartta.get(id).annaReunaWarpinKohdeId(Suunta.YLÖS) + ";" + "\n    ";
        }
        else {
            huoneetMerkkijonoina += "#warp_ylös: " + ";" + "\n    ";
        }

        if (huoneKartta.get(id).annaTarinaRuudunLataus()) {
            huoneetMerkkijonoina += "#tarina: " + huoneKartta.get(id).annaTarinaRuudunTunniste() + ";" + "\n    ";
        }
        else {
            huoneetMerkkijonoina += "#tarina: " + ";" + "\n    ";
        }
        if (huoneKartta.get(id).annaTavoiteVaatimus()) {
            huoneetMerkkijonoina += "#tavoite: " + huoneKartta.get(id).annaVaaditunTavoitteenTunniste() + ";" + "\n    ";
        }
        else {
            huoneetMerkkijonoina += "#tavoite: " + ";" + "\n    ";
        }

        try {
            huoneetMerkkijonoina += "#kenttä: " + "{\n";
            for (KenttäKohde[] kk : huoneKartta.get(id).annaHuoneenKenttäSisältö()) {
                for (KenttäKohde k : kk) {
                    if (k != null) {
                        huoneetMerkkijonoina += "        " + k.annaNimi() + "_" + k.annaSijX() + "_" + k.annaSijY();
                        if (k.annaLisäOminaisuudet().size() > 0) {
                            huoneetMerkkijonoina += "+ominaisuudet:[";
                            for (String s : k.annaLisäOminaisuudet()) {
                                huoneetMerkkijonoina += s + ",";
                            }
                            huoneetMerkkijonoina = huoneetMerkkijonoina.substring(0, huoneetMerkkijonoina.length()-1);
                            huoneetMerkkijonoina += "]";
                        }
                        huoneetMerkkijonoina += ",\n";
                    }
                }
            }
            if (huoneetMerkkijonoina.charAt(huoneetMerkkijonoina.length()-2 ) != '{' && huoneetMerkkijonoina.charAt(huoneetMerkkijonoina.length()-1 ) != '{') {
                huoneetMerkkijonoina = huoneetMerkkijonoina.substring(0, huoneetMerkkijonoina.length()-2);
                huoneetMerkkijonoina +=";\n";
            }
            huoneetMerkkijonoina += "    }\n    ";
        }
        catch (NullPointerException e) {
            DialogiIkkunat.viestiIkkuna("Virhe tallentaessa objekteja", "Ei voitu tallentaa objekteja.\n\nNull pointer Exception\n\nTämä voi tapahtua, jos olet ladannut vanhentuneen kst-tiedoston editoriin.", "ok", "error", false);
            huoneetMerkkijonoina += "\n    }\n";
        }

        try {
            huoneetMerkkijonoina += "#maasto: " + "{\n";
            for (Maasto[] mm : huoneKartta.get(id).annaHuoneenMaastoSisältö()) {
                for (Maasto m : mm) {
                    if (m != null) {
                        huoneetMerkkijonoina += "        " + m.annaNimi() + "_" + m.annaSijX() + "_" + m.annaSijY();
                        if (m.annaLisäOminaisuudet().size() > 0) {
                            huoneetMerkkijonoina += "+ominaisuudet:[";
                            for (String s : m.annaLisäOminaisuudet()) {
                                huoneetMerkkijonoina += s + ",";
                            }
                            huoneetMerkkijonoina = huoneetMerkkijonoina.substring(0, huoneetMerkkijonoina.length()-1);
                            huoneetMerkkijonoina += "]";
                        }
                        huoneetMerkkijonoina += ",\n";
                    }
                }
            }
            if (huoneetMerkkijonoina.charAt(huoneetMerkkijonoina.length()-2 ) != '{' && huoneetMerkkijonoina.charAt(huoneetMerkkijonoina.length()-1 ) != '{') {
                huoneetMerkkijonoina = huoneetMerkkijonoina.substring(0, huoneetMerkkijonoina.length()-2);
                huoneetMerkkijonoina +=";\n";
            }
            huoneetMerkkijonoina += "    }\n    ";
        }
        catch (NullPointerException e) {
            DialogiIkkunat.viestiIkkuna("Virhe tallentaessa maastoa", "Ei voitu tallentaa maastoa.\n\nNull pointer Exception\n\nTämä voi tapahtua, jos olet ladannut vanhentuneen kst-tiedoston editoriin.", "ok", "error", false);
            huoneetMerkkijonoina += "\n    }\n";
        }

        try {
            huoneetMerkkijonoina += "#npc: " + "{\n";
            for (Entity[] nn : huoneKartta.get(id).annaHuoneenNPCSisältö()) {
                for (Entity n : nn) {
                    if (n != null) {
                        if (n.onkoMääritettySijainti()) {
                            huoneetMerkkijonoina += "        " + n.annaNimi() + "_" + n.annaSijX() + "_" + n.annaSijY();
                        }
                        else {
                            huoneetMerkkijonoina += "        " + n.annaNimi();
                        }
                        if (n.annaLisäOminaisuudet().size() > 0) {
                            huoneetMerkkijonoina += "+ominaisuudet:[";
                            for (String s : n.annaLisäOminaisuudet()) {
                                huoneetMerkkijonoina += s + ",";
                            }
                            huoneetMerkkijonoina = huoneetMerkkijonoina.substring(0, huoneetMerkkijonoina.length()-1);
                            huoneetMerkkijonoina += "]";
                        }
                        huoneetMerkkijonoina += ",\n";
                    }
                }
            }
            if (huoneetMerkkijonoina.charAt(huoneetMerkkijonoina.length()-2 ) != '{' && huoneetMerkkijonoina.charAt(huoneetMerkkijonoina.length()-1 ) != '{') {
                huoneetMerkkijonoina = huoneetMerkkijonoina.substring(0, huoneetMerkkijonoina.length()-2);
                huoneetMerkkijonoina +=";\n";
            }

            huoneetMerkkijonoina += "    }\n";
        }
        catch (NullPointerException e) {
            DialogiIkkunat.viestiIkkuna("Virhe tallentaessa entityjä", "Ei voitu tallentaa entityjä.\n\nNull pointer Exception\n\nTämä voi tapahtua, jos olet ladannut vanhentuneen kst-tiedoston editoriin.", "ok", "error", false);
            huoneetMerkkijonoina += "\n    }\n";
        }

        kokoTiedostoMerkkijonona += huoneetMerkkijonoina;
        kokoTiedostoMerkkijonona += "/Huone" + "\n";

        kokoTiedostoMerkkijonona += "\n</KEIMO>";
        return kokoTiedostoMerkkijonona;
    }

    private static KenttäKohde luoObjektiTiedoilla(String objektinNimi, int sijX, int sijY, boolean lisäOminaisuudet, ArrayList<String> ominaisuusLista) {
        return KenttäKohde.luoObjektiTiedoilla(objektinNimi, sijX, sijY, ominaisuusLista);
    }

    private static Maasto luoMaastoTiedoilla(String maastonNimi, int sijX, int sijY, boolean lisäOminaisuudet, ArrayList<String> ominaisuusLista) {
        return Maasto.luoMaastoTiedoilla(maastonNimi, sijX, sijY, ominaisuusLista);
    }

    private static Entity luoNPCTiedoilla(String npcnNimi, int sijX, int sijY, boolean lisäOminaisuudet, ArrayList<String> ominaisuusLista) {
        return Entity.luoEntityTiedoilla(npcnNimi, sijX, sijY, ominaisuusLista);
    }
}
