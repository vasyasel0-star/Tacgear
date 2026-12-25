#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec3 c = texture(DiffuseSampler, texCoord).rgb;
    float l = dot(c, vec3(0.299, 0.587, 0.114));
    float noise = fract(sin(dot(texCoord * OutSize + Time * 97.0, vec2(12.9898, 78.233))) * 43758.5453);
    vec3 color = vec3(0.02, 0.09, 0.03) + vec3(0.10, 0.78, 0.16) * pow(l, 0.7) * 0.85;
    color = mix(color, vec3(0.95, 1.0, 0.82), smoothstep(0.78, 0.92, l));
    color += (noise - 0.5) * 0.07;
    fragColor = vec4(color, 1.0);
}
