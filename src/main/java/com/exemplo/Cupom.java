package com.exemplo;
import java.time.LocalDate;

public class Cupom {
    private String codigo;
    private double percentualDesconto;
    private double tetoDesconto;
    private LocalDate dataexpiracao;

    public Cupom(String codigo, double percentualDesconto, double tetoDesconto, LocalDate dataexpiracao){
        this.codigo = codigo;
        this.percentualDesconto = percentualDesconto;
        this.tetoDesconto = tetoDesconto;
        this.dataexpiracao = dataexpiracao;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public double getPercentualDesconto() {
        return percentualDesconto;
    }

    public void setPercentualDesconto(double percentualDesconto) {
        this.percentualDesconto = percentualDesconto;
    }

    public double getTetoDesconto() {
        return tetoDesconto;
    }

    public void setTetoDesconto(double tetoDesconto) {
        this.tetoDesconto = tetoDesconto;
    }

    public LocalDate getDataexpiracao() {
        return dataexpiracao;
    }

    public void setDataexpiracao(LocalDate dataexpiracao) {
        this.dataexpiracao = dataexpiracao;
    }

    public boolean isExpirado(){
        return LocalDate.now().isAfter(dataexpiracao);
    }
}
