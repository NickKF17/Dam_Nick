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
