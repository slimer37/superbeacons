package com.slimer37.superbeacons.block.beacons;

import com.mojang.serialization.MapCodec;
import com.slimer37.superbeacons.block.ModBlockEntities;
import com.slimer37.superbeacons.block.beacons.entity.SuperBeaconBlockEntity;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class SuperBeaconBlock extends BaseEntityBlock {
    public static final MapCodec<SuperBeaconBlock> CODEC = simpleCodec(SuperBeaconBlock::new);

    public static final int BaseColor = 0xFF3030;

    @Override
    public MapCodec<SuperBeaconBlock> codec() {
        return CODEC;
    }

    public SuperBeaconBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SuperBeaconBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, ModBlockEntities.SUPER_BEACON.value(), SuperBeaconBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        } else {
            if (level.getBlockEntity(pos) instanceof SuperBeaconBlockEntity beaconBlockEntity) {
                Balm.networking().openMenu(player, beaconBlockEntity);
            }

            return InteractionResult.CONSUME;
        }
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
