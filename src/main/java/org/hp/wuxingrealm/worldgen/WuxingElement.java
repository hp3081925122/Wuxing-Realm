package org.hp.wuxingrealm.worldgen;

public enum WuxingElement {
    WOOD,
    FIRE,
    METAL,
    WATER;

    private static final WuxingElement[] VALUES = values();

    public static WuxingElement byId(int id) {
        return VALUES[id & 3];
    }
}
