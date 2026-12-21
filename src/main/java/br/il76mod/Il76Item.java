package br.il76mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class Il76Item extends Item {
    public Il76Item(Properties props) { super(props); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
            Il76Entity plane = new Il76Entity(Il76Mod.IL76.get(), level);
            float yaw = ctx.getPlayer() != null ? ctx.getPlayer().getYRot() : 0F;
            plane.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0F);
            level.addFreshEntity(plane);
            if (ctx.getPlayer() != null && !ctx.getPlayer().getAbilities().instabuild) {
                ctx.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
