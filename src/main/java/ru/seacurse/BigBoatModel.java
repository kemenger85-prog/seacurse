package ru.seacurse;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.WaterPatchModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;

/* Длинный корпус из двух секций: пиксели текстуры не растягиваются */
public class BigBoatModel extends ListModel<Boat> implements WaterPatchModel {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(SeaCurse.ID, "big_boat"), "main");

    private final ModelPart left, right, water;
    private final ImmutableList<ModelPart> parts;

    public BigBoatModel(ModelPart root) {
        left = root.getChild("left_paddle");
        right = root.getChild("right_paddle");
        water = root.getChild("water_patch");
        parts = ImmutableList.of(root.getChild("bottom"), root.getChild("back"), root.getChild("front"),
                root.getChild("side_right"), root.getChild("side_left"), left, right);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        float half = (float) Math.PI / 2F;
        root.addOrReplaceChild("bottom", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-22, -9, -3, 22, 16, 3)
                        .texOffs(0, 0).addBox(0, -9, -3, 22, 16, 3),
                PartPose.offsetAndRotation(0, 3, 1, half, 0, 0));
        root.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 19).addBox(-13, -7, -1, 18, 6, 2),
                PartPose.offsetAndRotation(-23, 4, 4, 0, half * 3, 0));
        root.addOrReplaceChild("front", CubeListBuilder.create().texOffs(0, 27).addBox(-8, -7, -1, 16, 6, 2),
                PartPose.offsetAndRotation(23, 4, 0, 0, half, 0));
        root.addOrReplaceChild("side_right", CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-22, -7, -1, 22, 6, 2)
                        .texOffs(0, 35).addBox(0, -7, -1, 22, 6, 2),
                PartPose.offsetAndRotation(0, 4, -9, 0, (float) Math.PI, 0));
        root.addOrReplaceChild("side_left", CubeListBuilder.create()
                        .texOffs(0, 43).addBox(-22, -7, -1, 22, 6, 2)
                        .texOffs(0, 43).addBox(0, -7, -1, 22, 6, 2),
                PartPose.offset(0, 4, 9));
        root.addOrReplaceChild("left_paddle", CubeListBuilder.create()
                        .texOffs(62, 0).addBox(-1, 0, -5, 2, 2, 18).addBox(-1.001F, -3, 8, 1, 6, 7),
                PartPose.offsetAndRotation(3, -5, 9, 0, 0, 0.19634955F));
        root.addOrReplaceChild("right_paddle", CubeListBuilder.create()
                        .texOffs(62, 20).addBox(-1, 0, -5, 2, 2, 18).addBox(0.001F, -3, 8, 1, 6, 7),
                PartPose.offsetAndRotation(3, -5, -9, 0, (float) Math.PI, 0.19634955F));
        root.addOrReplaceChild("water_patch", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-22, -9, -3, 44, 16, 3),
                PartPose.offsetAndRotation(0, -3, 1, half, 0, 0));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(Boat boat, float limbSwing, float amount, float age, float headYaw, float headPitch) {
        paddle(boat, 0, left, limbSwing);
        paddle(boat, 1, right, limbSwing);
    }

    private static void paddle(Boat boat, int side, ModelPart part, float limbSwing) {
        float time = boat.getRowingTime(side, limbSwing);
        part.xRot = Mth.clampedLerp(-1.0471976F, -0.2617994F, (Mth.sin(-time) + 1.0F) / 2.0F);
        part.yRot = Mth.clampedLerp(-0.7853982F, 0.7853982F, (Mth.sin(-time + 1.0F) + 1.0F) / 2.0F);
        if (side == 1) part.yRot = (float) Math.PI - part.yRot;
    }

    @Override
    public ImmutableList<ModelPart> parts() {
        return parts;
    }

    @Override
    public ModelPart waterPatch() {
        return water;
    }
}
