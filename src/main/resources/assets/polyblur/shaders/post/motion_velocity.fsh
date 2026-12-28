#version 330
//? if >=26.3
#extension GL_ARB_separate_shader_objects : require

// pass 1 runs before the gui

uniform sampler2D DepthSampler;
uniform sampler2D HistorySampler;

//? if >=26.3 {
layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;
//?}
//? if <26.3 {
//in vec2 texCoord;
//
//out vec4 fragColor;
//?}

layout(std140) uniform VelocityConfig {
    mat4 Reproj;
    vec4 InvRow3;
    vec4 D;
    float MaxVel;
    float TimeScale;
    float ZZeroToOne;
    float Alpha;
};

void main() {
    float depth = textureLod(DepthSampler, texCoord, 0.0).r;
    float ndcZ = (ZZeroToOne > 0.5) ? depth : (depth * 2.0 - 1.0);
    vec4 ndc = vec4(texCoord * 2.0 - 1.0, ndcZ, 1.0);

    vec4 clip = Reproj * ndc;
    vec4 prevClip;
    if (depth >= 0.99999) {
        prevClip = clip;
    } else {
        prevClip = clip / dot(InvRow3, ndc) + D;
    }

    vec2 prevUV = (prevClip.xy / prevClip.w) * 0.5 + 0.5;

    vec2 vel = (texCoord - prevUV) * TimeScale;
    vec2 enc = clamp(vel / MaxVel, -1.0, 1.0) * 0.5 + 0.5;

    // ba holds what rg rounds away, or small steps at high fps would never reach the history
    vec4 h = textureLod(HistorySampler, texCoord, 0.0);
    vec2 v = mix(h.rg + (h.ba - 0.5) / 255.0, enc, Alpha) * 255.0;
    vec2 hi = round(v);
    fragColor = vec4(hi / 255.0, v - hi + 0.5);
}
