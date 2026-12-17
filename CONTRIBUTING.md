# Como contribuir

Para relatar um problema, informe a versão do Android, os passos para reproduzir, o resultado esperado e o observado. Em problemas de cálculo, inclua um exemplo pequeno com números fictícios.

## Antes de abrir um pull request

1. Crie uma branch para a mudança e evite misturar reformatações com alterações de comportamento.
2. Execute `./gradlew testDebugUnitTest assembleDebug`. Quando alterar um cálculo, acrescente um teste com valores conhecidos.
3. Para mudanças visuais, confira os temas claro e escuro, textos longos e valores com centavos. Para mudanças no Room, teste a migração com uma base sintética.
4. Use commits semânticos, por exemplo `fix(extrato): preserve a leitura das tags longas`.
5. Descreva o que mudou e como foi testado. Confira `git diff --cached` antes do commit.

## Dados de demonstração

Use um emulador separado com dados inventados. Revise a imagem inteira, incluindo barra de status, teclado, notificações e nomes de contas. Remova informações pessoais dos logs e não envie backups, extratos, arquivos de ambiente ou chaves de assinatura.

Se tiver o Gitleaks instalado, use `gitleaks git --redact .` para verificar o histórico. A varredura automática não substitui a revisão das imagens.

## Antes do push

Instale Python 3 e Gitleaks 8.30 ou superior. Revise o arquivo `.githooks/pre-push` e ative a verificação neste clone.

```sh
git config --local core.hooksPath .githooks
python3 scripts/privacy.py HEAD
gitleaks git --redact --log-opts=HEAD .
```

Se já usa outros hooks, integre as verificações ao hook existente. Para incluir identificadores locais na verificação, crie `.git/privacy-private` com um termo específico por linha. Esse arquivo pertence somente ao seu clone. Nunca coloque os termos privados em arquivos rastreados.

O hook verifica o histórico antes do envio. A verificação remota ocorre depois que os commits chegam ao GitHub. Em caso de alerta, retire os dados dos commits locais afetados antes de tentar novamente. Consulte [SECURITY.md](SECURITY.md) se já houve exposição.
