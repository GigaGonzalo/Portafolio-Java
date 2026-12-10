# Caracteristicas Modernas de Modelado

Java moderno (especialmente a partir de Java 17 y 21) ofrece tres construcciones especializadas para modelar datos y jerarquías con máxima seguridad de tipos y sin código repetitivo (boilerplate): ```enum```, ```record``` y ```sealed```.

## Enumeraciones (enum con atributos y métodos)

A diferencia de otros lenguajes donde un ```enum``` es solo una lista de enteros disfrazados, en Java un ```enum``` es una clase especial cuyas instancias son un conjunto fijo y cerrado de constantes conocidas en tiempo de compilación.

- Seguridad de tipos: Evita pasar cadenas mágicas propensas a errores tipográficos (como "ENVIADO" vs "Enviado").

- Constructores privados: Cada constante del ```enum``` es un objeto real en el Heap creado una sola vez. Su constructor si
- empre es ```private``` (implícita o explícitamente); nadie puede hacer ```new EstadoPedido()``` desde fuera.

- Métodos integrados: Todo ```enum``` hereda automáticamente ```.values()``` (devuelve un arreglo con todas las constantes), ```.valueOf("NOMBRE")``` y ```.ordinal()``` (su posición numérica).

```java
public enum NivelPrioridad {
    // 1. Constantes (cada una invoca al constructor privado)
    BAJA(1, 72),
    MEDIA(2, 24),
    ALTA(3, 4),
    CRITICA(4, 1); // Lleva punto y coma si después hay atributos o métodos

    // 2. Atributos de instancia (recomendado que sean final)
    private final int nivelNumerico;
    private final int horasRespuestaMaxima;

    // 3. Constructor privado
    NivelPrioridad(int nivelNumerico, int horasRespuestaMaxima) {
        this.nivelNumerico = nivelNumerico;
        this.horasRespuestaMaxima = horasRespuestaMaxima;
    }

    // 4. Métodos propios
    public int getHorasRespuestaMaxima() {
        return horasRespuestaMaxima;
    }

    public boolean requiereEscalamientoInmediato() {
        return this.nivelNumerico >= 3;
    }
}

// Uso:
NivelPrioridad p = NivelPrioridad.ALTA;
System.out.println("Tiempo límite: " + p.getHorasRespuestaMaxima() + "h"); // 4h
```

## record para Objetos Inmutables de Datos (Java 16+)

Tradicionalmente, crear una clase cuya única función es transportar datos (un DTO o entidad de valor) exigía escribir decenas de líneas: atributos ```private final```, constructor, getters, ```equals()```, ```hashCode()``` y ```toString()```.

Un ```record``` reemplaza todo eso en una sola línea declarando su estado en el encabezado (componentes):

```java
public record ProductoDTO(String sku, String nombre, double precio) {}
```

### Qué genera el compilador automáticamente detrás de escena

1. La clase se declara como ```final``` (ninguna clase puede heredar de un ```record```).

2. Cada componente (sku, nombre, precio) se convierte en un campo ```private final``` (inmutable).

3. Un constructor canónico con todos los parámetros en el mismo orden.

4. Métodos de acceso con el mismo nombre del campo (sin prefijo get): ```producto.sku()```, ```producto.precio()```.

5. Implementaciones automáticas y exactas de ```equals()```, ```hashCode()``` y ```toString()``` basadas en todos sus componentes.

### Personalización: Constructor Compacto y Métodos

Aunque un ```record``` es inmutable, puedes agregarle validaciones en su constructor compacto (que no repite los parámetros entre paréntesis) y métodos calculados:

```java
public record ProductoDTO(String sku, String nombre, double precio) {
    
    // Constructor compacto: ideal para validar antes de asignar los campos final
    public ProductoDTO {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("El SKU es obligatorio");
        }
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        // Al terminar este bloque, Java asigna automáticamente this.sku = sku, etc.
    }

    // Método de instancia adicional (solo lectura)
    public double precioConIva() {
        return precio * 1.16;
    }
}
```

_Limitación clave: Un ```record``` no puede tener atributos de instancia adicionales fuera de su encabezado (solo constantes ```static final```), ni puede usar ```extends``` (aunque sí puede implementar interfaces con ```implements```)._

## Clases e Interfaces Selladas (sealed, Java 17+)

Antes de Java 17, en materia de herencia solo había dos extremos: o dejabas una clase abierta a que cualquiera la heredara (```class Normal```), o la cerrabas por completo (```final class```).

Las clases e interfaces selladas (```sealed```) crean un punto intermedio exacto: permiten que una superclase o interfaz declare explícitamente qué subclases exactas tienen permiso para heredar de ella mediante la cláusula permits.

### Reglas obligatorias para las subclases permitidas

Toda subclase listada en permits debe cumplir tres condiciones:

1. Vivir en el mismo paquete (o mismo módulo) que la clase sellada.

2. Heredar explícitamente de ella (extends o implements).

3. Declarar obligatoriamente uno de estos tres modificadores de cierre:

    - ```final```: Cierra esa rama de herencia por completo (nadie hereda de ella).

    - ```sealed```: Mantiene la herencia controlada delegando permiso a otro subconjunto específico.

    - ```non-sealed```: Abre esa rama específica para que cualquier clase pueda heredar libremente de ella.

```java
// Superclase sellada: SOLO estas 3 clases pueden extenderla
public sealed class ResultadoPago permits PagoExitoso, PagoRechazado, PagoPendiente {}

// Rama 1: Cerrada definitivamente
public final class PagoExitoso extends ResultadoPago {
    private final String folioAutorizacion;
    public PagoExitoso(String folio) { this.folioAutorizacion = folio; }
    public String getFolio() { return folioAutorizacion; }
}

// Rama 2: También puede ser un record (los records son implícitamente final)
public record PagoRechazado(String motivo) implements Operacion {} // (Si ResultadoPago fuera interface)

// Supongamos ResultadoPago como clase:
public final class PagoRechazado extends ResultadoPago {
    private final String motivo;
    public PagoRechazado(String motivo) { this.motivo = motivo; }
}

// Rama 3: Abierta a futuras extensiones libres
public non-sealed class PagoPendiente extends ResultadoPago {}
```

_(Nota: Si ```ResultadoPago``` se declara como ```public sealed interface ResultadoPago permits ...```, entonces sus implementaciones pueden ser directamente ```records```, logrando estructuras de datos algebraicas inmutables y cerradas)._

### La gran ventaja: switch exhaustivo sin default (Java 21+)

Como el compilador conoce la lista completa y cerrada de subclases posibles de una clase sealed, puedes usar Pattern Matching en un switch sin necesidad de escribir una rama default:

```java
// Si en el futuro agregas una nueva clase en 'permits', el compilador te avisará
// exactamente en qué switch falta manejarla.
String mensaje = switch (resultado) {
    case PagoExitoso exito -> "Aprobado con folio: " + exito.getFolio();
    case PagoRechazado rechazo -> "Declinado: " + rechazo;
    case PagoPendiente pendiente -> "En proceso de validación...";
};
```

