package net.minecraft.network.chat;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class HoverEvent {
   public static final Codec<HoverEvent> CODEC = Codec.withAlternative(
         HoverEvent.TypedHoverEvent.CODEC.codec(), HoverEvent.TypedHoverEvent.LEGACY_CODEC.codec()
      )
      .xmap(HoverEvent::new, var0 -> var0.event);
   private final HoverEvent.TypedHoverEvent<?> event;

   private HoverEvent(HoverEvent.TypedHoverEvent<?> var1) {
      this.event = (HoverEvent.TypedHoverEvent<?>)var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else {
         return var1 != null && this.getClass() == var1.getClass() ? ((HoverEvent)var1).event.equals(this.event) : false;
      }
   }

   public <T> HoverEvent(HoverEvent.Action<T> var1, T var2) {
      this(new HoverEvent.TypedHoverEvent<>(var1, var2));
   }

   @Override
   public String toString() {
      return this.event.toString();
   }

   public HoverEvent.Action<?> getAction() {
      return this.event.action;
   }

   @Override
   public int hashCode() {
      return this.event.hashCode();
   }

   @Nullable
   public <T> T getValue(HoverEvent.Action<T> var1) {
      return (T)(this.event.action == var1 ? var1.cast(this.event.value) : null);
   }

   public static class Action<T> implements StringRepresentable {
      public static final HoverEvent.Action<Component> SHOW_TEXT = new HoverEvent.Action<>(
         "show_text", true, ComponentSerialization.CODEC, (arg0_mba7a8b5e926229d3, arg1_mba7a8b5e926229d3) -> DataResult.success(arg0_mba7a8b5e926229d3)
      );
      public static final HoverEvent.Action<HoverEvent.ItemStackInfo> SHOW_ITEM = new HoverEvent.Action<>(
         "show_item", true, HoverEvent.ItemStackInfo.CODEC, HoverEvent.ItemStackInfo::legacyCreate
      );
      public static final HoverEvent.Action<HoverEvent.EntityTooltipInfo> SHOW_ENTITY = new HoverEvent.Action<>(
         "show_entity", true, HoverEvent.EntityTooltipInfo.CODEC, HoverEvent.EntityTooltipInfo::legacyCreate
      );
      public static final Codec<HoverEvent.Action<?>> UNSAFE_CODEC = StringRepresentable.fromValues(
         () -> new HoverEvent.Action[]{SHOW_TEXT, SHOW_ITEM, SHOW_ENTITY}
      );
      public static final Codec<HoverEvent.Action<?>> CODEC = UNSAFE_CODEC.validate(HoverEvent.Action::filterForSerialization);
      private final String name;
      private final boolean allowFromServer;
      final MapCodec<HoverEvent.TypedHoverEvent<T>> codec;
      final MapCodec<HoverEvent.TypedHoverEvent<T>> legacyCodec;

      @Override
      public String toString() {
         return "<action " + this.name + ">";
      }

      T cast(Object arg0_m3b6b337da7192a24) {
         return (T)arg0_m3b6b337da7192a24;
      }

      public boolean isAllowedFromServer() {
         return this.allowFromServer;
      }

      private static DataResult<HoverEvent.Action<?>> filterForSerialization(@Nullable HoverEvent.Action<?> arg0_m6256b862622fcfa6) {
         if (arg0_m6256b862622fcfa6 == null) {
            return DataResult.error(() -> "Unknown action");
         } else {
            return !arg0_m6256b862622fcfa6.isAllowedFromServer()
               ? DataResult.error(() -> "Action not allowed: " + arg0_m6256b862622fcfa6)
               : DataResult.success(arg0_m6256b862622fcfa6, Lifecycle.stable());
         }
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public Action(
         String arg0_me6cbf4d3adfe44d4,
         boolean arg1_me6cbf4d3adfe44d4,
         Codec<T> arg2_me6cbf4d3adfe44d4,
         final HoverEvent.LegacyConverter<T> arg3_me6cbf4d3adfe44d4
      ) {
         this.name = arg0_me6cbf4d3adfe44d4;
         this.allowFromServer = arg1_me6cbf4d3adfe44d4;
         this.codec = arg2_me6cbf4d3adfe44d4.xmap(
               arg0_m4eb92f6189d66cec -> new HoverEvent.TypedHoverEvent<>(this, (T)arg0_m4eb92f6189d66cec),
               arg0_m1cf45cc27855d2d8 -> arg0_m1cf45cc27855d2d8.value
            )
            .fieldOf("contents");
         this.legacyCodec = (new Codec<HoverEvent.TypedHoverEvent<T>>() {
            public <D> DataResult<D> encode(HoverEvent.TypedHoverEvent<T> var1, DynamicOps<D> var2, D var3) {
               return DataResult.error(() -> "Can't encode in legacy format");
            }

            @Override
            public <D> DataResult<Pair<HoverEvent.TypedHoverEvent<T>, D>> decode(DynamicOps<D> var1, D var2) {
               return ComponentSerialization.CODEC.decode(var1, var2).flatMap(var3 -> {
                  DataResult var4;
                  if (var1 instanceof RegistryOps var5) {
                     var4 = arg3_me6cbf4d3adfe44d4.parse(var3.getFirst(), var5);
                  } else {
                     var4 = arg3_me6cbf4d3adfe44d4.parse(var3.getFirst(), null);
                  }

                  return var4.map(var2xx -> Pair.of(new HoverEvent.TypedHoverEvent<>(Action.this, (T)var2xx), (D)var3.getSecond()));
               });
            }
         }).fieldOf("value");
      }
   }

   public static class EntityTooltipInfo {
      public static final Codec<HoverEvent.EntityTooltipInfo> CODEC = RecordCodecBuilder.create(
         arg0_ma70e8002e8ecf7eb -> arg0_ma70e8002e8ecf7eb.group(
               BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(arg0_mee159300e0244662 -> arg0_mee159300e0244662.type),
               UUIDUtil.LENIENT_CODEC.fieldOf("id").forGetter(arg0_m7bdbbb9cce8bc7c3 -> arg0_m7bdbbb9cce8bc7c3.id),
               ComponentSerialization.CODEC.lenientOptionalFieldOf("name").forGetter(arg0_m714226fd8bbe331f -> arg0_m714226fd8bbe331f.name)
            )
            .apply(arg0_ma70e8002e8ecf7eb, HoverEvent.EntityTooltipInfo::new)
      );
      public final EntityType<?> type;
      public final UUID id;
      public final Optional<Component> name;
      @Nullable
      private List<Component> linesCache;

      @Override
      public int hashCode() {
         int local1_1_m7d7c61529cf13820 = this.type.hashCode();
         local1_1_m7d7c61529cf13820 = 31 * local1_1_m7d7c61529cf13820 + this.id.hashCode();
         return 31 * local1_1_m7d7c61529cf13820 + this.name.hashCode();
      }

      public List<Component> getTooltipLines() {
         if (this.linesCache == null) {
            this.linesCache = new ArrayList<>();
            this.name.ifPresent(this.linesCache::add);
            this.linesCache.add(Component.translatable("gui.entity_tooltip.type", this.type.getDescription()));
            this.linesCache.add(Component.literal(this.id.toString()));
         }

         return this.linesCache;
      }

      @Override
      public boolean equals(Object arg0_m1fcaa8c1e83023f8) {
         if (this == arg0_m1fcaa8c1e83023f8) {
            return true;
         } else if (arg0_m1fcaa8c1e83023f8 != null && this.getClass() == arg0_m1fcaa8c1e83023f8.getClass()) {
            HoverEvent.EntityTooltipInfo local2_2_m1fcaa8c1e83023f8 = (HoverEvent.EntityTooltipInfo)arg0_m1fcaa8c1e83023f8;
            return this.type.equals(local2_2_m1fcaa8c1e83023f8.type)
               && this.id.equals(local2_2_m1fcaa8c1e83023f8.id)
               && this.name.equals(local2_2_m1fcaa8c1e83023f8.name);
         } else {
            return false;
         }
      }

      public EntityTooltipInfo(EntityType<?> arg0_m1ea37fc7dbd1ab2f, UUID arg1_m1ea37fc7dbd1ab2f, Optional<Component> arg2_m1ea37fc7dbd1ab2f) {
         this.type = arg0_m1ea37fc7dbd1ab2f;
         this.id = arg1_m1ea37fc7dbd1ab2f;
         this.name = arg2_m1ea37fc7dbd1ab2f;
      }

      public EntityTooltipInfo(EntityType<?> arg0_m3d10c234cd2675e9, UUID arg1_m3d10c234cd2675e9, @Nullable Component arg2_m3d10c234cd2675e9) {
         this(arg0_m3d10c234cd2675e9, arg1_m3d10c234cd2675e9, Optional.ofNullable(arg2_m3d10c234cd2675e9));
      }

      public static DataResult<HoverEvent.EntityTooltipInfo> legacyCreate(Component arg0_me04b346b1954a29b, @Nullable RegistryOps<?> arg1_me04b346b1954a29b) {
         try {
            CompoundTag local2_1_me04b346b1954a29b = TagParser.parseTag(arg0_me04b346b1954a29b.getString());
            DynamicOps<JsonElement> local3_4_me04b346b1954a29b = arg1_me04b346b1954a29b != null
               ? arg1_me04b346b1954a29b.withParent(JsonOps.INSTANCE)
               : JsonOps.INSTANCE;
            DataResult<Component> local4_5_me04b346b1954a29b = ComponentSerialization.CODEC
               .parse(local3_4_me04b346b1954a29b, JsonParser.parseString(local2_1_me04b346b1954a29b.getString("name")));
            EntityType<?> local5_6_me04b346b1954a29b = BuiltInRegistries.ENTITY_TYPE
               .getValue(ResourceLocation.parse(local2_1_me04b346b1954a29b.getString("type")));
            UUID local6_7_me04b346b1954a29b = UUID.fromString(local2_1_me04b346b1954a29b.getString("id"));
            return local4_5_me04b346b1954a29b.map(
               arg2_m293fe081904813ad -> new HoverEvent.EntityTooltipInfo(local5_6_me04b346b1954a29b, local6_7_me04b346b1954a29b, arg2_m293fe081904813ad)
            );
         } catch (Exception local2_10_me04b346b1954a29b) {
            return DataResult.error(() -> "Failed to parse tooltip: " + local2_10_me04b346b1954a29b.getMessage());
         }
      }
   }

   public static class ItemStackInfo {
      public static final Codec<HoverEvent.ItemStackInfo> FULL_CODEC = ItemStack.CODEC
         .xmap(HoverEvent.ItemStackInfo::new, HoverEvent.ItemStackInfo::getItemStack);
      private static final Codec<HoverEvent.ItemStackInfo> SIMPLE_CODEC = ItemStack.SIMPLE_ITEM_CODEC
         .xmap(HoverEvent.ItemStackInfo::new, HoverEvent.ItemStackInfo::getItemStack);
      public static final Codec<HoverEvent.ItemStackInfo> CODEC = Codec.withAlternative(FULL_CODEC, SIMPLE_CODEC);
      private final Holder<Item> item;
      private final int count;
      private final DataComponentPatch components;
      @Nullable
      private ItemStack itemStack;

      @Override
      public boolean equals(Object arg0_mcffedb759c0de95c) {
         if (this == arg0_mcffedb759c0de95c) {
            return true;
         } else if (arg0_mcffedb759c0de95c != null && this.getClass() == arg0_mcffedb759c0de95c.getClass()) {
            HoverEvent.ItemStackInfo local2_2_mcffedb759c0de95c = (HoverEvent.ItemStackInfo)arg0_mcffedb759c0de95c;
            return this.count == local2_2_mcffedb759c0de95c.count
               && this.item.equals(local2_2_mcffedb759c0de95c.item)
               && this.components.equals(local2_2_mcffedb759c0de95c.components);
         } else {
            return false;
         }
      }

      public ItemStack getItemStack() {
         if (this.itemStack == null) {
            this.itemStack = new ItemStack(this.item, this.count, this.components);
         }

         return this.itemStack;
      }

      ItemStackInfo(Holder<Item> arg0_m186780d82a17309e, int arg1_m186780d82a17309e, DataComponentPatch arg2_m186780d82a17309e) {
         this.item = arg0_m186780d82a17309e;
         this.count = arg1_m186780d82a17309e;
         this.components = arg2_m186780d82a17309e;
      }

      public ItemStackInfo(ItemStack arg0_m47a05e68f0da7cd5) {
         this(arg0_m47a05e68f0da7cd5.getItemHolder(), arg0_m47a05e68f0da7cd5.getCount(), arg0_m47a05e68f0da7cd5.getComponentsPatch());
      }

      private static DataResult<HoverEvent.ItemStackInfo> legacyCreate(Component arg0_m4518ef88332c2d82, @Nullable RegistryOps<?> arg1_m4518ef88332c2d82) {
         try {
            CompoundTag local2_1_m4518ef88332c2d82 = TagParser.parseTag(arg0_m4518ef88332c2d82.getString());
            DynamicOps<Tag> local3_4_m4518ef88332c2d82 = arg1_m4518ef88332c2d82 != null ? arg1_m4518ef88332c2d82.withParent(NbtOps.INSTANCE) : NbtOps.INSTANCE;
            return ItemStack.CODEC.parse(local3_4_m4518ef88332c2d82, local2_1_m4518ef88332c2d82).map(HoverEvent.ItemStackInfo::new);
         } catch (CommandSyntaxException local2_7_m4518ef88332c2d82) {
            return DataResult.error(() -> "Failed to parse item tag: " + local2_7_m4518ef88332c2d82.getMessage());
         }
      }

      @Override
      public int hashCode() {
         int local1_1_m9e59724fa76c3b5f = this.item.hashCode();
         local1_1_m9e59724fa76c3b5f = 31 * local1_1_m9e59724fa76c3b5f + this.count;
         return 31 * local1_1_m9e59724fa76c3b5f + this.components.hashCode();
      }
   }

   public interface LegacyConverter<T> {
      DataResult<T> parse(Component var1, @Nullable RegistryOps<?> var2);
   }

   record TypedHoverEvent<T>(HoverEvent.Action<T> action, T value) {
      public static final MapCodec<HoverEvent.TypedHoverEvent<?>> CODEC = HoverEvent.Action.CODEC
         .dispatchMap("action", HoverEvent.TypedHoverEvent::action, var0 -> var0.codec);
      public static final MapCodec<HoverEvent.TypedHoverEvent<?>> LEGACY_CODEC = HoverEvent.Action.CODEC
         .dispatchMap("action", HoverEvent.TypedHoverEvent::action, var0 -> var0.legacyCodec);
   }
}
