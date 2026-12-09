import 'package:flutter/material.dart';
import 'notification_service.dart';

/// Lembretes mostrados como SnackBar (simulação de notificação).
class FakeNotificationService implements NotificationService {
  @override
  void showReminder(BuildContext context, String message) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Row(
            children: [
              const Icon(Icons.notifications_active_outlined, color: Colors.white, size: 18),
              const SizedBox(width: 10),
              Expanded(child: Text(message)),
            ],
          ),
        ),
      );
  }
}
