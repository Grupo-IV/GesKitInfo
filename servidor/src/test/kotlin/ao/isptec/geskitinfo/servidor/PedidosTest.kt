package ao.isptec.geskitinfo.servidor

import org.junit.jupiter.api.Test
import java.net.http.HttpResponse
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import kotlin.test.*

/** F3, F6 e F7: Figuras 10 a 19. */
class PedidosTest : TesteHttp() {
    private fun versao(v: Int) = mapOf("versao" to v, "localizacao" to NO_DTI)
    private fun historico(sid: String) = chamar("GET", "/pedidos", sid).exigir(200).dados.values().map { it["pedidoId"].asString() to it["estado"].asString() }

    @Test
    fun `percurso completo - registo, levantamento e devolucao`() {
        val (tecnico, ana) = manuel() to ana()
        assertEquals("DISPONIVEL", chamar("GET", "/equipamentos/EQ-0412", tecnico).exigir(200).dados["estado"].asString())
        val p = registarPedido(tecnico)
        assertEquals("RESERVADO", estadoEquipamento("EQ-0412"))

        val revisao = validarCodigo(ana, p.codigo).exigir(200).dados
        assertEquals(listOf("EQ-0412", "EQ-0188"), revisao["itens"].values().map { it["id"].asString() })
        assertEquals("Manuel Lopes", revisao["tecnico"].asString())
        chamar("POST", "/pedidos/${p.id}/problemas", ana, mapOf("equipId" to "EQ-0412", "tipo" to "CABOS", "descricao" to "Falta o comando")).exigir(201)
        val levantado = chamar("POST", "/pedidos/${p.id}/levantamento", ana, versao(1)).exigir(200).dados
        assertEquals("2026-12-16T18:17:00+01:00", levantado["dataDevolucao"].asString())
        assertTrue("protecção" in levantado["notaCuidados"].asString())
        assertEquals("EMPRESTADO", estadoEquipamento("EQ-0412"))
        assertEquals(listOf(p.id to "PENDENTE"), historico(ana))

        val conferido = chamar("GET", "/devolucoes?codigo=${p.codigo}", tecnico).exigir(200).dados
        assertEquals("NORMAL", conferido["entrega"].asString())
        val fim = chamar("POST", "/pedidos/${p.id}/devolucao", tecnico, versao(2)).exigir(200).dados
        assertEquals("DEVOLVIDO", fim["estado"].asString())
        assertEquals(listOf("REGISTADO", "PROBLEMA", "LEVANTADO", "DEVOLVIDO"), fim["eventos"].values().map { it["tipo"].asString() })
        assertEquals("DISPONIVEL", estadoEquipamento("EQ-0412"))
        chamar("POST", "/pedidos/${p.id}/devolucao", tecnico, versao(3)).exigir(409, "JA_DEVOLVIDO")
    }

    @Test
    fun `o QR tambem serve de codigo e nao fica guardado em claro`() {
        val p = registarPedido(manuel())
        assertEquals(p.id, chamar("GET", "/pedidos?qrToken=${p.qrToken}&$CONSULTA_DTI", ana()).exigir(200).dados["pedidoId"].asString())
        val guardado = db.sql("SELECT hash_qr_token FROM pedido").query(String::class.java).single()
        assertFalse(p.qrToken in guardado)
    }

    @Test
    fun `M8 e M9 recusam equipamento inexistente ou reservado, e nada fica reservado`() {
        val t = manuel()
        registarPedido(t, "EQ-0188")
        chamar("GET", "/equipamentos/EQ-9999", t).exigir(404, "EQUIP_INEXISTENTE")
        chamar("GET", "/equipamentos/EQ-0188", t).exigir(409, "EQUIP_INDISPONIVEL")
        val r = chamar("POST", "/pedidos", t, mapOf("itens" to listOf("EQ-0412", "EQ-0188"), "localizacao" to NO_DTI)).exigir(409, "EQUIP_INDISPONIVEL")
        assertEquals("EQ-0188", r.json!!["erro"]["itens"][0].asString())
        assertEquals("DISPONIVEL", estadoEquipamento("EQ-0412"))
        chamar("POST", "/pedidos", t, mapOf("itens" to emptyList<String>(), "localizacao" to NO_DTI)).exigir(400, "DADOS_INVALIDOS")
    }

    @Test
    fun `M9 so para tecnicos e so no DTI`() {
        val corpo = mapOf("itens" to listOf("EQ-0412"), "localizacao" to NO_DTI)
        chamar("POST", "/pedidos", ana(), corpo).exigir(403, "PERFIL")
        chamar("POST", "/pedidos", manuel(), corpo + ("localizacao" to LONGE)).exigir(403, "FORA_DO_RAIO")
    }

    @Test
    fun `M10 troca equipamentos e a versao antiga e recusada (Figura 19b)`() {
        val (t, ana) = manuel() to ana()
        val p = registarPedido(t)
        validarCodigo(ana, p.codigo).exigir(200)
        chamar("PUT", "/pedidos/${p.id}/itens", t, mapOf("itens" to listOf("EQ-0188", "EQ-0350"), "versao" to 1)).exigir(200)
        assertEquals(listOf("DISPONIVEL", "RESERVADO", "RESERVADO"), listOf("EQ-0412", "EQ-0188", "EQ-0350").map(::estadoEquipamento))
        val r = chamar("POST", "/pedidos/${p.id}/levantamento", ana, versao(1)).exigir(409, "PEDIDO_ALTERADO")
        assertEquals(2, r.json!!["erro"]["versaoActual"].asInt())
        assertEquals(2, validarCodigo(ana, p.codigo).dados["versao"].asInt())
        chamar("POST", "/pedidos/${p.id}/levantamento", ana, versao(2)).exigir(200)
        chamar("PUT", "/pedidos/${p.id}/itens", t, mapOf("itens" to listOf("EQ-0188"), "versao" to 3)).exigir(409, "JA_LEVANTADO")
    }

    @Test
    fun `M11 cancela, liberta os equipamentos e impede o levantamento (Figura 19c)`() {
        val (t, ana) = manuel() to ana()
        val p = registarPedido(t)
        validarCodigo(ana, p.codigo).exigir(200)
        chamar("POST", "/pedidos/${p.id}/cancelar", ana, mapOf("versao" to 1)).exigir(403, "PERFIL")
        chamar("POST", "/pedidos/${p.id}/cancelar", t, mapOf("versao" to 1)).exigir(200)
        assertEquals("DISPONIVEL", estadoEquipamento("EQ-0412"))
        chamar("POST", "/pedidos/${p.id}/levantamento", ana, versao(1)).exigir(409, "PEDIDO_CANCELADO")
    }

    @Test
    fun `M12 responde 204 sem alteracoes e acorda no levantamento (Figura 12)`() {
        val (t, ana) = manuel() to ana()
        val p = registarPedido(t)
        chamar("GET", "/pedidos/${p.id}/estado?versao=1", t).exigir(204)

        val espera: CompletableFuture<HttpResponse<String>> =
            http.sendAsync(construir("GET", "/pedidos/${p.id}/estado?versao=1", t), HttpResponse.BodyHandlers.ofString())
        validarCodigo(ana, p.codigo).exigir(200)
        chamar("POST", "/pedidos/${p.id}/levantamento", ana, versao(1)).exigir(200)
        val r = espera.get(5, TimeUnit.SECONDS).ler().exigir(200).dados
        assertEquals("PENDENTE", r["estado"].asString())
        assertEquals("Ana Ramos", r["solicitante"]["nome"].asString())
        chamar("GET", "/pedidos/p-9999/estado?versao=1", t).exigir(404, "PEDIDO_INEXISTENTE")
    }

    @Test
    fun `M13 em nome proprio`() {
        val t = manuel()
        val p = registarPedido(t)
        chamar("POST", "/pedidos/${p.id}/levantamento-proprio", ana(), versao(1)).exigir(403, "PERFIL")
        val d = chamar("POST", "/pedidos/${p.id}/levantamento-proprio", t, versao(1)).exigir(200).dados
        assertTrue(d["nomeProprio"].asBoolean())
        assertEquals(listOf(p.id to "PENDENTE"), historico(t))
    }

    @Test
    fun `M14 recusa codigo errado, fora do DTI, ja levantado e expirado`() {
        val (t, ana) = manuel() to ana()
        val p = registarPedido(t)
        chamar("GET", "/pedidos?codigo=${p.codigo}&$CONSULTA_LONGE", ana).exigir(403, "FORA_DO_RAIO")
        validarCodigo(ana, if (p.codigo == "000000") "000001" else "000000").exigir(404, "CODIGO_INVALIDO")
        validarCodigo(ana, p.codigo).exigir(200)
        chamar("POST", "/pedidos/${p.id}/levantamento", ana, versao(1)).exigir(200)
        validarCodigo(carlos(), p.codigo).exigir(409, "JA_LEVANTADO")

        val q = registarPedido(t, "EQ-0350")
        relogio.avancar(Duration.ofMinutes(15))
        validarCodigo(carlos(), q.codigo).exigir(410, "EXPIRADO")
        assertEquals(1, manutencao.expirarCodigos())
        assertEquals("DISPONIVEL", estadoEquipamento("EQ-0350"))
        validarCodigo(carlos(), q.codigo).exigir(410, "EXPIRADO")
    }

    @Test
    fun `M14 limita a cinco codigos manuais por minuto`() {
        val ana = ana()
        repeat(5) { validarCodigo(ana, "00000$it") }
        validarCodigo(ana, "000009").exigir(429, "TENTATIVAS_EXCEDIDAS")
        relogio.avancar(Duration.ofMinutes(1))
        validarCodigo(ana, "abc").exigir(404, "CODIGO_INVALIDO")
    }

    @Test
    fun `quem nao leu o codigo nao pode levantar, recusar nem relatar`() {
        val p = registarPedido(manuel())
        val intruso = carlos()
        chamar("POST", "/pedidos/${p.id}/levantamento", intruso, versao(1)).exigir(403, "CODIGO_NAO_VALIDADO")
        chamar("POST", "/pedidos/${p.id}/recusa", intruso, mapOf("versao" to 1)).exigir(403, "CODIGO_NAO_VALIDADO")
        chamar("POST", "/pedidos/${p.id}/problemas", intruso, mapOf("equipId" to "EQ-0412", "tipo" to "OUTRO", "descricao" to "x")).exigir(403, "CODIGO_NAO_VALIDADO")
        chamar("GET", "/pedidos/${p.id}", intruso).exigir(403, "SEM_PERMISSAO")
    }

    @Test
    fun `M18 recusa e liberta os equipamentos`() {
        val (t, ana) = manuel() to ana()
        val p = registarPedido(t)
        validarCodigo(ana, p.codigo).exigir(200)
        assertEquals("RECUSADO", chamar("POST", "/pedidos/${p.id}/recusa", ana, mapOf("versao" to 1, "motivo" to "Já não preciso")).exigir(200).dados["estado"].asString())
        assertEquals("DISPONIVEL", estadoEquipamento("EQ-0412"))
    }

    @Test
    fun `retransmissao com o mesmo X-Request-Id nao repete a operacao (Figura 18)`() {
        val t = manuel()
        val id = UUID.randomUUID().toString()
        val corpo = mapOf("itens" to listOf("EQ-0412"), "localizacao" to NO_DTI)
        val primeira = chamar("POST", "/pedidos", t, corpo, id).exigir(201)
        assertEquals(primeira, chamar("POST", "/pedidos", t, corpo, id))
        assertEquals(1, db.sql("SELECT COUNT(*) FROM pedido").query(Int::class.java).single())
        chamar("POST", "/pedidos", t, corpo + ("itens" to listOf("EQ-0350")), id).exigir(409, "REQUEST_ID_REUTILIZADO")
        chamar("POST", "/pedidos", t, corpo, null).exigir(400, "REQUEST_ID_INVALIDO")

        // O que fica na base de dados não revela o qrToken.
        val bruto = db.sql("SELECT corpo FROM resposta_idempotente").query { rs, _ -> String(rs.getBytes(1), Charsets.ISO_8859_1) }.list()
        assertTrue(bruto.none { primeira.dados["qrToken"].asString() in it })
    }

    @Test
    fun `copias simultaneas do mesmo pedido executam-se uma vez`() {
        val t = manuel()
        val corpo = json.writeValueAsString(mapOf("itens" to listOf("EQ-0412"), "localizacao" to NO_DTI))
        val id = UUID.randomUUID().toString()
        val rs = List(6) { http.sendAsync(construir("POST", "/pedidos", t, corpo, id), HttpResponse.BodyHandlers.ofString()) }.map { it.get().ler() }
        assertEquals(1, rs.toSet().size); rs[0].exigir(201)
    }

    @Test
    fun `dois tecnicos nunca reservam o mesmo equipamento (I1)`() {
        val t = manuel()
        val corpo = json.writeValueAsString(mapOf("itens" to listOf("EQ-0188", "EQ-0412"), "localizacao" to NO_DTI))
        val rs = List(8) { http.sendAsync(construir("POST", "/pedidos", t, corpo), HttpResponse.BodyHandlers.ofString()) }.map { it.get().statusCode() }
        assertEquals(listOf(201) + List(7) { 409 }, rs.sorted())
    }

    @Test
    fun `F6 e F7 separam o historico do solicitante e do tecnico`() {
        val (t, ana) = manuel() to ana()
        val p = pedidoLevantado(t, ana)
        assertEquals(emptyList(), historico(t))
        assertEquals(p.codigo, chamar("GET", "/pedidos", ana).exigir(200).dados[0]["codigo"].asString())
        assertEquals(p.id, chamar("GET", "/pedidos?papel=TECNICO", t).exigir(200).dados[0]["pedidoId"].asString())
        chamar("GET", "/pedidos?papel=TECNICO", ana).exigir(403, "PERFIL")
        assertEquals("Ana Ramos", chamar("GET", "/pedidos/${p.id}", ana).exigir(200).dados["responsavel"]["nome"].asString())
        chamar("GET", "/nao-existe", ana).exigir(404, "NOT_FOUND")
    }
}
