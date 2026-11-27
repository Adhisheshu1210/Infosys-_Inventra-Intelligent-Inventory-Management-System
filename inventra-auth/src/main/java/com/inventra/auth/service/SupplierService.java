package com.inventra.auth.service;

import com.inventra.auth.entity.Supplier;
import com.inventra.auth.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class SupplierService {
    @Autowired
    private SupplierRepository supplierRepository;

    public Supplier addSupplier(Supplier supplier) {
        return supplierRepository.save(supplier);
    }

    public Supplier updateSupplier(Long id, Supplier supplier) {
        Optional<Supplier> existing = supplierRepository.findById(id);
        if (existing.isPresent()) {
            Supplier supp = existing.get();
            supp.setName(supplier.getName());
            supp.setEmail(supplier.getEmail());
            supp.setPhone(supplier.getPhone());
            supp.setAddress(supplier.getAddress());
            supp.setCity(supplier.getCity());
            supp.setCountry(supplier.getCountry());
            supp.setStatus(supplier.getStatus());
            return supplierRepository.save(supp);
        }
        return null;
    }

    public void deleteSupplier(Long id) {
        supplierRepository.deleteById(id);
    }

    public Supplier getSupplier(Long id) {
        return supplierRepository.findById(id).orElse(null);
    }

    public Page<Supplier> getAllSuppliers(Pageable pageable) {
        return supplierRepository.findAll(pageable);
    }

    public Page<Supplier> searchSuppliers(String name, Pageable pageable) {
        return supplierRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public Page<Supplier> getSuppliersByCity(String city, Pageable pageable) {
        return supplierRepository.findByCity(city, pageable);
    }

    public Page<Supplier> getActiveSuppliers(Pageable pageable) {
        return supplierRepository.findByStatus("ACTIVE", pageable);
    }

    public long getTotalSupplierCount() {
        return supplierRepository.count();
    }

    public long getActiveSupplierCount() {
        return supplierRepository.findByStatus("ACTIVE", Pageable.unpaged()).getTotalElements();
    }
}
