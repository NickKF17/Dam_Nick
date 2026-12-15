# 5. Diagnóstico de prompts

**Objetivo:** Identificar las debilidades de prompts mal formulados y saber reescribirlos con los principios correctos.


## Prompt A

> "Arregla este código." *[200 líneas pegadas sin contexto adicional]*

### (a) Principios incumplidos

- **P2 Objetivo:** no dice qué está mal ("arreglar" puede ser un error de compilación, un bug lógico o un fallo de estilo).
- **P1 Contexto:** no indica lenguaje, versión, qué debería hacer el código ni cuál es el síntoma (error, salida incorrecta).
- **P4 Restricciones:** no indica si puede reescribir todo o solo tocar lo mínimo.
- **P5 Formato:** no pide cómo devolver el resultado (código completo, diff o explicación).

### (b) Prompt reescrito

```text
Tengo una clase Java 17 de 200 líneas que gestiona las notas de un curso (código al final).
Problema: el método calcularMedia() devuelve NaN cuando un alumno no tiene ninguna nota
todavía; esperaba que devolviese 0.0 y no se lanza ningún error.

Tarea: localiza la causa y corrígela.
Restricciones: cambia solo lo necesario, no renombres métodos públicos ni cambies su firma.
Formato: primero explica la causa en 2-3 líneas; después muestra únicamente el método
corregido (no la clase entera) y, si hay más fallos, menciónalos en una lista sin corregirlos.

[código]
```

**Principios aplicados:**
- **P1 Contexto** → lenguaje, versión, qué hace la clase y el síntoma concreto.
- **P2 Objetivo** → localizar la causa y corregirla.
- **P4 Restricciones** → cambio mínimo, sin tocar firmas públicas.
- **P5 Formato** → explicación breve + solo el método corregido.

---

## Prompt B

> "Haz que la aplicación sea más rápida."

### (a) Principios incumplidos

- **P1 Contexto:** no se sabe qué aplicación es (web, móvil, escritorio), qué tecnología usa ni se aporta el código.
- **P2 Criterio de éxito:** "más rápida" no se puede medir; ¿cuánto más y en qué?
- **P3 Especificidad:** no dice qué es lento (arranque, una pantalla, una consulta, el consumo de memoria).
- **P4 Restricciones:** no indica qué se puede cambiar (código, base de datos, hardware).

### (b) Prompt reescrito

```text
Mi tienda online (Node.js, Express y PostgreSQL) tarda unos 4 segundos en cargar el listado
de productos cuando hay más de 10.000. Al medirlo, casi todo el tiempo está en una consulta
SQL que une productos con categorías y no usa ningún índice.
Objetivo: bajar la carga a menos de 500 ms.
Restricciones: no puedo cambiar de base de datos; sí puedo añadir índices y modificar la
consulta y el endpoint.
Dame 3 opciones ordenadas por esfuerzo (de menos a más), con una frase de pros y contras
de cada una y el código solo de la primera.

[consulta SQL y código del endpoint]
```

**Principios aplicados:**
- **P1 Contexto** → tecnología, tamaño de los datos y dónde está el cuello de botella.
- **P2 Criterio de éxito** → "menos de 500 ms", un objetivo medible.
- **P4 Restricciones** → qué se puede y qué no se puede cambiar.
- **P5 Formato** → 3 opciones ordenadas, con pros y contras y código solo para la primera.

---

## Prompt C

> "Escribe tests para mi clase UserService."

### (a) Principios incumplidos

- **P1 Contexto:** el modelo no ve la clase (solo su nombre), así que tendrá que inventar sus métodos y su comportamiento.
- **P4 Restricciones:** no indica el framework de test (JUnit 4/5, Mockito…) ni el lenguaje.
- **P3 Especificidad:** no dice qué casos cubrir (caso normal, errores, límites) ni cuántos.
- **P5 Formato:** no dice si quiere una clase de test completa, nombres de los tests o una explicación.

### (b) Prompt reescrito

```text
Escribe tests unitarios para la clase UserService (Java 17, JUnit 5 y Mockito). Te pego el
código de la clase y la interfaz UserRepository, que debes mockear.

Cubre, para registrar(String email, String password):
- caso correcto,
- email duplicado (debe lanzar UsuarioExistenteException),
- email con formato inválido,
- contraseña de menos de 8 caracteres,
- email nulo.

Restricciones: un test por caso, sin acceder a la base de datos real, usando el patrón
Given / When / Then y nombres como registrar_emailDuplicado_lanzaExcepcion.
Devuélveme solo la clase UserServiceTest, sin explicaciones. Si algún caso no se puede
probar con el código que te paso, dímelo en vez de inventar métodos.

[código de UserService y UserRepository]
```

**Principios aplicados:**
- **P1 Contexto** → se aporta el código real de la clase y de su dependencia.
- **P3 Especificidad** → lista concreta de casos a cubrir.
- **P4 Restricciones** → JUnit 5 + Mockito, sin base de datos real, un test por caso, y no inventar métodos.
- **P5 Formato** → solo la clase `UserServiceTest`, con convención de nombres.

---

## Prompt D

> "Explícame los streams de Java."

### (a) Principios incumplidos

- **P6 Audiencia / rol:** no se sabe el nivel (¿principiante que viene de bucles `for` o alguien que ya usa lambdas?).
- **P2 Objetivo:** no dice para qué lo quiere (aprobar un examen, refactorizar código existente…).
- **P3 Especificidad:** "los streams" es muy amplio (operaciones intermedias y terminales, paralelismo, collectors…).
- **P5 Formato / extensión:** no indica la longitud ni si quiere teoría, ejemplos o ejercicios.
- **P7 Ejemplos:** no pide ejemplos, que son lo que más ayuda en este tema.

### (b) Prompt reescrito

```text
Soy estudiante de 2.º de DAM. Conozco Java, los bucles for y las lambdas básicas, pero nunca
he usado streams. Quiero entenderlos para refactorizar este bucle de una práctica (lo pego
al final), que filtra una lista de alumnos con nota mayor o igual que 5 y los ordena por
apellido.

Explícamelo en no más de 300 palabras: qué es un stream, la diferencia entre operaciones
intermedias y terminales, y cuándo NO conviene usarlos. Después muéstrame cómo quedaría mi
bucle con streams, comparando "antes" y "después", y termina con un ejercicio corto para
practicar (sin la solución). No hables de streams paralelos todavía.

[bucle]
```

**Principios aplicados:**
- **P6 Audiencia** → nivel concreto (2.º DAM, sabe lambdas, no conoce streams).
- **P2 Objetivo** → refactorizar un bucle real.
- **P3 Especificidad / P4 Restricciones** → tres puntos concretos y sin streams paralelos.
- **P7 Ejemplos** → comparación "antes/después" con su propio código y un ejercicio.
- **P5 Formato** → máximo 300 palabras.

---

## Prompt E

> "Haz un CRUD."

### (a) Principios incumplidos

- **P1 Contexto:** no dice de qué entidad, en qué lenguaje, framework ni base de datos.
- **P2 Objetivo:** no dice si es una práctica, un prototipo o código de producción.
- **P3 Especificidad:** "CRUD" cubre desde cuatro métodos hasta una aplicación completa con interfaz.
- **P4 Restricciones:** faltan las tecnologías permitidas, los requisitos de validación o la estructura de capas.
- **P8 Dividir la tarea:** pide todo de una vez; mejor ir por partes (modelo, repositorio, servicio, controlador).

### (b) Prompt reescrito

```text
Necesito un CRUD de la entidad Producto (id, nombre, precio, stock) para una práctica de
Programación de servicios, en Java 17 con Spring Boot 3, Spring Data JPA y H2 en memoria.
Estructura en capas: entidad, repositorio, servicio y controlador REST.

Requisitos: el nombre debe ser único (devolver 409 si está duplicado), el precio debe ser
mayor que 0 (400 si no lo es) y 404 si el id no existe. Sin autenticación.

Hazlo por pasos: en esta respuesta dame solo la entidad y el repositorio, y espera mi
confirmación antes de seguir con servicio y controlador. Muestra cada archivo en un bloque
de código con su nombre de archivo y no añadas explicaciones salvo que haya una decisión
de diseño importante.
```

**Principios aplicados:**
- **P1 Contexto** → entidad, campos, tecnologías y tipo de proyecto.
- **P3 Especificidad** → capas y códigos HTTP concretos.
- **P4 Restricciones** → validaciones de nombre y precio, 409/400/404 y sin autenticación.
- **P8 Dividir la tarea** → primero entidad y repositorio, el resto después de confirmar.
- **P5 Formato** → un bloque por archivo, con su nombre, y sin explicaciones innecesarias.

---

## Resumen

| Prompt | Principios más ignorados | Principios aplicados al reescribir |
|---|---|---|
| A | P1, P2, P4, P5 | P1, P2, P4, P5 |
| B | P1, P2, P3, P4 | P1, P2, P4, P5 |
| C | P1, P3, P4, P5 | P1, P3, P4, P5 |
| D | P2, P3, P5, P6, P7 | P2, P3, P4, P5, P6, P7 |
| E | P1, P2, P3, P4, P8 | P1, P3, P4, P5, P8 |

**Idea común:** los cinco prompts fallan porque el modelo tiene que adivinar lo que no se le dice (qué código, qué objetivo, qué formato). Un prompt bien formulado define el contrato de la respuesta: qué se pide, con qué datos, bajo qué límites y en qué formato.
