package id.growproxy.vpn

object NativeBridge {
    init { System.loadLibrary("growproxy") }
    external fun onPacketObserved(packetBytes: Int)
}
