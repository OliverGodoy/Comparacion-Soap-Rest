package com.desarrolloweb.soap.endpoint;

import com.desarrolloweb.soap.model.SumaRequest;
import com.desarrolloweb.soap.model.SumaResponse;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

// @Endpoint le dice a Spring: "esta clase maneja mensajes SOAP entrantes"
// (es una variante especializada de @Component, así que Spring la detecta
// automáticamente al escanear el proyecto, sin que la registres a mano)
@Endpoint
public class SumaEndpoint {

    // Debe ser IDÉNTICO, letra por letra, al targetNamespace de tu suma.xsd
    private static final String NAMESPACE_URI = "http://tutorial.example.com/soap/suma";

    // @PayloadRoot es el "enrutador": este método SOLO se ejecuta cuando
    // llega un XML cuyo elemento raíz es <sumaRequest> en ese namespace.
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "sumaRequest")
    @ResponsePayload
    public SumaResponse sumar(@RequestPayload SumaRequest request) {
        double resultado = request.getNumero1() + request.getNumero2();

        SumaResponse response = new SumaResponse();
        response.setResultado(resultado);
        return response;
    }
}
