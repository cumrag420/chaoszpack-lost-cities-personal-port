#version 150

uniform sampler2D Sampler0;

uniform float SignalTime;
uniform float SignalState;
uniform float PresentationEnabled;
uniform float Curvature;
uniform float Overscan;
uniform float EdgeSoftness;
uniform float MaskExponent;
uniform vec2 MaskScale;
uniform float TubeProjection;
uniform vec2 TubeBow;
uniform float TubeBulge;
uniform float NoiseStrength;
uniform vec2 ScreenSize;
uniform float ScanlineStrength;
uniform float VignetteStrength;
uniform float ChromaticAberration;
uniform float Brightness;
uniform float PhosphorStrength;
uniform float FlickerStrength;
uniform float Saturation;
uniform float HalationStrength;
uniform float GlassStrength;
uniform float TemporalMotion;
uniform float NoiseCellSize;
uniform float NoiseRefreshRate;
uniform float NoiseIntensity;
uniform float InterferenceStrength;
uniform float VerticalRollStrength;
uniform float NoiseSeed;
uniform float PowerOnProgress;
uniform float CalibrationMode;
uniform vec3 ColorTint;
uniform vec3 NoiseTint;
in vec2 texCoord0;
out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float calibrationLine(float coordinate, float divisions, float width) {
    float distanceToLine = abs(fract(coordinate * divisions + 0.5) - 0.5);
    return 1.0 - smoothstep(width, width * 1.8, distanceToLine);
}

vec3 calibrationPattern(vec2 uv) {
    vec2 sourcePosition = uv * 2.0 - 1.0;
    float fineGrid = max(calibrationLine(uv.x, 16.0, 0.020), calibrationLine(uv.y, 9.0, 0.020));
    float majorGrid = max(calibrationLine(uv.x, 4.0, 0.011), calibrationLine(uv.y, 3.0, 0.011));
    float outerBorder = 1.0 - smoothstep(0.010, 0.026,
        min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y)));
    float safeBorder = 1.0 - smoothstep(0.004, 0.012,
        abs(max(abs(sourcePosition.x) / 0.88, abs(sourcePosition.y) / 0.82) - 1.0));
    float circle = 1.0 - smoothstep(0.008, 0.020, abs(length(sourcePosition * vec2(16.0 / 9.0, 1.0)) - 0.34));
    float centerCross = max(1.0 - smoothstep(0.008, 0.022, abs(sourcePosition.x)),
                            1.0 - smoothstep(0.008, 0.022, abs(sourcePosition.y)));

    vec3 pattern = vec3(0.018, 0.025, 0.030);
    pattern = mix(pattern, vec3(0.09, 0.18, 0.20), fineGrid * 0.72);
    pattern = mix(pattern, vec3(0.22, 0.72, 0.68), majorGrid);
    pattern = mix(pattern, vec3(0.94, 0.82, 0.24), safeBorder);
    pattern = mix(pattern, vec3(0.90), circle);
    pattern = mix(pattern, vec3(1.0, 0.34, 0.20), centerCross * 0.72);
    pattern = mix(pattern, vec3(1.0), outerBorder);

    float markerSize = 0.075;
    if (uv.x < markerSize && uv.y > 1.0 - markerSize) pattern = vec3(1.0, 0.12, 0.08);
    if (uv.x > 1.0 - markerSize && uv.y > 1.0 - markerSize) pattern = vec3(0.12, 1.0, 0.18);
    if (uv.x < markerSize && uv.y < markerSize) pattern = vec3(0.10, 0.34, 1.0);
    if (uv.x > 1.0 - markerSize && uv.y < markerSize) pattern = vec3(1.0, 0.18, 0.92);
    return pattern;
}

void main() {
    vec2 centered = texCoord0 * 2.0 - 1.0;
    const vec2 radialWeight = vec2(0.78, 1.00);
    const float quarticWeight = 0.12;
    float radiusSquared = dot(centered * centered, radialWeight);
    float radiusFourth = radiusSquared * radiusSquared;

    vec2 uv;
    vec2 tubeSource = centered;
    if (TubeProjection > 0.5) {

        tubeSource = centered * (vec2(1.0) + TubeBow * centered.yx * centered.yx);

        float tubeBulge = clamp(TubeBulge, 0.0, 0.45);
        vec2 projectedSource = tubeSource
            * (vec2(1.0 - tubeBulge) + tubeBulge * tubeSource * tubeSource);
        uv = projectedSource * 0.5 + 0.5;
    } else {

        float radial = 1.0 + Curvature * radiusSquared
            + Curvature * quarticWeight * radiusFourth;
        vec2 normalization = vec2(
            1.0 + Curvature * radialWeight.x
                + Curvature * quarticWeight * radialWeight.x * radialWeight.x,
            1.0 + Curvature * radialWeight.y
                + Curvature * quarticWeight * radialWeight.y * radialWeight.y
        );
        vec2 curved = centered * radial / max(normalization, vec2(0.001));
        curved /= max(Overscan, 1.0);
        uv = curved * 0.5 + 0.5;
        if (PresentationEnabled < 0.5) {
            uv = texCoord0;
        }
    }

    float softness = max(EdgeSoftness, 0.001);
    float glassMask;
    if (TubeProjection > 0.5) {

        float tubeEdge = max(abs(tubeSource.x), abs(tubeSource.y)) - 1.0;
        glassMask = 1.0 - smoothstep(-softness, softness, tubeEdge);
    } else {
        vec2 glassPosition = abs(centered) / max(MaskScale, vec2(0.001));
        float signedEdge = pow(glassPosition.x, MaskExponent)
            + pow(glassPosition.y, MaskExponent) - 1.0;
        glassMask = 1.0 - smoothstep(-softness, softness, signedEdge);
    }

    float offline = step(0.5, SignalState) * (1.0 - step(4.5, SignalState));
    float motionTime = SignalTime * TemporalMotion;
    float noiseFrame = floor(motionTime * max(NoiseRefreshRate, 1.0));
    float lineSeed = hash(vec2(floor(texCoord0.y * 54.0) + NoiseSeed, noiseFrame));
    uv.x += offline * (lineSeed - 0.5) * 0.032 * InterferenceStrength;

    vec2 pixel = 1.0 / max(ScreenSize, vec2(1.0));
    vec2 channelOffset = vec2(centered.x, 0.30 * centered.y) * ChromaticAberration * pixel;
    vec3 source = vec3(
        texture(Sampler0, clamp(uv + channelOffset, 0.001, 0.999)).r,
        texture(Sampler0, clamp(uv, 0.001, 0.999)).g,
        texture(Sampler0, clamp(uv - channelOffset, 0.001, 0.999)).b
    );
    if (CalibrationMode > 0.5) {
        source = calibrationPattern(uv);
    }
    if (PresentationEnabled < 0.5) {

        fragColor = vec4(source, glassMask);
        return;
    }

    vec2 screenPixel = texCoord0 * max(ScreenSize, vec2(320.0, 180.0));
    float cellSize = max(NoiseCellSize, 1.0);
    vec2 drift = vec2(motionTime * 5.2, -motionTime * 2.8);
    vec2 noiseCell = floor((screenPixel + drift) / cellSize);
    float cellNoise = hash(noiseCell + vec2(noiseFrame + NoiseSeed, noiseFrame * 0.37));
    float macroNoise = hash(floor(noiseCell / vec2(3.0, 2.0))
        + vec2(noiseFrame * 0.53, NoiseSeed - noiseFrame));
    float fineNoise = hash(floor(screenPixel / max(1.0, cellSize * 0.55))
        + vec2(noiseFrame * 1.7 + NoiseSeed, -noiseFrame));
    float snow = mix(macroNoise, cellNoise, 0.78);
    snow = mix(snow, fineNoise, 0.12);
    vec3 signalColor = mix(vec3(0.075), vec3(snow) * NoiseTint, NoiseIntensity);

    float rollPosition = abs(fract(texCoord0.y + motionTime * 0.22) - 0.5);
    float rollingBand = 1.0 - smoothstep(0.07, 0.24, rollPosition);
    signalColor *= 1.0 - rollingBand * 0.34 * VerticalRollStrength;

    if (SignalState > 0.5 && SignalState < 1.5) {
        float initializeRoll = smoothstep(0.0, 0.12, fract(texCoord0.y + motionTime * 0.34));
        float lockBand = 1.0 - smoothstep(0.025, 0.10,
            abs(fract(texCoord0.y - motionTime * 0.41) - 0.5));
        signalColor *= 0.68 + 0.32 * initializeRoll;
        signalColor += vec3(0.16) * lockBand * (0.35 + 0.65 * VerticalRollStrength);
    } else if (SignalState > 1.5 && SignalState < 2.5) {
        signalColor *= vec3(0.82, 0.90, 1.00);
    } else if (SignalState > 2.5 && SignalState < 3.5) {
        float errorBand = step(0.78, hash(vec2(floor(texCoord0.y * 38.0) + NoiseSeed, noiseFrame)));
        signalColor = mix(signalColor, vec3(0.13, 0.01, 0.0), errorBand * (0.42 + 0.46 * InterferenceStrength));
    } else if (SignalState > 3.5 && SignalState < 4.5) {
        float syncDistance = abs(fract(texCoord0.y + motionTime * 0.18) - 0.5);
        float syncBand = 1.0 - smoothstep(0.045, 0.16, syncDistance);
        signalColor *= 0.58 + 0.42 * syncBand;
    } else if (SignalState > 4.5) {
        signalColor *= vec3(0.82, 0.90, 1.0);
    }

    vec3 color = mix(source, signalColor, offline);
    if (SignalState > 4.5) {
        float recoveryLine = 1.0 - smoothstep(0.012, 0.055,
            abs(fract(texCoord0.y + motionTime * 0.08) - 0.5));
        color *= 1.0 - recoveryLine * 0.08 * InterferenceStrength;
    }
    color += (snow - 0.5) * NoiseStrength * (1.0 - offline);

    float luminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
    color = mix(vec3(luminance), color, Saturation);
    color *= ColorTint;

    vec3 halo = CalibrationMode > 0.5 ? source : (
        texture(Sampler0, clamp(uv + vec2(pixel.x * 1.75, 0.0), 0.001, 0.999)).rgb +
        texture(Sampler0, clamp(uv - vec2(pixel.x * 1.75, 0.0), 0.001, 0.999)).rgb +
        texture(Sampler0, clamp(uv + vec2(0.0, pixel.y * 1.75), 0.001, 0.999)).rgb +
        texture(Sampler0, clamp(uv - vec2(0.0, pixel.y * 1.75), 0.001, 0.999)).rgb
    ) * 0.25;
    float haloLuma = max(0.0, dot(halo, vec3(0.2126, 0.7152, 0.0722)) - 0.48);
    color += halo * haloLuma * HalationStrength;

    float scanline = 1.0 - ScanlineStrength
        * (0.5 + 0.5 * sin(gl_FragCoord.y * 3.14159265));
    float triadPhase = mod(floor(gl_FragCoord.x), 3.0);
    vec3 phosphorMask = triadPhase < 1.0
        ? vec3(1.10, 0.94, 0.94)
        : (triadPhase < 2.0 ? vec3(0.94, 1.10, 0.94) : vec3(0.94, 0.94, 1.10));
    color *= mix(vec3(1.0), phosphorMask, PhosphorStrength);
    float vignette = max(0.0, 1.0 - VignetteStrength * radiusSquared);
    float shimmer = 1.0 + FlickerStrength
        * (sin(motionTime * 53.0) + 0.35 * sin(motionTime * 97.0));
    color *= Brightness * scanline * vignette * shimmer;

    if (offline < 0.5 && PowerOnProgress < 0.999) {
        float expansion = smoothstep(0.0, 0.86, clamp(PowerOnProgress, 0.0, 1.0));
        float ignitionBeam = exp(-abs(centered.y) / (0.006 + expansion * 0.055)) * (1.0 - expansion);

        color += ColorTint * ignitionBeam * 0.46;
    }

    float reflection = pow(max(0.0, 1.0 - length((centered - vec2(-0.38, -0.46)) * vec2(0.74, 1.18))), 7.0);
    color += vec3(0.16, 0.18, 0.17) * reflection * GlassStrength;

    fragColor = vec4(color, glassMask);
}
