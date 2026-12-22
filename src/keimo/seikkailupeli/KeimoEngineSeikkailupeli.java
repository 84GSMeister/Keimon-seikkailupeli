package keimo.seikkailupeli;

import keimo.keimoengine.KeimoEngine;
import keimo.keimoengine.Kello;
import keimo.keimoengine.fontit.KeimoFontit;
import keimo.keimoengine.grafiikat.guikomponentit.TekstiKomponentti;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.keimoengine.ruudut.LatausRuutu;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.TavoiteLista;
import keimo.seikkailupeli.assets.huone.HuoneLista;
import keimo.seikkailupeli.gui.toimintoIkkunat.minipeliIkkunat.MinipeliIkkunaOverflow;
import keimo.seikkailupeli.gui.toimintoIkkunat.minipeliIkkunat.MinipeliIkkunaPokeri;
import keimo.seikkailupeli.gui.toimintoIkkunat.minipeliIkkunat.MinipeliIkkunaPong;
import keimo.seikkailupeli.gui.toimintoIkkunat.minipeliIkkunat.MinipeliIkkunaTetris;
import keimo.seikkailupeli.gui.toimintoIkkunat.minipeliIkkunat.minipeli3d.Maailma3D;
import keimo.seikkailupeli.kenttä.Maailma;
import keimo.seikkailupeli.objektit.Pelaaja;
import keimo.seikkailupeli.objektit.kenttäkohteet.KenttäKohde;
import keimo.seikkailupeli.toiminnot.Dialogit;

import static org.lwjgl.opengl.GL11.*;

/**
 * KeimoEnginestä Keimon Seikkailupelille räätälöity versio.
 * Tarkoituksena on muokata KeimoEngineä geneeriseksi niin, että sitä voi käyttää myös muissa peleissä.
 */

public class KeimoEngineSeikkailupeli extends KeimoEngine {

    @Override
    public void renderLoop() {
		Renderöinti.renderöiRuutu(window);
    }

    @Override
	public void pelinPäivitysLoop() {
		if (vaatiiUudelleenkäynnistyksen) {
            Peli.nollaaPeli();
            KeimoEngine.kaatoTeksti = "";
            Renderöinti.siirrySeuraavaanRuutuun("tarinaruutu", "alku");
            vaatiiUudelleenkäynnistyksen = false;
        }
        if (Peli.peliKäynnissä) {
			switch (Peli.aktiivinenRuutu) {
				default -> {
					Peli.pelaajanLiike();
					Peli.pelinKulku();
					Peli.valittuEsine = Pelaaja.esineet[Peli.esineValInt];
					switch (Peli.syötteenTila) {
						default -> {
							
						}
						case TOIMINTO -> {
							switch (Peli.toimintoIkkuna) {
								case MINIPELI_3D -> {
									Maailma3D.maailma3DLoop();
								}
								case MINIPELI_PONG -> {
									MinipeliIkkunaPong.pelaa();
								}
								case MINIPELI_POKERI -> {
									MinipeliIkkunaPokeri.pelaa();
								}
								case MINIPELI_TETRIS -> {
									MinipeliIkkunaTetris.pelaa();
								}
								case MINIPELI_4 -> {
									MinipeliIkkunaOverflow.pelaa();
								}
								default -> {}
							}
						}
					}
				}
			}
		}
    }
    
    @Override
    public void peliLogiikkaLoop() {
		if (Peli.peliKäynnissä) {
			switch (Peli.aktiivinenRuutu) {
				default -> {
					switch (Peli.syötteenTila) {
						default -> {
							if (!Peli.pause && !Peli.pauseDialogi) {
								if (Peli.annaObjektiKenttä() != null && Peli.annaMaastoKenttä() != null) {
									PeliKenttäMetodit.suoritaPelikenttäMetoditJokaTick();
									if (Kello.globaaliTickit() % 2 == 0) {
										PeliKenttäMetodit.suoritaPelikenttäMetoditJoka2Tick();
									}
									if (Kello.globaaliTickit() % 10 == 0) {
										PeliKenttäMetodit.suoritaPelikenttäMetoditJoka10Tick();
									}
									if (Kello.globaaliTickit() % 60 == 0) {
										PeliKenttäMetodit.suoritaPelikenttäMetoditJoka60Tick();
									}
									if (Kello.globaaliTickit() % 2000 == 0) {
										PeliKenttäMetodit.suoritaPelikenttäMetoditJoka2000Tick();
									}
									if (Kello.globaaliTickit() % 100 == 0) {
										PeliKenttäMetodit.suoritaPelikenttäMetoditJoka100Tick();
									}
									if (Kello.globaaliTickit() % 600 == 0) {
										PeliKenttäMetodit.suoritaPelikenttäMetoditJoka600Tick();
									}
								}
							}
						}
					}
				}
			}
		}
		if (!Peli.pause) {
            Kello.tick();
        }
	}

    private void renderöiLatausRuutu(String latausTeksti, int latausProsentti) {
		LatausRuutu.päivitäLatauksenTila(latausTeksti, latausProsentti);
	}

    @Override
    public void renderöintiSäikeenLataus() {
		renderöiLatausRuutu("Alustetaan pelimoottoria", 10);
		glEnable(GL_BLEND);
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		glEnable(GL_TEXTURE_2D);
		glDepthMask(true);
		glEnable(GL_DEPTH_TEST);
		glDepthFunc(GL_LEQUAL);
		glHint(GL_PERSPECTIVE_CORRECTION_HINT, GL_NICEST);

		renderöiLatausRuutu("Ladataan grafiikkaa", 20);
		KeimoFontit.rekisteröiFontit();
		TekstiKomponentti.generateBitmap();
		Assets.lataaTekstuurit();
		Assets.lataa3DMallit();

		renderöiLatausRuutu("Ladataan shadereita", 30);
		Assets.lataaShaderit();
		Renderöinti.alusta(window);
		
		renderöiLatausRuutu("Ladataan ääniä", 40);
		Assets.lataaÄänet();
		Assets.lataaMusat();

		renderöiLatausRuutu("Ladataan pelitiedostoa", 45);
		TavoiteLista.luoPääTavoiteLista();
		TavoiteLista.luoTavoiteLista();
		KenttäKohde.nollaaObjektiId();
		Dialogit.luoTekstuurit();
		HuoneLista.lataaPelitiedosto();

		renderöiLatausRuutu("Luodaan maailmaa", 80);
		if (Peli.annaHuoneKartta() != null) {
			if (Peli.annaHuoneKartta().get(0) != null) {
				Peli.muutaKentänKokoa(Peli.annaHuoneKartta().get(0).annaKoko());
			}
		}
		Pelaaja.teleporttaaSpawniin();
		Maailma.createWorld();
		Maailma3D.createWorld();

		renderöiLatausRuutu("Käynnistetään peliä", 90);
		kaatoTeksti = "";
		glClearColor(0.0f, 0.0f, 0.0f, 0.0f); // Aseta tyhjennysväri mustaksi
		Renderöinti.siirrySeuraavaanRuutuun("tarinaruutu", "alku");
		latausValmis = true;
		renderöiLatausRuutu("Valmis", 100);
	}

    @Override
    public void muutaIkkunanKokoa(Ikkuna window) {
		Maailma.laskeNäköetäisyys(window);
		Renderöinti.päivitäKameranNäköalue(window);
        super.muutaIkkunanKokoa(window);
	}
}
