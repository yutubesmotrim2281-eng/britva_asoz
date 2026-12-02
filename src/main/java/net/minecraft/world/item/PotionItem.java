package net.minecraft.world.item;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class PotionItem extends Item {
   @Override
   public ItemStack getDefaultInstance() {
      ItemStack local1_1_mf4c7ce0e602268fa = super.getDefaultInstance();
      local1_1_mf4c7ce0e602268fa.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER));
      return local1_1_mf4c7ce0e602268fa;
   }

   public PotionItem(Item.Properties arg0_m3c2b579b012d4e6a) {
      super(arg0_m3c2b579b012d4e6a);
   }

   @Override
   public Component getName(ItemStack arg0_m91e74f41eb46acbf) {
      PotionContents local2_1_m91e74f41eb46acbf = arg0_m91e74f41eb46acbf.get(DataComponents.POTION_CONTENTS);
      return local2_1_m91e74f41eb46acbf != null ? local2_1_m91e74f41eb46acbf.getName(this.descriptionId + ".effect.") : super.getName(arg0_m91e74f41eb46acbf);
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_m7d9658c56c013ac3, Item.TooltipContext arg1_m7d9658c56c013ac3, List<Component> arg2_m7d9658c56c013ac3, TooltipFlag arg3_m7d9658c56c013ac3
   ) {
      PotionContents local5_1_m7d9658c56c013ac3 = arg0_m7d9658c56c013ac3.get(DataComponents.POTION_CONTENTS);
      if (local5_1_m7d9658c56c013ac3 != null) {
         local5_1_m7d9658c56c013ac3.addPotionTooltip(arg2_m7d9658c56c013ac3::add, 1.0F, arg1_m7d9658c56c013ac3.tickRate());
      }
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_me9aad64dfe152bcb) {
      Level local2_1_me9aad64dfe152bcb = arg0_me9aad64dfe152bcb.getLevel();
      BlockPos local3_2_me9aad64dfe152bcb = arg0_me9aad64dfe152bcb.getClickedPos();
      Player local4_3_me9aad64dfe152bcb = arg0_me9aad64dfe152bcb.getPlayer();
      ItemStack local5_4_me9aad64dfe152bcb = arg0_me9aad64dfe152bcb.getItemInHand();
      PotionContents local6_5_me9aad64dfe152bcb = local5_4_me9aad64dfe152bcb.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      BlockState local7_6_me9aad64dfe152bcb = local2_1_me9aad64dfe152bcb.getBlockState(local3_2_me9aad64dfe152bcb);
      if (arg0_me9aad64dfe152bcb.getClickedFace() != Direction.DOWN
         && local7_6_me9aad64dfe152bcb.is(BlockTags.CONVERTABLE_TO_MUD)
         && local6_5_me9aad64dfe152bcb.is(Potions.WATER)) {
         local2_1_me9aad64dfe152bcb.playSound((Player)null, local3_2_me9aad64dfe152bcb, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 1.0F, 1.0F);
         local4_3_me9aad64dfe152bcb.setItemInHand(
            arg0_me9aad64dfe152bcb.getHand(),
            ItemUtils.createFilledResult(local5_4_me9aad64dfe152bcb, local4_3_me9aad64dfe152bcb, new ItemStack(Items.GLASS_BOTTLE))
         );
         local4_3_me9aad64dfe152bcb.awardStat(Stats.ITEM_USED.get(local5_4_me9aad64dfe152bcb.getItem()));
         if (!local2_1_me9aad64dfe152bcb.isClientSide) {
            ServerLevel local8_7_me9aad64dfe152bcb = (ServerLevel)local2_1_me9aad64dfe152bcb;

            for (int local9_8_me9aad64dfe152bcb = 0; local9_8_me9aad64dfe152bcb < 5; local9_8_me9aad64dfe152bcb++) {
               local8_7_me9aad64dfe152bcb.sendParticles(
                  ParticleTypes.SPLASH,
                  local3_2_me9aad64dfe152bcb.getX() + local2_1_me9aad64dfe152bcb.random.nextDouble(),
                  local3_2_me9aad64dfe152bcb.getY() + 1,
                  local3_2_me9aad64dfe152bcb.getZ() + local2_1_me9aad64dfe152bcb.random.nextDouble(),
                  1,
                  0.0,
                  0.0,
                  0.0,
                  1.0
               );
            }
         }

         local2_1_me9aad64dfe152bcb.playSound((Player)null, local3_2_me9aad64dfe152bcb, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
         local2_1_me9aad64dfe152bcb.gameEvent(null, GameEvent.FLUID_PLACE, local3_2_me9aad64dfe152bcb);
         local2_1_me9aad64dfe152bcb.setBlockAndUpdate(local3_2_me9aad64dfe152bcb, Blocks.MUD.defaultBlockState());
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }
}
