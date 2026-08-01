package com.slimer37.superbeacons.block.beacons.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.slimer37.superbeacons.SuperBeacons;
import com.slimer37.superbeacons.block.beacons.SuperBeaconBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

import static com.slimer37.superbeacons.SuperBeacons.id;

public class SuperBeaconRenderer implements BlockEntityRenderer<SuperBeaconBlockEntity> {
    public static final ResourceLocation BEAM_LOCATION = id("textures/entity/beam.png");
    public static final ResourceLocation BEACON_CORE_LOCATION = id("textures/block/kilo_beacon_core.png");
    public static final int MAX_RENDER_Y = 1024;
    public static final int SEGMENT_RESOLUTION = 2;
    public static final float SLANT_PROPORTION = 0.5f;
    public static final float WAVE_FREQUENCY = -0.5f;
    public static final float WAVE_OFFSET = 1f;
    public static final float WAVE_AMPLITUDE = 0.03f;
    public static final float WAVE_RENDER_DISTANCE = 25f;

    public void render(SuperBeaconBlockEntity blockEntity,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight,
                       int packedOverlay) {
        Vec3 pos = Minecraft.getInstance().player.position();
        List<SuperBeaconBlockEntity.BeaconBeamSection> list = blockEntity.getBeamSections();

        boolean isActive = !list.isEmpty();
        boolean hasCore = blockEntity.getBlockState().getValue(SuperBeaconBlock.HAS_CORE);

        if (!hasCore) return;

        VertexConsumer coreConsumer = bufferSource.getBuffer(RenderType.entitySolid(BEACON_CORE_LOCATION));
        float uvMin = 1f / 8f;
        float uvMax = 1f - uvMin;

        long gameTime = blockEntity.getLevel().getGameTime();
        float modTime = Math.floorMod(gameTime, 200) + partialTick;

        poseStack.pushPose();
        poseStack.translate(0.5f, 0f, 0.5f);

        if (isActive) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-modTime * 2.25F * 2f - 45.0F));
        }

        float offset = 3f / 16f;
        poseStack.translate(0f, offset + 5.5f / 16f, 0f);
        renderCube(poseStack.last(), coreConsumer, 0xFFFFFFFF, new Vector3f(10f, 11f, 10f).div(16f), packedLight, uvMin, uvMax - 1 / 16f, uvMin, uvMax);
        poseStack.popPose();

        if (isActive) {

            // Beam
            renderBeaconBeam(poseStack, bufferSource, BEAM_LOCATION, partialTick, 1.0F, gameTime, list, Mth.sqrt(2) * 0.1F, pos);

            // Glow
            int height = -1;
            poseStack.pushPose();
            poseStack.translate(0.5, 0.0, 0.5);
            VertexConsumer consumer = bufferSource.getBuffer(RenderType.beaconBeam(BEAM_LOCATION, true));
            for (int i = 0; i < list.size(); i++) {
                SuperBeaconBlockEntity.BeaconBeamSection section = list.get(i);
                int top = height + ((i == list.size() - 1) ? MAX_RENDER_Y : section.getHeight());
                float v2 = Mth.frac(-modTime * 0.2F - Mth.floor(-modTime * 0.1F)) - 1.0F;
                float v1 = top + v2;
                PoseStack.Pose pose = poseStack.last();
                renderTubeFromRadius(pose, consumer, FastColor.ARGB32.color(32, section.getColor()), height, top, 0.25f, 0f, 1f, v1, v2, 0xF00F0);
                height = top;
            }
            poseStack.popPose();
        }
    }

    private static int getColorAtHeight(
            List<SuperBeaconBlockEntity.BeaconBeamSection> list,
            int height) {
        SuperBeaconBlockEntity.BeaconBeamSection currentSection = list.getFirst();
        height++;

        for (SuperBeaconBlockEntity.BeaconBeamSection section : list) {
            currentSection = section;
            height -= section.getHeight();

            if (height < 0) {
                break;
            }
        }

        return currentSection.getColor();
    }

    public static void renderBeaconBeam(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            ResourceLocation beamLocation,
            float partialTick,
            float textureScale,
            long gameTime,
            List<SuperBeaconBlockEntity.BeaconBeamSection> list,
            float beamRadius,
            Vec3 playerPos
    ) {
        int top = MAX_RENDER_Y;
        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        float modTime = Math.floorMod(gameTime, 200) + partialTick;
        poseStack.mulPose(Axis.YP.rotationDegrees(modTime * 2.25F - 45.0F));
        float v2 = Mth.frac(-modTime * 0.2F - Mth.floor(-modTime * 0.1F)) - 1.0F;
        float v1 = top * textureScale * (0.5F / beamRadius) + v2;
        renderWavyTube(
                poseStack,
                bufferSource.getBuffer(RenderType.beaconBeam(beamLocation, false)),
                list,
                0,
                top,
                beamRadius,
                0.0F,
                1.0F,
                v1,
                v2,
                modTime / 20f
        );
        poseStack.popPose();
    }

    private static void renderCube(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            int color,
            Vector3f size,
            int light,
            float minU,
            float maxU,
            float minV,
            float maxV) {
        Vector3f min = new Vector3f(size).mul(-0.5f);
        Vector3f max = new Vector3f(size).mul(0.5f);
        // top
        renderQuadHorizontal(pose, consumer, color, max.y, max.x, min.z, min.x, max.z, minU, maxU, minV, maxV, light);
        // bottom
        renderQuadHorizontal(pose, consumer, color, min.y, min.x, min.z, max.x, max.z, minU, maxU, minV, maxV, light);
        // sides
        renderQuad(pose, consumer, color, min.y, max.y, min.x, min.z, min.x, max.z, minU, maxU, minV, maxV, light);
        renderQuad(pose, consumer, color, min.y, max.y, max.x, max.z, max.x, min.z, minU, maxU, minV, maxV, light);
        renderQuad(pose, consumer, color, min.y, max.y, max.x, min.z, min.x, min.z, minU, maxU, minV, maxV, light);
        renderQuad(pose, consumer, color, min.y, max.y, min.x, max.z, max.x, max.z, minU, maxU, minV, maxV, light);
    }

    private static void renderWavyTube(
            PoseStack poseStack,
            VertexConsumer consumer,
            List<SuperBeaconBlockEntity.BeaconBeamSection> list,
            int minY,
            int maxY,
            float radius,
            float minU,
            float maxU,
            float minV,
            float maxV,
            float waveTime
    ) {
        // TODO: optimize to only split segments within some radius of the player (128?)
        PoseStack.Pose pose = poseStack.last();
        int height = Mth.abs(maxY - minY);
        int numSegments = SEGMENT_RESOLUTION * height;

        float previousRadius = 0f;
        int previousColor = 0;
        float lastSegmentEnd = 0f;

        float segmentHeight = (float) height / numSegments;

        for (int i = 0; i < numSegments; i++) {
            float delta = (float) i / numSegments;
            float nextDelta = (float) (i + 1) / numSegments;
            float segmentStart = Mth.lerp(delta, minY, maxY) + segmentHeight * SLANT_PROPORTION * 0.5f;
            float segmentEnd = Mth.lerp(nextDelta, minY, maxY) - segmentHeight * SLANT_PROPORTION * 0.5f;
            float segmentMinV = Mth.lerp(delta, minV, maxV);
            float segmentMaxV = Mth.lerp(nextDelta, minV, maxV);
            float splitV = Mth.lerp(SLANT_PROPORTION, segmentMinV, segmentMaxV);

            float baseMult = Mth.clamp(segmentStart - 1f, 0f, 1f);
            float segmentRadius = radius;
            segmentRadius += Mth.sin(WAVE_FREQUENCY * (waveTime * (2f * Mth.PI)) + segmentStart * WAVE_OFFSET) * WAVE_AMPLITUDE * baseMult;
            segmentRadius += Mth.lerp(baseMult, WAVE_AMPLITUDE, 0f);

            int segmentColor = getColorAtHeight(list, Mth.floor(segmentStart));

            if (i > 0) {
                sewTubes(poseStack, consumer, segmentColor, previousColor, lastSegmentEnd, segmentStart, previousRadius, segmentRadius, minU, maxU, segmentMinV, splitV, 0xF000F0);
            }

            renderTubeFromRadius(pose, consumer, segmentColor, segmentStart, segmentEnd, segmentRadius, minU, maxU, splitV, segmentMaxV, 0xF000F0);

            previousColor = segmentColor;
            previousRadius = segmentRadius;
            lastSegmentEnd = segmentEnd;
        }
    }

    private static void renderTubeFromRadius(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            int color,
            float minY,
            float maxY,
            float radius,
            float minU,
            float maxU,
            float minV,
            float maxV,
            int light
    ) {
        renderTube(pose, consumer, color, minY, maxY, -radius, radius, radius, -radius, minU, maxU, minV, maxV, light);
    }

    private static void renderTube(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            int color,
            float minY,
            float maxY,
            float x1,
            float z1,
            float x2,
            float z2,
            float minU,
            float maxU,
            float minV,
            float maxV,
            int light
    ) {
        renderQuad(pose, consumer, color, minY, maxY, x1, z2, x1, z1, minU, maxU, minV, maxV, light);
        renderQuad(pose, consumer, color, minY, maxY, x2, z2, x1, z2, minU, maxU, minV, maxV, light);
        renderQuad(pose, consumer, color, minY, maxY, x2, z1, x2, z2, minU, maxU, minV, maxV, light);
        renderQuad(pose, consumer, color, minY, maxY, x1, z1, x2, z1, minU, maxU, minV, maxV, light);
    }

    private static void renderQuadHorizontal(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            int color,
            float y,
            float minX,
            float minZ,
            float maxX,
            float maxZ,
            float minU,
            float maxU,
            float minV,
            float maxV,
            int light
    ) {
        addVertex(pose, consumer, color, y, minX, maxZ, maxU, minV, light);
        addVertex(pose, consumer, color, y, minX, minZ, maxU, maxV, light);
        addVertex(pose, consumer, color, y, maxX, minZ, minU, maxV, light);
        addVertex(pose, consumer, color, y, maxX, maxZ, minU, minV, light);
    }

    private static void renderQuad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            int color,
            float minY,
            float maxY,
            float minX,
            float minZ,
            float maxX,
            float maxZ,
            float minU,
            float maxU,
            float minV,
            float maxV,
            int light
    ) {
        addVertex(pose, consumer, color, maxY, minX, minZ, maxU, minV, light);
        addVertex(pose, consumer, color, minY, minX, minZ, maxU, maxV, light);
        addVertex(pose, consumer, color, minY, maxX, maxZ, minU, maxV, light);
        addVertex(pose, consumer, color, maxY, maxX, maxZ, minU, minV, light);
    }

    private static void sewTubes(
            PoseStack poseStack,
            VertexConsumer consumer,
            int topColor,
            int bottomColor,
            float minY,
            float maxY,
            float bottomRadius,
            float topRadius,
            float minU,
            float maxU,
            float minV,
            float maxV,
            int light
    ) {
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(90f * i));
            PoseStack.Pose pose = poseStack.last();
            addVertex(pose, consumer, topColor, maxY, -topRadius, topRadius, minU, minV, light);
            addVertex(pose, consumer, bottomColor, minY, -bottomRadius, bottomRadius, minU, maxV, light);
            addVertex(pose, consumer, bottomColor, minY, bottomRadius, bottomRadius, maxU, maxV, light);
            addVertex(pose, consumer, topColor, maxY, topRadius, topRadius, maxU, minV, light);
            poseStack.popPose();
        }
    }

    private static void addVertex(PoseStack.Pose pose, VertexConsumer consumer, int color, float y, float x, float z, float u, float v, int light) {
        consumer.addVertex(pose, x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    public boolean shouldRenderOffScreen(SuperBeaconBlockEntity blockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    public boolean shouldRender(SuperBeaconBlockEntity blockEntity, Vec3 cameraPos) {
        return Vec3.atCenterOf(blockEntity.getBlockPos()).multiply(1.0, 0.0, 1.0).closerThan(cameraPos.multiply(1.0, 0.0, 1.0), this.getViewDistance());
    }
}
