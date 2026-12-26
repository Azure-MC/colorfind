package colorfind.azure.mc.game;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;
import java.util.Set;

public final class RoundTeleporter {
    private static final int MIN_DISTANCE = 360; // Minimal distance from old location
    private static final int MIN_RADIUS = 480; // Minimal random tp radius
    private static final int MAX_RADIUS = 1080; // Maximal random tp radius
    private static final int SPREAD_RADIUS = 5; // Player position distribution
    private static final int ANCHOR_MAX_ATTEMPTS = 40;
    private static final int LAND_RETRY_STEP = 12;
    private static final int LAND_RETRY_RINGS = 8;
    private static final int BLINDNESS_TICKS = 60; // 3s transition while chunks load

    // Dangerous Block
    private static final Set<Block> HAZARD_BLOCKS = Set.of(
            Blocks.LAVA,
            Blocks.FIRE,
            Blocks.SOUL_FIRE,
            Blocks.MAGMA_BLOCK,
            Blocks.CAMPFIRE,
            Blocks.SOUL_CAMPFIRE,
            Blocks.CACTUS,
            Blocks.SWEET_BERRY_BUSH,
            Blocks.POWDER_SNOW,
            Blocks.WITHER_ROSE
    );

    private static BlockPos lastAnchor = null;

    private RoundTeleporter() {}

    /** Reset coordinate when game end */
    public static void reset() {
        lastAnchor = null;
    }

    /** Find coordinate, tp all player */
    public static void teleportPlayers(MinecraftServer server, ServerLevel level) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        BlockPos anchor = findSafeAnchor(server, level, lastAnchor);
        lastAnchor = anchor;

        var rng = level.getRandom();
        for (ServerPlayer player : players) {
            int ox = rng.nextIntBetweenInclusive(-SPREAD_RADIUS, SPREAD_RADIUS);
            int oz = rng.nextIntBetweenInclusive(-SPREAD_RADIUS, SPREAD_RADIUS);
            BlockPos target = findSafeSurface(level, anchor.offset(ox, 0, oz));

            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS, 0, false, false, false));
            player.fallDistance = 0.0f; // Prevent fall damage after TP
            player.teleportTo(
                    level,
                    target.getX() + 0.5,
                    target.getY(),
                    target.getZ() + 0.5,
                    Set.of(),
                    player.getYRot(),
                    player.getXRot(),
                    true
            );
        }
    }

    /** Find a random dry-land anchor sufficiently far from the previous round location. */
    private static BlockPos findSafeAnchor(MinecraftServer server, ServerLevel level, BlockPos previous) {
        var rng = level.getRandom();
        BlockPos origin = previous != null
                ? previous
                : (server.getPlayerList().getPlayers().isEmpty()
                        ? BlockPos.ZERO
                        : server.getPlayerList().getPlayers().get(0).blockPosition());
        long minDistSq = (long) MIN_DISTANCE * MIN_DISTANCE;

        for (int attempt = 0; attempt < ANCHOR_MAX_ATTEMPTS; attempt++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            int dist = rng.nextIntBetweenInclusive(MIN_RADIUS, MAX_RADIUS);
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * dist);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * dist);

            BlockPos candidate = getSafeLandPos(level, x, z);
            if (candidate != null && (previous == null || candidate.distSqr(previous) >= minDistSq)) {
                return candidate;
            }
        }
        return findSafeSurface(level, origin.offset(200, 0, 0));
    }

    /** Get a safe dry-land surface with 2 blocks of clear headroom, retrying nearby if needed. */
    private static BlockPos findSafeSurface(ServerLevel level, BlockPos xz) {
        BlockPos direct = getSafeLandPos(level, xz.getX(), xz.getZ());
        if (direct != null) {
            return direct;
        }

        // Retry expanding rings around the target coordinate to escape oceans, lava, or void spots.
        for (int ring = 1; ring <= LAND_RETRY_RINGS; ring++) {
            int offset = ring * LAND_RETRY_STEP;
            for (int dx = -offset; dx <= offset; dx += LAND_RETRY_STEP) {
                BlockPos top = getSafeLandPos(level, xz.getX() + dx, xz.getZ() - offset);
                if (top != null) return top;

                BlockPos bottom = getSafeLandPos(level, xz.getX() + dx, xz.getZ() + offset);
                if (bottom != null) return bottom;
            }
            for (int dz = -offset + LAND_RETRY_STEP; dz <= offset - LAND_RETRY_STEP; dz += LAND_RETRY_STEP) {
                BlockPos left = getSafeLandPos(level, xz.getX() - offset, xz.getZ() + dz);
                if (left != null) return left;

                BlockPos right = getSafeLandPos(level, xz.getX() + offset, xz.getZ() + dz);
                if (right != null) return right;
            }
        }

        // Final safe fallback above sea level if no dry land was found nearby.
        int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, xz.getX(), xz.getZ());
        return new BlockPos(xz.getX(), Math.max(level.getSeaLevel() + 1, Math.max(level.getMinY() + 2, topY)), xz.getZ());
    }

    /** Returns a safe standing BlockPos at (x, z), or null if the column is liquid, void, or obstructed. */
    private static BlockPos getSafeLandPos(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (topY <= level.getMinY() + 1 || topY >= level.getMaxY() - 2) {
            return null;
        }

        BlockPos feet = new BlockPos(x, topY, z);
        BlockPos ground = feet.below();
        BlockPos head = feet.above();

        BlockState groundState = level.getBlockState(ground);
        if (groundState.isAir()
                || groundState.liquid()
                || !groundState.getFluidState().isEmpty()
                || HAZARD_BLOCKS.contains(groundState.getBlock())
                || groundState.getCollisionShape(level, ground).isEmpty()) {
            return null;
        }

        if (!isClearHeadroom(level, feet) || !isClearHeadroom(level, head)) {
            return null;
        }

        return feet;
    }

    private static boolean isClearHeadroom(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.liquid()
                && state.getFluidState().isEmpty()
                && !HAZARD_BLOCKS.contains(state.getBlock())
                && state.getCollisionShape(level, pos).isEmpty();
    }
}
