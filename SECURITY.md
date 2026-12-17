# Segurança e privacidade

## Relatar uma vulnerabilidade

[Envie um relato privado pelo GitHub](https://github.com/brunosm013/my-finance/security/advisories/new). Evite abrir uma issue pública com detalhes de uma falha ainda sem correção.

Informe o commit, a versão do Android, o impacto observado e os passos para reprodução com lançamentos fictícios. Não envie chaves, extratos, bancos, dados de contas, logs completos nem capturas pessoais. A manutenção de segurança acompanha a branch `main`.

## Verificações

A integração contínua valida o Gradle Wrapper, compila o app e executa testes e Android Lint. A análise de segurança usa CodeQL para Java e Kotlin e Gitleaks para segredos. O Dependency Review verifica alterações reconhecidas pelo GitHub nos pull requests. O grafo Gradle é atualizado após o merge. O Dependabot procura atualizações semanalmente.

O Privacy Guard procura arquivos restritos e padrões de identificação. Não reconhece todos os dados pessoais nem lê o texto de imagens. Revise manualmente anexos, capturas e metadados antes do envio. Consulte a [configuração local](CONTRIBUTING.md#antes-do-push).

## Em caso de exposição

Revogue imediatamente qualquer credencial exposta. Informe o mantenedor pelo canal privado com o identificador do commit afetado, sem repetir o conteúdo. Apagar um arquivo em um commit posterior mantém o conteúdo no histórico anterior.
