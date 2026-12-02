package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuardianModel extends EntityModel<GuardianRenderState> {
   public static final MeshTransformer ELDER_GUARDIAN_SCALE = MeshTransformer.scaling(2.35F);
   private static final float[] SPIKE_X_ROT = new float[]{1.75F, 0.25F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, 1.25F, 0.75F, 0.0F, 0.0F};
   private static final float[] SPIKE_Y_ROT = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.25F, 1.75F, 1.25F, 0.75F, 0.0F, 0.0F, 0.0F, 0.0F};
   private static final float[] SPIKE_Z_ROT = new float[]{0.0F, 0.0F, 0.25F, 1.75F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.75F, 1.25F};
   private static final float[] SPIKE_X = new float[]{0.0F, 0.0F, 8.0F, -8.0F, -8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F, 8.0F, -8.0F};
   private static final float[] SPIKE_Y = new float[]{-8.0F, -8.0F, -8.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F};
   private static final float[] SPIKE_Z = new float[]{8.0F, -8.0F, 0.0F, 0.0F, -8.0F, -8.0F, 8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F};
   private static final String EYE = "eye";
   private static final String TAIL_0 = "tail0";
   private static final String TAIL_1 = "tail1";
   private static final String TAIL_2 = "tail2";
   private final ModelPart head;
   private final ModelPart eye;
   private final ModelPart[] spikeParts = new ModelPart[12];
   private final ModelPart[] tailParts;

   private static float getSpikeY(int arg0_m17f0b0d72541cbd1, float arg1_m17f0b0d72541cbd1, float arg2_m17f0b0d72541cbd1) {
      return 16.0F + SPIKE_Y[arg0_m17f0b0d72541cbd1] * getSpikeOffset(arg0_m17f0b0d72541cbd1, arg1_m17f0b0d72541cbd1, arg2_m17f0b0d72541cbd1);
   }

   private void setupSpikes(float arg0_m4f0d5ce4cbf1b722, float arg1_m4f0d5ce4cbf1b722) {
      for (int local3_1_m4f0d5ce4cbf1b722 = 0; local3_1_m4f0d5ce4cbf1b722 < 12; local3_1_m4f0d5ce4cbf1b722++) {
         this.spikeParts[local3_1_m4f0d5ce4cbf1b722].x = getSpikeX(local3_1_m4f0d5ce4cbf1b722, arg0_m4f0d5ce4cbf1b722, arg1_m4f0d5ce4cbf1b722);
         this.spikeParts[local3_1_m4f0d5ce4cbf1b722].y = getSpikeY(local3_1_m4f0d5ce4cbf1b722, arg0_m4f0d5ce4cbf1b722, arg1_m4f0d5ce4cbf1b722);
         this.spikeParts[local3_1_m4f0d5ce4cbf1b722].z = getSpikeZ(local3_1_m4f0d5ce4cbf1b722, arg0_m4f0d5ce4cbf1b722, arg1_m4f0d5ce4cbf1b722);
      }
   }

   public void setupAnim(GuardianRenderState arg0_m6cf77fdf2d99beda) {
      super.setupAnim(arg0_m6cf77fdf2d99beda);
      this.head.yRot = arg0_m6cf77fdf2d99beda.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_m6cf77fdf2d99beda.xRot * (float) (Math.PI / 180.0);
      float local2_1_m6cf77fdf2d99beda = (1.0F - arg0_m6cf77fdf2d99beda.spikesAnimation) * 0.55F;
      this.setupSpikes(arg0_m6cf77fdf2d99beda.ageInTicks, local2_1_m6cf77fdf2d99beda);
      if (arg0_m6cf77fdf2d99beda.lookAtPosition != null && arg0_m6cf77fdf2d99beda.lookDirection != null) {
         double local3_2_m6cf77fdf2d99beda = arg0_m6cf77fdf2d99beda.lookAtPosition.y - arg0_m6cf77fdf2d99beda.eyePosition.y;
         if (local3_2_m6cf77fdf2d99beda > 0.0) {
            this.eye.y = 0.0F;
         } else {
            this.eye.y = 1.0F;
         }

         Vec3 local5_5_m6cf77fdf2d99beda = arg0_m6cf77fdf2d99beda.lookDirection;
         local5_5_m6cf77fdf2d99beda = new Vec3(local5_5_m6cf77fdf2d99beda.x, 0.0, local5_5_m6cf77fdf2d99beda.z);
         Vec3 local6_6_m6cf77fdf2d99beda = new Vec3(
               arg0_m6cf77fdf2d99beda.eyePosition.x - arg0_m6cf77fdf2d99beda.lookAtPosition.x,
               0.0,
               arg0_m6cf77fdf2d99beda.eyePosition.z - arg0_m6cf77fdf2d99beda.lookAtPosition.z
            )
            .normalize()
            .yRot((float) (Math.PI / 2));
         double local7_7_m6cf77fdf2d99beda = local5_5_m6cf77fdf2d99beda.dot(local6_6_m6cf77fdf2d99beda);
         this.eye.x = Mth.sqrt((float)Math.abs(local7_7_m6cf77fdf2d99beda)) * 2.0F * (float)Math.signum(local7_7_m6cf77fdf2d99beda);
      }

      this.eye.visible = true;
      float local3_9_m6cf77fdf2d99beda = arg0_m6cf77fdf2d99beda.tailAnimation;
      this.tailParts[0].yRot = Mth.sin(local3_9_m6cf77fdf2d99beda) * (float) Math.PI * 0.05F;
      this.tailParts[1].yRot = Mth.sin(local3_9_m6cf77fdf2d99beda) * (float) Math.PI * 0.1F;
      this.tailParts[2].yRot = Mth.sin(local3_9_m6cf77fdf2d99beda) * (float) Math.PI * 0.15F;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m4c50ebdcac2eb16b = new MeshDefinition();
      PartDefinition local1_1_m4c50ebdcac2eb16b = local0_0_m4c50ebdcac2eb16b.getRoot();
      PartDefinition local2_2_m4c50ebdcac2eb16b = local1_1_m4c50ebdcac2eb16b.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-6.0F, 10.0F, -8.0F, 12.0F, 12.0F, 16.0F)
            .texOffs(0, 28)
            .addBox(-8.0F, 10.0F, -6.0F, 2.0F, 12.0F, 12.0F)
            .texOffs(0, 28)
            .addBox(6.0F, 10.0F, -6.0F, 2.0F, 12.0F, 12.0F, true)
            .texOffs(16, 40)
            .addBox(-6.0F, 8.0F, -6.0F, 12.0F, 2.0F, 12.0F)
            .texOffs(16, 40)
            .addBox(-6.0F, 22.0F, -6.0F, 12.0F, 2.0F, 12.0F),
         PartPose.ZERO
      );
      CubeListBuilder local3_3_m4c50ebdcac2eb16b = CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 9.0F, 2.0F);

      for (int local4_4_m4c50ebdcac2eb16b = 0; local4_4_m4c50ebdcac2eb16b < 12; local4_4_m4c50ebdcac2eb16b++) {
         float local5_5_m4c50ebdcac2eb16b = getSpikeX(local4_4_m4c50ebdcac2eb16b, 0.0F, 0.0F);
         float local6_6_m4c50ebdcac2eb16b = getSpikeY(local4_4_m4c50ebdcac2eb16b, 0.0F, 0.0F);
         float local7_7_m4c50ebdcac2eb16b = getSpikeZ(local4_4_m4c50ebdcac2eb16b, 0.0F, 0.0F);
         float local8_8_m4c50ebdcac2eb16b = (float) Math.PI * SPIKE_X_ROT[local4_4_m4c50ebdcac2eb16b];
         float local9_9_m4c50ebdcac2eb16b = (float) Math.PI * SPIKE_Y_ROT[local4_4_m4c50ebdcac2eb16b];
         float local10_10_m4c50ebdcac2eb16b = (float) Math.PI * SPIKE_Z_ROT[local4_4_m4c50ebdcac2eb16b];
         local2_2_m4c50ebdcac2eb16b.addOrReplaceChild(
            createSpikeName(local4_4_m4c50ebdcac2eb16b),
            local3_3_m4c50ebdcac2eb16b,
            PartPose.offsetAndRotation(
               local5_5_m4c50ebdcac2eb16b,
               local6_6_m4c50ebdcac2eb16b,
               local7_7_m4c50ebdcac2eb16b,
               local8_8_m4c50ebdcac2eb16b,
               local9_9_m4c50ebdcac2eb16b,
               local10_10_m4c50ebdcac2eb16b
            )
         );
      }

      local2_2_m4c50ebdcac2eb16b.addOrReplaceChild(
         "eye", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, 15.0F, 0.0F, 2.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, -8.25F)
      );
      PartDefinition local4_13_m4c50ebdcac2eb16b = local2_2_m4c50ebdcac2eb16b.addOrReplaceChild(
         "tail0", CubeListBuilder.create().texOffs(40, 0).addBox(-2.0F, 14.0F, 7.0F, 4.0F, 4.0F, 8.0F), PartPose.ZERO
      );
      PartDefinition local5_14_m4c50ebdcac2eb16b = local4_13_m4c50ebdcac2eb16b.addOrReplaceChild(
         "tail1", CubeListBuilder.create().texOffs(0, 54).addBox(0.0F, 14.0F, 0.0F, 3.0F, 3.0F, 7.0F), PartPose.offset(-1.5F, 0.5F, 14.0F)
      );
      local5_14_m4c50ebdcac2eb16b.addOrReplaceChild(
         "tail2",
         CubeListBuilder.create().texOffs(41, 32).addBox(0.0F, 14.0F, 0.0F, 2.0F, 2.0F, 6.0F).texOffs(25, 19).addBox(1.0F, 10.5F, 3.0F, 1.0F, 9.0F, 9.0F),
         PartPose.offset(0.5F, 0.5F, 6.0F)
      );
      return LayerDefinition.create(local0_0_m4c50ebdcac2eb16b, 64, 64);
   }

   private static float getSpikeOffset(int arg0_m8cc05bc04249f930, float arg1_m8cc05bc04249f930, float arg2_m8cc05bc04249f930) {
      return 1.0F + Mth.cos(arg1_m8cc05bc04249f930 * 1.5F + arg0_m8cc05bc04249f930) * 0.01F - arg2_m8cc05bc04249f930;
   }

   public GuardianModel(ModelPart arg0_m5acc90554cc4fbe0) {
      super(arg0_m5acc90554cc4fbe0);
      this.head = arg0_m5acc90554cc4fbe0.getChild("head");

      for (int local2_1_m5acc90554cc4fbe0 = 0; local2_1_m5acc90554cc4fbe0 < this.spikeParts.length; local2_1_m5acc90554cc4fbe0++) {
         this.spikeParts[local2_1_m5acc90554cc4fbe0] = this.head.getChild(createSpikeName(local2_1_m5acc90554cc4fbe0));
      }

      this.eye = this.head.getChild("eye");
      this.tailParts = new ModelPart[3];
      this.tailParts[0] = this.head.getChild("tail0");
      this.tailParts[1] = this.tailParts[0].getChild("tail1");
      this.tailParts[2] = this.tailParts[1].getChild("tail2");
   }

   private static float getSpikeX(int arg0_m4e9f7b759374968a, float arg1_m4e9f7b759374968a, float arg2_m4e9f7b759374968a) {
      return SPIKE_X[arg0_m4e9f7b759374968a] * getSpikeOffset(arg0_m4e9f7b759374968a, arg1_m4e9f7b759374968a, arg2_m4e9f7b759374968a);
   }

   private static String createSpikeName(int arg0_m17e8a8bdd6da1afa) {
      return "spike" + arg0_m17e8a8bdd6da1afa;
   }

   private static float getSpikeZ(int arg0_m342ba6a83d3fbf73, float arg1_m342ba6a83d3fbf73, float arg2_m342ba6a83d3fbf73) {
      return SPIKE_Z[arg0_m342ba6a83d3fbf73] * getSpikeOffset(arg0_m342ba6a83d3fbf73, arg1_m342ba6a83d3fbf73, arg2_m342ba6a83d3fbf73);
   }

   public static LayerDefinition createElderGuardianLayer() {
      return createBodyLayer().apply(ELDER_GUARDIAN_SCALE);
   }
}
