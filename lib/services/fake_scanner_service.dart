import 'scanner_service.dart';

/// Scanner simulado: devolve o código esperado após um breve atraso (como se
/// tivesse lido o QR/código numérico).
class FakeScannerService implements ScannerService {
  @override
  Future<String> simulateScan(String expectedCode) async {
    await Future<void>.delayed(const Duration(milliseconds: 600));
    return expectedCode;
  }
}
