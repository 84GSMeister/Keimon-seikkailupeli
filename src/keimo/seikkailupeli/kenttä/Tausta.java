package keimo.seikkailupeli.kenttä;

import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.keimoengine.grafiikat.objekti2d.Model;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.seikkailupeli.assets.Assets;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public class Tausta {

    private static Renderöitävä virheTekstuuri = Assets.annaTaustaTekstuuri("vakio");
	private static Shader taustaShader = Assets.annaShader("tausta");
	public static boolean häivytäTausta = false;

	public static void render(String tausta, float x, float y, float z, Matrix4f cameraMatrix, float fade) {
		taustaShader.bind();
		if (Assets.annaTaustaTekstuurit().containsKey(tausta)) Assets.annaTaustaTekstuurit().get(tausta).bind(0);
		else virheTekstuuri.bind(0);

		Matrix4f taustanSijainti = new Matrix4f();
		taustanSijainti.translate(x, y, z);
        Matrix4f resultMatrix = cameraMatrix.mul(taustanSijainti);
		
		taustaShader.asetaSampler(0);
		taustaShader.asetaSijainti(resultMatrix);
		taustaShader.setUniform("subcolor", new Vector4f(fade, fade, fade, 0f));
		
		Model model = Assets.getModel();
		model.render();
	}
}
