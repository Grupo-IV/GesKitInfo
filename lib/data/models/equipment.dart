import 'package:flutter/material.dart';

/// Equipamento informático sob gestão do DTI.
class Equipment {
  const Equipment({
    required this.code,
    required this.name,
    required this.category,
    this.description = '',
    this.serial = '',
    this.condition = 'Bom estado',
    this.icon = Icons.devices_other_outlined,
  });

  /// Código de identificação (ex.: "EQ-0412").
  final String code;
  final String name;
  final String category;
  final String description;
  final String serial;
  final String condition;
  final IconData icon;
}
