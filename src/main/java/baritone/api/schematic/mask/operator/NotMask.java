package baritone.api.schematic.mask.operator;

import baritone.api.schematic.mask.AbstractMask;
import baritone.api.schematic.mask.Mask;
import baritone.api.schematic.mask.StaticMask;
import net.minecraft.world.level.block.state.BlockState;

public final class NotMask extends AbstractMask {
   private final Mask source;

   @Override
   public boolean partOfMask(int arg0_m03eecf2b652034ef, int arg1_m03eecf2b652034ef, int arg2_m03eecf2b652034ef, BlockState arg3_m03eecf2b652034ef) {
      return !this.source.partOfMask(arg0_m03eecf2b652034ef, arg1_m03eecf2b652034ef, arg2_m03eecf2b652034ef, arg3_m03eecf2b652034ef);
   }

   public NotMask(Mask arg0_mf6a6892f5199a77a) {
      super(arg0_mf6a6892f5199a77a.widthX(), arg0_mf6a6892f5199a77a.heightY(), arg0_mf6a6892f5199a77a.lengthZ());
      this.source = arg0_mf6a6892f5199a77a;
   }

   public static final class Static extends AbstractMask implements StaticMask {
      private final StaticMask source;

      @Override
      public boolean partOfMask(int arg0_m2a40d414a65470b3, int arg1_m2a40d414a65470b3, int arg2_m2a40d414a65470b3) {
         return !this.source.partOfMask(arg0_m2a40d414a65470b3, arg1_m2a40d414a65470b3, arg2_m2a40d414a65470b3);
      }

      public Static(StaticMask arg0_m931f50d3d2776495) {
         super(arg0_m931f50d3d2776495.widthX(), arg0_m931f50d3d2776495.heightY(), arg0_m931f50d3d2776495.lengthZ());
         this.source = arg0_m931f50d3d2776495;
      }
   }
}
