package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

final class PreviewTerrain implements AutoCloseable {
    private static final int RADIUS = 26;
    private static final int SECTORS = 12;
    private static final double STEP = Math.PI * 2 / SECTORS;
    private static final ByteBufferBuilder STORAGE = new ByteBufferBuilder(256 * 1024);
    private final VertexBuffer[] parts = new VertexBuffer[SECTORS + 1];
    private final boolean snow;
    private BakedModel source;
    private boolean disabled;

    PreviewTerrain(boolean snow) {
        this.snow = snow;
    }

    void draw(Matrix4f view) {
        var renderer = Minecraft.getInstance().getBlockRenderer();
        BakedModel current = renderer.getBlockModel(Blocks.GRASS_BLOCK.defaultBlockState());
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
            RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
            for (int i = 0; i < parts.length; i++) {
                if (parts[i] == null) continue;
                // 草皮始终铺满地面。镜头前方的树木和草丛不进入预览。
                if (i < SECTORS && view.m02() * Math.cos(i * STEP) + view.m22() * Math.sin(i * STEP) > .15) continue;
                parts[i].bind();
                parts[i].drawWithShader(view, RenderSystem.getProjectionMatrix(), GameRenderer.getPositionTexColorShader());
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
        var random = RandomSource.create(14462);
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState().setValue(SnowyDirtBlock.SNOWY, snow);
        BlockState sheet = Blocks.SNOW.defaultBlockState();
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                double r = Math.hypot(x, z);
                int y = r < 6 ? 0 : Math.max(0, (int) ((r - 5) * .115 + .82 * Math.cos(x * .46) + .6 * Math.sin(z * .59)));
                if (y > 0) {
                    for (int j = 0; j < y - 1; j++) terrain.put(new BlockPos(x, j, z), Blocks.DIRT.defaultBlockState());
                    terrain.put(new BlockPos(x, y - 1, z), grass);
                    if (snow) terrain.put(new BlockPos(x, y, z), sheet);
                }
                if (r < 2.6 || r > 19) continue;
                int pick = random.nextInt(100);
                if (snow) {
                    if (pick < 3) terrain.put(new BlockPos(x, y, z), Blocks.FERN.defaultBlockState());
                } else if (pick < 21) {
                    Block flower = switch (pick) {
                        case 0 -> Blocks.POPPY;
                        case 1 -> Blocks.CORNFLOWER;
                        case 2 -> Blocks.DANDELION;
                        case 3 -> Blocks.OXEYE_DAISY;
                        default -> Blocks.SHORT_GRASS;
                    };
                    terrain.put(new BlockPos(x, y, z), flower.defaultBlockState());
                }
            }
        }
        for (int i = 0; i < SECTORS; i++) {
            double a = i * STEP;
            double r = i % 2 == 0 ? 10 : 17;
            tree(terrain, (int) Math.round(r * Math.cos(a)), (int) Math.round(r * Math.sin(a)), i % 3 == 1);
        }
        try {
            var builder = begin();
            var floor = snow ? Blocks.SNOW_BLOCK.defaultBlockState() : grass;
            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    emit(builder, floor, new BlockPos(x, -1, z), Direction.UP, random, 0);
                }
            }
            upload(builder, SECTORS);
            for (int i = 0; i < SECTORS; i++) {
                builder = begin();
                for (var entry : terrain.entrySet()) {
                    BlockPos pos = entry.getKey();
                    int sector = (int) Math.round(Math.atan2(pos.getZ(), pos.getX()) / STEP);
                    if (Math.floorMod(sector, SECTORS) != i) continue;
                    BlockState state = entry.getValue();
                    for (Direction direction : Direction.values()) {
                        var neighbor = terrain.get(pos.relative(direction));
                        if (direction == Direction.DOWN && pos.getY() == 0) continue;
                        if (neighbor != null && (neighbor.is(Blocks.DIRT) || neighbor.is(Blocks.GRASS_BLOCK)
                                || neighbor.is(Blocks.OAK_LOG) || neighbor.is(Blocks.BIRCH_LOG)
                                || neighbor.is(Blocks.SPRUCE_LOG))) continue;
                        emit(builder, state, pos, direction, random, snow ? -.125f : 0);
                    }
                    emit(builder, state, pos, null, random, snow ? -.125f : 0);
                }
                upload(builder, i);
            }
        } finally {
            STORAGE.clear();
        }
    }

    private void tree(Map<BlockPos, BlockState> blocks, int x, int z, boolean birch) {
        var trunk = (snow ? Blocks.SPRUCE_LOG : birch ? Blocks.BIRCH_LOG : Blocks.OAK_LOG).defaultBlockState();
        var leaves = (snow ? Blocks.SPRUCE_LEAVES : birch ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES).defaultBlockState();
        int ground = 0;
        for (int y = 0; y <= 4; y++) {
            var state = blocks.get(new BlockPos(x, y, z));
            if (state != null && state.is(Blocks.GRASS_BLOCK)) ground = y + 1;
        }
        int[] radii = snow ? new int[]{2, 1, 2, 1, 1, 0} : new int[]{2, 2, 1, 1};
        for (int j = 0; j < radii.length; j++) {
            int radius = radii[j];
            for (int i = -radius; i <= radius; i++) {
                for (int k = -radius; k <= radius; k++) {
                    if (radius > 0 && Math.abs(i) == radius && Math.abs(k) == radius) continue;
                    var pos = new BlockPos(x + i, ground + j + 2, z + k);
                    blocks.put(pos, leaves);
                    if (snow) blocks.put(pos.above(), Blocks.SNOW.defaultBlockState());
                }
            }
        }
        for (int y = 0; y < (snow ? 5 : 4); y++) blocks.put(new BlockPos(x, ground + y, z), trunk);
    }

    private static BufferBuilder begin() {
        return new BufferBuilder(STORAGE, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
    }

    private void upload(BufferBuilder builder, int i) {
        var data = builder.build();
        if (data == null) return;
        var buffer = parts[i] = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(data);
    }

    private static void emit(BufferBuilder builder, BlockState state, BlockPos pos, Direction side, RandomSource random, float lift) {
        var client = Minecraft.getInstance();
        var model = client.getBlockRenderer().getBlockModel(state);
        random.setSeed(state.getSeed(pos));
        for (BakedQuad quad : model.getQuads(state, side, random)) {
            int rgb = 0xFFFFFF;
            if (quad.isTinted()) {
                if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.SHORT_GRASS)) rgb = GrassColor.get(.8, .4);
                else if (state.is(Blocks.OAK_LEAVES)) rgb = FoliageColor.get(.8, .4);
                else rgb = client.getBlockColors().getColor(state, null, null, quad.getTintIndex());
            }
            float shade = quad.isShade() ? switch (quad.getDirection().getAxis()) {
                case X -> .71f;
                case Z -> .84f;
                case Y -> quad.getDirection() == Direction.UP ? 1 : .58f;
            } : 1;
            int[] vertices = quad.getVertices();
            int stride = vertices.length / 4;
            if (stride < 6) continue;
            for (int i = 0; i < 4 * stride; i += stride) {
                float x = Float.intBitsToFloat(vertices[i]) + pos.getX() - .5f;
                float y = Float.intBitsToFloat(vertices[i + 1]) + pos.getY() + lift;
                float z = Float.intBitsToFloat(vertices[i + 2]) + pos.getZ() - .5f;
                float u = Float.intBitsToFloat(vertices[i + 4]);
                float v = Float.intBitsToFloat(vertices[i + 5]);
                builder.addVertex(x, y, z).setUv(u, v)
                       .setColor((int) ((rgb >> 16 & 255) * shade), (int) ((rgb >> 8 & 255) * shade), (int) ((rgb & 255) * shade), 255);
            }
        }
    }
}
