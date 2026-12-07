# Métodos (Fundamentos)

## Concepto y Propósito

En lugar de escribir la misma fórmula o validación cinco veces en distintas partes del código, la encapsulas una sola vez en un método y la invocas cuando la necesites:

- **Evitar duplicación (Principio DRY — Don't Repeat Yourself)**: Si cambia la tasa de un impuesto o una regla de negocio, la corriges en un único lugar.

- **Abstracción**: Quien llama al método solo necesita saber qué hace y qué datos pide, sin preocuparse por cómo está implementado por dentro.

- **Legibilidad**: Un main bien estructurado se lee casi como un índice de tareas (leerDatos(), calcularTotal(), imprimirTicket()).

## Estructura y Firma Básica

Todo método en Java sigue esta anatomía:

```java
public static double calcularSubtotal(int cantidad, double precioUnitario) {
    return cantidad * precioUnitario;
}
```

|Componente| Función | Ejemplo |
|-----------------------|-----------------------------------------------------------------------------------------------|--------------------------------------------|
|Modificador de Acceso| Define quién puede llamar al método (```public```: cualquiera; private: solo la propia clase).| ```public``` / ```private```|
|Modificador de Contexto| ```static``` lo vincula a la clase misma (sin necesidad de objetos).| ```static```|
|Tipo de retorno| El tipo de dato que entrega al terminar, o ```void``` si no devuelve nada.| ```double``` / ```void```|
|Nombre del Metodo| Siempre en camelCase, empezando con un verbo en infinitivo.| ```calcularSubtotal```|
|Lista de Parametros| Variables de entrada entre paréntesis con su tipo explícito (puede ir vacía ()).| ```(int cantidad, double precioUnitario)```|

## Parámetros vs. Argumentos y el Paso por Valor

Aunque suelen usarse como sinónimos, tienen roles distintos:

- **Parámetros**: Son las variables declaradas en la definición del método (los "espacios vacíos" que esperan recibir datos).

- **Argumentos**: Son los valores reales que envías cuando invocas el método.

```java
// 'a' y 'b' son PARÁMETROS
public static int sumar(int a, int b) {
return a + b;
}

// '10' y '25' son ARGUMENTOS
int resultado = sumar(10, 25);
```

## Cómo funciona el Paso por Valor en Java

Java SIEMPRE pasa absolutamente todo por valor (es decir, crea una copia en el Stack para el método). Sin embargo, el efecto práctico cambia según el tipo de dato:

### Con tipos primitivos (int, double, boolean):
Se copia el valor numérico en el Stack del método. 
Si el método modifica ese parámetro, la variable original en main no sufre ningún cambio.

```java
static void intentarDuplicar(int numero) {
    numero = numero * 2; // Solo altera la copia local
}
// En main: int x = 5; intentarDuplicar(x); -> 'x' sigue valiendo 5.
```
### Con referencias a arreglos u objetos (int[], StringBuilder)

Se copia el valor de la dirección de memoria (la flecha en el Stack), por lo que tanto la variable original como el parámetro apuntan al mismo objeto en el Heap.

- Si modificas el contenido interno del arreglo o del objeto, el cambio sí persiste fuera del método.

- Si reasignas el parámetro a un ```new``` distinto dentro del método, solo desvías la copia de la flecha sin afectar al original.

## Valor de Retorno y return vs. void

### Métodos con retorno (int, double, String, boolean, etc.)
- El método calcula o produce un dato y debe terminar obligatoriamente devolviendo un valor compatible mediante la palabra clave ```return```.

- En cuanto Java ejecuta ```return```, el método finaliza inmediatamente (cualquier línea debajo es código inalcanzable).

- Quien llama al método debe capturar ese resultado en una variable o usarlo dentro de otra expresión:

```java
double total = calcularSubtotal(3, 150.0);
```

### Métodos void (Sin retorno)

- Ejecutan una acción directa (imprimir en consola, modificar un arreglo en el Heap, guardar un archivo) sin entregar ningún dato de vuelta.

- No llevan ```return valor;```, aunque pueden usar un ```return;``` vacío para salir anticipadamente si ocurre una condición de error.

- Regla de oro: Separa siempre el cálculo de la impresión. Haz que tus métodos matemáticos devuelvan el dato (```return```) y deja void solo para los métodos encargados de mostrar resultados en pantalla.

## Por qué se usa static en esta etapa

Como vimos en el primer bloque, main es static porque la JVM lo ejecuta sin crear objetos previos. En Java, un método static solo puede invocar directamente a otros métodos static de su misma clase, porque todavía no existe ninguna instancia (```new```) en memoria.

Por eso, mientras trabajas con programas procedimentales estructurados alrededor de ```main```, todos tus métodos auxiliares llevarán ```static```. Cuando avances a Programación Orientada a Objetos y crees instancias (```Producto p = new Producto();```), dejarás de usar ```static``` en los métodos propios de cada objeto.

## Alcance (Scope) de Variables

El alcance determina en qué zona del código nace, vive y muere una variable:

- Variables locales: Se declaran dentro de un método, un parámetro o un bloque { ... } (como dentro de un ```if``` o un ```for```). Viven en el Stack únicamente mientras se ejecuta ese bloque; al llegar a la llave de cierre }, desaparecen de la memoria y ningún otro método puede verlas.

- Variables a nivel de clase (campos/atributos): Se declaran directamente dentro de la class, fuera de cualquier método. Son accesibles desde cualquier método de esa clase.

Por qué mantener el estado acotado: Declarar todas las variables a nivel de clase para no tener que pasar parámetros es una mala práctica. Si cinco métodos distintos modifican la misma variable global de la clase, resulta difícil rastrear quién cambió su valor cuando ocurre un error. Es mucho más seguro pasar datos explícitamente por parámetros y devolver resultados con return.

## Descomposición Práctica (Ejemplo Integrador)

Un buen criterio para extraer código a un método es la Regla de la Responsabilidad Única: si puedes describir lo que hace un bloque de código con una frase corta sin usar la palabra "y", merece ser un método.

Criterios habituales para extraer métodos:

- Validaciones (devuelven boolean, suelen empezar con es... o tiene...).

- Cálculos o transformaciones (reciben entradas, devuelven un resultado).

- Formateo o salida en pantalla (```void```, imprimen reportes o menús).

```java
public class ControlInventario {

    public static void main(String[] args) {
        int[] existencias = {15, 3, 28, 0, 9};
        int minimoRequerido = 5;

        int productosBajos = contarStockBajo(existencias, minimoRequerido);
        imprimirAlerta(productosBajos, minimoRequerido);
    }

    // 1. Método de cálculo: recibe datos, procesa y devuelve resultado
    private static int contarStockBajo(int[] stocks, int umbral) {
        int contador = 0; // Variable local: solo existe aquí dentro
        for (int cantidad : stocks) {
            if (esStockCritico(cantidad, umbral)) {
                contador++;
            }
        }
        return contador;
    }

    // 2. Método de validación: encapsula una regla de negocio
    private static boolean esStockCritico(int cantidad, int umbral) {
        return cantidad < umbral;
    }

    // 3. Método de salida (void): separado de la lógica de cálculo
    private static void imprimirAlerta(int totalCriticos, int umbral) {
        if (totalCriticos > 0) {
            System.out.println("Alerta: Hay " + totalCriticos + " productos con menos de " + umbral + " unidades.");
        } else {
            System.out.println("Inventario en niveles óptimos.");
        }
    }
}
```
