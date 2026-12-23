package com.mysticscrolls.proxy;

import com.mysticscrolls.network.PacketBeam;
import com.mysticscrolls.network.PacketSync;

public class CommonProxy {
    public void preInit() {}
    public void init() {}
    public void handleSync(PacketSync message) {}
    public void handleBeam(PacketBeam message) {}
}
