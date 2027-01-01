# Qualifica Kotlin: checklist do app atual (1.3.4)

Inventário exaustivo do Cordova e conferência da versão Kotlin item a item.
Condição do Emerson: não deixar nada para trás.

## Abertura e primeira vez
- [x] Abertura branca com isotipo animado, logo completa, CONECTAR · ENSINAR · EVOLUIR, cerca de 1,4 s
- [x] Primeira vez: isotipo, "Como você se chama?", explicação, campo centrado, Continuar
- [x] Nome vazio: aviso em cartão "Como você se chama? / Digite seu nome para continuar."
- [x] Bem-vindo em degradê marinho/azul, BEM-VINDO, nome grande, anel verde-azulado, quadrados subindo
- [x] Olá, nome no topo, toque abre cartão "Seu nome" com Cancelar/Salvar, foco no campo
- [x] Nome salvo nos dados e no backup

## Início
- [x] Cabeçalho translúcido com isotipo original, CURSOS, Qualifica, botão de menu
- [x] Cartão do mês em degradê com anel: Recebido em [mês], total, "N de M mensalidades recebidas"
- [x] Barra de progresso verde-azulada animada
- [x] ESPERADO, PENDENTE, VS [mês passado] com percentual ou "sem dados"
- [x] "Toque para ver quem já pagou ›", toque abre histórico
- [x] Estatísticas: Atrasados, Vencem em até 3 dias, Pagos no mês, cores iguais
- [x] Busca "Buscar aluno" por nome, responsável e curso
- [x] Abas Todos, Vencidos, Para vencer, Pagos
- [x] Lista ordenada atraso, aviso, futuro, pago; animação de entrada em cascata
- [x] Cartão do aluno: avatar de iniciais, nome, curso, vence dia, resp., selo de status
- [x] Selos: X DIA(S) DE ATRASO, VENCE HOJE, VENCE EM X DIA(S), VENCE DIA X, PAGO, COMEÇA EM [MÊS]
- [x] Enviar no WhatsApp verde com ícone, Recebi, Editar
- [x] Pago mostra Desfazer pagamento e Editar
- [x] Vazio: "Nenhum aluno aqui ainda. Toque em Novo aluno para cadastrar."
- [x] Botão + flutuante só no início, encolhe ao apertar

## Cadastro e edição
- [x] Novo aluno / Editar aluno, campos nome, responsável, WhatsApp com DDD e placeholder
- [x] Curso só Informática Básica e Informática Básica e Avançada
- [x] Dia do vencimento 1 a 31, padrão 10, mês curto respeitado (31 vira 28 em fevereiro)
- [x] Primeiro vencimento com explicação, aluno futuro fora de esperado/pendente/avisos
- [x] Validação nome e WhatsApp com pelo menos 10 dígitos, aviso "Falta um dado"
- [x] Voltar e Salvar aluno; Excluir aluno só editando, confirmação em cartão
- [x] Editar preserva pagamentos

## Cobrança e pagamento
- [x] WhatsApp abre wa.me com 55 + número, sem duplicar código do país
- [x] Três mensagens por momento, {nome} é o responsável, {valor}, {vencimento}, {dias}, singular de 1 dia
- [x] Recebi grava instante do pagamento no mês atual; Desfazer apaga
- [x] Valores por curso no cartão, histórico e mensagem

## Histórico
- [x] Pagamentos de [mês], setas ‹ ›, próximo travado no mês atual com opacidade
- [x] Mês por extenso, total e contagem com singular/plural
- [x] Pagos ordenados do mais recente, avatar, curso, pago em dd/mm/aaaa, valor
- [x] Vazio: "Nenhum pagamento registrado neste mês."
- [x] Botão Voltar

## Menu, configurações e backup
- [x] Gaveta da direita com logo, Mensalidade e mensagem, Exportar backup, Importar backup e nota de dados no celular
- [x] Configurações: valores dos dois cursos, três mensagens, explicação das variáveis
- [x] Salvar mantém valor anterior se campo inválido ou zero, aviso "Tudo salvo"
- [x] Exportar salva qualifica-backup.json nos Downloads, aviso com Compartilhar/Fechar e sumiço em 3 s
- [x] Compartilhar só pelo botão, folha do sistema com assunto e mensagem iguais
- [x] Erro de exportação com aviso igual
- [x] Importar pelo seletor do sistema, valida alunos, aviso de sucesso ou "Arquivo não reconhecido" sem alterar nada
- [x] Formatos antigos importam: valor único e sem msgs viram padrão

## Avisos, voltar e notificações
- [x] Avisos em cartão no app com Q, fundo escuro, toque fora fecha, botões iguais
- [x] Voltar fecha aviso, cartão de nome e menu; telas voltam ao início; no início não fecha
- [x] Notificações 3 dias antes, no dia e 1 dia depois às 6h se não pago, próximos 4 meses
- [x] Textos, canal Mensalidades, ícone pequeno Q, cor azul, toque abre o app
- [x] Reagenda ao abrir, ao gravar e ao reiniciar; pago cancela o mês
- [x] Permissão de notificação pedida com explicação no app

## Dados e migração
- [x] Mesmo esquema JSON do backup, ida e volta sem perder campo, teste campo a campo
- [x] Migração automática do localStorage do Cordova sem apagar a origem
- [x] Mesmo pacote com.emery.qualifica e mesma assinatura, instala por cima
- [x] Ícone adaptativo vetorial da prévia aprovada, centro óptico, bordas lisas
- [x] Identidade: cores dele, Inter, logo original sem redesenho, retrato travado

## Limites nomeados
- Aptos não pode ser embutida sem licença: títulos com Inter de apoio, igual ao Android atual.
- A leitura do localStorage antigo depende do WebView do aparelho; por isso exportar o backup
  atual antes de instalar por cima e a importação igual continuam parte do processo.
- O botão de teste de notificação do código antigo não existia na interface (removido da
  gaveta em 2026-12-25); não foi recriado.
- Build verde só depois de colar o workflow Kotlin, porque o app do GitHub não edita workflows.

## Segunda auditoria (2027-01-01)
- [x] Busca, filtro e rolagem do início sobrevivem a editar, histórico e configurações
- [x] Abertura conta 1,4 s do abrir do app; importar sem nomeUsuario não reabre a primeira vez
- [x] Aviso de permissão não cobre aviso de importação e aparece uma vez por abertura
- [x] Voltar fecha o teclado antes de trocar de tela, como no antigo
- [x] Toque na notificação volta para o início mesmo com o app aberto
- [x] Botões customizados acionáveis por TalkBack; papéis de botão nos clicáveis
- [x] Campos de uma linha de verdade, maiúscula inicial e Enter concluindo
- [x] Configuração inválida mostra o valor que ficou salvo; dia com no máximo 2 dígitos
- [x] Curso e mês de início selecionados destacados, mês fora da faixa continua na lista
- [x] Gaveta fechando não aceita toque; largura 86% até 320 dp como no antigo
- [x] Telas centradas até 560 dp; abertura 78% até 300 dp; isotipo da primeira vez em 76 dp
- [x] Backup sobrescreve o arquivo existente sem gerar cópia "(1)"
- [x] Compartilhar e importar sem seletor mostram aviso em vez de quebrar
- [x] Pago vazio não conta como pago no selo, resumo, histórico e avisos
- [x] Importação estrita: aluno sem nome ou WhatsApp, valor negativo e dia fora de 1 a 31 recusam o arquivo
- [x] Valor "150.50" lê 150,50 e "1.500" continua milhar; mensagem com milhar formatado
- [x] Arquivo de dados ilegível ganha cópia corrompida antes de qualquer gravação nova
- [x] Reagendamento de avisos agrupado em 600 ms como no Cordova


## Limites restantes corrigidos (2027-01-01, mesma 2.0.0)

- [x] Bem-vindo expande a partir do botao Continuar, 620 ms, raio 12 para 0, texto aos 580 ms, fade de saida de 400 ms.
- [x] Cabecalho fixo sobre a rolagem com desfoque de 20 dp e fundo a 72%, borda ao rolar, veu de reserva abaixo do Android 12.
- [x] Inter embutida no APK pelo build, pesos 400 a 800, licenca OFL nos assets, offline desde a primeira abertura.
- [x] Rascunho de cadastro e configuracoes preservado ao sair e voltar, sem gravar sozinho; salvar, excluir e importar limpa.

## Dados e notificações (2027-01-01, mesma 2.0.0)

- [x] Alarme exato (Android 12+): cartão com explicação abrindo a tela do
  sistema, concessão reagenda pelo receiver de mudança de permissão,
  recusa guardada sem perguntar a cada abertura.
- [x] Notificação: recusa guardada, negação definitiva leva às
  configurações do celular, voltar das configurações reagenda ou guarda
  a recusa.
- [x] Migração só na primeira vez de verdade: marcador persistido, dado
  antigo não ressuscita se o arquivo atual sumir ou corromper.
- [x] Migração tolerante: aluno antigo fora do padrão não bloqueia os
  outros, campos aparados e corrigidos, aviso se algo ficou de fora.
  Importação de backup continua estrita.
- [x] Erro de JavaScript na migração distinguível de vazio por sentinela
  em try/catch: erro não grava vazio nem encerra a migração.
- [x] Importação grava antes de trocar a tela, com cópia de segurança dos
  dados atuais e limite de tamanho; se falhar, nada muda.
- [x] Aluno que ainda não começou não mostra WhatsApp nem Recebi, só
  Editar, coerente com fora de esperado, pendente e avisos.
- [x] Valor zero importado cai para o outro curso ou padrão, mensagem
  vazia vira padrão e não salva vazia nas configurações, responsável
  aparado, pago só com instante válido.
- [x] Aviso disparado reagenda e renova o horizonte de 4 meses; aviso de
  hoje ou de 1 dia depois perdido com o aparelho desligado lembra uma
  vez ao abrir ou ligar, sem duplicar quem já foi avisado.
- [x] Reagendamento agrupado em 600 ms com pendência persistida; excluir
  e marcar ou desfazer pagamento reagendam na hora.
- [x] Menores: VENCE DIA limitado ao mês curto, WhatsApp com teto de
  dígitos e 0055, abertura pelo pacote do WhatsApp com reserva e aviso,
  busca do backup só na raiz dos Downloads, valor aceita R$, compartilhar
  com ClipData, exportar no Android 8 e 9 pede armazenamento na hora.
- Decisão registrada, virada de mês com atraso: o aviso de 1 dia depois
  não é agendado quando cai no mês seguinte (vence dia 31, aviso dia 1),
  para não contradizer a tela do mês novo. Mudar o modelo de atraso
  entre meses é decisão de produto, não foi mudado.

## Interface e integração (2027-01-01, mesma 2.0.0)

- [x] Toque nao atravessa abertura, Bem-vindo, primeira vez nem o
  cabecalho fixo fora dos botoes; camadas consomem o toque inteiro.
- [x] Larguras de verdade: telas ate 560 dp, gaveta min(86%, 320 dp),
  abertura min(78%, 300 dp), cartoes de aviso ate 560 dp e de nome
  ate 480 dp (ordem dos modifiers corrigida).
- [x] Rolagem de formulario, configuracoes e historico volta ao topo
  ao trocar de tela, de aluno e de mes; borda do cabecalho so pela
  tela atual, limiar de 8 dp e transicao de 250 ms como no antigo.
- [x] Cascata dos cartoes limitada aos 8 primeiros visiveis; lista
  longa e filtro nao deixam buraco esperando animacao.
- [x] Desempenho: derivedStateOf para rolou e teclado, remember de
  resumo, status, filtro, ordenacao e busca sem acento; exportar e
  importar fora da thread principal.
- [x] Insets: Voltar do historico, fim de formulario e configuracoes,
  busca do inicio e botao + sobem com o teclado.
- [x] Animacoes fieis: cartao de aviso e de nome fade com subida de
  24 dp na entrada e na saida, hero e estatisticas subindo em
  cascata, barra nascendo de 0, selo pop, chip com transicao de
  220 ms, pressao encolhendo em todos os botoes sem ripple, botao +
  girando 90 graus, isotipo da primeira vez surgindo, frase da
  abertura com margem de 10 dp.
- [x] Gaveta: exportar e importar nao fecham, como no antigo; veu
  bloqueia o toque ate o fim da saida; sombras da gaveta, do cartao
  de aviso e do botao +.
- [x] Quadrados do Bem-vindo em porcentagem de largura e altura, com
  posicao, tamanho, cor, atraso, duracao e giro aleatorios como no
  antigo; continuar limpa o foco; campo de nome continua a esquerda.
- [x] Cabecalho com altura constante com ou sem nome, selo sem
  quebrar linha, colunas do hero sem cortar valor com milhar,
  botoes em linha com a mesma altura.
- [x] Seletor de primeiro vencimento abre rolado ate o mes
  selecionado; menus com fundo branco.
- [x] Voltar com debounce de 300 ms, dia 0 vira 10, salvar
  configuracoes limpa o rascunho, backup sem nome oferece Definir
  nome, toque na notificacao fecha gaveta, cartao de nome e aviso.
- [x] Acessibilidade: semantica modal com titulo de painel, foco no
  primeiro item e no botao principal, live region nos avisos,
  botoes com descendentes mesclados, rotulos associados aos campos,
  hero com anuncio conciso, alvos minimos de 48 dp sem mudar o
  visual dos chips e botoes.
- [x] Hipoteses seguras: trava contra toque duplo em salvar aluno,
  excluir, continuar, exportar e importar; busca fixa ao rolar
  preservando foco e teclado; rascunho nasce no toque que abre a
  tela, sem efeito colateral na composicao; abertura com tempo
  limite de 8 s se a migracao travar, sem gravar por cima.

## Quarta passada (2027-01-01, mesma 2.0.0): manifest, backup, build e workflow

Itens editados nesta passada, para conferir e marcar apos o CI verde
e o teste no aparelho. Mesma versao, mesma identidade, nenhum .kt
tocado.

### Manifest e recursos
- [ ] configChanges com fontScale, density, screenLayout,
  smallestScreenSize, layoutDirection, locale e keyboard somados
  aos existentes; retrato continua travado
- [ ] Backup explicito: dataExtractionRules (API 31+, nuvem e
  transferencia) e fullBackupContent (API 26 a 30) levando
  qualifica-dados.json e as preferencias migracao/avisos, sem
  temporario, copia corrompida, copia de antes de importar nem
  preferencias de permissoes (do aparelho)
- [ ] arquivos.xml sem files-path "."; so Download/ para o
  compartilhamento do backup

### Gradle
- [ ] kotlinx-coroutines-android explicita em 1.7.3, mesma versao
  que lifecycle/Compose ja traziam; AGP, Gradle e Kotlin intactos
- [ ] Download da Inter com teto de 256 MB, ate 3 tentativas em
  falha de rede/429/5xx/SHA divergente e cache do pacote
  conferido por SHA entre builds

### Assinatura
- [ ] assinar-apk.sh sem chave fixa falha, sem gerar APK temporario
  com nome oficial; mensagem fala do Qualifica, nao de jogo
- [ ] build-tools 36.0.0 preferido quando existe

### Workflow
- [ ] Conferencia de versionCode 20000, sdkVersion 26 e
  targetSdkVersion 36 no selo do APK
- [ ] permissions contents: read, concurrency por branch e
  timeout de 30 minutos
- [ ] Artefato com SHA curto no nome; mapping.txt e relatorios de
  teste guardados em falha
- [ ] Cache da Inter chaveado pelo SHA-256 do pacote
- [ ] zipalign -c -P 16 conferindo 16 KB: reprovar falha o build,
  ferramenta sem suporte a -P so avisa

### Validacao local desta passada
- [ ] XML, YAML e bash -n validados (detalhe no relatorio da passada)
- [ ] CI verde com o workflow novo colado
- [ ] Teste no aparelho: troca de tamanho de fonte/idioma sem
  recriar a tela, backup/restauracao e instalacao por cima

### Dados, migracao e avisos (quarta passada)
- [ ] Migracao le https://localhost/ primeiro e file:// depois;
  vazio so confirmado com as duas origens vazias
- [ ] Recuperacao uma vez para quem gravou vazio pela origem errada,
  sem sobrescrever alunos atuais; falha mantem pendente
- [ ] WhatsApp exige 10/11 digitos apos 55/0055, sem truncar
- [ ] Aviso perdido datado, so registra avisado se mostrar, receiver
  valida action/chave/aluno/pago, renovacao silenciosa de 30 dias
- [ ] Tetos de importacao, dia 0 vira 10, instante com fuso
  normalizado, escrita atomica com trava unica

### Interface (quarta passada)
- [ ] Busca fixa abaixo do cabecalho e tocavel
- [ ] Formulario congelado na saida, cartoes sobem na entrada,
  aviso novo sem quadro anterior, voltar na saida nao fecha gaveta
- [ ] Trava Recebi/Desfazer/WhatsApp, cascata invisivel sem toque
- [ ] gravar com aviso de falha, import/export sem concorrencia
  silenciosa, vazio condicional, alvos e alturas corrigidos
- [ ] Teclado aciona botoes com anel de foco, camadas modais isolam
  fundo para TalkBack/teclado, animacoes nao repetem ao rolar

## Quinta passada (2027-01-01, mesma 2.0.0): build, manifesto e testes

Frente build/manifesto/testes. Mesma versao, mesma identidade.

- [ ] Workflow novo com actions/cache v5 (Node 24, igual as outras
  actions; a v4 era a unica ainda em Node 20 forcado)
- [ ] CI verde com o workflow novo colado: testes, release R8,
  assinatura com a chave fixa, selo e zipalign 16 KB
- [ ] Teste no aparelho do APK dessa passada antes de ir para o
  aparelho do pai, com backup exportado antes de instalar por cima

### Dados, migracao e avisos (quinta passada)
- [ ] Teto de 450 alarmes, mais proximos primeiro, sem excecao;
  cancelamento so dos ids que sairam
- [ ] Formulario com a mesma regra exata de leitura (WhatsApp 10/11,
  tetos de campo) e gravar conferindo round-trip antes de tocar
  no arquivo
- [ ] Arquivo proprio fora do padrao recupera o que der pela
  leitura tolerante, com copia corrompida guardada
- [ ] Migracao: origem sem alunos nao encerra a busca na outra;
  aluno novo nao encerra recuperacao pendente em silencio
- [ ] Chave de aviso com dia e curso; canal bloqueado ganha
  cartao; WhatsApp Business reserva; backup com BOM aceito;
  escrita atomica com reserva; exportacao limpa temporario

### Interface (quinta passada)
- [ ] Tocar fora fecha gaveta, aviso e cartao de nome
- [ ] Reabrir tela na saida nao reaproveita formulario anterior
- [ ] Teclado encolhe a rolagem e nao cobre campo focado;
  voltar fecha teclado tambem na primeira vez
- [ ] TalkBack diz de quem e cada acao; foco so com
  acessibilidade ativa; aviso nao some sozinho com ela
- [ ] Blur so da faixa do cabecalho; animacoes na camada
  grafica sem recompor a cada quadro

## Sexta passada (2027-01-01, mesma 2.0.0)

### Dados, migracao e avisos (sexta passada)
- [ ] Importacao recusa lixo depois do objeto e aninhamento
  extremo sem derrubar; backup em outra codificacao recusado
  sem quebrar nomes/cursos em silencio
- [ ] Arquivo proprio com teto de leitura de 16 MiB; valor nao
  finito nao derruba gravar/exportar; aparo nao parte emoji
- [ ] Mensagem substitui em uma passagem so; valor com espaco
  inquebravel le certo; WhatsApp normaliza digitos de outro
  alfabeto para 0-9
- [ ] Sentinela da migracao reconhece null/undefined com
  espacos; marcadores protegidos contra tipo torto
- [ ] Cadastro duplicado identico avisa uma vez e receiver
  valida pelo duplicado sem pagar; receivers sob a trava unica
- [ ] Renovacao silenciosa reagendada mesmo sem ler os dados;
  permissoes e jaAvisados protegidos contra excecao

### Interface (sexta passada)
- [ ] Tela abaixo do cabecalho desenhada de verdade no
  Android 12+ (drawContent + faixa gravada so para o blur)
- [ ] Blur com saturacao 1,8 igual ao saturate(180%) antigo
- [ ] Aviso acima da abertura; gaveta desliza a propria largura
- [ ] Rolagem de aviso/nome chaveada por abertura; gaveta
  mantem rolagem; importar limpa busca/filtro e volta ao topo
- [ ] Toque duplo Salvar/Excluir nao cai no +; busca aparada;
  valor das configuracoes com teto
- [ ] TalkBack le cabecalho primeiro; historico com entrada e
  dados congelados na abertura
- [ ] Busca sem acento uma vez por dados; animacoes na camada
  grafica; fidelidade de tamanhos/tracking do CSS antigo

### Dados, migracao e avisos (setima passada)
- [ ] Reserva .bak orfa restaurada quando o principal falta;
  gravar recusa passar do teto de leitura de 16 MiB
- [ ] Falha de agendamento mantem a pendencia; ids de alarmes
  protegidos contra tipo torto nas prefs
- [ ] Aviso atrasado nao duplica o lembrete perdido; perdido
  em massa com teto de 40 por vez
- [ ] Chave de aviso com escape de verdade e numero nacional
  normalizado; receivers fora da thread principal (goAsync)
- [ ] Singular de {dias} dias so no modelo e com 1 dia;
  WhatsApp estrangeiro nao vira numero brasileiro
- [ ] Pago nao-texto cai fora sem recusar o backup; surrogate
  solto ida e volta estavel; valor torto nao vira R$ NaN

### Interface (setima passada)
- [ ] Conteudo rola por baixo do cabecalho no inicio e no
  historico; busca fixa grudada abaixo dele e tocavel
- [ ] Insets do teclado sem somar a barra de navegacao duas
  vezes (uniao dos insets)
- [ ] Gaveta nao apaga os itens ao fechar; veu sai em 300 ms
  igual ao painel
- [ ] Animacoes de entrada chaveadas por sessao/mes/aluno;
  configuracoes com retrato congelado na saida ao importar
- [ ] Menu de primeiro vencimento em fonte grande; chip sem
  recompor a cada quadro; hero como live region do TalkBack

### Oitava passada (2027-01-01, mesma 2.0.0)
- [ ] Migracao le as duas origens sempre e mescla alunos da
  reserva ausentes na principal, pagos em uniao por mes
- [ ] Recuperacao tardia nao sobrescreve importacao/exportacao
  em andamento; exportar com migracao pendente e tela vazia
  pede confirmacao antes de tocar no backup dos Downloads
- [ ] Falha ao gravar restaura o ultimo estado do disco;
  descartados da leitura tolerante avisam na abertura
- [ ] Reagendamento agrupado com alarme persistente de 700 ms;
  conceder notificacao fora do cartao reagenda e mostra perdido
- [ ] Aviso substituido nao marca recusa de permissao; tetos
  sem beco (2000 alunos, poda de pagos, exportacao validada)
- [ ] Virada de meia-noite com o app aberto atualiza status;
  inicio com espacos importa; backup UTF-16 com BOM importa
- [ ] Transicao de tela bloqueia toque/foco/TalkBack por
  350 ms; aviso com carencia de 450 ms e foco no Cancelar
  ao excluir; anel de foco branco sobre botao azul
- [ ] Recebi reordena com animateItem; campos com Next e sem
  autocorrecao em nomes; contraste dos textos informativos;
  Compartilhar nao some sozinho; titulos como heading
- [ ] Cascata registrada ao iniciar; FAB dentro da coluna de
  560 dp; validacao especifica nome/WhatsApp/estrangeiro

## Nona passada (2027-01-01, mesma 2.0.0): dados e interface aplicados
- [x] Dados (ee513d7): exportacao recusada nao trava importar/exportar; recuperacao nao avisa nem encerra busca pelos proprios adotados e grava antes de anunciar; migracao inicial agenda aviso; gravar/carregar/reagendar fora da thread da tela, retorno so reagenda com permissao mudada ou pendencia; poda preserva pagamento recem-marcado; copia corrompida so se mudou; configuracoes sem arredondar valor importado; exportar anuncia nome real e so substitui backup apos confirmar; resumo/historico/comparativo com regra unica de pago; locale, dia 31 em fevereiro e emoji seguro. 8 testes novos.
- [x] Interface (b0cb789): transicao bloqueia toque e toque duplo em Voltar nao cai no +; salvar configuracoes checa antes de mutar; rascunho congelado na saida ao importar; carencia de 450 ms tambem em Compartilhar/Fechar/Entendi; nome vazio com erro inline; sem autocorrecao em busca/nome/primeira vez; busca com espacos, historico heading e anuncio de mes, insets da gaveta, barras claras sobre Bem-vindo, Next nas configuracoes, cascata, gaveta RTL, pilula de importar/exportar fora da gaveta.
- [ ] CI verde e teste no Samsung desta passada; nenhum APK enviado sem perguntar antes.
