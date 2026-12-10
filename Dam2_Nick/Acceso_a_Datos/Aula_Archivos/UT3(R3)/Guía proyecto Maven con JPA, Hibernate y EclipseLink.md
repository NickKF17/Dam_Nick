# Guía: proyecto Maven con JPA, Hibernate y EclipseLink

Dec 10, 2026 · @KagariSimp

Todos los pasos de tus guías unificados en orden, con el código listo para copiar y pegar.

## 1. Antes de empezar

Elige una ruta según lo que vayas a hacer; los pasos de Eclipse (sección 2) y de la base de datos (sección 3) son comunes.

| Ruta | Cuándo usarla | Tipo de proyecto Maven | Sección |
| --- | --- | --- | --- |
| A. Hibernate desde cero | Crear tus propias entidades (`Producto`, etc.) | Create a simple project | 4 y 5 |
| B. Hibernate desde tablas | Ya tienes la base de datos (ej. `naciones`) y quieres generar las clases | Create a simple project + plugin hbm2java | 6 |
| C. EclipseLink | Proyecto con EclipseLink (`Alumno`, `Ciclo`, `Instituto`) | Arquetipo `standalone-jpa-eclipselink-archetype` | 7 |

Versiones usadas en las guías:

| Componente | Versión |
| --- | --- |
| Eclipse | 2023-09 |
| DTP (Database Development) | 1.15 |
| Conector J (MySQL) | 8.2.0 (EclipseLink) / 9.1.0 (Hibernate) |
| Driver MariaDB | 3.5.1 (ruta A) / 3.3.3 (ruta B) |
| Hibernate Core | 7.4.2.Final (ruta A) / 6.5.2.Final (ruta B) |
| Java | 17 |

**Importante:** no mezcles versiones de Hibernate. Hibernate 7 usa `persistence_3_2.xsd` (versión 3.2) y Hibernate 6.5 usa `persistence_3_1.xsd` (versión 3.1); ya va así en cada plantilla.

## 2. Preparación única de Eclipse

Estos pasos se hacen una sola vez (o al reinstalar Eclipse).

### 2.1 Instalar las DTP (Database Development)

1. Menú **Help → Install New Software**.
2. En *Work with* elige `2023-09 - https://download.eclipse.org/releases/2023-09`.
3. Filtra por `DTP`, marca **Database Development** (todos sus elementos, unos 36) y pulsa **Next** hasta terminar.
4. Reinicia Eclipse si lo pide.

### 2.2 Instalar JBoss Tools (solo para la ruta B)

1. Menú **Help → Eclipse Marketplace**.
2. Busca `jboss tools` y pulsa **Install** en *JBoss Tools 4.29.1.Final*.
3. Desmarca todo y deja marcados únicamente estos cuatro elementos:
   - JBoss Tools Usage Reporting
   - Hibernate Tools
   - JBoss Maven Hibernate Configurator
   - JBoss Maven Integration
4. Acepta las licencias y confirma un par de veces; Eclipse se reiniciará al terminar.

### 2.3 Dos reglas que siempre se aplican

- Después de cambiar el `pom.xml`: menú **Project → Update Maven Project** (o clic derecho en el proyecto → **Maven → Update Project**).
- La carpeta `META-INF` se crea con **New → Folder** (no *Source Folder*) dentro de `src/main/resources`.

## 3. Base de datos MariaDB / MySQL

Abre la consola (en MariaDB: `sudo mariadb`; en MySQL: `mysql -u root -p`) y ejecuta. Cambia el nombre de la base de datos, el usuario y la contraseña por los tuyos.

```sql
CREATE USER 'profe'@'localhost' IDENTIFIED BY 'abc123';
CREATE DATABASE clase_jpa;
GRANT ALL ON clase_jpa.* TO 'profe'@'localhost';
```

Si trabajas con la guía de EclipseLink, la base de datos y el usuario de ejemplo eran estos:

```sql
CREATE USER php@localhost IDENTIFIED BY "abc123";
CREATE DATABASE jpa2024;
GRANT ALL ON jpa2024.* TO php@localhost;
```

En la ruta A no hace falta crear la base de datos a mano: la cadena de conexión lleva `createDatabaseIfNotExist=true` y Hibernate la crea. Sí necesitas que el usuario exista y tenga permisos (`GRANT ALL ON *.* TO 'profe'@'localhost';` si quieres que pueda crear bases de datos).

Para comprobar el resultado desde la consola:

```sql
USE clase_jpa;
SHOW TABLES;
SELECT * FROM Producto;
```

## 4. Ruta A: proyecto Hibernate desde cero

### 4.1 Crear el proyecto Maven

1. **File → New → Maven Project**.
2. Marca **Create a simple project (skip archetype selection)** y pulsa Next.
3. Rellena los campos y deja *Packaging* en `jar`:

| Campo | Valor de ejemplo |
| --- | --- |
| Group Id | `com.dam2.goya` (URL al revés de tu empresa/centro) |
| Artifact Id | `adat-jpa` (nombre del proyecto) |
| Packaging | `jar` |

### 4.2 pom.xml

Abre `pom.xml`, borra su contenido y pega esto. Cambia `groupId` y `artifactId` por los tuyos.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.dam2.goya</groupId>
    <artifactId>adat-jpa</artifactId>
    <version>0.0.1-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Silencia los mensajes de SLF4J (borra o comenta esta dependencia si quieres verlos) -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-nop</artifactId>
            <version>2.0.16</version>
        </dependency>

        <!-- Hibernate (incluye la API de Jakarta Persistence) -->
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>7.4.2.Final</version>
        </dependency>

        <!-- Driver de MySQL -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>9.1.0</version>
        </dependency>
    </dependencies>
</project>
```

Si usas **MariaDB**, sustituye la dependencia del driver de MySQL por esta:

```xml
<dependency>
    <groupId>org.mariadb.jdbc</groupId>
    <artifactId>mariadb-java-client</artifactId>
    <version>3.5.1</version>
</dependency>
```

Guarda y haz **Project → Update Maven Project**.

### 4.3 persistence.xml

Crea la carpeta `META-INF` (New → **Folder**) dentro de `src/main/resources` y dentro el archivo `persistence.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_2.xsd"
             version="3.2">

    <persistence-unit name="clasePU">
        <!-- Una línea <class> por cada entidad: paquete + nombre de la clase -->
        <class>com.dam2.goya.Producto</class>

        <properties>
            <property name="jakarta.persistence.jdbc.url"
                      value="jdbc:mysql://localhost:3306/clase_jpa?createDatabaseIfNotExist=true"/>
            <property name="jakarta.persistence.jdbc.user" value="profe"/>
            <property name="jakarta.persistence.jdbc.password" value="abc123"/>

            <!-- Crea/actualiza las tablas a partir de las entidades -->
            <property name="hibernate.hbm2ddl.auto" value="update"/>
            <!-- Muestra el SQL que genera Hibernate (false para ocultarlo) -->
            <property name="hibernate.show_sql" value="true"/>
            <property name="hibernate.format_sql" value="true"/>
        </properties>
    </persistence-unit>
</persistence>
```

Con **MariaDB** cambia solo la cadena de conexión:

```xml
<property name="jakarta.persistence.jdbc.url"
          value="jdbc:mariadb://localhost:3306/clase_jpa?createDatabaseIfNotExist=true"/>
```

Personaliza como mínimo usuario y contraseña, y añade un `<class>` por cada entidad nueva. `clasePU` es el nombre de la *persistence unit* (puedes cambiarlo, pero debe coincidir con el del `Main`).

### 4.4 La entidad

Crea en `src/main/java` el paquete `com.dam2.goya` (igual que tu groupId) y dentro la clase `Producto`:

```java
package com.dam2.goya;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
//@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column(name = "producto", length = 100, nullable = false, unique = true)
    private String nombre;

    // @Column(nullable = false)
    private double precio;

    // JPA exige siempre un constructor sin argumentos
    public Producto() {
    }

    public Producto(String nombre, double precio) {
        this.nombre = nombre;
        this.precio = precio;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    @Override
    public String toString() {
        return "- Nombre: " + nombre + "\n  Precio: " + precio + "€\n";
    }
}
```

Anotaciones principales:

| Anotación | Para qué sirve |
| --- | --- |
| `@Entity` | Obligatoria. Marca la clase como entidad |
| `@Table` | Opcional. Permite que la tabla se llame distinto que la clase |
| `@Id` | Clave primaria (obligatoria en toda entidad) |
| `@GeneratedValue` | Con `IDENTITY` equivale a AUTO\_INCREMENT |
| `@Column` | Opcional. Nombre, longitud, `nullable`, `unique`… (un `String` sin indicar longitud será de 255) |

### 4.5 La clase Main

En el mismo paquete crea `Main`. Crea la base de datos y la tabla si no existen e inserta un registro:

```java
package com.dam2.goya;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    // Para silenciar el logger de Hibernate descomenta esta línea y la de Level.SEVERE del main
    //private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        // Solo muestra errores, no mensajes informativos
        //LOG_HIBERNATE.setLevel(Level.SEVERE);

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("clasePU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            Producto p = new Producto("Teclado", 25.5);
            em.persist(p);
            em.getTransaction().commit();
            System.out.println("Producto guardado con id " + p.getId());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            em.getTransaction().rollback();
        }

        em.close();
        emf.close();
    }
}
```

Botón derecho sobre `Main` → **Run As → Java Application**. Notas:

- Hibernate escribe mucho en rojo porque usa `System.err`. Para ocultarlo descomenta las dos líneas del `Logger` del `main`, y comenta o borra la dependencia `slf4j-nop` del `pom.xml` solo si quieres ver los mensajes de SLF4J.
- Para no ver las sentencias SQL pon `hibernate.show_sql` a `false` en `persistence.xml`.
- El `commit()` es obligatorio (al revés que con JDBC, no hay autocommit).

### 4.6 CRUD: fragmentos para pegar dentro del `try` (entre `begin()` y `commit()`)

```java
// CREATE: insertar
Producto p = new Producto("Teclado", 25.5);
em.persist(p);

// UPDATE: buscar por clave primaria y modificar
Producto p = em.find(Producto.class, 1L);
if (p != null)
    p.setPrecio(29.9);

// DELETE: buscar y eliminar
Producto p = em.find(Producto.class, 1L);
if (p != null)
    em.remove(p);
```

Solo hace falta `persist()` con objetos nuevos. Los objetos obtenidos con `find()` ya están gestionados por Hibernate y sus cambios se envían al hacer `commit()`.

## 5. Consultas JPQL (rutas A y B)

En JPQL se usa el nombre de la **clase** (`Producto`) y de sus atributos, no el de la tabla ni las columnas. No hace falta `SELECT *`: basta `FROM Producto`. Estas consultas se pegan en el `main` dentro de un `try`; no necesitan transacción porque solo leen.

### 5.1 Datos de prueba (sustituye el bloque del `try` del Main)

Borra antes la base de datos para empezar limpio.

```java
try {
    em.getTransaction().begin();
    Producto p = new Producto("Teclado", 25.50);
    em.persist(p);
    p = new Producto("Ratón", 12.75);
    em.persist(p);
    p = new Producto("Fuente de alimentación", 28.24);
    em.persist(p);
    p = new Producto("Monitor 21\"", 108.32);
    em.persist(p);
    em.getTransaction().commit();
} catch (Exception e) {
    System.out.println("Error: " + e.getMessage());
    em.getTransaction().rollback();
}
```

### 5.2 Listar toda la tabla

Importa `java.util.List` en el `Main`.

```java
try {
    String jpql = "FROM Producto";
    List<Producto> listaProductos = em.createQuery(jpql, Producto.class).getResultList();

    System.out.println("--- LISTADO DE PRODUCTOS ---");
    for (Producto p : listaProductos) {
        System.out.println(p);
    }
    System.out.println("Total de productos: " + listaProductos.size());
} catch (Exception e) {
    System.out.println("Error: " + e.getMessage());
}
```

### 5.3 Filtrar y ordenar

Cambia el valor de `jpql` en el código anterior por cualquiera de estos:

```java
String jpql = "FROM Producto p WHERE p.precio < 50";
String jpql = "FROM Producto p ORDER BY p.precio DESC";
String jpql = "FROM Producto p ORDER BY p.nombre ASC, p.precio DESC";
String jpql = "FROM Producto p WHERE p.nombre LIKE 'Fuente%'";
```

### 5.4 Parámetros con nombre

```java
String jpql = "FROM Producto p WHERE p.precio > :precioMinimo";
List<Producto> listaProductos = em.createQuery(jpql, Producto.class)
        .setParameter("precioMinimo", 50.0)
        .getResultList();
```

Con dos parámetros:

```java
String jpql = "FROM Producto p WHERE p.nombre LIKE :nombre AND p.precio <= :precioMax ORDER BY p.precio ASC";
List<Producto> listaProductos = em.createQuery(jpql, Producto.class)
        .setParameter("precioMax", 150.00)
        .setParameter("nombre", "Tecla%")
        .getResultList();
```

### 5.5 Parámetros posicionales

```java
String jpql = "FROM Producto p WHERE p.nombre LIKE ?1 AND p.precio <= ?2 ORDER BY p.precio ASC";
List<Producto> listaProductos = em.createQuery(jpql, Producto.class)
        .setParameter(2, 150.00)
        .setParameter(1, "Tecla%")
        .getResultList();
```

La misma consulta sin encadenar (necesita `import jakarta.persistence.TypedQuery;`):

```java
String jpql = "FROM Producto p WHERE p.nombre LIKE ?1 AND p.precio <= ?2 ORDER BY p.precio ASC";
TypedQuery<Producto> query1 = em.createQuery(jpql, Producto.class);
TypedQuery<Producto> query2 = query1.setParameter(1, "Tecla%");
TypedQuery<Producto> query3 = query2.setParameter(2, 150.00);
List<Producto> listaProductos = query3.getResultList();
```

### 5.6 Obtener solo algunas columnas

Un solo campo:

```java
String jpql = "SELECT p.nombre FROM Producto p";
List<String> listaNombres = em.createQuery(jpql, String.class).getResultList();
System.out.println("--- LISTADO DE NOMBRES DE PRODUCTOS ---");
for (String nombre : listaNombres) {
    System.out.println(nombre);
}
System.out.println("Total de productos: " + listaNombres.size());
```

Varios campos (cada fila es un `Object[]`):

```java
String jpql = "SELECT p.nombre, p.precio FROM Producto p";
List<Object[]> listaResultados = em.createQuery(jpql, Object[].class).getResultList();
System.out.println("--- LISTADO DE VARIOS ELEMENTOS DE LOS PRODUCTOS ---");
for (Object[] fila : listaResultados) {
    String nombre = (String) fila[0];  // posición 0: p.nombre
    Double precio = (Double) fila[1];  // posición 1: p.precio
    System.out.println("Producto: " + nombre + " | Precio: " + precio + "€");
}
System.out.println("Total de resultados: " + listaResultados.size());
```

## 6. Ruta B: generar las entidades desde tablas existentes

Para una base de datos que ya existe (ejemplo: `naciones`). Requiere haber instalado JBoss Tools (sección 2.2). Los pasos de esta sección se repiten en cada proyecto nuevo.

### 6.1 Crear el proyecto

Igual que en 4.1: **New → Maven Project → Create a simple project**, con tu `groupId` y `artifactId` (ejemplo: `com.dam2.goya` / `adat-jpa3`).

### 6.2 pom.xml con el plugin de Hibernate Tools

Pega este `pom.xml` (plantilla para MySQL). Los comentarios indican qué cambiar para MariaDB. Cambia `groupId`, `artifactId`, nombre de la base de datos, usuario y contraseña.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <!-- Debe corresponderse con el group ID y artifact ID que hayas elegido -->
    <groupId>com.dam2.goya</groupId>
    <artifactId>adat-jpa3</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Evita los mensajes de info de SLF4J -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-nop</artifactId>
            <version>2.0.16</version>
        </dependency>
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>6.5.2.Final</version>
        </dependency>
        <!-- Driver MySQL. Para MariaDB: org.mariadb.jdbc / mariadb-java-client / 3.3.3 -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>9.1.0</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.hibernate.tool</groupId>
                <artifactId>hibernate-tools-maven</artifactId>
                <version>6.5.2.Final</version>
                <configuration>
                    <!-- Directorio donde se dejarán las clases generadas -->
                    <outputDirectory>${project.basedir}/src/main/java</outputDirectory>
                    <!-- Paquete de las clases generadas -->
                    <packageName>model</packageName>
                    <ejb3>true</ejb3>
                    <jdk5>true</jdk5>
                    <properties>
                        <!-- MySQL. Para MariaDB: org.mariadb.jdbc.Driver -->
                        <hibernate.connection.driver_class>com.mysql.cj.jdbc.Driver</hibernate.connection.driver_class>
                        <!-- Datos de conexión. Para MariaDB: jdbc:mariadb://localhost:3306/naciones -->
                        <hibernate.connection.url>jdbc:mysql://localhost:3306/naciones</hibernate.connection.url>
                        <!-- Para MariaDB: org.hibernate.dialect.MariaDBDialect -->
                        <hibernate.dialect>org.hibernate.dialect.MySQLDialect</hibernate.dialect>
                        <hibernate.connection.username>profe</hibernate.connection.username>
                        <hibernate.connection.password>abc123</hibernate.connection.password>
                        <hibernate.default_catalog>naciones</hibernate.default_catalog>
                        <hibernate.default_schema>naciones</hibernate.default_schema>
                    </properties>
                </configuration>
                <dependencies>
                    <dependency>
                        <!-- Mismo driver que arriba (MySQL o MariaDB) -->
                        <groupId>com.mysql</groupId>
                        <artifactId>mysql-connector-j</artifactId>
                        <version>9.1.0</version>
                    </dependency>
                </dependencies>
            </plugin>
        </plugins>
    </build>
</project>
```

Guarda y haz **Project → Update Maven Project**.

### 6.3 Ficheros de configuración de conexión

En `src/main/resources` crea `hibernate.properties`:

```properties
hibernate.connection.driver_class=com.mysql.cj.jdbc.Driver
hibernate.connection.url=jdbc:mysql://localhost:3306/naciones
hibernate.dialect=org.hibernate.dialect.MySQLDialect

hibernate.connection.username=profe
hibernate.connection.password=abc123
hibernate.default_catalog=naciones
hibernate.default_schema=naciones
```

Versión para MariaDB (sustituye las tres primeras líneas):

```properties
hibernate.connection.driver_class=org.mariadb.jdbc.Driver
hibernate.connection.url=jdbc:mariadb://localhost:3306/naciones
hibernate.dialect=org.hibernate.dialect.MariaDBDialect
```

### 6.4 Configuración de Hibernate en Eclipse (asistentes)

1. Clic derecho en el proyecto → **Build Path → Add External Archive** y elige el `.jar` del conector J, guardado en una carpeta que no vayas a mover ni borrar.
2. Clic derecho en el proyecto → **New → Other → Hibernate → Hibernate Configuration File (cfg.xml)**. Créalo en la carpeta `src` y deja el nombre `hibernate.cfg.xml`.
3. Rellena el asistente con estos valores:

| Campo | Valor |
| --- | --- |
| Session factory name | Un nombre relacionado con el proyecto, p. ej. `adat-jpa3-naciones` |
| Database dialect | MySQL |
| Driver class | `com.mysql.cj.jdbc.Driver` (no aparece en el desplegable: escríbelo a mano) |
| Connection URL | `jdbc:mysql://localhost/naciones` (lo último es el nombre de la base de datos) |
| Username / Password | Usuario con acceso a la base de datos y su contraseña |
| Create a console configuration | Marcado |

4. En la ventana *Console Configuration* deja todo por defecto, pero **apunta el nombre** que le pone (ejemplo: `adat-jpa3-naciones`); lo necesitas en el siguiente paso.

El resultado en `src/hibernate.cfg.xml` equivale a esto:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE hibernate-configuration PUBLIC
        "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
        "http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">
<hibernate-configuration>
    <session-factory name="adat-jpa3-naciones">
        <property name="hibernate.connection.driver_class">com.mysql.cj.jdbc.Driver</property>
        <property name="hibernate.connection.password">abc123</property>
        <property name="hibernate.connection.url">jdbc:mysql://localhost/naciones</property>
        <property name="hibernate.connection.username">profe</property>
        <property name="hibernate.dialect">org.hibernate.dialect.MySQLDialect</property>
    </session-factory>
</hibernate-configuration>
```

5. Clic derecho en el proyecto → **New → Other → Hibernate → Hibernate Reverse Engineering File (reveng.xml)**. Créalo también en `src` con el nombre por defecto `hibernate.reveng.xml`.
6. Elige la *Console configuration* del paso anterior y pulsa **Refresh**. A la izquierda aparece la base de datos con sus tablas.
7. Selecciona la base de datos completa (o las tablas **una a una**) y pulsa **Include**. No selecciones varias tablas a la vez: un bug solo incluye la primera.
8. Pulsa **Finish**.

### 6.5 Generar las clases

Clic derecho en el proyecto → **Run As → Maven build…**, escribe en *Goals*:

```text
hibernate-tools:hbm2java
```

Pulsa **Apply** y **Run**. Se genera el paquete `model` con una clase por tabla (con getters y setters). Si no aparece, selecciona la carpeta `model` y pulsa **F5**.

Si prefieres que se genere solo en cada build, añade dentro de `<plugin>` este bloque. Ojo: sobrescribe tus cambios en las clases cada vez, así que bórralo o coméntalo en cuanto ya tengas las clases.

```xml
<executions>
    <execution>
        <id>generate-entities</id>
        <phase>generate-sources</phase>
        <goals>
            <goal>hbm2java</goal>
        </goals>
    </execution>
</executions>
```

Notas sobre el código generado:

- Las claves primarias salen como `@Id @GeneratedValue(strategy=IDENTITY)` (auto-incremento).
- Si hay claves compuestas se crea una clase extra `...Id` (como `CountryLanguagesId`) con `equals` y `hashCode`; Hibernate la gestiona.
- Con tablas muy complejas (por ejemplo `pokemondb`) las anotaciones generadas pueden estar obsoletas y habrá que corregirlas a mano.
- Los nombres salen en plural (`Countries`, `Regions`) porque se copian de las tablas. Puedes renombrarlos a singular, pero entonces actualiza `persistence.xml` y las consultas.

### 6.6 persistence.xml

Crea `src/main/resources/META-INF/persistence.xml` (carpeta con **New → Folder**). Lista una `<class>` por cada entidad que vayas a usar:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_1.xsd"
             version="3.1">

    <persistence-unit name="clasePU">
        <!-- Aquí hay que listar todas las clases que usemos -->
        <class>model.Continents</class>
        <class>model.Countries</class>
        <class>model.CountryLanguages</class>
        <class>model.CountryLanguagesId</class>
        <class>model.CountryStats</class>
        <class>model.CountryStatsId</class>
        <class>model.Languages</class>
        <class>model.RegionAreas</class>
        <class>model.Regions</class>

        <properties>
            <!-- MySQL. Para MariaDB: jdbc:mariadb://localhost:3306/naciones -->
            <property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/naciones"/>
            <property name="jakarta.persistence.jdbc.user" value="profe"/>
            <property name="jakarta.persistence.jdbc.password" value="abc123"/>

            <!-- Crea/actualiza las tablas a partir de las entidades -->
            <property name="hibernate.hbm2ddl.auto" value="update"/>
            <!-- Muestra el SQL que genera Hibernate -->
            <property name="hibernate.show_sql" value="false"/>
            <property name="hibernate.format_sql" value="true"/>
        </properties>
    </persistence-unit>
</persistence>
```

### 6.7 Clase Main con ejemplos

Crea el paquete `main` en `src/main/java` y dentro la clase `Main`:

```java
package main;

import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import model.*;

public class Main {

    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.SEVERE);

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("clasePU");
        EntityManager em = emf.createEntityManager();

        try {
            listadoNombresPaises(em);
            // verIdiomas(em, "Spain");
            // paisesDeUnContinente(em, "Europe");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        em.close();
        emf.close();
    }

    // Consulta JPQL simple
    public static void listadoNombresPaises(EntityManager em) {
        String jpql = "SELECT pais.name FROM Countries pais";
        List<String> listaNombres = em.createQuery(jpql, String.class).getResultList();
        System.out.println("--- Nombres de todos los países ---");
        for (String nombre : listaNombres) {
            System.out.println(nombre);
        }
        System.out.println("Total de países: " + listaNombres.size());
    }

    // Consulta multitabla usando la relación OneToMany (sin JPQL de unión)
    public static void verIdiomas(EntityManager em, String pais) {
        String jpql = "FROM Countries WHERE name = :pais";
        List<Countries> listaPaises = em.createQuery(jpql, Countries.class)
                .setParameter("pais", pais)
                .getResultList();
        if (listaPaises.isEmpty())
            System.out.println("No existe ese país");
        else if (listaPaises.size() != 1)
            System.out.println("Hay más de un país con el mismo nombre");
        else {
            Countries miPais = listaPaises.get(0);
            Set<CountryLanguages> listaIdiomas = miPais.getCountryLanguageses();
            if (listaIdiomas.size() != 0) {
                System.out.println("--- Idiomas de " + pais + " ---");
                for (CountryLanguages fila : listaIdiomas)
                    System.out.println(fila.getLanguages().getLanguage());
            } else
                System.out.println("No hay idiomas para " + pais);
        }
    }

    // Consulta multitabla con JOIN en JPQL
    public static void paisesDeUnContinente(EntityManager em, String continente) {
        String jpql = "SELECT c FROM Countries c "
                + "JOIN c.regions r "
                + "JOIN r.continents co "
                + "WHERE co.name = :continente "
                + "ORDER BY c.name";
        List<Countries> paises = em.createQuery(jpql, Countries.class)
                .setParameter("continente", continente)
                .getResultList();

        System.out.println("--- Países de " + continente + " ---");
        for (Countries pais : paises) {
            System.out.println(pais.getName());
        }
    }
}
```

Los nombres de getters (`getCountryLanguageses`, `getLanguages().getLanguage()`) dependen de lo que genere Hibernate Tools; comprueba en tus clases generadas cómo se llaman.

Sobre la relación que genera Hibernate en `Countries`:

```java
@OneToMany(fetch=FetchType.LAZY, mappedBy="countries")
public Set<CountryLanguages> getCountryLanguageses() {
    return this.countryLanguageses;
}
```

- `OneToMany`: un país tiene muchos idiomas.
- `FetchType.LAZY`: los elementos se cargan de la base de datos solo cuando se piden (más rápido y menos memoria). `EAGER` los cargaría de inmediato.
- `mappedBy="countries"`: el atributo de `CountryLanguages` que establece la relación se llama `countries`.

## 7. Ruta C: proyecto EclipseLink con arquetipo

EclipseLink usa `javax.persistence` (JPA 2.0) y no `jakarta.persistence`; no mezcles estos imports con los de Hibernate. Necesita tener instaladas las DTP (sección 2.1).

### 7.1 Crear el proyecto con el arquetipo

1. **File → New → Maven Project**. Deja **desmarcado** *Create a simple project* y pulsa Next.
2. En *Filter* escribe `eclipselink` y elige `com.github.lalyos` / `standalone-jpa-eclipselink-archetype` (versión 0.0.2). Next.
3. Rellena los parámetros y pulsa **Finish**:

| Campo | Valor de ejemplo |
| --- | --- |
| Group Id | `org.eclipselink.maven` |
| Artifact Id | `jpa202401` |
| Version | `0.0.1-SNAPSHOT` |
| Package | `org.eclipselink.maven.jpa202401` |
| run archetype generation interactively | Marcado |

4. Al ser interactivo, ve a la pestaña **Console** de Eclipse, escribe `Y` y pulsa Enter para confirmar las propiedades.

El proyecto ya funciona: incluye las entidades de ejemplo `Department` y `Employee` y la clase `JpaTest`, que usa una base de datos Derby embebida. Los datos de conexión están en `src/main/resources/META-INF/persistence.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="http://java.sun.com/xml/ns/persistence"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://java.sun.com/xml/ns/persistence http://java.sun.com/xml/ns/persistence/persistence_2_0.xsd"
    version="2.0">
    <persistence-unit name="persistenceUnit" transaction-type="RESOURCE_LOCAL">
        <exclude-unlisted-classes>false</exclude-unlisted-classes>
        <properties>
            <property name="javax.persistence.jdbc.driver" value="org.apache.derby.jdbc.EmbeddedDriver" />
            <property name="javax.persistence.jdbc.url" value="jdbc:derby:simpleDb;create=true" />
            <property name="javax.persistence.jdbc.user" value="jpa202401" />
            <property name="javax.persistence.jdbc.password" value="jpa202401" />

            <!-- EclipseLink crea el esquema automáticamente -->
            <property name="eclipselink.ddl-generation" value="create-tables" />
            <property name="eclipselink.ddl-generation.output-mode" value="database" />
            <property name="eclipselink.logging.level" value="SEVERE" />
        </properties>
    </persistence-unit>
</persistence>
```

### 7.2 Cambiar a MariaDB / MySQL

1. Crea la base de datos y el usuario (sección 3; ejemplo `jpa2024` / `php`).
2. Añade el conector J: clic derecho en el proyecto → **Build Path → Add External Archive** y elige el `.jar` (versión 8.2.0). Debe aparecer bajo *Referenced Libraries*. Alternativa Maven: añade la dependencia `mysql-connector-j` al `pom.xml` y haz *Update Maven Project*.
3. Crea el perfil de conexión: clic derecho en el proyecto → **New → Other → Connection Profiles → Connection Profile**.
4. Elige **MySQL** y ponle nombre (ejemplo: `JPA-MySQL`).
5. En el driver *MySQL JDBC Driver* rellena:

| Campo | Valor |
| --- | --- |
| Database | `jpa2024` |
| URL | `jdbc:mysql://localhost:3306/jpa2024` |
| User name | `php` |
| Password | `abc123` (marca **Save password**) |

6. Abre `persistence.xml` con el editor de Eclipse, pestaña **Connection** (abajo) → **Populate from connection…** → elige `JPA-MySQL` → OK. Eclipse copia los datos al XML.
7. Cambia el driver por el recomendado actualmente (con `cj`; el que pone Eclipse por defecto está desaconsejado): `com.mysql.cj.jdbc.Driver`. Guarda el archivo.

Resultado equivalente en XML (solo cambian las cuatro propiedades `jdbc`):

```xml
<property name="javax.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver" />
<property name="javax.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/jpa2024" />
<property name="javax.persistence.jdbc.user" value="php" />
<property name="javax.persistence.jdbc.password" value="abc123" />
```

Ejecuta `JpaTest` de nuevo: el resultado en consola es el mismo, pero ahora usa MariaDB/MySQL. Comprueba las tablas creadas desde la consola SQL:

```sql
USE jpa2024;
SHOW TABLES;
SELECT * FROM DEPARTMENT;
SELECT * FROM EMPLOYEE;
```

### 7.3 Limpiar el proyecto de ejemplo

1. Borra las clases de ejemplo (`Department`, `Employee`) y su paquete, y las tablas ya creadas en la base de datos.
2. Refactoriza (clic derecho → **Refactor → Rename**) la clase `JpaTest` con otro nombre, por ejemplo `MyJPA`, y déjala así:

```java
package org.eclipselink.maven.jpa202401.jpa;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;

public class MyJPA {

    private EntityManager manager;

    public MyJPA(EntityManager manager) {
        this.manager = manager;
    }

    public static void main(String[] args) {
        EntityManagerFactory factory = Persistence.createEntityManagerFactory("persistenceUnit");
        EntityManager manager = factory.createEntityManager();
        MyJPA test = new MyJPA(manager);
        EntityTransaction tx = manager.getTransaction();
        tx.begin();
        try {
            System.out.println("Lets go!");
        } catch (Exception e) {
            e.printStackTrace();
        }
        tx.commit();
    }
}
```

### 7.4 Entidades (Alumno, Ciclo, Instituto)

Crea las tres clases en el paquete `org.eclipselink.maven.jpa202401.jpa`. Primero versión mínima:

```java
import javax.persistence.*;

@Entity
public class Alumno {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
}
```

Registra las tres clases en `persistence.xml` (se puede hacer desde el asistente), dentro de `<persistence-unit>` y antes de `<exclude-unlisted-classes>`:

```xml
<class>org.eclipselink.maven.jpa202401.jpa.Alumno</class>
<class>org.eclipselink.maven.jpa202401.jpa.Ciclo</class>
<class>org.eclipselink.maven.jpa202401.jpa.Instituto</class>
```

Ejecútalo: crea las tres tablas. Ahora la versión completa con relaciones y constructores. Borra antes las tablas para que se regeneren con la nueva estructura y las claves foráneas.

```java
import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

@Entity
public class Alumno {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    private String nombre;
    private String apellidos;

    @ManyToOne
    private Ciclo ciclo;

    private int curso;

    @ManyToOne
    private Instituto instituto;

    public Alumno() {}

    public Alumno(String nombre, String apellidos, Ciclo ciclo, int curso, Instituto instituto) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.ciclo = ciclo;
        this.curso = curso;
        this.instituto = instituto;
    }
}

@Entity
public class Ciclo {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    private String nombre;

    @OneToMany(mappedBy = "ciclo", cascade = CascadeType.PERSIST)
    private List<Alumno> alumnos = new ArrayList<Alumno>();

    public Ciclo() {}

    public Ciclo(String nombre) {
        this.nombre = nombre;
    }
}

@Entity
public class Instituto {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    private String nombre;

    @OneToMany(mappedBy = "instituto", cascade = CascadeType.PERSIST)
    private List<Alumno> alumnos = new ArrayList<Alumno>();

    public Instituto() {}

    public Instituto(String nombre) {
        this.nombre = nombre;
    }
}
```

Cada clase va en **su propio archivo** (`Alumno.java`, `Ciclo.java`, `Instituto.java`); aquí están juntas solo para copiarlas. Los imports se repiten en cada archivo.

### 7.5 Insertar datos desde el main

Sustituye el bloque `try` de `MyJPA.main` por:

```java
try {
    System.out.println("Lets go!");
    Instituto goya = new Instituto("IES Francisco de Goya");
    Ciclo dam = new Ciclo("DAM");
    manager.persist(goya);
    manager.persist(dam);
    Alumno alumno1 = new Alumno("Álex Miguel", "Coronel Montalvo", dam, 2, goya);
    manager.persist(alumno1);
} catch (Exception e) {
    e.printStackTrace();
}
tx.commit();
```

En EclipseLink con `GenerationType.AUTO` la secuencia de claves es común a todas las tablas del proyecto (no una por tabla como el AUTO\_INCREMENT de MariaDB/MySQL) y se reserva de 50 en 50.

## 8. Errores frecuentes y checklist

| Síntoma | Causa y solución |
| --- | --- |
| `No Persistence provider for EntityManager named ...` | `persistence.xml` no está en `src/main/resources/META-INF/`, la carpeta se creó como *Source Folder*, o el nombre de la unidad no coincide con el del `main` |
| Una entidad no se detecta (Hibernate) | Falta su línea `<class>` en `persistence.xml` |
| No encuentra el driver | Falta la dependencia en el `pom.xml` o el `.jar` en el Build Path; haz *Update Maven Project* |
| `Communications link failure` / acceso denegado | MariaDB/MySQL parado, o usuario/contraseña/permisos (`GRANT`) incorrectos |
| Los cambios no llegan a la tabla | Falta `getTransaction().commit()` |
| La tabla no refleja una entidad modificada | Borra la tabla (o la base de datos) y vuelve a ejecutar; `update`/`create-tables` no rehacen la estructura existente |
| Salida roja y muy larga en consola | Es log de Hibernate por `System.err`: usa el `Logger` en `SEVERE` y/o `hibernate.show_sql=false` |
| El proyecto no compila tras tocar el `pom.xml` | **Project → Update Maven Project** |
| Errores de `javax` / `jakarta` | Hibernate 6/7 usa `jakarta.persistence`; EclipseLink 2.x del arquetipo usa `javax.persistence` |

Checklist para cada proyecto nuevo (ruta A):

- [ ] Maven Project simple con `groupId` y `artifactId`
- [ ] `pom.xml` pegado y *Update Maven Project*
- [ ] Base de datos y usuario creados (o `createDatabaseIfNotExist=true`)
- [ ] `src/main/resources/META-INF/persistence.xml` con usuario, contraseña y una `<class>` por entidad
- [ ] Entidad con `@Entity`, `@Id`, constructor vacío
- [ ] `Main` con `createEntityManagerFactory("clasePU")` y `commit()`
- [ ] Ejecutar y comprobar las tablas en la consola SQL
