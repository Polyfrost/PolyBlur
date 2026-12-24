#version 330

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
out vec4 fragColor;

uniform float Reproj00;
uniform float Reproj01;
uniform float Reproj02;
uniform float Reproj10;
uniform float Reproj11;
uniform float Reproj12;
uniform float Reproj20;
uniform float Reproj21;
uniform float Reproj22;
uniform float VelScale;
uniform float Intensity;
uniform float SampleScale;
uniform float MaxSamples;
uniform float Jitter;
uniform vec2 InSize;

#define Reproj mat3(Reproj00, Reproj10, Reproj20, Reproj01, Reproj11, Reproj21, Reproj02, Reproj12, Reproj22)

float gnoise(vec2 p) {
    return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
}

void main() {
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 prev = Reproj * vec3(ndc, 1.0);
    vec2 vel = (ndc - prev.xy / max(prev.z, 1e-4)) * VelScale;

    float len = length(vel);
    if (len < 1e-5) {
        fragColor = vec4(textureLod(DiffuseSampler, texCoord, 0.0).rgb, 1.0);
        return;
    }
    if (len > Intensity) {
        vel *= Intensity / len;
        len = Intensity;
    }

    float pixels = length(vel * InSize);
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

    fragColor = vec4(total > 0.0 ? acc / total : textureLod(DiffuseSampler, texCoord, 0.0).rgb, 1.0);
}
