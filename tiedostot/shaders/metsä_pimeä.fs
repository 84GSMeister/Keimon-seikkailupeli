#version 120

uniform sampler2D sampler;
uniform vec4 color;
varying vec2 tex_coords;

void main() {
	gl_FragColor = 0.6*vec4(0.0, 0.0, 0.0, 1.0);
}