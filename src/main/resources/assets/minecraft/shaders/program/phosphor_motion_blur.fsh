#version 330

uniform sampler2D DiffuseSampler;
uniform sampler2D PrevSampler;

in vec2 texCoord;
out vec4 fragColor;

uniform vec2 InSize;

uniform float BlendFactor = 0.7;
uniform float Mode = 1.0;
uniform float DitherPhase = 0.0;

float dither() {
    float spatial = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    return (fract(spatial + DitherPhase) - 0.5) * (0.999 / 255.0);
}

void main() {
    // blur by TheKodeToad in Sol Client credit to them
    // https://stackoverflow.com/questions/37913286/glsl-motion-blur-post-processing-2-textures-going-to-the-shader-are-the-same

    vec4 curr = textureLod(DiffuseSampler, texCoord, 0.0);
    vec4 prev = textureLod(PrevSampler, texCoord, 0.0);

    float feedback = clamp(BlendFactor, 0.0, 0.9995);

    float noise = dither();
    vec3 blended;
    if (Mode < 0.5) {
        // weighted max
        blended = max(prev.rgb * feedback + noise, curr.rgb);
    } else if (Mode < 1.5) {
        // linear mix
        blended = mix(curr.rgb, prev.rgb, feedback) + noise;
    } else {
        // alpha decay
        float a = feedback;
        blended = prev.rgb * a + curr.rgb * (1.0 - a) + noise;
    }

    fragColor = vec4(blended, 1.0);
}
