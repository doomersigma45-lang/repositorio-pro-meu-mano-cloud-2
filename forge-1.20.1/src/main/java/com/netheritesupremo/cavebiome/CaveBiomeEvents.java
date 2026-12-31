package com.netheritesupremo.cavebiome;

import com.mojang.brigadier.context.CommandContext;
import com.netheritesupremo.NetheriteSupremo;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import com.netheritesupremo.registry.ModEntities;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Eventos dos biomas de caverna: aviso ao entrar, spawn dos mobs, mobs fortes no terror, golems furiosos e /cavebiome. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class CaveBiomeEvents {
    private static final String KIND_TAG = "NsCaveKind";
    private static final String BUFF_TAG = "NsHorrorBuff";
    private static final UUID HEALTH_ID = UUID.fromString("5d3b2a10-91c4-4c0e-8f6b-7a1c0f2d9e01");
    private static final UUID DAMAGE_ID = UUID.fromString("5d3b2a10-91c4-4c0e-8f6b-7a1c0f2d9e02");
    private static final UUID SPEED_ID = UUID.fromString("5d3b2a10-91c4-4c0e-8f6b-7a1c0f2d9e03");

    private CaveBiomeEvents() {
    }

    private static boolean underground(Level level, BlockPos pos) {
        return pos.getY() < 40 && !level.canSeeSky(pos);
    }

    // ---------------------------------------------------------------- aviso ao entrar + clima
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 40 != 0) {
            return;
        }
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        CaveRegions.Kind kind = level.dimension() == Level.OVERWORLD && underground(level, pos)
                ? CaveRegions.kindAt(level.getSeed(), pos.getX(), pos.getZ()) : CaveRegions.Kind.NONE;
        String old = player.getPersistentData().getString(KIND_TAG);
        if (!kind.name().equals(old)) {
            player.getPersistentData().putString(KIND_TAG, kind.name());
            String key = switch (kind) {
                case HORROR -> "message.netheritesupremo.cave_horror";
                case LEMON -> "message.netheritesupremo.cave_lemon";
                case DIAMOND -> "message.netheritesupremo.cave_diamond";
                case PRIMORDIAL -> "message.netheritesupremo.cave_primordial";
                default -> null;
            };
            if (key != null) {
                player.displayClientMessage(Component.translatable(key), true);
            }
        }
        if (kind == CaveRegions.Kind.HORROR && player.getRandom().nextInt(6) == 0) {
            level.playSound(null, pos, player.getRandom().nextBoolean() ? SoundEvents.WARDEN_NEARBY_CLOSE : SoundEvents.ENDERMAN_STARE,
                    SoundSource.AMBIENT, 0.8F, 0.7F);
        }
    }

    // ---------------------------------------------------------------- spawner
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
                || level.getGameTime() % 60 != 0) {
            return;
        }
        long seed = level.getSeed();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }
            for (int attempt = 0; attempt < 10; attempt++) {
                int dist = 12 + player.getRandom().nextInt(26);
                double ang = player.getRandom().nextDouble() * Math.PI * 2.0D;
                int x = (int) Math.floor(player.getX() + Math.cos(ang) * dist);
                int z = (int) Math.floor(player.getZ() + Math.sin(ang) * dist);
                CaveRegions.Kind kind = CaveRegions.kindAt(seed, x, z);
                int py = player.blockPosition().getY();
                if (kind == CaveRegions.Kind.NONE || !level.isLoaded(new BlockPos(x, py, z))) {
                    continue;
                }
                RandomSource rnd = player.getRandom();
                BlockPos pos;
                EntityType<? extends Mob> type;
                int cap;
                if (kind == CaveRegions.Kind.PRIMORDIAL) {
                    float r = rnd.nextFloat();
                    boolean floor = r < 0.6F;
                    pos = findWater(level, x, z, py + 14, py - 16, CaveFluids.PRIMORDIAL_WATER.block.get(), floor, rnd);
                    if (r < 0.35F) {
                        type = ModEntities.TRILOBITE.get();
                        cap = 8;
                    } else if (r < 0.6F) {
                        type = CaveBiomes.OMNIDENS.get();
                        cap = 6;
                    } else if (r < 0.9F) {
                        type = ModEntities.OPABINIA.get();
                        cap = 5;
                    } else {
                        type = ModEntities.ANOMALOCARIS.get();
                        cap = 2;
                    }
                } else if (kind == CaveRegions.Kind.LEMON && rnd.nextInt(4) == 0) {
                    boolean lime = CaveRegions.limeRiver(seed, x, z);
                    pos = findWater(level, x, z, py + 14, py - 16, (lime ? CaveFluids.LIME_JUICE : CaveFluids.LEMON_JUICE).block.get(), false, rnd);
                    type = lime ? CaveBiomes.LIME_FISH.get() : CaveBiomes.LEMON_FISH.get();
                    cap = 12;
                } else {
                    int h = kind == CaveRegions.Kind.DIAMOND ? 4 : (kind == CaveRegions.Kind.LEMON ? 3 : 3);
                    pos = findSpot(level, x, z, py + 14, py - 16, h);
                    switch (kind) {
                        case HORROR -> {
                            boolean dweller = rnd.nextInt(3) != 0;
                            type = dweller ? CaveBiomes.CAVE_DWELLER.get() : CaveBiomes.FACELESS.get();
                            cap = dweller ? 4 : 2;
                        }
                        case LEMON -> {
                            float r = rnd.nextFloat();
                            if (r < 0.7F) {
                                type = CaveBiomes.LEMON_CREATURE.get();
                                cap = 14;
                            } else if (r < 0.93F) {
                                type = CaveBiomes.LIME_MONSTER.get();
                                cap = 4;
                            } else {
                                type = CaveBiomes.LEMON_MONSTER.get();
                                cap = 3;
                            }
                        }
                        default -> {
                            type = CaveBiomes.DIAMOND_GOLEM.get();
                            cap = 2;
                        }
                    }
                }
                if (pos == null || !underground(level, pos)) {
                    continue;
                }
                AABB box = new AABB(pos).inflate(64.0D);
                if (level.getEntitiesOfClass(Mob.class, box, e -> e.getType() == type).size() >= cap
                        || level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false) != null) {
                    continue;
                }
                Mob mob = type.create(level);
                if (mob == null) {
                    continue;
                }
                mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, rnd.nextFloat() * 360.0F, 0.0F);
                if (!level.noCollision(mob)) {
                    mob.discard();
                    continue;
                }
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
                level.addFreshEntity(mob);
                break;
            }
        }
    }

    /** Procura uma celula d'agua (do fluido dado) na coluna: no fundo (floor) ou numa profundidade aleatoria. */
    static BlockPos findWater(Level level, int x, int z, int yTop, int yBottom, Block water, boolean floor, RandomSource rnd) {
        int top = Math.min(yTop, 38);
        int bottom = Math.max(yBottom, level.getMinBuildHeight() + 6);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = top; y >= bottom; y--) {
            p.set(x, y, z);
            if (!level.getBlockState(p).is(water)) {
                continue;
            }
            int depth = 1;
            while (depth < 12 && y - depth >= bottom && level.getBlockState(p.set(x, y - depth, z)).is(water)) {
                depth++;
            }
            int chosen = floor ? y - depth + 1 : y - rnd.nextInt(depth);
            return new BlockPos(x, chosen, z);
        }
        return null;
    }

    /** Procura, de cima para baixo, um chao firme com 'height' blocos de ar acima. */
    static BlockPos findSpot(Level level, int x, int z, int yTop, int yBottom, int height) {
        int top = Math.min(yTop, 38);
        int bottom = Math.max(yBottom, level.getMinBuildHeight() + 6);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = top; y >= bottom; y--) {
            p.set(x, y, z);
            if (!level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) {
                continue;
            }
            boolean free = true;
            for (int i = 0; i < height && free; i++) {
                free = level.getBlockState(p.above(i)).isAir();
            }
            if (free) {
                return p.immutable();
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- monstros mais fortes no terror
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || event.loadedFromDisk() || !(event.getEntity() instanceof Monster monster)
                || monster instanceof CaveHorror || monster instanceof DiamondGolem || monster.getPersistentData().getBoolean(BUFF_TAG)) {
            return;
        }
        BlockPos pos = monster.blockPosition();
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD && underground(level, pos)
                && CaveRegions.kindAt(level.getSeed(), pos.getX(), pos.getZ()) == CaveRegions.Kind.HORROR && monster.getMaxHealth() < 200.0F) {
            monster.getPersistentData().putBoolean(BUFF_TAG, true);
            addMod(monster, Attributes.MAX_HEALTH, HEALTH_ID, 1.5D);
            addMod(monster, Attributes.ATTACK_DAMAGE, DAMAGE_ID, 1.0D);
            addMod(monster, Attributes.MOVEMENT_SPEED, SPEED_ID, 0.15D);
            monster.setHealth(monster.getMaxHealth());
        }
    }

    private static void addMod(Monster monster, Attribute attribute, UUID id, double amount) {
        AttributeInstance inst = monster.getAttribute(attribute);
        if (inst != null && inst.getModifier(id) == null) {
            inst.addPermanentModifier(new AttributeModifier(id, "ns horror biome", amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    // ---------------------------------------------------------------- golems furiosos ao quebrar diamante
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        BlockState state = event.getState();
        if (!(event.getLevel() instanceof ServerLevel level) || event.getPlayer().isCreative()
                || !(state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE) || state.is(Blocks.DIAMOND_BLOCK))) {
            return;
        }
        AABB box = new AABB(event.getPos()).inflate(40.0D);
        for (DiamondGolem golem : level.getEntitiesOfClass(DiamondGolem.class, box)) {
            golem.anger(event.getPlayer());
        }
    }

    // ---------------------------------------------------------------- /cavebiome
    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("cavebiome")
                .then(Commands.literal("terror").executes(c -> locate(c, CaveRegions.Kind.HORROR)))
                .then(Commands.literal("limao").executes(c -> locate(c, CaveRegions.Kind.LEMON)))
                .then(Commands.literal("diamante").executes(c -> locate(c, CaveRegions.Kind.DIAMOND)))
                .then(Commands.literal("oceano").executes(c -> locate(c, CaveRegions.Kind.PRIMORDIAL)))
                .then(Commands.literal("criar").requires(src -> src.hasPermission(2))
                        .then(Commands.literal("terror").executes(c -> create(c, CaveRegions.Kind.HORROR)))
                        .then(Commands.literal("limao").executes(c -> create(c, CaveRegions.Kind.LEMON)))
                        .then(Commands.literal("diamante").executes(c -> create(c, CaveRegions.Kind.DIAMOND)))
                        .then(Commands.literal("oceano").executes(c -> create(c, CaveRegions.Kind.PRIMORDIAL))))
                .then(Commands.literal("tp").requires(src -> src.hasPermission(2))
                        .then(Commands.literal("terror").executes(c -> teleport(c, CaveRegions.Kind.HORROR)))
                        .then(Commands.literal("limao").executes(c -> teleport(c, CaveRegions.Kind.LEMON)))
                        .then(Commands.literal("diamante").executes(c -> teleport(c, CaveRegions.Kind.DIAMOND)))
                        .then(Commands.literal("oceano").executes(c -> teleport(c, CaveRegions.Kind.PRIMORDIAL)))));
    }

    /** Transforma a area (7x7 chunks) em volta do jogador na regiao pedida, mesmo em chunks ja gerados. */
    private static int create(CommandContext<CommandSourceStack> ctx, CaveRegions.Kind kind) {
        CommandSourceStack src = ctx.getSource();
        ServerLevel level = src.getLevel();
        int pcx = Math.floorDiv((int) Math.floor(src.getPosition().x), 16);
        int pcz = Math.floorDiv((int) Math.floor(src.getPosition().z), 16);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                CaveRegionFeature.apply(level, level.getRandom(), (pcx + dx) * 16, (pcz + dz) * 16, kind);
            }
        }
        src.sendSuccess(() -> Component.literal("Regiao criada em volta de voce (raio ~56 blocos, abaixo de y=38). Desca para ver."), true);
        return 1;
    }

    private static int teleport(CommandContext<CommandSourceStack> ctx, CaveRegions.Kind kind) {
        CommandSourceStack src = ctx.getSource();
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("Use como jogador."));
            return 0;
        }
        ServerLevel level = src.getLevel();
        long seed = level.getSeed();
        int px = player.blockPosition().getX();
        int pz = player.blockPosition().getZ();
        int pcx = Math.floorDiv(px, CaveRegions.CELL);
        int pcz = Math.floorDiv(pz, CaveRegions.CELL);
        double best = Double.MAX_VALUE;
        int bx = 0;
        int bz = 0;
        for (int cx = pcx - 30; cx <= pcx + 30; cx++) {
            for (int cz = pcz - 30; cz <= pcz + 30; cz++) {
                if (CaveRegions.cellKind(seed, cx, cz) != kind) {
                    continue;
                }
                int x = CaveRegions.centerX(seed, cx, cz);
                int z = CaveRegions.centerZ(seed, cx, cz);
                double d = (double) (x - px) * (x - px) + (double) (z - pz) * (z - pz);
                if (d < best && d > 40.0D * 40.0D) {
                    best = d;
                    bx = x;
                    bz = z;
                }
            }
        }
        if (best == Double.MAX_VALUE) {
            src.sendFailure(Component.literal("Nenhuma regiao encontrada por perto."));
            return 0;
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.getChunk((bx >> 4) + dx, (bz >> 4) + dz);
            }
        }
        for (int r = 0; r <= 42; r += 3) {
            for (int a = 0; a < 12; a++) {
                int x = bx + (int) Math.round(Math.cos(a * Math.PI / 6.0D) * r);
                int z = bz + (int) Math.round(Math.sin(a * Math.PI / 6.0D) * r);
                if (CaveRegions.kindAt(seed, x, z) != kind) {
                    continue;
                }
                BlockPos spot = kind == CaveRegions.Kind.PRIMORDIAL
                        ? findWater(level, x, z, 36, level.getMinBuildHeight() + 8, CaveFluids.PRIMORDIAL_WATER.block.get(), false, level.getRandom())
                        : findSpot(level, x, z, 36, level.getMinBuildHeight() + 8, 3);
                if (spot != null) {
                    player.teleportTo(level, spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, player.getYRot(), 0.0F);
                    src.sendSuccess(() -> Component.literal("Teleportado para a regiao (x=" + spot.getX() + " y=" + spot.getY() + " z=" + spot.getZ()
                            + "). Se estiver tudo normal, essa area ja tinha sido gerada antes da 1.92: va a outra regiao (os chunks velhos nao mudam)."), false);
                    return 1;
                }
            }
        }
        src.sendFailure(Component.literal("Nao achei um espaco aberto na regiao em x=" + bx + " z=" + bz + "."));
        return 0;
    }

    private static int locate(CommandContext<CommandSourceStack> ctx, CaveRegions.Kind kind) {
        CommandSourceStack src = ctx.getSource();
        ServerLevel level = src.getLevel();
        long seed = level.getSeed();
        int px = (int) Math.floor(src.getPosition().x);
        int pz = (int) Math.floor(src.getPosition().z);
        int pcx = Math.floorDiv(px, CaveRegions.CELL);
        int pcz = Math.floorDiv(pz, CaveRegions.CELL);
        double best = Double.MAX_VALUE;
        int bx = 0;
        int bz = 0;
        for (int cx = pcx - 40; cx <= pcx + 40; cx++) {
            for (int cz = pcz - 40; cz <= pcz + 40; cz++) {
                if (CaveRegions.cellKind(seed, cx, cz) != kind) {
                    continue;
                }
                int x = CaveRegions.centerX(seed, cx, cz);
                int z = CaveRegions.centerZ(seed, cx, cz);
                double d = (double) (x - px) * (x - px) + (double) (z - pz) * (z - pz);
                if (d < best) {
                    best = d;
                    bx = x;
                    bz = z;
                }
            }
        }
        if (best == Double.MAX_VALUE) {
            src.sendFailure(Component.literal("Nenhuma regiao encontrada por perto."));
            return 0;
        }
        final int fx = bx;
        final int fz = bz;
        final long dist = Math.round(Math.sqrt(best));
        src.sendSuccess(() -> Component.literal("Regiao mais proxima: x=" + fx + " z=" + fz + " (a " + dist
                + " blocos). Desca ate abaixo do y=38 (o bioma fica no subsolo; o diamante fica entre y -50 e 30)."), false);
        return 1;
    }
}
