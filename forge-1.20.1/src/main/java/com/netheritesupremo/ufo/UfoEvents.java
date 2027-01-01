package com.netheritesupremo.ufo;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.netheritesupremo.NetheriteSupremo;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Sorteio dos eventos de OVNI, Mothman noturno, comando /ufo e manutencao das modificacoes dos jogadores (1.97.0). */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class UfoEvents {
    private static final String HOME = "NsUfoHome";

    private UfoEvents() {
    }

    // ------------------------------------------------------------------ casa do jogador abduzido
    public static void markHome(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        t.putDouble("x", p.getX());
        t.putDouble("y", p.getY());
        t.putDouble("z", p.getZ());
        p.getPersistentData().put(HOME, t);
    }

    public static void returnHome(ServerPlayer p) {
        CompoundTag t = p.getPersistentData().getCompound(HOME);
        boolean has = p.getPersistentData().contains(HOME);
        p.getPersistentData().remove(HOME);
        p.removeEffect(MobEffects.LEVITATION);
        p.removeEffect(MobEffects.CONFUSION);
        if (has && p.isAlive()) {
            p.connection.teleport(t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), p.getYRot(), p.getXRot());
            p.fallDistance = 0.0F;
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 4, false, false, false));
        }
    }

    // ------------------------------------------------------------------ eventos iniciais
    private static Ufo newUfo(ServerLevel level) {
        return UfoContent.UFO.get().create(level);
    }

    private static int altitude(ServerLevel level, double y) {
        return (int) Math.min(y, level.getMaxBuildHeight() - 12);
    }

    /** Passagem pelo ceu. Retorna a nave ou null. */
    public static boolean startFlyby(ServerLevel level, Vec3 center, int variant) {
        Ufo ufo = newUfo(level);
        if (ufo == null) {
            return false;
        }
        double a = level.random.nextDouble() * Math.PI * 2.0D;
        double y = altitude(level, center.y + 40.0D + level.random.nextInt(15));
        Vec3 start = new Vec3(center.x + Math.cos(a) * 95.0D, y, center.z + Math.sin(a) * 95.0D);
        Vec3 aim = new Vec3(center.x + (level.random.nextDouble() - 0.5D) * 40.0D, y, center.z + (level.random.nextDouble() - 0.5D) * 40.0D);
        ufo.initFlyby(start, aim.subtract(start), variant);
        level.addFreshEntity(ufo);
        return true;
    }

    /** Abducao do jogador (precisa ver o ceu). */
    public static boolean startAbduction(ServerLevel level, ServerPlayer p, int variant) {
        if (!level.canSeeSky(p.blockPosition().above()) || p.isSpectator()) {
            return false;
        }
        Ufo ufo = newUfo(level);
        if (ufo == null) {
            return false;
        }
        double a = level.random.nextDouble() * Math.PI * 2.0D;
        double y = altitude(level, p.getY() + 30.0D);
        ufo.initAbduct(p, new Vec3(p.getX() + Math.cos(a) * 80.0D, y, p.getZ() + Math.sin(a) * 80.0D), variant);
        level.addFreshEntity(ufo);
        return true;
    }

    /** Pouso a 25-45 blocos do centro, em terreno seco. */
    public static boolean startLanding(ServerLevel level, Vec3 center, int variant) {
        for (int i = 0; i < 16; i++) {
            double a = level.random.nextDouble() * Math.PI * 2.0D;
            double r = 25.0D + level.random.nextDouble() * 20.0D;
            int x = Mth.floor(center.x + Math.cos(a) * r);
            int z = Mth.floor(center.z + Math.sin(a) * r);
            if (!level.hasChunk(x >> 4, z >> 4)) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos ground = new BlockPos(x, y, z);
            if (!level.getFluidState(ground.below()).isEmpty() || !level.canSeeSky(ground)) {
                continue;
            }
            Ufo ufo = newUfo(level);
            if (ufo == null) {
                return false;
            }
            ufo.initLanding(new Vec3(x + 0.5D, altitude(level, y + 45.0D), z + 0.5D), y, variant);
            level.addFreshEntity(ufo);
            return true;
        }
        return false;
    }

    private static boolean hasActiveUfo(ServerLevel level) {
        return !level.getEntities(UfoContent.UFO.get(), u -> true).isEmpty();
    }

    // ------------------------------------------------------------------ sorteio aleatorio
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide || event.level.dimension() != Level.OVERWORLD) {
            return;
        }
        ServerLevel level = (ServerLevel) event.level;
        long t = level.getGameTime();
        if (t % 1200L == 600L) {
            List<ServerPlayer> players = level.players().stream().filter(p -> !p.isSpectator() && p.isAlive()).toList();
            if (!players.isEmpty() && level.random.nextInt(14) == 0 && !hasActiveUfo(level)) {
                ServerPlayer p = players.get(level.random.nextInt(players.size()));
                int variant = level.random.nextInt(4);
                int r = level.random.nextInt(100);
                boolean ok = false;
                if (r >= 70) {
                    ok = startLanding(level, p.position(), variant);
                } else if (r >= 45) {
                    ok = startAbduction(level, p, variant);
                }
                if (!ok) {
                    startFlyby(level, p.position(), variant);
                }
            }
        }
        if (t % 400L == 123L && level.isNight()) {
            spawnMothman(level);
        }
    }

    private static void spawnMothman(ServerLevel level) {
        List<ServerPlayer> players = level.players().stream().filter(p -> !p.isSpectator() && p.isAlive()).toList();
        if (players.isEmpty() || level.random.nextInt(6) != 0) {
            return;
        }
        ServerPlayer p = players.get(level.random.nextInt(players.size()));
        if (!level.getBiome(p.blockPosition()).is(BiomeTags.IS_FOREST)) {
            return;
        }
        if (!level.getEntitiesOfClass(Mothman.class, p.getBoundingBox().inflate(110.0D)).isEmpty()) {
            return;
        }
        for (int i = 0; i < 8; i++) {
            double a = level.random.nextDouble() * Math.PI * 2.0D;
            double r = 24.0D + level.random.nextDouble() * 16.0D;
            int x = Mth.floor(p.getX() + Math.cos(a) * r);
            int z = Mth.floor(p.getZ() + Math.sin(a) * r);
            if (!level.hasChunk(x >> 4, z >> 4)) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.getFluidState(pos.below()).isEmpty() || !level.getBlockState(pos).isAir()) {
                continue;
            }
            Mothman m = UfoContent.MOTHMAN.get().create(level);
            if (m != null) {
                m.moveTo(x + 0.5D, y, z + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(m);
            }
            return;
        }
    }

    // ------------------------------------------------------------------ jogador: modificacoes e volta para casa
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            if (p.getPersistentData().contains(HOME)) {
                returnHome(p);
            }
            UfoMods.apply(p);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer np && event.getOriginal() instanceof ServerPlayer op) {
            UfoMods.copy(op, np);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            UfoMods.apply(p);
            if (!event.isEndConquered()) {
                p.setHealth(p.getMaxHealth());
            }
        }
    }

    // ------------------------------------------------------------------ comando /ufo
    private static int variantOf(String s) {
        return switch (s) {
            case "disco" -> Ufo.DISC;
            case "oval" -> Ufo.OVAL;
            case "organica" -> Ufo.ORGANIC;
            case "esfera" -> Ufo.SPHERE;
            default -> -1;
        };
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("ufo").requires(s -> s.hasPermission(2));
        root.then(Commands.literal("passagem").executes(c -> {
            CommandSourceStack s = c.getSource();
            boolean ok = startFlyby(s.getLevel(), s.getPosition(), s.getLevel().random.nextInt(4));
            s.sendSuccess(() -> Component.literal(ok ? "OVNI a caminho (passagem)." : "Nao foi possivel criar o OVNI."), true);
            return ok ? 1 : 0;
        }));
        root.then(Commands.literal("abduzir")
                .executes(c -> abduct(c.getSource(), c.getSource().getPlayerOrException()))
                .then(Commands.argument("jogador", EntityArgument.player())
                        .executes(c -> abduct(c.getSource(), EntityArgument.getPlayer(c, "jogador")))));
        root.then(Commands.literal("pouso")
                .executes(c -> land(c.getSource(), "random"))
                .then(Commands.argument("tipo", StringArgumentType.word())
                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(new String[] {"disco", "oval", "organica", "esfera"}, b))
                        .executes(c -> land(c.getSource(), StringArgumentType.getString(c, "tipo")))));
        root.then(Commands.literal("limpar")
                .executes(c -> clear(c.getSource(), c.getSource().getPlayerOrException()))
                .then(Commands.argument("jogador", EntityArgument.player())
                        .executes(c -> clear(c.getSource(), EntityArgument.getPlayer(c, "jogador")))));
        d.register(root);
    }

    private static int abduct(CommandSourceStack s, ServerPlayer p) {
        boolean ok = startAbduction(p.serverLevel(), p, p.serverLevel().random.nextInt(4));
        s.sendSuccess(() -> Component.literal(ok ? "OVNI indo abduzir " + p.getName().getString() + "." : "O jogador precisa estar vendo o ceu."), true);
        return ok ? 1 : 0;
    }

    private static int land(CommandSourceStack s, String tipo) {
        int v = tipo.equals("random") ? s.getLevel().random.nextInt(4) : variantOf(tipo);
        if (v < 0) {
            s.sendFailure(Component.literal("Tipo invalido. Use: disco, oval, organica ou esfera."));
            return 0;
        }
        boolean ok = startLanding(s.getLevel(), s.getPosition(), v);
        s.sendSuccess(() -> Component.literal(ok ? "OVNI pousando perto." : "Nao achei terreno seco para pousar."), true);
        return ok ? 1 : 0;
    }

    private static int clear(CommandSourceStack s, ServerPlayer p) {
        UfoMods.clear(p);
        s.sendSuccess(() -> Component.literal("Modificacoes alienigenas removidas de " + p.getName().getString() + "."), true);
        return 1;
    }
}
