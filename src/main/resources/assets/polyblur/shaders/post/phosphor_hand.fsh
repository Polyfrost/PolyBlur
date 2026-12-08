#version 330
//? if >=26.3
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D DiffuseSampler; // current frame with blurred world and sharp hand on top
uniform sampler2D PrevSampler;    // previous final frame used as phosphor feedback history
uniform sampler2D WorldSampler;   // snapshot taken before the hand with blurred world only

//? if >=26.3 {
layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;
//?}
//? if <26.3 {
//in vec2 texCoord;
//
//out vec4 fragColor;
//?}

layout(std140) uniform BlurConfig {
    float Strength;
    float Mode;
    float WorldStrength;
    float Frame;
};

float dither() {
    float spatial = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    return (fract(spatial + Frame * 0.618034) - 0.5) * (0.999 / 255.0);
}

void main() {
    vec4 curr = textureLod(DiffuseSampler, texCoord, 0.0);
    vec4 prev = textureLod(PrevSampler, texCoord, 0.0);
    vec4 world = textureLod(WorldSampler, texCoord, 0.0);

    float diff = length(curr.rgb - world.rgb);
    float mask = smoothstep(0.003, 0.02, diff);

    bool stillBlur = WorldStrength > 0.0;
    float feedback = clamp(stillBlur ? mix(WorldStrength, Strength, mask) : Strength, 0.0, 0.999);

    float noise = dither();
    vec3 phosphor;
    if (Mode < 0.5) {
        // weighted max
        phosphor = max(prev.rgb * feedback + noise, curr.rgb);
    } else if (Mode < 1.5) {
        // linear mix
        phosphor = mix(curr.rgb, prev.rgb, feedback) + noise;
    } else {
        // alpha decay
        float a = feedback;
        phosphor = prev.rgb * a + curr.rgb * (1.0 - a) + noise;
    }

    fragColor = vec4(stillBlur ? phosphor : mix(world.rgb, phosphor, mask), 1.0);
}
