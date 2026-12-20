package com.artesanal.word.mockup

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

/**
 * Código SkSL del Orbe 3D con Marmoleado Líquido (shader1.jpg).
 *
 * Matemáticas en GPU:
 * 1. Proyección esférica 3D con cálculo de vectores normales por píxel (z = sqrt(1 - x² - y²)).
 * 2. Simulación de fluidos viscosos mediante Domain Warping fractal (Íñigo Quílez) refractado en la esfera.
 * 3. Iluminación física: Luz difusa, brillo especular (lente de cristal), resplandor Fresnel y pulso interactivo.
 */
private val SKSL_LIVING_ORB = """
    uniform float2 u_resolution;
    uniform float u_time;
    uniform float u_pulse;

    float hash(vec2 p) {
        return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
    }

    float noise(vec2 p) {
        vec2 i = floor(p);
        vec2 f = fract(p);
        vec2 u = f * f * (3.0 - 2.0 * f);
        return mix(mix(hash(i + vec2(0.0, 0.0)), hash(i + vec2(1.0, 0.0)), u.x),
                   mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
    }

    float fbm(vec2 p) {
        float v = 0.0;
        float a = 0.5;
        mat2 rot = mat2(0.877, 0.479, -0.479, 0.877);
        for (int i = 0; i < 5; ++i) {
            v += a * noise(p);
            p = rot * p * 2.0 + vec2(100.0);
            a *= 0.5;
        }
        return v;
    }

    vec4 main(vec2 fragCoord) {
        vec2 uv = (fragCoord - u_resolution * 0.5) / (u_resolution.y * 0.5);
        float distSq = dot(uv, uv);

        // Descarte suave fuera de la esfera (antialiasing perfecto del borde)
        if (distSq > 1.0) {
            return vec4(0.0);
        }

        // 1. Geometría 3D: Vector normal esférico
        float z = sqrt(1.0 - distSq);
        vec3 normal = vec3(uv.x, uv.y, z);

        // 2. Refracción de lente: El fluido se curva sobre la superficie esférica
        vec2 fluidUV = normal.xy * 0.85 + vec2(0.5);
        float t = u_time * 0.15;

        // Turbulencia orgánica de Domain Warping (shader1.jpg)
        vec2 q = vec2(fbm(fluidUV * 2.6 + vec2(0.0, t)), fbm(fluidUV * 2.6 + vec2(5.2, 1.3 - t * 0.4)));
        vec2 r = vec2(fbm(fluidUV * 2.6 + 3.5 * q + vec2(1.7, 9.2 + t * 0.2)),
                      fbm(fluidUV * 2.6 + 3.5 * q + vec2(8.3, 2.8 - t * 0.15)));
        float f = fbm(fluidUV * 2.6 + 3.5 * r);

        // 3. Paleta cromática idéntica a shader1.jpg: Vetas violetas, resina amatista, nácar y lavanda
        vec3 colDeepViolet = vec3(0.25, 0.08, 0.35);
        vec3 colAmethyst = vec3(0.58, 0.26, 0.72);
        vec3 colMilkIvory = vec3(0.95, 0.91, 0.98);
        vec3 colObsidian = vec3(0.12, 0.04, 0.18);

        vec3 fluidCol = mix(colDeepViolet, colAmethyst, clamp((f * f) * 3.5, 0.0, 1.0));
        fluidCol = mix(fluidCol, colMilkIvory, clamp(length(q) * 0.95, 0.0, 1.0));
        fluidCol = mix(fluidCol, colObsidian, clamp(length(r.x) * 1.1, 0.0, 1.0));

        // 4. Iluminación física 3D sobre la esfera
        vec3 lightDir = normalize(vec3(-0.45, -0.65, 0.85)); // Luz superior izquierda del flexo
        float diff = max(dot(normal, lightDir), 0.0);

        // Reflejo especular curvo de lente de cristal
        vec3 viewDir = vec3(0.0, 0.0, 1.0);
        vec3 halfDir = normalize(lightDir + viewDir);
        float spec = pow(max(dot(normal, halfDir), 0.0), 28.0);

        // Efecto Fresnel en los bordes (resplandor de tensión superficial)
        float fresnel = pow(1.0 - z, 3.0);

        // Composición final de color, luz y pulso táctil de confirmación
        vec3 finalCol = fluidCol * (0.60 + 0.40 * diff + u_pulse * 0.22);
        finalCol += vec3(0.98, 0.95, 1.0) * spec * (0.90 + u_pulse * 0.35); // Brillo especular
        finalCol += vec3(0.80, 0.62, 1.0) * fresnel * (0.45 + u_pulse * 0.55); // Borde iridiscente

        // Suavizado del contorno exterior
        float edgeAlpha = smoothstep(1.0, 0.965, sqrt(distSq));

        return vec4(finalCol, edgeAlpha);
    }
""".trimIndent()

/**
 * Componente interactivo del Orbe Flotante en Skia OpenGL.
 *
 * Controles diegéticos (sin robar el foco del teclado):
 * - 1 clic: oculta las barras de herramientas (modo Zen) con pulso de luz/escala.
 * - Doble clic: muestra las barras de herramientas nuevamente con pulso de luz/escala.
 * - Clic sostenido (Click + Hold): contrae el orbe en una pequeña "gota dormida" translúcida.
 * - 1 clic en la gota dormida: despierta el orbe de nuevo.
 */
@Composable
fun FloatingOrbShader(
    isDormant: Boolean = false,
    onHideToolbars: () -> Unit = {},
    onShowToolbars: () -> Unit = {},
    onDormantChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val infiniteTransition = rememberInfiniteTransition()

    // Estado de presión continua para el feedback físico del Click+Hold
    var isPressing by remember { mutableStateOf(false) }

    // Pulso luminoso y de escala que confirma cada acción táctil
    val pulseAnim = remember { Animatable(0f) }

    fun triggerPulse() {
        coroutineScope.launch {
            pulseAnim.snapTo(0f)
            pulseAnim.animateTo(1f, animationSpec = tween(110, easing = FastOutSlowInEasing))
            pulseAnim.animateTo(0f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        }
    }

    // Escala principal: 1.0 (despierto), 0.14 (gota dormida ~15dp)
    val dormantScale by animateFloatAsState(
        targetValue = if (isDormant) 0.14f else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 240f
        )
    )

    // Contracción progresiva mientras se mantiene pulsado (feedback físico de Click+Hold)
    val holdScale by animateFloatAsState(
        targetValue = if (isPressing && !isDormant) 0.85f else 1f,
        animationSpec = tween(
            durationMillis = if (isPressing) 520 else 180,
            easing = FastOutSlowInEasing
        )
    )

    // Opacidad suave en modo gota dormida
    val orbAlpha by animateFloatAsState(
        targetValue = if (isDormant) 0.45f else 1f,
        animationSpec = tween(350)
    )

    // Tiempo continuo de la simulación de fluidos en GPU
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(120_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Levitación suave en el eje Y (se reduce casi a cero en modo gota dormida)
    val levitationOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // La sombra en la mesa respira en sentido inverso a la levitación
    val shadowOpacity by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val shadowScaleX by infiniteTransition.animateFloat(
        initialValue = 1.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val effect = remember {
        RuntimeEffect.makeForShader(SKSL_LIVING_ORB)
    }

    val effectiveScale = dormantScale * holdScale * (1f + pulseAnim.value * 0.08f)
    val effectiveLevitation = if (isDormant) levitationOffset * 0.15f else levitationOffset

    Box(
        modifier = modifier
            .size(130.dp)
            .pointerInput(isDormant) {
                detectTapGestures(
                    onPress = {
                        if (!isDormant) {
                            isPressing = true
                            tryAwaitRelease()
                            isPressing = false
                        }
                    },
                    onTap = {
                        if (isDormant) {
                            onDormantChange(false)
                            triggerPulse()
                        } else {
                            triggerPulse()
                            onHideToolbars()
                        }
                    },
                    onDoubleTap = {
                        if (isDormant) {
                            onDormantChange(false)
                            triggerPulse()
                        } else {
                            triggerPulse()
                            onShowToolbars()
                        }
                    },
                    onLongPress = {
                        isPressing = false
                        if (!isDormant) {
                            onDormantChange(true)
                        } else {
                            onDormantChange(false)
                            triggerPulse()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // 1. SOMBRA SUAVE PROYECTADA SOBRE LA MESA DE TRABAJO (se disipa en gota dormida)
        val shadowAlphaFactor = if (isDormant) 0f else (orbAlpha * holdScale)
        if (shadowAlphaFactor > 0.01f) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(30.dp)
                    .padding(bottom = 2.dp)
            ) {
                val w = size.width
                val h = size.height
                val shadowWidth = (w * 0.62f) * shadowScaleX * holdScale
                val shadowHeight = h * 0.45f
                val alpha = shadowOpacity * shadowAlphaFactor

                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF000000).copy(alpha = alpha),
                            Color(0xFF000000).copy(alpha = alpha * 0.4f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.5f),
                        radius = shadowWidth * 0.5f
                    ),
                    topLeft = Offset((w - shadowWidth) * 0.5f, (h - shadowHeight) * 0.5f),
                    size = androidx.compose.ui.geometry.Size(shadowWidth, shadowHeight)
                )
            }
        }

        // 2. ORBE 3D FLOTANTE / GOTA DORMIDA (Renderizado en GPU con Skia OpenGL)
        Canvas(
            modifier = Modifier
                .size(112.dp)
                .offset(y = effectiveLevitation.dp)
                .graphicsLayer {
                    scaleX = effectiveScale
                    scaleY = effectiveScale
                    alpha = orbAlpha
                }
        ) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val builder = RuntimeShaderBuilder(effect)
            builder.uniform("u_resolution", w, h)
            builder.uniform("u_time", time)
            builder.uniform("u_pulse", pulseAnim.value)

            val skiaShader = builder.makeShader()
            val brush = ShaderBrush(skiaShader)

            drawRect(brush = brush)
        }
    }
}
