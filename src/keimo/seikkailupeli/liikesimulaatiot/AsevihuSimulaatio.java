package keimo.seikkailupeli.liikesimulaatiot;

import keimo.keimoengine.collision.Piste;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.objektit.Pelaaja;
import keimo.seikkailupeli.objektit.Suunnallinen.Suunta;
import keimo.seikkailupeli.objektit.Suunnallinen.SuuntaVasenOikea;
import keimo.seikkailupeli.objektit.entityt.Ammus;
import keimo.seikkailupeli.objektit.entityt.npc.Asevihu;
import keimo.seikkailupeli.objektit.entityt.npc.Asevihu.AsevihuState;
import keimo.seikkailupeli.äänet.Äänet;
import keimo.seikkailupeli.objektit.entityt.npc.Vihollinen;

import java.util.Random;

public class AsevihuSimulaatio {

    private static Random random = new Random();

    public static void simuloiAsevihu(Asevihu asevihu) {
        if (!asevihu.onkoKukistettu()) {
            switch (asevihu.asevihunTila) {
                case KÄVELY -> {
                    asevihuKävely(asevihu);
                    valitseSuunta(asevihu);
                }
                case AMPUMINEN -> {
                    asevihuAmpuminen(asevihu);
                }
            }
            if (asevihu.tilanKesto > 0) asevihu.tilanKesto--;
            if (asevihu.tilanKesto <= 0) valitseTila(asevihu);
        }
    }

    private static void valitseTila(Asevihu asevihu) {
        switch (asevihu.asevihunTila) {
            case KÄVELY -> {
                asevihu.asevihunTila = AsevihuState.AMPUMINEN;
                //asevihu.valitseTekstuuri();
                //asevihu.annaTekstuuriObjekti().nollaaAnimaatio();
                asevihu.tilanKesto = 30;
                asevihu.ampunut = false;
            }
            case AMPUMINEN -> {
                asevihu.asevihunTila = AsevihuState.KÄVELY;
                //asevihu.valitseTekstuuri();
                asevihu.tilanKesto = random.nextInt(100, 200);
            }
        }
    }

    private static void asevihuKävely(Asevihu asevihu) {
        if (!asevihu.kokeileLiikkumista(asevihu.liikeSuuntaLoopYlösAlas[asevihu.liikeLoopinVaihe % asevihu.liikeSuuntaLoopVasenOikea.length])) {
            asevihu.liikeLoopinVaihe++;
            asevihu.liikuVielä = Vihollinen.liikkeenPituus;
        }
    }

    private static void valitseSuunta(Asevihu asevihu) {
        if (Pelaaja.hitbox.getCenterX() < asevihu.hitbox.getCenterX()) {
            asevihu.suuntaVasenOikea = SuuntaVasenOikea.VASEN;
            asevihu.asetaSuunta(Suunta.VASEN);
        }
        else if (Pelaaja.hitbox.getCenterX() > asevihu.hitbox.getCenterX()) {
            asevihu.suuntaVasenOikea = SuuntaVasenOikea.OIKEA;
            asevihu.asetaSuunta(Suunta.OIKEA);
        }
    }

    private static void asevihuAmpuminen(Asevihu av) {
        if (av.tilanKesto < 4) {
            if (!av.ampunut) {
                Peli.entityLista.add(new Ammus((int)av.hitbox.getCenterX(), (int)av.hitbox.getCenterY(), av.annaSuunta(), av.ammusVahinko, av));
                Piste sijainti = new Piste((int)av.hitbox.getCenterX(), (int)av.hitbox.getCenterY());
                Äänet.toistaSFX("ammus", sijainti);
                av.ampunut = true;
            }
        }
    }
}
