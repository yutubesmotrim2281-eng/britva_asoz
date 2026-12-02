package net.minecraft.world.item.enchantment.effects;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public record RunFunction(ResourceLocation function) implements EnchantmentEntityEffect {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<RunFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m9c285254d09c1217 -> arg0_m9c285254d09c1217.group(ResourceLocation.CODEC.fieldOf("function").forGetter(RunFunction::function))
         .apply(arg0_m9c285254d09c1217, RunFunction::new)
   );

   @Override
   public MapCodec<RunFunction> codec() {
      return CODEC;
   }

   @Override
   public void apply(
      ServerLevel arg0_mec2f09b6e015c4cf,
      int arg1_mec2f09b6e015c4cf,
      EnchantedItemInUse arg2_mec2f09b6e015c4cf,
      Entity arg3_mec2f09b6e015c4cf,
      Vec3 arg4_mec2f09b6e015c4cf
   ) {
      MinecraftServer local6_1_mec2f09b6e015c4cf = arg0_mec2f09b6e015c4cf.getServer();
      ServerFunctionManager local7_2_mec2f09b6e015c4cf = local6_1_mec2f09b6e015c4cf.getFunctions();
      Optional<CommandFunction<CommandSourceStack>> local8_3_mec2f09b6e015c4cf = local7_2_mec2f09b6e015c4cf.get(this.function);
      if (local8_3_mec2f09b6e015c4cf.isPresent()) {
         CommandSourceStack local9_4_mec2f09b6e015c4cf = local6_1_mec2f09b6e015c4cf.createCommandSourceStack()
            .withPermission(2)
            .withSuppressedOutput()
            .withEntity(arg3_mec2f09b6e015c4cf)
            .withLevel(arg0_mec2f09b6e015c4cf)
            .withPosition(arg4_mec2f09b6e015c4cf)
            .withRotation(arg3_mec2f09b6e015c4cf.getRotationVector());
         local7_2_mec2f09b6e015c4cf.execute(local8_3_mec2f09b6e015c4cf.get(), local9_4_mec2f09b6e015c4cf);
      } else {
         LOGGER.error("Enchantment run_function effect failed for non-existent function {}", this.function);
      }
   }
}
