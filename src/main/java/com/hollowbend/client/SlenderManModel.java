package com.hollowbend.client;

import com.hollowbend.HollowBend;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Slender Man: a very tall, thin body with a small blank head and long arms.
 * Texture layout is 64x32: the head uses the top-left block, everything else is dark cloth.
 * Model units: 16 units = 1 block, origin at the feet.
 */
public class SlenderManModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(HollowBend.id("slender_man"), "main");

    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;

    public SlenderManModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                PartPose.offset(0F, -38F, 0F));
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-2F, -16F, -1F, 4F, 16F, 2F),
                PartPose.offset(0F, -22F, 0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(32, 0).addBox(-1F, -2F, -1F, 2F, 28F, 2F),
                PartPose.offset(-2.5F, -36F, 0F));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(32, 0).addBox(-1F, -2F, -1F, 2F, 28F, 2F),
                PartPose.offset(2.5F, -36F, 0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1F, -22F, -1F, 2F, 22F, 2F),
                PartPose.offset(-1.2F, 0F, 0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1F, -22F, -1F, 2F, 22F, 2F),
                PartPose.offset(1.2F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        float t = state.ageInTicks;
        // Arms hang slightly forward and sway, as if reaching toward the viewer.
        this.rightArm.xRot = -0.35F + (float) Math.sin(t * 0.08F) * 0.06F;
        this.leftArm.xRot = -0.35F + (float) Math.sin(t * 0.08F + 1.5F) * 0.06F;
        this.rightArm.zRot = -0.12F;
        this.leftArm.zRot = 0.12F;
        this.head.xRot = (float) Math.sin(t * 0.03F) * 0.04F;
    }
}
