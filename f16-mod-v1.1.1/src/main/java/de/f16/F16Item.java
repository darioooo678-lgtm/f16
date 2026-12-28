package de.f16;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class F16Item extends Item {
    public F16Item(Properties p) { super(p); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide()) {
            F16Entity jet = F16Mod.JET.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            if (jet == null) return InteractionResult.FAIL;
            BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
            float yaw = ctx.getPlayer() == null ? 0 : ctx.getPlayer().getYRot();
            jet.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0);
            level.addFreshEntity(jet);
            ctx.getItemInHand().consume(1, ctx.getPlayer());
        }
        return InteractionResult.SUCCESS;
    }
}
