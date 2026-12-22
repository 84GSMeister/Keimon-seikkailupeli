#version 120

attribute vec3      vertices;
attribute vec2      textures;
varying vec2        tex_coords;
varying vec2        frag_coords;
uniform mat4        projection;

void main() {
    tex_coords = textures;
	frag_coords = tex_coords;
    gl_Position = projection * vec4(vertices, 1);
}