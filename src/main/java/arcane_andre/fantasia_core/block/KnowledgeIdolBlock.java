package arcane_andre.fantasia_core.block;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class KnowledgeIdolBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final IntegerProperty Y_POS = IntegerProperty.create("y_offset", 0, 2);

    private static final VoxelShape PART_BASE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    private static final VoxelShape PART_MID = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    private static final VoxelShape PART_TOP = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D);

    private static final VoxelShape BOX_FROM_BASE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 41.0D, 15.0D);
    private static final VoxelShape BOX_FROM_MID = Block.box(1.0D, -16.0D, 1.0D, 15.0D, 25.0D, 15.0D);
    private static final VoxelShape BOX_FROM_TOP = Block.box(1.0D, -32.0D, 1.0D, 15.0D, 9.0D, 15.0D);

    public KnowledgeIdolBlock(Block.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(Y_POS, 0));
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return switch (state.getValue(Y_POS)) {
            case 1 -> BOX_FROM_MID;
            case 2 -> BOX_FROM_TOP;
            default -> BOX_FROM_BASE;
        };
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull VoxelShape getCollisionShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return switch (state.getValue(Y_POS)) {
            case 1 -> PART_MID;
            case 2 -> PART_TOP;
            default -> PART_BASE;
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();

        if (clickedPos.getY() < level.getMaxBuildHeight() - 2
                && level.getBlockState(clickedPos.above()).canBeReplaced(context)
                && level.getBlockState(clickedPos.above(2)).canBeReplaced(context)) {

            return this.defaultBlockState()
                    .setValue(FACING, context.getHorizontalDirection().getOpposite())
                    .setValue(Y_POS, 0);
        }
        return null;
    }

    @Override
    public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            Direction originalFacing = state.getValue(FACING);

            level.setBlock(pos.above(), this.defaultBlockState().setValue(FACING, originalFacing).setValue(Y_POS, 1), 3);
            level.setBlock(pos.above(2), this.defaultBlockState().setValue(FACING, originalFacing).setValue(Y_POS, 2), 3);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull BlockState updateShape(BlockState myState, @NotNull Direction facing, @NotNull BlockState facingState, @NotNull LevelAccessor level, @NotNull BlockPos myPos, @NotNull BlockPos pFacingPos) {
        int thisY = myState.getValue(Y_POS);
        boolean breakChain = false;

        if (facing == Direction.DOWN) {
            if (thisY == 1 && (!facingState.is(this) || facingState.getValue(Y_POS) != 0)) breakChain = true;
            if (thisY == 2 && (!facingState.is(this) || facingState.getValue(Y_POS) != 1)) breakChain = true;
        }

        if (facing == Direction.UP) {
            if (thisY == 0 && (!facingState.is(this) || facingState.getValue(Y_POS) != 1)) breakChain = true;
            if (thisY == 1 && (!facingState.is(this) || facingState.getValue(Y_POS) != 2)) breakChain = true;
        }

        if (breakChain) {
            level.levelEvent(2001, myPos, Block.getId(Blocks.STONE.defaultBlockState()));
            return Blocks.AIR.defaultBlockState();
        }

        return super.updateShape(myState, facing, facingState, level, myPos, pFacingPos);
    }

    @Override
    public void playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player) {
        if (!level.isClientSide) {
            int thisY = state.getValue(Y_POS);

            if (thisY == 2) {
                BlockPos midPos = pos.below();
                if (level.getBlockState(midPos).is(this)) {
                    level.setBlock(midPos, Blocks.AIR.defaultBlockState(), 35);
                }
            }
            else if (thisY == 1) {
                BlockPos basePos = pos.below();
                if (level.getBlockState(basePos).is(this)) {
                    level.setBlock(basePos, Blocks.AIR.defaultBlockState(), 35);
                }
                BlockPos topPos = pos.above();
                if (level.getBlockState(topPos).is(this)) {
                    level.setBlock(topPos, Blocks.AIR.defaultBlockState(), 35);
                }
            }
            else if (thisY == 0) {
                BlockPos midPos = pos.above();
                if (level.getBlockState(midPos).is(this)) {
                    level.setBlock(midPos, Blocks.AIR.defaultBlockState(), 35);
                }
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return ModBlockEntities.KNOWLEDGE_IDOL.get().create(pos, state);
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        if (level.isClientSide) {
            ClientAccess.openPlayerEXScreen();
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, Y_POS);
    }

    private static class ClientAccess {
        private static void openPlayerEXScreen() {
            try {
                Class<?> screenClass = Class.forName("com.bibireden.playerex.ui.PlayerEXScreen");
                Object screenInstance = screenClass.getDeclaredConstructor().newInstance();
                try {
                    java.lang.reflect.Method setScreenMethod = net.minecraft.client.Minecraft.getInstance()
                            .getClass()
                            .getMethod("setScreen", net.minecraft.client.gui.screens.Screen.class);
                    setScreenMethod.invoke(net.minecraft.client.Minecraft.getInstance(), screenInstance);
                } catch (NoSuchMethodException e) {
                    java.lang.reflect.Method setScreenMoj = net.minecraft.client.Minecraft.getInstance()
                            .getClass()
                            .getMethod("m_91152_", net.minecraft.client.gui.screens.Screen.class);
                    setScreenMoj.invoke(net.minecraft.client.Minecraft.getInstance(), screenInstance);
                }
            } catch (Exception e) {
                FantasiaCore.LOGGER.error("[KnowledgeIdol] Error opening PlayerEX screen:", e);
            }
        }
    }
}