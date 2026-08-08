package com.slimer37.superbeacons.block.beacons;

import com.mojang.serialization.MapCodec;
import com.slimer37.superbeacons.SuperBeacons;
import com.slimer37.superbeacons.block.ModBlockEntities;
import com.slimer37.superbeacons.block.beacons.entity.SuperBeaconBlockEntity;
import com.slimer37.superbeacons.item.ModItems;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class SuperBeaconBlock extends BaseEntityBlock {
    public static final MapCodec<SuperBeaconBlock> CODEC = simpleCodec(SuperBeaconBlock::new);

    public static final BooleanProperty HAS_CORE = BooleanProperty.create("has_core");

    public static final int BaseColor = 0xFF3030;

    @Override
    public MapCodec<SuperBeaconBlock> codec() {
        return CODEC;
    }

    public SuperBeaconBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
                defaultBlockState().setValue(HAS_CORE, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HAS_CORE);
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
            if (player.isShiftKeyDown()) {
                return state.getValue(HAS_CORE) ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
        } else {
            if (level.getBlockEntity(pos) instanceof SuperBeaconBlockEntity beaconBlockEntity) {
                if (player.isShiftKeyDown()) {
                    if (state.getValue(HAS_CORE)) {
                        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.BEACON_CORE.createStack());
                        state = state.setValue(HAS_CORE, false);
                        level.setBlockAndUpdate(pos, state);
                        return InteractionResult.SUCCESS;
                    } else {
                        return InteractionResult.PASS;
                    }
                }

                Balm.networking().openMenu(player, beaconBlockEntity);
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.getItemInHand(hand).isEmpty() || !stack.is(ModItems.BEACON_CORE.value())){
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!state.getValue(HAS_CORE)) {
            level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS);

            if (!level.isClientSide) {
                stack.shrink(1);
                state = state.setValue(HAS_CORE, true);
                level.setBlockAndUpdate(pos, state);
            }

            return ItemInteractionResult.SUCCESS;
        } else {
            return ItemInteractionResult.FAIL;
        }
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
