# Herencia y Polimorfismo

## Herencia (extends y super)

La herencia establece una relación "es un" (is-a) entre una superclase (clase padre o base) y una subclase (clase hija o derivada) mediante la palabra clave ```extends```.

- Herencia simple: En Java, una clase solo puede heredar directamente de una única superclase (```class Gerente extends Empleado```). No existe la herencia múltiple de clases para evitar ambigüedades (el problema del diamante).

- Qué se hereda: La subclase recibe automáticamente todos los atributos y métodos ```public``` y ```protected``` de su padre (y los de paquete si viven en el mismo ```package```). No hereda los miembros ```private``` ni los constructores.

### La palabra clave super

Así como this apunta al objeto actual, ```super``` apunta a la parte heredada de la superclase inmediata. Se usa para dos tareas:

- Invocar al constructor del padre (```super(...)```): Cuando creas una subclase, Java debe construir primero la parte del padre antes de inicializar la parte del hijo. Si el padre no tiene un constructor vacío, estás obligado a llamar a ```super(argumentos)``` como primera línea del constructor de la hija.

- Acceder a métodos o atributos del padre (```super.metodo()```): Útil cuando sobrescribes un método en la hija pero quieres ejecutar primero la lógica original del padre y luego añadirle algo extra.

```java
// Superclase (Clase base)
public class Empleado {
    protected String nombre;
    protected double salarioBase;

    public Empleado(String nombre, double salarioBase) {
        this.nombre = nombre;
        this.salarioBase = salarioBase;
    }

    public double calcularPago() {
        return salarioBase;
    }
}

// Subclase (Clase derivada)
public class Gerente extends Empleado {
    private double bono;

    public Gerente(String nombre, double salarioBase, double bono) {
        super(nombre, salarioBase); // 1. Inicializa la parte de Empleado (obligatorio en línea 1)
        this.bono = bono;           // 2. Inicializa la parte propia de Gerente
    }

    @Override
    public double calcularPago() {
        // Reutiliza el cálculo del padre y suma su bono propio
        return super.calcularPago() + this.bono;
    }
}
```

## Sobreescritura de Métodos (```@Override```)

La sobreescritura ocurre cuando una subclase redefine un método heredado de su superclase para darle una implementación propia y especializada.

### Reglas estrictas de la sobreescritura

Misma firma exacta: Debe tener exactamente el mismo nombre y los mismos parámetros (en tipo y orden) que el método del padre. (Si cambias los parámetros, ya no es sobreescritura, es sobrecarga).

- Tipo de retorno compatible: Debe devolver el mismo tipo (o un subtipo más específico).

- Visibilidad igual o más abierta: No puedes hacer más restrictivo un método heredado (si en el padre es public, en la hija debe seguir siendo ```public```).

- Métodos no sobrescribibles: No se pueden sobrescribir métodos ```private```, ```static``` ni ```final```.

La anotación ```@Override```: Aunque es opcional, siempre debe escribirse. Le ordena al compilador (```javac```) que verifique que realmente estás sobrescribiendo un método del padre; si cometes un error tipográfico en el nombre o parámetros, el compilador te avisará al instante en lugar de crear un método nuevo por accidente.

## Polimorfismo y Enlace Dinámico (Dynamic Binding)

El polimorfismo ("muchas formas") permite tratar objetos de distintas subclases a través de una referencia del tipo de su superclase.

```java
// Variable de tipo Empleado (referencia) apuntando a un objeto Gerente real en el Heap
Empleado emp1 = new Empleado("Luis", 10000);
Empleado emp2 = new Gerente("Ana", 10000, 3500);
```

### Cómo funciona el Enlace Dinámico

Cuando ejecutas ```emp2.calcularPago()```, ocurren dos evaluaciones en momentos distintos:

- En tiempo de compilación (```javac```): Java revisa el tipo de la variable (```Empleado```) para confirmar que el método ```calcularPago()``` exista en esa clase. Si no existe en Empleado (por ejemplo, si ```Gerente``` tuviera un método exclusivo ```aprobarPresupuesto()```), el compilador marca error a menos que hagas un downcasting.

- En tiempo de ejecución (java / JVM): La JVM ignora el tipo de la referencia en el Stack y mira qué objeto real vive en el Heap (```Gerente```). Entonces decide dinámicamente ejecutar la versión de ```calcularPago()``` de ```Gerente``` (devolviendo 13500.0).

Gracias al enlace dinámico puedes meter distintos tipos de empleados en un mismo arreglo y procesarlos uniformemente:

```java
Empleado[] nomina = { emp1, emp2 };
for (Empleado e : nomina) {
    // Cada objeto responde según su propia implementación real en el Heap
    System.out.println(e.nombre + " cobra: $" + e.calcularPago());
}
```

## La Clase Raíz ```java.lang.Object```

En Java, toda clase hereda implícitamente de ```java.lang.Object``` si no especifica otro extends. Es la cúspide absoluta de la jerarquía de tipos de referencia. Por ello, cualquier objeto hereda tres métodos fundamentales que conviene sobrescribir en tus clases de datos:

### ```toString()```

- Comportamiento heredado de Object: Devuelve el nombre de la clase seguido de ```@``` y su código hash en hexadecimal (ej. ```com.empresa.Empleado@5e2de80c```), lo cual es poco útil al depurar o imprimir.

- Por qué sobrescribirlo: Java invoca ```toString()``` automáticamente cada vez que pasas un objeto a ```System.out.println(obj)``` o lo concatenas con ```+ ""```. Sobrescribirlo permite obtener una representación legible de sus atributos:

```java
@Override
public String toString() {
    return "Empleado{nombre='" + nombre + "', salario=" + salarioBase + "}";
}
```

## ```equals(Object obj)```

Comportamiento heredado de ```Object```: Usa ```==``` por debajo, es decir, solo devuelve true si ambas variables apuntan exactamente a la misma dirección en el Heap.

Por qué sobrescribirlo: Para definir cuándo dos objetos distintos en memoria representan lógicamente la misma entidad (por ejemplo, dos objetos Producto distintos en el Heap que tienen el mismo código SKU):

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;                          // Misma referencia
    if (o == null || getClass() != o.getClass()) return false; // Nulo o distinta clase
    Empleado otro = (Empleado) o;                        // Downcasting seguro
    return Objects.equals(this.nombre, otro.nombre);     // Comparación lógica de atributos
}
```

### ```hashCode()```

- Qué hace: Devuelve un número entero (```int```) que funciona como una huella digital rápida del objeto, utilizada por estructuras basadas en tablas hash (como ```HashMap``` y ```HashSet```) para ubicar elementos al instante.

- El contrato obligatorio entre ```equals``` y ```hashCode```:

    - Si ```a.equals(b)``` es true, entonces ```a.hashCode()``` y ```b.hashCode()``` deben devolver obligatoriamente el mismo número entero.

    - Si sobrescribes ```equals()```, siempre debes sobrescribir ```hashCode()``` usando los mismos atributos (apoyándote en ```Objects.hash(...)```), de lo contrario las colecciones como ```HashSet``` o ```HashMap``` fallarán al buscar tus objetos:
````java
@Override
public int hashCode() {
return Objects.hash(nombre);
}
````


