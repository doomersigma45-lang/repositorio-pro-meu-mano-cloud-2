package com.netheritesupremo.cthulhu;

import com.netheritesupremo.NetheriteSupremo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Explosao gigante do feixe do Cthulhu: elipsoide de 240 blocos de largura por 122 de altura (raio 120 x 61). Os blocos
 * somem coluna por coluna, do centro para fora, ao longo de varios ticks (nao trava o servidor de uma vez). So apaga
 * blocos se mobGriefing estiver ligado e apenas em chunks ja carregados. Tambem acorda Cthulhus dormindo por explosoes.
 */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class CthulhuBlast {
    public static final int RX = 120;
    public static final int RY = 61;
    private static final int BLOCKS_PER_TICK = 5000;
    private static final List<Job> JOBS = new ArrayList<>();
    private static int[] sortedCols; // dx,dz empacotados, ordenados pela distancia ao centro

    private CthulhuBlast() {
    }

    private static final class Job {
        final ServerLevel level;
        final ResourceKey<Level> dim;
        final BlockPos center;
        final boolean grief;
        int index;

        Job(ServerLevel level, BlockPos center, boolean grief) {
            this.level = level;
            this.dim = level.dimension();
            this.center = center;
            this.grief = grief;
        }
    }

    private static synchronized int[] columns() {
        if (sortedCols == null) {
            List<long[]> tmp = new ArrayList<>();
            for (int dx = -RX; dx <= RX; dx++) {
                for (int dz = -RX; dz <= RX; dz++) {
                    int d2 = dx * dx + dz * dz;
                    if (d2 <= RX * RX) {
                        tmp.add(new long[]{d2, dx, dz});
                    }
                }
            }
            tmp.sort((a, b) -> Long.compare(a[0], b[0]));
            sortedCols = new int[tmp.size() * 2];
            for (int i = 0; i < tmp.size(); i++) {
                sortedCols[i * 2] = (int) tmp.get(i)[1];
                sortedCols[i * 2 + 1] = (int) tmp.get(i)[2];
            }
        }
        return sortedCols;
    }

    public static void start(ServerLevel level, BlockPos center, Cthulhu source) {
        boolean grief = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        level.playSound(null, center, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 40.0F, 0.3F);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.getX(), center.getY(), center.getZ(), 30, 20.0D, 10.0D, 20.0D, 0.0D);
        AABB box = new AABB(center).inflate(RX, RY, RX);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != source)) {
            double nx = (e.getX() - center.getX()) / RX;
            double ny = (e.getY() - center.getY()) / RY;
            double nz = (e.getZ() - center.getZ()) / RX;
            if (nx * nx + ny * ny + nz * nz <= 1.0D) {
                e.hurt(level.damageSources().indirectMagic(source, source), 100000.0F);
            }
        }
        synchronized (JOBS) {
            JOBS.add(new Job(level, center, grief));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        synchronized (JOBS) {
            Iterator<Job> it = JOBS.iterator();
            while (it.hasNext()) {
                Job job = it.next();
                if (job.dim != level.dimension()) {
                    continue;
                }
                if (!job.grief || step(job)) {
                    it.remove();
                }
            }
        }
    }

    /** Processa colunas ate o limite de blocos do tick; true quando terminou. */
    private static boolean step(Job job) {
        int[] cols = columns();
        ServerLevel level = job.level;
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int budget = BLOCKS_PER_TICK;
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        while (budget > 0 && job.index < cols.length / 2) {
            int dx = cols[job.index * 2];
            int dz = cols[job.index * 2 + 1];
            job.index++;
            int x = job.center.getX() + dx;
            int z = job.center.getZ() + dz;
            if (!level.hasChunkAt(pos.set(x, job.center.getY(), z))) {
                continue;
            }
            double f = 1.0D - (double) (dx * dx + dz * dz) / (RX * RX);
            int h = (int) Math.floor(RY * Math.sqrt(Math.max(0.0D, f)));
            int y0 = Math.max(minY, job.center.getY() - h);
            int y1 = Math.min(maxY, job.center.getY() + h);
            for (int y = y0; y <= y1; y++) {
                pos.set(x, y, z);
                if (!level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, air, 2 | 16 | 32);
                }
                budget--;
            }
        }
        if (job.index % 2000 < 40) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, job.center.getX(), job.center.getY(), job.center.getZ(), 2, 10.0D, 5.0D, 10.0D, 0.0D);
        }
        return job.index >= cols.length / 2;
    }

    /** Explosoes proximas acordam o Cthulhu dormindo. */
    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        AABB box = new AABB(BlockPos.containing(event.getExplosion().getPosition())).inflate(96.0D);
        for (Cthulhu c : level.getEntitiesOfClass(Cthulhu.class, box, Cthulhu::isDormant)) {
            c.wake();
        }
    }
}
