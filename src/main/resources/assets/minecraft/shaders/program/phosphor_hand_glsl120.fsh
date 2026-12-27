#version 120

uniform sampler2D DiffuseSampler; // current frame with blurred world and sharp hand on top
uniform sampler2D PrevSampler;    // previous final frame used as phosphor feedback history
uniform sampler2D WorldSampler;   // snapshot taken before the hand with blurred world only

varying vec2 texCoord;

uniform float BlendFactor = 0.7;
uniform float Mode = 1.0;
uniform float DitherPhase = 0.0;

float dither() {
    float spatial = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    return (fract(spatial + DitherPhase) - 0.5) * (0.999 / 255.0);
}

void main() {
    vec4 curr = texture2D(DiffuseSampler, texCoord);
    vec4 prev = texture2D(PrevSampler, texCoord);
    vec4 world = texture2D(WorldSampler, texCoord);

    float diff = length(curr.rgb - world.rgb);
    float mask = smoothstep(0.003, 0.02, diff);

    float feedback = clamp(BlendFactor, 0.0, 0.9995);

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

    gl_FragColor = vec4(mix(world.rgb, phosphor, mask), 1.0);
}
