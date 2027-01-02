package com.netheritesupremo.bounty;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.netheritesupremo.NetheriteSupremo;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Chegada aleatoria da nave dos Bounty Hunters, amizade e comando /bounty (1.98.0). */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class BountyEvents {
    private BountyEvents() {
    }

    private static boolean hasActiveShip(ServerLevel level) {
        return !level.getEntities(BountyContent.SHIP.get(), BountyShip::isNpc).isEmpty();
    }

    /** A nave chega do ceu sobre um ponto seco a 30-50 blocos do centro e solta a tripulacao. */
    public static boolean startArrival(ServerLevel level, Vec3 center) {
        for (int i = 0; i < 16; i++) {
            double a = level.random.nextDouble() * Math.PI * 2.0D;
            double r = 30.0D + level.random.nextDouble() * 20.0D;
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
            BountyShip ship = BountyContent.SHIP.get().create(level);
            if (ship == null) {
                return false;
            }
            double sy = Math.min(y + 60.0D, level.getMaxBuildHeight() - 12);
            double b = level.random.nextDouble() * Math.PI * 2.0D;
            ship.initArrival(new Vec3(x + 0.5D, y, z + 0.5D), new Vec3(x + Math.cos(b) * 70.0D, sy, z + Math.sin(b) * 70.0D), 3 + level.random.nextInt(2));
            level.addFreshEntity(ship);
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide || event.level.dimension() != Level.OVERWORLD) {
            return;
        }
        ServerLevel level = (ServerLevel) event.level;
        if (level.getGameTime() % 1200L != 900L) {
            return;
        }
        List<ServerPlayer> players = level.players().stream().filter(p -> !p.isSpectator() && p.isAlive()).toList();
        if (!players.isEmpty() && level.random.nextInt(16) == 0 && !hasActiveShip(level)) {
            startArrival(level, players.get(level.random.nextInt(players.size())).position());
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        BountyRep.copy(event.getOriginal(), event.getEntity());
    }

    // ------------------------------------------------------------------ comando /bounty (operador)
    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("bounty").requires(s -> s.hasPermission(2));
        root.then(Commands.literal("chegada").executes(c -> {
            CommandSourceStack s = c.getSource();
            boolean ok = startArrival(s.getLevel(), s.getPosition());
            s.sendSuccess(() -> Component.literal(ok ? "A nave dos Bounty Hunters esta chegando." : "Nao achei terreno seco para a chegada."), true);
            return ok ? 1 : 0;
        }));
        root.then(Commands.literal("nave")
                .executes(c -> spawnShip(c.getSource(), false))
                .then(Commands.literal("propria").executes(c -> spawnShip(c.getSource(), true))));
        root.then(Commands.literal("planeta")
                .executes(c -> toPlanet(c.getSource(), c.getSource().getPlayerOrException()))
                .then(Commands.argument("jogador", EntityArgument.player())
                        .executes(c -> toPlanet(c.getSource(), EntityArgument.getPlayer(c, "jogador")))));
        root.then(Commands.literal("entrega").executes(c -> {
            CommandSourceStack s = c.getSource();
            ListTag mobs = new ListTag();
            CompoundTag pig = new CompoundTag();
            pig.putString("id", "minecraft:pig");
            mobs.add(pig);
            BountyPlanet.deliver(s.getServer(), mobs, new ListTag(), 0, 1);
            ServerLevel planet = s.getServer().getLevel(BountyPlanet.KEY);
            if (planet == null) {
                s.sendFailure(Component.literal("Dimensao do planeta nao carregou."));
                return 0;
            }
            BountyPlanet.Data data = BountyPlanet.data(planet);
            s.sendSuccess(() -> Component.literal("Entrega de teste feita. Planeta: " + data.mobs + " mobs, " + data.trees + " arvores, " + data.hunters + " hunters."), true);
            return 1;
        }));
        root.then(Commands.literal("amizade").then(Commands.argument("valor", IntegerArgumentType.integer(-50, 50)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            BountyRep.set(p, IntegerArgumentType.getInteger(c, "valor"));
            c.getSource().sendSuccess(() -> Component.literal("Amizade com os Bounty Hunters: " + BountyRep.get(p)), true);
            return 1;
        })));
        d.register(root);
    }

    private static int spawnShip(CommandSourceStack s, boolean own) {
        ServerLevel level = s.getLevel();
        BountyShip ship = BountyContent.SHIP.get().create(level);
        if (ship == null) {
            return 0;
        }
        Vec3 p = s.getPosition();
        ship.moveTo(p.x, p.y + 1.0D, p.z, s.getEntity() != null ? s.getEntity().getYRot() : 0.0F, 0.0F);
        if (own && s.getEntity() instanceof ServerPlayer sp) {
            ship.setOwner(sp.getUUID());
        }
        level.addFreshEntity(ship);
        s.sendSuccess(() -> Component.literal(own ? "Nave sua criada. Clique direito para entrar." : "Nave dos Bounty Hunters criada."), true);
        return 1;
    }

    private static int toPlanet(CommandSourceStack s, ServerPlayer p) {
        boolean ok = BountyPlanet.send(p);
        s.sendSuccess(() -> Component.literal(ok ? "Jogador enviado ao planeta." : "A dimensao do planeta nao existe."), true);
        return ok ? 1 : 0;
    }
}
