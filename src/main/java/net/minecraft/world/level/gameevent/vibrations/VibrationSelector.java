package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import org.apache.commons.lang3.tuple.Pair;

public class VibrationSelector {
   public static final Codec<VibrationSelector> CODEC = RecordCodecBuilder.create(
      arg0_m04b3d0576e6db5f8 -> arg0_m04b3d0576e6db5f8.group(
            VibrationInfo.CODEC
               .lenientOptionalFieldOf("event")
               .forGetter(arg0_mce53e7d909a50a8a -> arg0_mce53e7d909a50a8a.currentVibrationData.map(Pair::getLeft)),
            Codec.LONG.fieldOf("tick").forGetter(arg0_mc6e1327ade71e1cb -> arg0_mc6e1327ade71e1cb.currentVibrationData.map(Pair::getRight).orElse(-1L))
         )
         .apply(arg0_m04b3d0576e6db5f8, VibrationSelector::new)
   );
   private Optional<Pair<VibrationInfo, Long>> currentVibrationData;

   public Optional<VibrationInfo> chosenCandidate(long arg0_ma413ccd421f098c7) {
      if (this.currentVibrationData.isEmpty()) {
         return Optional.empty();
      } else {
         return this.currentVibrationData.get().getRight() < arg0_ma413ccd421f098c7 ? Optional.of(this.currentVibrationData.get().getLeft()) : Optional.empty();
      }
   }

   public void startOver() {
      this.currentVibrationData = Optional.empty();
   }

   public VibrationSelector(Optional<VibrationInfo> arg0_me24e55c39b375b45, long arg1_me24e55c39b375b45) {
      this.currentVibrationData = arg0_me24e55c39b375b45.map(arg1_m6123717cc3878b2e -> Pair.of(arg1_m6123717cc3878b2e, arg1_me24e55c39b375b45));
   }

   public void addCandidate(VibrationInfo arg0_me01adaf3ab723bc2, long arg1_me01adaf3ab723bc2) {
      if (this.shouldReplaceVibration(arg0_me01adaf3ab723bc2, arg1_me01adaf3ab723bc2)) {
         this.currentVibrationData = Optional.of(Pair.of(arg0_me01adaf3ab723bc2, arg1_me01adaf3ab723bc2));
      }
   }

   public VibrationSelector() {
      this.currentVibrationData = Optional.empty();
   }

   private boolean shouldReplaceVibration(VibrationInfo arg0_mf9eb49f3865a2f90, long arg1_mf9eb49f3865a2f90) {
      if (this.currentVibrationData.isEmpty()) {
         return true;
      } else {
         Pair<VibrationInfo, Long> local4_2_mf9eb49f3865a2f90 = this.currentVibrationData.get();
         long local5_3_mf9eb49f3865a2f90 = local4_2_mf9eb49f3865a2f90.getRight();
         if (arg1_mf9eb49f3865a2f90 != local5_3_mf9eb49f3865a2f90) {
            return false;
         } else {
            VibrationInfo local7_5_mf9eb49f3865a2f90 = local4_2_mf9eb49f3865a2f90.getLeft();
            if (arg0_mf9eb49f3865a2f90.distance() < local7_5_mf9eb49f3865a2f90.distance()) {
               return true;
            } else {
               return arg0_mf9eb49f3865a2f90.distance() > local7_5_mf9eb49f3865a2f90.distance()
                  ? false
                  : VibrationSystem.getGameEventFrequency(arg0_mf9eb49f3865a2f90.gameEvent())
                     > VibrationSystem.getGameEventFrequency(local7_5_mf9eb49f3865a2f90.gameEvent());
            }
         }
      }
   }
}
