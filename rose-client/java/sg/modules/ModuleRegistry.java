package sg.modules;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.Comparator;
import lombok.Generated;
import net.fabricmc.loader.api.FabricLoader;
import sg.modules.impl.render.BlockEsp;
import sg.modules.impl.render.ItemPhysics;
import sg.modules.impl.render.Cursor;
import sg.modules.impl.render.Ambience;
import sg.modules.impl.render.BlockOverlay;
import sg.modules.impl.render.ChinaHat;
import sg.modules.impl.render.Cubes;
import sg.modules.impl.render.FogAtmosphere;
import sg.modules.impl.render.HitMarkers;
import sg.modules.impl.render.JumpCircle;
import sg.modules.impl.render.Trails;
import sg.modules.impl.render.ArmorDurability;
import sg.modules.impl.render.Beautiful;
import sg.modules.impl.render.CatPetModule;
import sg.modules.impl.render.CubeField;
import sg.modules.impl.render.CustomCrystal;
import sg.modules.impl.render.FakePlayer;
import sg.modules.impl.render.FireworkESP;
import sg.modules.impl.render.HitWave;
import sg.modules.impl.render.HoleESP;
import sg.modules.impl.render.ImpactNova;
import sg.modules.impl.render.ShulkerView;
import sg.modules.impl.render.TNTEffect;
import sg.modules.impl.render.TNTTimer;
import sg.modules.impl.render.TrapIndicator;
import sg.modules.impl.render.ViewModel;
import sg.modules.impl.render.VoidButterflies;
import sg.modules.impl.render.WardenESP;
import sg.modules.impl.render.AntiAim;
import sg.modules.impl.render.Arrows;
import sg.modules.impl.render.AspectRatio;
import sg.modules.impl.render.BetterMinecraft;
import sg.modules.impl.render.Chams;
import sg.modules.impl.render.ClickGui;
import sg.modules.impl.render.Crosshair;
import sg.modules.impl.render.DeathManager;
import sg.modules.impl.render.ESP;
import sg.modules.impl.render.EntityESP;
import sg.modules.impl.render.FireFly;
import sg.modules.impl.render.FullBright;
import sg.modules.impl.render.GhostHit;
import sg.modules.impl.render.Hands;
import sg.modules.impl.render.HitEffect;
import sg.modules.impl.render.Hud;
import sg.modules.impl.render.Invoker;
import sg.modules.impl.render.KillCards;
import sg.modules.impl.render.KillEffects;
import sg.modules.impl.render.KillSpray;
import sg.modules.impl.render.LineGlyphs;
import sg.modules.impl.render.MotionBlur;
import sg.modules.impl.render.Particles;
import sg.modules.impl.render.Picture;
import sg.modules.impl.render.PlayerAlert;
import sg.modules.impl.render.Prediction;
import sg.modules.impl.render.Removals;
import sg.modules.impl.render.Saturation;
import sg.modules.impl.render.Sakura;
import sg.modules.impl.render.SeeInvisible;
import sg.modules.impl.render.ShaderMist;
import sg.modules.impl.render.SkeletonESP;
import sg.modules.impl.render.SwingAnimations;
import sg.modules.impl.render.Tracers;
import sg.modules.impl.render.WorldParticles;

public class ModuleRegistry extends ArrayList<ClientModule> {
   @SerializedName("В")
   @SerializedName("В")
   private final ClickGui clickGui = new ClickGui();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final Saturation saturation = new Saturation();
   @SerializedName("В")
   private final FullBright fullBright = new FullBright();
   @SerializedName("Я")
   private final Beautiful beautiful = new Beautiful();
   @SerializedName("В")
   private final MotionBlur motionBlur = new MotionBlur();
   @SerializedName("В")
   private final JumpCircle jumpCircle = new JumpCircle();
   @SerializedName("Я")
   private final CubeField cubeField = new CubeField();
   @SerializedName("В")
   private final WorldParticles worldParticles = new WorldParticles();
   @SerializedName("В")
   private final VoidButterflies voidButterflies = new VoidButterflies();
   @SerializedName("В")
   private final Cubes cubes = new Cubes();
   @SerializedName("В")
   private final Particles particles = new Particles();
   @SerializedName("В")
   private final ImpactNova impactNova = new ImpactNova();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final Ambience ambience = new Ambience();
   @SerializedName("В")
   private final ESP esp = new ESP();
   @SerializedName("В")
   private final BlockEsp blockEsp = new BlockEsp();
   @SerializedName("В")
   private final BlockOverlay blockOverlay = new BlockOverlay();
   @SerializedName("В")
   private final CustomCrystal customCrystal = new CustomCrystal();
   @SerializedName("В")
   @SerializedName("В")
   private final Hands hands = new Hands();
   @SerializedName("В")
   private final Hud hud = new Hud();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final Removals removals = new Removals();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("Я")
   private final SwingAnimations swingAnimations = new SwingAnimations();
   @SerializedName("В")
   private final ViewModel viewModel = new ViewModel();
   @SerializedName("В")
   @SerializedName("В")
   private final FogAtmosphere fogAtmosphere = new FogAtmosphere();
   @SerializedName("В")
   private final ShaderMist shaderMist = new ShaderMist();
   @SerializedName("В")
   private final Arrows arrows = new Arrows();
   @SerializedName("В")
   @SerializedName("В")
   private final PlayerAlert playerAlert = new PlayerAlert();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final FakePlayer fakePlayer = new FakePlayer();
   @SerializedName("В")
   private final AspectRatio aspectRatio = new AspectRatio();
   @SerializedName("В")
   private final Trails trails = new Trails();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("Я")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final FireworkESP fireworkEsp = new FireworkESP();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final WardenESP wardenEsp = new WardenESP();
   @SerializedName("В")
   private final Picture picture = new Picture();
   @SerializedName("В")
   @SerializedName("Я")
   @SerializedName("Я")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final HitWave hitWave = new HitWave();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final GhostHit ghostHit = new GhostHit();
   @SerializedName("В")
   private final HitEffect hitEffect = new HitEffect();
   @SerializedName("В")
   private final HitMarkers hitMarkers = new HitMarkers();
   @SerializedName("В")
   private final AntiAim antiAim = new AntiAim();
   @SerializedName("В")
   private final Prediction prediction = new Prediction();
   @SerializedName("В")
   private final CatPetModule catPetModule = new CatPetModule();
   @SerializedName("В")
   private final ChinaHat chinaHat = new ChinaHat();
   @SerializedName("В")
   private final Invoker invoker = new Invoker();
   @SerializedName("В")
   private final LineGlyphs lineGlyphs = new LineGlyphs();
   @SerializedName("В")
   private final HoleESP holeEsp = new HoleESP();
   @SerializedName("В")
   private final ItemPhysics itemPhysics = new ItemPhysics();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final FireFly fireFly = new FireFly();
   @SerializedName("В")
   private final KillEffects killEffects = new KillEffects();
   @SerializedName("В")
   private final KillSpray killSpray = new KillSpray();
   @SerializedName("В")
   private final KillCards killCards = new KillCards();
   @SerializedName("В")
   private final DeathManager deathManager = new DeathManager();
   @SerializedName("В")
   private final TNTTimer tntTimer = new TNTTimer();
   @SerializedName("В")
   private final TNTEffect tntEffect = new TNTEffect();
   @SerializedName("В")
   private final TrapIndicator trapIndicator = new TrapIndicator();
   @SerializedName("В")
   @SerializedName("В")
   private final Tracers tracers = new Tracers();
   private final Sakura sakura = new Sakura();
   @SerializedName("В")
   private final SkeletonESP skeletonEsp = new SkeletonESP();
   @SerializedName("В")
   private final SeeInvisible seeInvisible = new SeeInvisible();
   @SerializedName("Я")
   private final ShulkerView shulkerView = new ShulkerView();
   @SerializedName("В")
   private final Crosshair crosshair = new Crosshair();
   @SerializedName("В")
   private final Cursor cursor = new Cursor();
   @SerializedName("В")
   @SerializedName("Я")
   private final ArmorDurability armorDurability = new ArmorDurability();
   @SerializedName("В")
   @SerializedName("Я")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("Я")
   @SerializedName("Я")
   private final BetterMinecraft betterMinecraft = new BetterMinecraft();
   @SerializedName("В")
   private final Chams chams = new Chams();
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   @SerializedName("В")
   private final EntityESP entityEsp = new EntityESP();


   @Generated

   public ModuleRegistry() {
      this.add(this.musicPlayer);
      this.add(this.ghostHit);
      this.add(this.hitEffect);
      this.add(this.hitMarkers);
      this.add(this.antiAim);
      this.add(this.optimization);
      this.add(this.keyFinder);
      this.add(this.tpLoot);
      this.add(this.ecExploit);
      this.add(this.hitWave);
      this.add(this.fastBreak);
      this.add(this.autoRespawn);
      this.add(this.grimGlide);
      this.add(this.windHop);
      this.add(this.esp);
      this.add(this.blockEsp);
      this.add(this.blockOverlay);
      this.add(this.customCrystal);
      this.add(this.noDelay);
      this.add(this.autoPotionSwap);
      this.add(this.noClip);
      this.add(this.blockFly);
      this.add(this.antiServerSwap);
      this.add(this.aimingItems);
      this.add(this.tapeMouse);
      this.add(this.autoEvent);
      this.add(this.fireworkEsp);
      this.add(this.guiMove);
      this.add(this.autoJoiner);
      this.add(this.fakeLag);
      this.add(this.chestStealer);
      this.add(this.appleFarmer);
      this.add(this.autoWarden);
      this.add(this.wardenEsp);
      this.add(this.dragonFly);
      this.add(this.discordRpc);
      this.discordRpc.enable();
      this.add(this.ircModule);
      this.ircModule.enable();
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
      }

      this.add(this.noPush);
      this.add(this.openWalls);
      this.add(this.autoAccept);
      this.add(this.autoDuel);
      this.add(this.autoContract);
      this.add(this.autoFish);
      this.add(this.picture);
      this.add(this.rpSpoofer);
      this.add(this.rwFixer);
      this.rwFixer.enable();
      this.add(this.autoSprint);
      this.add(this.prediction);
      this.add(this.fakePlayer);
      this.add(this.leaveTracker);
      this.add(this.useTracker);
      this.add(this.autoLeave);
      this.add(this.pvpSafe);
      this.add(this.ahHelper);
      this.add(this.clickPearl);
      this.add(this.autoInventory);
      this.add(this.inventorySort);
      this.add(this.autoMessage);
      this.add(this.itemScroller);
      this.add(this.clickGui);
      this.add(this.airStuck);
      this.add(this.trails);
      this.add(this.freeLook);
      this.add(this.spider);
      this.add(this.jesus);
      this.add(this.waterSpeed);
      this.add(this.pearlBoost);
      this.add(this.elytraSwap);
      this.add(this.headSwap);
      this.add(this.fogAtmosphere);
      this.add(this.arrows);
      this.add(this.party);
      this.add(this.playerAlert);
      this.add(this.noInteract);
      this.add(this.aspectRatio);
      this.add(this.packetDebug);
      this.add(this.scoreboardHealth);
      this.add(this.nameProtect);
      this.add(this.potionSwap);
      this.add(this.saturation);
      this.add(this.fullBright);
      this.add(this.beautiful);
      this.add(this.motionBlur);
      this.add(this.jumpCircle);
      this.add(this.cubeField);
      this.add(this.speed);
      this.add(this.longJump);
      this.add(this.fly);
      this.add(this.strafe);
      this.add(this.targetStrafe);
      this.add(this.airJump);
      this.add(this.worldParticles);
      this.add(this.voidButterflies);
      this.add(this.cubes);
      this.add(this.particles);
      this.add(this.impactNova);
      this.add(this.freeCam);
      this.add(this.noWeb);
      this.add(this.noWebController);
      this.add(this.noSlow);
      this.add(this.elytraBooster);
      this.add(this.elytraFly);
      this.add(this.elytraMotion);
      this.add(this.ambience);
      this.add(this.hands);
      this.add(this.hud);
      this.add(this.removals);
      this.add(this.swingAnimations);
      this.add(this.viewModel);
      this.add(this.holyWorldHelper);
      this.add(this.rwHelper);
      this.add(this.funtimeHelper);
      this.add(this.autoTool);
      this.add(this.timerModule);
      this.add(this.catPetModule);
      this.add(this.chinaHat);
      this.add(this.invoker);
      this.add(this.holeEsp);
      this.add(this.itemPhysics);
      this.add(this.clientSounds);
      this.add(this.creamyKeys);
      this.add(this.lootTracker);
      this.add(this.fireFly);
      this.add(this.killEffects);
      this.add(this.killSpray);
      this.add(this.killCards);
      this.add(this.deathManager);
      this.add(this.tntTimer);
      this.add(this.tntEffect);
      this.add(this.trapIndicator);
      this.add(this.autoBrewerBuilder);
      this.add(this.tracers);
      this.add(this.sakura);
      this.add(this.skeletonEsp);
      this.add(this.seeInvisible);
      this.add(this.shulkerView);
      this.add(this.crosshair);
      this.add(this.cursor);
      this.add(this.armorDurability);
      this.add(this.killMessage);
      this.add(this.hpHelper);
      this.add(this.kitHelper);
      this.add(this.groundLoot);
      this.add(this.playerEmotes);
      this.add(this.betterMinecraft);
      this.add(this.chams);
      this.add(this.noFall);
      this.add(this.entityEsp);
      this.sortModulesByName();
   }

   @Generated
   public BlockEsp getBlockEsp() {
      return this.blockEsp;
   }

   @Generated
   public HitMarkers getHitMarkers() {
      return this.hitMarkers;
   }

   @Generated
   public ClickPearl getClickPearl() {
      return this.clickPearl;
   }

   @Generated
   public Removals getRemovals() {
      return this.removals;
   }


   @Generated
   public KillSpray getKillSpray() {
      return this.killSpray;
   }


   @Generated
   public AspectRatio getAspectRatio() {
      return this.aspectRatio;
   }

   @Generated
   public IrcModule getIrcModule() {
      return this.ircModule;
   }

   @Generated
   public NoFall getNoFall() {
      return this.noFall;
   }

   @Generated
   public ElytraBooster getElytraBooster() {
      return this.elytraBooster;
   }

   @Generated
   public ItemPhysics getItemPhysics() {
      return this.itemPhysics;
   }

   @Generated
   public FastBreak getFastBreak() {
      return this.fastBreak;
   }


   @Generated
   public HitEffect getHitEffect() {
      return this.hitEffect;
   }

   @Generated
   public CatPetModule getCatPetModule() {
      return this.catPetModule;
   }

   @Generated
   public TNTEffect getTNTEffect() {
      return this.tntEffect;
   }

   @Generated
   public Cursor getCursor() {
      return this.cursor;
   }

   @Generated
   public ItemScroller getItemScroller() {
      return this.itemScroller;
   }

   @Generated
   public BlockOverlay getBlockOverlay() {
      return this.blockOverlay;
   }



   @Generated
   public FireworkESP getFireworkESP() {
      return this.fireworkEsp;
   }

   @Generated
   public TimerModule getTimerModule() {
      return this.timerModule;
   }

   @Generated
   public ESP getESP() {
      return this.esp;
   }

   @Generated
   public Hud getHud() {
      return this.hud;
   }

   @Generated
   public KillEffects getKillEffects() {
      return this.killEffects;
   }

   @Generated
   public ElytraSwap getElytraSwap() {
      return this.elytraSwap;
   }

   @Generated
   public EntityESP getEntityESP() {
      return this.entityEsp;
   }


   @Generated
   public AntiServerSwap getAntiServerSwap() {
      return this.antiServerSwap;
   }

   @Generated
   public FullBright getFullBright() {
      return this.fullBright;
   }

   @Generated
   public DiscordRPC getDiscordRPC() {
      return this.discordRpc;
   }

   @Generated
   public ClientSounds getClientSounds() {
      return this.clientSounds;
   }

   @Generated
   public ClickGui getClickGui() {
      return this.clickGui;
   }

   @Generated
   public ShulkerView getShulkerView() {
      return this.shulkerView;
   }



   @Generated
   public LongJump getLongJump() {
      return this.longJump;
   }

   @Generated
   public AutoFish getAutoFish() {
      return this.autoFish;
   }

   @Generated
   public AutoPotionSwap getAutoPotionSwap() {
      return this.autoPotionSwap;
   }


   @Generated
   public ShaderMist getShaderMist() {
      return this.shaderMist;
   }

   @Generated
   public AutoJoiner getAutoJoiner() {
      return this.autoJoiner;
   }

   @Generated
   public AppleFarmer getAppleFarmer() {
      return this.appleFarmer;
   }

   @Generated
   public Crosshair getCrosshair() {
      return this.crosshair;
   }

   @Generated
   public Saturation getSaturation() {
      return this.saturation;
   }

   @Generated
   public GuiMove getGuiMove() {
      return this.guiMove;
   }



   @Generated
   public TPLoot getTPLoot() {
      return this.tpLoot;
   }

   @Generated
   public PlayerAlert getPlayerAlert() {
      return this.playerAlert;
   }

   @Generated
   public FreeCam getFreeCam() {
      return this.freeCam;
   }

   @Generated
   public EcExploit getEcExploit() {
      return this.ecExploit;
   }

   @Generated
   public DeathManager getDeathManager() {
      return this.deathManager;
   }

   @Generated
   public KillMessage getKillMessage() {
      return this.killMessage;
   }

   @Generated
   public FogAtmosphere getFogAtmosphere() {
      return this.fogAtmosphere;
   }

   @Generated
   public AutoInventory getAutoInventory() {
      return this.autoInventory;
   }

   @Generated
   public HeadSwap getHeadSwap() {
      return this.headSwap;
   }

   @Generated
   public ClickFriend getClickFriend() {
      return this.clickFriend;
   }


   @Generated
   public ElytraFly getElytraFly() {
      return this.elytraFly;
   }

   @Generated
   public AutoEvent getAutoEvent() {
      return this.autoEvent;
   }

   @Generated
   public PlayerEmotes getPlayerEmotes() {
      return this.playerEmotes;
   }


   @Generated
   public Optimization getOptimization() {
      return this.optimization;
   }

   @Generated
   public Arrows getArrows() {
      return this.arrows;
   }


   @Generated
   public GroundLoot getGroundLoot() {
      return this.groundLoot;
   }

   @Generated
   public ArmorDurability getArmorDurability() {
      return this.armorDurability;
   }

   @Generated
   public BetterMinecraft getBetterMinecraft() {
      return this.betterMinecraft;
   }

   @Generated
   public FuntimeHelper getFuntimeHelper() {
      return this.funtimeHelper;
   }

   @Generated
   public DragonFly getDragonFly() {
      return this.dragonFly;
   }

   @Generated
   public TapeMouse getTapeMouse() {
      return this.tapeMouse;
   }


   @Generated
   public AutoTool getAutoTool() {
      return this.autoTool;
   }

   @Generated
   public NameProtect getNameProtect() {
      return this.nameProtect;
   }

   @Generated
   public Beautiful getBeautiful() {
      return this.beautiful;
   }

   @Generated
   public JumpCircle getJumpCircle() {
      return this.jumpCircle;
   }

   @Generated
   public ScoreboardHealth getScoreboardHealth() {
      return this.scoreboardHealth;
   }

   @Generated
   public TpBack getTpBack() {
      return this.tpBack;
   }

   @Generated
   public Chams getChams() {
      return this.chams;
   }

   @Generated
   public PearlBoost getPearlBoost() {
      return this.pearlBoost;
   }

   @Generated
   public NoClip getNoClip() {
      return this.noClip;
   }

   @Generated
   public ChinaHat getChinaHat() {
      return this.chinaHat;
   }

   @Generated
   public Prediction getPrediction() {
      return this.prediction;
   }

   @Generated
   public Picture getPicture() {
      return this.picture;
   }

   @Generated
   public TrapIndicator getTrapIndicator() {
      return this.trapIndicator;
   }

   @Generated
   public KillCards getKillCards() {
      return this.killCards;
   }

   @Generated
   public AutoLeave getAutoLeave() {
      return this.autoLeave;
   }

   @Generated
   public Trails getTrails() {
      return this.trails;
   }

   @Generated
   public FakePlayer getFakePlayer() {
      return this.fakePlayer;
   }

   @Generated
   public ImpactNova getImpactNova() {
      return this.impactNova;
   }


   @Generated
   public AutoDuel getAutoDuel() {
      return this.autoDuel;
   }

   @Generated
   public FunTime getFunTime() {
      return this.funTime;
   }

   @Generated
   public Particles getParticles() {
      return this.particles;
   }

   @Generated
   public ElytraMotion getElytraMotion() {
      return this.elytraMotion;
   }

   @Generated
   public RPSpoofer getRPSpoofer() {
      return this.rpSpoofer;
   }

   @Generated
   public AntiAim getAntiAim() {
      return this.antiAim;
   }


   @Generated
   public TargetStrafe getTargetStrafe() {
      return this.targetStrafe;
   }


   @Generated
   public Ambience getAmbience() {
      return this.ambience;
   }

   @Generated
   public NoSlow getNoSlow() {
      return this.noSlow;
   }

   @Generated
   public Fly getFly() {
      return this.fly;
   }

   @Generated
   public InventorySort getInventorySort() {
      return this.inventorySort;
   }

   @Generated
   public CubeField getCubeField() {
      return this.cubeField;
   }

   @Generated
   public NoWeb getNoWeb() {
      return this.noWeb;
   }

   @Generated
   public HpHelper getHpHelper() {
      return this.hpHelper;
   }

   @Generated
   public HolyWorldHelper getHolyWorldHelper() {
      return this.holyWorldHelper;
   }

   @Generated
   public HitWave getHitWave() {
      return this.hitWave;
   }

   @Generated
   public Invoker getInvoker() {
      return this.invoker;
   }

   @Generated
   public CustomCrystal getCustomCrystal() {
      return this.customCrystal;
   }

   @Generated
   public OpenWalls getOpenWalls() {
      return this.openWalls;
   }

   @Generated
   public NoDelay getNoDelay() {
      return this.noDelay;
   }

   @Generated
   public LootTracker getLootTracker() {
      return this.lootTracker;
   }

   @Generated
   public WaterSpeed getWaterSpeed() {
      return this.waterSpeed;
   }

   @Generated
   public MotionBlur getMotionBlur() {
      return this.motionBlur;
   }


   @Generated
   public AirJump getAirJump() {
      return this.airJump;
   }

   @Generated
   public Speed getSpeed() {
      return this.speed;
   }

   @Generated
   public Cubes getCubes() {
      return this.cubes;
   }

   @Generated
   public FakeLag getFakeLag() {
      return this.fakeLag;
   }

   @Generated
   public KeyFinder getKeyFinder() {
      return this.keyFinder;
   }

   @Generated
   public ChestStealer getChestStealer() {
      return this.chestStealer;
   }

   @Generated
   public CreamyKeys getCreamyKeys() {
      return this.creamyKeys;
   }

   @Generated
   public WorldParticles getWorldParticles() {
      return this.worldParticles;
   }


   @Generated
   public AutoContract getAutoContract() {
      return this.autoContract;
   }

   @Generated
   public TNTTimer getTNTTimer() {
      return this.tntTimer;
   }


   @Generated
   public SkeletonESP getSkeletonESP() {
      return this.skeletonEsp;
   }

   @Generated
   public SeeInvisible getSeeInvisible() {
      return this.seeInvisible;
   }

   @Generated
   public NoPush getNoPush() {
      return this.noPush;
   }

   @Generated
   public RwHelper getRwHelper() {
      return this.rwHelper;
   }

   @Generated
   public WindHop getWindHop() {
      return this.windHop;
   }

   @Generated
   public PacketDebug getPacketDebug() {
      return this.packetDebug;
   }

   @Generated
   public ViewModel getViewModel() {
      return this.viewModel;
   }

   @Generated
   public WardenESP getWardenESP() {
      return this.wardenEsp;
   }


   @Generated
   public KitHelper getKitHelper() {
      return this.kitHelper;
   }

   @Generated
   public AutoRespawn getAutoRespawn() {
      return this.autoRespawn;
   }

   @Generated
   public GhostHit getGhostHit() {
      return this.ghostHit;
   }

   @Generated
   public Strafe getStrafe() {
      return this.strafe;
   }

   @Generated
   public AutoAccept getAutoAccept() {
      return this.autoAccept;
   }

   @Generated
   public AutoSprint getAutoSprint() {
      return this.autoSprint;
   }

   @Generated
   public BlockFly getBlockFly() {
      return this.blockFly;
   }

   @Generated
   public Jesus getJesus() {
      return this.jesus;
   }

   @Generated
   public LineGlyphs getLineGlyphs() {
      return this.lineGlyphs;
   }

   @Generated
   public AutoBrewerBuilder getAutoBrewerBuilder() {
      return this.autoBrewerBuilder;
   }

   @Generated
   public AhHelper getAhHelper() {
      return this.ahHelper;
   }

   @Generated
   public FireFly getFireFly() {
      return this.fireFly;
   }



   @Generated
   public SwingAnimations getSwingAnimations() {
      return this.swingAnimations;
   }

   @Generated
   public Tracers getTracers() {
      return this.tracers;
   }

   @Generated
   public Sakura getSakura() {
      return this.sakura;
   }

   @Generated
   public AutoWarden getAutoWarden() {
      return this.autoWarden;
   }


   @Generated
   public UseTracker getUseTracker() {
      return this.useTracker;
   }

   @Generated
   public PvpSafe getPvpSafe() {
      return this.pvpSafe;
   }


   @Generated
   public AimingItems getAimingItems() {
      return this.aimingItems;
   }

   @Generated
   public LeaveTracker getLeaveTracker() {
      return this.leaveTracker;
   }

   @Generated
   public GrimGlide getGrimGlide() {
      return this.grimGlide;
   }

   @Generated
   public Party getParty() {
      return this.party;
   }


   @Generated
   public AutoMessage getAutoMessage() {
      return this.autoMessage;
   }


   @Generated
   public Hands getHands() {
      return this.hands;
   }

   private void sortModulesByName() {
      this.sort(Comparator.comparing(ClientModule::getName, String.CASE_INSENSITIVE_ORDER));
   }

   @Generated
   public VoidButterflies getVoidButterflies() {
      return this.voidButterflies;
   }

   @Generated
   public FreeLook getFreeLook() {
      return this.freeLook;
   }


   @Generated
   public MusicPlayer getMusicPlayer() {
      return this.musicPlayer;
   }

   @Generated
   public HoleESP getHoleESP() {
      return this.holeEsp;
   }

   @Generated
   public RWFixer getRWFixer() {
      return this.rwFixer;
   }


   @Generated
   public NoInteract getNoInteract() {
      return this.noInteract;
   }

   @Generated
   public PotionSwap getPotionSwap() {
      return this.potionSwap;
   }

   @Generated
   public NoWebController getNoWebController() {
      return this.noWebController;
   }

   @Generated
   public Spider getSpider() {
      return this.spider;
   }

   @Generated
   public AirStuck getAirStuck() {
      return this.airStuck;
   }
}
