package teleportcircle.client;

import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.client.renderer.texture.TextureAtlas;

public class ModParticleLayers {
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
}
