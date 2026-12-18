# Manual: uso de Hibernate (JPA) desde IntelliJ IDEA

**Generación de entidades a partir de una base de datos existente (classicmodels) y ejecución de consultas multitabla con JPQL**

Práctica Hibernate/EclipseLink · Opción: Hibernate desde IntelliJ IDEA
Hibernate ORM 7.4 · MySQL en Docker · Java 17+ · Maven · Usuario `profe` / contraseña `abc123`

---

## 1. Objetivo y requisitos

Este manual explica paso a paso cómo crear en IntelliJ IDEA un proyecto Maven que usa **Hibernate (JPA)** para trabajar con la base de datos **classicmodels**, que ya existe en MySQL. Sigue el mismo planteamiento que las guías de clase (proyecto Maven, `persistence.xml`, `EntityManager` y JPQL), pero con IntelliJ en lugar de Eclipse.

El proyecto incluye las entidades que representan las 8 tablas y un programa que ejecuta consultas que combinan varias tablas.

### Datos de conexión usados en todo el manual

| Dato | Valor |
|---|---|
| Servidor | `localhost`, puerto `3306` |
| Base de datos | `classicmodels` |
| Usuario | `profe` |
| Contraseña | `abc123` |

### Requisitos previos

- IntelliJ IDEA (Community o Ultimate).
- JDK 17 o superior (el proyecto compila con `release 17`; funciona con 21).
- Docker, para el contenedor de MySQL (paso 2). Si ya tienes un MySQL/MariaDB instalado en el equipo, puedes usarlo y saltarte la parte de Docker.
- El fichero `classicmodels.sql` (incluido en la carpeta `sql/` del proyecto).
- Conexión a Internet la primera vez, para que Maven descargue las dependencias.

### Tablas de la base de datos

| Tabla | Clave primaria | Relaciones (FK) |
|---|---|---|
| offices | officeCode | - |
| employees | employeeNumber | officeCode → offices; reportsTo → employees |
| customers | customerNumber | salesRepEmployeeNumber → employees |
| payments | (customerNumber, checkNumber) | customerNumber → customers |
| orders | orderNumber | customerNumber → customers |
| orderdetails | (orderNumber, productCode) | orderNumber → orders; productCode → products |
| products | productCode | productLine → productlines |
| productlines | productLine | - |

---

## 2. MySQL en Docker y carga de la base de datos

### 2.1. Crear el contenedor de MySQL

Docker empaqueta MySQL en un contenedor que se ejecuta en nuestra máquina. Se crea una sola vez con (todo en una línea):

```bash
docker run --name mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=abc123 -d mysql
```

- `--name mysql` es el nombre del contenedor.
- `-p 3306:3306` redirige el puerto 3306 de nuestra máquina al del contenedor.
- `-e MYSQL_ROOT_PASSWORD=abc123` asigna la contraseña `abc123` al usuario `root` de MySQL.

Comandos útiles (al reiniciar el equipo el contenedor no arranca solo):

```bash
docker ps               # ver si está funcionando
docker start mysql      # arrancarlo
docker stop mysql       # pararlo
docker restart mysql    # reiniciarlo
docker rm mysql         # borrarlo
```

### 2.2. Copiar el script SQL al contenedor y cargarlo

Desde la carpeta donde esté `classicmodels.sql` (si no, pon la ruta completa):

```bash
docker cp classicmodels.sql mysql:/root
docker exec -it mysql bash
mysql -u root -pabc123 < /root/classicmodels.sql
```

El script crea la base de datos `classicmodels`, las tablas, las claves foráneas y todos los datos.

### 2.3. Crear el usuario de trabajo `profe`

Sin salir del contenedor, entra en la consola de MySQL y crea el usuario que usarán los programas Java. La IP `172.17.0.1` es la que usa la interfaz de red virtual de Docker en la máquina anfitriona:

```bash
mysql -u root -pabc123
```

```sql
create user profe@172.17.0.1 identified by 'abc123';
grant all on *.* to profe@172.17.0.1;
flush privileges;
```

> Si al ejecutar el programa aparece `Access denied for user 'profe'@...` (por ejemplo con Docker Desktop en Windows o Mac, donde la conexión llega con otra IP), crea el usuario para cualquier origen: `create user profe@'%' identified by 'abc123';` y repite el `grant` y el `flush privileges`.
> Si tu MySQL no es el de Docker y el usuario `profe` ya existe, no hace falta crear nada.

### 2.4. Comprobación

Dentro de la consola de MySQL:

```sql
USE classicmodels;
SHOW TABLES;
SELECT COUNT(*) FROM customers;
```

Debe listar 8 tablas (customers, employees, offices, orderdetails, orders, payments, productlines, products) y devolver 122 clientes.

---

## 3. Crear el proyecto Maven en IntelliJ IDEA

1. **File > New > Project...**
2. Elige **Java** como generador, **Maven** como sistema de compilación y un JDK 17 o superior.
3. Nombre: `adat-jpa-classicmodels`. En **Advanced Settings**: GroupId `com.dam2.goya`, ArtifactId `adat-jpa-classicmodels`.
4. Pulsa **Create**. IntelliJ genera `pom.xml` y la estructura `src/main/java` y `src/main/resources`.

> **Sobre el Conector J:** en la guía de Eclipse se descargaba el `.jar` a mano y se añadía con *Build Path > Add External Archives*. En un proyecto Maven no hace falta: basta con la dependencia `mysql-connector-j` del `pom.xml` (paso 4) y Maven la descarga solo.

### Estructura final del proyecto

```text
adat-jpa-classicmodels/
 |-- pom.xml
 |-- sql/classicmodels.sql
 `-- src/main/
     |-- java/com/dam2/goya/
     |   |-- Main.java
     |   `-- model/
     |       |-- Office.java        |-- Product.java
     |       |-- Employee.java      |-- ProductLine.java
     |       |-- Customer.java      |-- OrderDetail.java  + OrderDetailId.java
     |       |-- Order.java         `-- Payment.java      + PaymentId.java
     `-- resources/META-INF/persistence.xml
```

---

## 4. Añadir las dependencias (pom.xml)

Se necesitan tres dependencias: **hibernate-core** (el ORM, incluye la API de Jakarta Persistence), **mysql-connector-j** (el driver JDBC de MySQL) y **slf4j-nop** (evita los mensajes de info de SLF4J). Sustituye el contenido de `pom.xml` por:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
      xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
      xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
      https://maven.apache.org/xsd/maven-4.0.0.xsd">
      <modelVersion>4.0.0</modelVersion>
      <groupId>com.dam2.goya</groupId>
      <artifactId>adat-jpa-classicmodels</artifactId>
      <version>0.0.1-SNAPSHOT</version>

      <properties>
            <maven.compiler.release>17</maven.compiler.release>
            <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
            <hibernate.version>7.4.14.Final</hibernate.version>
      </properties>

      <dependencies>
            <!-- Evita los mensajes de info de SLF4J -->
            <dependency>
                  <groupId>org.slf4j</groupId>
                  <artifactId>slf4j-nop</artifactId>
                  <version>2.0.16</version>
            </dependency>

            <!-- Hibernate (incluye la API de Jakarta Persistence) -->
            <dependency>
                  <groupId>org.hibernate.orm</groupId>
                  <artifactId>hibernate-core</artifactId>
                  <version>${hibernate.version}</version>
            </dependency>

            <!-- Driver J de MySQL (el mismo que usábamos con JDBC) -->
            <dependency>
                  <groupId>com.mysql</groupId>
                  <artifactId>mysql-connector-j</artifactId>
                  <version>9.1.0</version>
            </dependency>
      </dependencies>

      <build>
            <plugins>
                  <!-- Permite ejecutar con: mvn compile exec:java -->
                  <plugin>
                        <groupId>org.codehaus.mojo</groupId>
                        <artifactId>exec-maven-plugin</artifactId>
                        <version>3.5.0</version>
                        <configuration>
                              <mainClass>com.dam2.goya.Main</mainClass>
                        </configuration>
                  </plugin>
            </plugins>
      </build>
</project>
```

Si usas MariaDB en lugar de MySQL, cambia el driver por:

```xml
<dependency>
    <groupId>org.mariadb.jdbc</groupId>
    <artifactId>mariadb-java-client</artifactId>
    <version>3.5.1</version>
</dependency>
```

Después pulsa **Load Maven Changes** (icono con una "m" que aparece sobre el pom, equivalente al *Update Maven Project* de Eclipse) o **Maven > Reload All Maven Projects**. Hay que hacerlo siempre que se cambie el `pom.xml`.

---

## 5. Configurar JPA/Hibernate (persistence.xml)

Crea la carpeta `META-INF` dentro de `src/main/resources` (clic derecho sobre *resources* > **New > Directory**; es un directorio normal, no una carpeta de código) y dentro el archivo `persistence.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence
             https://jakarta.ee/xml/ns/persistence/persistence_3_2.xsd"
             version="3.2">

    <persistence-unit name="clasePU">
        <!-- Una línea class por cada entidad que use la aplicación -->
        <class>com.dam2.goya.model.Office</class>
        <class>com.dam2.goya.model.Employee</class>
        <class>com.dam2.goya.model.Customer</class>
        <class>com.dam2.goya.model.Payment</class>
        <class>com.dam2.goya.model.Order</class>
        <class>com.dam2.goya.model.OrderDetail</class>
        <class>com.dam2.goya.model.Product</class>
        <class>com.dam2.goya.model.ProductLine</class>

        <properties>
            <property name="jakarta.persistence.jdbc.url"
                      value="jdbc:mysql://localhost:3306/classicmodels"/>
            <property name="jakarta.persistence.jdbc.user" value="profe"/>
            <property name="jakarta.persistence.jdbc.password" value="abc123"/>

            <!-- La base de datos ya existe: Hibernate no debe crear ni modificar tablas -->
            <property name="hibernate.hbm2ddl.auto" value="none"/>
            <!-- Muestra el SQL que genera Hibernate (ponlo a false para ocultarlo) -->
            <property name="hibernate.show_sql" value="true"/>
            <property name="hibernate.format_sql" value="true"/>
        </properties>
    </persistence-unit>
</persistence>
```

Puntos importantes:

- **Usuario y contraseña**: `profe` y `abc123`. Si tu base de datos no está en `localhost:3306/classicmodels`, cambia la URL.
- Hay que poner **una línea `<class>` por cada entidad** que use la aplicación, con el nombre completo (paquete + clase).
- `hibernate.hbm2ddl.auto = none`: la base de datos ya existe, así que Hibernate no debe crear ni modificar tablas. (En los ejemplos de clase se usaba `update` porque allí las tablas se creaban a partir de las entidades.)
- `show_sql` y `format_sql` muestran en consola el SQL real que genera Hibernate. Ponlo a `false` si no quieres verlo.
- `clasePU` es el nombre de la unidad de persistencia (PU = *Persistence Unit*); es el que se usa luego en `Persistence.createEntityManagerFactory("clasePU")`.
- Con MariaDB la URL sería `jdbc:mariadb://localhost:3306/classicmodels`.

---

## 6. Generar las entidades a partir de la base de datos existente

Hay que tener una clase Java anotada (entidad) por cada tabla. Con una base de datos ya existente pueden generarse automáticamente con el plugin **hbm2java**, que no viene con el IDE pero se invoca desde Maven (así se hizo en clase con la base de datos de Pokémon).

### 6.1. Generación automática con hbm2java

1. En `src/main/resources` crea el archivo `hibernate.properties` con la conexión a la base de datos:

```properties
hibernate.connection.driver_class=com.mysql.cj.jdbc.Driver
hibernate.connection.url=jdbc:mysql://localhost:3306/classicmodels
hibernate.connection.username=profe
hibernate.connection.password=abc123
hibernate.default_catalog=classicmodels
```

   (Con MariaDB: `org.mariadb.jdbc.Driver` y `jdbc:mariadb://localhost:3306/classicmodels`. Revisa que el nombre de la base de datos esté bien escrito en los dos sitios donde aparece.)

2. Ejecuta el *goal* del plugin. En IntelliJ, desde la ventana **Maven** (a la derecha) pulsa **Execute Maven Goal** (icono de la "m" con un triángulo) y escribe:

```text
org.hibernate.orm:hibernate-maven-plugin:7.4.14.Final:hbm2java
```

   También puede lanzarse desde el terminal de IntelliJ, en la carpeta del proyecto:

```bash
mvn org.hibernate.orm:hibernate-maven-plugin:7.4.14.Final:hbm2java
```

3. Las clases generadas aparecen en `target/generated-sources`. Cópialas al paquete `src/main/java/com/dam2/goya/model` (acuérdate de cambiar la línea `package` si hace falta).
4. Revisa el resultado. El propio plugin puede generar **más clases que tablas** (por ejemplo, una clase para cada clave primaria compuesta) y anotaciones **obsoletas (deprecated)**, como `@GenericGenerator`, que conviene corregir a mano. Con bases de datos complejas el código generado puede necesitar ajustes importantes.
5. Una vez generadas y copiadas las clases, **borra o renombra `hibernate.properties`**: la aplicación usa la conexión del `persistence.xml`, y no conviene tener dos configuraciones de conexión a la vez.

> En las guías de clase la generación con las *JBoss Tools* y el asistente *Hibernate Reverse Engineering* es específica de Eclipse y no existe en IntelliJ; el equivalente es el plugin Maven de este apartado.

### 6.2. Entidades de este proyecto

Las entidades de este proyecto están escritas a partir del esquema de las tablas (el resultado que debería dar el generador, ya revisado y sin anotaciones obsoletas) y están en `src/main/java/com/dam2/goya/model`. Basta con crear el paquete y las clases (New > Java Class) con el contenido que se muestra al final de este apartado.

### Reglas de mapeo aplicadas

- Cada tabla es una clase con `@Entity` y `@Table(name=...)`; cada columna es un atributo (si el nombre coincide, no hace falta `@Column`).
- `@Id` marca la clave primaria (obligatoria en Hibernate para toda tabla). Aquí no se usa `@GeneratedValue` porque los códigos los asigna la base de datos existente.
- Cada clave foránea se convierte en `@ManyToOne` + `@JoinColumn` en el lado "muchos" y, opcionalmente, en `@OneToMany(mappedBy=...)` en el lado "uno" para poder navegar en los dos sentidos.
- **Claves compuestas** (orderdetails y payments): una clase `@Embeddable` con los campos de la clave (con `equals` y `hashCode`) usada como `@EmbeddedId`, y las relaciones enlazadas con `@MapsId`. Es el equivalente de las clases `...Id` que genera el plugin.
- La relación **employees.reportsTo** es una auto-relación: `manager` (ManyToOne) y `subordinates` (OneToMany).
- La tabla **orders** se mapea con la clase `Order` pero con `@Entity(name = "CustomerOrder")`, porque *order* es palabra reservada en JPQL/SQL y podría dar conflictos. **En JPQL hay que escribir `CustomerOrder`**.
- Se usa `FetchType.LAZY` (carga perezosa) en las relaciones: los datos relacionados solo se cargan cuando se necesitan.
- En **productlines** no se mapea la columna binaria `image` (no se utiliza).
- Todas las entidades tienen constructor sin argumentos (JPA lo exige; al no declarar otros, Java crea uno por defecto).

### Ejemplo: entidad Customer

```java
package com.dam2.goya.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @Column(name = "customerNumber")
    private Integer customerNumber;

    private String customerName;
    private String contactLastName;
    private String contactFirstName;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;

    @Column(name = "creditLimit", precision = 10, scale = 2)
    private BigDecimal creditLimit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salesRepEmployeeNumber")
    private Employee salesRep;

    @OneToMany(mappedBy = "customer")
    private List<Order> orders = new ArrayList<>();

    @OneToMany(mappedBy = "customer")
    private List<Payment> payments = new ArrayList<>();

    public Integer getCustomerNumber() { return customerNumber; }
    public void setCustomerNumber(Integer customerNumber) { this.customerNumber = customerNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getContactLastName() { return contactLastName; }
    public void setContactLastName(String contactLastName) { this.contactLastName = contactLastName; }
    public String getContactFirstName() { return contactFirstName; }
    public void setContactFirstName(String contactFirstName) { this.contactFirstName = contactFirstName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }
    public Employee getSalesRep() { return salesRep; }
    public void setSalesRep(Employee salesRep) { this.salesRep = salesRep; }
    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }

    @Override
    public String toString() { return "Customer[" + customerNumber + ", " + customerName + "]"; }
}
```

### Ejemplo: entidad con clave compuesta (OrderDetail)

```java
package com.dam2.goya.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "orderdetails")
public class OrderDetail {

    @EmbeddedId
    private OrderDetailId id = new OrderDetailId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("orderNumber")
    @JoinColumn(name = "orderNumber")
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productCode")
    @JoinColumn(name = "productCode")
    private Product product;

    @Column(name = "quantityOrdered")
    private Integer quantityOrdered;

    @Column(name = "priceEach", precision = 10, scale = 2)
    private BigDecimal priceEach;

    @Column(name = "orderLineNumber")
    private Short orderLineNumber;

    public OrderDetailId getId() { return id; }
    public void setId(OrderDetailId id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public Integer getQuantityOrdered() { return quantityOrdered; }
    public void setQuantityOrdered(Integer quantityOrdered) { this.quantityOrdered = quantityOrdered; }
    public BigDecimal getPriceEach() { return priceEach; }
    public void setPriceEach(BigDecimal priceEach) { this.priceEach = priceEach; }
    public Short getOrderLineNumber() { return orderLineNumber; }
    public void setOrderLineNumber(Short orderLineNumber) { this.orderLineNumber = orderLineNumber; }
}
```

```java
package com.dam2.goya.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/** Clave primaria compuesta de orderdetails: (orderNumber, productCode). */
@Embeddable
public class OrderDetailId implements Serializable {

    @Column(name = "orderNumber")
    private Integer orderNumber;

    @Column(name = "productCode", length = 15)
    private String productCode;

    public OrderDetailId() {}

    public OrderDetailId(Integer orderNumber, String productCode) {
        this.orderNumber = orderNumber;
        this.productCode = productCode;
    }

    public Integer getOrderNumber() { return orderNumber; }
    public void setOrderNumber(Integer orderNumber) { this.orderNumber = orderNumber; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderDetailId that)) return false;
        return Objects.equals(orderNumber, that.orderNumber) && Objects.equals(productCode, that.productCode);
    }

    @Override
    public int hashCode() { return Objects.hash(orderNumber, productCode); }
}
```

### Resto de entidades

```java
package com.dam2.goya.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "offices")
public class Office {

    @Id
    @Column(name = "officeCode", length = 10)
    private String officeCode;

    private String city;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String state;
    private String country;
    private String postalCode;
    private String territory;

    @OneToMany(mappedBy = "office")
    private List<Employee> employees = new ArrayList<>();

    public String getOfficeCode() { return officeCode; }
    public void setOfficeCode(String officeCode) { this.officeCode = officeCode; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getTerritory() { return territory; }
    public void setTerritory(String territory) { this.territory = territory; }
    public List<Employee> getEmployees() { return employees; }
    public void setEmployees(List<Employee> employees) { this.employees = employees; }

    @Override
    public String toString() { return "Office[" + officeCode + ", " + city + "]"; }
}
```

```java
package com.dam2.goya.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @Column(name = "employeeNumber")
    private Integer employeeNumber;

    private String lastName;
    private String firstName;
    private String extension;
    private String email;
    private String jobTitle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "officeCode", nullable = false)
    private Office office;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reportsTo")
    private Employee manager;

    @OneToMany(mappedBy = "manager")
    private List<Employee> subordinates = new ArrayList<>();

    @OneToMany(mappedBy = "salesRep")
    private List<Customer> customers = new ArrayList<>();

    public Integer getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(Integer employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public Office getOffice() { return office; }
    public void setOffice(Office office) { this.office = office; }
    public Employee getManager() { return manager; }
    public void setManager(Employee manager) { this.manager = manager; }
    public List<Employee> getSubordinates() { return subordinates; }
    public void setSubordinates(List<Employee> subordinates) { this.subordinates = subordinates; }
    public List<Customer> getCustomers() { return customers; }
    public void setCustomers(List<Customer> customers) { this.customers = customers; }

    @Override
    public String toString() { return "Employee[" + employeeNumber + ", " + firstName + " " + lastName + "]"; }
}
```

```java
package com.dam2.goya.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// "order" es palabra reservada en HQL/SQL. Para evitar conflictos, la clase Java se llama Order,
// pero en HQL la entidad se llama CustomerOrder (ver @Entity(name = ...)).
@Entity(name = "CustomerOrder")
@Table(name = "orders")
public class Order {

    @Id
    @Column(name = "orderNumber")
    private Integer orderNumber;

    @Column(name = "orderDate")
    private LocalDate orderDate;

    @Column(name = "requiredDate")
    private LocalDate requiredDate;

    @Column(name = "shippedDate")
    private LocalDate shippedDate;

    private String status;

    @Column(columnDefinition = "text")
    private String comments;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customerNumber", nullable = false)
    private Customer customer;

    @OneToMany(mappedBy = "order")
    private List<OrderDetail> details = new ArrayList<>();

    public Integer getOrderNumber() { return orderNumber; }
    public void setOrderNumber(Integer orderNumber) { this.orderNumber = orderNumber; }
    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }
    public LocalDate getRequiredDate() { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate) { this.requiredDate = requiredDate; }
    public LocalDate getShippedDate() { return shippedDate; }
    public void setShippedDate(LocalDate shippedDate) { this.shippedDate = shippedDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public List<OrderDetail> getDetails() { return details; }
    public void setDetails(List<OrderDetail> details) { this.details = details; }

    @Override
    public String toString() { return "Order[" + orderNumber + ", " + orderDate + ", " + status + "]"; }
}
```

```java
package com.dam2.goya.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
public class Payment {

    @EmbeddedId
    private PaymentId id = new PaymentId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("customerNumber")
    @JoinColumn(name = "customerNumber")
    private Customer customer;

    @Column(name = "paymentDate")
    private LocalDate paymentDate;

    @Column(precision = 10, scale = 2)
    private BigDecimal amount;

    public PaymentId getId() { return id; }
    public void setId(PaymentId id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
```

```java
package com.dam2.goya.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/** Clave primaria compuesta de payments: (customerNumber, checkNumber). */
@Embeddable
public class PaymentId implements Serializable {

    @Column(name = "customerNumber")
    private Integer customerNumber;

    @Column(name = "checkNumber", length = 50)
    private String checkNumber;

    public PaymentId() {}

    public PaymentId(Integer customerNumber, String checkNumber) {
        this.customerNumber = customerNumber;
        this.checkNumber = checkNumber;
    }

    public Integer getCustomerNumber() { return customerNumber; }
    public void setCustomerNumber(Integer customerNumber) { this.customerNumber = customerNumber; }
    public String getCheckNumber() { return checkNumber; }
    public void setCheckNumber(String checkNumber) { this.checkNumber = checkNumber; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PaymentId that)) return false;
        return Objects.equals(customerNumber, that.customerNumber) && Objects.equals(checkNumber, that.checkNumber);
    }

    @Override
    public int hashCode() { return Objects.hash(customerNumber, checkNumber); }
}
```

```java
package com.dam2.goya.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @Column(name = "productCode", length = 15)
    private String productCode;

    @Column(name = "productName")
    private String productName;

    @Column(name = "productScale")
    private String productScale;

    @Column(name = "productVendor")
    private String productVendor;

    @Column(name = "productDescription", columnDefinition = "text")
    private String productDescription;

    @Column(name = "quantityInStock")
    private Short quantityInStock;

    @Column(name = "buyPrice", precision = 10, scale = 2)
    private BigDecimal buyPrice;

    @Column(name = "MSRP", precision = 10, scale = 2)
    private BigDecimal msrp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "productLine", nullable = false)
    private ProductLine productLine;

    @OneToMany(mappedBy = "product")
    private List<OrderDetail> orderDetails = new ArrayList<>();

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getProductScale() { return productScale; }
    public void setProductScale(String productScale) { this.productScale = productScale; }
    public String getProductVendor() { return productVendor; }
    public void setProductVendor(String productVendor) { this.productVendor = productVendor; }
    public String getProductDescription() { return productDescription; }
    public void setProductDescription(String productDescription) { this.productDescription = productDescription; }
    public Short getQuantityInStock() { return quantityInStock; }
    public void setQuantityInStock(Short quantityInStock) { this.quantityInStock = quantityInStock; }
    public BigDecimal getBuyPrice() { return buyPrice; }
    public void setBuyPrice(BigDecimal buyPrice) { this.buyPrice = buyPrice; }
    public BigDecimal getMsrp() { return msrp; }
    public void setMsrp(BigDecimal msrp) { this.msrp = msrp; }
    public ProductLine getProductLine() { return productLine; }
    public void setProductLine(ProductLine productLine) { this.productLine = productLine; }
    public List<OrderDetail> getOrderDetails() { return orderDetails; }
    public void setOrderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; }

    @Override
    public String toString() { return "Product[" + productCode + ", " + productName + "]"; }
}
```

```java
package com.dam2.goya.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productlines")
public class ProductLine {

    @Id
    @Column(name = "productLine", length = 50)
    private String productLine;

    @Column(name = "textDescription", length = 4000)
    private String textDescription;

    @Column(name = "htmlDescription", columnDefinition = "mediumtext")
    private String htmlDescription;

    // La columna "image" (mediumblob) no se mapea: no se necesita en esta práctica.

    @OneToMany(mappedBy = "productLine")
    private List<Product> products = new ArrayList<>();

    public String getProductLine() { return productLine; }
    public void setProductLine(String productLine) { this.productLine = productLine; }
    public String getTextDescription() { return textDescription; }
    public void setTextDescription(String textDescription) { this.textDescription = textDescription; }
    public String getHtmlDescription() { return htmlDescription; }
    public void setHtmlDescription(String htmlDescription) { this.htmlDescription = htmlDescription; }
    public List<Product> getProducts() { return products; }
    public void setProducts(List<Product> products) { this.products = products; }

    @Override
    public String toString() { return "ProductLine[" + productLine + "]"; }
}
```

---

## 7. Programa con consultas multitabla (Main.java)

Crea la clase `com.dam2.goya.Main`. Abre un `EntityManagerFactory` con la unidad `clasePU`, crea el `EntityManager` y lanza cinco consultas en **JPQL**, el lenguaje de consulta de JPA: se parece a SQL pero trabaja con **clases y atributos** en lugar de tablas y columnas. Los `JOIN` se hacen navegando por las relaciones (`JOIN o.customer c`), sin escribir las condiciones `ON`.

### Consultas incluidas

| # | Tablas implicadas | Qué devuelve |
|---|---|---|
| 1 | customers, orders, orderdetails, products | Líneas de pedido (producto, cantidad, precio) de un cliente |
| 2 | customers, orders, orderdetails | Top 10 clientes por importe facturado (SUM + GROUP BY) |
| 3 | employees, offices, customers | Empleados con su oficina y nº de clientes (LEFT JOIN + COUNT) |
| 4 | orderdetails, orders, products, productlines | Pedidos, unidades e importe por línea de producto |
| 5 | customer → employee → office, orders, payments | Navegación por objetos con carga perezosa |

Cuando se seleccionan varias columnas en lugar de la entidad completa, el resultado es una lista de `Object[]` (una fila por elemento, una posición por columna), igual que en el ejemplo de clase `SELECT p.nombre, p.precio FROM Producto p`.

### Código completo

```java
package com.dam2.goya;

import com.dam2.goya.model.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Práctica Hibernate desde IntelliJ IDEA sobre la base de datos classicmodels.
 * Ejecuta consultas JPQL que combinan varias tablas.
 */
public class Main {

    // Atributo estático para controlar el logger de hibernate
    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        // Le decimos a hibernate que solo muestre los errores y no mensajes informativos
        LOG_HIBERNATE.setLevel(Level.SEVERE);

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("clasePU");
        EntityManager em = emf.createEntityManager();

        try {
            consulta1PedidosDeUnCliente(em, 103);
            consulta2TopClientesPorFacturacion(em);
            consulta3EmpleadosOficinaYClientes(em);
            consulta4VentasPorLineaDeProducto(em);
            consulta5NavegacionPorObjetos(em, 124);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        em.close();
        emf.close();
    }

    /** Consulta multitabla: customers + orders + orderdetails + products. */
    private static void consulta1PedidosDeUnCliente(EntityManager em, int customerNumber) {
        System.out.println("\n=== 1) Líneas de pedido del cliente " + customerNumber
                + " (customers, orders, orderdetails, products) ===");
        // Ojo: en JPQL se usa el nombre de la ENTIDAD (CustomerOrder) y no el de la tabla (orders)
        String jpql = "SELECT c.customerName, o.orderNumber, o.orderDate, p.productName, "
                + "d.quantityOrdered, d.priceEach "
                + "FROM CustomerOrder o "
                + "JOIN o.customer c "
                + "JOIN o.details d "
                + "JOIN d.product p "
                + "WHERE c.customerNumber = :n "
                + "ORDER BY o.orderNumber, d.orderLineNumber";
        List<Object[]> filas = em.createQuery(jpql, Object[].class)
                .setParameter("n", customerNumber)
                .setMaxResults(15)
                .getResultList();

        System.out.printf("%-20s %-8s %-12s %-40s %5s %9s%n",
                "Cliente", "Pedido", "Fecha", "Producto", "Cant.", "Precio");
        for (Object[] f : filas) {
            System.out.printf("%-20s %-8s %-12s %-40s %5s %9s%n", f[0], f[1], f[2], f[3], f[4], f[5]);
        }
    }

    /** Consulta multitabla con agregación: customers + orders + orderdetails. */
    private static void consulta2TopClientesPorFacturacion(EntityManager em) {
        System.out.println("\n=== 2) Top 10 clientes por importe facturado (customers, orders, orderdetails) ===");
        String jpql = "SELECT c.customerName, c.country, SUM(d.quantityOrdered * d.priceEach) "
                + "FROM CustomerOrder o "
                + "JOIN o.customer c "
                + "JOIN o.details d "
                + "WHERE o.status <> 'Cancelled' "
                + "GROUP BY c.customerNumber, c.customerName, c.country "
                + "ORDER BY SUM(d.quantityOrdered * d.priceEach) DESC";
        List<Object[]> filas = em.createQuery(jpql, Object[].class)
                .setMaxResults(10)
                .getResultList();

        System.out.printf("%-35s %-12s %14s%n", "Cliente", "País", "Facturado");
        for (Object[] f : filas) {
            System.out.printf("%-35s %-12s %14s%n", f[0], f[1], f[2]);
        }
    }

    /** Consulta multitabla: employees + offices + customers (left join). */
    private static void consulta3EmpleadosOficinaYClientes(EntityManager em) {
        System.out.println("\n=== 3) Empleados, oficina y nº de clientes (employees, offices, customers) ===");
        String jpql = "SELECT e.firstName, e.lastName, e.jobTitle, ofc.city, COUNT(c) "
                + "FROM Employee e "
                + "JOIN e.office ofc "
                + "LEFT JOIN e.customers c "
                + "GROUP BY e.employeeNumber, e.firstName, e.lastName, e.jobTitle, ofc.city "
                + "ORDER BY COUNT(c) DESC, e.lastName";
        List<Object[]> filas = em.createQuery(jpql, Object[].class)
                .setMaxResults(10)
                .getResultList();

        System.out.printf("%-12s %-12s %-22s %-14s %8s%n", "Nombre", "Apellido", "Cargo", "Oficina", "Clientes");
        for (Object[] f : filas) {
            System.out.printf("%-12s %-12s %-22s %-14s %8s%n", f[0], f[1], f[2], f[3], f[4]);
        }
    }

    /** Consulta multitabla: orderdetails + orders + products + productlines. */
    private static void consulta4VentasPorLineaDeProducto(EntityManager em) {
        System.out.println("\n=== 4) Ventas por línea de producto (orderdetails, orders, products, productlines) ===");
        String jpql = "SELECT pl.productLine, COUNT(DISTINCT o.orderNumber), SUM(d.quantityOrdered), "
                + "SUM(d.quantityOrdered * d.priceEach) "
                + "FROM OrderDetail d "
                + "JOIN d.order o "
                + "JOIN d.product p "
                + "JOIN p.productLine pl "
                + "GROUP BY pl.productLine "
                + "ORDER BY SUM(d.quantityOrdered * d.priceEach) DESC";
        List<Object[]> filas = em.createQuery(jpql, Object[].class).getResultList();

        System.out.printf("%-18s %9s %10s %15s%n", "Línea", "Pedidos", "Unidades", "Importe");
        for (Object[] f : filas) {
            System.out.printf("%-18s %9s %10s %15s%n", f[0], f[1], f[2], f[3]);
        }
    }

    /** Navegación por objetos: Hibernate lanza las consultas necesarias (carga perezosa). */
    private static void consulta5NavegacionPorObjetos(EntityManager em, int customerNumber) {
        System.out.println("\n=== 5) Navegación por objetos desde el cliente " + customerNumber + " ===");
        Customer c = em.find(Customer.class, customerNumber);
        System.out.println("Cliente: " + c.getCustomerName() + " (" + c.getCountry() + ")");
        System.out.println("Comercial asignado: " + c.getSalesRep()
                + " - oficina " + c.getSalesRep().getOffice().getCity());
        System.out.println("Nº de pedidos: " + c.getOrders().size());
        System.out.println("Nº de pagos:   " + c.getPayments().size());
    }
}
```

---

## 8. Ejecutar el programa

1. Comprueba que el contenedor está en marcha (`docker ps`; si no, `docker start mysql`).
2. Abre `Main.java` y pulsa el triángulo verde junto a `public static void main` > **Run 'Main.main()'**.
3. Alternativa por consola, desde la carpeta del proyecto: `mvn compile exec:java`.
4. En la ventana **Run** aparecerá el SQL que genera Hibernate (por `show_sql`) y las tablas de resultados de cada consulta.

La salida de Hibernate sale en rojo porque usa `System.err`. En el `main` se limita con `LOG_HIBERNATE.setLevel(Level.SEVERE)` para que solo muestre errores.

### Ejemplo del SQL que Hibernate genera para la consulta 1

```sql
select c1_0.customerName, o1_0.orderNumber, o1_0.orderDate, p1_0.productName,
       d1_0.quantityOrdered, d1_0.priceEach
from orders o1_0
join customers c1_0 on c1_0.customerNumber = o1_0.customerNumber
join orderdetails d1_0 on o1_0.orderNumber = d1_0.orderNumber
join products p1_0 on p1_0.productCode = d1_0.productCode
where c1_0.customerNumber = ?
order by o1_0.orderNumber, d1_0.orderLineNumber
limit ?
```

Los alias exactos pueden variar según la versión de Hibernate; lo relevante es que cada `JOIN` de JPQL se traduce en un `join` SQL entre las tablas.

---

## 9. Problemas frecuentes

| Síntoma | Causa y solución |
|---|---|
| Communications link failure / Connection refused | El contenedor no está arrancado (`docker start mysql`) o la URL del `persistence.xml` es incorrecta. |
| Access denied for user 'profe' | Usuario o contraseña incorrectos, o `profe` no tiene permiso desde esa IP: revisa el apartado 2.3. |
| Public Key Retrieval is not allowed | Añade `?allowPublicKeyRetrieval=true&useSSL=false` a la URL (en el XML, `&amp;`). |
| Unknown database 'classicmodels' | No se ha cargado el script SQL (apartado 2.2). |
| No Persistence provider for EntityManager named clasePU | El `persistence.xml` no está en `src/main/resources/META-INF` o el nombre de la unidad no coincide. |
| Table 'classicmodels.Customers' doesn't exist | En Linux MySQL distingue mayúsculas en los nombres de tabla; usa minúsculas en `@Table`. |
| Unknown entity / Unable to find ... Order | En JPQL la entidad es `CustomerOrder`, no `Order`. |
| Unable to find column ... | El nombre de `@Column`/`@JoinColumn` no coincide con la columna real (distingue mayúsculas). |
| ClassNotFoundException: jakarta.persistence... | No se han descargado las dependencias: Reload All Maven Projects. |
| LazyInitializationException | Se accede a una relación perezosa con el `EntityManager` ya cerrado; hazlo antes del `em.close()`. |

---

## 10. Contenido de la entrega

- Este documento con el procedimiento paso a paso (también disponible en PDF).
- El proyecto completo `classicmodels-hibernate.zip`: se abre en IntelliJ con **File > Open** sobre la carpeta (o sobre el `pom.xml`).
- La base de datos `classicmodels.sql` (incluida también dentro del proyecto, en `sql/`), ya que MySQL es la base de datos de clase y se adjunta por si acaso.
