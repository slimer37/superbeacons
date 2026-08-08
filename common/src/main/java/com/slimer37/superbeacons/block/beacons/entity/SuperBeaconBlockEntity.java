package com.slimer37.superbeacons.block.beacons.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.slimer37.superbeacons.block.ModBlockEntities;
import com.slimer37.superbeacons.block.beacons.SuperBeaconBlock;
import com.slimer37.superbeacons.effects.ModEffects;
import com.slimer37.superbeacons.menu.SuperBeaconMenu;
import net.blay09.mods.balm.api.menu.BalmMenuProvider;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.FastColor;
import net.minecraft.world.LockCode;
import net.minecraft.world.Nameable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class SuperBeaconBlockEntity extends BlockEntity implements BalmMenuProvider<SuperBeaconMenu.Data>, Nameable {
    private static final int MAX_LEVELS = 4;
    public static final List<List<Holder<MobEffect>>> BEACON_EFFECTS = List.of(
            List.of(MobEffects.DIG_SLOWDOWN, MobEffects.DIG_SPEED),
            List.of(MobEffects.DAMAGE_RESISTANCE, ModEffects.REACH),
            List.of(ModEffects.MAX_HEALTH),
            List.of(ModEffects.SURVIVAL_FLIGHT)
    );
    public static final int DATA_LEVELS = 0;
    public static final int DATA_PRIMARY = 1;
    public static final int DATA_SECONDARY = 2;
    public static final int NUM_DATA_VALUES = 3;
    private static final int BLOCKS_CHECK_PER_TICK = 10;
    private static final Component DEFAULT_NAME = Component.translatable("container.beacon");
    private static final String TAG_PRIMARY = "primary_effect";
    private static final String TAG_SECONDARY = "secondary_effect";
    private List<BeaconBeamSection> beamSections = Lists.newArrayList();
    private List<BeaconBeamSection> checkingBeamSections = Lists.newArrayList();
    int levels;
    private int lastCheckY;
    @Nullable
    Holder<MobEffect> primaryPower;
    @Nullable
    Holder<MobEffect> secondaryPower;
    @Nullable
    private Component name;
    private LockCode lockKey = LockCode.NO_LOCK;
    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_LEVELS -> SuperBeaconBlockEntity.this.levels;
                case DATA_PRIMARY -> SuperBeaconMenu.encodeEffect(SuperBeaconBlockEntity.this.primaryPower);
                case DATA_SECONDARY -> SuperBeaconMenu.encodeEffect(SuperBeaconBlockEntity.this.secondaryPower);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_LEVELS:
                    SuperBeaconBlockEntity.this.levels = value;
                    break;
                case DATA_PRIMARY:
                    if (!SuperBeaconBlockEntity.this.level.isClientSide && !SuperBeaconBlockEntity.this.beamSections.isEmpty()) {
                        SuperBeaconBlockEntity.playSound(SuperBeaconBlockEntity.this.level, SuperBeaconBlockEntity.this.worldPosition, SoundEvents.BEACON_POWER_SELECT);
                    }

                    SuperBeaconBlockEntity.this.primaryPower = SuperBeaconMenu.decodeEffect(value);
                    break;
                case DATA_SECONDARY:
                    SuperBeaconBlockEntity.this.secondaryPower = SuperBeaconMenu.decodeEffect(value);
            }
        }

        @Override
        public int getCount() {
            return NUM_DATA_VALUES;
        }
    };

    public SuperBeaconBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.SUPER_BEACON.value(), pos, blockState);
    }

    public boolean HasCore() {
        return getBlockState().getValue(SuperBeaconBlock.HAS_CORE);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SuperBeaconBlockEntity blockEntity) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        int oldLevels = blockEntity.levels;
        int levelHeight = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);

        if (state.getValue(SuperBeaconBlock.HAS_CORE)) {

            BlockPos blockPos;
            // initialize lastCheckY as the block this beacon is on (starts inside void from setLevel)
            if (blockEntity.lastCheckY < y) {
                blockPos = pos;
                blockEntity.checkingBeamSections = Lists.newArrayList();
                blockEntity.checkingBeamSections.add(new BeaconBeamSection(SuperBeaconBlock.BaseColor));
                blockEntity.lastCheckY = pos.getY() - 1;
            } else {
                // otherwise set blockpos to continue from the last y check
                blockPos = new BlockPos(x, blockEntity.lastCheckY + 1, z);
            }

            BeaconBeamSection lastBeaconBeamSection = blockEntity.checkingBeamSections.isEmpty()
                    ? null
                    : blockEntity.checkingBeamSections.getLast();

            for (int height = 0; height < BLOCKS_CHECK_PER_TICK && blockPos.getY() <= levelHeight; height++) {
                BlockState blockState = level.getBlockState(blockPos);

                // color beam if block is a beacon beam colorer
                if (blockState.getBlock() instanceof BeaconBeamBlock beaconBeamBlock) {
                    int currentSectionColor = beaconBeamBlock.getColor().getTextureDiffuseColor();
                    if (blockEntity.checkingBeamSections.size() <= 1) {
                        lastBeaconBeamSection = new BeaconBeamSection(currentSectionColor);
                        blockEntity.checkingBeamSections.add(lastBeaconBeamSection);
                    } else if (lastBeaconBeamSection != null) {
                        if (currentSectionColor == lastBeaconBeamSection.color) {
                            lastBeaconBeamSection.increaseHeight();
                        } else {
                            lastBeaconBeamSection = new BeaconBeamSection(FastColor.ARGB32.average(lastBeaconBeamSection.color, currentSectionColor));
                            blockEntity.checkingBeamSections.add(lastBeaconBeamSection);
                        }
                    }
                } else {
                    // getLightBlock is just a transparency check (occluders/full blocks return 15)
                    // if the block occludes then we'll say it blocks the beam and set lastCheckY to height limit to conclude
                    if (lastBeaconBeamSection == null || blockState.getLightBlock(level, blockPos) >= 15 && !blockState.is(Blocks.BEDROCK)) {
                        blockEntity.checkingBeamSections.clear();
                        blockEntity.lastCheckY = levelHeight;
                        break;
                    }

                    lastBeaconBeamSection.increaseHeight();
                }

                blockPos = blockPos.above();
                blockEntity.lastCheckY++;
            }
            // check base levels every 80 ticks
            if (level.getGameTime() % 80L == 0L) {
                if (!blockEntity.beamSections.isEmpty()) {
                    blockEntity.levels = updateBase(level, x, y, z);
                }

                // if has levels and showing beam apply effects
                if (blockEntity.levels > 0 && !blockEntity.beamSections.isEmpty()) {
                    applyEffects(level, pos, blockEntity.levels, blockEntity.primaryPower, blockEntity.secondaryPower);
                }
            }

            // play ambience every 100 ticks (lasts 80 ticks normally but played at 0.8 pitch)
            if (level.getGameTime() % 100L == 0L && !blockEntity.beamSections.isEmpty() && blockEntity.levels > 0) {
                level.playSound(null, pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.0F, 0.8F);
            }
        } else if (oldLevels > 0) {
            blockEntity.levels = 0;

            if (!blockEntity.checkingBeamSections.isEmpty()) {
                blockEntity.lastCheckY = levelHeight;
                blockEntity.checkingBeamSections.clear();
            }
        }

        // if the lastCheckY reached world height we successfully found an unoccluded column to the sky
        if (blockEntity.lastCheckY >= levelHeight) {
            // reset last check y to reset check
            blockEntity.lastCheckY = level.getMinBuildHeight() - 1;
            // assign beam sections with the checkingBeamSections, used as a temporary list during this process
            blockEntity.beamSections = blockEntity.checkingBeamSections;

            // on the server take the
            if (!level.isClientSide) {
                boolean anyBaseBeforeThisTick = oldLevels > 0;
                boolean anyBaseThisTick = blockEntity.levels > 0;
                // if we detected that a beacon base was just constructed
                if (!anyBaseBeforeThisTick && anyBaseThisTick) {
                    playSound(level, pos, SoundEvents.BEACON_ACTIVATE);

                    for (ServerPlayer serverPlayer : level.getEntitiesOfClass(ServerPlayer.class, new AABB(x, y, z, x, y - MAX_LEVELS, z).inflate(10.0, 5.0, 10.0))) {
                        CriteriaTriggers.CONSTRUCT_BEACON.trigger(serverPlayer, blockEntity.levels);
                    }
                } else if (anyBaseBeforeThisTick && !anyBaseThisTick) {
                    playSound(level, pos, SoundEvents.BEACON_DEACTIVATE);
                }
            }
        }
    }

    private static int updateBase(Level level, int x, int y, int z) {
        int i = 0;

        for (int j = 1; j <= MAX_LEVELS; i = j++) {
            int k = y - j;
            if (k < level.getMinBuildHeight()) {
                break;
            }

            boolean bl = true;

            for (int l = x - j; l <= x + j && bl; l++) {
                for (int m = z - j; m <= z + j; m++) {
                    if (!level.getBlockState(new BlockPos(l, k, m)).is(BlockTags.BEACON_BASE_BLOCKS)) {
                        bl = false;
                        break;
                    }
                }
            }

            if (!bl) {
                break;
            }
        }

        return i;
    }

    @Override
    public void setRemoved() {
        playSound(this.level, this.worldPosition, SoundEvents.BEACON_DEACTIVATE);
        super.setRemoved();
    }

    private static void applyEffects(
            Level level, BlockPos pos, int beaconLevel, @Nullable Holder<MobEffect> primaryEffect, @Nullable Holder<MobEffect> secondaryEffect
    ) {
        if (!level.isClientSide && primaryEffect != null) {
            double d = beaconLevel * 10 + 10;
            int i = 0;
            if (beaconLevel >= MAX_LEVELS && Objects.equals(primaryEffect, secondaryEffect)) {
                i = 1;
            }

            int j = (9 + beaconLevel * 2) * 20;
            AABB aABB = new AABB(pos).inflate(d).expandTowards(0.0, level.getHeight(), 0.0);
            List<Player> list = level.getEntitiesOfClass(Player.class, aABB);

            for (Player player : list) {
                player.addEffect(new MobEffectInstance(primaryEffect, j, i, true, true));
            }

            if (beaconLevel >= MAX_LEVELS && !Objects.equals(primaryEffect, secondaryEffect) && secondaryEffect != null) {
                for (Player player : list) {
                    player.addEffect(new MobEffectInstance(secondaryEffect, j, 0, true, true));
                }
            }
        }
    }

    public static void playSound(Level level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    public List<BeaconBeamSection> getBeamSections() {
        return (List<BeaconBeamSection>) (this.levels == 0 ? ImmutableList.of() : this.beamSections);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    private static void storeEffect(CompoundTag tag, String key, @Nullable Holder<MobEffect> effect) {
        if (effect != null) {
            effect.unwrapKey().ifPresent(resourceKey -> tag.putString(key, resourceKey.location().toString()));
        }
    }

    @Nullable
    private static Holder<MobEffect> loadEffect(CompoundTag tag, String key) {
        if (tag.contains(key, 8)) {
            ResourceLocation resourceLocation = ResourceLocation.tryParse(tag.getString(key));
            return resourceLocation == null ? null : BuiltInRegistries.MOB_EFFECT.getHolder(resourceLocation).get();
        } else {
            return null;
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.primaryPower = loadEffect(tag, TAG_PRIMARY);
        this.secondaryPower = loadEffect(tag, TAG_SECONDARY);
        if (tag.contains("CustomName", StringTag.TAG_STRING)) {
            this.name = parseCustomNameSafe(tag.getString("CustomName"), registries);
        }

        this.lockKey = LockCode.fromTag(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        storeEffect(tag, TAG_PRIMARY, this.primaryPower);
        storeEffect(tag, TAG_SECONDARY, this.secondaryPower);
        tag.putInt("Levels", this.levels);
        if (this.name != null) {
            tag.putString("CustomName", Component.Serializer.toJson(this.name, registries));
        }

        this.lockKey.addToTag(tag);
    }

    public void setCustomName(@Nullable Component name) {
        this.name = name;
    }

    @Nullable
    @Override
    public Component getCustomName() {
        return this.name;
    }

    @Override
    public Component getDisplayName() {
        return this.getName();
    }

    @Override
    public Component getName() {
        return this.name != null ? this.name : DEFAULT_NAME;
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        this.name = componentInput.get(DataComponents.CUSTOM_NAME);
        this.lockKey = componentInput.getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.name);
        if (!this.lockKey.equals(LockCode.NO_LOCK)) {
            components.set(DataComponents.LOCK, this.lockKey);
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("CustomName");
        tag.remove("Lock");
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        this.lastCheckY = level.getMinBuildHeight() - 1;
    }

    @Nullable
    @Override
    public SuperBeaconMenu createMenu(int containerId, Inventory inventory, Player player) {
        return BaseContainerBlockEntity.canUnlock(player, this.lockKey, this.getDisplayName())
                ? new SuperBeaconMenu(containerId, inventory, SuperBeaconBlockEntity.this)
                : null;
    }

    @Override
    public SuperBeaconMenu.Data getScreenOpeningData(ServerPlayer player) {
        return new SuperBeaconMenu.Data(getBlockPos());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, SuperBeaconMenu.Data> getScreenStreamCodec() {
        return SuperBeaconMenu.STREAM_CODEC;
    }

    public static class BeaconBeamSection {
        final int color;
        private int height;

        public BeaconBeamSection(int color) {
            this.color = color;
            this.height = 1;
        }

        protected void increaseHeight() {
            this.height++;
        }

        public int getColor() {
            return this.color;
        }

        public int getHeight() {
            return this.height;
        }
    }
}
