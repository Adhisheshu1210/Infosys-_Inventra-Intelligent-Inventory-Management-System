package com.inventra.auth.controller;

import com.inventra.auth.entity.Supplier;
import com.inventra.auth.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin(origins = "*")
public class SupplierRestController {
    @Autowired
    private SupplierService supplierService;

    @PostMapping
    public ResponseEntity<?> addSupplier(@RequestBody Supplier supplier) {
        try {
            Supplier savedSupplier = supplierService.addSupplier(supplier);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier added successfully");
            response.put("supplier", savedSupplier);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSupplier(@PathVariable Long id, @RequestBody Supplier supplier) {
        try {
            Supplier updatedSupplier = supplierService.updateSupplier(id, supplier);
            if (updatedSupplier != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Supplier updated successfully");
                response.put("supplier", updatedSupplier);
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Supplier not found");
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSupplier(@PathVariable Long id) {
        try {
            supplierService.deleteSupplier(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier deleted successfully");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSupplier(@PathVariable Long id) {
        Supplier supplier = supplierService.getSupplier(id);
        if (supplier != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("supplier", supplier);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", "Supplier not found");
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public ResponseEntity<?> getAllSuppliers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Supplier> suppliers = supplierService.getAllSuppliers(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("suppliers", suppliers.getContent());
            response.put("currentPage", page);
            response.put("totalItems", suppliers.getTotalElements());
            response.put("totalPages", suppliers.getTotalPages());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/search/{name}")
    public ResponseEntity<?> searchSuppliers(@PathVariable String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Supplier> suppliers = supplierService.searchSuppliers(name, pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("suppliers", suppliers.getContent());
            response.put("totalItems", suppliers.getTotalElements());
            response.put("totalPages", suppliers.getTotalPages());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<?> getByCity(@PathVariable String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Supplier> suppliers = supplierService.getSuppliersByCity(city, pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("suppliers", suppliers.getContent());
            response.put("totalItems", suppliers.getTotalElements());
            response.put("totalPages", suppliers.getTotalPages());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalSuppliers", supplierService.getTotalSupplierCount());
            stats.put("activeSuppliers", supplierService.getActiveSupplierCount());
            return new ResponseEntity<>(stats, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/init-sample")
    public ResponseEntity<?> initializeSampleSuppliers() {
        try {
            if (supplierService.getTotalSupplierCount() > 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Sample suppliers already exist");
                return new ResponseEntity<>(response, HttpStatus.OK);
            }

            Supplier s1 = new Supplier();
            s1.setName("Tech Solutions Inc");
            s1.setEmail("john@techsolutions.com");
            s1.setPhone("+1-234-567-8901");
            s1.setAddress("123 Tech Avenue, Silicon Valley");
            s1.setCity("San Francisco");
            s1.setCountry("USA");
            s1.setStatus("ACTIVE");
            supplierService.addSupplier(s1);

            Supplier s2 = new Supplier();
            s2.setName("Global Supplies Ltd");
            s2.setEmail("emma@globalsupplies.com");
            s2.setPhone("+44-207-946-0958");
            s2.setAddress("45 Oxford Street");
            s2.setCity("London");
            s2.setCountry("UK");
            s2.setStatus("ACTIVE");
            supplierService.addSupplier(s2);

            Supplier s3 = new Supplier();
            s3.setName("Premium Goods Co");
            s3.setEmail("michael@premiumgoods.com");
            s3.setPhone("+86-10-1234-5678");
            s3.setAddress("789 Business Park");
            s3.setCity("Beijing");
            s3.setCountry("China");
            s3.setStatus("ACTIVE");
            supplierService.addSupplier(s3);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Sample suppliers initialized successfully");
            response.put("suppliersAdded", 3);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }
}
