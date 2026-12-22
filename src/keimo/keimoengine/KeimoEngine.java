package keimo.keimoengine;

import keimo.keimoengine.assets.EngineAssets;
import keimo.keimoengine.assets.GUITekstuurit;
import keimo.keimoengine.ikkuna.*;
import keimo.keimoengine.io.Input;
import keimo.keimoengine.ruudut.VirheRuutu;
import keimo.seikkailupeli.PelinAsetukset;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.DecimalFormat;
import java.util.concurrent.locks.LockSupport;

import org.lwjgl.glfw.*;
import static org.lwjgl.glfw.GLFW.*;
import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL11.*;

public abstract class KeimoEngine extends Thread {

	/**
	 * KeimoEngine Alpha versio 1.1.4
	 */

    private String ikkunaTeksti = "KeimoEngine";
	private String ikkunanKuvakeenTiedostoPolku = "";
    private int ikkunanLeveys = 800;
    private int ikkunanKorkeus = 600;
	boolean kokoNäyttö = false;
	public static Ikkuna window;
	public boolean glKäynnistetty = false;
	public static long glfwWindowHandle = 0;
	protected Input syöte;
	public static String kaatoTeksti;
	public static double tavoitePäivitysAika = 1f/6e0f;
	public static double tavoiteFrameAika = 60f;
	public static int frames;
	public static double keskivertoFrameAika = 0;
	boolean pääsäikeenAlustusValmis = false;
	protected boolean latausValmis = false;
	public static boolean vaatiiUudelleenkäynnistyksen = false;
	public static boolean pääsäikeenVirhe = false;

	static DecimalFormat kaksiDesimaalia = new DecimalFormat("##.##");
	static DecimalFormat neljäDesimaalia = new DecimalFormat("##.####");
	
	@Override
	public void run() {
		this.setName("Keimo Engine -säie");
		try {
			init();
		}
		catch (Exception excp) {
			excp.printStackTrace();
		}
	}
		
	protected void init() {
		GLFWErrorCallback.createPrint(System.err).set();
		GLFW_Ikkuna.setCallbacks();
		try {
			//throw new IllegalStateException();
			initGLFW();
		}
		catch (IllegalStateException ise) {
			ise.printStackTrace();

			String viesti = "Grafiikkaikkunan luonti epäonnistui.\n\n" + //
								"Varmista, että sinulla on OpenGL 3.2 -yhteensopiva näytönohjain ja ajurit ajan tasalla.\n\n" + //
								"Nvidia: vähintään Geforce 8000 -sarja\n" + //
								"AMD/ATI: vähintään Radeon HD 2000 -sarja\n" + //
								"Intel: vähintään HD Graphics 4000 -sarja(Ivy Bridge)\n" + //
								"Muut: ei varmaan toimi\n\n" +
								"Sovellus sulkeutuu.";
			String otsikko = "Virhe OpenGL-kirjaston luonnissa.";
			DialogiIkkunat.viestiIkkuna(otsikko, viesti, "ok", "error", false);
		}
	}

	private void initGLFW() {
		Thread peliSäie = new Thread() {
			@Override
			public void run() {
				window = new GLFW_Ikkuna(ikkunaTeksti, kokoNäyttö, ikkunanLeveys, ikkunanKorkeus);
				final Image_parser ikkunanKuvake = Image_parser.load_image(ikkunanKuvakeenTiedostoPolku);
				GLFWImage image = GLFWImage.malloc(); GLFWImage.Buffer imagebf = GLFWImage.malloc(1);
				if (ikkunanKuvake.get_image() != null) {
					image.set(ikkunanKuvake.get_width(), ikkunanKuvake.get_height(), ikkunanKuvake.get_image());
					imagebf.put(0, image);
					glfwSetWindowIcon(window.getWindow(), imagebf);
				}
				
				glfwMakeContextCurrent(0);
				pääsäikeenAlustusValmis = true;

				while (!latausValmis) {
					try {
						// Odota renderöintisäiettä, jotta pelisäie ei ehdi alustaa GL-elementtejä
						glfwPollEvents();
						Thread.sleep(20);
					}
					catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
				pelisäieLoop();
			}
		};
		peliSäie.setName("Keimo Engine -Pääsäie");
		peliSäie.start();


		Thread renderöintiSäie = new Thread() {
			@Override
			public void run() {

				while (!pääsäikeenAlustusValmis) {
					try {
						// Odota pelisäiettä, jotta GL-konteksti saadaan renderöintisäikeelle
						Thread.sleep(50);
					}
					catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
				glfwWindowHandle = window.getWindow();
				if (syöte != null) {
					syöte.asetaIkkuna(glfwWindowHandle);
					window.asetaSyöte(syöte);
				}
				else {
					window.asetaSyöte(new Input() {public void tarkistaSyöte() {}});
					DialogiIkkunat.viestiIkkuna("Ei syötettä", "Syötettä ei ole määritetty!", "ok", "warning", false);
				}
				glfwMakeContextCurrent(glfwWindowHandle);

				// Tehdään kaikki pelin sisällön lataus renderöintisäikeessä.

				GL.createCapabilities();
				glKäynnistetty = true;
				EngineAssets.createModels();
				GUITekstuurit.lataaTekstuurit();

				renderöintiSäikeenLataus();

				renderöintisäieLoop();
			}
		};
		renderöintiSäie.setName("Keimo Engine -Renderöintisäie");
		renderöintiSäie.start();
	}

	protected void pelisäieLoop() {
		double startTime = Kello.annaAika(), passedTime, endTime, unprocessed = 0;
		while (!window.shouldClose()) {
			try {
				tavoitePäivitysAika = 1f/PelinAsetukset.pelinNopeus;
				endTime = Kello.annaAika();
				passedTime = endTime - startTime;
				unprocessed += passedTime;
				startTime = endTime;
				while (unprocessed >= tavoitePäivitysAika) {
					if (unprocessed > 0.05) unprocessed = 0.05;
					unprocessed -= tavoitePäivitysAika;
					// Pelilogiikan voisi laittaa omaan säikeeseen.
					if (!pääsäikeenVirhe) peliLogiikkaLoop(); 
					// Tapahtumankäsittely pääsäikeessä, jotta muut säikeet (renderöinti) eivät jumitu ikkunaa siirrettäessä yms.
					window.annaSyöte().tarkistaSyöteVakio();
					window.update();
				}
				LockSupport.parkNanos(1_000_000);
			}
			catch (Exception e) {
				e.printStackTrace();
				pääsäikeenVirhe = true;
			}
		}
		glKäynnistetty = false;
		glfwTerminate();
		System.exit(0);
	}

	double[] avgFrameTimes = new double[10];
	protected void renderöintisäieLoop() {
		double startTime = Kello.annaAika(), passedTime, endTime, unprocessed = 0;
		while (glKäynnistetty) {
			try {
				tavoiteFrameAika = 1f/PelinAsetukset.pelinNopeus;
				boolean canRender = false;
				endTime = Kello.annaAika();
				passedTime = endTime - startTime;
				unprocessed += passedTime;
				startTime = endTime;
				while (unprocessed >= tavoiteFrameAika) {
					if (unprocessed > 0.05) unprocessed = 0.05;
					unprocessed -= tavoiteFrameAika;
					canRender = true;
					pelinPäivitysLoop(); // Pelin tilan päivityksen kautta kutsutaan useita GL-funktioita, joten helpointa pitää se renderöintisäikeessä.
					if (window.hasResized()) muutaIkkunanKokoa(window);
				}
				if (canRender) {
					renderöi();
				}
				else {
					LockSupport.parkNanos(1_000_000);
				}

				double frameTime = Kello.annaAika() - startTime;
				avgFrameTimes[frames % avgFrameTimes.length] = frameTime;
				keskivertoFrameAika = 0;
				for (int i = 0; i < avgFrameTimes.length; i++) {
					if (avgFrameTimes[i] > 0) keskivertoFrameAika += avgFrameTimes[i];
				}
				keskivertoFrameAika /= avgFrameTimes.length;
				frameTime = 0;
			}
			catch (Exception e) {
				pääsäikeenVirhe = true;
				StringWriter sw = new StringWriter();
				PrintWriter pw = new PrintWriter(sw);
				e.printStackTrace(pw);
				String sStackTrace = sw.toString();
				System.out.println(sStackTrace);
				String viesti = "Käsittelemätön virhe sovelluksessa. Ilmoitathan kehittäjille.\n\nVirhekoodi: \n";
				if (kaatoTeksti == null) viesti += "\nPakotettu kaatuminen\n\n";
				viesti += sStackTrace;
				viesti += "\n\nSovellus sulkeutuu.";
				glDisable(GL_STENCIL_TEST);
				glDisable(GL_DEPTH_TEST);
				VirheRuutu.siirryVirheruutuun(viesti);
			}
		}
		GL.destroy();
	}

	public void renderöi() {
		glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // Tyhjennä framebuffer
		if (pääsäikeenVirhe) {
			VirheRuutu.renderöi(EngineAssets.annaVakioShader(), window);
		}
		else renderLoop();
		window.swapBuffers();
		frames++;
	}

	public void asetaIkkunanKoko(int leveys, int korkeus) {
		this.ikkunanLeveys = leveys;
		this.ikkunanKorkeus = korkeus;
	}

	public void asetaIkkunaTeksti(String otsikko) {
		this.ikkunaTeksti = otsikko;
	}

	public void asetaIkkunanKuvake(String kuvanTiedostoPolku) {
		this.ikkunanKuvakeenTiedostoPolku = kuvanTiedostoPolku;
	}

	public void asetaSyöte(Input syöte) {
		this.syöte = syöte;
	}

	public abstract void renderLoop();

	public abstract void pelinPäivitysLoop();

	public abstract void peliLogiikkaLoop();

	/**
	 * Suorita kaikki pelin alussa tapahtuva lataus (mm. tekstuurit ja muu grafiikka) tässä funktiossa.
	 */
	public abstract void renderöintiSäikeenLataus();

	public void muutaIkkunanKokoa(Ikkuna window) {
		window.muutaKokoa(window.getWidth(), window.getHeight());
	}
}
