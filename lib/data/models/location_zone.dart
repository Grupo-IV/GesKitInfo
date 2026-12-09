/// Tipo de coordenada de um local (F8).
enum LocationKind { gps, wifiBle }

/// Local registado pelos técnicos do DTI.
///
/// Um local associa um nome legível a um conjunto geográfico, expresso como
/// coordenadas GPS (lat/lon/raio) **ou** uma lista de IDs de Wi-Fi/BLE.
class LocationZone {
  const LocationZone({
    required this.id,
    required this.name,
    required this.kind,
    this.latitude,
    this.longitude,
    this.radiusMeters,
    this.wifiIds = const [],
    this.createdBy = 'DTI',
    this.isDti = false,
  });

  final String id;
  final String name;
  final LocationKind kind;

  // GPS
  final double? latitude;
  final double? longitude;
  final int? radiusMeters;

  // Wi-Fi/BLE
  final List<String> wifiIds;

  final String createdBy;

  /// É o balcão do DTI (onde se levanta/devolve).
  final bool isDti;

  String get coordinatesLabel => switch (kind) {
        LocationKind.gps =>
          '${latitude?.toStringAsFixed(7)}, ${longitude?.toStringAsFixed(7)} • raio $radiusMeters m',
        LocationKind.wifiBle => wifiIds.join(' • '),
      };
}
