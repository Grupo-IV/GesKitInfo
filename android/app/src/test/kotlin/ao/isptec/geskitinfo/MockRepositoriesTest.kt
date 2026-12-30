package ao.isptec.geskitinfo

import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.data.mock.MockDatabase
import ao.isptec.geskitinfo.data.models.DeliveryStatus
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.models.TransferMode
import ao.isptec.geskitinfo.data.repositories_mock.MockAuthRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockEquipmentRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockHelpRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockRequestRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockTransferRepository
import ao.isptec.geskitinfo.data.repositories_mock.mockServerDelayMs
import ao.isptec.geskitinfo.features.technician_order.ComporPedidoController
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Regras de negócio da camada simulada (as telas confiam nelas). */
class MockRepositoriesTest {
    private lateinit var db: MockDatabase
    private lateinit var requests: MockRequestRepository
    private lateinit var transfers: MockTransferRepository
    private lateinit var helps: MockHelpRepository

    @Before
    fun setUp() {
        mockServerDelayMs = 0
        db = MockDatabase()
        requests = MockRequestRepository(db)
        transfers = MockTransferRepository(db)
        helps = MockHelpRepository(db)
    }

    @Test
    fun `0119 esta atrasada e 0123 normal no agora fixo`() {
        assertEquals(DeliveryStatus.ATRASADA, db.requestById("0119")!!.deliveryStatusAt(AppClock.now()))
        assertEquals(DeliveryStatus.NORMAL, db.requestById("#123")!!.deliveryStatusAt(AppClock.now()))
    }

    @Test
    fun `login valida email e palavra-passe`() = runBlocking {
        val auth = MockAuthRepository(db)
        assertTrue(auth.login("ana.ramos@isptec.co.ao", "1234").isOk)
        assertFalse(auth.login("ana.ramos@isptec.co.ao", "errada").isOk)
        assertFalse(auth.login("ninguem@isptec.co.ao", "1234").isOk)
    }

    @Test
    fun `levantamento so pode ser confirmado uma vez`() = runBlocking {
        val r = requests.registerNew("Ana Ramos", "DET", "Manuel Lopes", listOf("EQ-0412"), "Projector").getOrThrow()
        assertEquals("0124", r.id)
        assertTrue(requests.confirmPickup(r.id).isOk)
        assertFalse(requests.confirmPickup(r.id).isOk)
    }

    @Test
    fun `recepcao de pedido repassado arquiva e nao repete`() = runBlocking {
        val res = requests.receiveReturn("0112", "Manuel Lopes")
        assertEquals(RequestStatus.ARQUIVADO, res.valueOrNull!!.status)
        assertFalse(requests.receiveReturn("0112", "Manuel Lopes").isOk)
    }

    @Test
    fun `codigo de repasse e de uso unico`() = runBlocking {
        val t = transfers.createTransfer("0123", "Carlos Silva", TransferMode.ONLINE, "DTI").valueOrNull!!
        assertEquals("RP-0123", t.code)
        val r = transfers.confirmTransfer("rp-0123").valueOrNull!!
        assertEquals(RequestStatus.REPASSADO, r.status)
        assertEquals("Carlos Silva", r.responsible)
        assertFalse(transfers.confirmTransfer("RP-0123").isOk)
    }

    @Test
    fun `um so ajudador activo e fluxo aceitar entregar`() = runBlocking {
        assertTrue(helps.delegate("0123", "Ana Ramos", "Carlos Silva").isOk)
        assertFalse(helps.delegate("0123", "Ana Ramos", "Pedro Afonso").isOk) // máx. 1 activo
        assertFalse(helps.deliverToDti("0123", "Manuel Lopes").isOk) // ainda não aceite
        assertEquals(HelpStatus.ACEITE, helps.accept("0123").valueOrNull!!.status)
        assertEquals(RequestStatus.DEVOLVIDO, helps.deliverToDti("0123", "Manuel Lopes").valueOrNull!!.status)
        assertEquals(HelpStatus.ENTREGUE_DTI, helps.forRequest("0123")!!.status)
    }

    @Test
    fun `ajuda recusada liberta o lugar de ajudador`() = runBlocking {
        assertEquals(listOf("0120"), helps.forAjudador("Carlos Silva").map { it.requestId })
        assertTrue(helps.decline("0120").isOk)
        assertTrue(helps.delegate("0120", "Mariana Lopes", "Pedro Afonso").isOk)
    }

    @Test
    fun `nao repassa com ajuda em curso`() = runBlocking {
        helps.delegate("0119", "Ana Ramos", "Carlos Silva")
        assertFalse(transfers.createTransfer("0119", "Mariana Lopes", TransferMode.OFFLINE, "DTI").isOk)
    }

    @Test
    fun `editar pedido por levantar altera o mesmo pedido`() = runBlocking {
        val r = requests.registerNew("Carlos Silva", "DET", "Manuel Lopes", listOf("EQ-0412", "EQ-0188"), "Projector + Portátil").getOrThrow()
        val total = db.requests.size
        val c = ComporPedidoController(MockEquipmentRepository(db))
        c.startEditing(r, r.equipmentCodes.map { db.equipmentByCode(it)!! })
        assertEquals("Carlos Silva", c.solicitanteName)
        assertEquals(r.id, c.pendingRequestId)

        c.remove("EQ-0412")
        assertEquals(null, c.addByCode("EQ-0350"))
        assertTrue(requests.updateEquipment(r.id, c.codes, c.summary).isOk)

        val saved = requests.byId(r.id).getOrThrow()
        assertEquals(listOf("EQ-0188", "EQ-0350"), saved.equipmentCodes)
        assertEquals("Carlos Silva", saved.requesterName)
        assertEquals(total, db.requests.size)
    }

    @Test
    fun `pedido levantado nao pode ser editado`() = runBlocking {
        val r = requests.registerNew("Ana Ramos", "DET", "Manuel Lopes", listOf("EQ-0412"), "Projector").getOrThrow()
        requests.confirmPickup(r.id)
        assertFalse(requests.updateEquipment(r.id, listOf("EQ-0188"), "Portátil").isOk)
        assertEquals(listOf("EQ-0412"), requests.byId(r.id).getOrThrow().equipmentCodes)
    }

    @Test
    fun `pedido cancelado deixa de existir`() = runBlocking {
        val r = requests.registerNew("Ana Ramos", "DET", "Manuel Lopes", listOf("EQ-0412"), "Projector").getOrThrow()
        assertTrue(requests.cancel(r.id).isOk)
        assertFalse(requests.byId(r.id).isOk)
    }

    @Test
    fun `pedido levantado nao pode ser cancelado`() = runBlocking {
        val r = requests.registerNew("Ana Ramos", "DET", "Manuel Lopes", listOf("EQ-0412"), "Projector").getOrThrow()
        requests.confirmPickup(r.id)
        assertFalse(requests.cancel(r.id).isOk)
        assertTrue(requests.byId(r.id).isOk)
    }
}
