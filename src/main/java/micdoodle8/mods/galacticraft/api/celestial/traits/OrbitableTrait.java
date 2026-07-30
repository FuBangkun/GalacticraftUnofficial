package micdoodle8.mods.galacticraft.api.celestial.traits;

import lombok.Getter;
import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.nbt.NBTTagCompound;

public class OrbitableTrait implements ITrait {
    @Getter
    private OrbitType orbitType;
    @Getter
    private float relativeSize;
    @Getter
    private float relativeDistanceUnscaled;
    @Getter
    private float relativeDistanceScaled;
    @Getter
    private float relativeOrbitTime;
    @Getter
    private float phaseShift;
    @Getter
    private float ringColorR;
    @Getter
    private float ringColorG;
    @Getter
    private float ringColorB;
    private double mapPositionX;
    private double mapPositionY;
    private double mapPositionZ;

    public OrbitableTrait() {
        this.orbitType = OrbitType.CIRCULAR;
        this.relativeSize = 1.0F;
        this.relativeDistanceUnscaled = 1.0F;
        this.relativeDistanceScaled = 1.0F;
        this.relativeOrbitTime = 1.0F;
        this.ringColorR = 1.0F;
        this.ringColorG = 1.0F;
        this.ringColorB = 1.0F;
    }

    public OrbitableTrait setOrbitType(OrbitType orbitType) {
        this.orbitType = orbitType;
        return this;
    }

    public OrbitableTrait setRelativeSize(float relativeSize) {
        this.relativeSize = relativeSize;
        return this;
    }

    public OrbitableTrait setRelativeDistance(float unscaled, float scaled) {
        this.relativeDistanceUnscaled = unscaled;
        this.relativeDistanceScaled = scaled;
        return this;
    }

    public OrbitableTrait setRelativeOrbitTime(float relativeOrbitTime) {
        this.relativeOrbitTime = relativeOrbitTime;
        return this;
    }

    public OrbitableTrait setPhaseShift(float phaseShift) {
        this.phaseShift = phaseShift;
        return this;
    }

    public OrbitableTrait setRingColorRGB(float r, float g, float b) {
        this.ringColorR = r;
        this.ringColorG = g;
        this.ringColorB = b;
        return this;
    }

    public Vector3 getMapPosition() {
        return new Vector3(this.mapPositionX, this.mapPositionY, this.mapPositionZ);
    }

    public OrbitableTrait setMapPosition(Vector3 pos) {
        this.mapPositionX = pos.x;
        this.mapPositionY = pos.y;
        this.mapPositionZ = pos.z;
        return this;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("orbitType", this.orbitType.name());
        nbt.setFloat("relativeSize", this.relativeSize);
        nbt.setFloat("relativeDistanceUnscaled", this.relativeDistanceUnscaled);
        nbt.setFloat("relativeDistanceScaled", this.relativeDistanceScaled);
        nbt.setFloat("relativeOrbitTime", this.relativeOrbitTime);
        nbt.setFloat("phaseShift", this.phaseShift);
        nbt.setFloat("ringColorR", this.ringColorR);
        nbt.setFloat("ringColorG", this.ringColorG);
        nbt.setFloat("ringColorB", this.ringColorB);
        nbt.setDouble("mapPositionX", this.mapPositionX);
        nbt.setDouble("mapPositionY", this.mapPositionY);
        nbt.setDouble("mapPositionZ", this.mapPositionZ);
        return nbt;
    }

    @Override
    public void deserializeNBT(NBTTagCompound nbt) {
        try {
            this.orbitType = OrbitType.valueOf(nbt.getString("orbitType"));
        } catch (IllegalArgumentException e) {
            this.orbitType = OrbitType.CIRCULAR;
        }
        this.relativeSize = nbt.getFloat("relativeSize");
        this.relativeDistanceUnscaled = nbt.getFloat("relativeDistanceUnscaled");
        this.relativeDistanceScaled = nbt.getFloat("relativeDistanceScaled");
        this.relativeOrbitTime = nbt.getFloat("relativeOrbitTime");
        this.phaseShift = nbt.getFloat("phaseShift");
        this.ringColorR = nbt.getFloat("ringColorR");
        this.ringColorG = nbt.getFloat("ringColorG");
        this.ringColorB = nbt.getFloat("ringColorB");
        this.mapPositionX = nbt.getDouble("mapPositionX");
        this.mapPositionY = nbt.getDouble("mapPositionY");
        this.mapPositionZ = nbt.getDouble("mapPositionZ");
    }

    public enum OrbitType {
        STATIC,
        CIRCULAR,
        DYNAMIC_DRIFT
    }
}
