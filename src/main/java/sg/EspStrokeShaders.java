package sg;

import com.mojang.blaze3d.shaders.CompiledShader;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.ShaderProgramConfig;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLCapabilities;
import org.slf4j.Logger;

public final class EspStrokeShaders {
   private static final Logger logger = LogUtils.getLogger();
   private static final String кГ = "#version 150\nin vec3 Position;\nin vec4 Color;\nin vec2 UV0;\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\nout vec4 vColor;\nout vec2 vUv;\nvoid main()\n{\n    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n    vColor = Color;\n    vUv = UV0;\n}\n";
   private static final String кЕ = "#version 150\nuniform float dashTravel;\nuniform float dashPeriod;\nuniform float dashDuty;\nin vec4 vColor;\nin vec2 vUv;\nout vec4 OutColor;\nvoid main()\n{\n    // мягкий край поперёк полосы: ровно пиксель, по экранной производной\n    float across = 1.0 - abs(vUv.y);\n    float aa = fwidth(vUv.y);\n    float alpha = clamp(across / max(aa, 1.0e-4), 0.0, 1.0);\n\n    if (vUv.x <= -2.0)\n    {\n        // заливка грани: вторая локальная координата распакована из u\n        float local = (vUv.x + 3.0) / 0.4 - 1.0;\n        float across2 = 1.0 - abs(local);\n        float aa2 = fwidth(local);\n        alpha *= clamp(across2 / max(aa2, 1.0e-4), 0.0, 1.0);\n    }\n    else if (vUv.x >= 0.0)\n    {\n        // бегущий пунктир: фаза едет юниформом, меш не пересобирается\n        float phase = fract((vUv.x - dashTravel) / dashPeriod);\n        float edge = fwidth(vUv.x) / dashPeriod;\n        float dash = smoothstep(0.0, edge, phase) - smoothstep(dashDuty, dashDuty + edge, phase);\n        alpha *= clamp(dash, 0.0, 1.0);\n    }\n\n    if (alpha <= 0.004)\n    {\n        discard;\n    }\n\n    OutColor = vec4(vColor.rgb, vColor.a * alpha);\n}\n";
   private static final String кю = "#version 150\nin vec4 aLocal;\nin vec4 aAxis;\nin vec4 aSide;\nin vec4 iMat0;\nin vec4 iMat1;\nin vec4 iMat2;\nin vec4 iMin;\nin vec4 iMax;\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\nuniform float pixelScale;\nuniform vec3 lineColor;\nuniform vec3 alphas;\nout vec4 vColor;\nout vec2 vUv;\nvec3 xform(vec3 p) { return vec3(dot(iMat0.xyz, p) + iMat0.w, dot(iMat1.xyz, p) + iMat1.w, dot(iMat2.xyz, p) + iMat2.w); }\nvec3 xdir(vec3 d) { return vec3(dot(iMat0.xyz, d), dot(iMat1.xyz, d), dot(iMat2.xyz, d)); }\nvoid main()\n{\n    vec3 size = iMax.xyz - iMin.xyz;\n    // свободные слоты инстанса: iMin.w — пунктирные рёбра (1) или сплошные (0),\n    // iMax.w — множитель прозрачности этого инстанса (крит гасит блоки по расстоянию)\n    float dashOn = iMin.w;\n    float alphaScale = iMax.w;\n    float mode = aAxis.w;\n    float v = aSide.w >= 0.0 ? 1.0 : -1.0;\n    vec3 world;\n    if (mode > 2.5)\n    {\n        float s01 = aLocal.w;\n        float v01 = (v + 1.0) * 0.5;\n        vec3 local = iMin.xyz + aLocal.xyz * size + aAxis.xyz * size * s01 + aSide.xyz * size * v01;\n        world = xform(local);\n        vUv = vec2(-3.0 + v01 * 0.8, s01 * 2.0 - 1.0);\n        vColor = vec4(lineColor, alphas.x * alphaScale);\n    }\n    else\n    {\n        float w = abs(aSide.w);\n        vec3 a = iMin.xyz + aLocal.xyz * size;\n        vec3 axisW = xdir(aAxis.xyz * size);\n        float len = length(axisW);\n        vec3 dirW = axisW / max(len, 1.0e-6);\n        float cut = min(0.55, len * 0.3);\n        float s01 = aLocal.w;\n        float sW = mode < 0.5 ? mix(cut, len - cut, s01)\n            : (mode < 1.5 ? cut * s01 : len - cut * (1.0 - s01));\n        vec3 base = xform(a) + dirW * sW;\n        vec3 sideW = normalize(xdir(aSide.xyz * size));\n        float dist = length(base);\n        base += sideW * (w * pixelScale * dist * 0.5) * v;\n        world = base;\n        // середина ребра: пунктир (координата дуги) либо сплошная линия (-1)\n        vUv = vec2(mode < 0.5 && dashOn > 0.5 ? sW : -1.0, v);\n        vColor = vec4(lineColor, (mode < 0.5 ? alphas.y : alphas.z) * alphaScale);\n    }\n\n    /*\n     * СДВИГ К КАМЕРЕ — ТО ЖЕ, ЧТО LINE_BIAS В Sketch.\n     *\n     * Коробки волны крита лежат ровно на поверхности блока, и без сдвига их грани\n     * спорят по глубине с самим блоком: пиксели то наши, то мира — картинка мигает\n     * по всему пути волны, а на дальних блоках сильнее, там точность глубины хуже.\n     * Геометрический путь давно тянул вершины к камере на полторы тысячных, здесь\n     * этого не было — при переводе на инстансы сдвиг потерялся.\n     */\n    gl_Position = ProjMat * ModelViewMat * vec4(world * 0.9985, 1.0);\n}\n";
   @Nullable
   private static sg.EspStrokeShaders.InstancedProgram instanced;
   private static boolean instancingFailed;
   private static boolean instancingInitialized;
   @Nullable
   private static CompiledShaderProgram stroke;
   private static boolean strokeFailed;
   private static boolean strokeInitialized;
   private static final String INSTANCING_UNAVAILABLE_MESSAGE = "Инстансинг ESP недоступен (GL31={}, GL33={}, ARB_instanced_arrays={}) — квадовый путь";
   private static final int VERTEX_SHADER_TYPE = 35633;
   private static final String INSTANCED_VERTEX_SOURCE = "#version 150\nin vec4 aLocal;\nin vec4 aAxis;\nin vec4 aSide;\nin vec4 iMat0;\nin vec4 iMat1;\nin vec4 iMat2;\nin vec4 iMin;\nin vec4 iMax;\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\nuniform float pixelScale;\nuniform vec3 lineColor;\nuniform vec3 alphas;\nout vec4 vColor;\nout vec2 vUv;\nvec3 xform(vec3 p) { return vec3(dot(iMat0.xyz, p) + iMat0.w, dot(iMat1.xyz, p) + iMat1.w, dot(iMat2.xyz, p) + iMat2.w); }\nvec3 xdir(vec3 d) { return vec3(dot(iMat0.xyz, d), dot(iMat1.xyz, d), dot(iMat2.xyz, d)); }\nvoid main()\n{\n    vec3 size = iMax.xyz - iMin.xyz;\n    // свободные слоты инстанса: iMin.w — пунктирные рёбра (1) или сплошные (0),\n    // iMax.w — множитель прозрачности этого инстанса (крит гасит блоки по расстоянию)\n    float dashOn = iMin.w;\n    float alphaScale = iMax.w;\n    float mode = aAxis.w;\n    float v = aSide.w >= 0.0 ? 1.0 : -1.0;\n    vec3 world;\n    if (mode > 2.5)\n    {\n        float s01 = aLocal.w;\n        float v01 = (v + 1.0) * 0.5;\n        vec3 local = iMin.xyz + aLocal.xyz * size + aAxis.xyz * size * s01 + aSide.xyz * size * v01;\n        world = xform(local);\n        vUv = vec2(-3.0 + v01 * 0.8, s01 * 2.0 - 1.0);\n        vColor = vec4(lineColor, alphas.x * alphaScale);\n    }\n    else\n    {\n        float w = abs(aSide.w);\n        vec3 a = iMin.xyz + aLocal.xyz * size;\n        vec3 axisW = xdir(aAxis.xyz * size);\n        float len = length(axisW);\n        vec3 dirW = axisW / max(len, 1.0e-6);\n        float cut = min(0.55, len * 0.3);\n        float s01 = aLocal.w;\n        float sW = mode < 0.5 ? mix(cut, len - cut, s01)\n            : (mode < 1.5 ? cut * s01 : len - cut * (1.0 - s01));\n        vec3 base = xform(a) + dirW * sW;\n        vec3 sideW = normalize(xdir(aSide.xyz * size));\n        float dist = length(base);\n        base += sideW * (w * pixelScale * dist * 0.5) * v;\n        world = base;\n        // середина ребра: пунктир (координата дуги) либо сплошная линия (-1)\n        vUv = vec2(mode < 0.5 && dashOn > 0.5 ? sW : -1.0, v);\n        vColor = vec4(lineColor, (mode < 0.5 ? alphas.y : alphas.z) * alphaScale);\n    }\n\n    /*\n     * СДВИГ К КАМЕРЕ — ТО ЖЕ, ЧТО LINE_BIAS В Sketch.\n     *\n     * Коробки волны крита лежат ровно на поверхности блока, и без сдвига их грани\n     * спорят по глубине с самим блоком: пиксели то наши, то мира — картинка мигает\n     * по всему пути волны, а на дальних блоках сильнее, там точность глубины хуже.\n     * Геометрический путь давно тянул вершины к камере на полторы тысячных, здесь\n     * этого не было — при переводе на инстансы сдвиг потерялся.\n     */\n    gl_Position = ProjMat * ModelViewMat * vec4(world * 0.9985, 1.0);\n}\n";
   private static final String INSTANCED_VERTEX_LABEL = "esp_inst_v";
   private static final int FRAGMENT_SHADER_TYPE = 35632;
   private static final String INSTANCED_FRAGMENT_SOURCE = "#version 150\nuniform float dashTravel;\nuniform float dashPeriod;\nuniform float dashDuty;\nin vec4 vColor;\nin vec2 vUv;\nout vec4 OutColor;\nvoid main()\n{\n    // мягкий край поперёк полосы: ровно пиксель, по экранной производной\n    float across = 1.0 - abs(vUv.y);\n    float aa = fwidth(vUv.y);\n    float alpha = clamp(across / max(aa, 1.0e-4), 0.0, 1.0);\n\n    if (vUv.x <= -2.0)\n    {\n        // заливка грани: вторая локальная координата распакована из u\n        float local = (vUv.x + 3.0) / 0.4 - 1.0;\n        float across2 = 1.0 - abs(local);\n        float aa2 = fwidth(local);\n        alpha *= clamp(across2 / max(aa2, 1.0e-4), 0.0, 1.0);\n    }\n    else if (vUv.x >= 0.0)\n    {\n        // бегущий пунктир: фаза едет юниформом, меш не пересобирается\n        float phase = fract((vUv.x - dashTravel) / dashPeriod);\n        float edge = fwidth(vUv.x) / dashPeriod;\n        float dash = smoothstep(0.0, edge, phase) - smoothstep(dashDuty, dashDuty + edge, phase);\n        alpha *= clamp(dash, 0.0, 1.0);\n    }\n\n    if (alpha <= 0.004)\n    {\n        discard;\n    }\n\n    OutColor = vec4(vColor.rgb, vColor.a * alpha);\n}\n";
   private static final String INSTANCED_FRAGMENT_LABEL = "esp_inst_f";
   private static final int LINK_STATUS = 35714;
   private static final String INSTANCED_COMPILE_FAILURE_MESSAGE = "Инстансный шейдер ESP не собрался, работаем квадовым путём";
   private static final int COMPILE_STATUS = 35713;
   private static final String DASH_TRAVEL_UNIFORM = "dashTravel";
   private static final String DASH_PERIOD_UNIFORM = "dashPeriod";
   private static final String DASH_DUTY_UNIFORM = "dashDuty";
   private static final String STROKE_VERTEX_RESOURCE_PATH = "britva/esp_stroke_v";
   private static final String STROKE_VERTEX_SOURCE = "#version 150\nin vec3 Position;\nin vec4 Color;\nin vec2 UV0;\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\nout vec4 vColor;\nout vec2 vUv;\nvoid main()\n{\n    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n    vColor = Color;\n    vUv = UV0;\n}\n";
   private static final String STROKE_FRAGMENT_RESOURCE_PATH = "britva/esp_stroke_f";
   private static final String STROKE_FRAGMENT_SOURCE = "#version 150\nuniform float dashTravel;\nuniform float dashPeriod;\nuniform float dashDuty;\nin vec4 vColor;\nin vec2 vUv;\nout vec4 OutColor;\nvoid main()\n{\n    // мягкий край поперёк полосы: ровно пиксель, по экранной производной\n    float across = 1.0 - abs(vUv.y);\n    float aa = fwidth(vUv.y);\n    float alpha = clamp(across / max(aa, 1.0e-4), 0.0, 1.0);\n\n    if (vUv.x <= -2.0)\n    {\n        // заливка грани: вторая локальная координата распакована из u\n        float local = (vUv.x + 3.0) / 0.4 - 1.0;\n        float across2 = 1.0 - abs(local);\n        float aa2 = fwidth(local);\n        alpha *= clamp(across2 / max(aa2, 1.0e-4), 0.0, 1.0);\n    }\n    else if (vUv.x >= 0.0)\n    {\n        // бегущий пунктир: фаза едет юниформом, меш не пересобирается\n        float phase = fract((vUv.x - dashTravel) / dashPeriod);\n        float edge = fwidth(vUv.x) / dashPeriod;\n        float dash = smoothstep(0.0, edge, phase) - smoothstep(dashDuty, dashDuty + edge, phase);\n        alpha *= clamp(dash, 0.0, 1.0);\n    }\n\n    if (alpha <= 0.004)\n    {\n        discard;\n    }\n\n    OutColor = vec4(vColor.rgb, vColor.a * alpha);\n}\n";
   private static final String STROKE_COMPILE_FAILURE_MESSAGE = "Не удалось собрать шейдер штрихов ESP, каркас рисуется старым путём";
   private static final String MODEL_VIEW_UNIFORM_NAME = "ModelViewMat";
   private static final String MODEL_VIEW_UNIFORM_TYPE = "matrix4x4";
   private static final String PROJECTION_UNIFORM_NAME = "ProjMat";
   private static final String PROJECTION_UNIFORM_TYPE = "matrix4x4";
   private static final String DASH_TRAVEL_UNIFORM_NAME = "dashTravel";
   private static final String DASH_TRAVEL_UNIFORM_TYPE = "float";
   private static final String DASH_PERIOD_UNIFORM_NAME = "dashPeriod";
   private static final String DASH_PERIOD_UNIFORM_TYPE = "float";
   private static final float DEFAULT_DASH_PERIOD = 0.3F;
   private static final String DASH_DUTY_UNIFORM_NAME = "dashDuty";
   private static final String DASH_DUTY_UNIFORM_TYPE = "float";
   private static final float DEFAULT_DASH_DUTY = 0.55F;

   @Nullable
   public static CompiledShaderProgram stroke(float dashTravel, float dashPeriod, float dashDuty) {
      initializeStroke();
      if (stroke == null) {
         return null;
      }

      stroke.safeGetUniform(DASH_TRAVEL_UNIFORM).set(dashTravel);
      stroke.safeGetUniform(DASH_PERIOD_UNIFORM).set(dashPeriod);
      stroke.safeGetUniform(DASH_DUTY_UNIFORM).set(dashDuty);
      return stroke;
   }

   private static void initializeInstanced() {
      if (!instancingInitialized) {
         instancingInitialized = true;
         RenderSystem.assertOnRenderThread();
         GLCapabilities capabilities = GL.getCapabilities();
         if (capabilities.OpenGL31 && (capabilities.OpenGL33 || capabilities.GL_ARB_instanced_arrays)) {
            int vertexShader = 0;
            int fragmentShader = 0;

            try {
               vertexShader = compileShader(VERTEX_SHADER_TYPE, INSTANCED_VERTEX_SOURCE, INSTANCED_VERTEX_LABEL);
               fragmentShader = compileShader(FRAGMENT_SHADER_TYPE, INSTANCED_FRAGMENT_SOURCE, INSTANCED_FRAGMENT_LABEL);
               int programId = GL20.glCreateProgram();
               GL20.glAttachShader(programId, vertexShader);
               GL20.glAttachShader(programId, fragmentShader);
               GL20.glLinkProgram(programId);
               if (GL20.glGetProgrami(programId, LINK_STATUS) == 0) {
                  throw new IllegalStateException(GL20.glGetProgramInfoLog(programId));
               }

               instanced = new sg.EspStrokeShaders.InstancedProgram(programId);
            } catch (Exception compileFailure) {
               logger.error(INSTANCED_COMPILE_FAILURE_MESSAGE, compileFailure);
               instancingFailed = true;
            } finally {
               if (vertexShader != 0) {
                  GL20.glDeleteShader(vertexShader);
               }

               if (fragmentShader != 0) {
                  GL20.glDeleteShader(fragmentShader);
               }
            }
         } else {
            logger.warn(INSTANCING_UNAVAILABLE_MESSAGE, capabilities.OpenGL31, capabilities.OpenGL33, capabilities.GL_ARB_instanced_arrays);
            instancingFailed = true;
         }
      }
   }

   @Nullable
   public static sg.EspStrokeShaders.InstancedProgram instanced() {
      initializeInstanced();
      return instanced;
   }

   private static int compileShader(int shaderType, String source, String shaderLabel) {
      int shaderId = GL20.glCreateShader(shaderType);
      GL20.glShaderSource(shaderId, source);
      GL20.glCompileShader(shaderId);
      if (GL20.glGetShaderi(shaderId, COMPILE_STATUS) == 0) {
         String shaderLog = GL20.glGetShaderInfoLog(shaderId);
         GL20.glDeleteShader(shaderId);
         throw new IllegalStateException(shaderLabel + ": " + shaderLog);
      } else {
         return shaderId;
      }
   }

   private static List<Float> identityMatrix() {
      List<Float> matrixValues = new ArrayList<>();

      for (int componentIndex = 0; componentIndex < 16; componentIndex++) {
         matrixValues.add(componentIndex % 5 == 0 ? 1.0F : 0.0F);
      }

      return matrixValues;
   }

   public static boolean strokeFailed() {
      initializeStroke();
      return strokeFailed;
   }

   private static void initializeStroke() {
      if (!strokeInitialized) {
         strokeInitialized = true;
         RenderSystem.assertOnRenderThread();
         CompiledShader vertexShader = null;
         CompiledShader fragmentShader = null;

         try {
            vertexShader = CompiledShader.compile(ResourceLocation.withDefaultNamespace(STROKE_VERTEX_RESOURCE_PATH), CompiledShader.Type.VERTEX, STROKE_VERTEX_SOURCE);
            fragmentShader = CompiledShader.compile(ResourceLocation.withDefaultNamespace(STROKE_FRAGMENT_RESOURCE_PATH), CompiledShader.Type.FRAGMENT, STROKE_FRAGMENT_SOURCE);
            CompiledShaderProgram program = CompiledShaderProgram.link(
               vertexShader, fragmentShader, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR
            );
            program.setupUniforms(strokeUniforms(), List.of());
            stroke = program;
         } catch (Exception compileFailure) {
            logger.error(STROKE_COMPILE_FAILURE_MESSAGE, compileFailure);
            strokeFailed = true;
         } finally {
            if (vertexShader != null) {
               vertexShader.close();
            }

            if (fragmentShader != null) {
               fragmentShader.close();
            }
         }
      }
   }

   private static List<ShaderProgramConfig.Uniform> strokeUniforms() {
      List<ShaderProgramConfig.Uniform> uniforms = new ArrayList<>();
      uniforms.add(new ShaderProgramConfig.Uniform(MODEL_VIEW_UNIFORM_NAME, MODEL_VIEW_UNIFORM_TYPE, 16, identityMatrix()));
      uniforms.add(new ShaderProgramConfig.Uniform(PROJECTION_UNIFORM_NAME, PROJECTION_UNIFORM_TYPE, 16, identityMatrix()));
      uniforms.add(new ShaderProgramConfig.Uniform(DASH_TRAVEL_UNIFORM_NAME, DASH_TRAVEL_UNIFORM_TYPE, 1, List.of(0.0F)));
      uniforms.add(new ShaderProgramConfig.Uniform(DASH_PERIOD_UNIFORM_NAME, DASH_PERIOD_UNIFORM_TYPE, 1, List.of(DEFAULT_DASH_PERIOD)));
      uniforms.add(new ShaderProgramConfig.Uniform(DASH_DUTY_UNIFORM_NAME, DASH_DUTY_UNIFORM_TYPE, 1, List.of(DEFAULT_DASH_DUTY)));
      return uniforms;
   }

   public static boolean instancingFailed() {
      initializeInstanced();
      return instancingFailed;
   }

   public static final class InstancedProgram {
      public final int programId;
      public final int modelViewLocation;
      public final int projectionLocation;
      public final int pixelScaleLocation;
      public final int lineColorLocation;
      public final int alphasLocation;
      public final int dashTravelLocation;
      public final int dashPeriodLocation;
      public final int dashDutyLocation;
      private static final String MODEL_VIEW_UNIFORM_NAME = "ModelViewMat";
      private static final String PROJECTION_UNIFORM_NAME = "ProjMat";
      private static final String PIXEL_SCALE_UNIFORM_NAME = "pixelScale";
      private static final String LINE_COLOR_UNIFORM_NAME = "lineColor";
      private static final String ALPHAS_UNIFORM_NAME = "alphas";
      private static final String DASH_TRAVEL_UNIFORM_NAME = "dashTravel";
      private static final String DASH_PERIOD_UNIFORM_NAME = "dashPeriod";
      private static final String DASH_DUTY_UNIFORM_NAME = "dashDuty";

      InstancedProgram(int programId) {
         this.programId = programId;
         this.modelViewLocation = GL20.glGetUniformLocation(programId, MODEL_VIEW_UNIFORM_NAME);
         this.projectionLocation = GL20.glGetUniformLocation(programId, PROJECTION_UNIFORM_NAME);
         this.pixelScaleLocation = GL20.glGetUniformLocation(programId, PIXEL_SCALE_UNIFORM_NAME);
         this.lineColorLocation = GL20.glGetUniformLocation(programId, LINE_COLOR_UNIFORM_NAME);
         this.alphasLocation = GL20.glGetUniformLocation(programId, ALPHAS_UNIFORM_NAME);
         this.dashTravelLocation = GL20.glGetUniformLocation(programId, DASH_TRAVEL_UNIFORM_NAME);
         this.dashPeriodLocation = GL20.glGetUniformLocation(programId, DASH_PERIOD_UNIFORM_NAME);
         this.dashDutyLocation = GL20.glGetUniformLocation(programId, DASH_DUTY_UNIFORM_NAME);
      }
   }
}
