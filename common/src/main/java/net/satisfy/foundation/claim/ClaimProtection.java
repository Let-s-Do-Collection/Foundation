package net.satisfy.foundation.claim;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.ExplosionEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.PlayerEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorStandItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.Foundation;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

public final class ClaimProtection {
    public static final TagKey<Block> PUBLIC_BLOCKS = TagKey.create(Registries.BLOCK, Foundation.identifier("claim_public"));
    public static final TagKey<EntityType<?>> PUBLIC_ENTITIES = TagKey.create(Registries.ENTITY_TYPE, Foundation.identifier("claim_public"));
    public static final TagKey<Item> BLOCKED_ITEMS = TagKey.create(Registries.ITEM, Foundation.identifier("claim_blocked_items"));
    public static final TagKey<Item> ALLOWED_ITEMS = TagKey.create(Registries.ITEM, Foundation.identifier("claim_allowed_items"));
    private static final int MACHINE_LOG_SIZE = 50;
    private static final int PORTAL_REACH = 16;
    private static final long NOTICE_COOLDOWN = 1500;
    private static final Map<UUID, Long> LAST_NOTICE = new HashMap<>();

    private ClaimProtection() {
    }

    static void init() {
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> wildDenied(player, level, pos) || PlatformHelper.claimProtectBlocks() && denied(player, level, pos, Claim.Rule.BUILD) ? EventResult.interruptFalse() : EventResult.pass());
        BlockEvent.PLACE.register((level, pos, state, placer) -> placer instanceof Player player && (wildDenied(player, level, pos) || PlatformHelper.claimProtectBlocks() && denied(player, level, pos, Claim.Rule.BUILD)) ? EventResult.interruptFalse() : EventResult.pass());
        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, face) -> {
            ItemStack stack = player.getItemInHand(hand);
            boolean bucket = stack.getItem() instanceof BucketItem;
            boolean strict = bucket || blockedItem(stack);
            if (!strict && (!player.isSecondaryUseActive() || stack.isEmpty()) && publicUse(player.level(), pos)) {
                return EventResult.pass();
            }
            if (wildDenied(player, player.level(), pos)) {
                return EventResult.interruptFalse();
            }
            boolean guarded = PlatformHelper.claimProtectInteractions() || PlatformHelper.claimProtectBlocks() && bucket;
            return guarded && denied(player, player.level(), pos, bucket ? Claim.Rule.BUILD : Claim.Rule.USE) ? EventResult.interruptFalse() : EventResult.pass();
        });
        InteractionEvent.RIGHT_CLICK_ITEM.register((player, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!blockedItem(stack) || !PlatformHelper.claimProtectInteractions()) {
                return CompoundEventResult.pass();
            }
            return denied(player, player.level(), player.blockPosition(), Claim.Rule.USE) ? CompoundEventResult.interruptFalse(stack) : CompoundEventResult.pass();
        });
        EntityEvent.LIVING_HURT.register((target, source, amount) -> hurtDenied(target, source) ? EventResult.interruptFalse() : EventResult.pass());
        PlayerEvent.ATTACK_ENTITY.register((player, level, target, hand, result) -> entityAttackDenied(player, target) ? EventResult.interruptFalse() : EventResult.pass());
        InteractionEvent.INTERACT_ENTITY.register((player, entity, hand) -> entityUseDenied(player, entity) ? EventResult.interruptFalse() : EventResult.pass());
        ExplosionEvent.DETONATE.register(ClaimProtection::explode);
    }

    static void forget(UUID player) {
        LAST_NOTICE.remove(player);
    }

    @Nullable
    private static ClaimData active(@Nullable Level level) {
        return !PlatformHelper.enableClaims() && !ClaimOwners.any() || level == null || level.isClientSide() || level.getServer() == null ? null : ClaimData.get(level.getServer());
    }

    @Nullable
    private static Claim at(ClaimData data, String dimension, int x, int z) {
        Claim claim = data.at(dimension, x, z);
        return claim == null || PlatformHelper.enableClaims() || ClaimOwners.protects(claim) ? claim : null;
    }

    private static String dimension(Level level) {
        return level.dimension().location().toString();
    }

    @Nullable
    private static Claim claimAt(Level level, int x, int z) {
        ClaimData data = active(level);
        return data == null ? null : at(data, dimension(level), x, z);
    }

    @Nullable
    private static Claim claimAt(Level level, BlockPos pos) {
        return claimAt(level, pos.getX(), pos.getZ());
    }

    private static boolean foreign(Level level, @Nullable BlockPos from, BlockPos to) {
        Claim target = claimAt(level, to);
        if (target == null) {
            return false;
        }
        Claim source = from == null ? null : claimAt(level, from);
        return source == null || !source.owner().equals(target.owner());
    }

    private static void explode(Level level, Explosion explosion, List<Entity> entities) {
        boolean trigger = explosion.getBlockInteraction() == Explosion.BlockInteraction.TRIGGER_BLOCK;
        ClaimData data = active(level);
        if (data == null || !trigger && !PlatformHelper.claimProtectExplosions() || !data.any(dimension(level))) {
            return;
        }
        if (trigger) {
            Entity source = explosion.getDirectSourceEntity();
            explosion.getToBlow().removeIf(pos -> projectileDenied(level, pos, source));
            return;
        }
        explosion.getToBlow().removeIf(pos -> blastProof(claimAt(level, pos)));
        if (PlatformHelper.claimProtectEntities()) {
            try {
                entities.removeIf(entity -> guarded(entity) && blastProof(claimAt(level, entity.blockPosition())));
            } catch (UnsupportedOperationException exception) {
                Foundation.LOGGER.debug("Could not protect entities from an explosion", exception);
            }
        }
    }

    private static boolean blastProof(@Nullable Claim claim) {
        return claim != null && !claim.has(Claim.EXPLOSIONS);
    }

    private static Claim.Rule rule(Entity entity) {
        return entity instanceof LivingEntity && !(entity instanceof ArmorStand) ? Claim.Rule.CREATURES : Claim.Rule.OBJECTS;
    }

    private static boolean blockedItem(ItemStack stack) {
        if (!stack.is(BLOCKED_ITEMS) || stack.is(ALLOWED_ITEMS)) {
            return false;
        }
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null && food.nutrition() > 0) {
            return false;
        }
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (potion != null && potion.hasEffects()) {
            for (MobEffectInstance effect : potion.getAllEffects()) {
                if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    private static boolean wilderness(Level level, Player player) {
        if (PlatformHelper.isFakePlayer(player) || PlatformHelper.fakePlayerOwner(player) != null || level.getServer() == null) {
            return false;
        }
        if (player.hasPermissions(2) && ClaimData.get(level.getServer()).bypassing(player.getUUID())) {
            return false;
        }
        List<String> dimensions = PlatformHelper.noWildernessDimensions();
        return dimensions.isEmpty() ? PlatformHelper.enableNoWilderness() : ClaimAccess.matches(dimensions, dimension(level));
    }

    private static boolean wildDenied(Player player, Level level, BlockPos pos) {
        ClaimData data = active(level);
        if (data == null || !wilderness(level, player)) {
            return false;
        }
        if (at(data, dimension(level), pos.getX(), pos.getZ()) != null || level.getBlockState(pos).is(PUBLIC_BLOCKS)) {
            return false;
        }
        notice(player, Component.translatable("message.foundation.claims.claim_wilderness"));
        return true;
    }

    public static boolean bucketDenied(Player player, Level level, BlockPos pos) {
        return wildDenied(player, level, pos) || PlatformHelper.claimProtectBlocks() && denied(player, level, pos, Claim.Rule.BUILD);
    }

    public static boolean editDenied(Player player, BlockPos pos) {
        Level level = player.level();
        if (publicUse(level, pos)) {
            return false;
        }
        return wildDenied(player, level, pos) || PlatformHelper.claimProtectInteractions() && denied(player, level, pos, Claim.Rule.USE);
    }

    public static boolean placeDenied(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player == null || level.isClientSide()) {
            return false;
        }
        Item item = context.getItemInHand().getItem();
        boolean fire = item instanceof FlintAndSteelItem || item instanceof FireChargeItem;
        if (!fire && !(item instanceof ArmorStandItem) && !(item instanceof HangingEntityItem) && !(item instanceof SpawnEggItem)) {
            return false;
        }
        BlockState clicked = level.getBlockState(context.getClickedPos());
        if (fire && (CampfireBlock.canLight(clicked) || CandleBlock.canLight(clicked) || CandleCakeBlock.canLight(clicked))) {
            return false;
        }
        return bucketDenied(player, level, context.getClickedPos().relative(context.getClickedFace()));
    }

    public static boolean portalDenied(ServerLevel level, BlockPos pos, Entity entity) {
        ClaimData data = active(level);
        if (data == null || !PlatformHelper.claimProtectPortals() || !data.any(dimension(level))) {
            return false;
        }
        for (int dz = -PORTAL_REACH; dz <= PORTAL_REACH; dz += PORTAL_REACH / 2) {
            for (int dx = -PORTAL_REACH; dx <= PORTAL_REACH; dx += PORTAL_REACH / 2) {
                Claim claim = at(data, dimension(level), pos.getX() + dx, pos.getZ() + dz);
                if (claim != null && !(entity instanceof Player player && ClaimAccess.allowed(player, claim, Claim.Rule.BUILD))) {
                    if (entity instanceof Player player) {
                        notice(player, Component.translatable("message.foundation.claims.claim_no_portal", claim.name()));
                    }
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    public static Claim protectedAt(Level level, BlockPos pos) {
        return PlatformHelper.claimProtectBlocks() ? claimAt(level, pos) : null;
    }

    public static boolean crosses(Level level, @Nullable BlockPos from, BlockPos to) {
        return PlatformHelper.claimProtectBlocks() && foreign(level, from, to);
    }

    public static boolean crossesContainer(Level level, BlockPos from, BlockPos to) {
        return PlatformHelper.claimProtectInteractions() && foreign(level, from, to);
    }

    public static boolean machineHurtDenied(Level level, @Nullable BlockPos origin, BlockPos target) {
        return PlatformHelper.claimProtectEntities() && foreign(level, origin, target);
    }

    public static boolean near(Level level, BlockPos center, int radius) {
        ClaimData data = active(level);
        if (data == null || !PlatformHelper.claimProtectBlocks() || !data.any(dimension(level))) {
            return false;
        }
        for (int dz = -radius; dz <= radius; dz += Math.max(1, radius)) {
            for (int dx = -radius; dx <= radius; dx += Math.max(1, radius)) {
                if (at(data, dimension(level), center.getX() + dx, center.getZ() + dz) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean publicUse(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(PUBLIC_BLOCKS)) {
            return true;
        }
        Claim claim = claimAt(level, pos);
        if (claim == null) {
            return false;
        }
        if (claim.has(Claim.PUBLIC_DOORS) && (state.is(BlockTags.DOORS) || state.is(BlockTags.TRAPDOORS) || state.is(BlockTags.FENCE_GATES) || state.getBlock() instanceof ButtonBlock || state.getBlock() instanceof LeverBlock || state.getBlock() instanceof PressurePlateBlock)) {
            return true;
        }
        return claim.has(Claim.PUBLIC_CONTAINERS) && level.getBlockEntity(pos) instanceof Container;
    }

    private static boolean publicEntity(Entity entity) {
        if (entity.getType().is(PUBLIC_ENTITIES)) {
            return true;
        }
        if (!(entity instanceof ContainerEntity)) {
            return false;
        }
        Claim claim = claimAt(entity.level(), entity.blockPosition());
        return claim != null && claim.has(Claim.PUBLIC_CONTAINERS);
    }

    public static boolean entityHurtDenied(Entity target, DamageSource source) {
        return source.getEntity() instanceof Player attacker && entityAttackDenied(attacker, target);
    }

    public static boolean pullDenied(@Nullable Player angler, Entity target) {
        return angler != null && entityAttackDenied(angler, target);
    }

    private static boolean entityAttackDenied(Player attacker, Entity target) {
        return PlatformHelper.claimProtectEntities() && guarded(target) && denied(attacker, target.level(), target.blockPosition(), rule(target));
    }

    public static boolean entityUseDenied(Player player, Entity entity) {
        return PlatformHelper.claimProtectEntities() && guarded(entity) && !publicEntity(entity) && denied(player, player.level(), entity.blockPosition(), rule(entity));
    }

    public static boolean projectileDenied(Level level, BlockPos pos, @Nullable Entity projectile) {
        if (!(projectile instanceof Projectile shot) || shot.getOwner() == null) {
            return false;
        }
        Claim claim = claimAt(level, pos);
        if (claim == null) {
            return false;
        }
        if (shot.getOwner() instanceof Player shooter) {
            return PlatformHelper.claimProtectBlocks() && !ClaimAccess.allowed(shooter, claim, Claim.Rule.BUILD);
        }
        return griefProof(claim);
    }

    public static boolean trampleDenied(Level level, BlockPos pos, @Nullable Entity entity) {
        if (entity == null) {
            return false;
        }
        if (entity instanceof Player player) {
            return PlatformHelper.claimProtectBlocks() && denied(player, level, pos, Claim.Rule.BUILD);
        }
        return griefNear(level, pos);
    }

    public static boolean teleportDenied(Player player, double x, double z) {
        Level level = player.level();
        Claim target = PlatformHelper.claimProtectTeleports() ? claimAt(level, (int) Math.floor(x), (int) Math.floor(z)) : null;
        if (target == null || ClaimAccess.allowed(player, target, Claim.Rule.USE)) {
            return false;
        }
        Claim current = claimAt(level, player.blockPosition());
        if (current != null && current.id().equals(target.id())) {
            return false;
        }
        notice(player, Component.translatable("message.foundation.claims.claim_no_teleport", target.name()));
        return true;
    }

    private static boolean hurtDenied(LivingEntity target, DamageSource source) {
        Level level = target.level();
        if (active(level) == null || !(source.getEntity() instanceof Player attacker) || attacker == target) {
            return false;
        }
        if (!(target instanceof Player)) {
            return entityAttackDenied(attacker, target);
        }
        if (!PlatformHelper.claimProtectPvp()) {
            return false;
        }
        Claim victim = claimAt(level, target.blockPosition());
        Claim origin = attacker.level() == level ? claimAt(level, attacker.blockPosition()) : null;
        Claim blocking = victim != null && !victim.has(Claim.PVP) ? victim : origin != null && !origin.has(Claim.PVP) ? origin : null;
        if (blocking == null) {
            return false;
        }
        notice(attacker, Component.translatable("message.foundation.claims.claim_no_pvp", blocking.name()));
        return true;
    }

    public static boolean griefDenied(Level level, BlockPos pos, @Nullable Entity entity) {
        if (entity == null || entity instanceof Player) {
            return false;
        }
        if (entity instanceof Projectile projectile && projectile.getOwner() instanceof Player) {
            return projectileDenied(level, pos, entity);
        }
        return griefNear(level, pos);
    }

    public static boolean griefNear(Level level, BlockPos pos) {
        Claim claim = claimAt(level, pos);
        return claim != null && griefProof(claim);
    }

    private static boolean griefProof(Claim claim) {
        return PlatformHelper.claimProtectMobGriefing() && !claim.has(Claim.MOB_GRIEFING);
    }

    private static boolean guarded(Entity target) {
        return !(target instanceof Enemy) && !(target instanceof Player);
    }

    private static boolean denied(Player player, Level level, BlockPos pos, Claim.Rule rule) {
        ClaimData data = active(level);
        Claim claim = data == null ? null : at(data, dimension(level), pos.getX(), pos.getZ());
        if (claim == null || ClaimAccess.allowed(player, claim, rule)) {
            return false;
        }
        if (PlatformHelper.isFakePlayer(player) || PlatformHelper.fakePlayerOwner(player) != null) {
            data.block(claim.owner(), new ClaimData.Blocked(System.currentTimeMillis(), player.getGameProfile().getName(), dimension(level), pos.getX(), pos.getY(), pos.getZ()), PlatformHelper.claimMachineLogDays() * Claims.DAY, MACHINE_LOG_SIZE);
            return true;
        }
        notice(player, Component.translatable("message.foundation.claims.claim_protected", claim.name(), claim.ownerName()));
        return true;
    }

    private static void notice(Player player, Component message) {
        long now = System.currentTimeMillis();
        Long last = LAST_NOTICE.get(player.getUUID());
        if (last == null || now - last > NOTICE_COOLDOWN) {
            LAST_NOTICE.put(player.getUUID(), now);
            player.displayClientMessage(message.copy().withStyle(ChatFormatting.GOLD), true);
        }
    }
}
