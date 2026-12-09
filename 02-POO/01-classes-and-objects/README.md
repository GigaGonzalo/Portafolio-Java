# Clases y Objetos

## Clases vs. Objetos (El Molde y la Instancia)

- Clase (```class```): Es el plano arquitectónico o plantilla abstracta. Define qué datos tendrá una entidad (atributos) y qué acciones puede realizar (métodos). No ocupa memoria en el Heap para guardar datos de instancias.

- Objeto (Instancia): Es una entidad concreta fabricada a partir de esa clase mediante la palabra clave ```new```. Cada objeto vive en su propio espacio del Heap y mantiene sus propios valores independientes.

```java
public class Producto {
// 1. ATRIBUTOS (Estado / Datos de cada objeto)
String codigo;
String nombre;
double precio;
int stock;

    // 2. MÉTODOS DE INSTANCIA (Comportamiento - ya NO llevan 'static')
    public void descontarStock(int cantidad) {
        if (cantidad > 0 && cantidad <= stock) {
            stock -= cantidad;
        }
    }

    public double calcularValorInventario() {
        return precio * stock;
    }
}
```


## Constructores

Un constructor es un bloque especial que se ejecuta automáticamente en el instante en que creas un objeto con ```new```. Su misión es inicializar los atributos del objeto para que nazca en un estado válido.
Reglas sintácticas estrictas

- Debe llamarse exactamente igual que la clase (incluyendo mayúsculas).

- No tiene tipo de retorno (ni siquiera ```void;``` si le pones ```void```, Java lo convierte en un método normal y deja de ser constructor).

- Constructor por defecto: Si tú no escribes ningún constructor, el compilador (```javac```) crea uno vacío invisible (```public Producto() {}```) que deja los atributos en ```0```, ```false``` o ```null```. En cuanto escribes tú al menos un constructor, Java elimina el constructor vacío automático.
```java
public class Producto {
String codigo;
String nombre;
double precio;
int stock;

    // Constructor parametrizado
    public Producto(String cod, String nom, double prec, int stk) {
        codigo = cod;
        nombre = nom;
        precio = prec;
        stock = stk;
    }
}
```


## La Palabra Clave this

```this``` es una referencia oculta que apunta al objeto actual que está ejecutando el código en ese preciso momento. Cumple dos funciones fundamentales:
A. Resolver colisiones de nombres (Sombreado / Shadowing)

Por legibilidad, los parámetros del constructor suelen llamarse exactamente igual que los atributos de la clase. Si escribes ```nombre = nombre;```, Java asigna el parámetro sobre sí mismo y el atributo queda en ```null```. Con ```this.nombre``` especificas el atributo del objeto en el Heap:

```java
public Producto(String codigo, String nombre, double precio, int stock) {
this.codigo = codigo; // this.codigo (atributo) = codigo (parámetro)
this.nombre = nombre;
this.precio = precio;
this.stock = stock;
}
```

B. Encadenar constructores (```this(...)```)

Permite que un constructor llame a otro constructor de la misma clase para reutilizar lógica de inicialización y no repetir asignaciones. Debe ser obligatoriamente la primera línea dentro del constructor.
```java
// Constructor completo
public Producto(String codigo, String nombre, double precio, int stock) {
this.codigo = codigo;
this.nombre = nombre;
this.precio = precio;
this.stock = stock;
}

// Constructor simplificado que delega al completo poniendo stock inicial en 0
public Producto(String codigo, String nombre, double precio) {
this(codigo, nombre, precio, 0); // Llama al constructor de arriba
}
```

## Sobrecarga (Overloading)

La sobrecarga permite definir múltiples métodos o constructores con el mismo nombre dentro de la misma clase, siempre y cuando tengan distinta firma (diferente cantidad de parámetros, distinto tipo de datos o distinto orden).

Java decide en tiempo de compilación cuál versión ejecutar según los argumentos que le envíes:
```java
public class CalculadoraDescuentos {

    // Versión 1: Descuento por porcentaje simple
    public double aplicar(double precio, double porcentaje) {
        return precio - (precio * porcentaje / 100);
    }

    // Versión 2 (Sobrecargada): Descuento por porcentaje + cupón fijo extra
    public double aplicar(double precio, double porcentaje, double cuponFijo) {
        double conPorcentaje = aplicar(precio, porcentaje);
        return Math.max(0, conPorcentaje - cuponFijo);
    }
}
```

## Ciclo de Vida de un Objeto

Todo objeto en Java atraviesa cuatro etapas claras desde que se solicita memoria hasta que se libera:

```text
1. Creación (new) ──► 2. Uso ──► 3. Desreferenciación] ──► 4. Recolección (GC)
```

Creación e Instanciación (```new```): Al ejecutar ```Producto p1 = new Producto("A01", "Teclado", 500.0);```, la JVM reserva un bloque en el Heap, inicializa los atributos, ejecuta el constructor y devuelve la dirección de memoria para guardarla en p1 (en el Stack).

Uso: El programa interactúa con el objeto a través de su referencia usando el operador punto (```p1.descontarStock(2);```). Mientras exista al menos una variable activa apuntando a esa dirección del Heap, el objeto sigue vivo.

Desreferenciación (Elegible para limpieza): Un objeto pierde todas sus conexiones con el programa cuando: Su variable de referencia sale de su alcance (```scope```) al terminar el método donde se creó.

Se le asigna ```null``` explícitamente (```p1 = null;```).

La variable se reasigna a otro objeto nuevo (```p1 = newProducto(...);```), dejando el anterior huérfano.

Destrucción / Recolección de Basura (Garbage Collector):
A diferencia de ```C``` o ```C++```, en Java no existe un comando delete o free manual. Un hilo en segundo plano de la JVM llamado ```Garbage Collector (GC)``` escanea periódicamente el Heap, detecta los objetos inaccesibles (sin ninguna flecha apuntándoles) y libera automáticamente su memoria para reutilizarla.
