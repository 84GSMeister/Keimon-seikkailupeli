#version 120

uniform float      time;
uniform sampler2D  sampler;
varying vec2       tex_coords;
uniform float      fade;
uniform vec4       addcolor;
uniform vec4       subcolor;

void main() {
    vec4 color = vec4(1.0+sin(time), 1.0+cos(time*1.27), 1.0-sin(time*1.3156), 0.0);
	vec4 fadeColor = vec4(fade, fade, fade, 0);
	gl_FragColor = texture2D(sampler, tex_coords) - color + addcolor - subcolor - fadeColor;
}