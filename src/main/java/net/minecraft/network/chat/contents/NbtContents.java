package net.minecraft.network.chat.contents;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;

public class NbtContents implements ComponentContents {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<NbtContents> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mdf4ecc82f0334dc4 -> arg0_mdf4ecc82f0334dc4.group(
            Codec.STRING.fieldOf("nbt").forGetter(NbtContents::getNbtPath),
            Codec.BOOL.lenientOptionalFieldOf("interpret", false).forGetter(NbtContents::isInterpreting),
            ComponentSerialization.CODEC.lenientOptionalFieldOf("separator").forGetter(NbtContents::getSeparator),
            DataSource.CODEC.forGetter(NbtContents::getDataSource)
         )
         .apply(arg0_mdf4ecc82f0334dc4, NbtContents::new)
   );
   public static final ComponentContents.Type<NbtContents> TYPE = new ComponentContents.Type<>(CODEC, "nbt");
   private final boolean interpreting;
   private final Optional<Component> separator;
   private final String nbtPathPattern;
   private final DataSource dataSource;
   @Nullable
   protected final NbtPathArgument.NbtPath compiledNbtPath;

   @Override
   public String toString() {
      return "nbt{" + this.dataSource + ", interpreting=" + this.interpreting + ", separator=" + this.separator + "}";
   }

   @Override
   public boolean equals(Object arg0_m001113f0104838ac) {
      return this == arg0_m001113f0104838ac
         ? true
         : arg0_m001113f0104838ac instanceof NbtContents local2_2_m001113f0104838ac
            && this.dataSource.equals(local2_2_m001113f0104838ac.dataSource)
            && this.separator.equals(local2_2_m001113f0104838ac.separator)
            && this.interpreting == local2_2_m001113f0104838ac.interpreting
            && this.nbtPathPattern.equals(local2_2_m001113f0104838ac.nbtPathPattern);
   }

   public String getNbtPath() {
      return this.nbtPathPattern;
   }

   public NbtContents(
      String arg0_m981a13c616463fd6, boolean arg1_m981a13c616463fd6, Optional<Component> arg2_m981a13c616463fd6, DataSource arg3_m981a13c616463fd6
   ) {
      this(arg0_m981a13c616463fd6, compileNbtPath(arg0_m981a13c616463fd6), arg1_m981a13c616463fd6, arg2_m981a13c616463fd6, arg3_m981a13c616463fd6);
   }

   public boolean isInterpreting() {
      return this.interpreting;
   }

   @Override
   public ComponentContents.Type<?> type() {
      return TYPE;
   }

   @Nullable
   private static NbtPathArgument.NbtPath compileNbtPath(String arg0_mdbf4b9c0993bdbaa) {
      try {
         return new NbtPathArgument().parse(new StringReader(arg0_mdbf4b9c0993bdbaa));
      } catch (CommandSyntaxException local1_3_mdbf4b9c0993bdbaa) {
         return null;
      }
   }

   public DataSource getDataSource() {
      return this.dataSource;
   }

   public Optional<Component> getSeparator() {
      return this.separator;
   }

   @Override
   public MutableComponent resolve(@Nullable CommandSourceStack arg0_m14f077881ba6c415, @Nullable Entity arg1_m14f077881ba6c415, int arg2_m14f077881ba6c415) throws CommandSyntaxException {
      if (arg0_m14f077881ba6c415 != null && this.compiledNbtPath != null) {
         Stream<String> local4_1_m14f077881ba6c415 = this.dataSource.getData(arg0_m14f077881ba6c415).flatMap(arg0_m596824d272ea47d7 -> {
            try {
               return this.compiledNbtPath.get(arg0_m596824d272ea47d7).stream();
            } catch (CommandSyntaxException local2_3_m596824d272ea47d7) {
               return Stream.empty();
            }
         }).map(Tag::getAsString);
         if (this.interpreting) {
            Component local5_2_m14f077881ba6c415 = DataFixUtils.orElse(
               ComponentUtils.updateForEntity(arg0_m14f077881ba6c415, this.separator, arg1_m14f077881ba6c415, arg2_m14f077881ba6c415),
               ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR
            );
            return local4_1_m14f077881ba6c415.flatMap(
                  arg3_m057d838fdae9821e -> {
                     try {
                        MutableComponent local4_1_m057d838fdae9821e = Component.Serializer.fromJson(
                           arg3_m057d838fdae9821e, arg0_m14f077881ba6c415.registryAccess()
                        );
                        return Stream.of(
                           ComponentUtils.updateForEntity(arg0_m14f077881ba6c415, local4_1_m057d838fdae9821e, arg1_m14f077881ba6c415, arg2_m14f077881ba6c415)
                        );
                     } catch (Exception local4_4_m057d838fdae9821e) {
                        LOGGER.warn("Failed to parse component: {}", arg3_m057d838fdae9821e, local4_4_m057d838fdae9821e);
                        return Stream.of();
                     }
                  }
               )
               .reduce(
                  (arg1_m8030fc0b8bceaa7f, arg2_m8030fc0b8bceaa7f) -> arg1_m8030fc0b8bceaa7f.append(local5_2_m14f077881ba6c415).append(arg2_m8030fc0b8bceaa7f)
               )
               .orElseGet(Component::empty);
         } else {
            return ComponentUtils.updateForEntity(arg0_m14f077881ba6c415, this.separator, arg1_m14f077881ba6c415, arg2_m14f077881ba6c415)
               .map(
                  arg1_m5aea4799fb29f6e5 -> local4_1_m14f077881ba6c415.map(Component::literal)
                     .reduce(
                        (arg1_m5183afc5add00fbe, arg2_m5183afc5add00fbe) -> arg1_m5183afc5add00fbe.append(arg1_m5aea4799fb29f6e5)
                           .append(arg2_m5183afc5add00fbe)
                     )
                     .orElseGet(Component::empty)
               )
               .orElseGet(() -> Component.literal(local4_1_m14f077881ba6c415.collect(Collectors.joining(", "))));
         }
      } else {
         return Component.empty();
      }
   }

   private NbtContents(
      String arg0_m1f2fd60007846229,
      @Nullable NbtPathArgument.NbtPath arg1_m1f2fd60007846229,
      boolean arg2_m1f2fd60007846229,
      Optional<Component> arg3_m1f2fd60007846229,
      DataSource arg4_m1f2fd60007846229
   ) {
      this.nbtPathPattern = arg0_m1f2fd60007846229;
      this.compiledNbtPath = arg1_m1f2fd60007846229;
      this.interpreting = arg2_m1f2fd60007846229;
      this.separator = arg3_m1f2fd60007846229;
      this.dataSource = arg4_m1f2fd60007846229;
   }

   @Override
   public int hashCode() {
      int local1_3_mcfe0862d5c75ebab = this.interpreting ? 1 : 0;
      local1_3_mcfe0862d5c75ebab = 31 * local1_3_mcfe0862d5c75ebab + this.separator.hashCode();
      local1_3_mcfe0862d5c75ebab = 31 * local1_3_mcfe0862d5c75ebab + this.nbtPathPattern.hashCode();
      return 31 * local1_3_mcfe0862d5c75ebab + this.dataSource.hashCode();
   }
}
