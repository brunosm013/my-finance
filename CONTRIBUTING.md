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
