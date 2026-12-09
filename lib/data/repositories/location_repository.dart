import '../../core/utils/result.dart';
import '../models/location_zone.dart';

/// Locais do ISPTEC (F8).
abstract interface class LocationRepository {
  Future<List<LocationZone>> all();
  Future<Result<LocationZone>> byId(String id);
  Future<LocationZone> add(LocationZone zone);
  Future<void> remove(String id);
}
