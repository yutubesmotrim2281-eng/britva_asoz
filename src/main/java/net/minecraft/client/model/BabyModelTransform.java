package net.minecraft.client.model;

import java.util.Set;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record BabyModelTransform(
   boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset, float babyHeadScale, float babyBodyScale, float bodyYOffset, Set<String> headParts
) implements MeshTransformer {
   @Override
   public MeshDefinition apply(MeshDefinition arg0_m7525211372fbe847) {
      float local2_3_m7525211372fbe847 = this.scaleHead ? 1.5F / this.babyHeadScale : 1.0F;
      float local3_4_m7525211372fbe847 = 1.0F / this.babyBodyScale;
      UnaryOperator<PartPose> local4_5_m7525211372fbe847 = arg1_m75e5ee99dbd4a3cf -> arg1_m75e5ee99dbd4a3cf.translated(
            0.0F, this.babyYHeadOffset, this.babyZHeadOffset
         )
         .scaled(local2_3_m7525211372fbe847);
      UnaryOperator<PartPose> local5_6_m7525211372fbe847 = arg1_m95e29664dede8b47 -> arg1_m95e29664dede8b47.translated(0.0F, this.bodyYOffset, 0.0F)
         .scaled(local3_4_m7525211372fbe847);
      MeshDefinition local6_7_m7525211372fbe847 = new MeshDefinition();

      for (Entry<String, PartDefinition> local8_9_m7525211372fbe847 : arg0_m7525211372fbe847.getRoot().getChildren()) {
         String local9_10_m7525211372fbe847 = local8_9_m7525211372fbe847.getKey();
         PartDefinition local10_11_m7525211372fbe847 = local8_9_m7525211372fbe847.getValue();
         local6_7_m7525211372fbe847.getRoot()
            .addOrReplaceChild(
               local9_10_m7525211372fbe847,
               local10_11_m7525211372fbe847.transformed(
                  this.headParts.contains(local9_10_m7525211372fbe847) ? local4_5_m7525211372fbe847 : local5_6_m7525211372fbe847
               )
            );
      }

      return local6_7_m7525211372fbe847;
   }

   public BabyModelTransform(boolean arg0_mf2fd6f7612b03e34, float arg1_mf2fd6f7612b03e34, float arg2_mf2fd6f7612b03e34, Set<String> arg3_mf2fd6f7612b03e34) {
      this(arg0_mf2fd6f7612b03e34, arg1_mf2fd6f7612b03e34, arg2_mf2fd6f7612b03e34, 2.0F, 2.0F, 24.0F, arg3_mf2fd6f7612b03e34);
   }

   public BabyModelTransform(Set<String> arg0_mb244543506a48c40) {
      this(false, 5.0F, 2.0F, arg0_mb244543506a48c40);
   }
}
