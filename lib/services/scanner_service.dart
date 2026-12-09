/// Leitura de código (QR/numérico). Interface limpa — a leitura real de câmara
/// entra numa etapa posterior.
abstract interface class ScannerService {
  /// Simula uma leitura bem-sucedida, devolvendo o código lido.
  Future<String> simulateScan(String expectedCode);
}
