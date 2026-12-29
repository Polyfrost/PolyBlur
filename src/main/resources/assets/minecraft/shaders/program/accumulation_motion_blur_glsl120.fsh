#version 120

uniform sampler2D DiffuseSampler;
uniform sampler2D PrevSampler;

varying vec2 texCoord;

uniform vec2 InSize;

uniform float Feedback = 0.0;

void main() {
    vec4 curr = texture2D(DiffuseSampler, texCoord);
    vec4 prev = texture2D(PrevSampler, texCoord);

    // a bounded running average of recent frames; Feedback is 0 when the camera settles
    gl_FragColor = vec4(mix(curr.rgb, prev.rgb, clamp(Feedback, 0.0, 0.98)), 1.0);
}
