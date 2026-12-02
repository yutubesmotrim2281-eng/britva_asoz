package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.stream.Stream;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class AttributeCommand {
   private static final DynamicCommandExceptionType ERROR_NOT_LIVING_ENTITY = new DynamicCommandExceptionType(
      arg0_md2883e20105fa0a1 -> Component.translatableEscape("commands.attribute.failed.entity", arg0_md2883e20105fa0a1)
   );
   private static final Dynamic2CommandExceptionType ERROR_NO_SUCH_ATTRIBUTE = new Dynamic2CommandExceptionType(
      (arg0_m8cd1e9c7550397bb, arg1_m8cd1e9c7550397bb) -> Component.translatableEscape(
         "commands.attribute.failed.no_attribute", arg0_m8cd1e9c7550397bb, arg1_m8cd1e9c7550397bb
      )
   );
   private static final Dynamic3CommandExceptionType ERROR_NO_SUCH_MODIFIER = new Dynamic3CommandExceptionType(
      (arg0_m0718ba4f734973e6, arg1_m0718ba4f734973e6, arg2_m0718ba4f734973e6) -> Component.translatableEscape(
         "commands.attribute.failed.no_modifier", arg1_m0718ba4f734973e6, arg0_m0718ba4f734973e6, arg2_m0718ba4f734973e6
      )
   );
   private static final Dynamic3CommandExceptionType ERROR_MODIFIER_ALREADY_PRESENT = new Dynamic3CommandExceptionType(
      (arg0_m70e705ebbf28a967, arg1_m70e705ebbf28a967, arg2_m70e705ebbf28a967) -> Component.translatableEscape(
         "commands.attribute.failed.modifier_already_present", arg2_m70e705ebbf28a967, arg1_m70e705ebbf28a967, arg0_m70e705ebbf28a967
      )
   );

   private static Component getAttributeDescription(Holder<Attribute> arg0_mb45a8dbe7afe5187) {
      return Component.translatable(arg0_mb45a8dbe7afe5187.value().getDescriptionId());
   }

   private static int getAttributeBase(
      CommandSourceStack arg0_mf14d668897fc8dbb, Entity arg1_mf14d668897fc8dbb, Holder<Attribute> arg2_mf14d668897fc8dbb, double arg3_mf14d668897fc8dbb
   ) throws CommandSyntaxException {
      LivingEntity local5_1_mf14d668897fc8dbb = getEntityWithAttribute(arg1_mf14d668897fc8dbb, arg2_mf14d668897fc8dbb);
      double local6_2_mf14d668897fc8dbb = local5_1_mf14d668897fc8dbb.getAttributeBaseValue(arg2_mf14d668897fc8dbb);
      arg0_mf14d668897fc8dbb.sendSuccess(
         () -> Component.translatable(
            "commands.attribute.base_value.get.success",
            getAttributeDescription(arg2_mf14d668897fc8dbb),
            arg1_mf14d668897fc8dbb.getName(),
            local6_2_mf14d668897fc8dbb
         ),
         false
      );
      return (int)(local6_2_mf14d668897fc8dbb * arg3_mf14d668897fc8dbb);
   }

   private static int getAttributeModifier(
      CommandSourceStack arg0_mcbf4bdc193f41b9d,
      Entity arg1_mcbf4bdc193f41b9d,
      Holder<Attribute> arg2_mcbf4bdc193f41b9d,
      ResourceLocation arg3_mcbf4bdc193f41b9d,
      double arg4_mcbf4bdc193f41b9d
   ) throws CommandSyntaxException {
      LivingEntity local6_1_mcbf4bdc193f41b9d = getEntityWithAttribute(arg1_mcbf4bdc193f41b9d, arg2_mcbf4bdc193f41b9d);
      AttributeMap local7_2_mcbf4bdc193f41b9d = local6_1_mcbf4bdc193f41b9d.getAttributes();
      if (!local7_2_mcbf4bdc193f41b9d.hasModifier(arg2_mcbf4bdc193f41b9d, arg3_mcbf4bdc193f41b9d)) {
         throw ERROR_NO_SUCH_MODIFIER.create(arg1_mcbf4bdc193f41b9d.getName(), getAttributeDescription(arg2_mcbf4bdc193f41b9d), arg3_mcbf4bdc193f41b9d);
      }

      double local8_4_mcbf4bdc193f41b9d = local7_2_mcbf4bdc193f41b9d.getModifierValue(arg2_mcbf4bdc193f41b9d, arg3_mcbf4bdc193f41b9d);
      arg0_mcbf4bdc193f41b9d.sendSuccess(
         () -> Component.translatable(
            "commands.attribute.modifier.value.get.success",
            Component.translationArg(arg3_mcbf4bdc193f41b9d),
            getAttributeDescription(arg2_mcbf4bdc193f41b9d),
            arg1_mcbf4bdc193f41b9d.getName(),
            local8_4_mcbf4bdc193f41b9d
         ),
         false
      );
      return (int)(local8_4_mcbf4bdc193f41b9d * arg4_mcbf4bdc193f41b9d);
   }

   private static Stream<ResourceLocation> getAttributeModifiers(Entity arg0_md24976879959777f, Holder<Attribute> arg1_md24976879959777f) throws CommandSyntaxException {
      AttributeInstance local2_1_md24976879959777f = getAttributeInstance(arg0_md24976879959777f, arg1_md24976879959777f);
      return local2_1_md24976879959777f.getModifiers().stream().map(AttributeModifier::id);
   }

   private static LivingEntity getLivingEntity(Entity arg0_m521d6c121c183b2e) throws CommandSyntaxException {
      if (!(arg0_m521d6c121c183b2e instanceof LivingEntity)) {
         throw ERROR_NOT_LIVING_ENTITY.create(arg0_m521d6c121c183b2e.getName());
      } else {
         return (LivingEntity)arg0_m521d6c121c183b2e;
      }
   }

   private static int getAttributeValue(
      CommandSourceStack arg0_mbfbfeb33da03fb10, Entity arg1_mbfbfeb33da03fb10, Holder<Attribute> arg2_mbfbfeb33da03fb10, double arg3_mbfbfeb33da03fb10
   ) throws CommandSyntaxException {
      LivingEntity local5_1_mbfbfeb33da03fb10 = getEntityWithAttribute(arg1_mbfbfeb33da03fb10, arg2_mbfbfeb33da03fb10);
      double local6_2_mbfbfeb33da03fb10 = local5_1_mbfbfeb33da03fb10.getAttributeValue(arg2_mbfbfeb33da03fb10);
      arg0_mbfbfeb33da03fb10.sendSuccess(
         () -> Component.translatable(
            "commands.attribute.value.get.success",
            getAttributeDescription(arg2_mbfbfeb33da03fb10),
            arg1_mbfbfeb33da03fb10.getName(),
            local6_2_mbfbfeb33da03fb10
         ),
         false
      );
      return (int)(local6_2_mbfbfeb33da03fb10 * arg3_mbfbfeb33da03fb10);
   }

   private static int removeModifier(
      CommandSourceStack arg0_m87375af7d5e9eff5,
      Entity arg1_m87375af7d5e9eff5,
      Holder<Attribute> arg2_m87375af7d5e9eff5,
      ResourceLocation arg3_m87375af7d5e9eff5
   ) throws CommandSyntaxException {
      AttributeInstance local4_1_m87375af7d5e9eff5 = getAttributeInstance(arg1_m87375af7d5e9eff5, arg2_m87375af7d5e9eff5);
      if (local4_1_m87375af7d5e9eff5.removeModifier(arg3_m87375af7d5e9eff5)) {
         arg0_m87375af7d5e9eff5.sendSuccess(
            () -> Component.translatable(
               "commands.attribute.modifier.remove.success",
               Component.translationArg(arg3_m87375af7d5e9eff5),
               getAttributeDescription(arg2_m87375af7d5e9eff5),
               arg1_m87375af7d5e9eff5.getName()
            ),
            false
         );
         return 1;
      } else {
         throw ERROR_NO_SUCH_MODIFIER.create(arg1_m87375af7d5e9eff5.getName(), getAttributeDescription(arg2_m87375af7d5e9eff5), arg3_m87375af7d5e9eff5);
      }
   }

   private static int resetAttributeBase(CommandSourceStack arg0_m15d94316e8e30476, Entity arg1_m15d94316e8e30476, Holder<Attribute> arg2_m15d94316e8e30476) throws CommandSyntaxException {
      LivingEntity local3_1_m15d94316e8e30476 = getLivingEntity(arg1_m15d94316e8e30476);
      if (!local3_1_m15d94316e8e30476.getAttributes().resetBaseValue(arg2_m15d94316e8e30476)) {
         throw ERROR_NO_SUCH_ATTRIBUTE.create(arg1_m15d94316e8e30476.getName(), getAttributeDescription(arg2_m15d94316e8e30476));
      }

      double local4_3_m15d94316e8e30476 = local3_1_m15d94316e8e30476.getAttributeBaseValue(arg2_m15d94316e8e30476);
      arg0_m15d94316e8e30476.sendSuccess(
         () -> Component.translatable(
            "commands.attribute.base_value.reset.success",
            getAttributeDescription(arg2_m15d94316e8e30476),
            arg1_m15d94316e8e30476.getName(),
            local4_3_m15d94316e8e30476
         ),
         false
      );
      return 1;
   }

   private static AttributeInstance getAttributeInstance(Entity arg0_med9d49c7305fa4a8, Holder<Attribute> arg1_med9d49c7305fa4a8) throws CommandSyntaxException {
      AttributeInstance local2_1_med9d49c7305fa4a8 = getLivingEntity(arg0_med9d49c7305fa4a8).getAttributes().getInstance(arg1_med9d49c7305fa4a8);
      if (local2_1_med9d49c7305fa4a8 == null) {
         throw ERROR_NO_SUCH_ATTRIBUTE.create(arg0_med9d49c7305fa4a8.getName(), getAttributeDescription(arg1_med9d49c7305fa4a8));
      } else {
         return local2_1_med9d49c7305fa4a8;
      }
   }

   private static LivingEntity getEntityWithAttribute(Entity arg0_mb9d2dfe1f8f5b544, Holder<Attribute> arg1_mb9d2dfe1f8f5b544) throws CommandSyntaxException {
      LivingEntity local2_1_mb9d2dfe1f8f5b544 = getLivingEntity(arg0_mb9d2dfe1f8f5b544);
      if (!local2_1_mb9d2dfe1f8f5b544.getAttributes().hasAttribute(arg1_mb9d2dfe1f8f5b544)) {
         throw ERROR_NO_SUCH_ATTRIBUTE.create(arg0_mb9d2dfe1f8f5b544.getName(), getAttributeDescription(arg1_mb9d2dfe1f8f5b544));
      } else {
         return local2_1_mb9d2dfe1f8f5b544;
      }
   }

   private static int setAttributeBase(
      CommandSourceStack arg0_m13426e11380438b8, Entity arg1_m13426e11380438b8, Holder<Attribute> arg2_m13426e11380438b8, double arg3_m13426e11380438b8
   ) throws CommandSyntaxException {
      getAttributeInstance(arg1_m13426e11380438b8, arg2_m13426e11380438b8).setBaseValue(arg3_m13426e11380438b8);
      arg0_m13426e11380438b8.sendSuccess(
         () -> Component.translatable(
            "commands.attribute.base_value.set.success",
            getAttributeDescription(arg2_m13426e11380438b8),
            arg1_m13426e11380438b8.getName(),
            arg3_m13426e11380438b8
         ),
         false
      );
      return 1;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m1cf47c1461b1bf8f, CommandBuildContext arg1_m1cf47c1461b1bf8f) {
      arg0_m1cf47c1461b1bf8f.register(
         Commands.literal("attribute")
            .requires(arg0_mbd5f48d5175f8a0f -> arg0_mbd5f48d5175f8a0f.hasPermission(2))
            .then(
               Commands.argument("target", EntityArgument.entity())
                  .then(
                     Commands.argument("attribute", ResourceArgument.resource(arg1_m1cf47c1461b1bf8f, Registries.ATTRIBUTE))
                        .then(
                           Commands.literal("get")
                              .executes(
                                 arg0_mb4aa36cf89a46d03 -> getAttributeValue(
                                    arg0_mb4aa36cf89a46d03.getSource(),
                                    EntityArgument.getEntity(arg0_mb4aa36cf89a46d03, "target"),
                                    ResourceArgument.getAttribute(arg0_mb4aa36cf89a46d03, "attribute"),
                                    1.0
                                 )
                              )
                              .then(
                                 Commands.argument("scale", DoubleArgumentType.doubleArg())
                                    .executes(
                                       arg0_mda7baa519a72248f -> getAttributeValue(
                                          arg0_mda7baa519a72248f.getSource(),
                                          EntityArgument.getEntity(arg0_mda7baa519a72248f, "target"),
                                          ResourceArgument.getAttribute(arg0_mda7baa519a72248f, "attribute"),
                                          DoubleArgumentType.getDouble(arg0_mda7baa519a72248f, "scale")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("base")
                              .then(
                                 Commands.literal("set")
                                    .then(
                                       Commands.argument("value", DoubleArgumentType.doubleArg())
                                          .executes(
                                             arg0_m80d83f9d8d5b3205 -> setAttributeBase(
                                                arg0_m80d83f9d8d5b3205.getSource(),
                                                EntityArgument.getEntity(arg0_m80d83f9d8d5b3205, "target"),
                                                ResourceArgument.getAttribute(arg0_m80d83f9d8d5b3205, "attribute"),
                                                DoubleArgumentType.getDouble(arg0_m80d83f9d8d5b3205, "value")
                                             )
                                          )
                                    )
                              )
                              .then(
                                 Commands.literal("get")
                                    .executes(
                                       arg0_m866858d2e239cd16 -> getAttributeBase(
                                          arg0_m866858d2e239cd16.getSource(),
                                          EntityArgument.getEntity(arg0_m866858d2e239cd16, "target"),
                                          ResourceArgument.getAttribute(arg0_m866858d2e239cd16, "attribute"),
                                          1.0
                                       )
                                    )
                                    .then(
                                       Commands.argument("scale", DoubleArgumentType.doubleArg())
                                          .executes(
                                             arg0_mb21e32084ac012e5 -> getAttributeBase(
                                                arg0_mb21e32084ac012e5.getSource(),
                                                EntityArgument.getEntity(arg0_mb21e32084ac012e5, "target"),
                                                ResourceArgument.getAttribute(arg0_mb21e32084ac012e5, "attribute"),
                                                DoubleArgumentType.getDouble(arg0_mb21e32084ac012e5, "scale")
                                             )
                                          )
                                    )
                              )
                              .then(
                                 Commands.literal("reset")
                                    .executes(
                                       arg0_ma06e918b4874d073 -> resetAttributeBase(
                                          arg0_ma06e918b4874d073.getSource(),
                                          EntityArgument.getEntity(arg0_ma06e918b4874d073, "target"),
                                          ResourceArgument.getAttribute(arg0_ma06e918b4874d073, "attribute")
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("modifier")
                              .then(
                                 Commands.literal("add")
                                    .then(
                                       Commands.argument("id", ResourceLocationArgument.id())
                                          .then(
                                             Commands.argument("value", DoubleArgumentType.doubleArg())
                                                .then(
                                                   Commands.literal("add_value")
                                                      .executes(
                                                         arg0_m20a0e27f20cf010b -> addModifier(
                                                            arg0_m20a0e27f20cf010b.getSource(),
                                                            EntityArgument.getEntity(arg0_m20a0e27f20cf010b, "target"),
                                                            ResourceArgument.getAttribute(arg0_m20a0e27f20cf010b, "attribute"),
                                                            ResourceLocationArgument.getId(arg0_m20a0e27f20cf010b, "id"),
                                                            DoubleArgumentType.getDouble(arg0_m20a0e27f20cf010b, "value"),
                                                            AttributeModifier.Operation.ADD_VALUE
                                                         )
                                                      )
                                                )
                                                .then(
                                                   Commands.literal("add_multiplied_base")
                                                      .executes(
                                                         arg0_m0ba97c5005981a9f -> addModifier(
                                                            arg0_m0ba97c5005981a9f.getSource(),
                                                            EntityArgument.getEntity(arg0_m0ba97c5005981a9f, "target"),
                                                            ResourceArgument.getAttribute(arg0_m0ba97c5005981a9f, "attribute"),
                                                            ResourceLocationArgument.getId(arg0_m0ba97c5005981a9f, "id"),
                                                            DoubleArgumentType.getDouble(arg0_m0ba97c5005981a9f, "value"),
                                                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                                                         )
                                                      )
                                                )
                                                .then(
                                                   Commands.literal("add_multiplied_total")
                                                      .executes(
                                                         arg0_m08b80fc995513980 -> addModifier(
                                                            arg0_m08b80fc995513980.getSource(),
                                                            EntityArgument.getEntity(arg0_m08b80fc995513980, "target"),
                                                            ResourceArgument.getAttribute(arg0_m08b80fc995513980, "attribute"),
                                                            ResourceLocationArgument.getId(arg0_m08b80fc995513980, "id"),
                                                            DoubleArgumentType.getDouble(arg0_m08b80fc995513980, "value"),
                                                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                                                         )
                                                      )
                                                )
                                          )
                                    )
                              )
                              .then(
                                 Commands.literal("remove")
                                    .then(
                                       Commands.argument("id", ResourceLocationArgument.id())
                                          .suggests(
                                             (arg0_m5ac0f929ca191758, arg1_m5ac0f929ca191758) -> SharedSuggestionProvider.suggestResource(
                                                getAttributeModifiers(
                                                   EntityArgument.getEntity(arg0_m5ac0f929ca191758, "target"),
                                                   ResourceArgument.getAttribute(arg0_m5ac0f929ca191758, "attribute")
                                                ),
                                                arg1_m5ac0f929ca191758
                                             )
                                          )
                                          .executes(
                                             arg0_m4b9a6a04d26ad410 -> removeModifier(
                                                arg0_m4b9a6a04d26ad410.getSource(),
                                                EntityArgument.getEntity(arg0_m4b9a6a04d26ad410, "target"),
                                                ResourceArgument.getAttribute(arg0_m4b9a6a04d26ad410, "attribute"),
                                                ResourceLocationArgument.getId(arg0_m4b9a6a04d26ad410, "id")
                                             )
                                          )
                                    )
                              )
                              .then(
                                 Commands.literal("value")
                                    .then(
                                       Commands.literal("get")
                                          .then(
                                             Commands.argument("id", ResourceLocationArgument.id())
                                                .suggests(
                                                   (arg0_mec89031c3c756b91, arg1_mec89031c3c756b91) -> SharedSuggestionProvider.suggestResource(
                                                      getAttributeModifiers(
                                                         EntityArgument.getEntity(arg0_mec89031c3c756b91, "target"),
                                                         ResourceArgument.getAttribute(arg0_mec89031c3c756b91, "attribute")
                                                      ),
                                                      arg1_mec89031c3c756b91
                                                   )
                                                )
                                                .executes(
                                                   arg0_mcaf2d507bdf3d174 -> getAttributeModifier(
                                                      arg0_mcaf2d507bdf3d174.getSource(),
                                                      EntityArgument.getEntity(arg0_mcaf2d507bdf3d174, "target"),
                                                      ResourceArgument.getAttribute(arg0_mcaf2d507bdf3d174, "attribute"),
                                                      ResourceLocationArgument.getId(arg0_mcaf2d507bdf3d174, "id"),
                                                      1.0
                                                   )
                                                )
                                                .then(
                                                   Commands.argument("scale", DoubleArgumentType.doubleArg())
                                                      .executes(
                                                         arg0_m5a292c7b7a38a7d5 -> getAttributeModifier(
                                                            arg0_m5a292c7b7a38a7d5.getSource(),
                                                            EntityArgument.getEntity(arg0_m5a292c7b7a38a7d5, "target"),
                                                            ResourceArgument.getAttribute(arg0_m5a292c7b7a38a7d5, "attribute"),
                                                            ResourceLocationArgument.getId(arg0_m5a292c7b7a38a7d5, "id"),
                                                            DoubleArgumentType.getDouble(arg0_m5a292c7b7a38a7d5, "scale")
                                                         )
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            )
      );
   }

   private static int addModifier(
      CommandSourceStack arg0_m7a8a3d3bb27ba1e0,
      Entity arg1_m7a8a3d3bb27ba1e0,
      Holder<Attribute> arg2_m7a8a3d3bb27ba1e0,
      ResourceLocation arg3_m7a8a3d3bb27ba1e0,
      double arg4_m7a8a3d3bb27ba1e0,
      AttributeModifier.Operation arg5_m7a8a3d3bb27ba1e0
   ) throws CommandSyntaxException {
      AttributeInstance local7_1_m7a8a3d3bb27ba1e0 = getAttributeInstance(arg1_m7a8a3d3bb27ba1e0, arg2_m7a8a3d3bb27ba1e0);
      AttributeModifier local8_2_m7a8a3d3bb27ba1e0 = new AttributeModifier(arg3_m7a8a3d3bb27ba1e0, arg4_m7a8a3d3bb27ba1e0, arg5_m7a8a3d3bb27ba1e0);
      if (local7_1_m7a8a3d3bb27ba1e0.hasModifier(arg3_m7a8a3d3bb27ba1e0)) {
         throw ERROR_MODIFIER_ALREADY_PRESENT.create(arg1_m7a8a3d3bb27ba1e0.getName(), getAttributeDescription(arg2_m7a8a3d3bb27ba1e0), arg3_m7a8a3d3bb27ba1e0);
      }

      local7_1_m7a8a3d3bb27ba1e0.addPermanentModifier(local8_2_m7a8a3d3bb27ba1e0);
      arg0_m7a8a3d3bb27ba1e0.sendSuccess(
         () -> Component.translatable(
            "commands.attribute.modifier.add.success",
            Component.translationArg(arg3_m7a8a3d3bb27ba1e0),
            getAttributeDescription(arg2_m7a8a3d3bb27ba1e0),
            arg1_m7a8a3d3bb27ba1e0.getName()
         ),
         false
      );
      return 1;
   }
}
