package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;

public class JigsawJunction {
   private final int sourceX;
   private final int sourceGroundY;
   private final int sourceZ;
   private final int deltaY;
   private final StructureTemplatePool.Projection destProjection;

   public int getSourceGroundY() {
      return this.sourceGroundY;
   }

   public int getSourceX() {
      return this.sourceX;
   }

   public int getSourceZ() {
      return this.sourceZ;
   }

   @Override
   public String toString() {
      return "JigsawJunction{sourceX="
         + this.sourceX
         + ", sourceGroundY="
         + this.sourceGroundY
         + ", sourceZ="
         + this.sourceZ
         + ", deltaY="
         + this.deltaY
         + ", destProjection="
         + this.destProjection
         + "}";
   }

   public static <T> JigsawJunction deserialize(Dynamic<T> arg0_m6f898829907da81e) {
      return new JigsawJunction(
         arg0_m6f898829907da81e.get("source_x").asInt(0),
         arg0_m6f898829907da81e.get("source_ground_y").asInt(0),
         arg0_m6f898829907da81e.get("source_z").asInt(0),
         arg0_m6f898829907da81e.get("delta_y").asInt(0),
         StructureTemplatePool.Projection.byName(arg0_m6f898829907da81e.get("dest_proj").asString(""))
      );
   }

   public <T> Dynamic<T> serialize(DynamicOps<T> arg0_m7cfcb94a1a753511) {
      Builder<T, T> local2_1_m7cfcb94a1a753511 = ImmutableMap.builder();
      local2_1_m7cfcb94a1a753511.put(arg0_m7cfcb94a1a753511.createString("source_x"), arg0_m7cfcb94a1a753511.createInt(this.sourceX))
         .put(arg0_m7cfcb94a1a753511.createString("source_ground_y"), arg0_m7cfcb94a1a753511.createInt(this.sourceGroundY))
         .put(arg0_m7cfcb94a1a753511.createString("source_z"), arg0_m7cfcb94a1a753511.createInt(this.sourceZ))
         .put(arg0_m7cfcb94a1a753511.createString("delta_y"), arg0_m7cfcb94a1a753511.createInt(this.deltaY))
         .put(arg0_m7cfcb94a1a753511.createString("dest_proj"), arg0_m7cfcb94a1a753511.createString(this.destProjection.getName()));
      return new Dynamic<>(arg0_m7cfcb94a1a753511, arg0_m7cfcb94a1a753511.createMap(local2_1_m7cfcb94a1a753511.build()));
   }

   public JigsawJunction(
      int arg0_mca7ec1408bb681ce,
      int arg1_mca7ec1408bb681ce,
      int arg2_mca7ec1408bb681ce,
      int arg3_mca7ec1408bb681ce,
      StructureTemplatePool.Projection arg4_mca7ec1408bb681ce
   ) {
      this.sourceX = arg0_mca7ec1408bb681ce;
      this.sourceGroundY = arg1_mca7ec1408bb681ce;
      this.sourceZ = arg2_mca7ec1408bb681ce;
      this.deltaY = arg3_mca7ec1408bb681ce;
      this.destProjection = arg4_mca7ec1408bb681ce;
   }

   @Override
   public int hashCode() {
      int local1_1_me57dbace12e6f377 = this.sourceX;
      local1_1_me57dbace12e6f377 = 31 * local1_1_me57dbace12e6f377 + this.sourceGroundY;
      local1_1_me57dbace12e6f377 = 31 * local1_1_me57dbace12e6f377 + this.sourceZ;
      local1_1_me57dbace12e6f377 = 31 * local1_1_me57dbace12e6f377 + this.deltaY;
      return 31 * local1_1_me57dbace12e6f377 + this.destProjection.hashCode();
   }

   @Override
   public boolean equals(Object arg0_md54aff69886b690d) {
      if (this == arg0_md54aff69886b690d) {
         return true;
      }

      if (arg0_md54aff69886b690d != null && this.getClass() == arg0_md54aff69886b690d.getClass()) {
         JigsawJunction local2_2_md54aff69886b690d = (JigsawJunction)arg0_md54aff69886b690d;
         if (this.sourceX != local2_2_md54aff69886b690d.sourceX) {
            return false;
         } else if (this.sourceZ != local2_2_md54aff69886b690d.sourceZ) {
            return false;
         } else {
            return this.deltaY != local2_2_md54aff69886b690d.deltaY ? false : this.destProjection == local2_2_md54aff69886b690d.destProjection;
         }
      } else {
         return false;
      }
   }

   public StructureTemplatePool.Projection getDestProjection() {
      return this.destProjection;
   }

   public int getDeltaY() {
      return this.deltaY;
   }
}
