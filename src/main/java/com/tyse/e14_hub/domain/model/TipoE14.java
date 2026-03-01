package com.tyse.e14_hub.domain.model;

public enum TipoE14 {

    SENADO, CAMARA, PRESIDENTE;

    public static TipoE14 fromE14Name(String e14Name) {
        if (e14Name == null) return null;
        String upper = e14Name.toUpperCase();
        if (upper.contains("_SEN_")) return SENADO;
        if (upper.contains("_CAM_")) return CAMARA;
        if (upper.contains("_PRE_")) return PRESIDENTE;
        return null;
    }
}
