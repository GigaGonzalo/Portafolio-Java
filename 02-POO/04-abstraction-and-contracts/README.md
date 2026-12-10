# Abstracción y Contratos

La abstracción consiste en ocultar los detalles complejos de implementación y exponer únicamente el contrato de lo que un objeto puede hacer. Java ofrece dos herramientas principales para lograrlo: clases abstractas e interfaces.

## Clases Abstractas (abstract)

Una clase abstracta es un molde incompleto que sirve como base común para una familia de clases muy relacionadas entre sí.

- No se puede instanciar: Intentar hacer new Figura() provoca un error de compilación. Solo puedes instanciar sus subclases concretas (new Circulo()).

- Contenido híbrido: Puede combinar métodos abstractos (sin cuerpo { }, terminados en ;, que obligan a las hijas a implementarlos) con métodos normales (ya implementados para reutilizar código) y atributos de instancia con constructores.

```java
public abstract class Empleado {
    protected String nombre;

    public Empleado(String nombre) {
        this.nombre = nombre;
    }

    // Método concreto: todas las hijas heredan esta lógica lista para usar
    public String getNombre() {
        return nombre;
    }

    // Método abstracto: cada subclase DEBE definir cómo calcula su pago
    public abstract double calcularSalario();
}

public class EmpleadoPorHora extends Empleado {
    private int horas;
    private double tarifa;

    public EmpleadoPorHora(String nombre, int horas, double tarifa) {
        super(nombre);
        this.horas = horas;
        this.tarifa = tarifa;
    }

    @Override
    public double calcularSalario() {
        return horas * tarifa;
    }
}
```
_Nota: Si una subclase hereda de una clase abstracta y no implementa todos sus métodos abstractos, la subclase también debe declararse como abstract._

## Interfaces (interface)

Una interfaz es un contrato puro de comportamiento (una relación "puede hacer" o can-do). Define qué acciones debe saber realizar una clase, sin importar a qué familia de herencia pertenezca.

- Implementación múltiple: Mientras una clase solo puede heredar de una clase (extends), puede implementar múltiples interfaces separadas por comas (implements Exportable, Auditable).

- Sin estado de instancia: No tienen constructores ni atributos de instancia. Si declaras una variable dentro de una interfaz, Java la convierte automáticamente en una constante public static final.

- Visibilidad implícita: Todos los métodos tradicionales de una interfaz son automáticamente public abstract, aunque no escribas esas palabras.

```java
public interface Exportable {
    // Implícitamente es: public abstract void exportarPDF();
    void exportarPDF();
}

public interface Notificable {
    void enviarAlerta(String mensaje);
}

// Una clase puede firmar múltiples contratos independientes
public class ReporteInventario implements Exportable, Notificable {
    @Override
    public void exportarPDF() {
        System.out.println("Generando documento PDF...");
    }

    @Override
    public void enviarAlerta(String mensaje) {
        System.out.println("Enviando correo: " + mensaje);
    }
}
```

## Métodos default y static en Interfaces (Java 8+)

Originalmente, las interfaces no podían tener código implementado. Sin embargo, si tenías una interfaz usada por miles de clases y querías agregarle un método nuevo, rompías todas esas clases de golpe. Para resolverlo, Java introdujo dos tipos de métodos con cuerpo dentro de las interfaces:

### Métodos default (Comportamiento heredable)

Permiten escribir una implementación por defecto dentro de la interfaz. Las clases que implementan la interfaz heredan este método automáticamente sin estar obligadas a sobrescribirlo (aunque pueden hacerlo con @Override si quieren personalizarlo).

```java
public interface Exportable {
    void exportarPDF(); // Obligatorio para todas las clases

    // Método con implementación por defecto (opcional de sobrescribir)
    default void imprimirEnConsola() {
        System.out.println("Mostrando vista previa genérica del documento...");
    }
}
```

Colisión de default: Si una clase implementa dos interfaces que tienen un método default con la misma firma exacta, el compilador exige que la clase sobrescriba ese método para resolver la ambigüedad.

### Métodos static en Interfaces

Funcionan igual que en una clase normal: son métodos utilitarios vinculados a la interfaz misma (no se heredan a las clases que la implementan) y se invocan directamente usando el nombre de la interfaz (Exportable.validarFormato(archivo)).

## Clase Abstracta vs. Interfaz: Comparativa Rápida

| Característica	|Clase Abstracta (abstract class)	|Interfaz (interface)   |
|--------------------------|-------------------------------------------|-----------------------------------------|
|Relación conceptual	|"Es un" (identidad compartida)	|"Puede hacer" (capacidad o rol)|
|Herencia múltiple	|No (solo un extends por clase)	|Sí (múltiples implements)|
|Atributos de instancia	|Sí (private, protected, estado mutable)	|No (solo constantes public static final)|
|Constructores	|Sí (invocados vía super())	|No (no se instancian ni tienen estado)|
|Métodos con cuerpo	|Sí (cualquier modificador)	|Sí (default, static y private auxiliares)|

## Cuándo Preferir Composición sobre Herencia

Existe un principio fundamental en arquitectura de software: "Favorece la composición sobre la herencia" (Favor composition over inheritance).

- Herencia (extends — relación "es un"): Crea un acoplamiento muy fuerte (rígido). Si cambias algo en la clase padre, puedes romper inesperadamente a todas las clases hijas. Además, te limita a un único padre.

- Composición (relación "tiene un" / has-a): En lugar de heredar de otra clase, tu clase guarda una referencia privada a un objeto de esa otra clase como atributo y le delega el trabajo.

Ejemplo práctico: ¿Por qué falla la herencia aquí?

Imagina que tienes una clase Motor y quieres crear un Auto:

- Mal diseño (Herencia): class Auto extends Motor. Un auto no es un motor; además, si luego quieres cambiarle el motor de gasolina por uno eléctrico en tiempo de ejecución, no puedes cambiar de clase padre.

- Buen diseño (Composición): Un auto tiene un motor:

```java
public interface Motor {
    void encender();
}

public class MotorElectrico implements Motor {
    @Override
    public void encender() {
        System.out.println("Motor eléctrico activado en silencio.");
    }
}

public class Auto {
    // COMPOSICIÓN: El Auto TIENE UN Motor como atributo privado
    private Motor motor;

    // Se inyecta el componente por constructor
    public Auto(Motor motor) {
        this.motor = motor;
    }

    public void arrancar() {
        // Delega la tarea al componente interno
        motor.encender();
    }
}
```

### Regla de decisión rápida

- Usa Herencia únicamente cuando exista una jerarquía natural genuina de "es un" (Perro es un Animal, Gerente es un Empleado) y las subclases cumplan sin excepciones todo el contrato del padre.

- Usa Composición + Interfaces siempre que quieras reutilizar funcionalidad o combinar comportamientos flexibles que puedan intercambiarse sin romper la jerarquía.
