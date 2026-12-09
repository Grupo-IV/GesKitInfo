import 'package:flutter/material.dart';

import '../models/equipment.dart';
import '../models/loan_request.dart';
import '../models/location_zone.dart';
import '../models/reminder.dart';
import '../models/request_status.dart';
import '../models/tracking_event.dart';
import '../models/user.dart';
import '../models/user_role.dart';

/// Dados codificados (hardcoded) que simulam o estado do servidor central.
///
/// Extraídos das telas do protótipo (ver docs/mapa-de-telas.md e §7 do prompt).
abstract final class MockSeed {
  // ----- Utilizadores -----
  static const ana = User(
    id: 'u-ana',
    name: 'Ana Ramos',
    email: 'ana.ramos@isptec.co.ao',
    department: 'DET — Engenharia Informática',
    role: UserRole.solicitante,
    password: '1234',
  );

  static const manuel = User(
    id: 'u-manuel',
    name: 'Manuel Lopes',
    email: 'manuel.lopes@isptec.co.ao',
    department: 'DTI — Tecnologias de Informação',
    role: UserRole.tecnico,
    password: '1234',
  );

  static const carlos = User(
    id: 'u-carlos',
    name: 'Carlos Silva',
    email: 'carlos.silva@isptec.co.ao',
    department: 'DET — Engenharia Electrotécnica',
    role: UserRole.solicitante,
    password: '1234',
  );

  static const mariana = User(
    id: 'u-mariana',
    name: 'Mariana Lopes',
    email: 'mariana.lopes@isptec.co.ao',
    department: 'DET — Engenharia Civil',
    role: UserRole.solicitante,
    password: '1234',
  );

  static const pedro = User(
    id: 'u-pedro',
    name: 'Pedro Afonso',
    email: 'pedro.afonso@isptec.co.ao',
    department: 'DCSA — Ciências Sociais Aplicadas',
    role: UserRole.solicitante,
    password: '1234',
  );

  static List<User> users() => const [ana, manuel, carlos, mariana, pedro];

  /// Colegas disponíveis para repasse/ajuda (sem a própria Ana).
  static List<User> colegas() => const [carlos, mariana, pedro];

  // ----- Equipamentos -----
  static List<Equipment> equipments() => const [
        Equipment(
          code: 'EQ-0412',
          name: 'Projector Epson Full HD',
          category: 'Multimédia',
          description: 'Projector Epson EB-FH06, 3500 lúmens, Full HD 1080p, com comando e bolsa.',
          serial: 'EPB-FH06-0412',
          icon: Icons.videocam_outlined,
        ),
        Equipment(
          code: 'EQ-0188',
          name: 'Portátil Dell + Cabo HDMI',
          category: 'Informática',
          description: 'Dell Latitude 5440, i5, 16 GB RAM, 512 GB SSD, carregador e cabo HDMI.',
          serial: 'DL-5440-0188',
          icon: Icons.laptop_mac_outlined,
        ),
        Equipment(
          code: 'EQ-0350',
          name: 'Cabo HDMI 5 m + Adaptador',
          category: 'Acessórios',
          description: 'Cabo HDMI 2.0 de 5 m com adaptador HDMI→USB-C.',
          serial: 'HDMI-5M-0350',
          icon: Icons.cable_outlined,
        ),
        Equipment(
          code: 'EQ-0301',
          name: 'Switch Cisco 24 portas',
          category: 'Redes',
          description: 'Switch gerível Cisco Catalyst 1000, 24 portas Gigabit (Kit Lab Redes).',
          serial: 'CSC-C1000-0301',
          icon: Icons.router_outlined,
        ),
        Equipment(
          code: 'EQ-0305',
          name: 'Router Mikrotik',
          category: 'Redes',
          description: 'Router Mikrotik hEX, 5 portas, para o Kit Lab Redes.',
          serial: 'MKT-HEX-0305',
          icon: Icons.wifi_tethering_outlined,
        ),
        Equipment(
          code: 'EQ-0307',
          name: 'Conjunto de cabos de rede',
          category: 'Redes',
          description: '10 cabos UTP Cat6 de 2 m (Kit Lab Redes).',
          serial: 'UTP-CAT6-0307',
          icon: Icons.settings_ethernet_outlined,
        ),
      ];

  // ----- Locais (F8) -----
  static List<LocationZone> locations() => const [
        LocationZone(
          id: 'loc-dti',
          name: 'DTI Central • Bloco A',
          kind: LocationKind.gps,
          latitude: 38.7351200,
          longitude: -9.1399000,
          radiusMeters: 25,
          createdBy: 'Manuel Lopes',
          isDti: true,
        ),
        LocationZone(
          id: 'loc-sala',
          name: 'Sala dos Professores',
          kind: LocationKind.gps,
          latitude: 38.7343829,
          longitude: -9.1403882,
          radiusMeters: 20,
          createdBy: 'Manuel Lopes',
        ),
        LocationZone(
          id: 'loc-est',
          name: 'Estacionamento Professores e Convidados',
          kind: LocationKind.wifiBle,
          wifiIds: ['ISPTEC-EST-01', 'BLE-EST-BEACON-02'],
          createdBy: 'Manuel Lopes',
        ),
      ];

  // ----- Pedidos -----
  static List<LoanRequest> requests() {
    DateTime d(int day, int h, int m) => DateTime(2026, 12, day, h, m);

    return [
      // #0123 — PENDENTE / NORMAL (Ana)
      LoanRequest(
        id: '0123',
        requesterName: 'Ana Ramos',
        requesterDepartment: 'DET — Engenharia Informática',
        technicianName: 'Manuel Lopes',
        equipmentCodes: const ['EQ-0412', 'EQ-0188'],
        summary: 'Projector + Portátil',
        createdAt: d(8, 10, 15),
        dueAt: d(8, 17, 30),
        status: RequestStatus.pendente,
        pickedUp: true,
        events: [
          TrackingEvent(kind: TrackingKind.registado, title: 'Pedido registado', description: 'Por Manuel Lopes no balcão do DTI', timestamp: d(8, 10, 12)),
          TrackingEvent(kind: TrackingKind.levantado, title: 'Levantamento confirmado', description: 'Assinado por Ana Ramos (não-repúdio)', timestamp: d(8, 10, 15)),
        ],
      ),
      // #0119 — PENDENTE / ATRASADA (Ana) — Kit Lab Redes
      LoanRequest(
        id: '0119',
        requesterName: 'Ana Ramos',
        requesterDepartment: 'DET — Engenharia Informática',
        technicianName: 'Manuel Lopes',
        equipmentCodes: const ['EQ-0301', 'EQ-0305', 'EQ-0307'],
        summary: 'Kit Lab Redes',
        createdAt: d(4, 9, 0),
        dueAt: d(6, 17, 0),
        status: RequestStatus.pendente,
        pickedUp: true,
        events: [
          TrackingEvent(kind: TrackingKind.registado, title: 'Pedido registado', description: 'Por Manuel Lopes no balcão do DTI', timestamp: d(4, 8, 58)),
          TrackingEvent(kind: TrackingKind.levantado, title: 'Levantamento confirmado', description: 'Assinado por Ana Ramos', timestamp: d(4, 9, 0)),
        ],
      ),
      // #0121 — PENDENTE (técnico em nome próprio)
      LoanRequest(
        id: '0121',
        requesterName: 'Manuel Lopes',
        requesterDepartment: 'DTI — Tecnologias de Informação',
        technicianName: 'Manuel Lopes',
        equipmentCodes: const ['EQ-0350'],
        summary: 'Cabo HDMI + Adaptador',
        createdAt: d(7, 14, 20),
        dueAt: d(9, 17, 0),
        status: RequestStatus.pendente,
        pickedUp: true,
        byTechnicianOwnName: true,
        events: [
          TrackingEvent(kind: TrackingKind.registado, title: 'Pedido registado', description: 'Manuel Lopes em nome próprio', timestamp: d(7, 14, 18)),
          TrackingEvent(kind: TrackingKind.levantado, title: 'Levantamento confirmado', description: 'Em nome próprio', timestamp: d(7, 14, 20)),
        ],
      ),
      // #0112 — REPASSADO (Ana → Carlos Silva)
      LoanRequest(
        id: '0112',
        requesterName: 'Ana Ramos',
        requesterDepartment: 'DET — Engenharia Informática',
        technicianName: 'Manuel Lopes',
        equipmentCodes: const ['EQ-0412'],
        summary: 'Projector Epson',
        createdAt: d(2, 11, 0),
        dueAt: d(5, 17, 0),
        status: RequestStatus.repassado,
        pickedUp: true,
        ownerName: 'Carlos Silva',
        transferredToName: 'Carlos Silva',
        transferredAt: d(3, 15, 30),
        events: [
          TrackingEvent(kind: TrackingKind.registado, title: 'Pedido registado', description: 'Por Manuel Lopes', timestamp: d(2, 10, 58)),
          TrackingEvent(kind: TrackingKind.levantado, title: 'Levantamento confirmado', description: 'Assinado por Ana Ramos', timestamp: d(2, 11, 0)),
          TrackingEvent(kind: TrackingKind.repassado, title: 'Repasse concluído', description: 'Ana Ramos → Carlos Silva (online)', timestamp: d(3, 15, 30)),
        ],
      ),
      // #0104 — DEVOLVIDO (Ana)
      LoanRequest(
        id: '0104',
        requesterName: 'Ana Ramos',
        requesterDepartment: 'DET — Engenharia Informática',
        technicianName: 'Manuel Lopes',
        equipmentCodes: const ['EQ-0188'],
        summary: 'Portátil Dell',
        createdAt: d(1, 9, 30),
        dueAt: d(3, 17, 0),
        status: RequestStatus.devolvido,
        pickedUp: true,
        receivedBy: 'Manuel Lopes',
        returnedAt: d(3, 16, 10),
        events: [
          TrackingEvent(kind: TrackingKind.registado, title: 'Pedido registado', description: 'Por Manuel Lopes', timestamp: d(1, 9, 28)),
          TrackingEvent(kind: TrackingKind.levantado, title: 'Levantamento confirmado', description: 'Assinado por Ana Ramos', timestamp: d(1, 9, 30)),
          TrackingEvent(kind: TrackingKind.devolvido, title: 'Recepção realizada', description: 'Recebido por Manuel Lopes no DTI', timestamp: d(3, 16, 10)),
        ],
      ),
      // #0098 — ARQUIVADO (repassado e já devolvido ao DTI)
      LoanRequest(
        id: '0098',
        requesterName: 'Ana Ramos',
        requesterDepartment: 'DET — Engenharia Informática',
        technicianName: 'Manuel Lopes',
        equipmentCodes: const ['EQ-0350'],
        summary: 'Cabo HDMI + Adaptador',
        createdAt: d(1, 8, 0),
        dueAt: d(2, 17, 0),
        status: RequestStatus.arquivado,
        pickedUp: true,
        ownerName: 'Mariana Lopes',
        transferredToName: 'Mariana Lopes',
        transferredAt: d(1, 12, 0),
        receivedBy: 'Manuel Lopes',
        returnedAt: d(2, 15, 0),
        events: [
          TrackingEvent(kind: TrackingKind.registado, title: 'Pedido registado', description: 'Por Manuel Lopes', timestamp: d(1, 7, 58)),
          TrackingEvent(kind: TrackingKind.levantado, title: 'Levantamento confirmado', description: 'Assinado por Ana Ramos', timestamp: d(1, 8, 0)),
          TrackingEvent(kind: TrackingKind.repassado, title: 'Repasse concluído', description: 'Ana Ramos → Mariana Lopes (offline)', timestamp: d(1, 12, 0)),
          TrackingEvent(kind: TrackingKind.devolvido, title: 'Recepção realizada', description: 'Mariana Lopes devolveu ao DTI', timestamp: d(2, 15, 0)),
        ],
      ),
      // #0087 — DEVOLVIDO (técnico Manuel)
      LoanRequest(
        id: '0087',
        requesterName: 'Manuel Lopes',
        requesterDepartment: 'DTI — Tecnologias de Informação',
        technicianName: 'Manuel Lopes',
        equipmentCodes: const ['EQ-0412'],
        summary: 'Projector Epson',
        createdAt: d(1, 10, 0),
        dueAt: d(2, 17, 0),
        status: RequestStatus.devolvido,
        pickedUp: true,
        byTechnicianOwnName: true,
        receivedBy: 'Manuel Lopes',
        returnedAt: d(2, 14, 30),
        events: [
          TrackingEvent(kind: TrackingKind.registado, title: 'Pedido registado', description: 'Manuel Lopes em nome próprio', timestamp: d(1, 9, 58)),
          TrackingEvent(kind: TrackingKind.levantado, title: 'Levantamento confirmado', description: 'Em nome próprio', timestamp: d(1, 10, 0)),
          TrackingEvent(kind: TrackingKind.devolvido, title: 'Recepção realizada', description: 'Recebido no DTI', timestamp: d(2, 14, 30)),
        ],
      ),
    ];
  }

  // ----- Lembretes (F4) -----
  static List<Reminder> reminders() {
    DateTime d(int day, int h, int m) => DateTime(2026, 12, day, h, m);
    return [
      Reminder(
        id: 'rem-0119',
        requestId: '0119',
        title: 'Devolução em atraso — #0119',
        message: 'O prazo do Kit Lab Redes terminou a 06 Dez. Devolva o quanto antes; o DTI foi notificado por email.',
        level: ReminderLevel.atrasada,
        createdAt: d(8, 9, 0),
        viaEmail: true,
      ),
      Reminder(
        id: 'rem-0123',
        requestId: '0123',
        title: 'Está no DTI — #0123',
        message: 'Tem equipamentos por devolver até hoje às 17:30. Aproveite que está no Bloco A.',
        level: ReminderLevel.info,
        createdAt: d(8, 10, 30),
      ),
    ];
  }
}
