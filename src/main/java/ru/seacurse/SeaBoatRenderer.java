package ru.seacurse;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class SeaBoatRenderer extends BoatRenderer {
    private final ResourceLocation texture;
    private final BlockRenderDispatcher blocks;
    private final ItemRenderer items;
    private final BigBoatModel bigModel;

    public SeaBoatRenderer(EntityRendererProvider.Context ctx, boolean chest) {
        super(ctx, chest);
        texture = new ResourceLocation("textures/entity/" + (chest ? "chest_boat" : "boat") + "/spruce.png");
        blocks = ctx.getBlockRenderDispatcher();
        items = ctx.getItemRenderer();
        bigModel = new BigBoatModel(ctx.bakeLayer(BigBoatModel.LAYER));
    }

    @Override
    public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
        if (boat instanceof SeaBoat sea && sea.isBig()) return Pair.of(texture, bigModel);
        return Pair.of(texture, super.getModelWithLocation(boat).getSecond());
    }

    @Override
    public void render(Boat boat, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(boat, yaw, partial, pose, buffer, light);

        if (!(boat instanceof SeaBoat sea) || sea.isBig()) return;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        if (sea.isFurnace()) {
            // размер как у сундука, топка смотрит вперёд
            pose.translate(-0.375, 0.2, 0.08);
            pose.scale(0.75F, 0.75F, 0.75F);
            blocks.renderSingleBlock(Blocks.FURNACE.defaultBlockState()
                            .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                            .setValue(BlockStateProperties.LIT, sea.isLit()),
                    pose, buffer, sea.isLit() ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY);
        } else {
            pose.translate(0.0, 1.0, 0.6);
            pose.scale(1.4F, 1.4F, 1.4F);
            items.renderStatic(sea.getBanner(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                    pose, buffer, sea.level(), sea.getId());
        }
        pose.popPose();
    }
}
