# Encapsulamiento y Modificadores

El encapsulamiento es el pilar de la Programación Orientada a Objetos que consiste en ocultar los datos internos de un objeto para proteger su integridad y exponer únicamente una interfaz controlada (métodos) para interactuar con ellos.

## Modificadores de Acceso (Visibilidad)

| Modificador | Misma Clase | Mismo Paquete | Subclase (en otro paquete)| Cualquier otro paquete |
|----------------------------|-------------|----------------|---------------------------|------------------------|
|private	|     ✅	|      ❌	|           ❌	|    ❌|
|(sin modificador / default)|	    ✅	|      ✅|	         ❌|	  ❌|
|protected	|     ✅|	   ✅|	         ✅|	  ❌|
|public	|     ✅	|      ✅	|           ✅	|    ✅|

### Cuándo usar cada uno

- ```private``` (El estándar para atributos): Ninguna clase externa puede tocar directamente esa variable. Obliga a pasar por los métodos de la clase para validar los cambios.

- Acceso por paquete (package-private, sin palabra clave): Útil para métodos o clases auxiliares que colaboran estrechamente dentro de un mismo módulo (package), pero que no deben exponerse al resto del sistema.

- ```protected```: Diseñado específicamente para herencia. Permite que las clases hijas accedan a ciertos miembros internos de la clase padre, incluso si las hijas viven en paquetes distintos.

- ```public``` (El estándar para la interfaz de uso): Se usa en constructores y métodos que forman el contrato público del objeto hacia el resto de la aplicación.

## Encapsulamiento en la Práctica (Getters y Setters)

Si dejas un atributo como ```public double salario;```, cualquier parte del código podría asignar ```empleado.salario = -5000;``` rompiendo las reglas del negocio. Al hacerlo ```private``` y controlar el acceso mediante métodos (Getters para leer y Setters para modificar), impones validaciones:

```java
public class CuentaBancaria {
    // 1. Estado interno blindado
    private String titular;
    private double saldo;

    public CuentaBancaria(String titular, double saldoInicial) {
        this.titular = titular;
        setSaldo(saldoInicial); // Reutiliza la validación desde el constructor
    }

    // 2. Getter (Solo lectura controlada)
    public double getSaldo() {
        return this.saldo;
    }

    // 3. Setter (Escritura con regla de validación)
    public void setSaldo(double nuevoSaldo) {
        if (nuevoSaldo >= 0) {
            this.saldo = nuevoSaldo;
        } else {
            System.out.println("Error: El saldo no puede ser negativo.");
        }
    }

    // Nota: 'titular' no tiene setter -> Es un atributo de solo lectura tras nacer
    public String getTitular() {
        return this.titular;
    }
}
```
_Regla de diseño: No generes getters y setters automáticos para todo sin pensar. Si un dato no debe cambiar después de crearse el objeto (como un ID o RFC), omite su setter. Si un dato es puramente interno (como una caché temporal), omite ambos._

## El Modificador static (Miembros de Clase vs. Instancia)

La palabra clave ```static``` separa lo que pertenece a cada objeto individual de lo que pertenece al molde (la clase) en conjunto.

````text
CLASE (Metaspace)                   OBJETOS EN EL HEAP
┌──────────────────────┐         ┌───────────────────────────┐
│ static int contador  │         │ p1: nombre = "Teclado"    │
│ [ valor compartido ] │         ├───────────────────────────┤
└──────────────────────┘         │ p2: nombre = "Monitor"    │
                                 └───────────────────────────┘
````

### Atributos y Métodos de Instancia (Sin static)

- Atributos: Cada objeto creado con ```new``` tiene su propia copia independiente en el Heap. Cambiar el nombre de ```p1``` no afecta a ```p2```.

- Métodos: Pueden acceder tanto a atributos de instancia (```this.nombre```) como a miembros static.

### Atributos y Métodos de Clase (Con static)

- Atributos ```static```: Existe una única copia en memoria compartida por todas las instancias de la clase (incluso si no se ha creado ningún objeto todavía). Se invocan usando el nombre de la clase: ```Producto.contador```.

- Métodos ```static```: Pertenecen a la clase, no a un objeto. Por ello, NO pueden usar this ni acceder directamente a atributos o métodos de instancia (porque no saben a cuál de todos los objetos en el Heap te refieres).

````java
public class Ticket {
    private static int folioGlobal = 0; // Compartido por todos los tickets
    private int numeroTicket;           // Propio de cada ticket individual

    public Ticket() {
        folioGlobal++;                  // Incrementa el contador general
        this.numeroTicket = folioGlobal;
    }

    public static int getTotalEmitidos() {
        // return numeroTicket; <-- ERROR DE COMPILACIÓN: ¿de cuál ticket?
        return folioGlobal;     // VÁLIDO: accede a un miembro static
    }
}
````

## El Modificador final (Inmutabilidad y Bloqueo)

La palabra clave ```final``` significa "no puede volver a cambiarse ni extenderse". Su efecto exacto depende de dónde se coloque:

### En Variables (final = Constante)

Una variable final solo puede asignarse una única vez (al declararla o dentro del constructor). Intentar reasignarla después produce un error de compilación.

- Con primitivos: El valor es inmutable (```final double IVA = 0.16;```). Por convención, las constantes ```static final``` se escriben en ```MAYUSCULAS_CON_GUION_BAJO```.

- Con referencias a objetos: Bloquea la flecha en el Stack (no puedes apuntar la variable a otro ```new```), pero no vuelve inmutable al objeto en el Heap:

````java
final int[] numeros = {1, 2, 3};
numeros[0] = 99;          // ✅ VÁLIDO: modificas el contenido interno del arreglo
// numeros = new int[5];  // ❌ ERROR: no puedes reasignar la referencia 'numeros'
````

### En Métodos (final = No sobrescribible)

Impide que una subclase modifique el comportamiento de ese método mediante sobreescritura (```@Override```). Se usa cuando una regla crítica de seguridad o cálculo no debe ser alterada por clases hijas.

### En Clases (final = No heredable)

Impide que cualquier otra clase herede de ella (```extends```). La clase ```String``` en Java es ```public final class String``` precisamente para garantizar que nadie pueda crear una subclase que rompa su inmutabilidad.
