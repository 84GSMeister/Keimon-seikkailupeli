package keimo.keimoengine.grafiikat.guikomponentit;

import keimo.keimoengine.fontit.KeimoFontit;
import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.objekti2d.Model;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;
import keimo.seikkailupeli.assets.Assets;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.*;

public class TekstiKomponentti extends Komponentti {

    private static int bitmapLeveys, bitmapKorkeus;
    private static Map<Integer, CharInfo> characterMap = new HashMap<>();
    private static Shader tekstiShader = Assets.annaShader("tekstishader");
    private static int tekstuuriId;
    private Model model;
    private int tekstinLeveys = 1, tekstinKorkeus = 1;
    private String edellinenTeksti = "";

    private String alkuTeksti = "";
    private Väri alkuVäri;

    public TekstiKomponentti(float scaleX, float scaleY, float offsetX, float offsetY) {
        super(scaleX, scaleY, offsetX, offsetY);
    }

    public TekstiKomponentti(float scaleX, float scaleY, float offsetX, float offsetY, String teksti, Väri väri) {
        super(scaleX, scaleY, offsetX, offsetY);
        this.alkuTeksti = teksti;
        this.alkuVäri = väri;
    }
    
    public static void generateBitmap() {
        Font font = KeimoFontit.fontti_keimo_100;
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setFont(font);
        FontMetrics fontMetrics = g2d.getFontMetrics();

        int estimatedWidth = 9 * font.getSize();
        bitmapLeveys = 0;
        bitmapKorkeus = fontMetrics.getHeight();
        int x = 0;
        int y = (int)(fontMetrics.getHeight() * 1f);

        for (int i = 0; i < 9000; i++) {
            try {    
                if (font.canDisplay(i)) {
                    CharInfo charInfo = new CharInfo(x, y, fontMetrics.charWidth(i), fontMetrics.getHeight());
                    characterMap.put(i, charInfo);
                    bitmapLeveys = Math.max(x + fontMetrics.charWidth(i), bitmapLeveys);

                    x += charInfo.width;
                    if (x > estimatedWidth) {
                        x = 0;
                        y += fontMetrics.getHeight() * 1f;
                        bitmapKorkeus += fontMetrics.getHeight();
                    }
                }
            }
            catch (Exception e) {
                System.out.println("vihre merkissä " + i);
                e.printStackTrace();
            }
        }
        bitmapKorkeus += fontMetrics.getHeight();
        g2d.dispose();

        img = new BufferedImage(bitmapLeveys, bitmapKorkeus, BufferedImage.TYPE_INT_ARGB);
        g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setFont(font);
        g2d.setColor(Color.WHITE);
        for (int i = 0; i < 9000; i++) {
            if (font.canDisplay(i)) {
                CharInfo info = characterMap.get(i);
                info.calculateTextureCoordinates(bitmapLeveys, bitmapKorkeus);
                g2d.drawString("" + (char)i, info.sourceX, info.sourceY);
            }
        }
        g2d.dispose();
        int[] pixels_raw = new int[bitmapLeveys * bitmapKorkeus];
        pixels_raw = img.getRGB(0, 0, bitmapLeveys, bitmapKorkeus, null, 0, bitmapLeveys);
        ByteBuffer pixels = BufferUtils.createByteBuffer(bitmapLeveys * bitmapKorkeus * 4);

        for (int i = 0; i < bitmapLeveys; i++) {
            for (int j = 0; j < bitmapKorkeus; j++) {
                try {
                    int pixel = pixels_raw[i * bitmapKorkeus + j];
                    byte alpha = (byte)((pixel >> 24) & 0xFF);
                    for (int k = 0; k < 4; k++) {
                        pixels.put(alpha);
                    }
                }
                catch (ArrayIndexOutOfBoundsException aioobe) {
                    System.out.println("Texture pixel index out of bounds: " + i + " " + j);
                    aioobe.printStackTrace();
                }
            }
        }

        pixels.flip();
        if (Thread.currentThread().getName().equals("Keimo Engine -Renderöintisäie")) {
            tekstuuriId = glGenTextures();
            glBindTexture(GL_TEXTURE_2D, tekstuuriId);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, bitmapLeveys, bitmapKorkeus, 0, GL_RGBA, GL_UNSIGNED_BYTE, pixels);
            glGenerateMipmap(GL_TEXTURE_2D);
            Renderöitävä.tekstuureja++;
            pixels.clear();
        }
        
        //exportFontImageAsFile(img);
    }

    // Luo kuvatiedosto fontista.
    public static void exportFontImageAsFile(BufferedImage img) {
        try {
            File fontImageFile = new File("tiedostot/fontit/fontti_renderöity.png");
            ImageIO.write(img, "png", fontImageFile);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    static class CharInfo {

        public int sourceX;
        public int sourceY;
        public int width;
        public int height;

        public Vector2f[] textureCoordinates = new Vector2f[4];

        public CharInfo(int sourceX, int sourceY, int width, int height) {
            this.sourceX = sourceX;
            this.sourceY = sourceY;
            this.width = width;
            this.height = height;
            calculateTextureCoordinates(bitmapLeveys, bitmapKorkeus);
        }

        public void calculateTextureCoordinates(int fontWidth, int fontHeight) {
            float x0 = (float)(sourceX) / (float)fontWidth;
            float x1 = (float)(sourceX + width) / (float)fontWidth;
            float y0 = (float)(sourceY+20 - height) / (float)fontHeight;
            float y1 = (float)(sourceY+20) / (float)fontHeight;

            textureCoordinates[0] = new Vector2f(x0, y0);
            textureCoordinates[1] = new Vector2f(x1, y0);
            textureCoordinates[2] = new Vector2f(x1, y1);
            textureCoordinates[3] = new Vector2f(x0, y1);
        }
    }

    private CharInfo getCharacter(int codepoint) {
        return characterMap.getOrDefault(codepoint, new CharInfo(198, 440, 98, 110));
    }

    public void renderöiAlkuTeksti(Ikkuna ikkuna, boolean menu) {
        renderöiTeksti(alkuTeksti, ikkuna, 0, 1, alkuVäri, menu);
    }

    public void renderöiTeksti(String teksti, Ikkuna ikkuna) {
        renderöiTeksti(teksti, ikkuna, 0, 1, Väri.musta);
    }

    public void renderöiTeksti(String teksti, Ikkuna ikkuna, int rivinPituus, int riviMäärä, Väri väri) {
        renderöiTeksti(teksti, ikkuna, rivinPituus, riviMäärä, väri, false);
    }

    /**
     * Renderöi teksti komponentin sisään.
     * @param teksti Tulostettava teksti
     * @param rivinPituus Montako merkkiä tekstiä tulostetaan ennen rivinvaihtoa. 0 = rajaton
     * @param riviMäärä Montako riviä tekstiä tulostetaan ennen scrollausta.
     * @param väri Tekstin väri
     * @param menu Skaalaa komponentti 4:3 kuvasuhteeseen (reunoille mustat palkit suuremmilla kuvasuhteilla). Valikoita varten.
     */
    public void renderöiTeksti(String teksti, Ikkuna ikkuna, int rivinPituus, int riviMäärä, Väri väri, boolean menu) {
        if (teksti != null && !teksti.equals(edellinenTeksti)) {
            if (rivinPituus != 0 && riviMäärä == 0) {
                tekstinLeveys = rivinPituus;
                tekstinKorkeus = teksti.length()/rivinPituus +1;
            }
            else if (rivinPituus == 0) {
                tekstinLeveys = teksti.length();
                tekstinKorkeus = 1;
            }
            else {
                tekstinLeveys = rivinPituus;
                tekstinKorkeus = riviMäärä;
            }
            char[][] merkkitaulu = new char[tekstinLeveys][tekstinKorkeus];
            int sananPituus = 0;
            int vapaaTilaRivillä = rivinPituus;
            int merkkiX = 0, merkkiY = 0;
            String merkitVälinJälkeen = "";
            int scroll = 0;
            for (int i = 0; i < teksti.length(); i++) {
                if (teksti.charAt(i) == ' ') {
                    vapaaTilaRivillä -= (sananPituus +1);
                    sananPituus = 0;
                    merkitVälinJälkeen = "";
                }
                else {
                    sananPituus++;
                    if (sananPituus >= rivinPituus) sananPituus = rivinPituus;
                    merkitVälinJälkeen += teksti.charAt(i);
                }
                if (sananPituus > vapaaTilaRivillä) {
                    if (sananPituus < rivinPituus) {
                        if (scroll == 0) {
                            for (int j = rivinPituus-1; j > rivinPituus-1-merkitVälinJälkeen.length(); j--) {
                                merkkitaulu[j][merkkiY-scroll] = ' ';
                                teksti += " ";
                            }
                        }
                    }
                    merkkiX = 0;
                    merkkiY++;
                    if (merkkiY >= tekstinKorkeus) scroll = merkkiY - tekstinKorkeus + 1;
                    i -= sananPituus;
                    sananPituus = 0;
                    vapaaTilaRivillä = rivinPituus;
                }
                else {
                    if (merkkiX < tekstinLeveys && merkkiY-scroll < tekstinKorkeus) {
                        merkkitaulu[merkkiX][merkkiY-scroll] = teksti.charAt(i);
                    }
                    merkkiX++;
                }
            }

            ArrayList<Float> verticesList = new ArrayList<>();
            ArrayList<Integer> indicesList = new ArrayList<>();
            ArrayList<Float> texCoordList = new ArrayList<>();
            for (int y = 0; y < tekstinKorkeus; y++) {
                for (int x = 0; x < tekstinLeveys; x++) {
                    if (y * tekstinLeveys + x < teksti.length()) {
                        verticesList.add(-1f+2*x); verticesList.add(1f -2*(y) +scroll); verticesList.add(0f);
                        verticesList.add(1f+2*x); verticesList.add(1f -2*(y) +scroll); verticesList.add(0f);
                        verticesList.add(1f+2*x); verticesList.add(-1f -2*(y) +scroll); verticesList.add(0f);
                        verticesList.add(-1f+2*x); verticesList.add(-1f -2*(y) +scroll); verticesList.add(0f);

                        indicesList.add(0 + 4*x + 4*tekstinLeveys*(y + scroll)); indicesList.add(1 + 4*x + 4*tekstinLeveys*(y + scroll)); indicesList.add(2 + 4*x + 4*tekstinLeveys*(y + scroll));
                        indicesList.add(2 + 4*x + 4*tekstinLeveys*(y + scroll)); indicesList.add(3 + 4*x + 4*tekstinLeveys*(y + scroll)); indicesList.add(0 + 4*x + 4*tekstinLeveys*(y + scroll));

                        char merkki = merkkitaulu[x][y];
                        Vector2f[] texCoords = getCharacter(merkki).textureCoordinates;
                        texCoordList.add(texCoords[0].x); texCoordList.add(texCoords[0].y);
                        texCoordList.add(texCoords[1].x); texCoordList.add(texCoords[1].y);
                        texCoordList.add(texCoords[2].x); texCoordList.add(texCoords[2].y);
                        texCoordList.add(texCoords[3].x); texCoordList.add(texCoords[3].y);
                    }
                }
            }
            float[] vertices = new float[verticesList.size()];
            for (int i = 0; i < verticesList.size(); i++) {
                vertices[i] = verticesList.get(i);
            }
            int[] indices = new int[indicesList.size()];
            for (int i = 0; i < indicesList.size(); i++) {
                indices[i] = indicesList.get(i);
            }
            float[] texture = new float[texCoordList.size()];
            for (int i = 0; i < texCoordList.size(); i++) {
                texture[i] = texCoordList.get(i);
            }
            model = new Model(vertices, texture, indices);
            edellinenTeksti = teksti;
        }
        tekstiShader = Assets.annaShader("tekstishader");
        tekstiShader.bind();
        Matrix4f tekstiKomponenttiMatriisi = new Matrix4f();
        tekstiKomponenttiMatriisi.translate(offsetX, offsetY, 0);
        tekstiKomponenttiMatriisi.scale(scaleX, scaleY, 1);
        if (menu) tekstiKomponenttiMatriisi = skaalaaPiirtoalueKuvasuhteenMukaan(tekstiKomponenttiMatriisi, ikkuna);
        Matrix4f tekstiSisäMatriisi = new Matrix4f(tekstiKomponenttiMatriisi);
        float translateX = (float)(tekstinLeveys-1)/tekstinLeveys;
        float translateY = (float)(tekstinKorkeus-1)/tekstinKorkeus;
        tekstiSisäMatriisi.translate(-translateX, translateY, 0);
        tekstiSisäMatriisi.scale(1f/tekstinLeveys, 1f/tekstinKorkeus, 1);
        //tekstiSisäMatriisi = skaalaaPiirtoalueKuvasuhteenMukaan(tekstiSisäMatriisi, ikkuna);
        tekstiShader.asetaSijainti(tekstiSisäMatriisi);
        tekstiShader.setUniform("color", new Vector4f(1f-väri.getRed()/255f, 1f-väri.getGreen()/255f, 1f-väri.getBlue()/255f, 0));
        glBindTexture(GL_TEXTURE_2D, tekstuuriId);
        if (model != null) model.render();
    }

    // Venytä kuva 4:3 piirtoalueeseen valikoissa. Sen isommilla kuvasuhteilla tulee mustat palkit.
    private Matrix4f skaalaaPiirtoalueKuvasuhteenMukaan(Matrix4f sijaintiMatriisi, Ikkuna ikkuna) {
        if (ikkuna.getWidth() > 0 && ikkuna.getHeight() > 0) {
            if ((float)ikkuna.getWidth() / (float)ikkuna.getHeight() > 4f / 3f) {
                sijaintiMatriisi.scale(((float)ikkuna.getHeight()/(float)ikkuna.getWidth()) * (4f/3f), 1f, 1f);
            }
        }
        return sijaintiMatriisi;
    }
}
