package com.example.catalog.model;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/** The uploaded picture of a product, kept apart so that listing products never loads image bytes. */
@Entity
@Table(name = "catalog_product_images")
public class ProductImage {

    /** Same value as the owning product's id. */
    @Id
    private Long productId;

    @Column(nullable = false, length = 100)
    private String contentType;

    @Column(nullable = false, length = 255)
    private String fileName;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false)
    private byte[] data;

    public ProductImage() {
    }

    public ProductImage(Long productId, String contentType, String fileName, byte[] data) {
        this.productId = productId;
        this.contentType = contentType;
        this.fileName = fileName;
        this.data = data;
    }

    public Long getProductId() {
        return productId;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
