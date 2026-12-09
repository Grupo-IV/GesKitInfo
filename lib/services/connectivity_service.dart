/// Estado de ligação e de sessão. Interface limpa para a ligação real à rede
/// e ao servidor nas etapas seguintes.
abstract interface class ConnectivityService {
  bool get isOnline;
  bool get isSessionExpired;
}
