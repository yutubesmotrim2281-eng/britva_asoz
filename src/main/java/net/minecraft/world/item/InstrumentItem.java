package net.minecraft.world.item;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class InstrumentItem extends Item {
   private final TagKey<Instrument> instruments;

   @Override
   public InteractionResult use(Level arg0_me567ff758f340c12, Player arg1_me567ff758f340c12, InteractionHand arg2_me567ff758f340c12) {
      ItemStack local4_1_me567ff758f340c12 = arg1_me567ff758f340c12.getItemInHand(arg2_me567ff758f340c12);
      Optional<? extends Holder<Instrument>> local5_2_me567ff758f340c12 = this.getInstrument(
         local4_1_me567ff758f340c12, arg1_me567ff758f340c12.registryAccess()
      );
      if (local5_2_me567ff758f340c12.isPresent()) {
         Instrument local6_3_me567ff758f340c12 = local5_2_me567ff758f340c12.get().value();
         arg1_me567ff758f340c12.startUsingItem(arg2_me567ff758f340c12);
         play(arg0_me567ff758f340c12, arg1_me567ff758f340c12, local6_3_me567ff758f340c12);
         arg1_me567ff758f340c12.getCooldowns().addCooldown(local4_1_me567ff758f340c12, Mth.floor(local6_3_me567ff758f340c12.useDuration() * 20.0F));
         arg1_me567ff758f340c12.awardStat(Stats.ITEM_USED.get(this));
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.FAIL;
      }
   }

   @Override
   public int getUseDuration(ItemStack arg0_m4b8d64cb0eae452b, LivingEntity arg1_m4b8d64cb0eae452b) {
      Optional<Holder<Instrument>> local3_1_m4b8d64cb0eae452b = this.getInstrument(arg0_m4b8d64cb0eae452b, arg1_m4b8d64cb0eae452b.registryAccess());
      return local3_1_m4b8d64cb0eae452b.<Integer>map(arg0_m86420279efa7096a -> Mth.floor(arg0_m86420279efa7096a.value().useDuration() * 20.0F)).orElse(0);
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack arg0_m892a758386567710) {
      return ItemUseAnimation.TOOT_HORN;
   }

   public static ItemStack create(Item arg0_m5c0f4b3bd701815a, Holder<Instrument> arg1_m5c0f4b3bd701815a) {
      ItemStack local2_1_m5c0f4b3bd701815a = new ItemStack(arg0_m5c0f4b3bd701815a);
      local2_1_m5c0f4b3bd701815a.set(DataComponents.INSTRUMENT, arg1_m5c0f4b3bd701815a);
      return local2_1_m5c0f4b3bd701815a;
   }

   private static void play(Level arg0_m65e77617b1310b39, Player arg1_m65e77617b1310b39, Instrument arg2_m65e77617b1310b39) {
      SoundEvent local3_1_m65e77617b1310b39 = arg2_m65e77617b1310b39.soundEvent().value();
      float local4_2_m65e77617b1310b39 = arg2_m65e77617b1310b39.range() / 16.0F;
      arg0_m65e77617b1310b39.playSound(
         arg1_m65e77617b1310b39, arg1_m65e77617b1310b39, local3_1_m65e77617b1310b39, SoundSource.RECORDS, local4_2_m65e77617b1310b39, 1.0F
      );
      arg0_m65e77617b1310b39.gameEvent(GameEvent.INSTRUMENT_PLAY, arg1_m65e77617b1310b39.position(), GameEvent.Context.of(arg1_m65e77617b1310b39));
   }

   public InstrumentItem(TagKey<Instrument> arg0_m6c73c9295f8e427f, Item.Properties arg1_m6c73c9295f8e427f) {
      super(arg1_m6c73c9295f8e427f);
      this.instruments = arg0_m6c73c9295f8e427f;
   }

   private Optional<Holder<Instrument>> getInstrument(ItemStack arg0_m19c42187205db8e4, HolderLookup.Provider arg1_m19c42187205db8e4) {
      Holder<Instrument> local3_1_m19c42187205db8e4 = arg0_m19c42187205db8e4.get(DataComponents.INSTRUMENT);
      if (local3_1_m19c42187205db8e4 != null) {
         return Optional.of(local3_1_m19c42187205db8e4);
      }

      Optional<HolderSet.Named<Instrument>> local4_3_m19c42187205db8e4 = arg1_m19c42187205db8e4.lookupOrThrow(Registries.INSTRUMENT).get(this.instruments);
      if (local4_3_m19c42187205db8e4.isPresent()) {
         Iterator<Holder<Instrument>> local5_4_m19c42187205db8e4 = local4_3_m19c42187205db8e4.get().iterator();
         if (local5_4_m19c42187205db8e4.hasNext()) {
            return Optional.of(local5_4_m19c42187205db8e4.next());
         }
      }

      return Optional.empty();
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_md73ded1367ade496, Item.TooltipContext arg1_md73ded1367ade496, List<Component> arg2_md73ded1367ade496, TooltipFlag arg3_md73ded1367ade496
   ) {
      super.appendHoverText(arg0_md73ded1367ade496, arg1_md73ded1367ade496, arg2_md73ded1367ade496, arg3_md73ded1367ade496);
      HolderLookup.Provider local5_1_md73ded1367ade496 = arg1_md73ded1367ade496.registries();
      if (local5_1_md73ded1367ade496 != null) {
         Optional<Holder<Instrument>> local6_2_md73ded1367ade496 = this.getInstrument(arg0_md73ded1367ade496, local5_1_md73ded1367ade496);
         if (local6_2_md73ded1367ade496.isPresent()) {
            MutableComponent local7_3_md73ded1367ade496 = local6_2_md73ded1367ade496.get().value().description().copy();
            ComponentUtils.mergeStyles(local7_3_md73ded1367ade496, Style.EMPTY.withColor(ChatFormatting.GRAY));
            arg2_md73ded1367ade496.add(local7_3_md73ded1367ade496);
         }
      }
   }
}
