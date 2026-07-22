# Comparación SOAP vs REST — Suma de dos números

Proyecto académico que implementa la misma operación (sumar dos números) usando dos estilos de servicio distintos:

- **SOAP** (Contract-First, con Spring-WS): el contrato se define primero como un XSD, y a partir de él se genera el WSDL y el código Java.
- **REST** (Spring Boot Web): un recurso HTTP simple que recibe y devuelve JSON.

## 📋 Requisitos del proyecto

- **Java**: 17
- **Gestor de dependencias**: Maven 3.9.9
- **Framework**: Spring Boot 3.3.4
- **Cliente de pruebas REST**: Bruno
- **Cliente de pruebas SOAP**: SoapUI (versión Open Source)

## 📁 Estructura del repositorio

```
comparacion-soap-rest/
│
├── README.md
├── .gitignore
├── pom.xml                     <- agregador Maven (packaging=pom)
│
├── soap/                       <- módulo Maven independiente (puerto 8081)
│   ├── pom.xml
│   ├── test-requests/
│   │   └── sumaRequest.xml     <- sobre SOAP de ejemplo para curl
│   └── src/main/
│       ├── java/com/desarrolloweb/soap/
│       │   ├── SoapApplication.java
│       │   ├── config/WebServiceConfig.java
│       │   └── endpoint/SumaEndpoint.java
│       └── resources/
│           ├── application.properties
│           └── xsd/suma.xsd    <- el contrato (fuente de verdad)
│
├── rest/                       <- módulo Maven independiente (puerto 8082)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/desarrolloweb/rest/
│       │   ├── RestApplication.java
│       │   ├── controller/SumaController.java
│       │   └── dto/{SumaRequest,SumaResponse}.java
│       └── resources/application.properties
│
├── wsdl/
│   └── servicio.wsdl           <- copia estática del WSDL generado
│
└── docs/
    └── capturas/
        ├── soapui-prueba.png
        ├── bruno-post.png
        └── bruno-get.png
```

## ▶️ Instrucciones para ejecutar el proyecto

### Importar en IntelliJ IDEA
1. `File → Open` y selecciona la carpeta raíz `comparacion-soap-rest`.
2. IntelliJ detecta automáticamente los módulos `soap` y `rest`.

### Compilar (genera las clases JAXB del módulo SOAP)
```bash
mvn clean install
```
> Este paso es clave para `soap`: el plugin `jaxb2-maven-plugin` lee `suma.xsd`
> y genera las clases `SumaRequest`/`SumaResponse` en `soap/target/generated-sources/jaxb`.

### Levantar el servicio SOAP (puerto 8081)
```bash
cd soap
mvn spring-boot:run
```
El WSDL queda disponible en: `http://localhost:8081/ws/suma.wsdl`

### Levantar el servicio REST (puerto 8082)
```bash
cd rest
mvn spring-boot:run
```

Ambos servicios pueden correr al mismo tiempo, ya que usan puertos distintos.

## 🧼 Cómo consumir el servicio SOAP

**Opción A — SoapUI**: `New SOAP Project` → pega la URL `http://localhost:8081/ws/suma.wsdl` → SoapUI genera automáticamente una petición de ejemplo → edita `numero1` y `numero2` → Run (▶).

**Opción B — curl** (usando el archivo de ejemplo incluido en `soap/test-requests/sumaRequest.xml`):
```powershell
curl.exe -X POST http://localhost:8081/ws -H "Content-Type: text/xml;charset=UTF-8" -d "@soap/test-requests/sumaRequest.xml"
```

Respuesta esperada (XML):
```xml
<SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
   <SOAP-ENV:Body>
      <ns2:sumaResponse xmlns:ns2="http://tutorial.example.com/soap/suma">
         <ns2:resultado>8.0</ns2:resultado>
      </ns2:sumaResponse>
   </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```

## 🌐 Cómo consumir el servicio REST

**Con Bruno**: crear una colección con dos peticiones:
- `POST http://localhost:8082/api/suma`, body JSON: `{ "numero1": 10, "numero2": 17 }`
- `GET http://localhost:8082/api/suma/5.30/45.70`

**Con curl**, como alternativa:
```powershell
curl.exe -X POST http://localhost:8082/api/suma -H "Content-Type: application/json" -d "{\"numero1\": 10, \"numero2\": 17}"

curl.exe http://localhost:8082/api/suma/5.30/45.70
```

Respuesta esperada (JSON, HTTP 200): `{ "resultado": 27.0 }`

## 🧪 Pruebas realizadas

### Prueba SOAP con SoapUI
Petición y respuesta del servicio SOAP, mostrando el sobre `sumaRequest` (numero1=5, numero2=3) y la respuesta `sumaResponse` con `resultado=8.0`.

![Prueba SOAP en SoapUI](docs/capturas/soapui-prueba.png)

### Prueba REST — POST con Bruno
`POST /api/suma` con body `{ "numero1": 10, "numero2": 17 }`, respuesta `{ "resultado": 27.0 }`.

![Prueba POST en Bruno](docs/capturas/bruno-post.png)

### Prueba REST — GET con Bruno
`GET /api/suma/5.30/45.70`, respuesta `{ "resultado": 51.0 }`.

![Prueba GET en Bruno](docs/capturas/bruno-get.png)

## 🧩 Estructura del WSDL explicada

| Elemento    | ¿Qué es? |
|-------------|----------|
| `types`     | El contrato de datos (nuestro `suma.xsd` incrustado). Define la *forma* de los mensajes: qué campos tiene `sumaRequest` y qué campos tiene `sumaResponse`. No define comportamiento. |
| `message`   | Le pone nombre a cada mensaje y lo enlaza con un elemento de `types`. Es el "sobre" que va a viajar por la red. |
| `portType`  | La interfaz abstracta del servicio: declara la operación `suma` (inferida automáticamente por Spring-WS a partir de los nombres `sumaRequest`/`sumaResponse`), diciendo "recibe esto, devuelve esto otro". |
| `binding`   | Dice **cómo** se transporta ese contrato abstracto: protocolo SOAP sobre HTTP, estilo `document`, uso `literal`. |
| `service`   | La dirección física real (`http://localhost:8081/ws`) donde el cliente debe enviar sus peticiones. Es el único punto del WSDL con una URL concreta. |

## ⚖️ Comparación entre SOAP y REST

Al desarrollar ambos servicios noté que SOAP, aunque parte de una idea simple (definir el contrato en un XSD), termina siendo más complejo en la práctica: requiere generar código con un plugin adicional, configurar varios beans para armar el WSDL, y mantener el mismo namespace coincidiendo en varios archivos distintos (el XSD, el Endpoint y la configuración), además de resolver dependencias no tan evidentes (como wsdl4j) para que todo funcione. REST, en cambio, me resultó más directo de entender: el flujo de datos es más transparente —un DTO recibe los datos y el controlador actúa como puente entre esos datos y quien consume la API (Bruno, Postman, o cualquier cliente)— sin pasos de generación de código ni configuración adicional más allá del controlador mismo. Usaría SOAP en sistemas donde se necesite un contrato formal y verificable antes de escribir código (integraciones bancarias, gubernamentales, o con reglas de negocio estrictas), y REST en escenarios donde priorice la agilidad de desarrollo y la simplicidad de consumo, como APIs públicas o aplicaciones web y móviles. Al final, más que uno ser "mejor" que el otro, creo que cada uno brilla en su propio contexto, y la elección depende del problema específico que se esté resolviendo.