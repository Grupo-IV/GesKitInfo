/// Um par descoberto na rede sem infraestrutura (Wi-Fi Direct).
class P2pPeer {
  const P2pPeer({required this.name, required this.device});
  final String name;
  final String device;
}

/// Descoberta de pares por Wi-Fi Direct (F5 offline). Interface limpa; o
/// Termite/Wi-Fi Direct real entra na Etapa 4.
abstract interface class P2pService {
  Future<List<P2pPeer>> discoverPeers();
}
