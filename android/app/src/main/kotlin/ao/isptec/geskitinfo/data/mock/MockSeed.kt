package ao.isptec.geskitinfo.data.mock

import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.EquipmentIcon
import ao.isptec.geskitinfo.data.models.HelpDelegation
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.LocationKind
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.models.Reminder
import ao.isptec.geskitinfo.data.models.ReminderLevel
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.models.TrackingEvent
import ao.isptec.geskitinfo.data.models.TrackingKind
import ao.isptec.geskitinfo.data.models.User
import ao.isptec.geskitinfo.data.models.UserRole
import java.time.LocalDateTime

/**
 * Dados codificados (hardcoded) que simulam o estado do servidor central.
 *
 * Extraídos das telas do protótipo (ver docs/mapa-de-telas.md).
 */
object MockSeed {
    private fun d(day: Int, h: Int, m: Int): LocalDateTime = LocalDateTime.of(2026, 12, day, h, m)

    // ----- Utilizadores (palavra-passe de demonstração: 1234) -----
    val ana = User("u-ana", "Ana Ramos", "ana.ramos@isptec.co.ao", "DET — Engenharia Informática", UserRole.SOLICITANTE, "1234")
    val manuel = User("u-manuel", "Manuel Lopes", "manuel.lopes@isptec.co.ao", "DTI — Tecnologias de Informação", UserRole.TECNICO, "1234")
    val carlos = User("u-carlos", "Carlos Silva", "carlos.silva@isptec.co.ao", "DET — Engenharia Electrotécnica", UserRole.SOLICITANTE, "1234")
    val mariana = User("u-mariana", "Mariana Lopes", "mariana.lopes@isptec.co.ao", "DET — Engenharia Civil", UserRole.SOLICITANTE, "1234")
    val pedro = User("u-pedro", "Pedro Afonso", "pedro.afonso@isptec.co.ao", "DCSA — Ciências Sociais Aplicadas", UserRole.SOLICITANTE, "1234")

    fun users(): List<User> = listOf(ana, manuel, carlos, mariana, pedro)

    // ----- Equipamentos -----
    fun equipments(): List<Equipment> = listOf(
        Equipment("EQ-0412", "Projector Epson Full HD", "Multimédia", "Projector Epson EB-FH06, 3500 lúmens, Full HD 1080p, com comando e bolsa.", "EPB-FH06-0412", icon = EquipmentIcon.PROJECTOR),
        Equipment("EQ-0188", "Portátil Dell + Cabo HDMI", "Informática", "Dell Latitude 5440, i5, 16 GB RAM, 512 GB SSD, carregador e cabo HDMI.", "DL-5440-0188", icon = EquipmentIcon.LAPTOP),
        Equipment("EQ-0350", "Cabo HDMI 5 m + Adaptador", "Acessórios", "Cabo HDMI 2.0 de 5 m com adaptador HDMI→USB-C.", "HDMI-5M-0350", icon = EquipmentIcon.CABLE),
        Equipment("EQ-0301", "Switch Cisco 24 portas", "Redes", "Switch gerível Cisco Catalyst 1000, 24 portas Gigabit (Kit Lab Redes).", "CSC-C1000-0301", icon = EquipmentIcon.SWITCH),
        Equipment("EQ-0305", "Router Mikrotik", "Redes", "Router Mikrotik hEX, 5 portas, para o Kit Lab Redes.", "MKT-HEX-0305", icon = EquipmentIcon.ROUTER),
        Equipment("EQ-0307", "Conjunto de cabos de rede", "Redes", "10 cabos UTP Cat6 de 2 m (Kit Lab Redes).", "UTP-CAT6-0307", icon = EquipmentIcon.ETHERNET),
        Equipment("EQ-0233", "Portátil Lenovo ThinkPad", "Informática", "Lenovo ThinkPad E14, Ryzen 5, 16 GB RAM, com carregador.", "LNV-E14-0233", icon = EquipmentIcon.LAPTOP),
    )

    // ----- Locais (F8) -----
    fun locations(): List<LocationZone> = listOf(
        LocationZone("loc-dti", "DTI Central • Bloco A", LocationKind.GPS, latitude = 38.7351200, longitude = -9.1399000, radiusMeters = 25, createdBy = "Manuel Lopes", isDti = true),
        LocationZone("loc-sala", "Sala dos Professores", LocationKind.GPS, latitude = 38.7343829, longitude = -9.1403882, radiusMeters = 20, createdBy = "Manuel Lopes"),
        LocationZone("loc-est", "Estacionamento Professores e Convidados", LocationKind.WIFI_BLE, wifiIds = listOf("ISPTEC-EST-01", "BLE-EST-BEACON-02"), createdBy = "Manuel Lopes"),
    )

    // ----- Pedidos -----
    fun requests(): List<LoanRequest> = listOf(
        // #0123 — PENDENTE / NORMAL (Ana)
        LoanRequest(
            id = "0123", requesterName = "Ana Ramos", requesterDepartment = "DET — Engenharia Informática", technicianName = "Manuel Lopes",
            equipmentCodes = listOf("EQ-0412", "EQ-0188"), summary = "Projector + Portátil", createdAt = d(8, 10, 15), dueAt = d(8, 17, 30),
            status = RequestStatus.PENDENTE, pickedUp = true,
            events = listOf(
                TrackingEvent(TrackingKind.REGISTADO, "Pedido registado", "Por Manuel Lopes no balcão do DTI", d(8, 10, 12)),
                TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "Assinado por Ana Ramos (não-repúdio)", d(8, 10, 15)),
            ),
        ),
        // #0119 — PENDENTE / ATRASADA (Ana) — Kit Lab Redes
        LoanRequest(
            id = "0119", requesterName = "Ana Ramos", requesterDepartment = "DET — Engenharia Informática", technicianName = "Manuel Lopes",
            equipmentCodes = listOf("EQ-0301", "EQ-0305", "EQ-0307"), summary = "Kit Lab Redes", createdAt = d(4, 9, 0), dueAt = d(6, 17, 0),
            status = RequestStatus.PENDENTE, pickedUp = true,
            events = listOf(
                TrackingEvent(TrackingKind.REGISTADO, "Pedido registado", "Por Manuel Lopes no balcão do DTI", d(4, 8, 58)),
                TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "Assinado por Ana Ramos", d(4, 9, 0)),
            ),
        ),
        // #0121 — PENDENTE (técnico em nome próprio)
        LoanRequest(
            id = "0121", requesterName = "Manuel Lopes", requesterDepartment = "DTI — Tecnologias de Informação", technicianName = "Manuel Lopes",
            equipmentCodes = listOf("EQ-0350"), summary = "Cabo HDMI + Adaptador", createdAt = d(7, 14, 20), dueAt = d(9, 17, 0),
            status = RequestStatus.PENDENTE, pickedUp = true, byTechnicianOwnName = true,
            events = listOf(
                TrackingEvent(TrackingKind.REGISTADO, "Pedido registado", "Manuel Lopes em nome próprio", d(7, 14, 18)),
                TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "Em nome próprio", d(7, 14, 20)),
            ),
        ),
        // #0120 — PENDENTE (Mariana) — pediu ajuda ao Carlos (demonstração do painel do Ajudador)
        LoanRequest(
            id = "0120", requesterName = "Mariana Lopes", requesterDepartment = "DET — Engenharia Civil", technicianName = "Manuel Lopes",
            equipmentCodes = listOf("EQ-0233"), summary = "Portátil Lenovo", createdAt = d(7, 9, 40), dueAt = d(8, 17, 0),
            status = RequestStatus.PENDENTE, pickedUp = true,
            events = listOf(
                TrackingEvent(TrackingKind.REGISTADO, "Pedido registado", "Por Manuel Lopes no balcão do DTI", d(7, 9, 38)),
                TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "Assinado por Mariana Lopes", d(7, 9, 40)),
                TrackingEvent(TrackingKind.AJUDA, "Ajuda pedida", "Mariana Lopes pediu ajuda a Carlos Silva", d(8, 9, 30)),
            ),
        ),
        // #0112 — REPASSADO (Ana → Carlos Silva)
        LoanRequest(
            id = "0112", requesterName = "Ana Ramos", requesterDepartment = "DET — Engenharia Informática", technicianName = "Manuel Lopes",
            equipmentCodes = listOf("EQ-0412"), summary = "Projector Epson", createdAt = d(2, 11, 0), dueAt = d(5, 17, 0),
            status = RequestStatus.REPASSADO, pickedUp = true, ownerName = "Carlos Silva", transferredToName = "Carlos Silva", transferredAt = d(3, 15, 30),
            events = listOf(
                TrackingEvent(TrackingKind.REGISTADO, "Pedido registado", "Por Manuel Lopes", d(2, 10, 58)),
                TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "Assinado por Ana Ramos", d(2, 11, 0)),
                TrackingEvent(TrackingKind.REPASSADO, "Repasse concluído", "Ana Ramos → Carlos Silva (online)", d(3, 15, 30)),
            ),
        ),
        // #0104 — DEVOLVIDO (Ana)
        LoanRequest(
            id = "0104", requesterName = "Ana Ramos", requesterDepartment = "DET — Engenharia Informática", technicianName = "Manuel Lopes",
            equipmentCodes = listOf("EQ-0188"), summary = "Portátil Dell", createdAt = d(1, 9, 30), dueAt = d(3, 17, 0),
            status = RequestStatus.DEVOLVIDO, pickedUp = true, receivedBy = "Manuel Lopes", returnedAt = d(3, 16, 10),
            events = listOf(
                TrackingEvent(TrackingKind.REGISTADO, "Pedido registado", "Por Manuel Lopes", d(1, 9, 28)),
                TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "Assinado por Ana Ramos", d(1, 9, 30)),
                TrackingEvent(TrackingKind.DEVOLVIDO, "Recepção realizada", "Recebido por Manuel Lopes no DTI", d(3, 16, 10)),
            ),
        ),
        // #0098 — ARQUIVADO (repassado e já devolvido ao DTI)
        LoanRequest(
            id = "0098", requesterName = "Ana Ramos", requesterDepartment = "DET — Engenharia Informática", technicianName = "Manuel Lopes",
            equipmentCodes = listOf("EQ-0350"), summary = "Cabo HDMI + Adaptador", createdAt = d(1, 8, 0), dueAt = d(2, 17, 0),
            status = RequestStatus.ARQUIVADO, pickedUp = true, ownerName = "Mariana Lopes", transferredToName = "Mariana Lopes", transferredAt = d(1, 12, 0),
            receivedBy = "Manuel Lopes", returnedAt = d(2, 15, 0),
            events = listOf(
                TrackingEvent(TrackingKind.REGISTADO, "Pedido registado", "Por Manuel Lopes", d(1, 7, 58)),
                TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "Assinado por Ana Ramos", d(1, 8, 0)),
                TrackingEvent(TrackingKind.REPASSADO, "Repasse concluído", "Ana Ramos → Mariana Lopes (offline)", d(1, 12, 0)),
                TrackingEvent(TrackingKind.DEVOLVIDO, "Recepção realizada", "Mariana Lopes devolveu ao DTI", d(2, 15, 0)),
            ),
        ),
        // #0087 — DEVOLVIDO (técnico Manuel)
        LoanRequest(
            id = "0087", requesterName = "Manuel Lopes", requesterDepartment = "DTI — Tecnologias de Informação", technicianName = "Manuel Lopes",
            equipmentCodes = listOf("EQ-0412"), summary = "Projector Epson", createdAt = d(1, 10, 0), dueAt = d(2, 17, 0),
            status = RequestStatus.DEVOLVIDO, pickedUp = true, byTechnicianOwnName = true, receivedBy = "Manuel Lopes", returnedAt = d(2, 14, 30),
            events = listOf(
                TrackingEvent(TrackingKind.REGISTADO, "Pedido registado", "Manuel Lopes em nome próprio", d(1, 9, 58)),
                TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "Em nome próprio", d(1, 10, 0)),
                TrackingEvent(TrackingKind.DEVOLVIDO, "Recepção realizada", "Recebido no DTI", d(2, 14, 30)),
            ),
        ),
    )

    // ----- Ajuda (avançada) -----
    fun helps(): List<HelpDelegation> = listOf(
        HelpDelegation(requestId = "0120", solicitante = "Mariana Lopes", ajudador = "Carlos Silva", status = HelpStatus.PENDENTE, createdAt = d(8, 9, 30)),
    )

    // ----- Lembretes (F4) -----
    fun reminders(): List<Reminder> = listOf(
        Reminder(
            id = "rem-0119", requestId = "0119", title = "Devolução em atraso — #0119",
            message = "O prazo do Kit Lab Redes terminou a 06 Dez. Devolva o quanto antes; o DTI foi notificado por email.",
            level = ReminderLevel.ATRASADA, createdAt = d(8, 9, 0), viaEmail = true,
        ),
        Reminder(
            id = "rem-0123", requestId = "0123", title = "Está no DTI — #0123",
            message = "Tem equipamentos por devolver até hoje às 17:30. Aproveite que está no Bloco A.",
            level = ReminderLevel.INFO, createdAt = d(8, 10, 30),
        ),
        Reminder(
            id = "rem-0121", requestId = "0121", title = "Prazo amanhã — #0121",
            message = "O Cabo HDMI + Adaptador levantado em nome próprio deve voltar ao balcão até 09 Dez às 17:00.",
            level = ReminderLevel.INFO, createdAt = d(8, 10, 45),
        ),
    )
}
