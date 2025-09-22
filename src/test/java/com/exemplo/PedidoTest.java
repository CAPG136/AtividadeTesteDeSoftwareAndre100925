package com.exemplo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

class PedidoTest {

    // Produtos e cupons para reuso nos testes
    Produto eletronico = new Produto("Smart TV", 2100.00, "ELETRONICO", 10, true);
    Produto mobilia = new Produto("Sofá", 1500.00, "MOBILIA", 5, true);
    Produto livro = new Produto("Livro Java", 90.00, "LIVRO", 20, true);
    Cupom cupomValido = new Cupom("DESC15", 15.0, 100.0, LocalDate.now().plusDays(5));

    @Test
    void deveCalcularImpostoApenasParaProdutosEletronicos() {
        Pedido pedido = new Pedido("CAPITAL");
        pedido.adicionarItem(eletronico, 1); // Subtotal 2100. Imposto 18% = 378
        pedido.adicionarItem(mobilia, 1);   // Subtotal 1500. Imposto = 0

        // assertEquals(valorEsperado, valorCalculado, "Mensagem de erro opcional")
        assertEquals(378.0, pedido.calcularImposto());
    }

    @Test
    void naoDeveCalcularImpostoParaPedidoSemEletronicos() {
        Pedido pedido = new Pedido("CAPITAL");
        pedido.adicionarItem(mobilia, 1);
        pedido.adicionarItem(livro, 2);

        assertEquals(0.0, pedido.calcularImposto());
    }

    @Test
    void deveCalcularFreteGratisParaSubtotalAcimaDe200() {
        Pedido pedido = new Pedido("CAPITAL");
        pedido.adicionarItem(eletronico, 1); // Subtotal = 2100.00

        assertEquals(0.0, pedido.calcularFrete());
    }

    @Test
    void deveCalcularFreteDe30ReaisParaRegiaoInterior() {
        Pedido pedido = new Pedido("INTERIOR");
        pedido.adicionarItem(livro, 1); // Subtotal = 90.00

        assertEquals(30.0, pedido.calcularFrete());
    }

    @Test
    void deveCalcularFreteDe20ReaisParaOutrasRegioes() {
        Pedido pedido = new Pedido("CAPITAL");
        pedido.adicionarItem(livro, 1); // Subtotal = 90.00

        assertEquals(20.0, pedido.calcularFrete());
    }

    @Test
    void deveAplicarCashbackQuandoNaoHouverCupom() {
        Pedido pedido = new Pedido("CAPITAL");
        pedido.adicionarItem(livro, 2); // Subtotal = 180.00
        // Cashback 1% = 1.80

        assertEquals(1.80, pedido.calcularCashback());
    }

    @Test
    void naoDeveAplicarCashbackQuandoHouverCupom() {
        Pedido pedido = new Pedido("CAPITAL");
        pedido.adicionarItem(livro, 2);
        pedido.setCupom(cupomValido);

        assertEquals(0.0, pedido.calcularCashback());
    }

    @Test
    void deveLancarExcecaoParaTotalFinalMenorQue10() {
        Produto produtoBarato = new Produto("Chiclete", 0.50, "DOCE", 50, true);
        Pedido pedido = new Pedido("CAPITAL"); // Frete = 20
        pedido.adicionarItem(produtoBarato, 1); // Subtotal = 0.50
        // Total = 0.50 + 20.00 = 20.50 (OK)

        Produto produto9Reais = new Produto("Salgado", 9.0, "COMIDA", 10, true);
        Pedido pedidoInvalido = new Pedido("CAPITAL"); // Frete = 20
        pedidoInvalido.adicionarItem(produto9Reais, 1);
        // Subtotal = 9. Total = 9 + 20 = 29 (OK)
        // Hmm, a regra é sobre o VALOR FINAL. Vamos ajustar o teste.

        // Cenário correto: subtotal de 9.99 com frete grátis
        Produto produtoQuase10 = new Produto("Produto caro", 210.0, "LIVRO", 10, true);
        Cupom cupomAlto = new Cupom("DESCONTAO", 96.0, 300.0, LocalDate.now().plusDays(1));
        Pedido pedidoFinalInvalido = new Pedido("CAPITAL");
        pedidoFinalInvalido.adicionarItem(produtoQuase10, 1); // Subtotal 210
        pedidoFinalInvalido.setCupom(cupomAlto); // Desconto 96% de 210 = 201.60
        // Total = 210 - 201.60 = 8.40. Frete grátis. Imposto zero.

        // assertThrows verifica se o código dentro do lambda lança a exceção esperada.
        assertThrows(RegraNegocioException.class, () -> {
            pedidoFinalInvalido.calcularTotalFinal();
        });
    }

    @Test
    void deveCalcularTotalFinalCorretamente() {
        Pedido pedido = new Pedido("INTERIOR");
        pedido.adicionarItem(livro, 2); // Subtotal: 180.00
        pedido.setCupom(cupomValido);    // Desconto 15% de 180 = 27.00
        // Subtotal < 200 -> Frete = 30.00
        // Sem eletronico -> Imposto = 0.00
        // Com cupom -> Cashback = 0.00

        // Total = 180.00 (subtotal) - 27.00 (desconto) + 0.00 (imposto) + 30.00 (frete)
        // Total esperado = 183.00

        assertEquals(183.00, pedido.calcularTotalFinal());
    }
}