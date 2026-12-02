package net.minecraft.world.item;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;

public class MobBucketItem extends BucketItem {
   private static final MapCodec<TropicalFish.Variant> VARIANT_FIELD_CODEC = TropicalFish.Variant.CODEC.fieldOf("BucketVariantTag");
   private final EntityType<? extends Mob> type;
   private final SoundEvent emptySound;

   @Override
   public void checkExtraContent(
      @Nullable Player arg0_m8ad758b95cbd59f7, Level arg1_m8ad758b95cbd59f7, ItemStack arg2_m8ad758b95cbd59f7, BlockPos arg3_m8ad758b95cbd59f7
   ) {
      if (arg1_m8ad758b95cbd59f7 instanceof ServerLevel) {
         this.spawn((ServerLevel)arg1_m8ad758b95cbd59f7, arg2_m8ad758b95cbd59f7, arg3_m8ad758b95cbd59f7);
         arg1_m8ad758b95cbd59f7.gameEvent(arg0_m8ad758b95cbd59f7, GameEvent.ENTITY_PLACE, arg3_m8ad758b95cbd59f7);
      }
   }

   public MobBucketItem(
      EntityType<? extends Mob> arg0_m47a7c8554317f9aa, Fluid arg1_m47a7c8554317f9aa, SoundEvent arg2_m47a7c8554317f9aa, Item.Properties arg3_m47a7c8554317f9aa
   ) {
      super(arg1_m47a7c8554317f9aa, arg3_m47a7c8554317f9aa);
      this.type = arg0_m47a7c8554317f9aa;
      this.emptySound = arg2_m47a7c8554317f9aa;
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_m4099f766363ba4ba, Item.TooltipContext arg1_m4099f766363ba4ba, List<Component> arg2_m4099f766363ba4ba, TooltipFlag arg3_m4099f766363ba4ba
   ) {
      if (this.type == EntityType.TROPICAL_FISH) {
         CustomData local5_1_m4099f766363ba4ba = arg0_m4099f766363ba4ba.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
         if (local5_1_m4099f766363ba4ba.isEmpty()) {
            return;
         }

         Optional<TropicalFish.Variant> local6_3_m4099f766363ba4ba = local5_1_m4099f766363ba4ba.read(VARIANT_FIELD_CODEC).result();
         if (local6_3_m4099f766363ba4ba.isPresent()) {
            TropicalFish.Variant local7_4_m4099f766363ba4ba = local6_3_m4099f766363ba4ba.get();
            ChatFormatting[] local8_5_m4099f766363ba4ba = new ChatFormatting[]{ChatFormatting.ITALIC, ChatFormatting.GRAY};
            String local9_6_m4099f766363ba4ba = "color.minecraft." + local7_4_m4099f766363ba4ba.baseColor();
            String local10_7_m4099f766363ba4ba = "color.minecraft." + local7_4_m4099f766363ba4ba.patternColor();
            int local11_8_m4099f766363ba4ba = TropicalFish.COMMON_VARIANTS.indexOf(local7_4_m4099f766363ba4ba);
            if (local11_8_m4099f766363ba4ba != -1) {
               arg2_m4099f766363ba4ba.add(
                  Component.translatable(TropicalFish.getPredefinedName(local11_8_m4099f766363ba4ba)).withStyle(local8_5_m4099f766363ba4ba)
               );
               return;
            }

            arg2_m4099f766363ba4ba.add(local7_4_m4099f766363ba4ba.pattern().displayName().plainCopy().withStyle(local8_5_m4099f766363ba4ba));
            MutableComponent local12_10_m4099f766363ba4ba = Component.translatable(local9_6_m4099f766363ba4ba);
            if (!local9_6_m4099f766363ba4ba.equals(local10_7_m4099f766363ba4ba)) {
               local12_10_m4099f766363ba4ba.append(", ").append(Component.translatable(local10_7_m4099f766363ba4ba));
            }

            local12_10_m4099f766363ba4ba.withStyle(local8_5_m4099f766363ba4ba);
            arg2_m4099f766363ba4ba.add(local12_10_m4099f766363ba4ba);
         }
      }
   }

   @Override
   protected void playEmptySound(@Nullable Player arg0_m42dd113d9bacee63, LevelAccessor arg1_m42dd113d9bacee63, BlockPos arg2_m42dd113d9bacee63) {
      arg1_m42dd113d9bacee63.playSound(arg0_m42dd113d9bacee63, arg2_m42dd113d9bacee63, this.emptySound, SoundSource.NEUTRAL, 1.0F, 1.0F);
   }

   private void spawn(ServerLevel arg0_m8336d38853ea5feb, ItemStack arg1_m8336d38853ea5feb, BlockPos arg2_m8336d38853ea5feb) {
      Mob local4_1_m8336d38853ea5feb = this.type
         .create(
            arg0_m8336d38853ea5feb,
            EntityType.createDefaultStackConfig(arg0_m8336d38853ea5feb, arg1_m8336d38853ea5feb, null),
            arg2_m8336d38853ea5feb,
            EntitySpawnReason.BUCKET,
            true,
            false
         );
      if (local4_1_m8336d38853ea5feb instanceof Bucketable local5_2_m8336d38853ea5feb) {
         CustomData local6_3_m8336d38853ea5feb = arg1_m8336d38853ea5feb.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
         local5_2_m8336d38853ea5feb.loadFromBucketTag(local6_3_m8336d38853ea5feb.copyTag());
         local5_2_m8336d38853ea5feb.setFromBucket(true);
      }

      if (local4_1_m8336d38853ea5feb != null) {
         arg0_m8336d38853ea5feb.addFreshEntityWithPassengers(local4_1_m8336d38853ea5feb);
         local4_1_m8336d38853ea5feb.playAmbientSound();
      }
   }
}
