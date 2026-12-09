import 'p2p_service.dart';

/// Descoberta de pares simulada para o repasse offline (S12).
class FakeWifiDirectService implements P2pService {
  @override
  Future<List<P2pPeer>> discoverPeers() async {
    await Future<void>.delayed(const Duration(milliseconds: 1200));
    return const [
      P2pPeer(name: 'Carlos Silva', device: 'Pixel-7 • Wi-Fi Direct'),
      P2pPeer(name: 'Mariana Lopes', device: 'Galaxy-A54 • Wi-Fi Direct'),
      P2pPeer(name: 'Pedro Afonso', device: 'Redmi-Note • Wi-Fi Direct'),
    ];
  }
}
