#version 330

uniform sampler2D DiffuseSampler;
uniform sampler2D PrevSampler;

in vec2 texCoord;
out vec4 fragColor;

uniform vec2 InSize;

uniform float Feedback = 0.0;

void main() {
    vec4 curr = textureLod(DiffuseSampler, texCoord, 0.0);
    vec4 prev = textureLod(PrevSampler, texCoord, 0.0);

    // a bounded running average of recent frames; Feedback is 0 when the camera settles
    fragColor = vec4(mix(curr.rgb, prev.rgb, clamp(Feedback, 0.0, 0.98)), 1.0);
}
