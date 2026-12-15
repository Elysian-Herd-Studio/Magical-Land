package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SnowyBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.client.color.world.GrassColors;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

final class PreviewTerrain implements AutoCloseable {
    private static final int RADIUS = 26;
    private static final int SECTORS = 12;
    private static final double STEP = Math.PI * 2 / SECTORS;
    private static final BufferBuilder BUILDER = new BufferBuilder(256 * 1024);
    private final VertexBuffer[] parts = new VertexBuffer[SECTORS + 1];
    private final boolean snow;
    private BakedModel source;
    private boolean disabled;

    PreviewTerrain(boolean snow) {
        this.snow = snow;
    }

    void draw(Matrix4f view) {
        var renderer = MinecraftClient.getInstance().getBlockRenderManager();
        BakedModel current = renderer.getModel(Blocks.GRASS_BLOCK.getDefaultState());
        int texture = RenderSystem.getShaderTexture(0);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        try {
            if (source != current) {
                close();
                source = current;
                bake();
            }
            if (disabled) return;
            RenderSystem.enableCull();
            RenderSystem.setShaderTexture(0, PlayerScreenHandler.BLOCK_ATLAS_TEXTURE);
            for (int i = 0; i < parts.length; i++) {
                if (parts[i] == null) continue;
                // 草皮始终铺满地面。镜头前方的树木和草丛不进入预览。
                if (i < SECTORS && view.m02() * Math.cos(i * STEP) + view.m22() * Math.sin(i * STEP) > .15) continue;
                parts[i].bind();
                parts[i].draw(view, RenderSystem.getProjectionMatrix(), GameRenderer.getPositionTexColorProgram());
            }
        } finally {
            VertexBuffer.unbind();
            RenderSystem.setShaderTexture(0, texture);
            if (!cull) RenderSystem.disableCull();
            if (blend) RenderSystem.enableBlend(); else RenderSystem.disableBlend();
        }
    }

    void disable() {
        BakedModel failed = source;
        close();
        source = failed;
        disabled = true;
    }

    @Override public void close() {
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] != null) parts[i].close();
            parts[i] = null;
        }
        source = null;
        disabled = false;
    }

    private void bake() {
        Map<BlockPos, BlockState> terrain = new HashMap<>();
        var random = Random.create(14462);
        BlockState grass = Blocks.GRASS_BLOCK.getDefaultState().with(SnowyBlock.SNOWY, snow);
        BlockState sheet = Blocks.SNOW.getDefaultState();
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                double r = Math.hypot(x, z);
                int y = r < 6 ? 0 : Math.max(0, (int) ((r - 5) * .115 + .82 * Math.cos(x * .46) + .6 * Math.sin(z * .59)));
                if (y > 0) {
                    for (int j = 0; j < y - 1; j++) terrain.put(new BlockPos(x, j, z), Blocks.DIRT.getDefaultState());
                    terrain.put(new BlockPos(x, y - 1, z), grass);
                    if (snow) terrain.put(new BlockPos(x, y, z), sheet);
                }
                if (r < 2.6 || r > 19) continue;
                int pick = random.nextInt(100);
                if (snow) {
                    if (pick < 3) terrain.put(new BlockPos(x, y, z), Blocks.FERN.getDefaultState());
                } else if (pick < 21) {
                    Block flower = switch (pick) {
                        case 0 -> Blocks.POPPY;
                        case 1 -> Blocks.CORNFLOWER;
                        case 2 -> Blocks.DANDELION;
                        case 3 -> Blocks.OXEYE_DAISY;
                        default -> Blocks.GRASS;
                    };
                    terrain.put(new BlockPos(x, y, z), flower.getDefaultState());
                }
            }
        }
        for (int i = 0; i < SECTORS; i++) {
            double a = i * STEP;
            double r = i % 2 == 0 ? 10 : 17;
            tree(terrain, (int) Math.round(r * Math.cos(a)), (int) Math.round(r * Math.sin(a)), i % 3 == 1);
        }
        try {
            begin();
            var floor = snow ? Blocks.SNOW_BLOCK.getDefaultState() : grass;
            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    emit(floor, new BlockPos(x, -1, z), Direction.UP, random, 0);
                }
            }
            upload(SECTORS);
            for (int i = 0; i < SECTORS; i++) {
                begin();
                for (var entry : terrain.entrySet()) {
                    BlockPos pos = entry.getKey();
                    int sector = (int) Math.round(Math.atan2(pos.getZ(), pos.getX()) / STEP);
                    if (Math.floorMod(sector, SECTORS) != i) continue;
                    BlockState state = entry.getValue();
                    for (Direction direction : Direction.values()) {
                        var neighbor = terrain.get(pos.offset(direction));
                        if (direction == Direction.DOWN && pos.getY() == 0) continue;
                        if (neighbor != null && (neighbor.isOf(Blocks.DIRT) || neighbor.isOf(Blocks.GRASS_BLOCK)
                                || neighbor.isOf(Blocks.OAK_LOG) || neighbor.isOf(Blocks.BIRCH_LOG)
                                || neighbor.isOf(Blocks.SPRUCE_LOG))) continue;
                        emit(state, pos, direction, random, snow ? -.125f : 0);
                    }
                    emit(state, pos, null, random, snow ? -.125f : 0);
                }
                upload(i);
            }
        } finally {
            if (BUILDER.isBuilding()) {
                var unfinished = BUILDER.endNullable();
                if (unfinished != null) unfinished.release();
            }
            BUILDER.clear();
        }
    }

    private void tree(Map<BlockPos, BlockState> blocks, int x, int z, boolean birch) {
        var trunk = (snow ? Blocks.SPRUCE_LOG : birch ? Blocks.BIRCH_LOG : Blocks.OAK_LOG).getDefaultState();
        var leaves = (snow ? Blocks.SPRUCE_LEAVES : birch ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES).getDefaultState();
        int ground = 0;
        for (int y = 0; y <= 4; y++) {
            var state = blocks.get(new BlockPos(x, y, z));
            if (state != null && state.isOf(Blocks.GRASS_BLOCK)) ground = y + 1;
        }
        int[] radii = snow ? new int[]{2, 1, 2, 1, 1, 0} : new int[]{2, 2, 1, 1};
        for (int j = 0; j < radii.length; j++) {
            int radius = radii[j];
            for (int i = -radius; i <= radius; i++) {
                for (int k = -radius; k <= radius; k++) {
                    if (radius > 0 && Math.abs(i) == radius && Math.abs(k) == radius) continue;
                    var pos = new BlockPos(x + i, ground + j + 2, z + k);
                    blocks.put(pos, leaves);
                    if (snow) blocks.put(pos.up(), Blocks.SNOW.getDefaultState());
                }
            }
        }
        for (int y = 0; y < (snow ? 5 : 4); y++) blocks.put(new BlockPos(x, ground + y, z), trunk);
    }

    private static void begin() {
        BUILDER.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
    }

    private void upload(int i) {
        var buffer = parts[i] = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(BUILDER.end());
    }

    private static void emit(BlockState state, BlockPos pos, Direction side, Random random, float lift) {
        var client = MinecraftClient.getInstance();
        var model = client.getBlockRenderManager().getModel(state);
        random.setSeed(state.getRenderingSeed(pos));
        for (BakedQuad quad : model.getQuads(state, side, random)) {
            int rgb = 0xFFFFFF;
            if (quad.hasColor()) {
                if (state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.GRASS)) rgb = GrassColors.getColor(.8, .4);
                else if (state.isOf(Blocks.OAK_LEAVES)) rgb = FoliageColors.getColor(.8, .4);
                else rgb = client.getBlockColors().getColor(state, null, null, quad.getColorIndex());
            }
            float shade = quad.hasShade() ? switch (quad.getFace().getAxis()) {
                case X -> .71f;
                case Z -> .84f;
                case Y -> quad.getFace() == Direction.UP ? 1 : .58f;
            } : 1;
            int[] vertices = quad.getVertexData();
            int stride = vertices.length / 4;
            if (stride < 6) continue;
            // GUI 的纵轴向下，方块面绕序随之反转。
            for (int i = 3 * stride; i >= 0; i -= stride) {
                float x = Float.intBitsToFloat(vertices[i]) + pos.getX() - .5f;
                float y = Float.intBitsToFloat(vertices[i + 1]) + pos.getY() + lift;
                float z = Float.intBitsToFloat(vertices[i + 2]) + pos.getZ() - .5f;
                float u = Float.intBitsToFloat(vertices[i + 4]);
                float v = Float.intBitsToFloat(vertices[i + 5]);
                BUILDER.vertex(x, y, z).texture(u, v)
                       .color((int) ((rgb >> 16 & 255) * shade), (int) ((rgb >> 8 & 255) * shade), (int) ((rgb & 255) * shade), 255).next();
            }
        }
    }
}
