package net.minecraft.client.model.geom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public final class ModelPart {
   public static final float DEFAULT_SCALE = 1.0F;
   public float x;
   public float y;
   public float z;
   public float xRot;
   public float yRot;
   public float zRot;
   public float xScale = 1.0F;
   public float yScale = 1.0F;
   public float zScale = 1.0F;
   public boolean visible = true;
   public boolean skipDraw;
   public final List<ModelPart.Cube> cubes;
   private final Map<String, ModelPart> children;
   private PartPose initialPose = PartPose.ZERO;

   public void setPos(float arg0_ma6f6a8de1d21b3bf, float arg1_ma6f6a8de1d21b3bf, float arg2_ma6f6a8de1d21b3bf) {
      this.x = arg0_ma6f6a8de1d21b3bf;
      this.y = arg1_ma6f6a8de1d21b3bf;
      this.z = arg2_ma6f6a8de1d21b3bf;
   }

   public PartPose storePose() {
      return PartPose.offsetAndRotation(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot);
   }

   public void setRotation(float arg0_md9790e81e44c18c8, float arg1_md9790e81e44c18c8, float arg2_md9790e81e44c18c8) {
      this.xRot = arg0_md9790e81e44c18c8;
      this.yRot = arg1_md9790e81e44c18c8;
      this.zRot = arg2_md9790e81e44c18c8;
   }

   public void loadPose(PartPose arg0_m0deef74ed223460d) {
      this.x = arg0_m0deef74ed223460d.x();
      this.y = arg0_m0deef74ed223460d.y();
      this.z = arg0_m0deef74ed223460d.z();
      this.xRot = arg0_m0deef74ed223460d.xRot();
      this.yRot = arg0_m0deef74ed223460d.yRot();
      this.zRot = arg0_m0deef74ed223460d.zRot();
      this.xScale = arg0_m0deef74ed223460d.xScale();
      this.yScale = arg0_m0deef74ed223460d.yScale();
      this.zScale = arg0_m0deef74ed223460d.zScale();
   }

   public void offsetRotation(Vector3f arg0_m9b4f6d7f5f90bb6b) {
      this.xRot = this.xRot + arg0_m9b4f6d7f5f90bb6b.x();
      this.yRot = this.yRot + arg0_m9b4f6d7f5f90bb6b.y();
      this.zRot = this.zRot + arg0_m9b4f6d7f5f90bb6b.z();
   }

   public void rotateBy(Quaternionf arg0_mfc92987cbb231b9c) {
      Matrix3f local2_1_mfc92987cbb231b9c = new Matrix3f().rotationZYX(this.zRot, this.yRot, this.xRot);
      Matrix3f local3_2_mfc92987cbb231b9c = local2_1_mfc92987cbb231b9c.rotate(arg0_mfc92987cbb231b9c);
      Vector3f local4_3_mfc92987cbb231b9c = local3_2_mfc92987cbb231b9c.getEulerAnglesZYX(new Vector3f());
      this.setRotation(local4_3_mfc92987cbb231b9c.x, local4_3_mfc92987cbb231b9c.y, local4_3_mfc92987cbb231b9c.z);
   }

   public void offsetScale(Vector3f arg0_m6b21b571a08490cb) {
      this.xScale = this.xScale + arg0_m6b21b571a08490cb.x();
      this.yScale = this.yScale + arg0_m6b21b571a08490cb.y();
      this.zScale = this.zScale + arg0_m6b21b571a08490cb.z();
   }

   private void visit(PoseStack arg0_mcf9c7eb580a6a06f, ModelPart.Visitor arg1_mcf9c7eb580a6a06f, String arg2_mcf9c7eb580a6a06f) {
      if (!this.cubes.isEmpty() || !this.children.isEmpty()) {
         arg0_mcf9c7eb580a6a06f.pushPose();
         this.translateAndRotate(arg0_mcf9c7eb580a6a06f);
         PoseStack.Pose local4_2_mcf9c7eb580a6a06f = arg0_mcf9c7eb580a6a06f.last();

         for (int local5_3_mcf9c7eb580a6a06f = 0; local5_3_mcf9c7eb580a6a06f < this.cubes.size(); local5_3_mcf9c7eb580a6a06f++) {
            arg1_mcf9c7eb580a6a06f.visit(
               local4_2_mcf9c7eb580a6a06f, arg2_mcf9c7eb580a6a06f, local5_3_mcf9c7eb580a6a06f, this.cubes.get(local5_3_mcf9c7eb580a6a06f)
            );
         }

         String local5_5_mcf9c7eb580a6a06f = arg2_mcf9c7eb580a6a06f + "/";
         this.children
            .forEach(
               (arg3_m3d0b3684acfa7d90, arg4_m3d0b3684acfa7d90) -> arg4_m3d0b3684acfa7d90.visit(
                  arg0_mcf9c7eb580a6a06f, arg1_mcf9c7eb580a6a06f, local5_5_mcf9c7eb580a6a06f + arg3_m3d0b3684acfa7d90
               )
            );
         arg0_mcf9c7eb580a6a06f.popPose();
      }
   }

   public ModelPart(List<ModelPart.Cube> arg0_m2722a3f1de78b6fd, Map<String, ModelPart> arg1_m2722a3f1de78b6fd) {
      this.cubes = arg0_m2722a3f1de78b6fd;
      this.children = arg1_m2722a3f1de78b6fd;
   }

   public boolean isEmpty() {
      return this.cubes.isEmpty();
   }

   private void compile(
      PoseStack.Pose arg0_mc9748d16c49dd365,
      VertexConsumer arg1_mc9748d16c49dd365,
      int arg2_mc9748d16c49dd365,
      int arg3_mc9748d16c49dd365,
      int arg4_mc9748d16c49dd365
   ) {
      for (ModelPart.Cube local7_2_mc9748d16c49dd365 : this.cubes) {
         local7_2_mc9748d16c49dd365.compile(
            arg0_mc9748d16c49dd365, arg1_mc9748d16c49dd365, arg2_mc9748d16c49dd365, arg3_mc9748d16c49dd365, arg4_mc9748d16c49dd365
         );
      }
   }

   public void render(PoseStack arg0_mabdfca859e488db9, VertexConsumer arg1_mabdfca859e488db9, int arg2_mabdfca859e488db9, int arg3_mabdfca859e488db9) {
      this.render(arg0_mabdfca859e488db9, arg1_mabdfca859e488db9, arg2_mabdfca859e488db9, arg3_mabdfca859e488db9, -1);
   }

   public void visit(PoseStack arg0_md7fc9ddcd6f0f825, ModelPart.Visitor arg1_md7fc9ddcd6f0f825) {
      this.visit(arg0_md7fc9ddcd6f0f825, arg1_md7fc9ddcd6f0f825, "");
   }

   public void resetPose() {
      this.loadPose(this.initialPose);
   }

   public ModelPart.Cube getRandomCube(RandomSource arg0_mb19cb27941ef2747) {
      return this.cubes.get(arg0_mb19cb27941ef2747.nextInt(this.cubes.size()));
   }

   public Stream<ModelPart> getAllParts() {
      return Stream.concat(Stream.of(this), this.children.values().stream().flatMap(ModelPart::getAllParts));
   }

   public PartPose getInitialPose() {
      return this.initialPose;
   }

   public ModelPart getChild(String arg0_mca3101b392c2ae54) {
      ModelPart local2_1_mca3101b392c2ae54 = this.children.get(arg0_mca3101b392c2ae54);
      if (local2_1_mca3101b392c2ae54 == null) {
         throw new NoSuchElementException("Can't find part " + arg0_mca3101b392c2ae54);
      } else {
         return local2_1_mca3101b392c2ae54;
      }
   }

   public void setInitialPose(PartPose arg0_m6c464f7100c0d605) {
      this.initialPose = arg0_m6c464f7100c0d605;
   }

   public void render(
      PoseStack arg0_m7fadb6b7fed3abca,
      VertexConsumer arg1_m7fadb6b7fed3abca,
      int arg2_m7fadb6b7fed3abca,
      int arg3_m7fadb6b7fed3abca,
      int arg4_m7fadb6b7fed3abca
   ) {
      if (this.visible && (!this.cubes.isEmpty() || !this.children.isEmpty())) {
         arg0_m7fadb6b7fed3abca.pushPose();
         this.translateAndRotate(arg0_m7fadb6b7fed3abca);
         if (!this.skipDraw) {
            this.compile(arg0_m7fadb6b7fed3abca.last(), arg1_m7fadb6b7fed3abca, arg2_m7fadb6b7fed3abca, arg3_m7fadb6b7fed3abca, arg4_m7fadb6b7fed3abca);
         }

         for (ModelPart local7_4_m7fadb6b7fed3abca : this.children.values()) {
            local7_4_m7fadb6b7fed3abca.render(
               arg0_m7fadb6b7fed3abca, arg1_m7fadb6b7fed3abca, arg2_m7fadb6b7fed3abca, arg3_m7fadb6b7fed3abca, arg4_m7fadb6b7fed3abca
            );
         }

         arg0_m7fadb6b7fed3abca.popPose();
      }
   }

   public void copyFrom(ModelPart arg0_m321a71d3f28b5359) {
      this.xScale = arg0_m321a71d3f28b5359.xScale;
      this.yScale = arg0_m321a71d3f28b5359.yScale;
      this.zScale = arg0_m321a71d3f28b5359.zScale;
      this.xRot = arg0_m321a71d3f28b5359.xRot;
      this.yRot = arg0_m321a71d3f28b5359.yRot;
      this.zRot = arg0_m321a71d3f28b5359.zRot;
      this.x = arg0_m321a71d3f28b5359.x;
      this.y = arg0_m321a71d3f28b5359.y;
      this.z = arg0_m321a71d3f28b5359.z;
   }

   public boolean hasChild(String arg0_mc6229b5f7e066c5c) {
      return this.children.containsKey(arg0_mc6229b5f7e066c5c);
   }

   public void offsetPos(Vector3f arg0_m38f158708318530a) {
      this.x = this.x + arg0_m38f158708318530a.x();
      this.y = this.y + arg0_m38f158708318530a.y();
      this.z = this.z + arg0_m38f158708318530a.z();
   }

   public void translateAndRotate(PoseStack arg0_md21784968dca4101) {
      arg0_md21784968dca4101.translate(this.x / 16.0F, this.y / 16.0F, this.z / 16.0F);
      if (this.xRot != 0.0F || this.yRot != 0.0F || this.zRot != 0.0F) {
         arg0_md21784968dca4101.mulPose(new Quaternionf().rotationZYX(this.zRot, this.yRot, this.xRot));
      }

      if (this.xScale != 1.0F || this.yScale != 1.0F || this.zScale != 1.0F) {
         arg0_md21784968dca4101.scale(this.xScale, this.yScale, this.zScale);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Cube {
      public final ModelPart.Polygon[] polygons;
      public final float minX;
      public final float minY;
      public final float minZ;
      public final float maxX;
      public final float maxY;
      public final float maxZ;

      public void compile(
         PoseStack.Pose arg0_mbfeecc3785d57a6d,
         VertexConsumer arg1_mbfeecc3785d57a6d,
         int arg2_mbfeecc3785d57a6d,
         int arg3_mbfeecc3785d57a6d,
         int arg4_mbfeecc3785d57a6d
      ) {
         Matrix4f local6_1_mbfeecc3785d57a6d = arg0_mbfeecc3785d57a6d.pose();
         Vector3f local7_2_mbfeecc3785d57a6d = new Vector3f();

         for (ModelPart.Polygon local11_4_mbfeecc3785d57a6d : this.polygons) {
            Vector3f local12_5_mbfeecc3785d57a6d = arg0_mbfeecc3785d57a6d.transformNormal(local11_4_mbfeecc3785d57a6d.normal, local7_2_mbfeecc3785d57a6d);
            float local13_6_mbfeecc3785d57a6d = local12_5_mbfeecc3785d57a6d.x();
            float local14_7_mbfeecc3785d57a6d = local12_5_mbfeecc3785d57a6d.y();
            float local15_8_mbfeecc3785d57a6d = local12_5_mbfeecc3785d57a6d.z();

            for (ModelPart.Vertex local19_10_mbfeecc3785d57a6d : local11_4_mbfeecc3785d57a6d.vertices) {
               float local20_11_mbfeecc3785d57a6d = local19_10_mbfeecc3785d57a6d.pos.x() / 16.0F;
               float local21_12_mbfeecc3785d57a6d = local19_10_mbfeecc3785d57a6d.pos.y() / 16.0F;
               float local22_13_mbfeecc3785d57a6d = local19_10_mbfeecc3785d57a6d.pos.z() / 16.0F;
               Vector3f local23_14_mbfeecc3785d57a6d = local6_1_mbfeecc3785d57a6d.transformPosition(
                  local20_11_mbfeecc3785d57a6d, local21_12_mbfeecc3785d57a6d, local22_13_mbfeecc3785d57a6d, local7_2_mbfeecc3785d57a6d
               );
               arg1_mbfeecc3785d57a6d.addVertex(
                  local23_14_mbfeecc3785d57a6d.x(),
                  local23_14_mbfeecc3785d57a6d.y(),
                  local23_14_mbfeecc3785d57a6d.z(),
                  arg4_mbfeecc3785d57a6d,
                  local19_10_mbfeecc3785d57a6d.u,
                  local19_10_mbfeecc3785d57a6d.v,
                  arg3_mbfeecc3785d57a6d,
                  arg2_mbfeecc3785d57a6d,
                  local13_6_mbfeecc3785d57a6d,
                  local14_7_mbfeecc3785d57a6d,
                  local15_8_mbfeecc3785d57a6d
               );
            }
         }
      }

      public Cube(
         int arg0_md14ae4edbab797bd,
         int arg1_md14ae4edbab797bd,
         float arg2_md14ae4edbab797bd,
         float arg3_md14ae4edbab797bd,
         float arg4_md14ae4edbab797bd,
         float arg5_md14ae4edbab797bd,
         float arg6_md14ae4edbab797bd,
         float arg7_md14ae4edbab797bd,
         float arg8_md14ae4edbab797bd,
         float arg9_md14ae4edbab797bd,
         float arg10_md14ae4edbab797bd,
         boolean arg11_md14ae4edbab797bd,
         float arg12_md14ae4edbab797bd,
         float arg13_md14ae4edbab797bd,
         Set<Direction> arg14_md14ae4edbab797bd
      ) {
         this.minX = arg2_md14ae4edbab797bd;
         this.minY = arg3_md14ae4edbab797bd;
         this.minZ = arg4_md14ae4edbab797bd;
         this.maxX = arg2_md14ae4edbab797bd + arg5_md14ae4edbab797bd;
         this.maxY = arg3_md14ae4edbab797bd + arg6_md14ae4edbab797bd;
         this.maxZ = arg4_md14ae4edbab797bd + arg7_md14ae4edbab797bd;
         this.polygons = new ModelPart.Polygon[arg14_md14ae4edbab797bd.size()];
         float local16_1_md14ae4edbab797bd = arg2_md14ae4edbab797bd + arg5_md14ae4edbab797bd;
         float local17_2_md14ae4edbab797bd = arg3_md14ae4edbab797bd + arg6_md14ae4edbab797bd;
         float local18_3_md14ae4edbab797bd = arg4_md14ae4edbab797bd + arg7_md14ae4edbab797bd;
         arg2_md14ae4edbab797bd -= arg8_md14ae4edbab797bd;
         arg3_md14ae4edbab797bd -= arg9_md14ae4edbab797bd;
         arg4_md14ae4edbab797bd -= arg10_md14ae4edbab797bd;
         local16_1_md14ae4edbab797bd += arg8_md14ae4edbab797bd;
         local17_2_md14ae4edbab797bd += arg9_md14ae4edbab797bd;
         local18_3_md14ae4edbab797bd += arg10_md14ae4edbab797bd;
         if (arg11_md14ae4edbab797bd) {
            float local19_4_md14ae4edbab797bd = local16_1_md14ae4edbab797bd;
            local16_1_md14ae4edbab797bd = arg2_md14ae4edbab797bd;
            arg2_md14ae4edbab797bd = local19_4_md14ae4edbab797bd;
         }

         ModelPart.Vertex local19_6_md14ae4edbab797bd = new ModelPart.Vertex(arg2_md14ae4edbab797bd, arg3_md14ae4edbab797bd, arg4_md14ae4edbab797bd, 0.0F, 0.0F);
         ModelPart.Vertex local20_7_md14ae4edbab797bd = new ModelPart.Vertex(
            local16_1_md14ae4edbab797bd, arg3_md14ae4edbab797bd, arg4_md14ae4edbab797bd, 0.0F, 8.0F
         );
         ModelPart.Vertex local21_8_md14ae4edbab797bd = new ModelPart.Vertex(
            local16_1_md14ae4edbab797bd, local17_2_md14ae4edbab797bd, arg4_md14ae4edbab797bd, 8.0F, 8.0F
         );
         ModelPart.Vertex local22_9_md14ae4edbab797bd = new ModelPart.Vertex(
            arg2_md14ae4edbab797bd, local17_2_md14ae4edbab797bd, arg4_md14ae4edbab797bd, 8.0F, 0.0F
         );
         ModelPart.Vertex local23_10_md14ae4edbab797bd = new ModelPart.Vertex(
            arg2_md14ae4edbab797bd, arg3_md14ae4edbab797bd, local18_3_md14ae4edbab797bd, 0.0F, 0.0F
         );
         ModelPart.Vertex local24_11_md14ae4edbab797bd = new ModelPart.Vertex(
            local16_1_md14ae4edbab797bd, arg3_md14ae4edbab797bd, local18_3_md14ae4edbab797bd, 0.0F, 8.0F
         );
         ModelPart.Vertex local25_12_md14ae4edbab797bd = new ModelPart.Vertex(
            local16_1_md14ae4edbab797bd, local17_2_md14ae4edbab797bd, local18_3_md14ae4edbab797bd, 8.0F, 8.0F
         );
         ModelPart.Vertex local26_13_md14ae4edbab797bd = new ModelPart.Vertex(
            arg2_md14ae4edbab797bd, local17_2_md14ae4edbab797bd, local18_3_md14ae4edbab797bd, 8.0F, 0.0F
         );
         float local27_14_md14ae4edbab797bd = arg0_md14ae4edbab797bd;
         float local28_15_md14ae4edbab797bd = arg0_md14ae4edbab797bd + arg7_md14ae4edbab797bd;
         float local29_16_md14ae4edbab797bd = arg0_md14ae4edbab797bd + arg7_md14ae4edbab797bd + arg5_md14ae4edbab797bd;
         float local30_17_md14ae4edbab797bd = arg0_md14ae4edbab797bd + arg7_md14ae4edbab797bd + arg5_md14ae4edbab797bd + arg5_md14ae4edbab797bd;
         float local31_18_md14ae4edbab797bd = arg0_md14ae4edbab797bd + arg7_md14ae4edbab797bd + arg5_md14ae4edbab797bd + arg7_md14ae4edbab797bd;
         float local32_19_md14ae4edbab797bd = arg0_md14ae4edbab797bd
            + arg7_md14ae4edbab797bd
            + arg5_md14ae4edbab797bd
            + arg7_md14ae4edbab797bd
            + arg5_md14ae4edbab797bd;
         float local33_20_md14ae4edbab797bd = arg1_md14ae4edbab797bd;
         float local34_21_md14ae4edbab797bd = arg1_md14ae4edbab797bd + arg7_md14ae4edbab797bd;
         float local35_22_md14ae4edbab797bd = arg1_md14ae4edbab797bd + arg7_md14ae4edbab797bd + arg6_md14ae4edbab797bd;
         int local36_23_md14ae4edbab797bd = 0;
         if (arg14_md14ae4edbab797bd.contains(Direction.DOWN)) {
            this.polygons[local36_23_md14ae4edbab797bd++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{local24_11_md14ae4edbab797bd, local23_10_md14ae4edbab797bd, local19_6_md14ae4edbab797bd, local20_7_md14ae4edbab797bd},
               local28_15_md14ae4edbab797bd,
               local33_20_md14ae4edbab797bd,
               local29_16_md14ae4edbab797bd,
               local34_21_md14ae4edbab797bd,
               arg12_md14ae4edbab797bd,
               arg13_md14ae4edbab797bd,
               arg11_md14ae4edbab797bd,
               Direction.DOWN
            );
         }

         if (arg14_md14ae4edbab797bd.contains(Direction.UP)) {
            this.polygons[local36_23_md14ae4edbab797bd++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{local21_8_md14ae4edbab797bd, local22_9_md14ae4edbab797bd, local26_13_md14ae4edbab797bd, local25_12_md14ae4edbab797bd},
               local29_16_md14ae4edbab797bd,
               local34_21_md14ae4edbab797bd,
               local30_17_md14ae4edbab797bd,
               local33_20_md14ae4edbab797bd,
               arg12_md14ae4edbab797bd,
               arg13_md14ae4edbab797bd,
               arg11_md14ae4edbab797bd,
               Direction.UP
            );
         }

         if (arg14_md14ae4edbab797bd.contains(Direction.WEST)) {
            this.polygons[local36_23_md14ae4edbab797bd++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{local19_6_md14ae4edbab797bd, local23_10_md14ae4edbab797bd, local26_13_md14ae4edbab797bd, local22_9_md14ae4edbab797bd},
               local27_14_md14ae4edbab797bd,
               local34_21_md14ae4edbab797bd,
               local28_15_md14ae4edbab797bd,
               local35_22_md14ae4edbab797bd,
               arg12_md14ae4edbab797bd,
               arg13_md14ae4edbab797bd,
               arg11_md14ae4edbab797bd,
               Direction.WEST
            );
         }

         if (arg14_md14ae4edbab797bd.contains(Direction.NORTH)) {
            this.polygons[local36_23_md14ae4edbab797bd++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{local20_7_md14ae4edbab797bd, local19_6_md14ae4edbab797bd, local22_9_md14ae4edbab797bd, local21_8_md14ae4edbab797bd},
               local28_15_md14ae4edbab797bd,
               local34_21_md14ae4edbab797bd,
               local29_16_md14ae4edbab797bd,
               local35_22_md14ae4edbab797bd,
               arg12_md14ae4edbab797bd,
               arg13_md14ae4edbab797bd,
               arg11_md14ae4edbab797bd,
               Direction.NORTH
            );
         }

         if (arg14_md14ae4edbab797bd.contains(Direction.EAST)) {
            this.polygons[local36_23_md14ae4edbab797bd++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{local24_11_md14ae4edbab797bd, local20_7_md14ae4edbab797bd, local21_8_md14ae4edbab797bd, local25_12_md14ae4edbab797bd},
               local29_16_md14ae4edbab797bd,
               local34_21_md14ae4edbab797bd,
               local31_18_md14ae4edbab797bd,
               local35_22_md14ae4edbab797bd,
               arg12_md14ae4edbab797bd,
               arg13_md14ae4edbab797bd,
               arg11_md14ae4edbab797bd,
               Direction.EAST
            );
         }

         if (arg14_md14ae4edbab797bd.contains(Direction.SOUTH)) {
            this.polygons[local36_23_md14ae4edbab797bd] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{local23_10_md14ae4edbab797bd, local24_11_md14ae4edbab797bd, local25_12_md14ae4edbab797bd, local26_13_md14ae4edbab797bd},
               local31_18_md14ae4edbab797bd,
               local34_21_md14ae4edbab797bd,
               local32_19_md14ae4edbab797bd,
               local35_22_md14ae4edbab797bd,
               arg12_md14ae4edbab797bd,
               arg13_md14ae4edbab797bd,
               arg11_md14ae4edbab797bd,
               Direction.SOUTH
            );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Polygon(ModelPart.Vertex[] vertices, Vector3f normal) {
      public Polygon(
         ModelPart.Vertex[] arg0_me299b10542b3114c,
         float arg1_me299b10542b3114c,
         float arg2_me299b10542b3114c,
         float arg3_me299b10542b3114c,
         float arg4_me299b10542b3114c,
         float arg5_me299b10542b3114c,
         float arg6_me299b10542b3114c,
         boolean arg7_me299b10542b3114c,
         Direction arg8_me299b10542b3114c
      ) {
         this(arg0_me299b10542b3114c, arg8_me299b10542b3114c.step());
         float local10_1_me299b10542b3114c = 0.0F / arg5_me299b10542b3114c;
         float local11_2_me299b10542b3114c = 0.0F / arg6_me299b10542b3114c;
         arg0_me299b10542b3114c[0] = arg0_me299b10542b3114c[0]
            .remap(
               arg3_me299b10542b3114c / arg5_me299b10542b3114c - local10_1_me299b10542b3114c,
               arg2_me299b10542b3114c / arg6_me299b10542b3114c + local11_2_me299b10542b3114c
            );
         arg0_me299b10542b3114c[1] = arg0_me299b10542b3114c[1]
            .remap(
               arg1_me299b10542b3114c / arg5_me299b10542b3114c + local10_1_me299b10542b3114c,
               arg2_me299b10542b3114c / arg6_me299b10542b3114c + local11_2_me299b10542b3114c
            );
         arg0_me299b10542b3114c[2] = arg0_me299b10542b3114c[2]
            .remap(
               arg1_me299b10542b3114c / arg5_me299b10542b3114c + local10_1_me299b10542b3114c,
               arg4_me299b10542b3114c / arg6_me299b10542b3114c - local11_2_me299b10542b3114c
            );
         arg0_me299b10542b3114c[3] = arg0_me299b10542b3114c[3]
            .remap(
               arg3_me299b10542b3114c / arg5_me299b10542b3114c - local10_1_me299b10542b3114c,
               arg4_me299b10542b3114c / arg6_me299b10542b3114c - local11_2_me299b10542b3114c
            );
         if (arg7_me299b10542b3114c) {
            int local12_3_me299b10542b3114c = arg0_me299b10542b3114c.length;

            for (int local13_4_me299b10542b3114c = 0; local13_4_me299b10542b3114c < local12_3_me299b10542b3114c / 2; local13_4_me299b10542b3114c++) {
               ModelPart.Vertex local14_5_me299b10542b3114c = arg0_me299b10542b3114c[local13_4_me299b10542b3114c];
               arg0_me299b10542b3114c[local13_4_me299b10542b3114c] = arg0_me299b10542b3114c[local12_3_me299b10542b3114c - 1 - local13_4_me299b10542b3114c];
               arg0_me299b10542b3114c[local12_3_me299b10542b3114c - 1 - local13_4_me299b10542b3114c] = local14_5_me299b10542b3114c;
            }
         }

         if (arg7_me299b10542b3114c) {
            this.normal.mul(-1.0F, 1.0F, 1.0F);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Vertex(Vector3f pos, float u, float v) {
      public Vertex(
         float arg0_mfed7664459237811, float arg1_mfed7664459237811, float arg2_mfed7664459237811, float arg3_mfed7664459237811, float arg4_mfed7664459237811
      ) {
         this(new Vector3f(arg0_mfed7664459237811, arg1_mfed7664459237811, arg2_mfed7664459237811), arg3_mfed7664459237811, arg4_mfed7664459237811);
      }

      public ModelPart.Vertex remap(float arg0_md3b4cf1576470ac1, float arg1_md3b4cf1576470ac1) {
         return new ModelPart.Vertex(this.pos, arg0_md3b4cf1576470ac1, arg1_md3b4cf1576470ac1);
      }
   }

   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   public interface Visitor {
      void visit(PoseStack.Pose var1, String var2, int var3, ModelPart.Cube var4);
   }
}
