package arcane_andre.fantasia_core.client.compat;

import arcane_andre.fantasia_core.mixin.client.AstrocraftPlanetManagerAccessor;
import mod.lwhrvw.astrocraft.SkyRenderer;
import mod.lwhrvw.astrocraft.planets.Body;
import mod.lwhrvw.astrocraft.planets.PlanetManager;
import mod.lwhrvw.astrocraft.planets.StarBody;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class AstrocraftClouds {

    public static Halo halo() {
        StarBody sun = AstrocraftPlanetManagerAccessor.fantasia$getSun();
        Body observer = AstrocraftPlanetManagerAccessor.fantasia$getObserver();
        if (sun == null || observer == null || SkyRenderer.getEquatorialMatrix() == null
                || SkyRenderer.getHorizontalMatrix() == null) {
            return null;
        }
        Matrix4f base = new Matrix4f(SkyRenderer.getHorizontalMatrix()).invert()
                .mul(SkyRenderer.getEquatorialMatrix());
        Vector3f axis = base.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F)).normalize();
        double time = PlanetManager.getPlanetTime();
        Vector3f direction = direction(base, sun.getAngularPosition(observer, time));
        if (direction.y < 0.0F) {
            Body moon = sun.findChild("earth.moon");
            if (moon != null) {
                Vector3f moonDirection = direction(base, moon.getAngularPosition(observer, time));
                if (moonDirection.y > 0.0F) {
                    direction = moonDirection.negate();
                }
            }
        }
        return new Halo(direction, axis);
    }

    private static Vector3f direction(Matrix4f base, Vector3d angles) {
        Matrix4f matrix = new Matrix4f(base)
                .rotateX((float) Math.toRadians(-180.0 - angles.x))
                .rotateZ((float) Math.toRadians(-angles.y));
        return matrix.transformDirection(new Vector3f(0.0F, -1.0F, 0.0F)).normalize();
    }

    public record Halo(Vector3f direction, Vector3f axis) {
    }
}
