package com.classicmodels;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        // Lee src/main/resources/hibernate.cfg.xml
        try (SessionFactory sf = new Configuration().configure().buildSessionFactory();
             Session session = sf.openSession()) {

            consulta1PedidosDeUnCliente(session, 103);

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


}
