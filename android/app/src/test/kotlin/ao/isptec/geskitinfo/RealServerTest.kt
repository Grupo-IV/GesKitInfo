package ao.isptec.geskitinfo

import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LocationKind
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.models.ProblemReport
import ao.isptec.geskitinfo.data.models.ProblemType
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.models.TransferMode
import ao.isptec.geskitinfo.data.remote.ApiClient
import ao.isptec.geskitinfo.data.remote.Areas
import ao.isptec.geskitinfo.data.remote.RemoteAuthRepository
import ao.isptec.geskitinfo.data.remote.RemoteEquipmentRepository
import ao.isptec.geskitinfo.data.remote.RemoteHelpRepository
import ao.isptec.geskitinfo.data.remote.RemoteLocationRepository
import ao.isptec.geskitinfo.data.remote.RemoteRequestRepository
import ao.isptec.geskitinfo.data.remote.RemoteTransferRepository
import ao.isptec.geskitinfo.data.remote.RemoteUserRepository
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.services.Position
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

/**
 * Fluxos completos entre várias contas, cada uma como se estivesse no seu telemóvel.
 * Só corre com o servidor real no perfil demo: `GESKITINFO_SERVIDOR=http://localhost:8080 ./gradlew testDebugUnitTest`.
 */
class RealServerTest {
    private val url = System.getenv("GESKITINFO_SERVIDOR").orEmpty()
    private val simulatedNow = AppClock.fixed

    private class Place(var position: Position = Position(ssids = listOf("ISPTEC-DTI"))) : LocationService {
        override fun currentLabel() = "teste"
        override val isInsideIsptec = true
        override val isAtDti = true
        override fun position() = position
    }

    private inner class Phone {
        val place = Place()
        private val api = ApiClient(url)
        private val areas = Areas(api)
        val auth = RemoteAuthRepository(api, areas, "teste")
        val users = RemoteUserRepository(api, areas)
        val equipments = RemoteEquipmentRepository(api)
        val requests = RemoteRequestRepository(api, areas, equipments, place)
        val transfers = RemoteTransferRepository(api, areas, requests)
        val helps = RemoteHelpRepository(api, requests)
        val locations = RemoteLocationRepository(api)
    }

    private suspend fun phone(who: String) = Phone().also { it.auth.login("$who@isptec.co.ao", "1234").getOrThrow() }
    private suspend fun Phone.register(vararg codes: String) = codes.forEach { equipments.byCode(it).getOrThrow() }
        .let { requests.registerNew("", "", "", codes.toList(), "").getOrThrow() }
    private fun GkResult<*>.code() = (this as GkResult.Err).code

    @Before
    fun setUp() {
        assumeTrue(url.isNotBlank())
        AppClock.fixed = null
    }

    @After
    fun tearDown() {
        AppClock.fixed = simulatedNow
    }

    @Test
    fun `emprestimo e devolucao entre tecnico e solicitante`() = runBlocking {
        val manuel = phone("manuel.lopes")
        val ana = phone("ana.ramos")

        manuel.place.position = Position()
        manuel.equipments.byCode("EQ-0412").getOrThrow()
        assertEquals("FORA_DO_RAIO", manuel.requests.registerNew("", "", "", listOf("EQ-0412"), "").code())
        manuel.place.position = Position(ssids = listOf("ISPTEC-DTI"))

        val r = manuel.register("EQ-0412", "EQ-0188")
        assertEquals(RequestStatus.AGUARDA_LEVANTAMENTO, r.status)
        assertEquals("EQUIP_INDISPONIVEL", ana.equipments.byCode("EQ-0412").code())
        assertTrue(manuel.equipments.details("EQ-0412").isOk)
        assertEquals("SEM_PERMISSAO", ana.requests.byId(r.id).code())

        // O técnico altera o pedido depois de a Ana o ler: ela tem de rever a lista antes de confirmar.
        assertEquals(2, ana.requests.findForPickup(r.code).getOrThrow().equipments.size)
        manuel.requests.updateEquipment(r.id, listOf("EQ-0412"), "").getOrThrow()
        assertEquals("PEDIDO_ALTERADO", ana.requests.confirmPickup(r.id).code())
        assertEquals(listOf("EQ-0412"), ana.requests.byId(r.id).getOrThrow().equipmentCodes)
        ana.requests.reportProblem(r.id, ProblemReport("EQ-0412", ProblemType.CABOS, "Falta o comando", AppClock.now())).getOrThrow()
        assertEquals(1, ana.requests.byId(r.id).getOrThrow().problems.size)

        val waiting = async { manuel.requests.awaitPickup(r.id).getOrThrow() }
        delay(500)
        ana.requests.confirmPickup(r.id).getOrThrow()
        val picked = waiting.await()
        assertTrue(picked.pickedUp)
        assertEquals("Ana Ramos", picked.requesterName)
        assertEquals("DET — Engenharia Informática", picked.requesterDepartment)

        val mine = ana.requests.listForResponsible("").first { it.id == r.id }
        assertEquals(r.code, mine.code)
        assertEquals("Manuel Lopes", ana.requests.byId(r.id).getOrThrow().technicianName)

        val back = manuel.requests.findForReturn(mine.code).getOrThrow()
        assertEquals(RequestStatus.DEVOLVIDO, manuel.requests.receiveReturn(back.id, "").getOrThrow().status)
        assertEquals("Manuel Lopes", ana.requests.awaitReturn(r.id).getOrThrow().receivedBy)
        assertTrue(manuel.equipments.byCode("EQ-0412").isOk)
    }

    @Test
    fun `recusa e levantamento em nome proprio`() = runBlocking {
        val manuel = phone("manuel.lopes")
        val pedro = phone("pedro.afonso")
        val refused = manuel.register("EQ-0350")
        pedro.requests.findForPickup(refused.code).getOrThrow()
        pedro.requests.cancel(refused.id).getOrThrow()
        assertEquals(RequestStatus.RECUSADO, manuel.requests.byId(refused.id).getOrThrow().status)

        val own = manuel.register("EQ-0350")
        assertTrue(manuel.requests.takeOverOwnName(own.id, "", "").getOrThrow().byTechnicianOwnName)
        manuel.requests.receiveReturn(own.id, "").getOrThrow()
        assertTrue(manuel.requests.listRegisteredBy("").any { it.id == own.id })
    }

    @Test
    fun `repasse e ajuda entre colegas`() = runBlocking {
        val manuel = phone("manuel.lopes")
        val carlos = phone("carlos.silva")
        val mariana = phone("mariana.lopes")
        val r = manuel.register("EQ-0301")
        carlos.requests.findForPickup(r.code).getOrThrow()
        carlos.requests.confirmPickup(r.id).getOrThrow()

        val to = carlos.users.colleagues("").first { it.name == "Mariana Lopes" }
        val cancelled = carlos.transfers.createTransfer(r.id, to.name, TransferMode.ONLINE, "Sala 1", to.id).getOrThrow()
        mariana.transfers.cancelTransfer(cancelled.code).getOrThrow()
        assertFalse(carlos.transfers.awaitConfirmation(cancelled).isOk)

        val t = carlos.transfers.createTransfer(r.id, to.name, TransferMode.ONLINE, "Sala 1", to.id).getOrThrow()
        assertEquals(1, mariana.transfers.byCode(t.code.removePrefix("RP-")).getOrThrow().request!!.equipments.size)
        val passed = mariana.transfers.confirmTransfer(t.code).getOrThrow()
        assertEquals(RequestStatus.REPASSADO, passed.status)
        assertTrue(passed.isResponsible(to.id, ""))
        assertTrue(carlos.transfers.awaitConfirmation(t).isOk)

        val helper = mariana.users.colleagues("").first { it.name == "Carlos Silva" }
        mariana.helps.delegate(r.id, "", helper.name, helper.id).getOrThrow()
        assertEquals(HelpStatus.ACEITE, carlos.helps.accept(r.id).getOrThrow().status)
        mariana.helps.returnToSolicitante(r.id).getOrThrow()
        assertEquals(HelpStatus.DEVOLVIDO_SOLICITANTE, carlos.helps.awaitConclusion(r.id))
        // O técnico só conhece a versão antiga do pedido: lê o código antes de receber.
        manuel.requests.findForReturn(passed.code).getOrThrow()
        assertEquals(RequestStatus.ARQUIVADO, manuel.requests.receiveReturn(r.id, "").getOrThrow().status)
    }

    @Test
    fun `locais sao partilhados`() = runBlocking {
        val manuel = phone("manuel.lopes")
        val ana = phone("ana.ramos")
        val zone = LocationZone("", "Sala de teste", LocationKind.GPS, latitude = -8.9, longitude = 13.2, radiusMeters = 20)
        assertEquals("PERFIL", ana.locations.add(zone).code())
        val saved = manuel.locations.add(zone).getOrThrow()
        assertEquals("Sala de teste", ana.locations.byId(saved.id).getOrThrow().name)
        manuel.locations.remove(saved.id).getOrThrow()
        assertFalse(ana.locations.all().any { it.id == saved.id })
        assertTrue(ana.locations.all().any { it.isDti })
    }
}
