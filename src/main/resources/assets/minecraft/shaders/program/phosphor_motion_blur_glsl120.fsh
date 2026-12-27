#version 120

uniform sampler2D PrevSampler;

uniform vec2 InSize;

uniform float BlendFactor;
uniform float Mode;
uniform float DitherPhase;

float dither() {
    float spatial = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    return (fract(spatial + DitherPhase) - 0.5) * (0.999 / 255.0);
}

void main() {
    // blur by TheKodeToad in Sol Client credit to them
    // https://stackoverflow.com/questions/37913286/glsl-motion-blur-post-processing-2-textures-going-to-the-shader-are-the-same

    vec3 prev = texture2D(PrevSampler, gl_FragCoord.xy / InSize).rgb;

    if (Mode < 0.5) {
        gl_FragColor = vec4(prev * BlendFactor + dither(), 1.0);
    } else {
        gl_FragColor = vec4(prev + (BlendFactor > 0.5 ? dither() / BlendFactor : 0.0), 1.0);
    }
}
