package com.desarrolloweb.rest.dto;

public class SumaResponse {
    private Double resultado;

    public SumaResponse(){
    }
    public SumaResponse(Double resultado){
       this.resultado = resultado;
    }

    public Double getResultado() {
        return resultado;
    }

    public void setResultado(Double resultado) {
        this.resultado = resultado;
    }

}
