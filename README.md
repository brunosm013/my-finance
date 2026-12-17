![My Finance — Planejamento financeiro para Android](docs/galeria/capa.svg)

<p align="center">
  <strong>Android 7.0+</strong> · Kotlin · Jetpack Compose · Room · <a href="LICENSE">MIT</a>
</p>
<p align="center">
  <a href="docs/galeria/README.md">Galeria</a>　·　<a href="#como-executar">Como executar</a>　·　<a href="#como-funciona-a-projeção">Projeções</a>　·　<a href="CONTRIBUTING.md">Contribuir</a>
</p>

# My Finance

[![Android CI](https://github.com/brunosm013/my-finance/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/brunosm013/my-finance/actions/workflows/ci.yml)
[![Security](https://github.com/brunosm013/my-finance/actions/workflows/security.yml/badge.svg?branch=main)](https://github.com/brunosm013/my-finance/actions/workflows/security.yml)
[![Privacy Guard](https://github.com/brunosm013/my-finance/actions/workflows/privacy.yml/badge.svg?branch=main)](https://github.com/brunosm013/my-finance/actions/workflows/privacy.yml)

Quanto sobra este mês? E se você guardar R$ 500 por mês durante um ano? O My Finance organiza seus lançamentos em reais e projeta o saldo disponível, a reserva e o patrimônio mês a mês. Funciona sem cadastro e sem conexão bancária.

<p align="center">
  <a href="docs/galeria/inicio.png"><img src="docs/galeria/inicio.png" width="30%" alt="Início com sobra prevista, próximos vencimentos e patrimônio"></a>
  &nbsp;
  <a href="docs/galeria/extrato.png"><img src="docs/galeria/extrato.png" width="30%" alt="Extrato com lançamentos por dia, categorias e recorrências"></a>
  &nbsp;
  <a href="docs/galeria/plano.png"><img src="docs/galeria/plano.png" width="30%" alt="Plano com projeção de doze meses e evolução do saldo diário"></a>
</p>
<p align="center"><em>Capturas do emulador com dados fictícios.</em>　<a href="docs/galeria/README.md">Explorar as cinco telas →</a></p>

## Do primeiro lançamento ao plano

1. Em **Ajustes**, informe os saldos iniciais e crie suas tags.
2. Toque em **+** para registrar uma entrada, despesa, compra no cartão, depósito na reserva ou resgate. Digite os centavos diretamente. Por exemplo, `12590` aparece como **R$ 125,90**.
3. No **Extrato**, filtre por tipo ou pesquise por descrição, categoria e tag. Ao editar uma série, escolha entre alterar só o lançamento ou também os próximos.
4. No **Início**, confira a sobra do mês e os próximos compromissos. Toque no olho para ocultar os valores.
5. Em **Plano**, escolha um horizonte de 1 a 60 meses e expanda cada mês para conferir os movimentos diários.

## Como funciona a projeção

No exemplo das telas, o mês começa com **R$ 600 disponíveis** e **R$ 2.400 na reserva**.

| Movimento | Disponível | Reserva |
| --- | ---: | ---: |
| Saldo inicial | R$ 600 | R$ 2.400 |
| Entradas | + R$ 6.200 | — |
| Despesas e cartão | − R$ 2.340 | — |
| Guardar | − R$ 500 | + R$ 500 |
| **Saldo no fechamento** | **R$ 3.960** | **R$ 2.900** |

A **sobra do mês** é R$ 3.360. O **patrimônio** no fechamento é R$ 6.860, a soma do disponível com a reserva. Guardar ou resgatar dinheiro transfere o valor entre os dois saldos. A projeção depende dos lançamentos registrados e das suas recorrências.

## Como executar

Use o Android Studio com **JDK 17**, Android SDK **36.1** para compilação e um emulador ou aparelho com Android **7.0 (API 24)** ou superior. A primeira sincronização do Gradle precisa de internet para baixar dependências.

Abra a raiz do projeto no Android Studio, sincronize o Gradle e execute o módulo `app`. Também é possível usar o terminal na raiz do projeto com o SDK configurado.

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

No Windows, use `gradlew.bat`. A APK fica em `app/build/outputs/apk/debug/app-debug.apk`. A versão de demonstração não exige chave de API, credenciais bancárias ou dados pessoais.

## Estrutura do código

| Camada | Responsabilidade |
| --- | --- |
| [Telas](app/src/main/java/com/example/ui/screens) | Início, Extrato, Plano e Ajustes |
| [Componentes](app/src/main/java/com/example/ui/components) | Formulários, gráficos, etiquetas e edição de séries |
| [FinanceViewModel](app/src/main/java/com/example/ui/FinanceViewModel.kt) | Estado da interface, fluxo mensal e projeções |
| [Dados](app/src/main/java/com/example/data) | Entidades, repositório, consultas e migrações do Room |
| [Testes](app/src/test/java/com/example) | Verificações locais, incluindo máscara em reais e ícones |

## Privacidade

[Relatar uma vulnerabilidade em privado](SECURITY.md)

Os lançamentos ficam em uma base SQLite local gerenciada pelo Room. O app permite o backup do Android, sujeito às configurações do aparelho. As capturas de demonstração são independentes da base de quem usa o aplicativo.

Ao relatar um problema, use valores inventados. Não anexe bancos, extratos, arquivos de assinatura nem capturas com informações pessoais. Veja [como contribuir](CONTRIBUTING.md).

## Licença

O código do projeto é distribuído sob a [licença MIT](LICENSE). As fontes [DM Sans](app/src/main/assets/licenses/dmsans.txt) e [Manrope](app/src/main/assets/licenses/manrope.txt) seguem a SIL Open Font License 1.1. As dependências mantêm suas próprias licenças.
