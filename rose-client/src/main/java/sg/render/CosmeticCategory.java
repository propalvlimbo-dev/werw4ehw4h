package sg.render;

import java.util.Locale;

public enum CosmeticCategory {
   HATS,
   MASKS,
   WINGS,
   BACKPACKS,
   PETS,
   EARS,
   TAILS,
   PAWS,
   STOCKINGS,
   HEADS;

   private final String configKey = name().toLowerCase(Locale.ROOT);

   public static CosmeticCategory fromConfigKey(String configKey) {
      return switch (configKey) {
         case "hats" -> HATS;
         case "masks" -> MASKS;
         case "wings" -> WINGS;
         case "backpacks" -> BACKPACKS;
         case "pets" -> PETS;
         case "ears" -> EARS;
         case "tails" -> TAILS;
         case "paws" -> PAWS;
         case "dresses", "stockings" -> STOCKINGS;
         case "heads" -> HEADS;
         default -> throw new IllegalArgumentException(configKey);
      };
   }

   public String getConfigKey() {
      return this.configKey;
   }

   public boolean isFurryCategory() {
      return this == EARS || this == TAILS || this == PAWS || this == STOCKINGS || this == HEADS;
   }
}
