# TODO: Inventory Alerts System Implementation

## Phase 1: Entity & Repository Layer ✅ COMPLETED
- [x] 1.1 Create AlertEntity.java - Alert entity with all required fields
- [x] 1.2 Create AlertRepository.java - JPA repository with custom queries
- [x] 1.3 Modify ProductEntity.java - Add minimumStockThreshold field

## Phase 2: DTOs ✅ COMPLETED
- [x] 2.1 Create AlertFilterRequest.java - DTO for filtering alerts
- [x] 2.2 Create AlertResponse.java - DTO for alert response
- [x] 2.3 Create AlertStatsDto.java - DTO for alert statistics

## Phase 3: Services Layer ✅ COMPLETED
- [x] 3.1 Create AlertValidationService.java - Validate product stock thresholds
- [x] 3.2 Create AlertFilteringService.java - Filter alerts by type, severity, status
- [x] 3.3 Create NotificationService.java - Log alerts and send email notifications
- [x] 3.4 Create AlertService.java - Core alert logic with auto-evaluation

## Phase 4: Controllers ✅ COMPLETED
- [x] 4.1 Create AlertController.java - REST endpoints for alerts
- [x] 4.2 Create AdminController.java - Admin dashboard endpoints
- [x] 4.3 Create StaffController.java - Staff dashboard endpoints
- [x] 4.4 Create ManagerController.java - Manager dashboard endpoints

## Phase 5: Integration with Existing System ✅ COMPLETED
- [x] 5.1 Modify ProductService.java - Trigger alerts when stock changes
- [x] 5.2 Modify AuthPageController.java - Role-based redirect after login
- [x] 5.3 Update application.properties - Add alert notification settings
- [x] 5.4 Update EmailService.java - Add sendSimpleMessage method

## Implementation Details

### Alert Entity Fields:
- alertId (Long, auto-generated)
- productId (Long)
- alertType (LOW_STOCK, OUT_OF_STOCK, EXPIRY)
- severity (HIGH, MEDIUM, LOW)
- message (String)
- createdDate (LocalDateTime)
- status (ACTIVE, RESOLVED)

### AlertRepository Methods:
- findAll() with filtering
- existsByProductIdAndAlertTypeAndStatus()
- findByProductId()
- findByStatus()

### AlertService Core Methods:
- evaluateStockAlert(Product) - Called when stock changes
- createAlert() - Create new alert
- resolveAlert() - Mark alert as resolved
- prevent duplicate active alerts

### Role-based Redirect Logic:
- ADMIN -> /admin/dashboard
- MANAGER -> /manager/dashboard  
- STAFF -> /staff/dashboard

### AlertController Endpoints:
- GET /api/alerts - Get all alerts with filtering
- GET /api/alerts/{id} - Get alert by ID
- PUT /api/alerts/{id}/resolve - Resolve an alert
- GET /api/alerts/product/{productId} - Get alerts for product
- GET /api/alerts/stats - Get alert statistics

