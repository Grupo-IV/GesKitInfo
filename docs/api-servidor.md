# Contrato da API do servidor central

M1–M14 e M16–M18 seguem a secção 3.2 do relatório (v0.3). **M15 e M19–M40 não estão no relatório**:
são a proposta do servidor para a recepção, F4 a F8, a ajuda e a segurança, com as regras que a app já aplica.

## Convenções

- JSON em UTF-8. Sucesso: `{"ok":true,"dados":…}`. Erro: `{"ok":false,"erro":{"codigo","mensagem",…}}`.
- `Authorization: Session <sid>` em tudo, excepto M1–M6.
- `X-Request-Id: <UUID>` em todos os POST, PUT e DELETE, excepto `/sessoes…`. Repetir o mesmo pedido com o
  mesmo UUID devolve a resposta original durante 24 h; usá-lo noutro pedido dá `409 REQUEST_ID_REUTILIZADO`.
- `localizacao`: `{"lat","lng","precisao","ssids":[…]}`. Nos GET vai na query: `lat=…&lng=…&precisao=…&ssids=A,B`.
- `versao`: a última versão do pedido que o cliente viu. Se já não for a actual: `409 PEDIDO_ALTERADO` com `versaoActual`.
- Datas em ISO 8601 com fuso de Luanda (`+01:00`).

## Mensagens

### Contas e sessões (F1, F2)

| Id | Pedido | Corpo | Sucesso | Erros próprios |
|---|---|---|---|---|
| M1 | `GET /areas` | — | 200 `{areas[]}` | |
| M2 | `POST /utilizadores` | `email, area, palavraPasse, nome?` | 201 `{id, perfil}` | 400 `DADOS_INVALIDOS` (`campos[]`) · 409 `EMAIL_EXISTE` |
| M3 | `POST /utilizadores/google` | `idToken, area, dispositivo?` | 201 como M4 | 401 `TOKEN_INVALIDO` · 403 `DOMINIO` · 409 `EMAIL_EXISTE` · 503 `GOOGLE_NAO_CONFIGURADO` |
| M4 | `POST /sessoes` | `email, palavraPasse, dispositivo?` | 201 `{sessionId, perfil, id, nome, email, area, expiraEm}` | 401 `CREDENCIAIS_INVALIDAS` · 429 `TENTATIVAS_EXCEDIDAS` (`tentarApos`) |
| M5 | `POST /sessoes/google` | `idToken, dispositivo?` | 201 como M4 | 404 `CONTA_INEXISTENTE` · 401 · 403 · 503 |
| M6 | `DELETE /sessoes/actual` | — | 204 sempre | |
| M26 | `GET /utilizadores` | — | 200 `[{id, nome, area}]` (colegas) | |

### Registo do pedido, técnico (F3)

| Id | Pedido | Corpo | Sucesso | Erros próprios |
|---|---|---|---|---|
| M7 | `GET /locais?tipo=DTI` | — | 200 lista de locais | |
| M8 | `GET /equipamentos/{codigo}` | — | 200 equipamento | 404 `EQUIP_INEXISTENTE` · 409 `EQUIP_INDISPONIVEL` |
| M9 | `POST /pedidos` | `itens[], localizacao` | 201 `{pedidoId, codigo, qrToken, versao, expiraEm, dataDevolucao}` | 403 `PERFIL`, `FORA_DO_RAIO` · 404 · 409 `EQUIP_INDISPONIVEL` (`itens[]`) |
| M10 | `PUT /pedidos/{id}/itens` | `itens[], versao` | 200 `{pedidoId, estado, versao}` | 409 `PEDIDO_ALTERADO`, `JA_LEVANTADO`, `EQUIP_INDISPONIVEL` |
| M11 | `POST /pedidos/{id}/cancelar` | `versao` | 200 `{pedidoId, estado, versao}` | 409 `JA_LEVANTADO` |
| M12 | `GET /pedidos/{id}/estado?versao=v` | — | 200 `{estado, versao, solicitante?, dataHora?}` · 204 ao fim de 25 s sem alterações | |
| M13 | `POST /pedidos/{id}/levantamento-proprio` | `versao, localizacao` | 200 pedido | 403 `PERFIL` · 409 |

### Levantamento, solicitante (F3)

| Id | Pedido | Corpo | Sucesso | Erros próprios |
|---|---|---|---|---|
| M14 | `GET /pedidos?codigo=…` ou `?qrToken=…` | posição na query | 200 `{pedidoId, codigo, versao, tecnico, itens[], devolucao, expiraEm}` | 404 `CODIGO_INVALIDO` · 410 `EXPIRADO` · 409 `JA_LEVANTADO`, `PEDIDO_CANCELADO` · 403 `FORA_DO_RAIO` · 429 |
| M16 | `POST /pedidos/{id}/problemas` | `equipId, tipo, descricao` | 201 `{relatoId}` | 403 `CODIGO_NAO_VALIDADO` |
| M17 | `POST /pedidos/{id}/levantamento` | `versao, localizacao` | 200 `{pedidoId, versao, codigo, dataDevolucao, local, tecnico, notaCuidados}` | 409 `PEDIDO_ALTERADO`, `PEDIDO_CANCELADO` · 410 `EXPIRADO` · 403 `CODIGO_NAO_VALIDADO` |
| M18 | `POST /pedidos/{id}/recusa` | `versao, motivo?` | 200 `{pedidoId, estado, versao}` | 409 · 403 `CODIGO_NAO_VALIDADO` |

`tipo` do problema: `ECRA`, `BATERIA`, `CABOS`, `FISICO`, `LIGACAO`, `OUTRO`. Só se pode relatar no levantamento
(quem leu o código) ou na recepção (técnico).

M16–M18 exigem que o utilizador tenha feito M14 com sucesso: o id do pedido é previsível e, sem esta regra,
qualquer conta poderia levantar ou recusar o pedido de outra pessoa.

### Recepção, histórico e lembretes (F3, F4, F6, F7)

| Id | Pedido | Corpo | Sucesso | Erros próprios |
|---|---|---|---|---|
| M15a | `GET /devolucoes?codigo=…` | — | 200 pedido (técnico confere) | 404 `CODIGO_INVALIDO` · 409 `NAO_LEVANTADO`, `JA_DEVOLVIDO` |
| M15b | `POST /pedidos/{id}/devolucao` | `versao, localizacao` | 200 pedido (`DEVOLVIDO` ou `ARQUIVADO`) | 403 · 409 |
| M19 | `GET /pedidos` | `?papel=TECNICO`: os que registou no balcão | 200 lista, com o `codigo` de cada pedido | 403 `PERFIL` |
| M20 | `GET /pedidos/{id}` | — | 200 pedido, com `eventos[]`, `problemas[]`, `ajuda?`, `repasse?` | 403 `SEM_PERMISSAO` |
| M25 | `GET /lembretes` | posição na query | 200 `{local?, lembretes[]}` | |

Num local registado, M25 devolve todos os pedidos por devolver; fora dele, só os atrasados. Além disso, o
servidor avisa por email o responsável e o DTI a cada 24 h de atraso.

### Locais (F8)

| Id | Pedido | Corpo | Sucesso | Erros próprios |
|---|---|---|---|---|
| M7 | `GET /locais` | — | 200 `[{id, nome, tipo, lat, lng, raio, ssids[], criadoPor}]` | |
| M21 | `GET /locais/{id}` | — | 200 local | 404 `LOCAL_INEXISTENTE` |
| M22 | `POST /locais` | `nome, lat?, lng?, raio?, ssids[]?` | 201 local | 400 · 403 `PERFIL` |
| M23 | `PUT /locais/{id}` | como M22 | 200 local | |
| M24 | `DELETE /locais/{id}` | — | 204 | 409 `LOCAL_PROTEGIDO` (DTI) |

### Repasse (F5)

| Id | Pedido | Corpo | Sucesso | Erros próprios |
|---|---|---|---|---|
| M27 | `POST /pedidos/{id}/repasses` | `destinatarioId, versao, local?` | 201 `{codigo, passante, destinatario, …}` | 403 `SEM_PERMISSAO` · 409 `AJUDA_ACTIVA` |
| M28 | `GET /repasses/{codigo}` | — | 200 repasse | 404 `REPASSE_INEXISTENTE` · 403 |
| M29 | `POST /repasses/{codigo}/confirmacao` | — | 200 pedido (`REPASSADO`) | 403 · 404 |
| M30 | `DELETE /repasses/{codigo}` | — | 204 (qualquer das partes) | 404 |
| M31 | `POST /repasses/offline` | `pedidoId, codigo, passanteId, destinatarioId, efectuadoEm, local?` | 200 `{pedidoId, codigo, estado}` | 409 `REPASSE_DIVERGENTE` |

O código é de uso único e um código novo substitui o anterior.

**Consistência offline/online (M31).** Depois de um repasse por Wi-Fi Direct, **cada parte** envia os mesmos dados
quando recuperar a ligação. O `estado` devolvido é:

| Estado | Significado |
|---|---|
| `AGUARDA_OUTRA_PARTE` | Só uma das partes comunicou. O responsável não muda. |
| `AGUARDA_ORDEM` | Ambas comunicaram, mas falta um repasse anterior da cadeia. Aplica-se sozinho quando ele chegar. |
| `APLICADO` | O destinatário é agora o responsável. |
| `CONFLITO` | O pedido foi devolvido, já tinha outro responsável à data do repasse, ou tem uma ajuda em curso. Prevalece o servidor. |

Para saber o resultado mais tarde, basta repetir M31 (com outro `X-Request-Id`) ou consultar M20.

### Ajuda (roteamento de retransmissão)

| Id | Pedido | Quem | Sucesso | Erros próprios |
|---|---|---|---|---|
| M32 | `POST /pedidos/{id}/ajudas` `{ajudadorId}` | Responsável | 201 ajuda (`PENDENTE`) | 409 `AJUDA_ACTIVA`, `REPASSE_ACTIVO` |
| M33 | `GET /ajudas` | Ajudador | 200 `[{ajuda, pedido, codigo?}]` | |
| M34 | `POST /ajudas/{id}/aceitacao` | Ajudador | 200 `ACEITE` | 409 `AJUDA_ESTADO` |
| M35 | `POST /ajudas/{id}/recusa` | Ajudador | 200 `RECUSADA` | |
| M36 | `POST /ajudas/{id}/devolucao` | Solicitante confirma que recebeu | 200 `DEVOLVIDO_SOLICITANTE` | |
| M37 | `DELETE /ajudas/{id}` | Solicitante, antes de aceite | 200 `CANCELADA` | |

O `codigo` do pedido só aparece ao Ajudador depois de aceitar. A entrega ao DTI é o M15b feito pelo técnico, que
fecha a ajuda como `ENTREGUE_DTI`.

### Não-repúdio

| Id | Pedido | Corpo | Sucesso |
|---|---|---|---|
| M38 | `POST /chaves` | `chavePublica` (P-256, X.509 em Base64) | 201 `{chaveId}` |
| M39 | `DELETE /chaves/{id}` | — | 204 |
| M40 | `GET /pedidos/{id}/actos` | — (técnico) | 200 actos, com `integro` e `assinaturaValida` |

Para assinar um pedido, juntar `X-Key-Id: <chaveId>` e `X-Signature`: ECDSA com SHA-256, em Base64, deste texto
(quatro linhas separadas por `\n`, sem `\n` no fim):

```
POST
/pedidos/p-0124/levantamento
8d40c2e7-51f9-4b0a-9e3c-2f6a7d1b0c55
<SHA-256 do corpo, em hexadecimal>
```

Uma assinatura errada dá `401 ASSINATURA_INVALIDA`. As assinaturas são opcionais, excepto com
`geskitinfo.exigir-assinatura=true`. Os actos de cada pedido formam uma cadeia de hashes; M40 volta a verificar tudo.

## Diferenças em relação ao relatório

| Relatório | Servidor | Motivo |
|---|---|---|
| Tabela 3: 409 `CANCELADO` | `PEDIDO_CANCELADO` | É o código da Figura 19; os dois não coincidem no relatório |
| `Utilizador.sal` em campo próprio | Dentro de `hash_palavra_passe` | O formato padrão do Argon2id já inclui o sal |
| Resposta idempotente guardada | Guardada **cifrada** | Contém o `sid` (M3) e o `qrToken` (M9), que não podem ficar em claro |
| M2 sem nome | `nome` opcional; por omissão, deriva-se do email | `Utilizador.nome` é obrigatório |
| — | M16–M18 exigem M14 prévio | Ver acima |
