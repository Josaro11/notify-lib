# Notify Library

Librería Java 21 para envío unificado de notificaciones (Email, SMS, Push)
con soporte para múltiples proveedores por canal y fallback automático.

Diseñada con enfoque Clean / Hexagonal Architecture.
Configuración 100% mediante código Java (sin YAML ni frameworks).

---

##  Características

- Interfaz unificada para todos los canales
- Soporte para múltiples proveedores por canal
- Fallback automático configurable
- Arquitectura desacoplada y extensible
- Fácil de testear (sin conexiones HTTP reales)
- Compatible con cualquier proyecto Java (con o sin framework)

---
## Requisitos
-Java 21
-Maven 3.9+
---

## Arquitectura

La librería sigue un enfoque Clean / Hexagonal:


### Capas

- **api/** → Contrato público de la librería
- **core/** → Orquestación y lógica central
- **channels/** → Estrategias por canal
- **ports/** → Puertos hacia proveedores externos
- **config/** → Builder y composición
- **adapters/** → Implementaciones concretas (SendGrid, Twilio, etc.)

El core no depende de proveedores externos.

---

##  Resiliencia: Fallback Automático
   .email(sendGrid, mailgun)
   El flujo será:
- Intenta el primer proveedor
- Si falla → intenta el siguiente
- Si todos fallan → retorna error
- 
---


---
## Cómo Extender la Librería
Agregar un nuevo proveedor de Email
public final class CustomEmailAdapter implements IEmailProviderPort {

    private final String apiKey;

    public CustomEmailAdapter(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public ProviderResponse send(EmailRequest request) {
        // Lógica HTTP o SDK aquí
        return new ProviderResponse("custom-id");
    }
- Luego registrarlo:
 .email(new CustomEmailAdapter("API_KEY"))

---
## Agregar un nuevo canal (ej. Slack)
Crear SlackRequest
Crear ISlackProviderPort
Crear SlackSender implements ChannelSender
Registrar en el Builder

---
## Configuración (por canal y proveedor)
La configuración se hace siempre con Java:
- .email(...)
- .sms(...)
- .push(...)

 Ejm 1 Email (un proveedor)

IEmailProviderPort sendGrid = new SendGridEmailAdapter("SENDGRID_API_KEY"); // ejemplo adapter real
NotificationClient client = NotificationClient.builder()
.email(sendGrid)
.build();

Ejm 2 2) Email (múltiples proveedores + fallback automático)
IEmailProviderPort sendGrid = new SendGridEmailAdapter("SG_KEY");
IEmailProviderPort mailgun  = new MailgunEmailAdapter("MG_KEY");

NotificationClient client = NotificationClient.builder()
.email(sendGrid, mailgun) // fallback: intenta SendGrid, si falla intenta Mailgun
.build();
---
##  Ejemplo de Uso

```java
NotificationClient client = NotificationClient.builder()
    .email(
        new SendGridEmailAdapter("SG_KEY"),
        new MailgunEmailAdapter("MG_KEY")
    )
    .sms(
        new TwilioSmsAdapter("SID", "TOKEN", "+5255XXXX")
    )
    .push(
        new FcmPushAdapter("serviceAccountJson")
    )
    .build();

DispatchResult result = client.send(
    new NotificationCommand(
        ChannelType.EMAIL,
        Recipient.email("test@test.com"),
        new EmailContent("Hola", "Mensaje de prueba"),
        null
    )
);

if (result.success()) {
    System.out.println("Enviado correctamente");
} else {
    System.out.println("Error: " + result.error().orElseThrow().message());
}

