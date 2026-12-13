package org.hp.wuxingrealm.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// 坐标相对剑台底面中心。剑尖初始朝下，倾角转到九十度时沿水平方向。
public record BladePose(Vec3 center, float yaw, float tilt) {
    public static final float PIVOT_Y = 25.0F / 16.0F;
    static final double TIP = 19.7 / 16.0;
    static final double POMMEL = 19.25 / 16.0;
    static final BladePose REST = new BladePose(new Vec3(0, PIVOT_Y, 0), 0, 0);
    static final Vec3 READY = new Vec3(0, 2.18, 0);

    static BladePose aimAt(Vec3 relativePosition) {
        Vec3 delta = relativePosition.subtract(READY);
        float yaw = (float) Math.toDegrees(Math.atan2(delta.x, delta.z));
        float tilt = (float) Math.toDegrees(Math.atan2(delta.horizontalDistance(), -delta.y));
        return new BladePose(READY, yaw, tilt);
    }

    Vec3 direction() {
        double heading = Math.toRadians(yaw);
        double angle = Math.toRadians(tilt);
        return new Vec3(Math.sin(heading) * Math.sin(angle), -Math.cos(angle), Math.cos(heading) * Math.sin(angle));
    }

    BladePose interpolate(BladePose next, float progress) {
        if (this == next || progress <= 0) return this;
        if (progress >= 1) return next;
        return new BladePose(center.lerp(next.center, progress),
                Mth.rotLerp(progress, yaw, next.yaw), Mth.lerp(progress, tilt, next.tilt));
    }
}
