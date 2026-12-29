# Servidor central do GesKitInfo

API REST em **Kotlin + Spring Boot 4.2** (Java 21), com arquitectura **hexagonal** e base de dados
**H2 em ficheiro**. O contrato completo está em [docs/api-servidor.md](../docs/api-servidor.md).

## Executar

```bash
cd servidor
./gradlew bootRun --args='--spring.profiles.active=demo'   # http://localhost:8080
./gradlew test
```

O perfil `demo` cria as contas e os equipamentos da GUI (palavra-passe `1234`): só para demonstração.
Sem ele, o servidor arranca apenas com as áreas e o local do DTI, e os equipamentos têm de ser
inseridos na tabela `equipamento`. Do emulador Android, o computador é `http://10.0.2.2:8080`.

Os dados ficam em `servidor/data/`. Para recomeçar do zero, pare o servidor e apague essa pasta.

```bash
curl -s localhost:8080/sessoes -H 'Content-Type: application/json' \
  -d '{"email":"manuel.lopes@isptec.co.ao","palavraPasse":"1234","dispositivo":"curl"}'
```

### Com HTTPS

```bash
export GESKITINFO_KEYSTORE_PASSWORD='escolha-uma'
keytool -genkeypair -alias geskitinfo -keyalg EC -groupname secp256r1 -validity 365 -storetype PKCS12 \
  -keystore geskitinfo.p12 -storepass "$GESKITINFO_KEYSTORE_PASSWORD" -dname "CN=localhost" \
  -ext "san=dns:localhost,ip:10.0.2.2,ip:127.0.0.1"
./gradlew bootRun --args='--spring.profiles.active=demo,tls'   # https://localhost:8443
```

O certificado é autoassinado: a app tem de confiar nele explicitamente. O ficheiro `.p12` não é versionado.

## Arquitectura

```
adaptador/entrada   web (REST, filtros do protocolo, long polling) · agendador (temporizadores)
        │ usa
        ▼
aplicacao/porta/entrada   casos de uso (interfaces)
aplicacao/servico         implementação dos casos de uso
aplicacao/porta/saida     o que a aplicação precisa do exterior (interfaces)
        │ usa                         ▲
        ▼                             │ implementa
dominio             regras e máquina de estados do pedido
                    adaptador/saida   persistencia (JDBC/H2) · seguranca (Argon2id, Google, ECDSA) · correio (SMTP)
configuracao        liga cada porta à sua implementação
```

`dominio` e `aplicacao` não importam Spring nem adaptadores; o `ArquitecturaTest` falha se isso mudar.
Trocar o H2 por outra base de dados, por exemplo, só mexe em `adaptador/saida/persistencia`.

## Configuração

Em `src/main/resources/application.properties`. O que mais provavelmente vai querer mudar:

| Propriedade | Efeito |
|---|---|
| `geskitinfo.emails-tecnicos` | Emails que recebem o perfil TECNICO ao registar-se |
| `geskitinfo.perfis-que-emprestam`, `geskitinfo.perfis-nome-proprio` | Quem pode registar pedidos e levantar em nome próprio |
| `geskitinfo.prazo-devolucao` | Prazo de devolução a contar do registo (8 h) |
| `spring.mail.host` | Sem ele, os avisos de atraso só aparecem no log |
| `geskitinfo.google-client-id` | Sem ele, M3 e M5 respondem 503 |
| `geskitinfo.exigir-assinatura` | `true` obriga a assinar todos os actos de responsabilidade |

## Bibliotecas fora do Spring Boot e do Kotlin

- **H2**: base de dados embebida, indicada no guia do docente.
- **Bouncy Castle**: implementação do Argon2id, que o relatório especifica e o Java não inclui.
