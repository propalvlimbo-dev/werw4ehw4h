package com.viaversion.viaversion.api.protocol.version;

public class ProtocolVersion {
    public static final ProtocolVersion v1_21_4 = new ProtocolVersion();
    public boolean olderThan(ProtocolVersion other) { return false; }
    public boolean olderThanOrEqualTo(ProtocolVersion other) { return false; }
    public boolean newerThan(ProtocolVersion other) { return false; }
    public int getVersion() { return 769; }
    public String getName() { return "1.21.4"; }
}
