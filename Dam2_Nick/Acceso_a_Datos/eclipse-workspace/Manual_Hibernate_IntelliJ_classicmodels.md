**Manual: uso de Hibernate desde IntelliJ IDEA**  
**Generación de entidades a partir de una base de datos existente (classicmodels) y ejecución de consultas multitabla**  
Práctica Hibernate/EclipseLink · Opción: Hibernate desde IntelliJ IDEA  
   
 Hibernate ORM 6.6 · MySQL 8 · Java 17+ · Maven  
**1. Objetivo y requisitos**  
Este manual explica paso a paso cómo crear en IntelliJ IDEA un proyecto Maven que usa Hibernate para trabajar con la base de datos **classicmodels** (MySQL), que ya existe. El proyecto incluye las entidades que representan las 8 tablas y un programa que ejecuta consultas que combinan varias tablas.  
**Requisitos previos**  
- IntelliJ IDEA (Community o Ultimate). Los pasos 2B y 6 cambian ligeramente entre ambas; se explica en cada caso.  
- JDK 17 o superior (el proyecto compila con 17; funciona con 21).  
- MySQL 8 (o MariaDB compatible) en marcha en `localhost:3306`.  
- El fichero `classicmodels.sql` (incluido en la carpeta `sql/` del proyecto).  
- Conexión a Internet la primera vez, para que Maven descargue las dependencias.  
**Tablas de la base de datos**  
  
|  |  |  |  
| - | - | - |  
| **Tabla** |  **Clave primaria** |  **Relaciones (FK)** |  
| offices |  officeCode |  - |  
| employees |  employeeNumber |  officeCode → offices; reportsTo → employees |  
| customers |  customerNumber |  salesRepEmployeeNumber → employees |  
| payments |  (customerNumber, checkNumber) |  customerNumber → customers |  
| orders |  orderNumber |  customerNumber → customers |  
| orderdetails |  (orderNumber, productCode) |  orderNumber → orders; productCode → products |  
| products |  productCode |  productLine → productlines |  
| productlines |  productLine |  - |  
  
   
  
---  
**2. Cargar la base de datos en MySQL**  
El script `classicmodels.sql` crea la base de datos `classicmodels`, las tablas, las claves foráneas y todos los datos.  
**Opción A: desde la línea de comandos**  
```  
mysql -u root -p < classicmodels.sql  
   
```  
**Opción B: desde IntelliJ (ventana Database)**  
1. Abre **View > Tool Windows > Database** (en Community no existe esta ventana: usa la opción A o MySQL Workbench).  
2. Pulsa **+ > Data Source > MySQL**, indica host `localhost`, puerto 3306, usuario y contraseña, y pulsa **Download missing driver files** si lo pide.  
3. Pulsa **Test Connection** y después **OK**.  
4. Clic derecho sobre la conexión > **SQL Scripts > Run SQL Script...** y elige `classicmodels.sql`.  
**Comprobación**  
```  
mysql -u root -p -e "USE classicmodels; SHOW TABLES; SELECT COUNT(*) FROM customers;"  
   
```  
Debe listar 8 tablas (customers, employees, offices, orderdetails, orders, payments, productlines, products) y devolver 122 clientes.  
  
---  
**3. Crear el proyecto Maven en IntelliJ IDEA**  
1. **File > New > Project...**  
2. Elige **Java** como generador, **Maven** como sistema de compilación y un JDK 17 o superior.  
3. Nombre: `classicmodels-hibernate`. En **Advanced Settings**: GroupId `com.classicmodels`, ArtifactId `classicmodels-hibernate`.  
4. Pulsa **Create**. IntelliJ genera `pom.xml` y la estructura `src/main/java` y `src/main/resources`.  
**Estructura final del proyecto**  
```  
classicmodels-hibernate/  
  |-- pom.xml  
  |-- sql/classicmodels.sql  
  `-- src/main/  
      |-- java/com/classicmodels/  
      |   |-- Main.java  
      |   `-- model/  
      |       |-- Office.java        |-- Product.java  
      |       |-- Employee.java      |-- ProductLine.java  
      |       |-- Customer.java      |-- OrderDetail.java  + OrderDetailId.java  
      |       |-- Order.java         `-- Payment.java      + PaymentId.java  
      `-- resources/hibernate.cfg.xml  
   
```  
  
---  
**4. Añadir las dependencias (pom.xml)**  
Se necesitan tres dependencias: **hibernate-core** (el ORM y la API de JPA/Jakarta), **mysql-connector-j** (el driver JDBC de MySQL) y **slf4j-simple** (para que Hibernate pueda escribir sus mensajes de log). Sustituye el contenido de `pom.xml` por:  
```  
<?xml version="1.0" encoding="UTF-8"?>  
 <project xmlns="http://maven.apache.org/POM/4.0.0"  
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"  
          xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">  
     <modelVersion>4.0.0</modelVersion>  
   
     <groupId>com.classicmodels</groupId>  
     <artifactId>classicmodels-hibernate</artifactId>  
     <version>1.0</version>  
     <packaging>jar</packaging>  
   
     <properties>  
         <maven.compiler.source>17</maven.compiler.source>  
         <maven.compiler.target>17</maven.compiler.target>  
         <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>  
         <hibernate.version>6.6.4.Final</hibernate.version>  
     </properties>  
   
     <dependencies>  
         <dependency>  
             <groupId>org.hibernate.orm</groupId>  
             <artifactId>hibernate-core</artifactId>  
             <version>${hibernate.version}</version>  
         </dependency>  
         <dependency>  
             <groupId>com.mysql</groupId>  
             <artifactId>mysql-connector-j</artifactId>  
             <version>8.4.0</version>  
         </dependency>  
         <!-- Logging sencillo para que Hibernate no se queje -->  
         <dependency>  
             <groupId>org.slf4j</groupId>  
             <artifactId>slf4j-simple</artifactId>  
             <version>2.0.16</version>  
         </dependency>  
     </dependencies>  
   
     <build>  
         <plugins>  
             <plugin>  
                 <groupId>org.codehaus.mojo</groupId>  
                 <artifactId>exec-maven-plugin</artifactId>  
                 <version>3.5.0</version>  
                 <configuration>  
                     <mainClass>com.classicmodels.Main</mainClass>  
                 </configuration>  
             </plugin>  
         </plugins>  
     </build>  
 </project>  
   
```  
Después pulsa el botón **Load Maven Changes** (icono con una "m" que aparece sobre el pom) o **Maven > Reload All Maven Projects**. IntelliJ descargará las librerías; puedes ver el progreso abajo a la derecha.  
  
---  
**5. Configurar Hibernate (hibernate.cfg.xml)**  
Crea el fichero `src/main/resources/hibernate.cfg.xml` (clic derecho sobre *resources* > New > File). Contiene la conexión, las opciones de Hibernate y la lista de entidades.  
```  
<?xml version="1.0" encoding="UTF-8"?>  
 <!DOCTYPE hibernate-configuration PUBLIC  
         "-//Hibernate/Hibernate Configuration DTD 3.0//EN"  
         "http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">  
 <hibernate-configuration>  
     <session-factory>  
         <!-- Conexión a MySQL: ajusta usuario y contraseña a tu instalación -->  
         <property name="hibernate.connection.driver_class">com.mysql.cj.jdbc.Driver</property>  
         <property name="hibernate.connection.url">jdbc:mysql://localhost:3306/classicmodels?useSSL=false&amp;allowPublicKeyRetrieval=true&amp;serverTimezone=UTC</property>  
         <property name="hibernate.connection.username">root</property>  
         <property name="hibernate.connection.password">root</property>  
   
         <!-- La base de datos ya existe: no se toca su esquema -->  
         <property name="hibernate.hbm2ddl.auto">none</property>  
   
         <!-- Para ver el SQL que genera Hibernate -->  
         <property name="hibernate.show_sql">true</property>  
         <property name="hibernate.format_sql">true</property>  
   
         <!-- Entidades -->  
         <mapping class="com.classicmodels.model.Office"/>  
         <mapping class="com.classicmodels.model.Employee"/>  
         <mapping class="com.classicmodels.model.Customer"/>  
         <mapping class="com.classicmodels.model.Payment"/>  
         <mapping class="com.classicmodels.model.Order"/>  
         <mapping class="com.classicmodels.model.OrderDetail"/>  
         <mapping class="com.classicmodels.model.Product"/>  
         <mapping class="com.classicmodels.model.ProductLine"/>  
     </session-factory>  
 </hibernate-configuration>  
   
```  
Puntos importantes:  
- **Usuario y contraseña**: cámbialos por los de tu MySQL.  
- `hbm2ddl.auto = none`: la base de datos ya existe, así que Hibernate no debe crear ni modificar tablas. (Con `validate` comprobaría además que las entidades coinciden con el esquema, útil para detectar errores de mapeo.)  
- `show_sql` y `format_sql` muestran en consola el SQL real que genera Hibernate, muy útil para entender las consultas.  
- En el XML, el carácter `&` de la URL se escribe `&amp;`.  
- No hace falta indicar el dialecto: Hibernate 6 lo detecta a partir de la conexión.  
  
---  
**6. Generar las entidades a partir de la base de datos existente**  
Hay que tener una clase Java anotada (entidad) por cada tabla. Con una base de datos ya existente se pueden generar a partir del esquema.  
**Opción A: IntelliJ IDEA Ultimate (generación automática)**  
1. Conecta IntelliJ a la base de datos como en el paso 2B (ventana **Database**).  
2. Abre **View > Tool Windows > Persistence**. Clic derecho sobre el módulo > **Add Framework Support...** > marca **JavaEE Persistence** con proveedor **Hibernate** (esto crea un `persistence.xml` que puedes borrar después, ya que usamos `hibernate.cfg.xml`).  
3. En la ventana Persistence, clic derecho sobre el módulo > **Generate Persistence Mapping > By Database Schema**.  
4. Selecciona la fuente de datos *classicmodels*, el paquete `com.classicmodels.model`, marca las 8 tablas y deja marcadas las opciones de generar relaciones y claves compuestas.  
5. Pulsa **OK**: IntelliJ crea las clases. Revisa que el resultado coincida con lo explicado abajo (sobre todo las relaciones y la clave compuesta) y, si hace falta, ajusta.  
**Opción B: IntelliJ IDEA Community (escritura de las entidades)**  
La edición Community no incluye el generador de mapeos, así que las entidades se escriben a mano a partir del esquema de las tablas. En este proyecto ya están escritas en `src/main/java/com/classicmodels/model`: basta con crear el paquete y las clases (New > Java Class) con el contenido que se muestra a continuación. El resultado es equivalente al generado automáticamente.  
**Reglas de mapeo aplicadas**  
- Cada tabla es una clase con `@Entity` y `@Table(name=...)`; cada columna es un atributo (si el nombre coincide, no hace falta `@Column`).  
- Cada clave foránea se convierte en `@ManyToOne` + `@JoinColumn` en el lado "muchos" y, opcionalmente, en `@OneToMany(mappedBy=...)` en el lado "uno" para poder navegar en los dos sentidos.  
- **Claves compuestas** (orderdetails y payments): una clase `@Embeddable` con los campos de la clave (con `equals` y `hashCode`) usada como `@EmbeddedId`, y las relaciones enlazadas con `@MapsId`.  
- La relación **employees.reportsTo** es una auto-relación: `manager` (ManyToOne) y `subordinates` (OneToMany).  
- La tabla **orders** se mapea con la clase `Order` pero con `@Entity(name = "CustomerOrder")`, porque *order* es palabra reservada de HQL y podría dar conflictos en las consultas.  
- Se usa `LAZY` en las relaciones para no cargar datos innecesarios.  
- En **productlines** no se mapea la columna binaria `image` (no se utiliza).  
**Ejemplo: entidad Customer**  
```  
package com.classicmodels.model;  
   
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
**Ejemplo: entidad con clave compuesta (OrderDetail)**  
```  
package com.classicmodels.model;  
   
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
```  
package com.classicmodels.model;  
   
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
**Resto de entidades**  
```  
package com.classicmodels.model;  
   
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
```  
package com.classicmodels.model;  
   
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
```  
package com.classicmodels.model;  
   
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
```  
package com.classicmodels.model;  
   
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
```  
package com.classicmodels.model;  
   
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
```  
package com.classicmodels.model;  
   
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
```  
package com.classicmodels.model;  
   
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
**7. Programa con consultas multitabla (Main.java)**  
Crea la clase `com.classicmodels.Main`. Abre una `SessionFactory` leyendo `hibernate.cfg.xml` y lanza cinco consultas en HQL (el lenguaje de consultas de Hibernate, que trabaja con entidades y atributos en lugar de tablas y columnas).  
**Consultas incluidas**  
  
|  |  |  |  
| - | - | - |  
| **#** |  **Tablas implicadas** |  **Qué devuelve** |  
| 1 |  customers, orders, orderdetails, products |  Líneas de pedido (producto, cantidad, precio) de un cliente |  
| 2 |  customers, orders, orderdetails |  Top 10 clientes por importe facturado (SUM + GROUP BY) |  
| 3 |  employees, offices, customers |  Empleados con su oficina y nº de clientes (LEFT JOIN + COUNT) |  
| 4 |  orderdetails, orders, products, productlines |  Pedidos, unidades e importe por línea de producto |  
| 5 |  customer → employee → office, orders, payments |  Navegación por objetos con carga perezosa |  
  
   
**Código completo**  
```  
package com.classicmodels;  
   
 import com.classicmodels.model.Customer;  
 import org.hibernate.Session;  
 import org.hibernate.SessionFactory;  
 import org.hibernate.cfg.Configuration;  
   
 import java.util.List;  
   
 /**  
  * Práctica Hibernate desde IntelliJ IDEA sobre la base de datos classicmodels.  
  * Ejecuta consultas HQL que combinan varias tablas.  
  */  
 public class Main {  
   
     public static void main(String[] args) {  
         // Lee src/main/resources/hibernate.cfg.xml  
         try (SessionFactory sf = new Configuration().configure().buildSessionFactory();  
              Session session = sf.openSession()) {  
   
             consulta1PedidosDeUnCliente(session, 103);  
             consulta2TopClientesPorFacturacion(session);  
             consulta3EmpleadosOficinaYClientes(session);  
             consulta4VentasPorLineaDeProducto(session);  
             consulta5NavegacionPorObjetos(session, 124);  
         }  
     }  
   
     /** Consulta multitabla: customers + orders + orderdetails + products. */  
     private static void consulta1PedidosDeUnCliente(Session session, int customerNumber) {  
         System.out.println("\n=== 1) Líneas de pedido del cliente " + customerNumber  
                 + " (customers, orders, orderdetails, products) ===");  
         List<Object[]> rows = session.createQuery("""  
                 select c.customerName, o.orderNumber, o.orderDate, p.productName,  
                        d.quantityOrdered, d.priceEach  
                 from CustomerOrder o  
                      join o.customer c  
                      join o.details d  
                      join d.product p  
                 where c.customerNumber = :n  
                 order by o.orderNumber, d.orderLineNumber  
                 """, Object[].class)  
                 .setParameter("n", customerNumber)  
                 .setMaxResults(15)  
                 .getResultList();  
   
         System.out.printf("%-20s %-8s %-12s %-40s %5s %9s%n",  
                 "Cliente", "Pedido", "Fecha", "Producto", "Cant.", "Precio");  
         for (Object[] r : rows) {  
             System.out.printf("%-20s %-8s %-12s %-40s %5s %9s%n", r[0], r[1], r[2], r[3], r[4], r[5]);  
         }  
     }  
   
     /** Consulta multitabla con agregación: customers + orders + orderdetails. */  
     private static void consulta2TopClientesPorFacturacion(Session session) {  
         System.out.println("\n=== 2) Top 10 clientes por importe facturado (customers, orders, orderdetails) ===");  
         List<Object[]> rows = session.createQuery("""  
                 select c.customerName, c.country, sum(d.quantityOrdered * d.priceEach)  
                 from CustomerOrder o  
                      join o.customer c  
                      join o.details d  
                 where o.status <> 'Cancelled'  
                 group by c.customerNumber, c.customerName, c.country  
                 order by sum(d.quantityOrdered * d.priceEach) desc  
                 """, Object[].class)  
                 .setMaxResults(10)  
                 .getResultList();  
   
         System.out.printf("%-35s %-12s %14s%n", "Cliente", "País", "Facturado");  
         for (Object[] r : rows) {  
             System.out.printf("%-35s %-12s %14s%n", r[0], r[1], r[2]);  
         }  
     }  
   
     /** Consulta multitabla: employees + offices + customers (left join). */  
     private static void consulta3EmpleadosOficinaYClientes(Session session) {  
         System.out.println("\n=== 3) Empleados, oficina y nº de clientes (employees, offices, customers) ===");  
         List<Object[]> rows = session.createQuery("""  
                 select e.firstName, e.lastName, e.jobTitle, ofc.city, count(c)  
                 from Employee e  
                      join e.office ofc  
                      left join e.customers c  
                 group by e.employeeNumber, e.firstName, e.lastName, e.jobTitle, ofc.city  
                 order by count(c) desc, e.lastName  
                 """, Object[].class)  
                 .setMaxResults(10)  
                 .getResultList();  
   
         System.out.printf("%-12s %-12s %-22s %-14s %8s%n", "Nombre", "Apellido", "Cargo", "Oficina", "Clientes");  
         for (Object[] r : rows) {  
             System.out.printf("%-12s %-12s %-22s %-14s %8s%n", r[0], r[1], r[2], r[3], r[4]);  
         }  
     }  
   
     /** Consulta multitabla: orderdetails + orders + products + productlines. */  
     private static void consulta4VentasPorLineaDeProducto(Session session) {  
         System.out.println("\n=== 4) Ventas por línea de producto (orderdetails, orders, products, productlines) ===");  
         List<Object[]> rows = session.createQuery("""  
                 select pl.productLine, count(distinct o.orderNumber), sum(d.quantityOrdered),  
                        sum(d.quantityOrdered * d.priceEach)  
                 from OrderDetail d  
                      join d.order o  
                      join d.product p  
                      join p.productLine pl  
                 group by pl.productLine  
                 order by sum(d.quantityOrdered * d.priceEach) desc  
                 """, Object[].class)  
                 .getResultList();  
   
         System.out.printf("%-18s %9s %10s %15s%n", "Línea", "Pedidos", "Unidades", "Importe");  
         for (Object[] r : rows) {  
             System.out.printf("%-18s %9s %10s %15s%n", r[0], r[1], r[2], r[3]);  
         }  
     }  
   
     /** Navegación por objetos: Hibernate lanza las consultas necesarias (carga perezosa). */  
     private static void consulta5NavegacionPorObjetos(Session session, int customerNumber) {  
         System.out.println("\n=== 5) Navegación por objetos desde el cliente " + customerNumber + " ===");  
         Customer c = session.find(Customer.class, customerNumber);  
         System.out.println("Cliente: " + c.getCustomerName() + " (" + c.getCountry() + ")");  
         System.out.println("Comercial asignado: " + c.getSalesRep()  
                 + " - oficina " + c.getSalesRep().getOffice().getCity());  
         System.out.println("Nº de pedidos: " + c.getOrders().size());  
         System.out.println("Nº de pagos:   " + c.getPayments().size());  
     }  
 }  
   
```  
  
---  
**8. Ejecutar el programa**  
1. Abre `Main.java` y pulsa el triángulo verde junto a `public static void main` > **Run 'Main.main()'**.  
2. Alternativa por consola, desde la carpeta del proyecto: `mvn compile exec:java`.  
3. En la ventana **Run** aparecerá primero el SQL que genera Hibernate (por `show_sql`) y después las tablas de resultados de cada consulta.  
**Ejemplo del SQL que Hibernate genera para la consulta 1**  
```  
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
Los alias exactos pueden variar según la versión de Hibernate; lo relevante es que cada `join` de HQL se traduce en un `join` SQL entre las tablas.  
  
---  
**9. Problemas frecuentes**  
  
|  |  |  
| - | - |  
| **Síntoma** |  **Causa y solución** |  
| Communications link failure / Connection refused |  MySQL no está arrancado o el puerto/URL de `hibernate.cfg.xml` es incorrecto. |  
| Access denied for user |  Usuario o contraseña incorrectos en `hibernate.cfg.xml`. |  
| Public Key Retrieval is not allowed |  Añade `allowPublicKeyRetrieval=true` a la URL (ya incluido). |  
| Unknown database 'classicmodels' |  No se ha cargado el script SQL (paso 2). |  
| Table 'classicmodels.Customers' doesn't exist |  En Linux MySQL distingue mayúsculas en los nombres de tabla; usa minúsculas en `@Table`. |  
| UnknownEntityException / Unable to find ... Order |  En HQL la entidad es `CustomerOrder`, no `Order`. |  
| MappingException: Unable to find column ... |  El nombre de `@Column`/`@JoinColumn` no coincide con la columna real (distingue mayúsculas). |  
| ClassNotFoundException: jakarta.persistence... |  No se han descargado las dependencias: Reload All Maven Projects. |  
| LazyInitializationException |  Se accede a una relación perezosa con la sesión ya cerrada; hazlo dentro del `try` de la Session. |  
  
   
  
---  
**10. Contenido de la entrega**  
- Este documento con el procedimiento paso a paso (también disponible en PDF).  
- El proyecto completo `classicmodels-hibernate.zip`: se abre en IntelliJ con **File > Open** sobre la carpeta (o sobre el `pom.xml`).  
- La base de datos `classicmodels.sql` (incluida también dentro del proyecto, en `sql/`), ya que MySQL es la base de datos de clase y se adjunta por si acaso.  
