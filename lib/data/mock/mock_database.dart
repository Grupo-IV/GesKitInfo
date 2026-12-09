import '../models/equipment.dart';
import '../models/help_delegation.dart';
import '../models/loan_request.dart';
import '../models/location_zone.dart';
import '../models/reminder.dart';
import '../models/transfer.dart';
import '../models/user.dart';
import 'mock_seed.dart';

/// Base de dados em memória que simula o servidor central.
///
/// Guardada num único sítio; os ecrãs nunca lhe acedem directamente — passam
/// sempre pelos repositórios (interfaces).
class MockDatabase {
  MockDatabase() {
    reset();
  }

  late List<User> users;
  late List<Equipment> equipments;
  late List<LocationZone> locations;
  late Map<String, LoanRequest> requests;
  late List<Reminder> reminders;
  late Map<String, Transfer> transfers;
  late Map<String, HelpDelegation> helps;

  int _requestCounter = 123;

  /// Repõe os dados de origem (usado pelo painel de simulação).
  void reset() {
    users = List.of(MockSeed.users());
    equipments = List.of(MockSeed.equipments());
    locations = List.of(MockSeed.locations());
    requests = {for (final r in MockSeed.requests()) r.id: r};
    reminders = List.of(MockSeed.reminders());
    transfers = {};
    helps = {};
    _requestCounter = 123;
  }

  // ----- Equipamentos -----
  Equipment? equipmentByCode(String code) {
    final c = code.toUpperCase().trim();
    for (final e in equipments) {
      if (e.code.toUpperCase() == c) return e;
    }
    return null;
  }

  // ----- Pedidos -----
  LoanRequest? requestById(String id) => requests[_normalizeId(id)];

  List<LoanRequest> requestsFor(String responsibleName) => requests.values
      .where((r) => r.responsible == responsibleName || r.requesterName == responsibleName)
      .toList()
    ..sort((a, b) => b.createdAt.compareTo(a.createdAt));

  void upsertRequest(LoanRequest r) => requests[r.id] = r;

  /// Gera o próximo código de pedido (#0124, #0125, …).
  String nextRequestId() {
    _requestCounter++;
    return _requestCounter.toString().padLeft(4, '0');
  }

  static String _normalizeId(String raw) {
    var s = raw.trim();
    if (s.startsWith('#')) s = s.substring(1);
    return s.padLeft(4, '0');
  }

  // ----- Utilizadores -----
  User? userByEmail(String email) {
    final e = email.toLowerCase().trim();
    for (final u in users) {
      if (u.email.toLowerCase() == e) return u;
    }
    return null;
  }
}
