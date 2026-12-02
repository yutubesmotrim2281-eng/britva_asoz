package net.minecraft.advancements;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.critereon.CriterionValidator;
import net.minecraft.core.HolderGetter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public record Advancement(
   Optional<ResourceLocation> parent,
   Optional<DisplayInfo> display,
   AdvancementRewards rewards,
   Map<String, Criterion<?>> criteria,
   AdvancementRequirements requirements,
   boolean sendsTelemetryEvent,
   Optional<Component> name
) {
   private static final Codec<Map<String, Criterion<?>>> CRITERIA_CODEC = Codec.unboundedMap(Codec.STRING, Criterion.CODEC)
      .validate(
         arg0_md5b99ec747dfc083 -> arg0_md5b99ec747dfc083.isEmpty()
            ? DataResult.error(() -> "Advancement criteria cannot be empty")
            : DataResult.success(arg0_md5b99ec747dfc083)
      );
   public static final Codec<Advancement> CODEC = RecordCodecBuilder.<Advancement>create(
         arg0_m439bfd0680484046 -> arg0_m439bfd0680484046.group(
               ResourceLocation.CODEC.optionalFieldOf("parent").forGetter(Advancement::parent),
               DisplayInfo.CODEC.optionalFieldOf("display").forGetter(Advancement::display),
               AdvancementRewards.CODEC.optionalFieldOf("rewards", AdvancementRewards.EMPTY).forGetter(Advancement::rewards),
               CRITERIA_CODEC.fieldOf("criteria").forGetter(Advancement::criteria),
               AdvancementRequirements.CODEC
                  .optionalFieldOf("requirements")
                  .forGetter(arg0_m8e2239c4e1e8d24d -> Optional.of(arg0_m8e2239c4e1e8d24d.requirements())),
               Codec.BOOL.optionalFieldOf("sends_telemetry_event", false).forGetter(Advancement::sendsTelemetryEvent)
            )
            .apply(
               arg0_m439bfd0680484046,
               (arg0_m11235e730e590193, arg1_m11235e730e590193, arg2_m11235e730e590193, arg3_m11235e730e590193, arg4_m11235e730e590193, arg5_m11235e730e590193) -> {
                  AdvancementRequirements local6_1_m11235e730e590193 = arg4_m11235e730e590193.orElseGet(
                     () -> AdvancementRequirements.allOf(arg3_m11235e730e590193.keySet())
                  );
                  return new Advancement(
                     arg0_m11235e730e590193,
                     arg1_m11235e730e590193,
                     arg2_m11235e730e590193,
                     arg3_m11235e730e590193,
                     local6_1_m11235e730e590193,
                     arg5_m11235e730e590193
                  );
               }
            )
      )
      .validate(Advancement::validate);
   public static final StreamCodec<RegistryFriendlyByteBuf, Advancement> STREAM_CODEC = StreamCodec.ofMember(Advancement::write, Advancement::read);

   public void validate(ProblemReporter arg0_m1e3041c21e871170, HolderGetter.Provider arg1_m1e3041c21e871170) {
      this.criteria
         .forEach(
            (arg2_mc039168a5fe8b465, arg3_mc039168a5fe8b465) -> {
               CriterionValidator local4_1_mc039168a5fe8b465 = new CriterionValidator(
                  arg0_m1e3041c21e871170.forChild(arg2_mc039168a5fe8b465), arg1_m1e3041c21e871170
               );
               arg3_mc039168a5fe8b465.triggerInstance().validate(local4_1_mc039168a5fe8b465);
            }
         );
   }

   private static Advancement read(RegistryFriendlyByteBuf arg0_m5fcd435844cf9044) {
      return new Advancement(
         arg0_m5fcd435844cf9044.readOptional(FriendlyByteBuf::readResourceLocation),
         (Optional<DisplayInfo>)DisplayInfo.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(arg0_m5fcd435844cf9044),
         AdvancementRewards.EMPTY,
         Map.of(),
         new AdvancementRequirements(arg0_m5fcd435844cf9044),
         arg0_m5fcd435844cf9044.readBoolean()
      );
   }

   public static Component name(AdvancementHolder arg0_m9fc6182a6d2a488a) {
      return arg0_m9fc6182a6d2a488a.value().name().orElseGet(() -> Component.literal(arg0_m9fc6182a6d2a488a.id().toString()));
   }

   private static Component decorateName(DisplayInfo arg0_mafe33a6c7ee4c256) {
      Component local1_1_mafe33a6c7ee4c256 = arg0_mafe33a6c7ee4c256.getTitle();
      ChatFormatting local2_2_mafe33a6c7ee4c256 = arg0_mafe33a6c7ee4c256.getType().getChatColor();
      Component local3_3_mafe33a6c7ee4c256 = ComponentUtils.mergeStyles(local1_1_mafe33a6c7ee4c256.copy(), Style.EMPTY.withColor(local2_2_mafe33a6c7ee4c256))
         .append("\n")
         .append(arg0_mafe33a6c7ee4c256.getDescription());
      Component local4_4_mafe33a6c7ee4c256 = local1_1_mafe33a6c7ee4c256.copy()
         .withStyle(arg1_m7f12eb282132988a -> arg1_m7f12eb282132988a.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, local3_3_mafe33a6c7ee4c256)));
      return ComponentUtils.wrapInSquareBrackets(local4_4_mafe33a6c7ee4c256).withStyle(local2_2_mafe33a6c7ee4c256);
   }

   private void write(RegistryFriendlyByteBuf arg0_m911781cd6316a783) {
      arg0_m911781cd6316a783.writeOptional(this.parent, FriendlyByteBuf::writeResourceLocation);
      DisplayInfo.STREAM_CODEC.apply(ByteBufCodecs::optional).encode(arg0_m911781cd6316a783, this.display);
      this.requirements.write(arg0_m911781cd6316a783);
      arg0_m911781cd6316a783.writeBoolean(this.sendsTelemetryEvent);
   }

   public boolean isRoot() {
      return this.parent.isEmpty();
   }

   public Advancement(
      Optional<ResourceLocation> arg0_m64449d5a6f8dcfa9,
      Optional<DisplayInfo> arg1_m64449d5a6f8dcfa9,
      AdvancementRewards arg2_m64449d5a6f8dcfa9,
      Map<String, Criterion<?>> arg3_m64449d5a6f8dcfa9,
      AdvancementRequirements arg4_m64449d5a6f8dcfa9,
      boolean arg5_m64449d5a6f8dcfa9
   ) {
      this(
         arg0_m64449d5a6f8dcfa9,
         arg1_m64449d5a6f8dcfa9,
         arg2_m64449d5a6f8dcfa9,
         Map.copyOf(arg3_m64449d5a6f8dcfa9),
         arg4_m64449d5a6f8dcfa9,
         arg5_m64449d5a6f8dcfa9,
         arg1_m64449d5a6f8dcfa9.map(Advancement::decorateName)
      );
   }

   private static DataResult<Advancement> validate(Advancement arg0_me9b0729d42326f65) {
      return arg0_me9b0729d42326f65.requirements().validate(arg0_me9b0729d42326f65.criteria().keySet()).map(arg1_m71d7b3ab31378acb -> arg0_me9b0729d42326f65);
   }

   public static class Builder {
      private Optional<ResourceLocation> parent = Optional.empty();
      private Optional<DisplayInfo> display = Optional.empty();
      private AdvancementRewards rewards = AdvancementRewards.EMPTY;
      private final ImmutableMap.Builder<String, Criterion<?>> criteria = ImmutableMap.builder();
      private Optional<AdvancementRequirements> requirements = Optional.empty();
      private AdvancementRequirements.Strategy requirementsStrategy = AdvancementRequirements.Strategy.AND;
      private boolean sendsTelemetryEvent;

      public Advancement.Builder rewards(AdvancementRewards arg0_me191fcdad0a40fb3) {
         this.rewards = arg0_me191fcdad0a40fb3;
         return this;
      }

      @Deprecated(forRemoval = true)
      public Advancement.Builder parent(ResourceLocation arg0_m99286696184c902e) {
         this.parent = Optional.of(arg0_m99286696184c902e);
         return this;
      }

      public static Advancement.Builder recipeAdvancement() {
         return new Advancement.Builder();
      }

      public Advancement.Builder display(
         ItemStack arg0_m37999215848076bf,
         Component arg1_m37999215848076bf,
         Component arg2_m37999215848076bf,
         @Nullable ResourceLocation arg3_m37999215848076bf,
         AdvancementType arg4_m37999215848076bf,
         boolean arg5_m37999215848076bf,
         boolean arg6_m37999215848076bf,
         boolean arg7_m37999215848076bf
      ) {
         return this.display(
            new DisplayInfo(
               arg0_m37999215848076bf,
               arg1_m37999215848076bf,
               arg2_m37999215848076bf,
               Optional.ofNullable(arg3_m37999215848076bf),
               arg4_m37999215848076bf,
               arg5_m37999215848076bf,
               arg6_m37999215848076bf,
               arg7_m37999215848076bf
            )
         );
      }

      public Advancement.Builder requirements(AdvancementRequirements arg0_m82db2a363be83d9e) {
         this.requirements = Optional.of(arg0_m82db2a363be83d9e);
         return this;
      }

      public Advancement.Builder display(DisplayInfo arg0_m8a9fc6418482107e) {
         this.display = Optional.of(arg0_m8a9fc6418482107e);
         return this;
      }

      public AdvancementHolder build(ResourceLocation arg0_ma69b4132241414e9) {
         Map<String, Criterion<?>> local2_1_ma69b4132241414e9 = this.criteria.buildOrThrow();
         AdvancementRequirements local3_2_ma69b4132241414e9 = this.requirements
            .orElseGet(() -> this.requirementsStrategy.create(local2_1_ma69b4132241414e9.keySet()));
         return new AdvancementHolder(
            arg0_ma69b4132241414e9,
            new Advancement(this.parent, this.display, this.rewards, local2_1_ma69b4132241414e9, local3_2_ma69b4132241414e9, this.sendsTelemetryEvent)
         );
      }

      public static Advancement.Builder advancement() {
         return new Advancement.Builder().sendsTelemetryEvent();
      }

      public AdvancementHolder save(Consumer<AdvancementHolder> arg0_m0c96b7691395a8b5, String arg1_m0c96b7691395a8b5) {
         AdvancementHolder local3_1_m0c96b7691395a8b5 = this.build(ResourceLocation.parse(arg1_m0c96b7691395a8b5));
         arg0_m0c96b7691395a8b5.accept(local3_1_m0c96b7691395a8b5);
         return local3_1_m0c96b7691395a8b5;
      }

      public Advancement.Builder requirements(AdvancementRequirements.Strategy arg0_m2f5a25d77f70a95b) {
         this.requirementsStrategy = arg0_m2f5a25d77f70a95b;
         return this;
      }

      public Advancement.Builder parent(AdvancementHolder arg0_m70a99983d82fa3a3) {
         this.parent = Optional.of(arg0_m70a99983d82fa3a3.id());
         return this;
      }

      public Advancement.Builder addCriterion(String arg0_m92d5efe395147ed8, Criterion<?> arg1_m92d5efe395147ed8) {
         this.criteria.put(arg0_m92d5efe395147ed8, arg1_m92d5efe395147ed8);
         return this;
      }

      public Advancement.Builder sendsTelemetryEvent() {
         this.sendsTelemetryEvent = true;
         return this;
      }

      public Advancement.Builder rewards(AdvancementRewards.Builder arg0_m0071e2f9e4b13ade) {
         return this.rewards(arg0_m0071e2f9e4b13ade.build());
      }

      public Advancement.Builder display(
         ItemLike arg0_mbd76949e463c4ada,
         Component arg1_mbd76949e463c4ada,
         Component arg2_mbd76949e463c4ada,
         @Nullable ResourceLocation arg3_mbd76949e463c4ada,
         AdvancementType arg4_mbd76949e463c4ada,
         boolean arg5_mbd76949e463c4ada,
         boolean arg6_mbd76949e463c4ada,
         boolean arg7_mbd76949e463c4ada
      ) {
         return this.display(
            new DisplayInfo(
               new ItemStack(arg0_mbd76949e463c4ada.asItem()),
               arg1_mbd76949e463c4ada,
               arg2_mbd76949e463c4ada,
               Optional.ofNullable(arg3_mbd76949e463c4ada),
               arg4_mbd76949e463c4ada,
               arg5_mbd76949e463c4ada,
               arg6_mbd76949e463c4ada,
               arg7_mbd76949e463c4ada
            )
         );
      }
   }
}
