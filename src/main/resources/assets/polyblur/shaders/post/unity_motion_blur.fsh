#version 330
//? if >=26.3
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D DiffuseSampler;

//? if >=26.3 {
layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;
//?}
//? if <26.3 {
//in vec2 texCoord;
//
//out vec4 fragColor;
//?}

layout(std140) uniform MotionBlurConfig {
    vec4 Reproj0;
    vec4 Reproj1;
    vec4 Reproj2;
    float VelScale;
    float Intensity;
    float SampleScale;
    float MaxSamples;
    float Jitter;
};

float gnoise(vec2 p) {
    return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
}

void main() {
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 p = vec3(ndc, 1.0);
    vec3 prev = vec3(dot(Reproj0.xyz, p), dot(Reproj1.xyz, p), dot(Reproj2.xyz, p));
    vec2 vel = (ndc - prev.xy / max(prev.z, 1e-4)) * VelScale;

    float len = length(vel);
    if (len < 1e-5) {
        fragColor = textureLod(DiffuseSampler, texCoord, 0.0);
        return;
    }
    if (len > Intensity) {
        vel *= Intensity / len;
        len = Intensity;
    }

    float pixels = length(vel * vec2(textureSize(DiffuseSampler, 0)));
    int n = int(clamp(min(4.0 + len * SampleScale, pixels), 4.0, MaxSamples));

    float j = (gnoise(gl_FragCoord.xy) - 0.5) * Jitter;
    vec3 acc = vec3(0.0);
    float total = 0.0;
    for (int i = 0; i < n; i++) {
        float t = (float(i) + 0.5 + j) / float(n) - 0.5;
        float w = 1.0 - abs(t) * 2.0;
        acc += textureLod(DiffuseSampler, texCoord + vel * t, 0.0).rgb * w;
        total += w;
    }

    fragColor = total > 0.0 ? vec4(acc / total, 1.0) : textureLod(DiffuseSampler, texCoord, 0.0);
}
