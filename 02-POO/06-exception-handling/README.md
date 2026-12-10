# Manejo de Excepciones

El manejo de excepciones en Java permite interceptar y gestionar fallos en tiempo de ejecución (archivos inexistentes, fallos de red, datos inválidos) de forma controlada, separando el flujo normal del programa de la lógica de recuperación ante errores.

## Jerarquía de Throwable

Todo evento anormal que puede "lanzarse" (```throw```) en la JVM hereda de la clase raíz ```java.lang.Throwable```. Esta se divide en dos ramas principales:

```text
                       java.lang.Throwable
                       /                 \
          java.lang.Error               java.lang.Exception
       (Fallos graves JVM)              /                 \
   - OutOfMemoryError           (Checked Exceptions)   java.lang.RuntimeException
   - StackOverflowError         - IOException          (Unchecked Exceptions)
                                - SQLException         - NullPointerException
                                                       - IllegalArgumentException
                                                       - IndexOutOfBoundsException
```
- ```Error```: Problemas catastróficos a nivel de la Máquina Virtual de Java (ej. quedarse sin memoria RAM en el Heap con ```OutOfMemoryError```, o recursión infinita con ```StackOverflowError```). Tu código no debe intentar capturarlos con ```try-catch;``` la aplicación no puede recuperarse de ellos.

- ```Exception```: Condiciones anómalas que una aplicación bien diseñada sí puede prever y manejar.

## ```Exception``` vs. ```RuntimeException``` (Checked vs. Unchecked)

Java clasifica las excepciones en dos categorías según si el compilador (```javac```) te obliga a gestionarlas o no:

|Característica	|Checked Exceptions (Verificadas)	|Unchecked Exceptions (No verificadas)|
|----------------------|-----------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------|
|Jerarquía	|Heredan de Exception (pero no de RuntimeException).	|Heredan de RuntimeException (y los Error).|
|Exigencia de javac	|Obligatorias: Si no las manejas con try-catch o las declaras con throws, el código no compila.	|Opcionales: El compilador no te obliga a capturarlas ni declararlas.|
|Causa habitual	|Factores externos fuera de tu control (el archivo fue borrado, cayó la conexión a BD).	|Errores de programación o lógica evitables (acceder a un índice inválido, dividir entre cero, referencia null).|
|Ejemplos	|IOException, FileNotFoundException, SQLException.	|NullPointerException, ArithmeticException, IllegalArgumentException.|

## Bloques ```try - catch - finally``` y ```throws```

### Captura local (```try - catch - finally```)

- ```try```: Encierra el bloque de código riesgoso donde podría ocurrir una excepción.

- ```catch```: Captura y maneja un tipo específico de excepción si llega a ocurrir dentro del ```try```. Puedes encadenar varios ```catch```, siempre ordenándolos de la excepción más específica a la más general (de lo contrario, el compilador marca error de código inalcanzable).

- ```finally```: Bloque opcional que se ejecuta siempre (haya ocurrido una excepción o no, e incluso si hay un ```return``` dentro del ```try``` o ```catch```). Tradicionalmente se usaba para liberar recursos abiertos.

```java
try {
    int resultado = 10 / 0;
    System.out.println("Esta línea nunca se ejecuta");
} catch (ArithmeticException | NumberFormatException e) { // Multi-catch (Java 7+)
    System.out.println("Error matemático o de formato: " + e.getMessage());
} catch (Exception e) {
    System.out.println("Error general inesperado: " + e.getMessage());
} finally {
    System.out.println("Limpieza final ejecutada siempre.");
}
```

### Propagación (throw vs. throws)

- ```throw``` (dentro del método): Lanza manualmente una instancia de excepción (```throw new IllegalArgumentException("Edad inválida");```).

- ```throws``` (en la firma del método): Avisa a quien llame al método que este puede lanzar una ```checked exception``` y delega la responsabilidad de capturarla hacia arriba en la pila de llamadas (Stack):

```java
public void leerConfiguracion(String ruta) throws IOException {
    // Si falla, la excepción sube al método que llamó a leerConfiguracion()
}
```

### ```try-with-resources``` (Java 7+)

Cuando trabajas con recursos externos que consumen memoria del sistema operativo (archivos, conexiones a bases de datos, ```Scanner```, ```sockets```), es obligatorio cerrarlos con ```.close()``` para evitar fugas de recursos (```resource leaks```). Hacerlo manualmente en un ```finally``` es verboso y propenso a errores.

```try-with-resources``` declara los recursos entre paréntesis junto al ```try```. Al terminar el bloque (normalmente o por excepción), Java invoca automáticamente ```.close()``` sobre cada recurso en orden inverso a como fueron abiertos.

- Requisito único: La clase del recurso debe implementar la interfaz ```AutoCloseable``` (o su subinterfaz ```Closeable```).

```java
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class LectorSeguro {
    public void imprimirPrimeraLinea(String rutaArchivo) {
        // 'br' se cerrará automáticamente al salir del bloque try, sin necesitar finally
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            System.out.println(br.readLine());
        } catch (IOException e) {
            System.err.println("No se pudo leer el archivo: " + e.getMessage());
        }
    }
}
```

## Creación de Excepciones Personalizadas

Cuando las excepciones estándar de Java no describen con claridad una regla de tu negocio (por ejemplo, intentar retirar más dinero del disponible o descontar stock inexistente), creas tu propia clase de excepción:

- Hereda de ```RuntimeException``` si quieres que sea unchecked (la práctica más habitual en arquitecturas modernas para reglas de dominio).

- Hereda de ```Exception``` si quieres forzar al programador a manejarla explícitamente (checked).

```java
// 1. Definición de la excepción personalizada (Unchecked)
public class StockInsuficienteException extends RuntimeException {
    private final int stockDisponible;

    public StockInsuficienteException(String mensaje, int stockDisponible) {
        super(mensaje); // Pasa el mensaje descriptivo a Throwable
        this.stockDisponible = stockDisponible;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }
}

// 2. Uso en la lógica de negocio
public class Inventario {
    private int stockActual = 5;

    public void retirar(int cantidad) {
        if (cantidad > stockActual) {
            throw new StockInsuficienteException(
                "No hay suficientes unidades para surtir el pedido.", 
                stockActual
            );
        }
        stockActual -= cantidad;
    }
}
```
