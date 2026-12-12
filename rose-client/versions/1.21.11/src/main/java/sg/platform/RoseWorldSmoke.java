package sg.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Open a throwaway flat world in the isolated CI client run, never in normal use. */
public final class RoseWorldSmoke {
   private RoseWorldSmoke() {
   }

   public static void capture(Minecraft client) {
      Screenshot.grab(client.gameDirectory, client.getMainRenderTarget(),
         message -> System.out.println("ROSE_SMOKE_NATIVE_SCREENSHOT: " + message.getString()));
   }

   public static void open(Minecraft client) {
      WorldDataConfiguration config = WorldDataConfiguration.DEFAULT;
      LevelSettings settings = new LevelSettings("Rose CI world", GameType.CREATIVE, false,
         Difficulty.PEACEFUL, true, new GameRules(config.enabledFeatures()), config);
      client.createWorldOpenFlows().createFreshLevel("rose-ci-smoke", settings,
         WorldOptions.testWorldWithRandomSeed(), WorldPresets::createFlatWorldDimensions, client.screen);
   }
}
