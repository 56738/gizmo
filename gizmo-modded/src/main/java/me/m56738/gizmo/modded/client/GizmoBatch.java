package me.m56738.gizmo.modded.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionfc;
import org.joml.Vector3dc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Collects the quads of all gizmos in a frame.
 * <p>
 * Vanilla gizmo quads don't write depth and are only sorted by the distance to their center, which draws overlapping
 * gizmos in the wrong order. These quads write depth. They are also drawn to the vanilla glow effect, which adds an
 * outline around them.
 */
final class GizmoBatch {
    private static final RenderType QUADS = RenderType.create(
            "gizmo_quads",
            RenderSetup.nonOitBuilder(RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("gizmo", "pipeline/quads"))
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build()
            ).createRenderSetup()
    );
    // Only the alpha channel of the texture is used, it has to be opaque
    private static final RenderType GLOW = RenderTypes.outline(
            Identifier.withDefaultNamespace("textures/block/white_concrete.png"));

    /**
     * Each gizmo is moved towards the camera by this fraction of its distance relative to the previous gizmo.
     * This doesn't affect its position on the screen, but prevents z-fighting between coplanar faces of different
     * gizmos, such as axis lines which start at the same point.
     */
    private static final double DEPTH_BIAS_STEP = 1.0e-5;
    private static final int DEPTH_BIAS_LAYERS = 64;

    private final CameraRenderState camera;
    private final List<Vertex> vertices = new ArrayList<>();
    private int gizmoIndex;

    GizmoBatch(CameraRenderState camera) {
        this.camera = camera;
    }

    Quaternionfc cameraOrientation() {
        return camera.orientation;
    }

    void nextGizmo() {
        gizmoIndex++;
    }

    /**
     * Creates a vertex of the current gizmo at a world position.
     */
    Vertex vertex(Vector3dc pos, int argb) {
        double depthScale = 1.0 - (gizmoIndex % DEPTH_BIAS_LAYERS) * DEPTH_BIAS_STEP;
        return new Vertex(
                (float) ((pos.x() - camera.pos.x) * depthScale),
                (float) ((pos.y() - camera.pos.y) * depthScale),
                (float) ((pos.z() - camera.pos.z) * depthScale),
                argb);
    }

    void addQuad(Vertex a, Vertex b, Vertex c, Vertex d) {
        vertices.add(a);
        vertices.add(b);
        vertices.add(c);
        vertices.add(d);
    }

    void submit(SubmitNodeCollector collector, Consumer<SubmitNode> alwaysOnTopPhase) {
        PoseStack poseStack = new PoseStack();
        alwaysOnTopPhase.accept(new CustomFeatureRenderer.Submit(poseStack.last(), QUADS, this::render));
        collector.submitCustomGeometry(poseStack, GLOW, this::render);
    }

    private void render(PoseStack.Pose pose, VertexConsumer buffer) {
        for (Vertex vertex : vertices) {
            // The texture coordinates are only used by the glow effect
            buffer.addVertex(pose, vertex.x, vertex.y, vertex.z).setUv(0.0F, 0.0F).setColor(vertex.argb);
        }
    }

    record Vertex(float x, float y, float z, int argb) {
    }
}
