package net.minecraft.world.item;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public interface Instruments {
   int GOAT_HORN_RANGE_BLOCKS = 256;
   float GOAT_HORN_DURATION = 7.0F;
   ResourceKey<Instrument> PONDER_GOAT_HORN = create("ponder_goat_horn");
   ResourceKey<Instrument> SING_GOAT_HORN = create("sing_goat_horn");
   ResourceKey<Instrument> SEEK_GOAT_HORN = create("seek_goat_horn");
   ResourceKey<Instrument> FEEL_GOAT_HORN = create("feel_goat_horn");
   ResourceKey<Instrument> ADMIRE_GOAT_HORN = create("admire_goat_horn");
   ResourceKey<Instrument> CALL_GOAT_HORN = create("call_goat_horn");
   ResourceKey<Instrument> YEARN_GOAT_HORN = create("yearn_goat_horn");
   ResourceKey<Instrument> DREAM_GOAT_HORN = create("dream_goat_horn");

   static void bootstrap(BootstrapContext<Instrument> arg0_m0ffd85969b0b4cde) {
      register(arg0_m0ffd85969b0b4cde, PONDER_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0), 7.0F, 256.0F);
      register(arg0_m0ffd85969b0b4cde, SING_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(1), 7.0F, 256.0F);
      register(arg0_m0ffd85969b0b4cde, SEEK_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2), 7.0F, 256.0F);
      register(arg0_m0ffd85969b0b4cde, FEEL_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(3), 7.0F, 256.0F);
      register(arg0_m0ffd85969b0b4cde, ADMIRE_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(4), 7.0F, 256.0F);
      register(arg0_m0ffd85969b0b4cde, CALL_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(5), 7.0F, 256.0F);
      register(arg0_m0ffd85969b0b4cde, YEARN_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(6), 7.0F, 256.0F);
      register(arg0_m0ffd85969b0b4cde, DREAM_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(7), 7.0F, 256.0F);
   }

   private static ResourceKey<Instrument> create(String arg0_m592179d77f3c266e) {
      return ResourceKey.create(Registries.INSTRUMENT, ResourceLocation.withDefaultNamespace(arg0_m592179d77f3c266e));
   }

   static void register(
      BootstrapContext<Instrument> arg0_m2a67870e26eb63c9,
      ResourceKey<Instrument> arg1_m2a67870e26eb63c9,
      Holder<SoundEvent> arg2_m2a67870e26eb63c9,
      float arg3_m2a67870e26eb63c9,
      float arg4_m2a67870e26eb63c9
   ) {
      MutableComponent local5_1_m2a67870e26eb63c9 = Component.translatable(Util.makeDescriptionId("instrument", arg1_m2a67870e26eb63c9.location()));
      arg0_m2a67870e26eb63c9.register(
         arg1_m2a67870e26eb63c9, new Instrument(arg2_m2a67870e26eb63c9, arg3_m2a67870e26eb63c9, arg4_m2a67870e26eb63c9, local5_1_m2a67870e26eb63c9)
      );
   }
}
