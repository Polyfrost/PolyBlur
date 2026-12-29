#version 330
//? if >=26.3
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D DiffuseSampler;
uniform sampler2D PrevSampler;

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
    float Feedback;
};

void main() {
    vec4 curr = textureLod(DiffuseSampler, texCoord, 0.0);
    vec4 prev = textureLod(PrevSampler, texCoord, 0.0);

    // a bounded running average of recent frames; Feedback is 0 when the camera settles
    fragColor = vec4(mix(curr.rgb, prev.rgb, clamp(Feedback, 0.0, 0.98)), 1.0);
}
