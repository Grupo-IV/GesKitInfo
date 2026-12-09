import 'package:flutter/foundation.dart';

import '../../../core/utils/result.dart';
import '../../../data/models/equipment.dart';
import '../../../data/repositories/equipment_repository.dart';

/// Estado da composição de um pedido (T2): a lista de equipamentos lidos pelo
/// técnico antes de registar o levantamento.
class ComporPedidoController extends ChangeNotifier {
  ComporPedidoController(this._equipments);
  final EquipmentRepository _equipments;

  final List<Equipment> _items = [];
  List<Equipment> get items => List.unmodifiable(_items);
  bool get isEmpty => _items.isEmpty;

  String? lastError;

  /// Adiciona por código (lido ou introduzido). Ignora duplicados.
  Future<void> addByCode(String code) async {
    lastError = null;
    if (_items.any((e) => e.code.toUpperCase() == code.toUpperCase())) {
      lastError = 'Equipamento já adicionado.';
      notifyListeners();
      return;
    }
    final res = await _equipments.byCode(code);
    switch (res) {
      case Ok(:final value):
        _items.add(value);
      case Err(:final message):
        lastError = message;
    }
    notifyListeners();
  }

  void remove(String code) {
    _items.removeWhere((e) => e.code == code);
    notifyListeners();
  }

  /// Resumo legível a partir dos itens (ex.: "Projector + Portátil").
  String get summary {
    if (_items.isEmpty) return 'Pedido sem equipamentos';
    final names = _items.map((e) => e.name.split(' ').first).toList();
    return names.length <= 2 ? names.join(' + ') : '${names.take(2).join(' + ')} +${names.length - 2}';
  }

  List<String> get codes => _items.map((e) => e.code).toList();
}
