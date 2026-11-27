package com.inventra.auth.service;

import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.Supplier;
import com.inventra.auth.entity.User;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.SupplierRepository;
import com.inventra.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class DataInitializerService implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Random random = new Random();

    @Override
    public void run(String... args) throws Exception {
        // Initialize default users if not exist
        initializeUsers();
        
        // Initialize suppliers if not exist
        List<Supplier> suppliers = initializeSuppliers();
        
        // Initialize products if not exist
        initializeProducts(suppliers);
    }

    private void initializeUsers() {
        // Create admin user if not exists
        if (userRepository.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@inventra.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole("ADMIN");
            admin.setVerified(true);
            userRepository.save(admin);
            System.out.println("✓ Admin user created - Username: admin, Password: Admin@123");
        }

        // Create manager user if not exists
        if (userRepository.findByUsername("manager") == null) {
            User manager = new User();
            manager.setUsername("manager");
            manager.setEmail("manager@inventra.com");
            manager.setPassword(passwordEncoder.encode("Manager@123"));
            manager.setRole("MANAGER");
            manager.setVerified(true);
            userRepository.save(manager);
            System.out.println("✓ Manager user created - Username: manager, Password: Manager@123");
        }

        // Create staff user if not exists
        if (userRepository.findByUsername("staff") == null) {
            User staff = new User();
            staff.setUsername("staff");
            staff.setEmail("staff@inventra.com");
            staff.setPassword(passwordEncoder.encode("Staff@123"));
            staff.setRole("STAFF");
            staff.setVerified(true);
            userRepository.save(staff);
            System.out.println("✓ Staff user created - Username: staff, Password: Staff@123");
        }
    }

    private List<Supplier> initializeSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();
        
        if (supplierRepository.count() == 0) {
            String[][] supplierData = {
                {"TechSupply Co.", "techsupply@example.com", "+1-555-0101", "123 Tech Street, Silicon Valley", "San Francisco", "USA"},
                {"Global Electronics", "contact@globalelec.com", "+1-555-0102", "456 Electronic Ave", "New York", "USA"},
                {"FoodMart Wholesale", "info@foodmart.com", "+1-555-0103", "789 Market Road", "Chicago", "USA"},
                {"Fashion Forward", "sales@fashionforward.com", "+1-555-0104", "321 Style Boulevard", "Los Angeles", "USA"},
                {"Home Essentials Ltd", "orders@homeessentials.com", "+1-555-0105", "654 Living Way", "Boston", "USA"}
            };

            for (String[] data : supplierData) {
                Supplier supplier = new Supplier();
                supplier.setName(data[0]);
                supplier.setEmail(data[1]);
                supplier.setPhone(data[2]);
                supplier.setAddress(data[3]);
                supplier.setCity(data[4]);
                supplier.setCountry(data[5]);
                supplier.setStatus("ACTIVE");
                suppliers.add(supplierRepository.save(supplier));
            }
            System.out.println("✓ Created " + suppliers.size() + " suppliers");
        } else {
            suppliers = supplierRepository.findAll();
        }
        
        return suppliers;
    }

    private void initializeProducts(List<Supplier> suppliers) {
        // Generate 100+ products with different categories
        List<String[]> productList = generateComprehensiveProductList();

        int createdCount = 0;
        int updatedCount = 0;

        // Ensure all seeded products exist and satisfy stock/threshold requirements
        for (int i = 0; i < productList.size(); i++) {
            String[] data = productList.get(i);
            String sku = "SKU-" + String.format("%05d", i + 1);

            Product product = productRepository.findBySku(sku);
            boolean isNew = false;
            if (product == null) {
                product = new Product();
                product.setSku(sku);
                isNew = true;
            }

            product.setName(data[0]);
            product.setCategory(data[1]);
            product.setDescription(data[2]);
            product.setUnitPrice(new BigDecimal(data[3]));

            int configuredStock = Integer.parseInt(data[4]);
            int existingStock = product.getStockQuantity() == null ? 0 : product.getStockQuantity();
            // Enforce minimum 200 stock for every product
            product.setStockQuantity(Math.max(Math.max(configuredStock, 200), existingStock));

            // Always keep low-stock threshold at 10
            product.setMinStockLevel(10);
            product.setStatus("ACTIVE");

            // Assign supplier (rotate through available suppliers)
            if (!suppliers.isEmpty()) {
                product.setSupplier(suppliers.get(i % suppliers.size()));
            }

            // Set expiry date for perishable categories if missing
            if ((data[1].equals("Food & Beverage") || data[1].equals("Beauty & Personal Care"))
                    && product.getExpiryDate() == null) {
                product.setExpiryDate(LocalDate.now().plusMonths(6 + random.nextInt(18)));
            }

            productRepository.save(product);
            if (isNew) {
                createdCount++;
            } else {
                updatedCount++;
            }
        }

        // Enforce minimum stock and threshold for all existing products (including user-added products)
        List<Product> allProducts = productRepository.findAll();
        int normalizedCount = 0;
        for (Product p : allProducts) {
            boolean changed = false;

            if (p.getStockQuantity() == null || p.getStockQuantity() < 200) {
                p.setStockQuantity(200);
                changed = true;
            }

            if (p.getMinStockLevel() == null || p.getMinStockLevel() != 10) {
                p.setMinStockLevel(10);
                changed = true;
            }

            if (changed) {
                productRepository.save(p);
                normalizedCount++;
            }
        }

        System.out.println("✓ Product inventory ready: created=" + createdCount
                + ", updated=" + updatedCount
                + ", normalized=" + normalizedCount
                + ", total=" + productRepository.count()
                + " (all with stock >= 200, low-stock threshold = 10)");
    }

    /**
     * Generate a comprehensive list of 100+ products across different categories
     */
    private List<String[]> generateComprehensiveProductList() {
        return new ArrayList<>(java.util.Arrays.asList(
            // Electronics - 25 items
            new String[]{"Laptop Dell Inspiron 15", "Electronics", "High-performance laptop with 16GB RAM and 512GB SSD", "899.99", "250", "10"},
            new String[]{"iPhone 14 Pro", "Electronics", "Latest Apple smartphone with A16 Bionic chip", "1099.99", "250", "10"},
            new String[]{"Samsung Galaxy S24", "Electronics", "Premium Android smartphone with 256GB storage", "999.99", "250", "10"},
            new String[]{"Samsung 4K Smart TV 55\"", "Electronics", "Ultra HD Smart TV with HDR and QLED display", "649.99", "250", "10"},
            new String[]{"Sony Wireless Headphones", "Electronics", "Noise-canceling over-ear headphones with 30hr battery", "299.99", "250", "10"},
            new String[]{"Apple AirPods Pro", "Electronics", "Premium earbuds with active noise cancellation", "249.99", "250", "10"},
            new String[]{"Canon EOS R6 Camera", "Electronics", "Full-frame mirrorless camera with 4K video", "2499.99", "250", "10"},
            new String[]{"iPad Pro 12.9 inch", "Electronics", "High-end tablet with M1 chip and Liquid Retina display", "1099.99", "250", "10"},
            new String[]{"MacBook Pro 16\"", "Electronics", "Professional laptop with Apple M3 Max processor", "3499.99", "250", "10"},
            new String[]{"Nintendo Switch OLED", "Electronics", "Gaming console with 7-inch OLED screen", "349.99", "250", "10"},
            new String[]{"PlayStation 5", "Electronics", "Latest gaming console with 4K gaming support", "499.99", "250", "10"},
            new String[]{"Xbox Series X", "Electronics", "Microsoft gaming console with 12 TFLOPS power", "499.99", "250", "10"},
            new String[]{"GoPro Hero 11", "Electronics", "Action camera for extreme sports recording", "449.99", "250", "10"},
            new String[]{"Wireless Mouse Logitech", "Electronics", "Ergonomic wireless mouse with USB receiver", "49.99", "250", "10"},
            new String[]{"Mechanical Keyboard RGB", "Electronics", "Gaming keyboard with RGB backlighting and switches", "149.99", "250", "10"},
            new String[]{"4K Webcam Logitech", "Electronics", "Professional webcam with 4K resolution", "199.99", "250", "10"},
            new String[]{"27\" Monitor 4K", "Electronics", "Ultra-wide monitor with USB-C connectivity", "549.99", "250", "10"},
            new String[]{"External SSD 2TB", "Electronics", "Fast external solid state drive with 1GB/s speed", "249.99", "250", "10"},
            new String[]{"External HDD 4TB", "Electronics", "Large capacity external hard drive for backup", "99.99", "250", "10"},
            new String[]{"USB-C Hub 7-in-1", "Electronics", "Multi-port hub with 4K video support", "79.99", "250", "10"},
            new String[]{"Portable Power Bank 20000mAh", "Electronics", "Fast charging power bank with dual USB-C ports", "59.99", "250", "10"},
            new String[]{"Smart Home Speaker", "Electronics", "Voice-controlled smart speaker with Alexa", "99.99", "250", "10"},
            new String[]{"Smart Light Bulbs Philips Hue", "Electronics", "16 million color LED smart bulbs pack of 3", "199.99", "250", "10"},
            new String[]{"Security Camera WiFi", "Electronics", "1080p WiFi security camera with night vision", "129.99", "250", "10"},
            new String[]{"Smart Thermostat", "Electronics", "WiFi-enabled programmable smart thermostat", "249.99", "250", "10"},

            // Furniture - 20 items
            new String[]{"Office Chair Ergonomic", "Furniture", "Comfortable ergonomic office chair with lumbar support", "249.99", "250", "10"},
            new String[]{"Standing Desk Electric", "Furniture", "Height-adjustable electric standing desk with memory", "499.99", "250", "10"},
            new String[]{"Bookshelf 5-Tier", "Furniture", "Wooden bookshelf with 5 shelves and sturdy frame", "129.99", "250", "10"},
            new String[]{"Coffee Table Modern", "Furniture", "Modern design coffee table with glass top", "199.99", "250", "10"},
            new String[]{"Dining Table Set", "Furniture", "6-seater dining table with chairs and extendable design", "699.99", "250", "10"},
            new String[]{"Sofa Sectional L-Shape", "Furniture", "Comfortable L-shaped sectional sofa with storage", "899.99", "250", "10"},
            new String[]{"Queen Bed Frame", "Furniture", "Queen-size bed frame with storage drawers", "449.99", "250", "10"},
            new String[]{"Mattress Memory Foam", "Furniture", "12-inch memory foam mattress with gel infusion", "599.99", "250", "10"},
            new String[]{"Office Desk Compact", "Furniture", "Small home office desk with drawer storage", "179.99", "250", "10"},
            new String[]{"Wall Shelves Floating", "Furniture", "Set of 3 floating wall shelves with brackets", "89.99", "250", "10"},
            new String[]{"Filing Cabinet Metal", "Furniture", "4-drawer metal filing cabinet for documents", "199.99", "250", "10"},
            new String[]{"Computer Desk Gaming", "Furniture", "Large gaming desk with cable management", "299.99", "250", "10"},
            new String[]{"Accent Chair", "Furniture", "Comfortable accent chair for living room", "249.99", "250", "10"},
            new String[]{"Storage Ottoman", "Furniture", "Ottoman with hidden storage compartment", "149.99", "250", "10"},
            new String[]{"TV Stand 65 inch", "Furniture", "Entertainment unit that holds up to 65 inch TV", "299.99", "250", "10"},
            new String[]{"Bar Stools Set", "Furniture", "Set of 3 adjustable bar stools with back support", "279.99", "250", "10"},
            new String[]{"Desk Lamp LED", "Furniture", "Modern LED desk lamp with USB charging", "79.99", "250", "10"},
            new String[]{"Floor Lamp Arc", "Furniture", "Arched floor lamp with dimmer control", "149.99", "250", "10"},
            new String[]{"Bookcase with Door", "Furniture", "Wooden bookcase with glass sliding doors", "349.99", "250", "10"},
            new String[]{"Wardrobe Cabinet", "Furniture", "Large wardrobe cabinet with hanging rod and shelves", "399.99", "250", "10"},

            // Clothing - 25 items
            new String[]{"Running Shoes Nike", "Clothing", "Professional running shoes with cushioned sole", "119.99", "250", "10"},
            new String[]{"Winter Jacket North Face", "Clothing", "Waterproof winter jacket with insulation", "249.99", "250", "10"},
            new String[]{"Jeans Levi's 501", "Clothing", "Classic fit denim jeans with timeless design", "79.99", "250", "10"},
            new String[]{"T-Shirt Pack (5pcs)", "Clothing", "Pack of 5 comfortable cotton t-shirts", "49.99", "250", "10"},
            new String[]{"Backpack Travel", "Clothing", "Large capacity travel backpack with laptop compartment", "89.99", "250", "10"},
            new String[]{"Formal Dress Shirt", "Clothing", "White formal shirt made from premium cotton", "69.99", "250", "10"},
            new String[]{"Business Trousers", "Clothing", "Professional business trousers with flat front", "89.99", "250", "10"},
            new String[]{"Casual Hoodie", "Clothing", "Comfortable hoodie with kangaroo pocket", "59.99", "250", "10"},
            new String[]{"Suit Jacket Blazer", "Clothing", "Navy blazer made from premium wool blend", "199.99", "250", "10"},
            new String[]{"Polo Shirt Ralph Lauren", "Clothing", "Classic polo shirt with embroidered logo", "99.99", "250", "10"},
            new String[]{"Leggings Yoga", "Clothing", "Comfortable yoga leggings with high waist", "49.99", "250", "10"},
            new String[]{"Sports Shorts", "Clothing", "Quick-dry sports shorts with pockets", "39.99", "250", "10"},
            new String[]{"Socks Pack (12 pairs)", "Clothing", "Pack of 12 comfortable cotton socks", "29.99", "250", "10"},
            new String[]{"Belt Leather", "Clothing", "Classic leather belt with leather buckle", "49.99", "250", "10"},
            new String[]{"Scarf Wool", "Clothing", "Warm wool scarf for winter", "39.99", "250", "10"},
            new String[]{"Gloves Winter Leather", "Clothing", "Lined leather gloves for cold weather", "49.99", "250", "10"},
            new String[]{"Hat Baseball Cap", "Clothing", "Classic baseball cap with curved visor", "29.99", "250", "10"},
            new String[]{"Beanie Winter Knit", "Clothing", "Warm knit beanie with fleece lining", "34.99", "250", "10"},
            new String[]{"Cardigan Sweater", "Clothing", "Cozy cardigan sweater with button front", "79.99", "250", "10"},
            new String[]{"Swim Trunks", "Clothing", "Quick-dry swim trunks with inner mesh", "49.99", "250", "10"},
            new String[]{"Leather Jacket", "Clothing", "Classic black leather jacket", "299.99", "250", "10"},
            new String[]{"Denim Shorts", "Clothing", "Casual denim shorts for summer", "44.99", "250", "10"},
            new String[]{"Underwear Pack Men", "Clothing", "Pack of 7 comfortable underwear", "24.99", "250", "10"},
            new String[]{"Bra Pack Women", "Clothing", "Pack of 3 comfortable women's bras", "39.99", "250", "10"},
            new String[]{"Sneakers White", "Clothing", "Classic white canvas sneakers", "64.99", "250", "10"},

            // Food & Beverage - 20 items
            new String[]{"Organic Green Coffee", "Food & Beverage", "Premium organic coffee beans 500g", "24.99", "250", "10"},
            new String[]{"Protein Powder Whey", "Food & Beverage", "Whey protein isolate 2kg chocolate flavor", "59.99", "250", "10"},
            new String[]{"Energy Drink Pack (24)", "Food & Beverage", "Energy drinks pack of 24 cans", "39.99", "250", "10"},
            new String[]{"Almond Butter Organic", "Food & Beverage", "100% organic almond butter 500g", "14.99", "250", "10"},
            new String[]{"Green Tea Premium", "Food & Beverage", "Premium green tea leaves 100g", "19.99", "250", "10"},
            new String[]{"Honey Raw Organic", "Food & Beverage", "Pure raw organic honey 500ml", "16.99", "250", "10"},
            new String[]{"Olive Oil Extra Virgin", "Food & Beverage", "Extra virgin olive oil 500ml from Italy", "21.99", "250", "10"},
            new String[]{"Nut Mix Premium", "Food & Beverage", "Mixed nuts including almonds and cashews 400g", "18.99", "250", "10"},
            new String[]{"Granola Cereal", "Food & Beverage", "Healthy granola cereal with honey 500g", "12.99", "250", "10"},
            new String[]{"Dark Chocolate 70%", "Food & Beverage", "Premium dark chocolate bar 70% cocoa", "8.99", "250", "10"},
            new String[]{"Pasta Whole Wheat", "Food & Beverage", "Whole wheat pasta pack 500g", "5.99", "250", "10"},
            new String[]{"Rice Basmati", "Food & Beverage", "Premium basmati rice 1kg", "9.99", "250", "10"},
            new String[]{"Peanut Butter Creamy", "Food & Beverage", "Creamy peanut butter 500g", "11.99", "250", "10"},
            new String[]{"Vitamin D Supplement", "Food & Beverage", "Vitamin D3 supplements 60 capsules", "14.99", "250", "10"},
            new String[]{"Multivitamin Tablets", "Food & Beverage", "Daily multivitamin tablets 100 count", "19.99", "250", "10"},
            new String[]{"Fish Oil Omega 3", "Food & Beverage", "Fish oil omega 3 supplement 120 capsules", "24.99", "250", "10"},
            new String[]{"Electrolyte Drink Mix", "Food & Beverage", "Electrolyte powder mix for hydration", "13.99", "250", "10"},
            new String[]{"Coconut Water", "Food & Beverage", "Pure coconut water 1L pack of 6", "17.99", "250", "10"},
            new String[]{"Almond Milk Unsweetened", "Food & Beverage", "Plant-based almond milk 1L", "4.99", "250", "10"},
            new String[]{"Dark Roast Coffee Beans", "Food & Beverage", "Dark roast coffee beans 1kg bag", "22.99", "250", "10"},

            // Beauty & Personal Care - 20 items
            new String[]{"Facial Cleanser", "Beauty & Personal Care", "Gentle facial cleanser for all skin types", "12.99", "250", "10"},
            new String[]{"Face Moisturizer", "Beauty & Personal Care", "Hydrating face moisturizer with SPF 30", "24.99", "250", "10"},
            new String[]{"Shampoo Sulfate Free", "Beauty & Personal Care", "Sulfate-free shampoo for healthy hair", "14.99", "250", "10"},
            new String[]{"Conditioner Hair Care", "Beauty & Personal Care", "Conditioning treatment for dry hair", "14.99", "250", "10"},
            new String[]{"Face Mask Clay", "Beauty & Personal Care", "Deep cleansing clay mask 150ml", "18.99", "250", "10"},
            new String[]{"Serum Vitamin C", "Beauty & Personal Care", "Vitamin C serum for radiant skin", "29.99", "250", "10"},
            new String[]{"Night Cream Anti-Aging", "Beauty & Personal Care", "Anti-aging night cream with retinol", "34.99", "250", "10"},
            new String[]{"Lip Balm SPF 30", "Beauty & Personal Care", "Moisturizing lip balm with sun protection", "7.99", "250", "10"},
            new String[]{"Deodorant Antiperspirant", "Beauty & Personal Care", "24-hour protection deodorant", "8.99", "250", "10"},
            new String[]{"Body Lotion Moisturizer", "Beauty & Personal Care", "Nourishing body lotion 400ml", "11.99", "250", "10"},
            new String[]{"Hand Cream", "Beauty & Personal Care", "Rich hand cream with shea butter", "9.99", "250", "10"},
            new String[]{"Eye Cream Dark Circles", "Beauty & Personal Care", "Eye cream to reduce dark circles", "22.99", "250", "10"},
            new String[]{"Hair Oil Argan", "Beauty & Personal Care", "Pure argan oil for hair treatment", "19.99", "250", "10"},
            new String[]{"Nail Polish Set", "Beauty & Personal Care", "Set of 12 nail polish colors", "24.99", "250", "10"},
            new String[]{"Makeup Remover Wipes", "Beauty & Personal Care", "Pack of 30 makeup remover wipes", "9.99", "250", "10"},
            new String[]{"Whitening Toothpaste", "Beauty & Personal Care", "Whitening toothpaste with fluoride", "8.99", "250", "10"},
            new String[]{"Mouthwash Mint", "Beauty & Personal Care", "Antiseptic mouthwash 500ml", "7.99", "250", "10"},
            new String[]{"Face Sunscreen SPF 50", "Beauty & Personal Care", "Broad spectrum sunscreen SPF 50", "16.99", "250", "10"},
            new String[]{"Mascara Volumizing", "Beauty & Personal Care", "Volume enhancing mascara black", "14.99", "250", "10"},
            new String[]{"Lipstick Matte", "Beauty & Personal Care", "Matte finish lipstick long-lasting", "12.99", "250", "10"}
        ));
    }
}
