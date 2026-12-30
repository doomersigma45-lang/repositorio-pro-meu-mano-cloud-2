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
import net.minecraft.world.level.block.Blocks;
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
            int dist = 16 + player.getRandom().nextInt(20);
            double ang = player.getRandom().nextDouble() * Math.PI * 2.0D;
            int x = (int) Math.floor(player.getX() + Math.cos(ang) * dist);
            int z = (int) Math.floor(player.getZ() + Math.sin(ang) * dist);
            CaveRegions.Kind kind = CaveRegions.kindAt(seed, x, z);
            if (kind == CaveRegions.Kind.NONE) {
                continue;
            }
            int y0 = player.blockPosition().getY() + player.getRandom().nextInt(17) - 8;
            BlockPos pos = new BlockPos(x, y0, z);
            if (!underground(level, pos) || !level.isLoaded(pos)) {
                continue;
            }
            int h = kind == CaveRegions.Kind.DIAMOND ? 4 : 3;
            boolean free = level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP);
            for (int i = 0; i < h && free; i++) {
                free = level.getBlockState(pos.above(i)).isAir();
            }
            if (!free) {
                continue;
            }
            EntityType<? extends Mob> type;
            int cap;
            switch (kind) {
                case HORROR -> {
                    boolean dweller = player.getRandom().nextInt(3) != 0;
                    type = dweller ? CaveBiomes.CAVE_DWELLER.get() : CaveBiomes.FACELESS.get();
                    cap = dweller ? 4 : 2;
                }
                case LEMON -> {
                    type = CaveBiomes.LEMON_CREATURE.get();
                    cap = 8;
                }
                default -> {
                    type = CaveBiomes.DIAMOND_GOLEM.get();
                    cap = 2;
                }
            }
            AABB box = new AABB(pos).inflate(64.0D);
            if (level.getEntitiesOfClass(Mob.class, box, e -> e.getType() == type).size() >= cap || level.getNearestPlayer(x + 0.5D, y0, z + 0.5D, 10.0D, false) != null) {
                continue;
            }
            Mob mob = type.create(level);
            if (mob == null) {
                continue;
            }
            mob.moveTo(x + 0.5D, y0, z + 0.5D, player.getRandom().nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(mob)) {
                mob.discard();
                continue;
            }
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
            level.addFreshEntity(mob);
        }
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
                .then(Commands.literal("diamante").executes(c -> locate(c, CaveRegions.Kind.DIAMOND))));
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
