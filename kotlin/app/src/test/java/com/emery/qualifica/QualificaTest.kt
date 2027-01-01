package com.emery.qualifica

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class QualificaTest {

    private fun aluno(
        dia: Int = 10,
        inicio: String = "2026-12",
        pagos: MutableMap<String, String> = mutableMapOf(),
    ) = Aluno("Ana", "Maria", "(91) 99999-9999", CURSO_BASICA, dia, inicio, pagos)

    @Test
    fun statusPorDia() {
        val hoje = LocalDate.of(2027, 1, 7)
        assertEquals("VENCE EM 3 DIAS", status(aluno(10), hoje).texto)
        assertEquals("VENCE HOJE", status(aluno(7), hoje).texto)
        assertEquals("1 DIA DE ATRASO", status(aluno(6), hoje).texto)
        assertEquals("2 DIAS DE ATRASO", status(aluno(5), hoje).texto)
        assertEquals("VENCE DIA 20", status(aluno(20), hoje).texto)
        assertEquals(
            "PAGO",
            status(aluno(5, pagos = mutableMapOf("2027-01" to "2027-01-05T12:00:00Z")), hoje).texto,
        )
    }

    @Test
    fun primeiroMesFuturo() {
        val s = status(aluno(10, inicio = "2027-02"), LocalDate.of(2027, 1, 7))
        assertTrue(s.naoComecou)
        assertEquals("COMEÇA EM FEVEREIRO", s.texto)
    }

    @Test
    fun dia31EmMesCurto() {
        assertEquals(
            LocalDate.of(2027, 2, 28),
            dataVencimento(aluno(31), YearMonth.of(2027, 2)),
        )
    }

    @Test
    fun mensagensPorMomento() {
        val d = Dados()
        val a = aluno(10)
        assertTrue(
            mensagemCobranca(d, a, LocalDate.of(2027, 1, 7))
                .contains("vence em 3 dias, no dia 10/01"),
        )
        assertTrue(
            mensagemCobranca(d, a, LocalDate.of(2027, 1, 10))
                .contains("vence hoje, dia 10/01"),
        )
        assertTrue(
            mensagemCobranca(d, a, LocalDate.of(2027, 1, 11))
                .contains("venceu dia 10/01, há 1 dia"),
        )
        // {nome} e o responsavel, valor do curso.
        assertTrue(
            mensagemCobranca(d, a, LocalDate.of(2027, 1, 7))
                .startsWith("Olá, Maria!"),
        )
        assertTrue(
            mensagemCobranca(d, a, LocalDate.of(2027, 1, 7)).contains("R$ 150,00"),
        )
    }

    @Test
    fun numeroWhatsComPais() {
        assertEquals("5591999999999", numeroWhats("(91) 99999-9999"))
        assertEquals("5591999999999", numeroWhats("+55 91 99999-9999"))
    }

    @Test
    fun backupIdaEVoltaSemPerderCampo() {
        val d = Dados(nomeUsuario = "Jesus Alves")
        d.valores[CURSO_BASICA] = 180.5
        d.msgAntes = "antes {nome}"
        d.alunos.add(
            aluno(pagos = mutableMapOf("2026-12" to "2026-12-10T12:00:00Z")),
        )
        val lido = dadosDeJson(dadosParaJson(d))!!
        assertEquals("Jesus Alves", lido.nomeUsuario)
        assertEquals(180.5, lido.valores[CURSO_BASICA]!!, 0.001)
        assertEquals(200.0, lido.valores[CURSO_AVANCADA]!!, 0.001)
        assertEquals("antes {nome}", lido.msgAntes)
        assertEquals(1, lido.alunos.size)
        assertEquals("Ana", lido.alunos[0].nome)
        assertEquals("Maria", lido.alunos[0].resp)
        assertEquals("2026-12-10T12:00:00Z", lido.alunos[0].pagos["2026-12"])
    }

    @Test
    fun migracaoFormatoAntigo() {
        val antigo = """{"valor":120,"alunos":[{"nome":"Bia","whats":"91999999999","curso":"Informática Básica","dia":5,"pagos":{}}]}"""
        val d = dadosDeJson(antigo)!!
        assertEquals(120.0, d.valores[CURSO_BASICA]!!, 0.001)
        assertEquals(MSG_ANTES_PADRAO, d.msgAntes)
        assertEquals("Bia", d.alunos[0].nome)
    }

    @Test
    fun arquivoInvalidoNaoImporta() {
        assertNull(dadosDeJson("nao e json"))
        assertNull(dadosDeJson("""{"outra":1}"""))
    }

    @Test
    fun avisosTresMomentosAsSeis() {
        val d = Dados()
        d.alunos.add(aluno(10, inicio = "2027-01"))
        val avisos = avisosPara(d, LocalDateTime.of(2027, 1, 1, 0, 0))
        val janeiro = avisos.filter { it.quando.monthValue == 1 }
        assertEquals(3, janeiro.size)
        assertEquals(LocalDateTime.of(2027, 1, 7, 6, 0), janeiro[0].quando)
        assertEquals(LocalDateTime.of(2027, 1, 10, 6, 0), janeiro[1].quando)
        assertEquals(LocalDateTime.of(2027, 1, 11, 6, 0), janeiro[2].quando)
        // Pago cancela os avisos do mes.
        d.alunos[0].pagos["2027-01"] = "2027-01-05T12:00:00Z"
        assertTrue(
            avisosPara(d, LocalDateTime.of(2027, 1, 1, 0, 0))
                .none { it.quando.monthValue == 1 },
        )
        // Antes do primeiro vencimento nao avisa.
        val futuro = Dados()
        futuro.alunos.add(aluno(10, inicio = "2027-03"))
        assertTrue(
            avisosPara(futuro, LocalDateTime.of(2027, 1, 1, 0, 0))
                .none { it.quando.monthValue < 3 },
        )
    }

    @Test
    fun resumoDoMes() {
        val d = Dados()
        d.alunos.add(aluno(5, pagos = mutableMapOf("2027-01" to "2027-01-05T12:00:00Z", "2026-12" to "2026-12-05T12:00:00Z")))
        d.alunos.add(aluno(20))
        d.alunos.add(aluno(10, inicio = "2027-02"))
        val r = resumoMes(d, LocalDate.of(2027, 1, 7))
        assertEquals(150.0, r.recebido, 0.001)
        assertEquals(300.0, r.esperado, 0.001)
        assertEquals(150.0, r.pendente, 0.001)
        assertEquals(1, r.pagos)
        assertEquals(2, r.ativos)
        assertEquals("+0%", r.comparativo)
    }

    @Test
    fun mensagemDia31EmFevereiro() {
        val texto = mensagemCobranca(Dados(), aluno(31), LocalDate.of(2027, 2, 20))
        assertTrue(texto.contains("dia 28/02"))
    }

    @Test
    fun valorComMilhar() {
        assertEquals("R$ 1.500,00", fmtValor(1500.0))
    }

    @Test
    fun valorCampo() {
        assertEquals(150.0, parseValor("150"), 0.001)
        assertEquals(150.5, parseValor("150,50"), 0.001)
        assertEquals(150.5, parseValor("150.50"), 0.001)
        assertEquals(1500.0, parseValor("1.500"), 0.001)
        assertEquals(1500.0, parseValor("1.500,00"), 0.001)
        assertEquals(0.0, parseValor("abc"), 0.001)
    }

    @Test
    fun pagoVazioNaoConta() {
        val a = aluno(5, pagos = mutableMapOf("2027-01" to ""))
        assertEquals("2 DIAS DE ATRASO", status(a, LocalDate.of(2027, 1, 7)).texto)
        val d = Dados()
        d.alunos.add(a)
        assertEquals(0, resumoMes(d, LocalDate.of(2027, 1, 7)).pagos)
        assertTrue(
            avisosPara(d, LocalDateTime.of(2027, 1, 1, 0, 0))
                .any { it.quando.monthValue == 1 },
        )
        val lido = dadosDeJson(
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":5,"pagos":{"2027-01":"","mes-torto":"2027-01-05T12:00:00Z"}}]}""",
        )!!
        assertTrue(lido.alunos[0].pagos.isEmpty())
    }

    @Test
    fun importacaoEstritaNaoApagaAlunos() {
        assertNull(dadosDeJson("""{"alunos":[{}]}"""))
        assertNull(
            dadosDeJson(
                """{"alunos":[{"nome":"Ana","whats":"123","dia":5}]}""",
            ),
        )
        assertNull(
            dadosDeJson(
                """{"valores":{"Informática Básica":-10},"alunos":[]}""",
            ),
        )
        assertNull(
            dadosDeJson(
                """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":40}]}""",
            ),
        )
        assertNull(
            dadosDeJson(
                """{"nomeUsuario":123,"alunos":[]}""",
            ),
        )
    }

    @Test
    fun mensagemValorComMilhar() {
        val d = Dados()
        d.valores[CURSO_BASICA] = 1500.0
        assertTrue(
            mensagemCobranca(d, aluno(10), LocalDate.of(2027, 1, 7))
                .contains("R$ 1.500,00"),
        )
    }

    @Test
    fun expansaoBemVindoNasceNoBotaoEAabreATela() {
        val origem = Offset(120f, 700f)
        val botao = IntSize(180, 52)
        val (inicio, raioInicio) = retanguloExpansao(0f, origem, botao, 411f, 891f)
        assertEquals(120f, inicio.left, 0.001f)
        assertEquals(700f, inicio.top, 0.001f)
        assertEquals(300f, inicio.right, 0.001f)
        assertEquals(752f, inicio.bottom, 0.001f)
        assertEquals(12f, raioInicio, 0.001f)
        val (fim, raioFim) = retanguloExpansao(1f, origem, botao, 411f, 891f)
        assertEquals(0f, fim.left, 0.001f)
        assertEquals(0f, fim.top, 0.001f)
        assertEquals(411f, fim.right, 0.001f)
        assertEquals(891f, fim.bottom, 0.001f)
        assertEquals(0f, raioFim, 0.001f)
        val (meio, _) = retanguloExpansao(0.5f, origem, botao, 411f, 891f)
        assertEquals(60f, meio.left, 0.001f)
        assertEquals(350f, meio.top, 0.001f)
    }

    @Test
    fun rascunhoPreservaEdicaoNaoSalva() {
        val aluno = RascunhoAluno(2, "Ana", "", "91999999999", CURSO_BASICA, "10", "2027-01")
        aluno.nome = "Ana Paula"
        aluno.dia = "15"
        // Sair da tela e voltar le o mesmo rascunho, sem gravar sozinho.
        assertEquals("Ana Paula", aluno.nome)
        assertEquals("15", aluno.dia)
        assertEquals(2, aluno.editando)
        val config = RascunhoConfig("150", "200", "antes", "hoje", "depois")
        config.msgAntes = "mensagem nova"
        config.valorBasica = "175"
        assertEquals("mensagem nova", config.msgAntes)
        assertEquals("175", config.valorBasica)
    }

    @Test
    fun valorZeroCaiParaOutroCursoOuPadrao() {
        val d = dadosDeJson(
            """{"valores":{"Informática Básica":0,"Informática Básica e Avançada":220},"alunos":[]}""",
        )!!
        assertEquals(220.0, d.valores[CURSO_BASICA]!!, 0.001)
        val e = dadosDeJson(
            """{"valores":{"Informática Básica":0,"Informática Básica e Avançada":0},"alunos":[]}""",
        )!!
        assertEquals(150.0, e.valores[CURSO_BASICA]!!, 0.001)
        assertEquals(200.0, e.valores[CURSO_AVANCADA]!!, 0.001)
    }

    @Test
    fun mensagemVaziaViraPadraoERespAparado() {
        val d = dadosDeJson(
            """{"msgs":{"antes":"","hoje":"  ","depois":"oi"},"alunos":[{"nome":" Ana ","resp":" Maria ","whats":" 91999999999 ","dia":5}]}""",
        )!!
        assertEquals(MSG_ANTES_PADRAO, d.msgAntes)
        assertEquals(MSG_HOJE_PADRAO, d.msgHoje)
        assertEquals("oi", d.msgDepois)
        assertEquals("Ana", d.alunos[0].nome)
        assertEquals("Maria", d.alunos[0].resp)
    }

    @Test
    fun pagoSoComInstanteValido() {
        val a = aluno(5, pagos = mutableMapOf("2027-01" to "ontem"))
        assertEquals("2 DIAS DE ATRASO", status(a, LocalDate.of(2027, 1, 7)).texto)
        val lido = dadosDeJson(
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":5,"pagos":{"2027-01":"ontem","2026-12":"2026-12-05T12:00:00.000Z"}}]}""",
        )!!
        assertEquals(setOf("2026-12"), lido.alunos[0].pagos.keys)
    }

    @Test
    fun migracaoToleranteNaoBloqueiaTodos() {
        val r = dadosDeJsonTolerante(
            """{"valores":{"Informática Básica":0},"msgs":{"antes":""},"alunos":[""" +
                """{"nome":" Ana ","resp":" Maria ","whats":"91999999999","dia":40,"inicio":"torto","pagos":{"2027-01":"lixo"}},""" +
                """{"nome":"","whats":"91999999999"},""" +
                """{"nome":"Bia","whats":"123"},""" +
                """{"nome":"Caio","whats":"91988888888","dia":"abc","inicio":"2027-03"}]}""",
        )!!
        assertEquals(2, r.dados.alunos.size)
        assertEquals(2, r.descartados)
        assertEquals("Ana", r.dados.alunos[0].nome)
        assertEquals(31, r.dados.alunos[0].dia)
        assertEquals("", r.dados.alunos[0].inicio)
        assertTrue(r.dados.alunos[0].pagos.isEmpty())
        assertEquals(10, r.dados.alunos[1].dia)
        assertEquals("2027-03", r.dados.alunos[1].inicio)
        assertEquals(150.0, r.dados.valores[CURSO_BASICA]!!, 0.001)
        assertEquals(MSG_ANTES_PADRAO, r.dados.msgAntes)
        // Estrutura basica ausente continua sem migrar.
        assertNull(dadosDeJsonTolerante("""{"outra":1}"""))
        assertNull(dadosDeJsonTolerante("nao e json"))
    }

    @Test
    fun venceDiaLimitadoAoMesCurto() {
        assertEquals(
            "VENCE DIA 28",
            status(aluno(31), LocalDate.of(2027, 2, 10)).texto,
        )
    }

    @Test
    fun whats0055ETetoDeDigitos() {
        assertEquals("5591999999999", numeroWhats("0055 91 99999-9999"))
        // Digito excedente nao trunca para numero de outra pessoa.
        assertEquals("", numeroWhats("1234565591999999999"))
        assertEquals(150.0, parseValor("R$ 150,00"), 0.001)
        assertEquals(1500.0, parseValor("r$1.500,00"), 0.001)
    }

    @Test
    fun whatsValidaDezOuOnzeDigitos() {
        assertTrue(whatsValido("(91) 99999-9999"))
        assertTrue(whatsValido("(91) 3333-4444"))
        assertTrue(whatsValido("+55 91 3333-4444"))
        assertTrue(whatsValido("0055 91 3333-4444"))
        // DDD 55 e DDD, nao codigo do pais.
        assertEquals("5555999999999", numeroWhats("(55) 99999-9999"))
        // Um digito a mais, com ou sem pais, invalida.
        assertFalse(whatsValido("91 999999-9999"))
        assertFalse(whatsValido("+55 91 999999-9999"))
        assertFalse(whatsValido("0055 91 999999-9999"))
        assertFalse(whatsValido("99999-9999"))
        assertEquals("", numeroWhats("91 999999-9999"))
        // Importacao estrita e migracao tolerante usam a mesma regra.
        assertNull(
            dadosDeJson(
                """{"alunos":[{"nome":"Ana","whats":"919999999999","dia":5}]}""",
            ),
        )
        val r = dadosDeJsonTolerante(
            """{"alunos":[{"nome":"Ana","whats":"919999999999","dia":5},""" +
                """{"nome":"Bia","whats":"91999999999","dia":5}]}""",
        )!!
        assertEquals(1, r.dados.alunos.size)
        assertEquals(1, r.descartados)
    }

    @Test
    fun alunoQueNaoComecouNaoEntraNoResumo() {
        val a = aluno(10, inicio = "2027-02")
        assertTrue(naoComecou(a, LocalDate.of(2027, 1, 20)))
        val d = Dados()
        d.alunos.add(a)
        val r = resumoMes(d, LocalDate.of(2027, 1, 20))
        assertEquals(0, r.ativos)
        assertEquals(0.0, r.recebido, 0.001)
    }

    @Test
    fun avisoUmDiaDepoisNaoCruzaMes() {
        val d = Dados()
        d.alunos.add(aluno(31, inicio = "2027-01"))
        val avisos = avisosPara(d, LocalDateTime.of(2027, 1, 1, 0, 0))
        // Vence 31/01: 3 dias antes e no dia avisam, 1 dia depois cairia
        // em fevereiro e nao avisa, para nao contradizer a tela do mes novo.
        assertTrue(avisos.any { it.quando == LocalDateTime.of(2027, 1, 28, 6, 0) })
        assertTrue(avisos.any { it.quando == LocalDateTime.of(2027, 1, 31, 6, 0) })
        assertTrue(avisos.none { it.quando == LocalDateTime.of(2027, 2, 1, 6, 0) })
    }

    @Test
    fun avisoPerdidoLembraUmaVezSo() {
        val d = Dados()
        d.alunos.add(aluno(10, inicio = "2027-01"))
        // Aparelho desligado no dia e no dia seguinte de manha: ao abrir
        // as 9h do dia 11, o aviso de vencida lembra uma vez.
        val agora = LocalDateTime.of(2027, 1, 11, 9, 0)
        val perdidos = avisosPerdidos(d, agora)
        assertEquals(1, perdidos.size)
        assertEquals("Mensalidade vencida", perdidos[0].titulo)
        // Ja avisado nao repete.
        assertTrue(avisosPerdidos(d, agora, setOf(perdidos[0].chave)).isEmpty())
        // Pago nao lembra.
        d.alunos[0].pagos["2027-01"] = "2027-01-11T08:00:00Z"
        assertTrue(avisosPerdidos(d, agora).isEmpty())
        // Aviso velho demais nao ressuscita dias depois.
        val d2 = Dados()
        d2.alunos.add(aluno(10, inicio = "2027-01"))
        assertTrue(avisosPerdidos(d2, LocalDateTime.of(2027, 1, 20, 9, 0)).isEmpty())
    }

    @Test
    fun importacaoTemLimiteDeTamanho() {
        val pequeno = lerBackupLimitado(
            java.io.ByteArrayInputStream("{\"alunos\":[]}".toByteArray()),
            limite = 100,
        )
        assertEquals("{\"alunos\":[]}", pequeno)
        var estourou = false
        try {
            lerBackupLimitado(
                java.io.ByteArrayInputStream(ByteArray(200)),
                limite = 100,
            )
        } catch (e: IllegalStateException) {
            estourou = true
        }
        assertTrue(estourou)
    }

    @Test
    fun cascataSoPrimeirosVisiveis() {
        assertEquals(0, atrasoCascata(0))
        assertEquals(60, atrasoCascata(1))
        assertEquals(420, atrasoCascata(7))
        // Lista longa ou filtro: sem espera, sem buraco.
        assertEquals(-1, atrasoCascata(8))
        assertEquals(-1, atrasoCascata(50))
    }

    @Test
    fun tetosDeImportacaoEstrita() {
        val muitos = (1..MAX_ALUNOS + 1).joinToString(",") {
            """{"nome":"A$it","whats":"91999999999","dia":5}"""
        }
        assertNull(dadosDeJson("""{"alunos":[$muitos]}"""))
        assertNull(
            dadosDeJson(
                """{"alunos":[{"nome":"${"A".repeat(MAX_NOME + 1)}",""" +
                    """"whats":"91999999999","dia":5}]}""",
            ),
        )
        assertNull(
            dadosDeJson(
                """{"msgs":{"antes":"${"x".repeat(MAX_MSG + 1)}"},"alunos":[]}""",
            ),
        )
        // Valor acima do teto nao importa.
        assertNull(
            dadosDeJson(
                """{"valores":{"Informática Básica":${MAX_VALOR + 1}},"alunos":[]}""",
            ),
        )
        assertEquals(MAX_VALOR, parseValor("999999999"), 0.001)
    }

    @Test
    fun tetosDeMigracaoTolerante() {
        val muitos = (1..MAX_ALUNOS + 5).joinToString(",") {
            """{"nome":"A$it","whats":"91999999999","dia":5}"""
        }
        val r = dadosDeJsonTolerante("""{"alunos":[$muitos]}""")!!
        assertEquals(MAX_ALUNOS, r.dados.alunos.size)
        assertEquals(5, r.descartados)
        val longo = dadosDeJsonTolerante(
            """{"nomeUsuario":"${"N".repeat(200)}",""" +
                """"valores":{"Informática Básica":999999999},""" +
                """"msgs":{"antes":"${"x".repeat(2000)}"},""" +
                """"alunos":[{"nome":"${"A".repeat(200)}",""" +
                """"whats":"91999999999","dia":5}]}""",
        )!!
        assertEquals(MAX_NOME, longo.dados.nomeUsuario!!.length)
        assertEquals(MAX_MSG, longo.dados.msgAntes.length)
        assertEquals(MAX_NOME, longo.dados.alunos[0].nome.length)
        // Valor absurdo cai para o padrao, nao entra no aplicativo.
        assertEquals(150.0, longo.dados.valores[CURSO_BASICA]!!, 0.001)
    }

    @Test
    fun diaZeroNaLeituraViraDez() {
        val estrito = dadosDeJson(
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":0},""" +
                """{"nome":"Bia","whats":"91999999999","dia":"0"}]}""",
        )!!
        assertEquals(10, estrito.alunos[0].dia)
        assertEquals(10, estrito.alunos[1].dia)
        assertNull(
            dadosDeJson(
                """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":-1}]}""",
            ),
        )
        val tolerante = dadosDeJsonTolerante(
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":0}]}""",
        )!!
        assertEquals(10, tolerante.dados.alunos[0].dia)
    }

    @Test
    fun instanteComFusoNormalizaParaUtc() {
        assertEquals(
            "2027-01-05T15:00:00Z",
            normalizarInstante("2027-01-05T12:00:00-03:00"),
        )
        assertEquals(
            "2027-01-05T12:00:00Z",
            normalizarInstante("2027-01-05T12:00:00Z"),
        )
        assertNull(normalizarInstante("2027-01-05T12:00:00"))
        assertNull(normalizarInstante("ontem"))
        val estrito = dadosDeJson(
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":5,""" +
                """"pagos":{"2027-01":"2027-01-05T12:00:00-03:00"}}]}""",
        )!!
        assertEquals(
            "2027-01-05T15:00:00Z",
            estrito.alunos[0].pagos["2027-01"],
        )
        val tolerante = dadosDeJsonTolerante(
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":5,""" +
                """"pagos":{"2027-01":"2027-01-05T12:00:00-03:00"}}]}""",
        )!!
        assertEquals(
            "2027-01-05T15:00:00Z",
            tolerante.dados.alunos[0].pagos["2027-01"],
        )
    }

    @Test
    fun textoAvisoDatadoPeloDiaReal() {
        val venc = LocalDate.of(2027, 1, 31)
        // Virada de mes: dia 1 nao diz "vence hoje".
        val virada = tituloTextoAviso("Ana", venc, LocalDate.of(2027, 2, 1))
        assertEquals("Mensalidade vencida", virada.first)
        assertTrue(virada.second.contains("venceu ontem, dia 31/01"))
        val doisDias = tituloTextoAviso(
            "Ana",
            LocalDate.of(2027, 1, 10),
            LocalDate.of(2027, 1, 12),
        )
        assertTrue(doisDias.second.contains("venceu dia 10/01, ha 2 dias"))
        assertTrue(
            tituloTextoAviso("Ana", venc, venc).second
                .contains("vence hoje, dia 31/01"),
        )
        assertTrue(
            tituloTextoAviso("Ana", venc, LocalDate.of(2027, 1, 30))
                .second.contains("vence amanha, dia 31/01"),
        )
        assertTrue(
            tituloTextoAviso("Ana", venc, LocalDate.of(2027, 1, 28))
                .first.contains("vence em 3 dias"),
        )
        // Lembrete perdido na virada de mes usa o texto datado.
        val d = Dados()
        d.alunos.add(aluno(31, inicio = "2027-01"))
        val perdidos = avisosPerdidos(d, LocalDateTime.of(2027, 2, 1, 9, 0))
        assertEquals(1, perdidos.size)
        assertTrue(perdidos[0].texto.contains("venceu ontem, dia 31/01"))
    }

    @Test
    fun renovacaoSilenciosaRolaHorizonte() {
        assertEquals(
            LocalDateTime.of(2027, 2, 14, 6, 0),
            quandoRenovacao(LocalDateTime.of(2027, 1, 15, 23, 0)),
        )
    }

    @Test
    fun backupComBomImporta() {
        val texto = "\uFEFF" +
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":5}]}"""
        assertEquals(1, dadosDeJson(texto)!!.alunos.size)
        assertEquals(1, dadosDeJsonTolerante(texto)!!.dados.alunos.size)
    }

    @Test
    fun dadoForaDoPadraoNaoEhGravavel() {
        // Numero com digito a mais, nome e mensagem acima do teto:
        // gravar assim faria a proxima abertura recusar todos.
        val d = Dados()
        d.alunos.add(
            Aluno("Ana", "", "919999999999", CURSO_BASICA, 5, "2027-01"),
        )
        assertFalse(jsonGravavel(dadosParaJson(d)))
        val e = Dados(msgAntes = "x".repeat(MAX_MSG + 1))
        assertFalse(jsonGravavel(dadosParaJson(e)))
        val ok = Dados()
        ok.alunos.add(aluno())
        assertTrue(jsonGravavel(dadosParaJson(ok)))
    }

    @Test
    fun tetoDeAlarmesAgendaOsMaisProximos() {
        // 100 alunos x 4 meses x 3 momentos = 1200 avisos, acima dos
        // 500 alarmes por aplicativo do Android: agenda o teto com
        // os mais proximos, todos os alunos no primeiro mes.
        val d = Dados()
        repeat(100) { i ->
            d.alunos.add(
                Aluno(
                    "Aluno $i", "", "91999999999", CURSO_BASICA, 10,
                    "2027-01",
                ),
            )
        }
        val todos = avisosPara(d, LocalDateTime.of(2027, 1, 1, 0, 0))
        assertEquals(1200, todos.size)
        val selecionados = selecionarAvisosParaAgendar(todos)
        assertEquals(MAX_ALARMES_AGENDADOS, selecionados.size)
        assertTrue(MAX_ALARMES_AGENDADOS < 500)
        val janeiro = selecionados.filter { it.quando.monthValue == 1 }
        assertEquals(300, janeiro.size)
        assertTrue(
            selecionados.all {
                it.quando <= LocalDateTime.of(2027, 2, 11, 6, 0)
            },
        )
        // Lista pequena passa inteira, ordenada pelo horario.
        val poucos = selecionarAvisosParaAgendar(todos.take(3))
        assertEquals(3, poucos.size)
        assertEquals(poucos.sortedBy { it.quando }, poucos)
    }

    @Test
    fun chaveAvisoDistingueDiaECurso() {
        // Mesmo nome e mesmo WhatsApp, dias e cursos diferentes: as
        // chaves nao podem colidir, senao um aviso valida pelo outro.
        val d = Dados()
        d.alunos.add(
            Aluno("Ana", "", "91999999999", CURSO_BASICA, 5, "2027-01"),
        )
        d.alunos.add(
            Aluno("Ana", "", "91999999999", CURSO_AVANCADA, 20, "2027-01"),
        )
        val avisos = avisosPara(d, LocalDateTime.of(2027, 1, 1, 0, 0))
            .filter { it.mes == "2027-01" && it.momento == 1 }
        assertEquals(2, avisos.size)
        assertEquals(2, avisos.map { it.chave }.toSet().size)
    }

    @Test
    fun backupComLixoDepoisDoObjetoNaoImporta() {
        val valido =
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":5}]}"""
        assertEquals(1, dadosDeJson(valido + "\n\n")!!.alunos.size)
        // Objeto colado ou lixo depois do fim nao importa pela metade.
        assertNull(dadosDeJson(valido + " lixo"))
        assertNull(dadosDeJson(valido + valido))
        // Aninhamento absurdo e arquivo corrompido, nao quebra.
        assertNull(
            dadosDeJson(
                """{"alunos":""" + "[".repeat(50000) + "]".repeat(50000) + "}",
            ),
        )
        assertNull(
            dadosDeJsonTolerante(
                """{"alunos":""" + "[".repeat(50000) + "]".repeat(50000) + "}",
            ),
        )
    }

    @Test
    fun backupEmOutraCodificacaoNaoImportaQuebrado() {
        val utf8 = lerBackupLimitado(
            java.io.ByteArrayInputStream(
                """{"nomeUsuario":"Informática","alunos":[]}"""
                    .toByteArray(Charsets.UTF_8),
            ),
        )
        assertTrue(utf8.contains("Informática"))
        // ANSI/Latin-1 decodificado com substituicao trocaria nome e
        // curso em silencio: recusa como nao reconhecido.
        var recusou = false
        try {
            lerBackupLimitado(
                java.io.ByteArrayInputStream(
                    """{"nomeUsuario":"Informática","alunos":[]}"""
                        .toByteArray(Charsets.ISO_8859_1),
                ),
            )
        } catch (e: IllegalStateException) {
            recusou = true
        }
        assertTrue(recusou)
    }

    @Test
    fun valorColadoComEspacoInquebravel() {
        assertEquals(1500.0, parseValor("R$\u00A01.500,00"), 0.001)
        assertEquals(1500.0, parseValor("1\u00A0500,00"), 0.001)
        assertEquals(150.0, parseValor("R$\u202F150,00"), 0.001)
    }

    @Test
    fun mensagemNaoSubstituiPlaceholderDoCadastro() {
        val d = Dados()
        val a = Aluno(
            "Ana", "{valor}", "91999999999", CURSO_BASICA, 10, "2027-01",
        )
        val texto = mensagemCobranca(d, a, LocalDate.of(2027, 1, 7))
        assertTrue(texto.startsWith("Olá, {valor}!"))
        assertTrue(texto.contains("R$ 150,00"))
    }

    @Test
    fun whatsComDigitoDeOutroAlfabeto() {
        // 91 + nove digitos, em algarismos arabico-indicos colados.
        val colado = "\u0669\u0661" + "\u0669".repeat(9)
        assertEquals("55" + "91" + "9".repeat(9), numeroWhats(colado))
    }

    @Test
    fun valorNaoFinitoNaoDerrubaGravacao() {
        val d = Dados()
        d.valores[CURSO_BASICA] = Double.NaN
        d.valores[CURSO_AVANCADA] = Double.POSITIVE_INFINITY
        // Serializa sem lancar e a leitura cai para o padrao.
        val lido = dadosDeJson(dadosParaJson(d))!!
        assertEquals(150.0, lido.valores[CURSO_BASICA]!!, 0.001)
        assertEquals(200.0, lido.valores[CURSO_AVANCADA]!!, 0.001)
    }

    @Test
    fun cadastroDuplicadoIdenticoAvisaUmaVez() {
        val d = Dados()
        repeat(2) {
            d.alunos.add(
                Aluno(
                    "Ana", "", "91999999999", CURSO_BASICA, 10,
                    "2027-01",
                ),
            )
        }
        val janeiro = avisosPara(d, LocalDateTime.of(2027, 1, 1, 0, 0))
            .filter { it.mes == "2027-01" }
        assertEquals(3, janeiro.size)
        val perdidos = avisosPerdidos(d, LocalDateTime.of(2027, 1, 11, 9, 0))
        assertEquals(1, perdidos.size)
    }

    @Test
    fun migracaoNaoParteEmojiNoLimite() {
        val nome = "A".repeat(MAX_NOME - 1) + "\uD83D\uDE00"
        val r = dadosDeJsonTolerante(
            """{"alunos":[{"nome":"$nome","whats":"91999999999","dia":5}]}""",
        )!!
        assertEquals(MAX_NOME - 1, r.dados.alunos[0].nome.length)
        assertFalse(r.dados.alunos[0].nome.last().isHighSurrogate())
    }

    @Test
    fun avisosAtravessamViradaDeAno() {
        val d = Dados()
        d.alunos.add(aluno(10, inicio = "2027-12"))
        val avisos = avisosPara(d, LocalDateTime.of(2027, 12, 20, 0, 0))
        assertTrue(
            avisos.any {
                it.mes == "2028-01" &&
                    it.quando == LocalDateTime.of(2028, 1, 7, 6, 0)
            },
        )
        // Lembrete perdido de dezembro lembra em janeiro.
        val d2 = Dados()
        d2.alunos.add(aluno(31, inicio = "2027-12"))
        val perdidos = avisosPerdidos(d2, LocalDateTime.of(2028, 1, 1, 9, 0))
        assertEquals(1, perdidos.size)
        assertEquals("2027-12", perdidos[0].mes)
        assertTrue(perdidos[0].texto.contains("venceu ontem, dia 31/12"))
    }

    @Test
    fun diaZeroViraDez() {
        assertEquals(10, diaSalvar("0"))
        assertEquals(10, diaSalvar(""))
        assertEquals(10, diaSalvar("abc"))
        assertEquals(1, diaSalvar("1"))
        assertEquals(31, diaSalvar("31"))
        assertEquals(31, diaSalvar("99"))
    }

    @Test
    fun mensagemSingularNaoMutaCadastroNemModelo() {
        val d = Dados()
        val a = Aluno(
            "Ana", "em 1 dias", "91999999999", CURSO_BASICA, 10,
            "2027-01",
        )
        // 1 dia: singular no modelo, responsavel intacto.
        val umDia = mensagemCobranca(d, a, LocalDate.of(2027, 1, 9))
        assertTrue(umDia.startsWith("Olá, em 1 dias!"))
        assertTrue(umDia.contains("vence em 1 dia, no dia 10/01"))
        // Modelo personalizado com {dias} dias tambem singulariza.
        d.msgAntes = "faltam {dias} dias, {nome}"
        assertEquals(
            "faltam 1 dia, em 1 dias",
            mensagemCobranca(d, a, LocalDate.of(2027, 1, 9)),
        )
        // Com outro numero, texto literal do modelo nao muda.
        d.msgAntes = "em 1 dias ou em {dias} dias"
        assertEquals(
            "em 1 dias ou em 3 dias",
            mensagemCobranca(d, a, LocalDate.of(2027, 1, 7)),
        )
    }

    @Test
    fun whatsEstrangeiroNaoViraNumeroBrasileiro() {
        // +1 com 11 digitos viraria DDD 14 e cobraria outra pessoa:
        // nao envia, mas o cadastro continua legivel no backup.
        assertTrue(whatsValido("+1 415 555 0132"))
        assertEquals("", numeroWhats("+1 415 555 0132"))
        assertTrue(whatsValido("+55 91 99999-9999"))
        // Valor e iniciais com texto colado de outro aplicativo.
        assertEquals(150.0, parseValor("\u0661\u0665\u0660"), 0.001)
        assertEquals("AM", iniciais("ana\tmaria"))
        assertEquals("AM", iniciais("ana\u00A0maria"))
    }

    @Test
    fun valorTortoNaoViraNaNNemResumo() {
        val d = Dados()
        d.valores[CURSO_BASICA] = Double.NaN
        d.valores[CURSO_AVANCADA] = 220.0
        assertEquals(220.0, valorDoAluno(d, aluno(10)), 0.001)
        d.valores[CURSO_AVANCADA] = Double.POSITIVE_INFINITY
        assertEquals(0.0, valorDoAluno(d, aluno(10)), 0.001)
        assertTrue(
            mensagemCobranca(d, aluno(10), LocalDate.of(2027, 1, 7))
                .contains("R$ 0,00"),
        )
    }

    @Test
    fun pagoQueNaoETextoNaoRecusaBackupInteiro() {
        val d = dadosDeJson(
            """{"alunos":[{"nome":"Ana","whats":"91999999999","dia":5,""" +
                """"pagos":{"2027-01":null,"2026-12":123,""" +
                """"2026-11":true,"2026-10":"2026-10-05T12:00:00Z"}}]}""",
        )!!
        assertEquals(1, d.alunos.size)
        assertEquals(setOf("2026-10"), d.alunos[0].pagos.keys)
    }

    @Test
    fun surrogateSoltoNaoQuebraArquivoNemVoltaTrocado() {
        assertEquals(
            "\uD83D\uDE00",
            semSurrogateSolto("\uD83D\uDE00"),
        )
        val d = Dados()
        d.alunos.add(
            Aluno(
                "\uD800Ana", "", "91999999999", CURSO_BASICA, 5,
                "2027-01",
            ),
        )
        val json = dadosParaJson(d)
        assertFalse(json.contains('\uD800'))
        val lido = dadosDeJson(json)!!
        assertEquals("\uFFFDAna", lido.alunos[0].nome)
        // Ida e volta de novo nao muda mais nada.
        assertEquals(
            "\uFFFDAna",
            dadosDeJson(dadosParaJson(lido))!!.alunos[0].nome,
        )
    }

    @Test
    fun reservaRecuperaArquivoQueSumiuNoMeioDaEscrita() {
        val pasta = java.io.File.createTempFile("qualifica", "")
        pasta.delete()
        pasta.mkdirs()
        try {
            val destino = java.io.File(pasta, "qualifica-dados.json")
            val reserva = java.io.File(
                pasta, "qualifica-dados.json.bak",
            )
            reserva.writeText("{\"alunos\":[]}")
            assertTrue(recuperarReservaSeFaltar(destino))
            assertEquals("{\"alunos\":[]}", destino.readText())
            // Com o principal presente, a reserva nao passa por cima.
            reserva.writeText("velho")
            assertFalse(recuperarReservaSeFaltar(destino))
            assertEquals("{\"alunos\":[]}", destino.readText())
        } finally {
            pasta.listFiles()?.forEach { it.delete() }
            pasta.delete()
        }
    }

    @Test
    fun gravacaoNaoPassaDoTetoDeLeitura() {
        // "a" com acento sao 2 bytes em UTF-8: o teto e em bytes,
        // igual ao da leitura do arquivo proprio.
        val acento = "\u00E1".toByteArray(Charsets.UTF_8)
        assertFalse(bytesCabemNoArquivo(acento, limite = 1))
        assertTrue(bytesCabemNoArquivo(acento, limite = 2))
        assertFalse(bytesCabemNoArquivo(ByteArray(101), limite = 100))
    }

    @Test
    fun chaveAvisoDistingueEscapeEIgualaFormatacao() {
        // "Ana|Maria" e "Ana/Maria" nao dividem a chave.
        val d = Dados()
        d.alunos.add(
            Aluno(
                "Ana|Maria", "", "91999999999", CURSO_BASICA, 10,
                "2027-01",
            ),
        )
        d.alunos.add(
            Aluno(
                "Ana/Maria", "", "91999999999", CURSO_BASICA, 10,
                "2027-01",
            ),
        )
        val distintos = avisosPara(d, LocalDateTime.of(2027, 1, 1, 0, 0))
            .filter { it.mes == "2027-01" && it.momento == 1 }
        assertEquals(2, distintos.size)
        // Mesmo numero com outra formatacao e o mesmo cadastro:
        // um aviso por momento, sem duplicar.
        val e = Dados()
        e.alunos.add(
            Aluno(
                "Ana", "", "(91) 99999-9999", CURSO_BASICA, 10,
                "2027-01",
            ),
        )
        e.alunos.add(
            Aluno(
                "Ana", "", "+55 91 99999-9999", CURSO_BASICA, 10,
                "2027-01",
            ),
        )
        val janeiro = avisosPara(e, LocalDateTime.of(2027, 1, 1, 0, 0))
            .filter { it.mes == "2027-01" }
        assertEquals(3, janeiro.size)
    }

    @Test
    fun avisoEntregueAtrasadoNaoDuplicaOSeguinte() {
        val a = aluno(10, inicio = "2027-01")
        val mes = YearMonth.of(2027, 1)
        // No horario certo nenhum extra: os tres momentos seguem.
        assertTrue(
            chavesExtrasAvisoAtrasado(
                a, mes, 0, LocalDate.of(2027, 1, 7),
            ).isEmpty(),
        )
        assertTrue(
            chavesExtrasAvisoAtrasado(
                a, mes, 1, LocalDate.of(2027, 1, 10),
            ).isEmpty(),
        )
        // 3 dias antes chegando no dia cobre o aviso do dia;
        // chegando depois cobre o dia e o de vencida.
        assertEquals(
            1,
            chavesExtrasAvisoAtrasado(
                a, mes, 0, LocalDate.of(2027, 1, 10),
            ).size,
        )
        assertEquals(
            2,
            chavesExtrasAvisoAtrasado(
                a, mes, 0, LocalDate.of(2027, 1, 11),
            ).size,
        )
        // Aviso do dia entregue no dia seguinte cobre o lembrete
        // perdido de vencida, sem segunda notificacao igual.
        val extras = chavesExtrasAvisoAtrasado(
            a, mes, 1, LocalDate.of(2027, 1, 11),
        ).toSet()
        val d = Dados()
        d.alunos.add(a)
        assertTrue(
            avisosPerdidos(
                d, LocalDateTime.of(2027, 1, 11, 9, 0), extras,
            ).isEmpty(),
        )
    }

    @Test
    fun lembretePerdidoTemTetoPorVez() {
        val muitos = (1..50).map {
            Aviso(it, "titulo", "texto", LocalDateTime.of(2027, 1, 11, 6, 0))
        }
        val limitados = limitarLembretesPerdidos(muitos)
        assertEquals(MAX_LEMBRETES_POR_VEZ, limitados.size)
        assertEquals(1, limitados.first().id)
    }

    @Test
    fun mesclaAlunosDasDuasOrigens() {
        val principal = Dados()
        principal.alunos.add(aluno(pagos = mutableMapOf(
            "2027-01" to "2027-01-05T12:00:00Z",
        )))
        val reserva = Dados()
        reserva.alunos.add(aluno(pagos = mutableMapOf(
            "2026-12" to "2026-12-05T12:00:00Z",
        )))
        reserva.alunos.add(
            Aluno("Beto", "", "91988887777", CURSO_BASICA, 10, "2026-12"),
        )
        val mesclado = mesclarAlunosAntigos(principal, reserva)
        assertEquals(2, mesclado.alunos.size)
        assertEquals(2, mesclado.alunos[0].pagos.size)
    }

    @Test
    fun inicioComEspacosImporta() {
        val d = Dados()
        d.alunos.add(aluno())
        val json = dadosParaJson(d).replace(
            "\"2026-12\"", "\" 2026-12 \"",
        )
        assertEquals(1, dadosDeJson(json)?.alunos?.size)
    }

    @Test
    fun podaNaoApagaPagamentoRecemMarcado() {
        // Meses futuros importados enchem o teto: o mes atual e o
        // menor da lista e a poda antiga apagava o Recebi novo.
        val a = aluno()
        for (i in 0 until MAX_PAGOS_POR_ALUNO) {
            val mes = YearMonth.of(2027, 2).plusMonths(i.toLong())
            a.pagos[chaveMes(mes)] = "2027-01-05T12:00:00Z"
        }
        a.pagos["2027-01"] = "2027-01-05T12:00:00Z"
        podarPagos(a, "2027-01")
        assertEquals(MAX_PAGOS_POR_ALUNO, a.pagos.size)
        assertTrue(pagoNoMes(a, "2027-01"))
        assertFalse(pagoNoMes(a, "2027-02"))
    }

    @Test
    fun antigosJaAdotadosNaoSaoNovidade() {
        val atuais = Dados()
        atuais.alunos.add(aluno(pagos = mutableMapOf(
            "2026-12" to "2026-12-05T12:00:00Z",
            "2027-01" to "2027-01-05T12:00:00Z",
        )))
        val mesmos = Dados()
        mesmos.alunos.add(aluno(pagos = mutableMapOf(
            "2026-12" to "2026-12-05T12:00:00Z",
        )))
        assertTrue(antigosJaAdotados(atuais, mesmos))
        val comNovo = Dados()
        comNovo.alunos.add(
            Aluno("Beto", "", "91988887777", CURSO_BASICA, 10, "2026-12"),
        )
        assertFalse(antigosJaAdotados(atuais, comNovo))
        val pagoQueFalta = Dados()
        pagoQueFalta.alunos.add(aluno(pagos = mutableMapOf(
            "2027-02" to "2027-02-05T12:00:00Z",
        )))
        assertFalse(antigosJaAdotados(atuais, pagoQueFalta))
    }

    @Test
    fun pagoDeQuemNaoComecouNaoContaEmLugarNenhum() {
        // Resumo, comparativo e historico com a mesma regra.
        val a = aluno(10, inicio = "2027-03", pagos = mutableMapOf(
            "2026-12" to "2026-12-05T12:00:00Z",
            "2027-01" to "2027-01-05T12:00:00Z",
        ))
        assertFalse(pagoContaNoMes(a, YearMonth.of(2027, 1)))
        assertFalse(pagoContaNoMes(a, YearMonth.of(2026, 12)))
        val d = Dados()
        d.alunos.add(a)
        val r = resumoMes(d, LocalDate.of(2027, 1, 20))
        assertEquals(0.0, r.recebido, 0.001)
        assertEquals(0, r.pagos)
        assertEquals("sem dados", r.comparativo)
    }

    @Test
    fun valorImportadoNaoArredondaAoSalvar() {
        assertEquals("150,005", formatarValorCampo(150.005))
        assertEquals(150.005, parseValor(formatarValorCampo(150.005)), 0.0001)
        assertEquals("150,5", formatarValorCampo(150.5))
        assertEquals("150", formatarValorCampo(150.0))
        assertEquals("0,1", formatarValorCampo(0.1))
    }

    @Test
    fun aparoSeguroNaoParteEmojiNemDeixaEspacoColado() {
        assertEquals("Ana", apararTexto("\u00A0Ana\u202F"))
        val familia = "Ana \uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67"
        val cortado = cortarTextoSeguro(familia, 6)
        assertEquals("Ana ", cortado)
        assertEquals(
            "Ana",
            cortarTextoSeguro("Ana\uD83D\uDE00", 4),
        )
        assertEquals(
            "Ana \uD83D\uDE00",
            cortarTextoSeguro("Ana \uD83D\uDE00", 6),
        )
    }

    @Test
    fun subtituloDia31EmFevereiroMostra28() {
        assertEquals(
            28,
            diaVencimentoReferencia(
                aluno(31), LocalDate.of(2027, 2, 10),
            ),
        )
        assertEquals(
            31,
            diaVencimentoReferencia(
                aluno(31, inicio = "2027-03"),
                LocalDate.of(2027, 2, 10),
            ),
        )
    }

    @Test
    fun chaveMesNaoDependeDoIdiomaDoAparelho() {
        val antes = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(
                java.util.Locale("ar", "EG"),
            )
            assertEquals(
                "2027-01", chaveMes(YearMonth.of(2027, 1)),
            )
        } finally {
            java.util.Locale.setDefault(antes)
        }
    }

    @Test
    fun copiaCorrompidaSoRegravaSeMudou() {
        val pasta = java.nio.file.Files.createTempDirectory(
            "qualifica-teste",
        ).toFile()
        try {
            val origem = java.io.File(pasta, "dados.json")
            val copia = java.io.File(pasta, "copia.json")
            origem.writeText("{quebrado")
            copia.writeText("{quebrado")
            assertTrue(arquivosIguais(origem, copia))
            copia.writeText("{outro")
            assertFalse(arquivosIguais(origem, copia))
            assertFalse(
                arquivosIguais(origem, java.io.File(pasta, "falta")),
            )
        } finally {
            pasta.deleteRecursively()
        }
    }
}
