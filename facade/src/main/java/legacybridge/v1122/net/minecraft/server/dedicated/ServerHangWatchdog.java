package legacybridge.v1122.net.minecraft.server.dedicated;

public class ServerHangWatchdog implements Runnable {
    public void run() {
        legacybridge.facade.Stub.hit("ServerHangWatchdog.run()V");
    }
    protected ServerHangWatchdog() {}
}
