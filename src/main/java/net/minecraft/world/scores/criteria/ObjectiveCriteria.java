package net.minecraft.world.scores.criteria;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.StatType;
import net.minecraft.util.StringRepresentable;

public class ObjectiveCriteria {
   private static final Map<String, ObjectiveCriteria> CUSTOM_CRITERIA = Maps.newHashMap();
   private static final Map<String, ObjectiveCriteria> CRITERIA_CACHE = Maps.newHashMap();
   public static final ObjectiveCriteria DUMMY = registerCustom("dummy");
   public static final ObjectiveCriteria TRIGGER = registerCustom("trigger");
   public static final ObjectiveCriteria DEATH_COUNT = registerCustom("deathCount");
   public static final ObjectiveCriteria KILL_COUNT_PLAYERS = registerCustom("playerKillCount");
   public static final ObjectiveCriteria KILL_COUNT_ALL = registerCustom("totalKillCount");
   public static final ObjectiveCriteria HEALTH = registerCustom("health", true, ObjectiveCriteria.RenderType.HEARTS);
   public static final ObjectiveCriteria FOOD = registerCustom("food", true, ObjectiveCriteria.RenderType.INTEGER);
   public static final ObjectiveCriteria AIR = registerCustom("air", true, ObjectiveCriteria.RenderType.INTEGER);
   public static final ObjectiveCriteria ARMOR = registerCustom("armor", true, ObjectiveCriteria.RenderType.INTEGER);
   public static final ObjectiveCriteria EXPERIENCE = registerCustom("xp", true, ObjectiveCriteria.RenderType.INTEGER);
   public static final ObjectiveCriteria LEVEL = registerCustom("level", true, ObjectiveCriteria.RenderType.INTEGER);
   public static final ObjectiveCriteria[] TEAM_KILL = new ObjectiveCriteria[]{
      registerCustom("teamkill." + ChatFormatting.BLACK.getName()),
      registerCustom("teamkill." + ChatFormatting.DARK_BLUE.getName()),
      registerCustom("teamkill." + ChatFormatting.DARK_GREEN.getName()),
      registerCustom("teamkill." + ChatFormatting.DARK_AQUA.getName()),
      registerCustom("teamkill." + ChatFormatting.DARK_RED.getName()),
      registerCustom("teamkill." + ChatFormatting.DARK_PURPLE.getName()),
      registerCustom("teamkill." + ChatFormatting.GOLD.getName()),
      registerCustom("teamkill." + ChatFormatting.GRAY.getName()),
      registerCustom("teamkill." + ChatFormatting.DARK_GRAY.getName()),
      registerCustom("teamkill." + ChatFormatting.BLUE.getName()),
      registerCustom("teamkill." + ChatFormatting.GREEN.getName()),
      registerCustom("teamkill." + ChatFormatting.AQUA.getName()),
      registerCustom("teamkill." + ChatFormatting.RED.getName()),
      registerCustom("teamkill." + ChatFormatting.LIGHT_PURPLE.getName()),
      registerCustom("teamkill." + ChatFormatting.YELLOW.getName()),
      registerCustom("teamkill." + ChatFormatting.WHITE.getName())
   };
   public static final ObjectiveCriteria[] KILLED_BY_TEAM = new ObjectiveCriteria[]{
      registerCustom("killedByTeam." + ChatFormatting.BLACK.getName()),
      registerCustom("killedByTeam." + ChatFormatting.DARK_BLUE.getName()),
      registerCustom("killedByTeam." + ChatFormatting.DARK_GREEN.getName()),
      registerCustom("killedByTeam." + ChatFormatting.DARK_AQUA.getName()),
      registerCustom("killedByTeam." + ChatFormatting.DARK_RED.getName()),
      registerCustom("killedByTeam." + ChatFormatting.DARK_PURPLE.getName()),
      registerCustom("killedByTeam." + ChatFormatting.GOLD.getName()),
      registerCustom("killedByTeam." + ChatFormatting.GRAY.getName()),
      registerCustom("killedByTeam." + ChatFormatting.DARK_GRAY.getName()),
      registerCustom("killedByTeam." + ChatFormatting.BLUE.getName()),
      registerCustom("killedByTeam." + ChatFormatting.GREEN.getName()),
      registerCustom("killedByTeam." + ChatFormatting.AQUA.getName()),
      registerCustom("killedByTeam." + ChatFormatting.RED.getName()),
      registerCustom("killedByTeam." + ChatFormatting.LIGHT_PURPLE.getName()),
      registerCustom("killedByTeam." + ChatFormatting.YELLOW.getName()),
      registerCustom("killedByTeam." + ChatFormatting.WHITE.getName())
   };
   private final String name;
   private final boolean readOnly;
   private final ObjectiveCriteria.RenderType renderType;

   protected ObjectiveCriteria(String arg0_me84f228a212cfccc) {
      this(arg0_me84f228a212cfccc, false, ObjectiveCriteria.RenderType.INTEGER);
   }

   private static <T> Optional<ObjectiveCriteria> getStat(StatType<T> arg0_m8f01e1c873a422be, ResourceLocation arg1_m8f01e1c873a422be) {
      return arg0_m8f01e1c873a422be.getRegistry().getOptional(arg1_m8f01e1c873a422be).map(arg0_m8f01e1c873a422be::get);
   }

   public ObjectiveCriteria.RenderType getDefaultRenderType() {
      return this.renderType;
   }

   public static Set<String> getCustomCriteriaNames() {
      return ImmutableSet.copyOf(CUSTOM_CRITERIA.keySet());
   }

   private static ObjectiveCriteria registerCustom(
      String arg0_m84c5c8f4a27a492c, boolean arg1_m84c5c8f4a27a492c, ObjectiveCriteria.RenderType arg2_m84c5c8f4a27a492c
   ) {
      ObjectiveCriteria local3_1_m84c5c8f4a27a492c = new ObjectiveCriteria(arg0_m84c5c8f4a27a492c, arg1_m84c5c8f4a27a492c, arg2_m84c5c8f4a27a492c);
      CUSTOM_CRITERIA.put(arg0_m84c5c8f4a27a492c, local3_1_m84c5c8f4a27a492c);
      return local3_1_m84c5c8f4a27a492c;
   }

   protected ObjectiveCriteria(String arg0_mfcd87136c91525e9, boolean arg1_mfcd87136c91525e9, ObjectiveCriteria.RenderType arg2_mfcd87136c91525e9) {
      this.name = arg0_mfcd87136c91525e9;
      this.readOnly = arg1_mfcd87136c91525e9;
      this.renderType = arg2_mfcd87136c91525e9;
      CRITERIA_CACHE.put(arg0_mfcd87136c91525e9, this);
   }

   public static Optional<ObjectiveCriteria> byName(String arg0_m23b3e7a71e96be6a) {
      ObjectiveCriteria local1_1_m23b3e7a71e96be6a = CRITERIA_CACHE.get(arg0_m23b3e7a71e96be6a);
      if (local1_1_m23b3e7a71e96be6a != null) {
         return Optional.of(local1_1_m23b3e7a71e96be6a);
      }

      int local2_3_m23b3e7a71e96be6a = arg0_m23b3e7a71e96be6a.indexOf(58);
      return local2_3_m23b3e7a71e96be6a < 0
         ? Optional.empty()
         : BuiltInRegistries.STAT_TYPE
            .getOptional(ResourceLocation.bySeparator(arg0_m23b3e7a71e96be6a.substring(0, local2_3_m23b3e7a71e96be6a), '.'))
            .flatMap(
               arg2_ma301eebb270680fa -> getStat(
                  (StatType<?>)arg2_ma301eebb270680fa, ResourceLocation.bySeparator(arg0_m23b3e7a71e96be6a.substring(local2_3_m23b3e7a71e96be6a + 1), '.')
               )
            );
   }

   public String getName() {
      return this.name;
   }

   private static ObjectiveCriteria registerCustom(String arg0_m04150819a45b9991) {
      return registerCustom(arg0_m04150819a45b9991, false, ObjectiveCriteria.RenderType.INTEGER);
   }

   public boolean isReadOnly() {
      return this.readOnly;
   }

   public enum RenderType implements StringRepresentable {
      INTEGER("integer"),
      HEARTS("hearts");

      private final String id;
      public static final StringRepresentable.EnumCodec<ObjectiveCriteria.RenderType> CODEC = StringRepresentable.fromEnum(ObjectiveCriteria.RenderType::values);

      RenderType(String var3) {
         this.id = var3;
      }

      public String getId() {
         return this.id;
      }

      @Override
      public String getSerializedName() {
         return this.id;
      }

      public static ObjectiveCriteria.RenderType byId(String var0) {
         return CODEC.byName(var0, INTEGER);
      }
   }
}
