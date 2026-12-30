package ao.isptec.geskitinfo.features.technician_order

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.summaryOf
import ao.isptec.geskitinfo.data.repositories.EquipmentRepository

/**
 * Estado da composição de um pedido (T2): os equipamentos lidos pelo técnico,
 * o solicitante escolhido e — depois de registar — o pedido ainda por levantar
 * (para "Adicionar mais equipamentos" a partir do T3 sem criar outro pedido).
 */
class ComporPedidoController(private val equipments: EquipmentRepository) {
    val items = mutableStateListOf<Equipment>()
    var solicitanteName by mutableStateOf<String?>(null)

    /** Pedido já registado e ainda não levantado, a ser alterado (T3 → T2 ou S7 → T2). */
    var pendingRequestId by mutableStateOf<String?>(null)

    /** Código visível do pedido em [pendingRequestId] (ex.: "#483920"). */
    var pendingCode by mutableStateOf<String?>(null)
        private set

    /** Equipamentos já guardados no pedido: estão reservados, mas para ele próprio. */
    private var saved: List<Equipment> = emptyList()

    /** O pedido ficou registado (ou actualizado) no servidor com os itens actuais. */
    fun markSaved(request: LoanRequest) {
        pendingRequestId = request.id
        pendingCode = request.code
        saved = items.toList()
    }

    /** Código devolvido pela leitura (C1c), a processar quando a tela voltar. */
    var scannedCode by mutableStateOf<String?>(null)

    val isEmpty: Boolean get() = items.isEmpty()
    val codes: List<String> get() = items.map { it.code }

    /** Carrega um pedido existente, ainda por levantar, para o editar (S7 → T2). */
    fun startEditing(request: LoanRequest, equipments: List<Equipment>) {
        items.clear()
        items.addAll(equipments)
        solicitanteName = request.requesterName
        markSaved(request)
    }

    /** Adiciona por código (lido ou introduzido). Devolve a mensagem de erro, se houver. */
    suspend fun addByCode(code: String): String? {
        if (items.any { it.code.equals(code.trim(), ignoreCase = true) }) return "Equipamento ${code.trim().uppercase()} já adicionado."
        saved.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }?.let {
            items.add(it)
            return null
        }
        return when (val res = equipments.byCode(code)) {
            is GkResult.Ok -> {
                items.add(res.value)
                null
            }
            is GkResult.Err -> res.message
        }
    }

    fun remove(code: String) {
        items.removeAll { it.code == code }
    }

    /** Resumo legível a partir dos itens (ex.: "Projector + Portátil" ou "Projector + Portátil +1"). */
    val summary: String get() = summaryOf(items)

    /** Próximo código de demonstração ainda não lido (para "Simular leitura"). */
    fun nextDemoCode(): String {
        val demo = listOf("EQ-0412", "EQ-0188", "EQ-0350", "EQ-0233", "EQ-0301", "EQ-0305", "EQ-0307")
        return demo.firstOrNull { c -> items.none { it.code == c } } ?: demo.first()
    }
}
