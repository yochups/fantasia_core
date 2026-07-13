package arcane_andre.fantasia_core.block.entity;

import arcane_andre.fantasia_core.block.KnowledgeIdolBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class KnowledgeIdolBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public KnowledgeIdolBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public AABB getRenderBoundingBox() {
        BlockState state = this.getBlockState();

        if (!state.hasProperty(KnowledgeIdolBlock.Y_POS)) {
            return super.getRenderBoundingBox();
        }

        int yOffset = state.getValue(KnowledgeIdolBlock.Y_POS);
        BlockPos currentPos = this.getBlockPos();

        return new AABB(
                currentPos.getX(),
                currentPos.getY() - yOffset,
                currentPos.getZ(),
                currentPos.getX() + 1.0D,
                currentPos.getY() - yOffset + 3.0D,
                currentPos.getZ() + 1.0D
        );
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}