package teleportcircle.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class TeleportParticle extends SuspendedTownParticle {
    public final boolean isSubtractive;

    protected TeleportParticle(
            ClientLevel level, double x, double y, double z, double xa, double ya, double za, TextureAtlasSprite sprite
    ) {
        super(level, x, y, z, xa, ya, za, sprite);

        this.isSubtractive = level.getRandom().nextBoolean();

        float brightness = this.random.nextFloat();
        if (this.isSubtractive) {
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
        return this.isSubtractive ? ModParticleLayers.MULTIPLICATIVE : ModParticleLayers.ADDITIVE;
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
