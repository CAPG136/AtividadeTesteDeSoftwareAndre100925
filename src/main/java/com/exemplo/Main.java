package com.exemplo;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        // --- Cenário de Exemplo Completo ---
        Produto tv = new Produto("TV 50 Polegadas", 2800.00, "ELETRONICO", 5, true);
        Produto livro = new Produto("Código Limpo", 85.00, "LIVRO", 10, true);
        Cupom cupom = new Cupom("NATAL20", 20.0, 500.0, LocalDate.now().plusMonths(1));

        Pedido meuPedido = new Pedido("INTERIOR");
        try {
            meuPedido.adicionarItem(tv, 1);
            meuPedido.adicionarItem(livro, 2); // 2 * 85 = 170
            meuPedido.setCupom(cupom);

            double subtotal = meuPedido.calcularSubtotal(); // 2800 + 170 = 2970.00
            double desconto = meuPedido.calcularDescontoCupom(); // 20% de 2970 = 594, teto é 500. Desconto = 500.00
            double imposto = meuPedido.calcularImposto(); // 18% sobre a TV (2800) = 504.00
            double frete = meuPedido.calcularFrete(); // Subtotal > 200 -> Frete = 0.00
            double cashback = meuPedido.calcularCashback(); // Tem cupom -> Cashback = 0.00
            double total = meuPedido.calcularTotalFinal(); // 2970 - 500 + 504 + 0 = 2974.00

            System.out.println("--- Resumo do Pedido ---");
            System.out.printf("Subtotal: R$ %.2f%n", subtotal);
            System.out.printf("Desconto: -R$ %.2f%n", desconto);
            System.out.printf("Imposto (ICMS): +R$ %.2f%n", imposto);
            System.out.printf("Frete: +R$ %.2f%n", frete);
            System.out.println("-------------------------");
            System.out.printf("TOTAL A PAGAR: R$ %.2f%n", total);
            System.out.printf("Cashback recebido: R$ %.2f%n", cashback);

        } catch (RegraNegocioException e) {
            System.err.println("Erro no pedido: " + e.getMessage());
        }
    }
}