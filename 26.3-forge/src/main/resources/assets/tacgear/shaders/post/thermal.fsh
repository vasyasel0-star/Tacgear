#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:globals.glsl>

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    vec3 c = texture(InSampler, texCoord).rgb;
    float l = dot(c, vec3(0.299, 0.587, 0.114));
    float noise = fract(sin(dot(texCoord * ScreenSize + fract(GameTime * 1200.0) * 97.0, vec2(12.9898, 78.233))) * 43758.5453);
    vec3 color = vec3(0.02, 0.09, 0.03) + vec3(0.10, 0.78, 0.16) * pow(l, 0.7) * 0.85;
    color = mix(color, vec3(0.95, 1.0, 0.82), smoothstep(0.78, 0.92, l));
    color += (noise - 0.5) * 0.07;
    fragColor = vec4(color, 1.0);
}
