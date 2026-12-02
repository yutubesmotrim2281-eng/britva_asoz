package net.minecraft.client.model.geom.builders;

import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public final class CubeDefinition {
   @Nullable
   private final String comment;
   private final Vector3f origin;
   private final Vector3f dimensions;
   private final CubeDeformation grow;
   private final boolean mirror;
   private final UVPair texCoord;
   private final UVPair texScale;
   private final Set<Direction> visibleFaces;

   protected CubeDefinition(
      @Nullable String arg0_m7bcaf2eb072554ac,
      float arg1_m7bcaf2eb072554ac,
      float arg2_m7bcaf2eb072554ac,
      float arg3_m7bcaf2eb072554ac,
      float arg4_m7bcaf2eb072554ac,
      float arg5_m7bcaf2eb072554ac,
      float arg6_m7bcaf2eb072554ac,
      float arg7_m7bcaf2eb072554ac,
      float arg8_m7bcaf2eb072554ac,
      CubeDeformation arg9_m7bcaf2eb072554ac,
      boolean arg10_m7bcaf2eb072554ac,
      float arg11_m7bcaf2eb072554ac,
      float arg12_m7bcaf2eb072554ac,
      Set<Direction> arg13_m7bcaf2eb072554ac
   ) {
      this.comment = arg0_m7bcaf2eb072554ac;
      this.texCoord = new UVPair(arg1_m7bcaf2eb072554ac, arg2_m7bcaf2eb072554ac);
      this.origin = new Vector3f(arg3_m7bcaf2eb072554ac, arg4_m7bcaf2eb072554ac, arg5_m7bcaf2eb072554ac);
      this.dimensions = new Vector3f(arg6_m7bcaf2eb072554ac, arg7_m7bcaf2eb072554ac, arg8_m7bcaf2eb072554ac);
      this.grow = arg9_m7bcaf2eb072554ac;
      this.mirror = arg10_m7bcaf2eb072554ac;
      this.texScale = new UVPair(arg11_m7bcaf2eb072554ac, arg12_m7bcaf2eb072554ac);
      this.visibleFaces = arg13_m7bcaf2eb072554ac;
   }

   public ModelPart.Cube bake(int arg0_meeb3fd36cc9657a4, int arg1_meeb3fd36cc9657a4) {
      return new ModelPart.Cube(
         (int)this.texCoord.u(),
         (int)this.texCoord.v(),
         this.origin.x(),
         this.origin.y(),
         this.origin.z(),
         this.dimensions.x(),
         this.dimensions.y(),
         this.dimensions.z(),
         this.grow.growX,
         this.grow.growY,
         this.grow.growZ,
         this.mirror,
         arg0_meeb3fd36cc9657a4 * this.texScale.u(),
         arg1_meeb3fd36cc9657a4 * this.texScale.v(),
         this.visibleFaces
      );
   }
}
