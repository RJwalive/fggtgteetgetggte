package net.rj.client.bedrock;

import net.rj.client.bedrock.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

@Environment(EnvType.CLIENT)
public class BedrockEntityModelAdapter<T extends Entity> extends EntityModel<T> {
    private final BedrockModel model;

    public BedrockEntityModelAdapter(BedrockModel model) {
        this.model = model;
    }

    public BedrockEntityModelAdapter(BedrockModel model, Function<ResourceLocation, RenderType> pRenderType) {
        super(pRenderType);
        this.model = model;
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        model.renderToBuffer(poseStack, buffer, packedLight, packedOverlay);
    }

    public BedrockModel getModel() {
        return model;
    }
}