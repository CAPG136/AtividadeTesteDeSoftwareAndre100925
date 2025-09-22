package com.exemplo;
import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private List<ItemPedido> itens;
    private Cupom cupom;
    private String regiao;

    public Pedido(String regiao) {
        this.itens = new ArrayList<>();
        this.regiao = regiao;
    }

    public void adicionarItem(Produto produto, int quantidade) {
        if (!produto.isAtivo()) {
            throw new RegraNegocioException("Não é possível adicionar produto inativo: " + produto.getNome());
        }
        if (produto.getEstoque() < quantidade) {
            throw new RegraNegocioException("Estoque insuficiente para o produto: " + produto.getNome() + ". Disponível: " + produto.getEstoque());
        }
        this.itens.add(new ItemPedido(produto, quantidade));
    }

    public double calcularSubtotal() {
        return this.itens.stream()
                .mapToDouble(ItemPedido::getSubtotal)
                .sum();
    }

    public double calcularDescontoCupom() {
        if (this.cupom == null || this.cupom.isExpirado()) {
            return 0.0;
        }
        double subtotal = calcularSubtotal();
        if (subtotal == 0) {
            return 0.0;
        }
        double descontoCalculado = subtotal * (this.cupom.getPercentualDesconto() / 100.0);
        double tetoDoCupom = this.cupom.getTetoDesconto();
        return Math.min(descontoCalculado, tetoDoCupom);
    }

    public double calcularImposto() {
        double impostoTotal = 0.0;
        for (ItemPedido item : this.itens) {
            if (item.getProduto().getCategoria().equalsIgnoreCase("ELETRONICO")) {
                impostoTotal += item.getSubtotal() * 0.18; // 18% de ICMS
            }
        }
        return impostoTotal;
    }

    public double calcularFrete() {
        double subtotal = calcularSubtotal();
        if (subtotal >= 200.0) {
            return 0.0;
        }
        if (this.regiao.equalsIgnoreCase("INTERIOR")) {
            return 30.0;
        } else {
            return 20.0;
        }
    }

    public double calcularCashback() {
        if (this.cupom != null) {
            return 0.0;
        }
        return calcularSubtotal() * 0.01;
    }

    public double calcularTotalFinal() {
        double subtotal = calcularSubtotal();
        if (subtotal == 0) {
            return 0.0;
        }
        double total = subtotal
                - calcularDescontoCupom()
                + calcularImposto()
                + calcularFrete();

        if (total < 10.0) {
            throw new RegraNegocioException("O valor total do pedido deve ser de no mínimo R$ 10,00. Total calculado: " + total);
        }
        return total;
    }

    // Adicione ou substitua este bloco no final da sua classe Pedido

    // Getters e Setters
    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setCupom(Cupom cupom) {
        this.cupom = cupom;
    }

    public String getRegiao() {
        return regiao;
    }
}