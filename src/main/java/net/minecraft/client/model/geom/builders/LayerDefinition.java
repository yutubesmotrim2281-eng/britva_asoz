package net.minecraft.client.model.geom.builders;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LayerDefinition {
   private final MeshDefinition mesh;
   private final MaterialDefinition material;

   private LayerDefinition(MeshDefinition arg0_m6d62c162584d13e1, MaterialDefinition arg1_m6d62c162584d13e1) {
      this.mesh = arg0_m6d62c162584d13e1;
      this.material = arg1_m6d62c162584d13e1;
   }

   public LayerDefinition apply(MeshTransformer arg0_m854e1a140dd3e890) {
      return new LayerDefinition(arg0_m854e1a140dd3e890.apply(this.mesh), this.material);
   }

   public static LayerDefinition create(MeshDefinition arg0_madae28bcba1fafb5, int arg1_madae28bcba1fafb5, int arg2_madae28bcba1fafb5) {
      return new LayerDefinition(arg0_madae28bcba1fafb5, new MaterialDefinition(arg1_madae28bcba1fafb5, arg2_madae28bcba1fafb5));
   }

   public ModelPart bakeRoot() {
      return this.mesh.getRoot().bake(this.material.xTexSize, this.material.yTexSize);
   }
}
