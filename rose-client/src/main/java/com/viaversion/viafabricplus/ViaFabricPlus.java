package com.viaversion.viafabricplus;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;

public class ViaFabricPlus {
    public static ViaFabricPlus getImpl() { return new ViaFabricPlus(); }
    public ProtocolVersion getTargetVersion() { return ProtocolVersion.v1_21_4; }
}
