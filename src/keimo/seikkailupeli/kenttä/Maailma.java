package keimo.seikkailupeli.kenttä;

import keimo.keimoengine.assets.GUITekstuurit;
import keimo.keimoengine.collision.AABB;
import keimo.keimoengine.collision.Neliö;
import keimo.keimoengine.grafiikat.*;
import keimo.keimoengine.grafiikat.objekti2d.Model;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.*;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.PelinAsetukset;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.huone.Huone;
import keimo.seikkailupeli.objektit.Pelaaja;
import keimo.seikkailupeli.objektit.Suunnallinen.Suunta;
import keimo.seikkailupeli.objektit.entityt.Entity;
import keimo.seikkailupeli.objektit.entityt.npc.Boss;
import keimo.seikkailupeli.objektit.entityt.npc.NPC;
import keimo.seikkailupeli.objektit.entityt.npc.Vihollinen;
import keimo.seikkailupeli.objektit.kenttäkohteet.KenttäKohde;
import keimo.seikkailupeli.objektit.kenttäkohteet.VisuaalinenObjekti;
import keimo.seikkailupeli.objektit.kenttäkohteet.esine.Esine;
import keimo.seikkailupeli.objektit.kenttäkohteet.kenttäNPC.NPC_KenttäKohde;
import keimo.seikkailupeli.objektit.kenttäkohteet.kerättävä.Kerättävä;
import keimo.seikkailupeli.objektit.kenttäkohteet.kiintopiste.Kiintopiste;
import keimo.seikkailupeli.objektit.kenttäkohteet.triggeri.Triggeri;
import keimo.seikkailupeli.objektit.maastot.Maasto;
import keimo.seikkailupeli.objektit.maastot.Tile;

import static org.lwjgl.opengl.GL11.GL_DEPTH_TEST;
import static org.lwjgl.opengl.GL11.glDisable;
import static org.lwjgl.opengl.GL11.glEnable;

import java.util.ArrayList;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class Maailma {
    private static int viewX;
	private static int viewY;
    public static ArrayList<Maasto> tilet = new ArrayList<>();
    public static AABB[][] boundingBoxes;

    private static Shader vakioShader = Assets.annaShader("vakio");
    private static Shader kiintopisteShader = Assets.annaShader("kiintopiste");

    private static Shader värinvaihtoShaderBaari = Assets.annaShader("värinvaihto");
    private static Shader värinvaihtoShaderBaariSala = Assets.annaShader("värinvaihto2");
    private static Shader trippiShader = Assets.annaShader("trippi");
    private static Shader väriliukuShader = Assets.annaShader("väriliuku");
    private static Shader kuuShader = Assets.annaShader("kuu");
    private static Shader metsäShader = Assets.annaShader("metsä_pimeä");
    private static Shader testiShader = Assets.annaShader("testi");

    private static int scale = 32;
    public static int tileMäärä, objektiMäärä, entityMäärä;
    public static float rotZ = 0;

	private static Renderöitävä virheTekstuuri = Assets.annaTekstuuri("vakio");
    private static Renderöitävä entityHpPalkkiPunainenTekstuuri = GUITekstuurit.annaTekstuuri("palkki_punainen");
    private static Renderöitävä entityHpPalkkiVihreäTekstuuri = GUITekstuurit.annaTekstuuri("palkki_vihreä");
    private static Renderöitävä shaderPohjaTekstuuri = Assets.annaTekstuuri("shader_kerros");
    private static Renderöitävä tileHitboxKehysTekstuuri = Assets.annaTekstuuri("tile_hitbox_kehys");
    private static Renderöitävä entityHitboxKehysTekstuuri = Assets.annaTekstuuri("entity_hitbox_kehys");
    private static Renderöitävä objektiHitboxKehysTekstuuri = Assets.annaTekstuuri("objekti_hitbox_kehys");
	public static float fade = 0f;

    public static void createWorld() {
        for (Huone huone : Peli.annaHuoneKartta().values()) {
            boundingBoxes = new AABB[huone.annaKoko()][huone.annaKoko()];
            for (int y = 0; y < huone.annaKoko(); y++) {
                for (int x = 0; x < huone.annaKoko(); x++) {
                    if (huone.annaHuoneenMaastoSisältö()[x][y] != null) {
                        Maasto m = huone.annaHuoneenMaastoSisältö()[x][y];
                        String tiedostonNimi = m.annaKuvanTiedostoNimi();
                        if (tiedostonNimi != null) {
                            ArrayList<String> ominaisuusLista = new ArrayList<>();
                            ominaisuusLista.add("kuva=" + tiedostonNimi);
                            tiedostonNimi = tiedostonNimi.substring(0, tiedostonNimi.length()-4);
                            if (m instanceof Tile) tilet.add(Maasto.luoMaastoTiedoilla("Tile", x, y, ominaisuusLista));
                        }
                    }
                }
            }
        }
    }

    public static void render(Shader perusShader, Kamera camera, Ikkuna window) {
        try {
            tileMäärä = 0; objektiMäärä = 0; entityMäärä = 0;
            int posX = ((int)camera.getPosition().x / (scale * 2));
            int posY = ((int)camera.getPosition().y / (scale * 2));
            Matrix4f cameraMatrix = camera.getPerspectiveView(window, PelinAsetukset.zoom);
            cameraMatrix = KenttäShaderEfektit.känniEfektiRotaatio(cameraMatrix);
            if (PelinAsetukset.vapaaKamera) cameraMatrix = asetaKameranSijaintiVapaa(cameraMatrix, window);
            else cameraMatrix = asetaKameranSijainti(cameraMatrix, window);
            cameraMatrix = KenttäShaderEfektit.känniEfekti(cameraMatrix);

            renderöiTausta(0, 0, 1, new Matrix4f(), fade);
            
            if (Peli.huone != null) {
                // Shaderin vois ehkä valita muuten kuin huoneen nimen perusteella.
                Shader shader = valitseShader(Peli.huone.annaNimi());
                Shader kokoRuutuEfektiShader = valitseKokoRuutuEfektiShader(Peli.huone.annaNimi());
                shader.bind();
                shader.loop();
                int etäisyys = laskeIsonLaatanNäköetäisyys();
                for (int y = 0; y < etäisyys; y++) {
                    for (int x = 0; x < etäisyys; x++) {
                        int renderX = x-posX-etäisyys/2 +1;
                        int renderY = y+posY-etäisyys/2 +1;
                        int maxX = Peli.annaObjektiKenttä().length;
                        int maxY = Peli.annaObjektiKenttä().length;
                        if (renderX >= 0 && renderY >= 0 && renderX < maxX && renderY < maxY) {
                            Maasto m = Peli.annaMaastoKenttä()[renderX][renderY];
                            if (m instanceof Tile) {
                                Tile t = (Tile)m;
                                if (t != null) {
                                    if (t.annaLeveys() > 1 || t.annaKorkeus() > 1) {
                                        renderöiIsoLaatta(t, renderX, -renderY, 0, cameraMatrix, shader);
                                        tileMäärä++;
                                    }
                                }
                            }
                        }
                    }
                }
                for (int y = 0; y < viewY; y++) {
                    for (int x = 0; x < viewX; x++) {
                        int renderX = x-posX-viewX/2 +1;
                        int renderY = y+posY-viewY/2 +1;
                        int maxX = Peli.annaMaastoKenttä().length;
                        int maxY = Peli.annaMaastoKenttä().length;
                        if (renderX >= 0 && renderY >= 0 && renderX < maxX && renderY < maxY) {
                            Maasto m = Peli.annaMaastoKenttä()[renderX][renderY];
                            if (m instanceof Tile) {
                                Tile t = (Tile)m;
                                if (t != null) {
                                    if (t.annaLeveys() == 1 && t.annaKorkeus() == 1) {
                                        renderöiTile(t, renderX, -renderY, 0, cameraMatrix, shader);
                                        tileMäärä++;
                                    }
                                }
                            }
                        }
                    }
                }
                synchronized (Peli.entityLista) {
                    for (Entity e : Peli.entityLista) {
                        if (e != null) {
                            renderöiEntity(e, (int)e.hitbox.getMinX(), (int)-e.hitbox.getMinY(), 0, cameraMatrix, shader);
                            entityMäärä++;
                        }
                    }
                }
                for (int y = 0; y < viewY; y++) {
                    for (int x = 0; x < viewX; x++) {
                        int renderX = x-posX-viewX/2 +1;
                        int renderY = y+posY-viewY/2 +1;
                        int maxX = Peli.annaObjektiKenttä().length;
                        int maxY = Peli.annaObjektiKenttä().length;
                        if (renderX >= 0 && renderY >= 0 && renderX < maxX && renderY < maxY) {
                            KenttäKohde k = Peli.annaObjektiKenttä()[renderX][renderY];
                            if (k != null) {
                                if (k.onkoKolmiUlotteinen()) renderöi3dKenttäObjekti(k, renderX, -renderY, 1, cameraMatrix, shader);
                                else renderöiKenttäObjekti(k, renderX, -renderY, 1, cameraMatrix, shader);
                                objektiMäärä++;
                            }
                        }
                    }
                }
                KenttäShaderEfektit.luoErikoisEfektit();
                KenttäShaderEfektit.luoKenttäVäriEfekti();
                KenttäShaderEfektit.renderöiKenttäVäriEfekti(vakioShader);
                KenttäShaderEfektit.renderöiKenttäVäriEfekti(kiintopisteShader);
                kiintopisteShader.loop();

                // Shaderien testaukseen
                //renderöiShaderEfekti();

                for (int y = 0; y < viewY; y++) {
                    for (int x = 0; x < viewX; x++) {
                        int renderX = x-posX-viewX/2 +1;
                        int renderY = y+posY-viewY/2 +1;
                        int maxX = Peli.annaMaastoKenttä().length;
                        int maxY = Peli.annaMaastoKenttä().length;
                        if (renderX >= 0 && renderY >= 0 && renderX < maxX && renderY < maxY) {
                            KenttäShaderEfektit.renderöiErikoisEfektit(vakioShader, renderX, -renderY, 1, cameraMatrix);
                        }
                    }
                }
                // Koko ruudun efekti-shaderin renderöinti taustatekstuurin päälle (harmaa tausta)
                if (!kokoRuutuEfektiShader.equals(vakioShader)) {
                    kokoRuutuEfektiShader.bind();
                    kokoRuutuEfektiShader.asetaFade(fade);
                    kokoRuutuEfektiShader.loop();
                    kokoRuutuEfektiShader.asetaSijainti(new Matrix4f());
                    shaderPohjaTekstuuri.bind(0);
                    Assets.getModel().render();
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void laskeNäköetäisyys(Ikkuna window) {
        viewX = (int)(window.getWidth()/64f * PelinAsetukset.zoom) +4;
		viewY = (int)(window.getHeight()/64f * PelinAsetukset.zoom) +6;
	}

    private static int laskeIsonLaatanNäköetäisyys() {
        return Peli.annaMaastoKenttä().length;
    }

    private static Matrix4f asetaKameranSijainti(Matrix4f cameraMatrix, Ikkuna window) {
        Matrix4f kameranSijainti = new Matrix4f(cameraMatrix);
        int offsetX = window.getWidth()/2 - (int)Pelaaja.hitbox.getWidth();
        int offsetY = window.getHeight()/2 - (int)Pelaaja.hitbox.getHeight();
        int kameranSijaintiX = 0;
        int kameranSijaintiY = 0;
        if (Pelaaja.hitbox.getMinX() < offsetX) {
            kameranSijaintiX = offsetX;
        }
        else if (Peli.huone.annaKoko() * 64 - Pelaaja.hitbox.getMaxX() < offsetX) {
            kameranSijaintiX = Peli.huone.annaKoko() * 64 - offsetX - 64;
        }
        else {
            kameranSijaintiX = (int)Pelaaja.hitbox.getMinX();
        }
        if (Pelaaja.hitbox.getMinY() < offsetY) {
            kameranSijaintiY = offsetY;
        }
        else if (Peli.huone.annaKoko() * 64 - Pelaaja.hitbox.getMaxY() < offsetY) {
            kameranSijaintiY = Peli.huone.annaKoko() * 64 - offsetY - 64;
        }
        else {
            kameranSijaintiY = (int)Pelaaja.hitbox.getMinY();
        }
        
        kameranSijainti.translate((float)(-2*kameranSijaintiX/64d), (float)(2*kameranSijaintiY/64d), 0);
        return kameranSijainti;
    }

    private static Matrix4f asetaKameranSijaintiVapaa(Matrix4f cameraMatrix, Ikkuna window) {
        Matrix4f kameranSijainti = new Matrix4f(cameraMatrix);
        kameranSijainti.translate((float)(-2*Pelaaja.hitbox.getMinX()/64d), (float)(2*Pelaaja.hitbox.getMinY()/64d), 0);
        return kameranSijainti;
    }

    private static void renderöiTausta(int x, int y, int z, Matrix4f cameraMatrix, float fade) {
		if (Peli.huone != null && Peli.huone.annaTaustanPolku() != null) {
            Tausta.render(Peli.huone.annaTaustanPolku(), x, y, z, cameraMatrix, fade);
		}
	}

    protected static void renderöiTile(Tile tile, int x, int y, int z, Matrix4f cameraMatrix, Shader shader) {
		if (Assets.annaTileTekstuurit().containsKey(tile.annaTekstuurinNimi())) Assets.annaTileTekstuurit().get(tile.annaTekstuurinNimi()).bind(0);
		else virheTekstuuri.bind(0);

		Matrix4f tilenSijainti = new Matrix4f().translate(new Vector3f(x * 2, y * 2, z));
        Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
        resultMatrix.mul(tilenSijainti);
        
        shader.bind();
        shader.nollaaShaderEfektit();
		shader.asetaSampler(0);
		shader.asetaSijainti(resultMatrix);
        shader.setUniform("subcolor", new Vector4f(fade, fade, fade, 0f));
		
		Model model = Assets.getModel(tile.annaKääntöAsteet(), tile.annaXPeilaus(), tile.annaYPeilaus());
		model.render();

        if (PelinAsetukset.debugTiedot && tile.estääköLiikkumisen(null)) {
            renderöiHitboxKehys(tile.hitbox, shader, tileHitboxKehysTekstuuri, cameraMatrix);
        }
	}

    protected static void renderöiIsoLaatta(Tile laatta, int x, int y, int z, Matrix4f cameraMatrix, Shader shader) {
        if (Assets.annaTileTekstuurit().containsKey(laatta.annaTekstuurinNimi())) Assets.annaTileTekstuurit().get(laatta.annaTekstuurinNimi()).bind(0);
		else virheTekstuuri.bind(0);

        int l = laatta.annaLeveys(), k = laatta.annaKorkeus();
        Matrix4f tilenSijainti = new Matrix4f().translate(new Vector3f(x * 2, y * 2, z)).scale(l, k, 1).translate(1f - 1f/l, -1f + 1f/k, 0);
        Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
        resultMatrix.mul(tilenSijainti);
        
        shader.bind();
        shader.nollaaShaderEfektit();
		shader.asetaSampler(0);
		shader.asetaSijainti(resultMatrix);
        shader.setUniform("subcolor", new Vector4f(fade, fade, fade, 0f));
		
		Model model = Assets.getModel(laatta.annaKääntöAsteet(), laatta.annaXPeilaus(), laatta.annaYPeilaus());
		model.render();

        if (PelinAsetukset.debugTiedot && laatta.estääköLiikkumisen(null)) {
            renderöiHitboxKehys(laatta.hitbox, shader, tileHitboxKehysTekstuuri, cameraMatrix);
        }
	}

    protected static void renderöiEntity(Entity entity, int x, int y, int z, Matrix4f cameraMatrix, Shader shader) {
        if (entity instanceof NPC) {
            NPC npc = (NPC)entity;
            npc.valitseTekstuuri();
        }
        if (entity.annaTekstuuriObjekti() != null) {
            entity.annaTekstuuriObjekti().bind(0);
        }
        else if (entity.annaTekstuuri() != null) { 
            entity.annaTekstuuri().bind(0);
        }
        else virheTekstuuri.bind(0);

		Matrix4f entitynSijainti = new Matrix4f().translate(new Vector3f(x * 2f / 64f, y * 2f / 64f, z));
        entitynSijainti.scale(entity.leveys/64f, entity.korkeus/64f, 0);
        Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
        resultMatrix.mul(entitynSijainti);
		
        float hurtEfekti = 0f;
        if (entity instanceof Vihollinen) {
            Vihollinen v = (Vihollinen)entity;
            if (v.annaHurtAika() > 0) hurtEfekti = 255f;
            else hurtEfekti = 0f;
        }

        shader.bind();
        shader.nollaaShaderEfektit();
		shader.asetaSampler(0);
		shader.asetaSijainti(resultMatrix);
        shader.setUniform("subcolor", new Vector4f(0f, 0f, 0f, fade));
        shader.setUniform("addcolor", new Vector4f(hurtEfekti, hurtEfekti, hurtEfekti, 0));
		
		Model model;
		if (entity instanceof Boss) model = Assets.getModel(entity.suuntaVasenOikea);
        else model = Assets.getModel(entity.suuntaVasenOikea);
		model.render();

        if (PelinAsetukset.debugTiedot) {
            renderöiHitboxKehys(entity.hitbox, shader, entityHitboxKehysTekstuuri, cameraMatrix);
        }

        if (entity instanceof NPC) {
            NPC npc = (NPC)entity;
            if (npc.maxHp > 0 && npc.hp > 0) {
                resultMatrix.translate(0, -1f, 0);
                resultMatrix.scale(1, 0.0625f, 1);
                shader.asetaSijainti(resultMatrix);
                entityHpPalkkiPunainenTekstuuri.bind(0);
                Assets.getModel().render();

                float offsetX = (float)npc.hp/(float)npc.maxHp;
                resultMatrix.translate(-(1f - offsetX), 0, 0);
                resultMatrix.scale(offsetX, 1, 1);
                shader.asetaSijainti(resultMatrix);
                entityHpPalkkiVihreäTekstuuri.bind(0);
                Assets.getModel().render();
            }
        }
	}

	protected static void renderöiKenttäObjekti(KenttäKohde objekti, float x, float y, float z, Matrix4f cameraMatrix, Shader shader) {
        if (objekti.onkoKolmiUlotteinen()) {
            renderöi3dKenttäObjekti(objekti, x, y, z, cameraMatrix, shader);
        }
        else {
            if (objekti instanceof Esine || objekti instanceof Kerättävä) {
                renderöiEsinePyörivä(objekti, x, y, z, cameraMatrix, shader);
            }
            else if (objekti instanceof Kiintopiste || objekti instanceof NPC_KenttäKohde || objekti instanceof Triggeri) {
                renderöiKiintopisteKiiluva(objekti, x, y, 0, cameraMatrix, kiintopisteShader);
            }
            else {
                renderöiKenttäkohdeStaattinen(objekti, x, y, 0, cameraMatrix, shader);
            }
            Model model = Assets.getModel(objekti.annaKääntöAsteet(), objekti.annaXPeilaus(), objekti.annaYPeilaus());
		    model.render();
        }

        if (PelinAsetukset.debugTiedot) {
            Matrix4f objektinSijainti = new Matrix4f().translate(new Vector3f(x * 2, y * 2, z));
            Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
            resultMatrix.mul(objektinSijainti);
            shader.asetaSijainti(resultMatrix);
            renderöiHitboxKehys(objekti.hitbox, shader, objektiHitboxKehysTekstuuri, cameraMatrix);
        }
	}

    protected static void renderöiEsinePyörivä(KenttäKohde objekti, float x, float y, float z, Matrix4f cameraMatrix, Shader shader) {
        glDisable(GL_DEPTH_TEST);
        if (objekti.annaTekstuuri() != null) objekti.annaTekstuuri().bind(0);
        else virheTekstuuri.bind(0);
        
        Matrix4f objektinSijainti = new Matrix4f().translate(new Vector3f(x * 2, y * 2, z));
        Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
        resultMatrix.mul(objektinSijainti);

        objekti.liikeY += objekti.annaLiikeNopeus();
        objekti.annaTransform().getRotation().rotateAxis((float)Math.toRadians(objekti.annaPyörimisNopeus()), 0, 1, 0);
        objekti.annaTransform().getPosition().set(0, -2f - (float)(4*Math.sin(Math.toRadians(objekti.annaLiikeY()))), 0);
        resultMatrix.mul(objekti.annaTransform().getTransformation());

        shader.bind();
        shader.nollaaShaderEfektit();
		shader.asetaSampler(0);
		shader.asetaSijainti(resultMatrix);
        shader.setUniform("subcolor", new Vector4f(0f, 0f, 0f, fade));
    }

    protected static void renderöiKiintopisteKiiluva(KenttäKohde objekti, float x, float y, float z, Matrix4f cameraMatrix, Shader shader) {
        if (objekti.annaTekstuuri() != null) objekti.annaTekstuuri().bind(0);
        else virheTekstuuri.bind(0);
        
        Matrix4f objektinSijainti = new Matrix4f().translate(new Vector3f(x * 2, y * 2, 0));
        Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
        resultMatrix.mul(objektinSijainti);

        shader.bind();
		shader.asetaSampler(0);
		shader.asetaSijainti(resultMatrix);
        shader.setUniform("subcolor", new Vector4f(0f, 0f, 0f, fade));
    }

    protected static void renderöiKenttäkohdeStaattinen(KenttäKohde objekti, float x, float y, float z, Matrix4f cameraMatrix, Shader shader) {
        if (objekti instanceof VisuaalinenObjekti) {
            VisuaalinenObjekti vo = (VisuaalinenObjekti)objekti;
            if (Assets.annaKoristeEsineTekstuurit().containsKey(vo.annaTekstuurinNimi())) {
                Renderöitävä tekstuuri = Assets.annaKoristeEsineTekstuuri(vo.annaTekstuurinNimi());
                ErikoisTileMuutokset.annaSpesiaaliTekstuuri(tekstuuri, vo.annaKuvanTiedostoNimi(), (int)x, (int)y).bind(0);
            }
        }
        else if (objekti.annaTekstuuriObjekti() != null) {
            objekti.annaTekstuuriObjekti().bind(0);
        }
        else if (objekti.annaTekstuuri() != null) { 
            objekti.annaTekstuuri().bind(0);
        }
        else virheTekstuuri.bind(0);
        
        Matrix4f objektinSijainti = new Matrix4f().translate(new Vector3f(x * 2, y * 2, z));
        Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
        resultMatrix.mul(objektinSijainti);

        shader.bind();
        shader.nollaaShaderEfektit();
		shader.asetaSampler(0);
		shader.asetaSijainti(resultMatrix);
        shader.setUniform("subcolor", new Vector4f(0f, 0f, 0f, fade));
    }

    protected static void renderöi3dKenttäObjekti(KenttäKohde objekti, float x, float y, float z, Matrix4f cameraMatrix, Shader shader) {
        glEnable(GL_DEPTH_TEST);
        Matrix4f objektinSijainti = new Matrix4f().translate(new Vector3f(x * 2, y * 2, z));
        Matrix4f resultMatrix = new Matrix4f(cameraMatrix);
        resultMatrix.mul(objektinSijainti);

        objekti.liikeY += objekti.annaLiikeNopeus();
        objekti.annaTransform().getRotation().rotateAxis((float)Math.toRadians(objekti.annaPyörimisNopeus()), 0, 1, 0);
        resultMatrix.mul(objekti.annaTransform().getTransformation());

        shader.bind();
        shader.nollaaShaderEfektit();
		shader.asetaSampler(0);
		shader.asetaSijainti(resultMatrix);
        shader.setUniform("subcolor", new Vector4f(0f, 0f, 0f, fade));
        Assets.getModel3D(objekti.anna3dMallinTunniste()).draw();
    }

    private static void renderöiHitboxKehys(Neliö hitbox, Shader shader, Renderöitävä tekstuuri, Matrix4f cameraMatrix) {
        hitbox.render(shader, cameraMatrix, tekstuuri);
    }

    protected static void renderöiShaderEfekti() {
        Shader shader = valitseShader(Peli.huone.annaNimi());
        shader.bind();
        shader.loop();
        shader.asetaSijainti(new Matrix4f());
        Assets.annaTekstuuri("menu_osoitin").bind(0);
        Assets.getModel().render();
    }

    private static Shader valitseShader(String kenttä) {
        switch (kenttä) {
            default -> {
                return vakioShader;
            }
            case "Keimo-baari" -> {
                return värinvaihtoShaderBaari;
            }
            case "Baari_salahuone" -> {
                return värinvaihtoShaderBaariSala;
            }
            case "Kuu" -> {
                return kuuShader;
            }
            case "Metsä_kalja" -> {
                return trippiShader;
            }
        }
    }

    private static Shader valitseKokoRuutuEfektiShader(String kenttä) {
        switch (kenttä) {
            default -> {
                return vakioShader;
            }
            case "Metsä", "Metsä_kalja" -> {
                return metsäShader;
            }
            case "Baari_salahuone" -> {
                return testiShader;
            }
            case "Metsä_boss" -> {
                return väriliukuShader;
            }
        }
    }

    public enum Liike {
        VASEN,
        OIKEA,
        YLÖS,
        ALAS,
    }

    public static boolean liikuYlös = false;
    public static boolean liikuAlas = false;
    public static boolean liikuVasemmalle = false;
    public static boolean liikuOikealle = false;

    public static void liiku(Liike liike) {
        switch (liike) {
            case YLÖS:
                liikuYlös = true;
            break;
            case ALAS:
                liikuAlas = true;
            break;
            case VASEN:
                liikuVasemmalle = true;
            break;
            case OIKEA:
                liikuOikealle = true;
            break;
            case null, default:
            break;
        }
    }

    public static void lopetaLiike(Liike liike) {
        switch (liike) {
            case YLÖS:
                liikuYlös = false;
            break;
            case ALAS:
                liikuAlas = false;
            break;
            case VASEN:
                liikuVasemmalle = false;
            break;
            case OIKEA:
                liikuOikealle = false;
            break;
            case null, default:
                liikuYlös = false;
                liikuAlas = false;
                liikuVasemmalle = false;
                liikuOikealle = false;
            break;
        }
    }

    public static void liikutaPelaajaa() {
        if (liikuYlös & liikuVasemmalle) {
            Pelaaja.kokeileLiikkumista(Suunta.YLÄVASEN);
        }
        else if (liikuAlas & liikuVasemmalle) {
            Pelaaja.kokeileLiikkumista(Suunta.ALAVASEN);
        }
        else if (liikuYlös & liikuOikealle) {
            Pelaaja.kokeileLiikkumista(Suunta.YLÄOIKEA);
        }
        else if (liikuAlas & liikuOikealle) {
            Pelaaja.kokeileLiikkumista(Suunta.ALAOIKEA);
        }
        else {
            if (liikuYlös) {
                Pelaaja.kokeileLiikkumista(Suunta.YLÖS);
            }
            if (liikuAlas) {
                Pelaaja.kokeileLiikkumista(Suunta.ALAS);
            }
            if (liikuVasemmalle) {
                Pelaaja.kokeileLiikkumista(Suunta.VASEN);
            }
            if (liikuOikealle) {
                Pelaaja.kokeileLiikkumista(Suunta.OIKEA);
            }
        }
    }
}
