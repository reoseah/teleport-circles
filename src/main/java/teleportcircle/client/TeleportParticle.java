package teleportcircle.client;

import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class TeleportParticle extends SuspendedTownParticle {
    private static final ParticleRenderPipelineVariant ADDITIVE_VARIANT = ParticleRenderPipelineVariant.VALUES.add(
            new ParticleRenderPipelineVariant(
                    "teleportcircle_additive",
                    // TODO: try BlendFunction.LIGHTNING
                    new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA)),
                    DepthStencilState.DEFAULT,
                    true,
                    true
            )
    );
    public static final SingleQuadParticle.Layer ADDITIVE = new SingleQuadParticle.Layer(
            true,
            TextureAtlas.LOCATION_PARTICLES,
            stage -> RenderPipelines.particle(new RenderPipelines.ParticleParameters(ADDITIVE_VARIANT, stage))
    );

    private static final ParticleRenderPipelineVariant MULTIPLICATIVE_VARIANT = ParticleRenderPipelineVariant.VALUES.add(
            new ParticleRenderPipelineVariant(
                    "teleportcircle_subtractive",
                    new ColorTargetState(new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.ZERO, BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA)),
                    DepthStencilState.DEFAULT,
                    true,
                    true
            )
    );
    public static final SingleQuadParticle.Layer MULTIPLICATIVE = new SingleQuadParticle.Layer(
            true,
            TextureAtlas.LOCATION_PARTICLES,
            stage -> RenderPipelines.particle(new RenderPipelines.ParticleParameters(MULTIPLICATIVE_VARIANT, stage))
    );

    public final boolean multiplicative;

    protected TeleportParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, TextureAtlasSprite sprite) {
        super(level, x, y, z, xa, ya, za, sprite);

        this.multiplicative = level.getRandom().nextBoolean();

        float brightness = this.random.nextFloat();
        if (this.multiplicative) {
            this.rCol = 0.25F + brightness * 0.1F;
            this.gCol = 0.5F + 0.25F * brightness;
        } else {
            this.rCol = brightness * 0.1F;
            this.gCol = 0.25F + 0.25F * brightness;
        }
        this.bCol = 1F;

        this.quadSize = 0.2F * (this.random.nextFloat() * 0.5F + 0.5F);
        this.gravity = 0.0002F;
        this.lifetime = 100;

        this.yd = 0.02F * this.random.nextFloat();
    }

    @Override
    public Layer getLayer() {
        return this.multiplicative ? MULTIPLICATIVE : ADDITIVE;
    }

    public SingleQuadParticle.FacingCameraMode getFacingCameraMode() {
        return FacingCameraMode.LOOKAT_Y;
    }

    @Override
    public void tick() {
        super.tick();
        this.yd += 0.04 * this.gravity;
        this.yd *= this.friction;
    }

    public record Provider(SpriteSet sprite) implements ParticleProvider<SimpleParticleType> {
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random) {
            return new TeleportParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
        }
    }
}
