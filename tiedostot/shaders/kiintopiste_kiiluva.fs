#version 120

uniform float      time;
uniform sampler2D  sampler;
varying vec2       tex_coords;
uniform float      fade;
uniform vec4       addcolor;
uniform vec4       subcolor;
uniform vec4       himmennys;

void main() {
	vec4 fadeColor = vec4(fade, fade, fade, 0);
	float vari = 0.5*abs(sin(time*2));
	vec4 kiiluvaVari = vec4(vari, vari, vari, 0);
	gl_FragColor = texture2D(sampler, tex_coords) + addcolor - subcolor - himmennys - fadeColor + 0.75*kiiluvaVari;
}