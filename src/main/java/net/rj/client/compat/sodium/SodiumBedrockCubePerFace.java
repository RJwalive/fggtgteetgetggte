package net.rj.client.compat.sodium;

import net.rj.client.bedrock.model.BedrockCubePerFace;
import net.rj.client.bedrock.pojo.FaceUVsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.client.render.vertex.VertexConsumerUtils;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class SodiumBedrockCubePerFace extends BedrockCubePerFace implements ISodiumVertexWriter {

    public SodiumBedrockCubePerFace(float x, float y, float z, float width, float height, float depth,
                                    float delta, float texWidth, float texHeight, FaceUVsItem faces) {
        super(x, y, z, width, height, depth, delta, texWidth, texHeight, faces);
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
            if (face >= VERTEX_ORDER.length || face >= uvs.length) continue;

            // Emit quad vertices (4 vertices per face) using per-face UVs
            for (int vertex = 0; vertex < 4; vertex++) {
                int vertexIndex = VERTEX_ORDER[face][vertex];

                // Use per-face UV coordinates
                float u, v;
                switch (vertex) {
                    case 0: u = uvs[face][1]; v = uvs[face][2]; break; // Top-right
                    case 1: u = uvs[face][0]; v = uvs[face][2]; break; // Top-left
                    case 2: u = uvs[face][0]; v = uvs[face][3]; break; // Bottom-left
                    case 3: u = uvs[face][1]; v = uvs[face][3]; break; // Bottom-right
                    default: u = 0; v = 0; break;
                }

                // Bounds checking
                if (vertexIndex < VERTICES.length) {
                    emitVertex(ptr,
                            VERTICES[vertexIndex].x, VERTICES[vertexIndex].y, VERTICES[vertexIndex].z,
                            color, u, v,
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