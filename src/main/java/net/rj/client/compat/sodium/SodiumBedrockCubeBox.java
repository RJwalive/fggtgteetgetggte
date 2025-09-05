package net.rj.client.compat.sodium;

import net.rj.client.bedrock.model.BedrockCubeBox;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.client.render.vertex.VertexConsumerUtils;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class SodiumBedrockCubeBox extends BedrockCubeBox implements ISodiumVertexWriter {

    public SodiumBedrockCubeBox(float texOffX, float texOffY, float x, float y, float z,
                                float width, float height, float depth, float delta,
                                boolean mirror, float texWidth, float texHeight) {
        super(texOffX, texOffY, x, y, z, width, height, depth, delta, mirror, texWidth, texHeight);
    }

    @Override
    public void compile(PoseStack.Pose pose, Vector3f[] normals, VertexConsumer consumer,
                        int lightmap, int overlay, float r, float g, float b, float a) {
        // Try to convert to Sodium's VertexBufferWriter
        VertexBufferWriter writer = VertexConsumerUtils.convertOrLog(consumer);
        if (writer == null) {
            // Fall back to vanilla rendering if conversion fails
            super.compile(pose, normals, consumer, lightmap, overlay, r, g, b, a);
            return;
        }

        // Use Sodium fast path
        Matrix4f matrix4f = pose.pose();
        prepareVertices(matrix4f);
        prepareNormals(normals);

        // Pack color into ARGB format
        int color = ((int) (a * 255.0f) & 0xFF) << 24 |
                ((int) (r * 255.0f) & 0xFF) << 16 |
                ((int) (g * 255.0f) & 0xFF) << 8 |
                ((int) (b * 255.0f) & 0xFF);

        int vertexCount = 0;
        long ptr = SCRATCH_BUFFER;

        // Emit vertices for each face of the cube
        for (int face = 0; face < NUM_CUBE_FACES && face < NORMALS.length; face++) {
            // Check bounds to prevent array access errors
            if (face >= VERTEX_ORDER.length || face >= uvOrder.length) continue;

            // Emit quad vertices (4 vertices per face)
            for (int vertex = 0; vertex < 4; vertex++) {
                int vertexIndex = VERTEX_ORDER[face][vertex];
                int uvIndex1 = uvOrder[face][(vertex == 0 || vertex == 3) ? 1 : 0];
                int uvIndex2 = uvOrder[face][(vertex < 2) ? 2 : 3];

                // Bounds checking
                if (vertexIndex < VERTICES.length && uvIndex1 < uvs.length && uvIndex2 < uvs.length) {
                    emitVertex(ptr,
                            VERTICES[vertexIndex].x, VERTICES[vertexIndex].y, VERTICES[vertexIndex].z,
                            color, uvs[uvIndex1], uvs[uvIndex2],
                            overlay, lightmap, NORMALS[face]);
                    ptr += STRIDE;
                    vertexCount++;
                }
            }
        }

        // Flush vertices to the buffer
        if (vertexCount > 0) {
            flush(writer, vertexCount);
        }
    }
}