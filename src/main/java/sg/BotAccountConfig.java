package sg;

import com.google.gson.annotations.SerializedName;

public class BotAccountConfig {
   @SerializedName("nick")
   public String nickname;
   @SerializedName("password")
   public String password;
   @SerializedName("proxy")
   public boolean proxyEnabled;
   @SerializedName("socks4")
   public boolean socks4;
   @SerializedName("proxyAddress")
   public String proxyAddress = "";
   @SerializedName("proxyUser")
   public String proxyUsername = "";
   @SerializedName("proxyPassword")
   public String proxyPassword = "";
   @SerializedName("anarchy1")
   public String anarchy1 = "";
   @SerializedName("anarchy2")
   public String anarchy2 = "";
   @SerializedName("anarchy3")
   public String anarchy3 = "";
   @SerializedName("mineAnarchy1")
   public String mineAnarchy1 = "";
   @SerializedName("mineAnarchy2")
   public String mineAnarchy2 = "";
   @SerializedName("mineAnarchy3")
   public String mineAnarchy3 = "";
   @SerializedName("brewPotion")
   public String brewPotion = "";
   @SerializedName("brewSell")
   public boolean brewSell;
   @SerializedName("craftItem")
   public String craftItem = "";
   @SerializedName("craftSell")
   public boolean craftSell;
   @SerializedName("brewSellCount")
   public String brewSellCount = "";
   @SerializedName("craftSellCount")
   public String craftSellCount = "";
   @SerializedName("brewSellPrice")
   public String brewSellPrice = "";
   @SerializedName("craftSellPrice")
   public String craftSellPrice = "";
   @SerializedName("potionMode")
   public String potionMode = "";
   @SerializedName("potionSell")
   public boolean potionSell;
   @SerializedName("potionSellCount")
   public String potionSellCount = "";
   @SerializedName("potionSellPrice")
   public String potionSellPrice = "";
   @SerializedName("looterMode")
   public String looterMode = "";
   @SerializedName("looterFarmAnka")
   public String looterFarmAnka = "";
   @SerializedName("looterSaveAnka")
   public String looterSaveAnka = "";
   private static final String PROXY_ADDRESS_SEPARATOR = ":";
   private static final String NO_PROXY_LABEL = "без прокси";
   private static final String SOCKS4_PREFIX = "SOCKS4 ";
   private static final String SOCKS5_PREFIX = "SOCKS5 ";

   boolean migrateLegacyMineAnarchies() {
      if (digitsOnly(this.anarchy3).isEmpty()) {
         return false;
      }

      if (digitsOnly(this.mineAnarchy1).isEmpty()) {
         this.mineAnarchy1 = this.anarchy1;
      }

      if (digitsOnly(this.mineAnarchy2).isEmpty()) {
         this.mineAnarchy2 = this.anarchy2;
      }

      if (digitsOnly(this.mineAnarchy3).isEmpty()) {
         this.mineAnarchy3 = this.anarchy3;
      }

      this.anarchy1 = "";
      this.anarchy2 = "";
      this.anarchy3 = "";
      return true;
   }

   public static String digitsOnly(String text) {
      if (text == null) {
         return "";
      }

      StringBuilder digits = new StringBuilder();

      for (int index = 0; index < text.length(); index++) {
         char character = text.charAt(index);
         if (character >= '0' && character <= '9') {
            digits.append(character);
         }
      }

      return digits.toString();
   }

   public boolean hasDistinctMineAnarchies() {
      String first = digitsOnly(this.mineAnarchy1);
      String second = digitsOnly(this.mineAnarchy2);
      String third = digitsOnly(this.mineAnarchy3);
      return !first.isEmpty()
         && !second.isEmpty()
         && !third.isEmpty()
         && !first.equals(second)
         && !second.equals(third)
         && !first.equals(third);
   }

   public boolean hasDistinctAnarchies() {
      return digitsOnly(this.anarchy1).length() > 0 && digitsOnly(this.anarchy2).length() > 0 && !digitsOnly(this.anarchy1).equals(digitsOnly(this.anarchy2));
   }

   public BotAccountConfig(String nickname, String password) {
      this.nickname = nickname;
      this.password = password == null ? "" : password;
   }

   void normalizeNullStrings() {
      if (this.password == null) {
         this.password = "";
      }

      if (this.proxyAddress == null) {
         this.proxyAddress = "";
      }

      if (this.proxyUsername == null) {
         this.proxyUsername = "";
      }

      if (this.proxyPassword == null) {
         this.proxyPassword = "";
      }

      if (this.anarchy1 == null) {
         this.anarchy1 = "";
      }

      if (this.anarchy2 == null) {
         this.anarchy2 = "";
      }

      if (this.anarchy3 == null) {
         this.anarchy3 = "";
      }

      if (this.mineAnarchy1 == null) {
         this.mineAnarchy1 = "";
      }

      if (this.mineAnarchy2 == null) {
         this.mineAnarchy2 = "";
      }

      if (this.mineAnarchy3 == null) {
         this.mineAnarchy3 = "";
      }

      if (this.brewPotion == null) {
         this.brewPotion = "";
      }

      if (this.brewSellCount == null) {
         this.brewSellCount = "";
      }

      if (this.brewSellPrice == null) {
         this.brewSellPrice = "";
      }

      if (this.craftSellPrice == null) {
         this.craftSellPrice = "";
      }

      if (this.craftItem == null) {
         this.craftItem = "";
      }

      if (this.craftSellCount == null) {
         this.craftSellCount = "";
      }

      if (this.potionMode == null) {
         this.potionMode = "";
      }

      if (this.potionSellCount == null) {
         this.potionSellCount = "";
      }

      if (this.potionSellPrice == null) {
         this.potionSellPrice = "";
      }

      if (this.looterMode == null) {
         this.looterMode = "";
      }

      if (this.looterFarmAnka == null) {
         this.looterFarmAnka = "";
      }

      if (this.looterSaveAnka == null) {
         this.looterSaveAnka = "";
      }
   }

   public String proxyDisplay() {
      return !this.hasProxy() ? NO_PROXY_LABEL : (this.socks4 ? SOCKS4_PREFIX : SOCKS5_PREFIX) + this.proxyAddress;
   }

   public boolean hasProxy() {
      return this.proxyEnabled && this.proxyAddress != null && this.proxyAddress.contains(PROXY_ADDRESS_SEPARATOR);
   }

   public boolean hasDistinctLooterAnarchies() {
      String farmAnarchy = digitsOnly(this.looterFarmAnka);
      String saveAnarchy = digitsOnly(this.looterSaveAnka);
      return !farmAnarchy.isEmpty() && !saveAnarchy.isEmpty() && !farmAnarchy.equals(saveAnarchy);
   }
}
