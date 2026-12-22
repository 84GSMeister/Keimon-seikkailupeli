package keimo.seikkailupeli.ruudut;

import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.guikomponentit.TekstiKomponentti;
import keimo.keimoengine.grafiikat.objekti3d.Material;
import keimo.keimoengine.grafiikat.objekti3d.Mesh3D;
import keimo.keimoengine.grafiikat.objekti3d.Model3D;
import keimo.keimoengine.grafiikat.objekti3d.TextureCache;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.huone.Huone;
import keimo.seikkailupeli.objektit.maastot.Maasto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

/**
 *  Yksittäisten elementtien testausta varten. Tänne pääsee tarinaruudusta painamalla F9.
 */

public class SimulaatioRuutu {

    private static float kameranSijX = 0;
    private static float kameranSijY = 0;
    private static float kameranSijZ = 0;
    private static float askel = 0.25f;
    private static Model3D testiModel;
    private static int painallukset = 0;
    private static TekstiKomponentti teksti;
    private static Random random = new Random();

    public static void renderöi(Shader shader, Ikkuna window) {
        if (teksti == null) {
            teksti = new TekstiKomponentti(1, 1, 0, 0);
        }
        else {
            String testiTeksti = "";
            for (int i = 0; i < 10; i++) {
                char merkki = (char)random.nextInt(65, 90);
                testiTeksti += merkki;
            }
            teksti.renderöiTeksti(testiTeksti, window);
            //teksti.renderöiTeksti("Testataan tulostaa tähän jotain tekstiä.", 5, shader, tekstinSijainti);
        }
    }

    // public static void renderöi(Shader shader, Ikkuna window) {
    //     shader.bind();
    //     shader.nollaaShaderEfektit();
    //     if (testiModel == null) {
    //         testiModel = luoModel(40);
    //         tekstiTT = new TekstiFreeType("tiedostot/tekstit/abcd.txt", 50, 50);
    //         //EmbeddedFrameDemo.init(window);
    //     }
    //     Huone h = Peli.annaHuoneKartta().get(0);
    //     Maasto[][] maasto = h.annaHuoneenMaastoSisältö();
    //     if (maasto != null) {
    //         Renderöitävä[][] tekstuurit = new Renderöitävä[10][10];
    //         for (int y = 0; y < 10; y++) {
    //             for (int x = 0; x < 10; x++) {
    //                 tekstuurit[x][y] = maasto[x][y].annaTekstuuri();
    //             }
    //         }
    //         renderöiModel(shader, window, testiModel);
    //         renderöiModel(shader, window, Assets.getModel3D("tölkki"));
    //     }

    //     //tekstiTT.render2(shader);
    //     tekstiTT.renderText(shader);
    // }

    // private static void renderöi10x10Tile(Shader shader, Ikkuna ikkuna, Maasto m, Renderöitävä[][] tekstuurit) {
    //     if (Assets.annaTileTekstuurit().containsKey(m.annaTekstuurinNimi())) Assets.annaTileTekstuurit().get(m.annaTekstuurinNimi()).bind(0);
	// 	else Assets.annaTekstuuri("vakio").bind(0);
    //     int x = m.annaSijX();
    //     int y = m.annaSijY();
	// 	Matrix4f tilenSijainti = new Matrix4f().translate(new Vector3f(x * 2, -y * 2, 0));
    //     Matrix4f cameraMatrix = new Matrix4f(ikkuna.getView()).scale(32);
    //     Matrix4f resultMatrix = new Matrix4f(cameraMatrix.translate(new Vector3f(-kameranSijX, -kameranSijY, 0)));
    //     resultMatrix.mul(tilenSijainti);
        
    //     shader.bind();
    //     shader.nollaaShaderEfektit();
	// 	shader.asetaSampler(0);
	// 	shader.asetaSijainti(resultMatrix);
		
	// 	Model model = Assets.annaMoniTileModel(10);
	// 	model.render();
    // }

    private static void renderöiModel(Shader shader, Ikkuna ikkuna, Model3D model) {
        Matrix4f perspectiveMatrix = new Matrix4f().setPerspective((float)Math.toRadians(90), 1, 0.001f, 1000);
        Matrix4f lookMatrix4f = new Matrix4f().setLookAt(0, 0, -2, 0, 0, 0, 0, 1, 0);
        Matrix4f cameraMatrix = perspectiveMatrix.mul(lookMatrix4f).scale(0.1f);
        Matrix4f resultMatrix = new Matrix4f(cameraMatrix.translate(new Vector3f(kameranSijX/4f, -kameranSijY/4f, kameranSijZ/4f)));
        shader.bind();
        shader.nollaaShaderEfektit();
		shader.asetaSampler(0);
		shader.asetaSijainti(resultMatrix);
		
		model.draw();
    }

    public static void testi() {
        painallukset++;
    }

    public static void liikutaKameraa(String suunta) {
        switch (suunta) {
            case "vasen": kameranSijX -= askel; break;
            case "oikea": kameranSijX += askel; break;
            case "ylös": kameranSijY += askel; break;
            case "alas": kameranSijY -= askel; break;
            case "eteen": kameranSijZ -= askel; break;
            case "taakse": kameranSijZ += askel; break;
            case null, default: return;
        }
    }

    private static Model3D luoModel(int koko) {
        String modelId = "testimodel";
        List<Material> materialList = new ArrayList<>();
        HashMap<Integer, Integer> texIdMap = new HashMap<>();
        Material defaultMaterial = new Material();
        TextureCache textureCache = TextureCache.getTextureCache();
        int materialId = 0;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            String texturePath = "tiedostot/kuvat/pelaaja_og.png";
            Huone h = Peli.annaHuoneKartta().get(0);
            if (h != null) {
                for (int y = 0; y < h.annaKoko(); y++) {
                    for (int x = 0; x < h.annaKoko(); x++) {
                        Maasto m = h.annaHuoneenMaastoSisältö()[x][y];
                        texturePath = "tiedostot/kuvat/maasto/" + m.annaKuvanTiedostoNimi();
                        Material material;
                        int texId = 0;
                        if (textureCache.getTexture(texturePath) != null) {
                            texId = textureCache.getTexture(texturePath).annaId();
                        }
                        if (!texIdMap.containsKey(texId)) {
                            textureCache.createTexture(texturePath);
                            texIdMap.put(texId, materialId);
                            material = new Material();
                            material.setTexturePath(texturePath);
                            materialId++;
                        }
                        else {
                            try {
                                material = materialList.get(texIdMap.get(materialId));
                            }
                            catch (IndexOutOfBoundsException | NullPointerException e) {
                                material = defaultMaterial;
                                e.printStackTrace();
                            }
                        }
                        ArrayList<Float> verticesList = new ArrayList<>();
                        ArrayList<Integer> indicesList = new ArrayList<>();
                        ArrayList<Float> texCoordList = new ArrayList<>();
                        //for (int y = 0; y < koko; y++) {
                        //    for (int x = 0; x < koko; x++) {
                                verticesList.add(-1f+2*x); verticesList.add(1f +2*y); verticesList.add(0f);
                                verticesList.add(1f+2*x); verticesList.add(1f +2*y); verticesList.add(0f);
                                verticesList.add(1f+2*x); verticesList.add(-1f +2*y); verticesList.add(0f);
                                verticesList.add(-1f+2*x); verticesList.add(-1f +2*y); verticesList.add(0f);

                                indicesList.add(0 + 4*x + 4*koko*y); indicesList.add(1 + 4*x + 4*koko*y); indicesList.add(2 + 4*x + 4*koko*y);
                                indicesList.add(2 + 4*x + 4*koko*y); indicesList.add(3 + 4*x + 4*koko*y); indicesList.add(0 + 4*x + 4*koko*y);

                                texCoordList.add(0f); texCoordList.add(0f);
                                texCoordList.add(1f); texCoordList.add(0f);
                                texCoordList.add(1f); texCoordList.add(1f);
                                texCoordList.add(0f); texCoordList.add(1f);
                        //    }
                        //}
                        float[] vertices = new float[verticesList.size()];
                        for (int i = 0; i < verticesList.size(); i++) {
                            vertices[i] = verticesList.get(i);
                        }
                        int[] indices = new int[indicesList.size()];
                        for (int i = 0; i < indicesList.size(); i++) {
                            indices[i] = indicesList.get(i);
                        }
                        float[] texCoords = new float[texCoordList.size()];
                        for (int i = 0; i < texCoordList.size(); i++) {
                            texCoords[i] = texCoordList.get(i);
                        }

                        Mesh3D mesh = new Mesh3D(vertices, texCoords, indices);
                        material.getMeshList().add(mesh);
                        if (!materialList.contains(material)) {
                            materialList.add(material);
                        }
                    }
                }
            }
            
            if (texturePath != null && texturePath.length() > 0) {
                defaultMaterial.setTexturePath(texturePath);
                textureCache.createTexture(defaultMaterial.getTexturePath());
                defaultMaterial.setDiffuseColor(Material.DEFAULT_COLOR);
            }
        }
        
        // ArrayList<Float> verticesList = new ArrayList<>();
        // ArrayList<Integer> indicesList = new ArrayList<>();
        // ArrayList<Float> texCoordList = new ArrayList<>();
        // for (int y = 0; y < koko; y++) {
        //     for (int x = 0; x < koko; x++) {
        //         verticesList.add(-1f+2*x); verticesList.add(1f +2*y); verticesList.add(0f);
        //         verticesList.add(1f+2*x); verticesList.add(1f +2*y); verticesList.add(0f);
        //         verticesList.add(1f+2*x); verticesList.add(-1f +2*y); verticesList.add(0f);
        //         verticesList.add(-1f+2*x); verticesList.add(-1f +2*y); verticesList.add(0f);

        //         indicesList.add(0 + 4*x + 4*koko*y); indicesList.add(1 + 4*x + 4*koko*y); indicesList.add(2 + 4*x + 4*koko*y);
        //         indicesList.add(2 + 4*x + 4*koko*y); indicesList.add(3 + 4*x + 4*koko*y); indicesList.add(0 + 4*x + 4*koko*y);

        //         texCoordList.add(0f); texCoordList.add(0f);
        //         texCoordList.add(1f); texCoordList.add(0f);
        //         texCoordList.add(1f); texCoordList.add(1f);
        //         texCoordList.add(0f); texCoordList.add(1f);
        //     }
        // }
        // float[] vertices = new float[verticesList.size()];
        // for (int i = 0; i < verticesList.size(); i++) {
        //     vertices[i] = verticesList.get(i);
        // }
        // int[] indices = new int[indicesList.size()];
        // for (int i = 0; i < indicesList.size(); i++) {
        //     indices[i] = indicesList.get(i);
        // }
        // float[] texCoords = new float[texCoordList.size()];
        // for (int i = 0; i < texCoordList.size(); i++) {
        //     texCoords[i] = texCoordList.get(i);
        // }

        // Mesh3D mesh = new Mesh3D(vertices, texCoords, indices);
        // defaultMaterial.getMeshList().add(mesh);
        if (!defaultMaterial.getMeshList().isEmpty()) {
            materialList.add(defaultMaterial);
        }
        System.out.println("materiaaleja: " + materialList.size());
        int meshejä = 0;
        for (Material m : materialList) {
            meshejä += m.getMeshList().size();
        }
        System.out.println("meshejä: " + meshejä);

        return new Model3D(modelId, materialList);
    }
}
