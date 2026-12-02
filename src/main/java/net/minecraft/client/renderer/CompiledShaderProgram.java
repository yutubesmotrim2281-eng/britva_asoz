package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.shaders.AbstractUniform;
import com.mojang.blaze3d.shaders.CompiledShader;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.VisibleForTesting;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class CompiledShaderProgram implements AutoCloseable {
   private static final AbstractUniform DUMMY_UNIFORM = new AbstractUniform();
   private static final int NO_SAMPLER_TEXTURE = -1;
   private final List<ShaderProgramConfig.Sampler> samplers = new ArrayList<>();
   private final Object2IntMap<String> samplerTextures = new Object2IntArrayMap<>();
   private final IntList samplerLocations = new IntArrayList();
   private final List<Uniform> uniforms = new ArrayList<>();
   private final Map<String, Uniform> uniformsByName = new HashMap<>();
   private final Map<String, ShaderProgramConfig.Uniform> uniformConfigs = new HashMap<>();
   private final int programId;
   @Nullable
   public Uniform MODEL_VIEW_MATRIX;
   @Nullable
   public Uniform PROJECTION_MATRIX;
   @Nullable
   public Uniform TEXTURE_MATRIX;
   @Nullable
   public Uniform SCREEN_SIZE;
   @Nullable
   public Uniform COLOR_MODULATOR;
   @Nullable
   public Uniform LIGHT0_DIRECTION;
   @Nullable
   public Uniform LIGHT1_DIRECTION;
   @Nullable
   public Uniform GLINT_ALPHA;
   @Nullable
   public Uniform FOG_START;
   @Nullable
   public Uniform FOG_END;
   @Nullable
   public Uniform FOG_COLOR;
   @Nullable
   public Uniform FOG_SHAPE;
   @Nullable
   public Uniform LINE_WIDTH;
   @Nullable
   public Uniform GAME_TIME;
   @Nullable
   public Uniform MODEL_OFFSET;

   public void clear() {
      RenderSystem.assertOnRenderThread();
      GlStateManager._glUseProgram(0);
      int local1_1_mb493f032e15d50ff = GlStateManager._getActiveTexture();

      for (int local2_2_mb493f032e15d50ff = 0; local2_2_mb493f032e15d50ff < this.samplerLocations.size(); local2_2_mb493f032e15d50ff++) {
         ShaderProgramConfig.Sampler local3_3_mb493f032e15d50ff = this.samplers.get(local2_2_mb493f032e15d50ff);
         if (!this.samplerTextures.containsKey(local3_3_mb493f032e15d50ff.name())) {
            GlStateManager._activeTexture(33984 + local2_2_mb493f032e15d50ff);
            GlStateManager._bindTexture(0);
         }
      }

      GlStateManager._activeTexture(local1_1_mb493f032e15d50ff);
   }

   public void setupUniforms(List<ShaderProgramConfig.Uniform> arg0_mf06fbde7941a9266, List<ShaderProgramConfig.Sampler> arg1_mf06fbde7941a9266) {
      RenderSystem.assertOnRenderThread();

      for (ShaderProgramConfig.Uniform local4_2_mf06fbde7941a9266 : arg0_mf06fbde7941a9266) {
         String local5_3_mf06fbde7941a9266 = local4_2_mf06fbde7941a9266.name();
         int local6_4_mf06fbde7941a9266 = Uniform.glGetUniformLocation(this.programId, local5_3_mf06fbde7941a9266);
         if (local6_4_mf06fbde7941a9266 != -1) {
            Uniform local7_5_mf06fbde7941a9266 = this.parseUniformNode(local4_2_mf06fbde7941a9266);
            local7_5_mf06fbde7941a9266.setLocation(local6_4_mf06fbde7941a9266);
            this.uniforms.add(local7_5_mf06fbde7941a9266);
            this.uniformsByName.put(local5_3_mf06fbde7941a9266, local7_5_mf06fbde7941a9266);
            this.uniformConfigs.put(local5_3_mf06fbde7941a9266, local4_2_mf06fbde7941a9266);
         }
      }

      for (ShaderProgramConfig.Sampler local4_9_mf06fbde7941a9266 : arg1_mf06fbde7941a9266) {
         int local5_10_mf06fbde7941a9266 = Uniform.glGetUniformLocation(this.programId, local4_9_mf06fbde7941a9266.name());
         if (local5_10_mf06fbde7941a9266 != -1) {
            this.samplers.add(local4_9_mf06fbde7941a9266);
            this.samplerLocations.add(local5_10_mf06fbde7941a9266);
         }
      }

      this.MODEL_VIEW_MATRIX = this.getUniform("ModelViewMat");
      this.PROJECTION_MATRIX = this.getUniform("ProjMat");
      this.TEXTURE_MATRIX = this.getUniform("TextureMat");
      this.SCREEN_SIZE = this.getUniform("ScreenSize");
      this.COLOR_MODULATOR = this.getUniform("ColorModulator");
      this.LIGHT0_DIRECTION = this.getUniform("Light0_Direction");
      this.LIGHT1_DIRECTION = this.getUniform("Light1_Direction");
      this.GLINT_ALPHA = this.getUniform("GlintAlpha");
      this.FOG_START = this.getUniform("FogStart");
      this.FOG_END = this.getUniform("FogEnd");
      this.FOG_COLOR = this.getUniform("FogColor");
      this.FOG_SHAPE = this.getUniform("FogShape");
      this.LINE_WIDTH = this.getUniform("LineWidth");
      this.GAME_TIME = this.getUniform("GameTime");
      this.MODEL_OFFSET = this.getUniform("ModelOffset");
   }

   @VisibleForTesting
   public int getProgramId() {
      return this.programId;
   }

   protected CompiledShaderProgram(int arg0_m018cb91d2c8ec55e) {
      this.programId = arg0_m018cb91d2c8ec55e;
      this.samplerTextures.defaultReturnValue(-1);
   }

   public static CompiledShaderProgram link(CompiledShader arg0_m80138c37c09ec7ab, CompiledShader arg1_m80138c37c09ec7ab, VertexFormat arg2_m80138c37c09ec7ab) throws ShaderManager.CompilationException {
      int local3_1_m80138c37c09ec7ab = GlStateManager.glCreateProgram();
      if (local3_1_m80138c37c09ec7ab <= 0) {
         throw new ShaderManager.CompilationException("Could not create shader program (returned program ID " + local3_1_m80138c37c09ec7ab + ")");
      } else {
         arg2_m80138c37c09ec7ab.bindAttributes(local3_1_m80138c37c09ec7ab);
         GlStateManager.glAttachShader(local3_1_m80138c37c09ec7ab, arg0_m80138c37c09ec7ab.getShaderId());
         GlStateManager.glAttachShader(local3_1_m80138c37c09ec7ab, arg1_m80138c37c09ec7ab.getShaderId());
         GlStateManager.glLinkProgram(local3_1_m80138c37c09ec7ab);
         int local4_3_m80138c37c09ec7ab = GlStateManager.glGetProgrami(local3_1_m80138c37c09ec7ab, 35714);
         if (local4_3_m80138c37c09ec7ab == 0) {
            String local5_4_m80138c37c09ec7ab = GlStateManager.glGetProgramInfoLog(local3_1_m80138c37c09ec7ab, 32768);
            throw new ShaderManager.CompilationException(
               "Error encountered when linking program containing VS "
                  + arg0_m80138c37c09ec7ab.getId()
                  + " and FS "
                  + arg1_m80138c37c09ec7ab.getId()
                  + ". Log output: "
                  + local5_4_m80138c37c09ec7ab
            );
         } else {
            return new CompiledShaderProgram(local3_1_m80138c37c09ec7ab);
         }
      }
   }

   public void apply() {
      RenderSystem.assertOnRenderThread();
      GlStateManager._glUseProgram(this.programId);
      int local1_1_mcd62646fca5b3820 = GlStateManager._getActiveTexture();

      for (int local2_2_mcd62646fca5b3820 = 0; local2_2_mcd62646fca5b3820 < this.samplerLocations.size(); local2_2_mcd62646fca5b3820++) {
         String local3_3_mcd62646fca5b3820 = this.samplers.get(local2_2_mcd62646fca5b3820).name();
         int local4_4_mcd62646fca5b3820 = this.samplerTextures.getInt(local3_3_mcd62646fca5b3820);
         if (local4_4_mcd62646fca5b3820 != -1) {
            int local5_5_mcd62646fca5b3820 = this.samplerLocations.getInt(local2_2_mcd62646fca5b3820);
            Uniform.uploadInteger(local5_5_mcd62646fca5b3820, local2_2_mcd62646fca5b3820);
            RenderSystem.activeTexture(33984 + local2_2_mcd62646fca5b3820);
            RenderSystem.bindTexture(local4_4_mcd62646fca5b3820);
         }
      }

      GlStateManager._activeTexture(local1_1_mcd62646fca5b3820);

      for (Uniform local3_9_mcd62646fca5b3820 : this.uniforms) {
         local3_9_mcd62646fca5b3820.upload();
      }
   }

   @VisibleForTesting
   public void registerUniform(Uniform arg0_mf58995d755df3110) {
      this.uniforms.add(arg0_mf58995d755df3110);
      this.uniformsByName.put(arg0_mf58995d755df3110.getName(), arg0_mf58995d755df3110);
   }

   @Nullable
   public Uniform getUniform(String arg0_m7e8348f6cf778ee1) {
      RenderSystem.assertOnRenderThread();
      return this.uniformsByName.get(arg0_m7e8348f6cf778ee1);
   }

   private Uniform parseUniformNode(ShaderProgramConfig.Uniform arg0_mb627478910993348) {
      int local2_1_mb627478910993348 = Uniform.getTypeFromString(arg0_mb627478910993348.type());
      int local3_2_mb627478910993348 = arg0_mb627478910993348.count();
      int local4_5_mb627478910993348 = local3_2_mb627478910993348 > 1 && local3_2_mb627478910993348 <= 4 && local2_1_mb627478910993348 < 8
         ? local3_2_mb627478910993348 - 1
         : 0;
      Uniform local5_6_mb627478910993348 = new Uniform(
         arg0_mb627478910993348.name(), local2_1_mb627478910993348 + local4_5_mb627478910993348, local3_2_mb627478910993348
      );
      local5_6_mb627478910993348.setFromConfig(arg0_mb627478910993348);
      return local5_6_mb627478910993348;
   }

   @Nullable
   public ShaderProgramConfig.Uniform getUniformConfig(String arg0_m55f2c1fe67d532ec) {
      return this.uniformConfigs.get(arg0_m55f2c1fe67d532ec);
   }

   public AbstractUniform safeGetUniform(String arg0_ma476d95f909d0e1d) {
      Uniform local2_1_ma476d95f909d0e1d = this.getUniform(arg0_ma476d95f909d0e1d);
      return local2_1_ma476d95f909d0e1d == null ? DUMMY_UNIFORM : local2_1_ma476d95f909d0e1d;
   }

   public void bindSampler(String arg0_m226d8639d093a1cc, int arg1_m226d8639d093a1cc) {
      this.samplerTextures.put(arg0_m226d8639d093a1cc, arg1_m226d8639d093a1cc);
   }

   @Override
   public void close() {
      this.uniforms.forEach(Uniform::close);
      GlStateManager.glDeleteProgram(this.programId);
   }

   public void setDefaultUniforms(
      VertexFormat.Mode arg0_m33136062dfcf7822, Matrix4f arg1_m33136062dfcf7822, Matrix4f arg2_m33136062dfcf7822, Window arg3_m33136062dfcf7822
   ) {
      for (int local5_1_m33136062dfcf7822 = 0; local5_1_m33136062dfcf7822 < 12; local5_1_m33136062dfcf7822++) {
         int local6_2_m33136062dfcf7822 = RenderSystem.getShaderTexture(local5_1_m33136062dfcf7822);
         this.bindSampler("Sampler" + local5_1_m33136062dfcf7822, local6_2_m33136062dfcf7822);
      }

      if (this.MODEL_VIEW_MATRIX != null) {
         this.MODEL_VIEW_MATRIX.set(arg1_m33136062dfcf7822);
      }

      if (this.PROJECTION_MATRIX != null) {
         this.PROJECTION_MATRIX.set(arg2_m33136062dfcf7822);
      }

      if (this.COLOR_MODULATOR != null) {
         this.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
      }

      if (this.GLINT_ALPHA != null) {
         this.GLINT_ALPHA.set(RenderSystem.getShaderGlintAlpha());
      }

      FogParameters local5_9_m33136062dfcf7822 = RenderSystem.getShaderFog();
      if (this.FOG_START != null) {
         this.FOG_START.set(local5_9_m33136062dfcf7822.start());
      }

      if (this.FOG_END != null) {
         this.FOG_END.set(local5_9_m33136062dfcf7822.end());
      }

      if (this.FOG_COLOR != null) {
         this.FOG_COLOR
            .set(local5_9_m33136062dfcf7822.red(), local5_9_m33136062dfcf7822.green(), local5_9_m33136062dfcf7822.blue(), local5_9_m33136062dfcf7822.alpha());
      }

      if (this.FOG_SHAPE != null) {
         this.FOG_SHAPE.set(local5_9_m33136062dfcf7822.shape().getIndex());
      }

      if (this.TEXTURE_MATRIX != null) {
         this.TEXTURE_MATRIX.set(RenderSystem.getTextureMatrix());
      }

      if (this.GAME_TIME != null) {
         this.GAME_TIME.set(RenderSystem.getShaderGameTime());
      }

      if (this.SCREEN_SIZE != null) {
         this.SCREEN_SIZE.set((float)arg3_m33136062dfcf7822.getWidth(), (float)arg3_m33136062dfcf7822.getHeight());
      }

      if (this.LINE_WIDTH != null && (arg0_m33136062dfcf7822 == VertexFormat.Mode.LINES || arg0_m33136062dfcf7822 == VertexFormat.Mode.LINE_STRIP)) {
         this.LINE_WIDTH.set(RenderSystem.getShaderLineWidth());
      }

      RenderSystem.setupShaderLights(this);
   }
}
