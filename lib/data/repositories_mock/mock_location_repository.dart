import '../../core/utils/result.dart';
import '../mock/mock_database.dart';
import '../models/location_zone.dart';
import '../repositories/location_repository.dart';
import 'mock_delay.dart';

class MockLocationRepository implements LocationRepository {
  MockLocationRepository(this._db);
  final MockDatabase _db;

  @override
  Future<List<LocationZone>> all() async {
    await serverDelay();
    return List.unmodifiable(_db.locations);
  }

  @override
  Future<Result<LocationZone>> byId(String id) async {
    await serverDelay();
    for (final l in _db.locations) {
      if (l.id == id) return Ok(l);
    }
    return Err('Local "$id" não encontrado.');
  }

  @override
  Future<LocationZone> add(LocationZone zone) async {
    await serverDelay();
    _db.locations.add(zone);
    return zone;
  }

  @override
  Future<void> remove(String id) async {
    await serverDelay();
    _db.locations.removeWhere((l) => l.id == id);
  }
}
