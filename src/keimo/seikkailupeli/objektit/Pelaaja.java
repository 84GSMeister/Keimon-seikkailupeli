package keimo.seikkailupeli.objektit;

import keimo.keimoengine.collision.Neliö;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.gui.hud.OstosLista;
import keimo.seikkailupeli.liikkuminen.*;
import keimo.seikkailupeli.objektit.entityt.npc.Vihollinen;
import keimo.seikkailupeli.objektit.kenttäkohteet.*;
import keimo.seikkailupeli.objektit.kenttäkohteet.esine.*;
import keimo.seikkailupeli.objektit.maastot.Maasto;
import keimo.seikkailupeli.toiminnot.Dialogit;
import keimo.seikkailupeli.äänet.Äänet;

import java.util.ArrayList;
import java.util.Random;

public class Pelaaja implements Suunnallinen {
    
    public static final Esine[] esineet = new Esine[6];
    static int valittuEsine = 0;
    public static int sijX;
    public static int sijY;
    public static int alkuHuone;
    public static int alkuSijX;
    public static int alkuSijY;
    public static int pelaajanKokoPx = 64;
    public static final Neliö hitbox = new Neliö(0, 0, 64, 64);
    public static int hp;
    public static double raha;
    public static int kuparit;
    public static int syödytRuoat;
    public static int nopeus;
    public static int vakionopeus = 8;
    public static int kuolemattomuusAika;
    public static int reaktioAika;
    public static int hyökkäysAika;
    public static int käyttöViive;
    public static Ase käytettyAse;
    public static boolean vihollisenKohdalla = false;
    public static Vihollinen vihollinenKohdalla;
    public static Vihollinen viimeisinOsunutVihollinen;
    public static ArrayList<Esine> ostosKori = new ArrayList<Esine>();
    public static double ostostenHintaYhteensä;
    public static float känninVoimakkuusFloat;
    public static int känniKuolemattomuus;
    public static boolean pelaajaLiikkuu = false;
    public static boolean noclip = false;
    public static boolean ohitaTavoitteet = false;
    public static boolean loputonRaha = false;
    public static boolean vapaaWarp = false;
    public static Suunta suunta;
    private static Random random = new Random();

    /**
     * Valitse tila, jonka mukaan kuvake valitaan grafiikkasäikeessä sekä
     * @param parannus kasvata hp:ta
     */

    public static void syöRuoka(int parannus) {
        paranna(parannus);
        syödytRuoat++;
        switch (syödytRuoat) {
            case 0:
                keimonKylläisyys = KeimonKylläisyys.LAIHA;
                break;
            case 1:
                keimonKylläisyys = KeimonKylläisyys.NORMAALI;
                break;
            case 2:
                keimonKylläisyys = KeimonKylläisyys.LIHAVA;
                break;
            case 3:
                keimonKylläisyys = KeimonKylläisyys.ERITTÄIN_LIHAVA;
                break;
            case 4:
                keimonKylläisyys = KeimonKylläisyys.YLENSYÖNTI;
                break;
            default:
                keimonKylläisyys = KeimonKylläisyys.LAIHA;
                break;
        }
    }

    public static void nollaaKylläisyys() {
        keimonKylläisyys = KeimonKylläisyys.LAIHA;
        syödytRuoat = 0;
    }

    /**
     * Siirrä pelaajan hitboxia nopeuden verran (pikseleissä) valittuun suuntaan.
     * Sen jälkeen päivitä pelaajan sijainti pelikentällä (tile) vastaamaan hitboxin keskipistettä lähinnä olevaa ruutua.
     * @param liikkuminen
     * @return siirtyikö pelaaja (valitussa suunnassa ei este tai kentän reuna)
     */

    static boolean siirry(Liikkuminen liikkuminen) {
        boolean pelaajaSiirtyi = false;
        float vinoNopeus = (float)(nopeus/Math.sqrt(2));
        if (liikkuminen instanceof LiikkuminenVasemmalle) {
            if ((int)hitbox.getMinX() > Peli.kentänAlaraja) {
                hitbox.setLocation((int)hitbox.getMinX() - nopeus, (int)hitbox.getMinY());
                pelaajaSiirtyi = true;
            }
        }
        else if (liikkuminen instanceof LiikkuminenOikealle) {
            if ((int)hitbox.getMaxX() < Peli.kentänKoko * pelaajanKokoPx) {
                hitbox.setLocation((int)hitbox.getMinX() + nopeus, (int)hitbox.getMinY());
                pelaajaSiirtyi = true;
            }
        }
        else if (liikkuminen instanceof LiikkuminenYlös) {
            if ((int)hitbox.getMinY() > Peli.kentänAlaraja) {
                hitbox.setLocation((int)hitbox.getMinX(), (int)hitbox.getMinY() - nopeus);
                pelaajaSiirtyi = true;
            }
        }
        else if (liikkuminen instanceof LiikkuminenAlas) {
            if ((int)hitbox.getMaxY() < Peli.kentänKoko * pelaajanKokoPx) {
                hitbox.setLocation((int)hitbox.getMinX(), (int)hitbox.getMinY() + nopeus);
                pelaajaSiirtyi = true;
            }
        }
        else if (liikkuminen instanceof LiikkuminenYläVasemmalle) {
            if ((int)hitbox.getMinX() > Peli.kentänAlaraja && (int)hitbox.getMinY() > Peli.kentänAlaraja) {
                hitbox.setLocation((int)(hitbox.getMinX() - vinoNopeus), (int)(hitbox.getMinY() - vinoNopeus));
                pelaajaSiirtyi = true;
            }
            else if ((int)hitbox.getMinX() > Peli.kentänAlaraja) {
                hitbox.setLocation((int)(hitbox.getMinX() - vinoNopeus), (int)hitbox.getY());
                pelaajaSiirtyi = true;
            }
            else if ((int)hitbox.getMinY() > Peli.kentänAlaraja) {
                hitbox.setLocation((int)hitbox.getX(), (int)(hitbox.getMinY() - vinoNopeus));
                pelaajaSiirtyi = true;
            }
        }
        else if (liikkuminen instanceof LiikkuminenYläOikealle) {
            if ((int)hitbox.getMaxX() < Peli.kentänKoko * pelaajanKokoPx && (int)hitbox.getMinY() > Peli.kentänAlaraja) {
                hitbox.setLocation((int)(hitbox.getMinX() + vinoNopeus), (int)(hitbox.getMinY() - vinoNopeus));
                pelaajaSiirtyi = true;
            }
            else if ((int)hitbox.getMaxX() < Peli.kentänKoko * pelaajanKokoPx) {
                hitbox.setLocation((int)(hitbox.getMinX() + vinoNopeus), (int)hitbox.getY());
                pelaajaSiirtyi = true;
            }
            else if ((int)hitbox.getMinY() > Peli.kentänAlaraja) {
                hitbox.setLocation((int)hitbox.getX(), (int)(hitbox.getMinY() - vinoNopeus));
                pelaajaSiirtyi = true;
            }
        }
        else if (liikkuminen instanceof LiikkuminenAlaVasemmalle) {
            if ((int)hitbox.getMinX() > Peli.kentänAlaraja && (int)hitbox.getMaxY() < Peli.kentänKoko * pelaajanKokoPx) {
                hitbox.setLocation((int)(hitbox.getMinX() - vinoNopeus), (int)(hitbox.getMinY() + vinoNopeus));
                pelaajaSiirtyi = true;
            }
            else if ((int)hitbox.getMinX() > Peli.kentänAlaraja) {
                hitbox.setLocation((int)(hitbox.getMinX() - vinoNopeus), (int)hitbox.getY());
                pelaajaSiirtyi = true;
            }
            else if ((int)hitbox.getMaxY() < Peli.kentänKoko * pelaajanKokoPx) {
                hitbox.setLocation((int)hitbox.getX(), (int)(hitbox.getMinY() + vinoNopeus));
                pelaajaSiirtyi = true;
            }
        }
        else if (liikkuminen instanceof LiikkuminenAlaOikealle) {
            if ((int)hitbox.getMaxX() < Peli.kentänKoko * pelaajanKokoPx && (int)hitbox.getMaxY() < Peli.kentänKoko * pelaajanKokoPx) {
                hitbox.setLocation((int)(hitbox.getMinX() + vinoNopeus), (int)(hitbox.getMinY() + vinoNopeus));
                pelaajaSiirtyi = true;
            }
            else if ((int)hitbox.getMaxX() < Peli.kentänKoko * pelaajanKokoPx) {
                hitbox.setLocation((int)(hitbox.getMinX() + vinoNopeus), (int)hitbox.getY());
                pelaajaSiirtyi = true;
            }
            else if ((int)hitbox.getMaxY() < Peli.kentänKoko * pelaajanKokoPx) {
                hitbox.setLocation((int)hitbox.getX(), (int)(hitbox.getMinY() + vinoNopeus));
                pelaajaSiirtyi = true;
            }
        }
        sijX = (int)hitbox.getCenterX() / pelaajanKokoPx;
        sijY = (int)hitbox.getCenterY() / pelaajanKokoPx;
        return pelaajaSiirtyi;
    }

    private static boolean siirry(Suunta suunta) {
        switch (suunta) {
            case VASEN: return siirry(new LiikkuminenVasemmalle());
            case OIKEA: return siirry(new LiikkuminenOikealle());
            case YLÖS: return siirry(new LiikkuminenYlös());
            case ALAS: return siirry(new LiikkuminenAlas());
            case YLÄVASEN: return siirry(new LiikkuminenYläVasemmalle());
            case YLÄOIKEA: return siirry(new LiikkuminenYläOikealle());
            case ALAVASEN: return siirry(new LiikkuminenAlaVasemmalle());
            case ALAOIKEA: return siirry(new LiikkuminenAlaOikealle());
            case null, default: return false;
        }
    }

    /**
     * Tarkista, voiko valittuun suuntaan liikkua
     * Jos voi, kutsu siirry() -metodia
     * Tätä metodia toistetaan niin kauan, kun jokin nuolinäppäin on pohjassa
     * @param suunta liikkeen suunta
     * @return siirtyikö pelaaja (valitussa suunnassa ei este tai kentän reuna)
     */
    public static boolean kokeileLiikkumista(Suunta suunta) {
        return kokeileLiikkumista(suunta, true);
    }

    /**
     * Tarkista, voiko valittuun suuntaan liikkua
     * Jos voi, kutsu siirry() -metodia
     * Tätä metodia toistetaan niin kauan, kun jokin nuolinäppäin on pohjassa
     * @param suunta liikkeen suunta (jokin 8 suunnasta)
     * @param känniLiike lisää liikkeeseen satunnaista poikittaista hajontaa (simuloi kännissä liikkumista)
     * @return siirtyikö pelaaja (valitussa suunnassa ei este tai kentän reuna)
     */
    public static boolean kokeileLiikkumista(Suunta suunta, boolean känniLiike) {
        try {
            if (noclip) return siirry(suunta);
            else {
                switch (keimonState) {
                    case JUOKSU -> {
                        Neliö vasenTarkistus = new Neliö(56, 56);
                        Neliö oikeaTarkistus = new Neliö(56, 56);
                        Neliö yläTarkistus = new Neliö(56, 56);
                        Neliö alaTarkistus = new Neliö(56, 56);
                        vasenTarkistus.setLocation(hitbox.x -nopeus, hitbox.y);
                        oikeaTarkistus.setLocation(hitbox.x +nopeus, hitbox.y);
                        yläTarkistus.setLocation(hitbox.x, hitbox.y -nopeus);
                        alaTarkistus.setLocation(hitbox.x, hitbox.y +nopeus);
                        int tarkistusEtäisyys = 2;
                        boolean voiLiikkuaVasen = true;
                        boolean voiLiikkuaOikea = true;
                        boolean voiLiikkuaYlös = true;
                        boolean voiLiikkuaAlas = true;
                        float harhaliikkeenTodennäköisyys = känninVoimakkuusFloat/6 - 0.3f;
                        for (int x = -tarkistusEtäisyys; x <= tarkistusEtäisyys; x++) {
                            for (int y = -tarkistusEtäisyys; y <= tarkistusEtäisyys; y++) {
                                if (sijX+x >= 0 && sijX+x < Peli.annaMaastoKenttä().length && sijY+y >= 0 && sijY+y < Peli.annaMaastoKenttä().length) {
                                    if (Peli.annaMaastoKenttä()[sijX+x][sijY+y] != null) {
                                        Maasto m = Peli.annaMaastoKenttä()[sijX+x][sijY+y];
                                        if (m.estääköLiikkumisen(suunta)) {
                                            if (Peli.annaMaastoKenttä()[sijX][sijY] != null) {
                                                Neliö tileHitbox = Peli.annaMaastoKenttä()[sijX][sijY].annaHitbox();
                                                if (vasenTarkistus.intersects(m.hitbox)) {
                                                    if (suunta == Suunta.VASEN || suunta == Suunta.YLÄVASEN || suunta == Suunta.ALAVASEN || harhaliikkeenTodennäköisyys > 0) {
                                                        while (hitbox.getCenterX() > tileHitbox.getCenterX()) hitbox.x--;
                                                        voiLiikkuaVasen = false;
                                                    }
                                                }
                                                if (oikeaTarkistus.intersects(m.hitbox)) {
                                                    if (suunta == Suunta.OIKEA || suunta == Suunta.YLÄOIKEA || suunta == Suunta.ALAOIKEA || harhaliikkeenTodennäköisyys > 0) {
                                                        while (hitbox.getCenterX() < tileHitbox.getCenterX()) hitbox.x++;
                                                        voiLiikkuaOikea = false;
                                                    }
                                                }
                                                if (yläTarkistus.intersects(m.hitbox)) {
                                                    if (suunta == Suunta.YLÖS || suunta == Suunta.YLÄVASEN || suunta == Suunta.YLÄOIKEA || harhaliikkeenTodennäköisyys > 0) {
                                                        while (hitbox.getCenterY() > tileHitbox.getCenterY()) hitbox.y--;
                                                        voiLiikkuaYlös = false;
                                                    }
                                                }
                                                if (alaTarkistus.intersects(m.hitbox)) {
                                                    if (suunta == Suunta.ALAS || suunta == Suunta.ALAVASEN || suunta == Suunta.ALAOIKEA || harhaliikkeenTodennäköisyys > 0) {
                                                        while (hitbox.getCenterY() < tileHitbox.getCenterY()) hitbox.y++;
                                                        voiLiikkuaAlas = false;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        for (int x = -tarkistusEtäisyys; x <= tarkistusEtäisyys; x++) {
                            for (int y = -tarkistusEtäisyys; y <= tarkistusEtäisyys; y++) {
                                if (sijX+x >= 0 && sijX+x < Peli.annaObjektiKenttä().length && sijY+y >= 0 && sijY+y < Peli.annaObjektiKenttä().length) {
                                    if (Peli.annaObjektiKenttä()[sijX+x][sijY+y] != null) {
                                        KenttäKohde k = Peli.annaObjektiKenttä()[sijX+x][sijY+y];
                                        if (k.onkoEste()) {
                                            if (vasenTarkistus.intersects(k.hitbox)) {
                                                if (suunta == Suunta.VASEN || suunta == Suunta.YLÄVASEN || suunta == Suunta.ALAVASEN) {
                                                    voiLiikkuaVasen = false;
                                                }
                                            }
                                            if (oikeaTarkistus.intersects(k.hitbox)) {
                                                if (suunta == Suunta.OIKEA || suunta == Suunta.YLÄOIKEA || suunta == Suunta.ALAOIKEA) {
                                                    voiLiikkuaOikea = false;
                                                }
                                            }
                                            if (yläTarkistus.intersects(k.hitbox)) {
                                                if (suunta == Suunta.YLÖS || suunta == Suunta.YLÄVASEN || suunta == Suunta.YLÄOIKEA) {
                                                    voiLiikkuaYlös = false;
                                                }
                                            }
                                            if (alaTarkistus.intersects(k.hitbox)) {
                                                if (suunta == Suunta.ALAS || suunta == Suunta.ALAVASEN || suunta == Suunta.ALAOIKEA) {
                                                    voiLiikkuaAlas = false;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        switch (suunta) {
                            case YLÄVASEN -> {
                                if (voiLiikkuaVasen && voiLiikkuaYlös) {
                                    if (känniLiike && harhaliikkeenTodennäköisyys > Math.random()) {
                                        if (random.nextBoolean() && voiLiikkuaYlös) siirry(Suunta.YLÖS);
                                        else if (voiLiikkuaAlas) siirry(Suunta.ALAS);
                                    }
                                    return siirry(suunta);
                                }
                                else if (voiLiikkuaVasen) return siirry(Suunta.VASEN);
                                else if (voiLiikkuaYlös) return siirry(Suunta.YLÖS);
                                else return false;
                            }
                            case YLÄOIKEA -> {
                                if (voiLiikkuaOikea && voiLiikkuaYlös) {
                                    if (känniLiike && harhaliikkeenTodennäköisyys > Math.random()) {
                                        if (random.nextBoolean() && voiLiikkuaYlös) siirry(Suunta.YLÖS);
                                        else if (voiLiikkuaAlas) siirry(Suunta.ALAS);
                                    }
                                    return siirry(suunta);
                                }
                                else if (voiLiikkuaOikea) return siirry(Suunta.OIKEA);
                                else if (voiLiikkuaYlös) return siirry(Suunta.YLÖS);
                                else return false;
                            }
                            case ALAVASEN -> {
                                if (voiLiikkuaVasen && voiLiikkuaAlas) {
                                    if (känniLiike && harhaliikkeenTodennäköisyys > Math.random()) {
                                        if (random.nextBoolean() && voiLiikkuaYlös) siirry(Suunta.YLÖS);
                                        else if (voiLiikkuaAlas) siirry(Suunta.ALAS);
                                    }
                                    return siirry(suunta);
                                }
                                else if (voiLiikkuaVasen) return siirry(Suunta.VASEN);
                                else if (voiLiikkuaAlas) return siirry(Suunta.ALAS);
                                else return false;
                            }
                            case ALAOIKEA -> {
                                if (voiLiikkuaOikea && voiLiikkuaAlas) {
                                    if (känniLiike && harhaliikkeenTodennäköisyys > Math.random()) {
                                        if (random.nextBoolean() && voiLiikkuaYlös) siirry(Suunta.YLÖS);
                                        else if (voiLiikkuaAlas) siirry(Suunta.ALAS);
                                    }
                                    return siirry(suunta);
                                }
                                else if (voiLiikkuaOikea) return siirry(Suunta.OIKEA);
                                else if (voiLiikkuaAlas) return siirry(Suunta.ALAS);
                                else return false;
                            }
                            case VASEN -> {
                                if (voiLiikkuaVasen) {
                                    if (känniLiike && harhaliikkeenTodennäköisyys > Math.random()) {
                                        if (random.nextBoolean() && voiLiikkuaYlös) siirry(Suunta.YLÖS);
                                        else if (voiLiikkuaAlas) siirry(Suunta.ALAS);
                                    }
                                    return siirry(suunta);
                                }
                                else return false;
                            }
                            case OIKEA -> {
                                if (voiLiikkuaOikea) {
                                    if (känniLiike && harhaliikkeenTodennäköisyys > Math.random()) {
                                        if (random.nextBoolean() && voiLiikkuaYlös) siirry(Suunta.YLÖS);
                                        else if (voiLiikkuaAlas) siirry(Suunta.ALAS);
                                    }
                                    return siirry(suunta);
                                }
                                else return false;
                            }
                            case YLÖS -> {
                                if (voiLiikkuaYlös) {
                                    if (känniLiike && harhaliikkeenTodennäköisyys > Math.random()) {
                                        if (random.nextBoolean() && voiLiikkuaYlös) siirry(Suunta.VASEN);
                                        else if (voiLiikkuaAlas) siirry(Suunta.OIKEA);
                                    }
                                    return siirry(suunta);
                                }
                                else return false;
                            }
                            case ALAS -> {
                                if (voiLiikkuaAlas) {
                                    if (känniLiike && harhaliikkeenTodennäköisyys > Math.random()) {
                                        if (random.nextBoolean() && voiLiikkuaYlös) siirry(Suunta.VASEN);
                                        else if (voiLiikkuaAlas) siirry(Suunta.OIKEA);
                                    }
                                    return siirry(suunta);
                                }
                                else return false;
                            }
                            case null, default -> {
                                return false;
                            }
                        }
                    }
                    case null, default -> {
                        return false;
                    }
                }
            }
        }
        catch (Exception e) {
            System.out.println("Pelaajan liike epäonnistui!");
            e.printStackTrace();
            return false;
        }
    }

    public static void annaEsine(Esine e) {
        if (e != null) {
            if (annaEsineidenMäärä() < annaTavaraluettelonKoko()) {
                for (int i = 0; i < esineet.length; i++) {
                    if (esineet[i] == null) {
                        esineet[i] = e;
                        break;
                    }
                }
            }
            Peli.valittuEsine = esineet[Peli.esineValInt];
        }
    }

    public static KeimonState keimonState = KeimonState.IDLE;
    public enum KeimonState {
        IDLE,
        JUOKSU,
        KUOLLUT;

        @Override
        public String toString() {
            char x = this.name().charAt(0);
            String uusiNimi = x + this.name().substring(1).toLowerCase();
            return uusiNimi;
        }
    }

    public static KeimonKylläisyys keimonKylläisyys = KeimonKylläisyys.LAIHA;
    public enum KeimonKylläisyys {
        LAIHA,
        NORMAALI,
        LIHAVA,
        ERITTÄIN_LIHAVA,
        YLENSYÖNTI;

        @Override
        public String toString() {
            char x = this.name().charAt(0);
            String uusiNimi = x + this.name().substring(1).toLowerCase();
            if (uusiNimi.contains("_")) {
                uusiNimi.replace("_", " ");
            }
            return uusiNimi;
        }
    }

    public static KeimonTerveys keimonTerveys = KeimonTerveys.OK;
    public enum KeimonTerveys {
        HUONO,
        OK,
        HYVÄ,
        ÜBER;

        @Override
        public String toString() {
            char x = this.name().charAt(0);
            String uusiNimi = x + this.name().substring(1).toLowerCase();
            return uusiNimi;
        }
    }

    public static Suunta keimonSuunta = Suunta.ALAS;
    public static SuuntaVasenOikea keimonSuuntaVasenOikea = SuuntaVasenOikea.OIKEA;

    /**
     * Pakottaa pelaaja pysähtymään. Hyödyllinen tapauksissa, joissa näppäimet voivat jäädä jumiin.
     */
    public static void pakotaPelaajanPysäytys() {
        pelaajaLiikkuuVasen = false;
        pelaajaLiikkuuOikea = false;
        pelaajaLiikkuuYlös = false;
        pelaajaLiikkuuAlas = false;
        keimonState = KeimonState.IDLE;
    }
    
    public static boolean pelaajaLiikkuuVasen = false;
    public static boolean pelaajaLiikkuuOikea = false;
    public static boolean pelaajaLiikkuuYlös = false;
    public static boolean pelaajaLiikkuuAlas = false;

    /**
     * Vaihda pelaajan sijainti valittuun ruutuun (oviruutuja varten)
     * Päivitä hitbox ruudun kohdalle
     * @param kohdeX
     * @param kohdeY
     */

    public static void teleport(int kohdeX, int kohdeY) {
        sijX = kohdeX;
        sijY = kohdeY;
        hitbox.setLocation(sijX * pelaajanKokoPx, sijY * pelaajanKokoPx);
    }

    public static void teleporttaaLähimpäänTurvalliseenKohtaan(int alkuX, int alkuY) {
        boolean kenttäTurvallinen = false;
        boolean maastoTurvallinen = false;
        for (int y = alkuY; y < Peli.kentänKoko; y++) {
            for (int x = alkuX; x < Peli.kentänKoko; x++) {
                if (Peli.annaMaastoKenttä()[x][y] != null) {
                    if (Peli.annaMaastoKenttä()[x][y].estääköLiikkumisen(null)) {
                        maastoTurvallinen = false;
                    }
                    else maastoTurvallinen = true;
                }
                if (Peli.annaObjektiKenttä()[x][y] instanceof VisuaalinenObjekti) {
                    VisuaalinenObjekti vo = (VisuaalinenObjekti)Peli.annaObjektiKenttä()[x][y];
                    if (vo.onkoEste()) {
                        kenttäTurvallinen = false;
                    }
                    else kenttäTurvallinen = true;
                }
                else kenttäTurvallinen = true;

                if (kenttäTurvallinen && maastoTurvallinen) {
                    teleport(x, y);
                    return;
                }
            }
        }
        if (alkuX == 0 && alkuY == 0) {
            Dialogit.avaaDialogi("Huoneessa ei ole turvallisia ruutuja", "Turvallinen teleporttaus epäonnistui");
        }
        else {
            teleporttaaLähimpäänTurvalliseenKohtaan(0, 0);
        }
    }

    public static void teleporttaaSpawniin() {
        sijX = alkuSijX;
        sijY = alkuSijY;
        hitbox.setLocation(sijX * pelaajanKokoPx, sijY * pelaajanKokoPx);
    }

    public static int annaEsineidenMäärä() {
        int määrä = 0;
        for (int i = 0; i < esineet.length; i++) {
            if (esineet[i] != null) {
                määrä++;
            }
        }
        return määrä;
    }
    public static int annaTavaraluettelonKoko() {
        return esineet.length;
    }

    int annaHp() {
        return hp;
    }

    public static void vahingoita(int määrä) {
        hp -= määrä;
        kuolemattomuusAika = 120;
        Äänet.toistaSFX("pelaaja_damage", true);
        päivitäTerveys();
    }
        
    static void paranna(int määrä) {
        hp += määrä;
        päivitäTerveys();
    }

    public static void päivitäTerveys() {
        if (hp >= 30) {
            keimonTerveys = KeimonTerveys.ÜBER;
        }
        else if (hp >= 20) {
            keimonTerveys = KeimonTerveys.HYVÄ;
        }
        else if (hp < 6) {
            keimonTerveys = KeimonTerveys.HUONO;
        }
        else {
            keimonTerveys = KeimonTerveys.OK;
        }
    }

    public static void vähennäKuolemattomuusAikaa() {
        if (kuolemattomuusAika > 0) {
            kuolemattomuusAika--;
        }
        if (känniKuolemattomuus > 0) {
            känniKuolemattomuus--;
        }
    }

    public static void vähennäReaktioAikaa() {
        if (reaktioAika > 0) {
            reaktioAika--;
        }
    }

    public static void vähennäHyökkäysAikaa() {
        if (hyökkäysAika > 0) {
            hyökkäysAika--;
        }
        if (käyttöViive > 0) {
            käyttöViive--;
        }
    }

    public static String lisääOstoskoriin(Esine e) {
        int tyhjätPaikat = 0;
        for (Esine esine : esineet) {
            if (esine == null) {
                tyhjätPaikat++;
            }
        }
        if (ostosKori.size() >= tyhjätPaikat) {
            return "Ostoskoriin ei voi lisätä enempää tavaraa kuin tavaraluettelossa on tyhjiä paikkoja!";
        }
        else if (e != null) {
            ostosKori.add(e);
            Pelaaja.ostostenHintaYhteensä = 0;
            for (Esine ostettavaEsine : Pelaaja.ostosKori) {
                Pelaaja.ostostenHintaYhteensä += ostettavaEsine.annaHinta();
            }
            nopeus = Math.round((8 - Pelaaja.ostosKori.size()) * pelaajanKokoPx / 64f);
            OstosLista.keräysAnimaatio(tyhjätPaikat - ostosKori.size(), e.annaTekstuuri());
            return "Ostoskoriin lisättiin " + e.annaNimi() + " (+ " + e.annaHinta() + "€)";
        }
        else {
            return "tyhjä hylly";
        }
    }

    public static void poistaOstoskorista() {
        if (!ostosKori.isEmpty()) {
            ostosKori.remove(ostosKori.getLast());
            Pelaaja.ostostenHintaYhteensä = 0;
            for (Esine ostettavaEsine : Pelaaja.ostosKori) {
                Pelaaja.ostostenHintaYhteensä += ostettavaEsine.annaHinta();
            }
            nopeus = Math.round((8 - Pelaaja.ostosKori.size()) * pelaajanKokoPx / 64f);
            Äänet.toistaSFX("Kerää", true, -1, 1, true);
        }
    }

    public static void tyhjennäOstoskori() {
        ostosKori.removeAll(ostosKori);
        ostostenHintaYhteensä = 0;
        nopeus = Math.round((8 - Pelaaja.ostosKori.size()) * pelaajanKokoPx / 64f);
    }

    public Pelaaja() {
        hp = Peli.aloitusHp;
        raha = 0;
        kuparit = 0;
        syödytRuoat = 0;
        nopeus = 8;
        for (int i = 0; i < esineet.length; i++) esineet[i] = null;
        keimonState = KeimonState.IDLE;
        keimonKylläisyys = KeimonKylläisyys.LAIHA;
        keimonTerveys = KeimonTerveys.OK;
        sijX = alkuSijX;
        sijY = alkuSijY;
        pelaajaLiikkuuVasen = false;
        pelaajaLiikkuuOikea = false;
        pelaajaLiikkuuAlas = false;
        pelaajaLiikkuuYlös = false;
        kuolemattomuusAika = 0;
        känniKuolemattomuus = 0;
        reaktioAika = 0;
        känninVoimakkuusFloat = 0;
        ostostenHintaYhteensä = 0;
        ostosKori.removeAll(ostosKori);
    }

    @Override
    public Suunta annaSuunta() {
        return suunta;
    }

    @Override
    public void asetaSuunta(Suunta suunta1) {
        suunta = suunta1;
    }
}
