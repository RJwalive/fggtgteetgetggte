package net.rj.client.bedrock;

import net.rj.client.bedrock.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

public class BedrockModelAdapter extends Model {
    private final BedrockModel model;

    public BedrockModelAdapter(BedrockModel model, Function<ResourceLocation, RenderType> pRenderType) {
        super(pRenderType);
        this.model = model;
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        model.renderToBuffer(poseStack, buffer, packedLight, packedOverlay);
    }

    public BedrockModel getModel() {
        return model;
    }
}