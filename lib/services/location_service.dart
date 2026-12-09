/// Localização do dispositivo (GPS/SSID/beacon). Interface limpa, pronta para a
/// implementação real (GPS/Wi-Fi) nas etapas seguintes.
abstract interface class LocationService {
  /// Rótulo do local detectado (ex.: "DTI • Bloco A (Wi-Fi)").
  String currentLabel();

  /// Está num local registado do ISPTEC?
  bool get isInsideIsptec;

  /// Está no balcão do DTI (onde se levanta/devolve)?
  bool get isAtDti;
}
