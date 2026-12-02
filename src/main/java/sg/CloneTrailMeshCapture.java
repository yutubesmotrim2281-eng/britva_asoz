package sg;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public final class CloneTrailMeshCapture {
   public static boolean shatterClonesEnabled = true;
   public static boolean silhouettesEnabled = true;
   public static float cloneSpacing = sg.CloneTrailMeshCapture.DEFAULT_CLONE_SPACING;
   public static float shatterDelay = sg.CloneTrailMeshCapture.DEFAULT_SHATTER_DELAY;
   public static float silhouetteSpacing = sg.CloneTrailMeshCapture.DEFAULT_SILHOUETTE_SPACING;
   public static float silhouetteLifetime = sg.CloneTrailMeshCapture.DEFAULT_SILHOUETTE_LIFETIME;
   static final float Кш = 0.985F;
   static final float Кж = 0.9F;
   static final int оь = 2;
   static final float КI = 0.1F;
   static final float КК = 0.05F;
   static final float К4 = 0.62F;
   static final int о必 = 8;
   static final int о0 = 48;
   static final double 西Х = 8.0;
   static final int ос = 20;
   static boolean captureEnabled;
   static boolean captureOccurred;
   static double simulationTime;
   static final List<sg.CloneTrailMeshCapture.Mesh> shatterMeshes = new ArrayList<>();
   static final List<sg.CloneTrailMeshCapture.Mesh> silhouetteMeshes = new ArrayList<>();
   private static final sg.CloneTrailMeshCapture.Recorder recorder = new sg.CloneTrailMeshCapture.Recorder();
   private static final double[] lastClonePosition = new double[]{0.0, 0.0, 0.0, 0.0};
   private static final double[] lastSilhouettePosition = new double[]{0.0, 0.0, 0.0, 0.0};
   private static final double MAX_CAPTURE_TELEPORT_DISTANCE = 8.0;
   private static final float MIN_CAPTURE_SPACING = 0.05F;
   private static final int FULL_BRIGHT_PACKED_LIGHT = 15728880;
   private static final float MESH_HORIZONTAL_SHRINK_X = 0.985F;
   private static final float MESH_SHRINK_ORIGIN_Y = 0.9F;
   private static final float MESH_SHRINK_SOURCE_ORIGIN_Y = 0.9F;
   private static final float MESH_VERTICAL_SHRINK = 0.985F;
   private static final float MESH_HORIZONTAL_SHRINK_Z = 0.985F;
   private static final float SKIN_U_PIXELS = 64.0F;
   private static final float SKIN_V_PIXELS = 64.0F;
   private static final float FRAGMENT_AXIS_MIDPOINT_SCALE = 0.5F;
   private static final float FRAGMENT_SIDE_MIDPOINT_SCALE = 0.5F;
   private static final float FRAGMENT_HALF_AXIS_SCALE = 0.5F;
   private static final float FRAGMENT_HALF_SIDE_SCALE = 0.5F;
   private static final float FRAGMENT_NORMALIZED_HEIGHT = 1.9F;
   private static final float ALPHA_SAMPLE_X_CENTER = 0.5F;
   private static final float ALPHA_SAMPLE_Y_CENTER = 0.5F;
   private static final float SHATTER_PREPARATION_SECONDS = 0.1F;
   private static final float SHATTER_PADDING_SECONDS = 0.05F;
   private static final float SHATTER_FRAGMENT_SECONDS = 0.62F;
   private static final float DEFAULT_CLONE_SPACING = 1.8F;
   private static final float DEFAULT_SHATTER_DELAY = 0.26F;
   private static final float DEFAULT_SILHOUETTE_SPACING = 0.5F;
   private static final float DEFAULT_SILHOUETTE_LIFETIME = 0.6F;

   private static boolean acceptMovementSample(double[] lastPosition, PlayerRenderState state, float spacing) {
      if (lastPosition[3] == 0.0) {
         rememberPosition(lastPosition, state);
         return false;
      }

      double deltaX = state.x - lastPosition[0];
      double deltaY = state.y - lastPosition[1];
      double deltaZ = state.z - lastPosition[2];
      double distance = Math.sqrt(
         deltaX * deltaX
            + deltaY * deltaY
            + deltaZ * deltaZ
      );
      if (distance > MAX_CAPTURE_TELEPORT_DISTANCE) {
         rememberPosition(lastPosition, state);
         return false;
      }

      if (distance < Math.max(MIN_CAPTURE_SPACING, spacing)) {
         return false;
      }

      rememberPosition(lastPosition, state);
      return true;
   }

   static float[] buildSkinFragments(sg.CloneTrailMeshCapture.Mesh mesh, sg.SkinTrailParticleSystem.Skin skin) {
      float[] fragments = new float[mesh.vertexCount / 4 * 64 * 20];
      int writeOffset = 0;
      float[] positions = mesh.positions;
      float[] uvs = mesh.uvs;

      for (int quadIndex = 0; quadIndex < mesh.vertexCount / 4; quadIndex++) {
         int axisVertex = quadIndex * 4;
         int originVertex = axisVertex + 1;
         int sideVertex = axisVertex + 2;
         float widthPixels = (
               uvs[axisVertex * 2] - uvs[originVertex * 2]
            )
            * SKIN_U_PIXELS;
         float heightPixels = (
               uvs[sideVertex * 2 + 1] - uvs[originVertex * 2 + 1]
            )
            * SKIN_V_PIXELS;
         int columns = Math.max(1, Math.round(Math.abs(widthPixels) / 2.0F));
         int rows = Math.max(1, Math.round(Math.abs(heightPixels) / 2.0F));

         for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
               float axisStart = (float)column / columns;
               float axisEnd = (float)(column + 1) / columns;
               float sideStart = (float)row / rows;
               float sideEnd = (float)(row + 1) / rows;
               float u = uvs[originVertex * 2]
                  + (uvs[axisVertex * 2] - uvs[originVertex * 2])
                     * axisStart
                  + (uvs[sideVertex * 2] - uvs[originVertex * 2])
                     * sideStart;
               float v = uvs[originVertex * 2 + 1]
                  + (uvs[axisVertex * 2 + 1] - uvs[originVertex * 2 + 1])
                     * axisStart
                  + (uvs[sideVertex * 2 + 1] - uvs[originVertex * 2 + 1])
                     * sideStart;
               float axisU = (
                     uvs[axisVertex * 2] - uvs[originVertex * 2]
                  )
                  * (axisEnd - axisStart);
               float axisV = (
                     uvs[axisVertex * 2 + 1] - uvs[originVertex * 2 + 1]
                  )
                  * (axisEnd - axisStart);
               float sideU = (
                     uvs[sideVertex * 2] - uvs[originVertex * 2]
                  )
                  * (sideEnd - sideStart);
               float sideV = (
                     uvs[sideVertex * 2 + 1] - uvs[originVertex * 2 + 1]
                  )
                  * (sideEnd - sideStart);
               if (hasOpaqueSkinSample(
                  skin,
                  u,
                  v,
                  axisU,
                  axisV,
                  sideU,
                  sideV
               )) {
                  if (writeOffset + 20 > fragments.length) {
                     fragments = Arrays.copyOf(fragments, fragments.length * 2);
                  }

                  float axisCenter = (axisStart + axisEnd) * FRAGMENT_AXIS_MIDPOINT_SCALE;
                  float sideCenter = (sideStart + sideEnd) * FRAGMENT_SIDE_MIDPOINT_SCALE;
                  int fragmentOffset = writeOffset;

                  for (int component = 0; component < 3; component++) {
                     float originComponent = positions[originVertex * 3 + component];
                     float axisComponent = positions[axisVertex * 3 + component]
                        - originComponent;
                     float sideComponent = positions[sideVertex * 3 + component]
                        - originComponent;
                     fragments[fragmentOffset + component] = originComponent
                        + axisComponent * axisCenter
                        + sideComponent * sideCenter;
                     fragments[fragmentOffset + 3 + component] = axisComponent
                        * (axisEnd - axisStart)
                        * FRAGMENT_HALF_AXIS_SCALE;
                     fragments[fragmentOffset + 6 + component] = sideComponent
                        * (sideEnd - sideStart)
                        * FRAGMENT_HALF_SIDE_SCALE;
                     fragments[fragmentOffset + 9 + component] = mesh.normals[axisVertex
                           * 3
                        + component];
                  }

                  fragments[fragmentOffset + 12] = u;
                  fragments[fragmentOffset + 13] = v;
                  fragments[fragmentOffset + 14] = axisU;
                  fragments[fragmentOffset + 15] = axisV;
                  fragments[fragmentOffset + 16] = sideU;
                  fragments[fragmentOffset + 17] = sideV;
                  fragments[fragmentOffset + 18] = sg.SkinTrailParticleSystem.hashUnit(
                     quadIndex * 7919 + row * 131 + column, 17
                  );
                  fragments[fragmentOffset + 19] = Math.max(
                     0.0F, Math.min(1.0F, fragments[fragmentOffset + 1] / FRAGMENT_NORMALIZED_HEIGHT)
                  );
                  writeOffset += 20;
               }
            }
         }
      }

      mesh.fragmentCount = writeOffset / 20;
      return fragments;
   }

   private CloneTrailMeshCapture() {
   }

   private static boolean hasOpaqueSkinSample(
      sg.SkinTrailParticleSystem.Skin skin,
      float u,
      float v,
      float axisU,
      float axisV,
      float sideU,
      float sideV
   ) {
      for (int sampleRow = 0; sampleRow < 2; sampleRow++) {
         for (int sampleColumn = 0; sampleColumn < 2; sampleColumn++) {
            float axisFraction = (sampleColumn + ALPHA_SAMPLE_X_CENTER) / 2.0F;
            float sideFraction = (sampleRow + ALPHA_SAMPLE_Y_CENTER) / 2.0F;
            float sampleU = u
               + axisU * axisFraction
               + sideU * sideFraction;
            float sampleV = v
               + axisV * axisFraction
               + sideV * sideFraction;
            int pixelX = (int)Math.floor(sampleU * skin.width);
            int pixelY = (int)Math.floor(sampleV * skin.height);
            if (pixelX >= 0
               && pixelY >= 0
               && pixelX < skin.width
               && pixelY < skin.height
               && skin.pixels[pixelY * skin.width + pixelX] >>> 24 != 0) {
               return true;
            }
         }
      }

      return false;
   }

   static void capture(
      PlayerRenderState state, PlayerModel model, PoseStack pose, Vec3 cameraPosition
   ) {
      if (!state.isInvisible && !state.isSpectator) {
         boolean captureShatter = shatterClonesEnabled && acceptMovementSample(lastClonePosition, state, cloneSpacing) && shatterMeshes.size() < 8;
         boolean captureSilhouette = silhouettesEnabled && acceptMovementSample(lastSilhouettePosition, state, silhouetteSpacing) && silhouetteMeshes.size() < 48;
         if (captureShatter || captureSilhouette) {
            sg.CloneTrailMeshCapture.Mesh mesh = captureMesh(
               state, model, pose, cameraPosition
            );
            if (mesh != null) {
               if (captureShatter) {
                  mesh.fragments = buildSkinFragments(mesh, sg.TexturePixelCache.getPixels(mesh.skinTexture));
                  shatterMeshes.add(mesh);
               }

               if (captureSilhouette) {
                  silhouetteMeshes.add(mesh);
               }
            }
         }
      } else {
         lastClonePosition[3] = 0.0;
         lastSilhouettePosition[3] = 0.0;
      }
   }

   private static sg.CloneTrailMeshCapture.Mesh captureMesh(
      PlayerRenderState state, PlayerModel model, PoseStack pose, Vec3 cameraPosition
   ) {
      sg.CloneTrailMeshCapture.Recorder vertexRecorder = recorder;
      vertexRecorder.vertexCount = 0;
      model.renderToBuffer(pose, vertexRecorder, FULL_BRIGHT_PACKED_LIGHT, OverlayTexture.NO_OVERLAY);
      int vertexCount = vertexRecorder.vertexCount - vertexRecorder.vertexCount % 4;
      if (vertexCount == 0) {
         return null;
      }

      sg.CloneTrailMeshCapture.Mesh mesh = new sg.CloneTrailMeshCapture.Mesh();
      mesh.createdAt = simulationTime;
      mesh.x = state.x;
      mesh.y = state.y;
      mesh.z = state.z;
      mesh.skinTexture = state.skin.texture();
      mesh.vertexCount = vertexCount;
      mesh.positions = new float[vertexCount * 3];
      mesh.uvs = Arrays.copyOf(vertexRecorder.uvs, vertexCount * 2);
      mesh.normals = Arrays.copyOf(vertexRecorder.normals, vertexCount * 3);
      float cameraOffsetX = (float)(cameraPosition.x - state.x);
      float cameraOffsetY = (float)(cameraPosition.y - state.y);
      float cameraOffsetZ = (float)(cameraPosition.z - state.z);

      for (int vertex = 0; vertex < vertexCount; vertex++) {
         float x = vertexRecorder.positions[vertex * 3] + cameraOffsetX;
         float y = vertexRecorder.positions[vertex * 3 + 1] + cameraOffsetY;
         float z = vertexRecorder.positions[vertex * 3 + 2] + cameraOffsetZ;
         mesh.positions[vertex * 3] = x * MESH_HORIZONTAL_SHRINK_X;
         mesh.positions[vertex * 3 + 1] = MESH_SHRINK_ORIGIN_Y + (y - MESH_SHRINK_SOURCE_ORIGIN_Y) * MESH_VERTICAL_SHRINK;
         mesh.positions[vertex * 3 + 2] = z * MESH_HORIZONTAL_SHRINK_Z;
      }

      double bodyYawRadians = Math.toRadians(state.bodyRot);
      mesh.facingX = (float)Math.sin(bodyYawRadians);
      mesh.facingZ = (float)(-Math.cos(bodyYawRadians));
      return mesh;
   }

   public static void captureLocalPlayer(PlayerRenderState state, PlayerModel model, PoseStack pose) {
      if (captureEnabled) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null
            && state.britvaId == minecraft.player.getId()
            && RenderSystem.getProjectionType() == ProjectionType.PERSPECTIVE) {
            captureOccurred = true;
            capture(
               state, model, pose, minecraft.gameRenderer.getMainCamera().getPosition()
            );
         }
      }
   }

   static void expireMeshes() {
      double now = simulationTime;
      float shatterLifetime = shatterDelay + SHATTER_PREPARATION_SECONDS + SHATTER_PADDING_SECONDS + SHATTER_FRAGMENT_SECONDS;
      shatterMeshes.removeIf(
         mesh -> now - mesh.createdAt > shatterLifetime
            || now < mesh.createdAt - 1.0
      );
      silhouetteMeshes.removeIf(
         mesh -> now - mesh.createdAt > silhouetteLifetime || now < mesh.createdAt - 1.0
      );
   }

   private static void rememberPosition(double[] lastPosition, PlayerRenderState state) {
      lastPosition[0] = state.x;
      lastPosition[1] = state.y;
      lastPosition[2] = state.z;
      lastPosition[3] = 1.0;
   }

   public static void reset() {
      shatterMeshes.clear();
      silhouetteMeshes.clear();
      lastClonePosition[3] = 0.0;
      lastSilhouettePosition[3] = 0.0;
      captureOccurred = false;
   }

   static final class Mesh {
      double createdAt;
      double x;
      double y;
      double z;
      ResourceLocation skinTexture;
      int vertexCount;
      float[] positions;
      float[] uvs;
      float[] normals;
      float facingX;
      float facingZ;
      float[] fragments;
      int fragmentCount;
   }

   static final class Recorder implements VertexConsumer {
      float[] positions = new float[6144];
      float[] uvs = new float[4096];
      float[] normals = new float[6144];
      int vertexCount;

      @Override
      public VertexConsumer setUv(float u, float v) {
         int vertex = this.vertexCount - 1;
         this.uvs[vertex * 2] = u;
         this.uvs[vertex * 2 + 1] = v;
         return this;
      }

      @Override
      public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
         int vertex = this.vertexCount - 1;
         this.normals[vertex * 3] = normalX;
         this.normals[vertex * 3 + 1] = normalY;
         this.normals[vertex * 3 + 2] = normalZ;
         return this;
      }

      @Override
      public VertexConsumer setUv1(int overlayU, int overlayV) {
         return this;
      }

      @Override
      public VertexConsumer setUv2(int lightU, int lightV) {
         return this;
      }

      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         if (this.vertexCount == this.positions.length / 3) {
            this.positions = Arrays.copyOf(this.positions, this.positions.length * 2);
            this.uvs = Arrays.copyOf(this.uvs, this.uvs.length * 2);
            this.normals = Arrays.copyOf(this.normals, this.normals.length * 2);
         }

         int vertex = this.vertexCount++;
         this.positions[vertex * 3] = x;
         this.positions[vertex * 3 + 1] = y;
         this.positions[vertex * 3 + 2] = z;
         return this;
      }

      @Override
      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         return this;
      }
   }
}
