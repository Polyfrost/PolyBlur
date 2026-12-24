#version 330

uniform sampler2D DepthSampler;
uniform sampler2D HistorySampler;

in vec2 texCoord;

out vec4 fragColor;

uniform mat4 Reproj;    // prevVP times the inverse of curVP
uniform vec4 InvRow3;   // 4th row of the inverse of curVP
uniform vec4 D;         // prevVP applied to the camera delta as a direction
uniform float MaxVel;
uniform float Alpha;

void main() {
    float depth = textureLod(DepthSampler, texCoord, 0.0).r;
    vec4 ndc = vec4(texCoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);

    vec4 clip = Reproj * ndc;
    vec4 prevClip;
    if (depth >= 0.99999) {
        prevClip = clip;
    } else {
        prevClip = clip / dot(InvRow3, ndc) + D;
    }

    vec2 prevUV = (prevClip.xy / prevClip.w) * 0.5 + 0.5;
    vec2 vel = texCoord - prevUV;
    vec2 enc = clamp(vel / MaxVel, -1.0, 1.0) * 0.5 + 0.5;

    // ba holds what rg rounds away, or small steps at high fps would never reach the history
    vec4 h = textureLod(HistorySampler, texCoord, 0.0);
    vec2 v = mix(h.rg + (h.ba - 0.5) / 255.0, enc, Alpha) * 255.0;
    vec2 hi = round(v);
    fragColor = vec4(hi / 255.0, v - hi + 0.5);
}
