import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/gk_text_field.dart';
import '../../../../data/models/location_zone.dart';
import '../../../../data/repositories/location_repository.dart';

/// L3 · Registar local (F8).
class RegistarLocalScreen extends StatefulWidget {
  const RegistarLocalScreen({super.key});

  @override
  State<RegistarLocalScreen> createState() => _RegistarLocalScreenState();
}

class _RegistarLocalScreenState extends State<RegistarLocalScreen> {
  final _name = TextEditingController();
  final _lat = TextEditingController();
  final _lon = TextEditingController();
  final _radius = TextEditingController(text: '20');
  final _wifi = TextEditingController();
  LocationKind _kind = LocationKind.gps;
  bool _busy = false;
  String? _error;

  @override
  void dispose() {
    _name.dispose();
    _lat.dispose();
    _lon.dispose();
    _radius.dispose();
    _wifi.dispose();
    super.dispose();
  }

  Future<void> _save() async {
    if (_name.text.trim().isEmpty) {
      setState(() => _error = 'Indique o nome do local.');
      return;
    }
    if (_kind == LocationKind.gps) {
      final lat = double.tryParse(_lat.text.replaceAll(',', '.'));
      final lon = double.tryParse(_lon.text.replaceAll(',', '.'));
      final rad = int.tryParse(_radius.text);
      if (lat == null || lon == null || rad == null) {
        setState(() => _error = 'Preencha latitude, longitude e raio válidos.');
        return;
      }
    } else if (_wifi.text.trim().isEmpty) {
      setState(() => _error = 'Indique pelo menos um SSID/ID de Wi-Fi/BLE.');
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    final id = 'loc-${DateTime.now().millisecondsSinceEpoch}';
    final zone = _kind == LocationKind.gps
        ? LocationZone(
            id: id,
            name: _name.text.trim(),
            kind: LocationKind.gps,
            latitude: double.parse(_lat.text.replaceAll(',', '.')),
            longitude: double.parse(_lon.text.replaceAll(',', '.')),
            radiusMeters: int.parse(_radius.text),
          )
        : LocationZone(
            id: id,
            name: _name.text.trim(),
            kind: LocationKind.wifiBle,
            wifiIds: _wifi.text.split(',').map((s) => s.trim()).where((s) => s.isNotEmpty).toList(),
          );
    await sl.get<LocationRepository>().add(zone);
    if (!mounted) return;
    setState(() => _busy = false);
    ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Local registado.')));
    Navigator.of(context).maybePop();
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Registar local', subtitle: 'F8'),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          GkTextField(label: 'Nome do local', hint: 'Ex.: Laboratório de Redes', controller: _name, icon: Icons.place_outlined),
          const SizedBox(height: 16),
          Text('Tipo de coordenada', style: AppType.label),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(child: _KindChip(label: 'GPS', selected: _kind == LocationKind.gps, onTap: () => setState(() => _kind = LocationKind.gps))),
              const SizedBox(width: 8),
              Expanded(child: _KindChip(label: 'Wi-Fi/BLE', selected: _kind == LocationKind.wifiBle, onTap: () => setState(() => _kind = LocationKind.wifiBle))),
            ],
          ),
          const SizedBox(height: 16),
          if (_kind == LocationKind.gps) ...[
            Row(
              children: [
                Expanded(child: GkTextField(label: 'Latitude', hint: '38.7343829', controller: _lat, keyboardType: const TextInputType.numberWithOptions(decimal: true, signed: true))),
                const SizedBox(width: 12),
                Expanded(child: GkTextField(label: 'Longitude', hint: '-9.1403882', controller: _lon, keyboardType: const TextInputType.numberWithOptions(decimal: true, signed: true))),
              ],
            ),
            const SizedBox(height: 14),
            GkTextField(label: 'Raio (metros)', hint: '20', controller: _radius, keyboardType: TextInputType.number, icon: Icons.radio_button_checked_rounded),
          ] else
            GkTextField(label: 'SSIDs / IDs de BLE', hint: 'ISPTEC-EST-01, BLE-BEACON-02', controller: _wifi, icon: Icons.wifi_rounded, maxLines: 2),
          if (_error != null) ...[
            const SizedBox(height: 12),
            Text(_error!, style: AppType.caption.copyWith(color: AppColors.danger, fontWeight: FontWeight.w600)),
          ],
          const SizedBox(height: 20),
          GkButton(label: _busy ? 'A guardar…' : 'Guardar local', onPressed: _busy ? null : _save),
        ],
      ),
    );
  }
}

class _KindChip extends StatelessWidget {
  const _KindChip({required this.label, required this.selected, required this.onTap});
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: selected ? AppColors.primary : AppColors.surfaceAlt,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12), side: const BorderSide(color: AppColors.border)),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.symmetric(vertical: 12),
          child: Center(
            child: Text(label, style: AppType.label.copyWith(fontSize: 14, color: selected ? Colors.white : AppColors.ink)),
          ),
        ),
      ),
    );
  }
}
