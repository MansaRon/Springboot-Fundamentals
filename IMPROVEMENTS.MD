# TODO: Features & Improvements

## Current Status: Core E-Commerce + Admin Build Complete

This is the single source of **outstanding** work. Completed items have been
removed. The admin feature build (`feat/admin`, PRs 1–9: user list, order
pagination, admin password reset, review moderation, category CRUD, order price
adjustment, soft-delete stale orders, expanded statistics, order rebook) is
**done and merged**; only the follow-up gaps it surfaced remain (see
*Admin follow-ups* below).

> 👑 = work that falls within the **Admin** role's scope.

---

## Features to Add

### High Priority

#### 1. Email Notifications — *cart abandonment only*
- [ ] Cart abandonment reminder
- **Tech:** Spring Mail, Thymeleaf templates
- **Status:** Order confirmation, status updates, payment-failure and welcome
  emails are all wired into `EmailService` (sent async). Only the
  cart-abandonment reminder remains.

#### 2. Product Reviews & Ratings — *CRUD + moderation done*
- [ ] Restrict reviews to verified purchasers
- [ ] Review images
- [ ] Calculate & expose average product rating
- **Status:** Review CRUD and 👑 admin moderation (hide/approve/remove) exist.
  Outstanding: purchase verification, review images, and average-rating
  aggregation. (See also *Review ownership authz* under Admin follow-ups.)

### Medium Priority

#### 3. Wishlist — *move-to-cart + share only*
- [ ] Move wishlist item to cart
- [ ] Share wishlist (optional)
- **Status:** `WishlistAPI` supports add / get / delete. Move-to-cart and
  sharing outstanding.

#### 4. Product Search & Filtering — *free-text + filters/sort*
- [ ] Full-text search by name/description
- [ ] Filter by price range
- [ ] Filter by rating
- [ ] Sort by price, popularity, newest
- **Tech:** MongoDB text search or Elasticsearch
- **Status:** Category and title lookups exist; free-text search, price/rating
  filters and sorting outstanding.

#### 5. Order Invoice Generation
- [ ] Generate PDF invoice (order details, items, totals, branding/logo)
- [ ] Download invoice from order page
- **Tech:** iText or Apache PDFBox
- **Estimate:** 4–5 hours

#### 6. Inventory Alerts 👑
- [ ] Low stock warning (< 5 units)
- [ ] Out-of-stock notification
- [ ] 👑 Admin email when stock low
- [ ] Prevent checkout if out of stock
- **Estimate:** 2–3 hours

#### 7. Multiple Shipping Addresses
- [ ] Save multiple addresses per user
- [ ] Set default shipping address
- [ ] Select saved address at checkout
- [ ] Address book management
- **Estimate:** 4–5 hours

### Low Priority

#### 8. Guest Checkout
- [ ] Checkout without an account
- [ ] Collect email for order tracking
- [ ] Optional account creation after order
- [ ] Guest order tracking by email + order number
- **Estimate:** 5–6 hours

#### 9. Order Tracking Integration — *internal tracking done*
- [ ] Integrate with DHL/FedEx API
- [ ] Real-time tracking updates
- [ ] Display carrier tracking number + tracking link
- **Status:** In-app order tracking (`/track`) exists; external carrier
  integration outstanding.

#### 10. Real Payment Integration
- [ ] Replace simulated payment with Stripe or PayFast
- [ ] Webhook handler for async payment confirmation
- **Estimate:** 8–10 hours

#### 11. Loyalty Points System
- [ ] Earn points on purchases; redeem for discounts
- [ ] Points expiration + history
- [ ] Tiers (Bronze, Silver, Gold)
- **Estimate:** 8–10 hours

#### 12. Product Recommendations
- [ ] "Customers also bought"
- [ ] Personalized recommendations
- [ ] Recently viewed / similar products
- **Tech:** Basic algorithm or ML integration
- **Estimate:** 10–12 hours

#### 13. Advanced Analytics Dashboard 👑 — *core metrics done*
- [ ] 👑 Conversion-rate tracking (needs cart/checkout data)
- [ ] 👑 Weekly/monthly sales buckets (only daily `salesByDay` exists)
- [ ] 👑 Richer per-customer analytics (only distinct `totalCustomers` exists)
- **Status:** `GET /order/admin/statistics` already returns status counts,
  revenue, AOV, top-selling products, distinct customers and a daily trend.
  Remaining metrics listed above (also tracked under Admin follow-ups).

---

## Admin Follow-ups (surfaced during the admin build)

Deferred items flagged while building PRs 1–9 — none block the admin feature:

- [ ] **Review ownership authz (PATCH/DELETE)** — *POST now closed*: customers
      post via `POST /products/{productId}/reviews` (reviewer taken from the JWT)
      and the path-param `POST .../reviews/{userId}` is ADMIN-only. The
      `PATCH|DELETE /products/{productId}/reviews/{userId}` routes are still
      `USER||ADMIN` without an ownership check, so any user can edit/delete
      another user's review. Enforce `#userId == authentication.principal.id`
      (admins exempt), or move them to a self-scoped path like the add route.
- [ ] **Conversion-rate analytics** — orders ÷ checkouts; the only
      `GET /order/admin/statistics` metric still outstanding.
- [ ] **Weekly/monthly sales buckets + per-customer analytics** — only the daily
      `salesByDay` trend and a distinct `totalCustomers` count exist today.
- [ ] **Stats via Mongo aggregation** — statistics are computed in Java from a
      single `findByDeletedFalse()` fetch; move to aggregation pipelines if
      order volume grows.
- [ ] **Extend soft-delete to Products/Users** — soft-delete is orders-only.
- [ ] **Route-naming alignment** — several admin endpoints live under existing
      controllers rather than the frontend-contract paths: `/order/admin/all`
      (not `/admin/orders`), `/order/{id}/pricing`, `/order/{id}/rebook`,
      `/order/admin/stale`, `/order/admin/statistics`, and categories under
      `/admin/lookup/CATEGORY`. Either the FE aligns to these or we add thin
      aliases.

---

## Code Improvements & Refactoring

### High Priority

#### 1. Input Validation Enhancement
- [ ] Custom validators for complex fields
- [ ] Validate ObjectId format
- [ ] Validate phone number format
- [ ] Price range validation
- **Current:** `@Valid` is applied across request bodies; the above are
  enhancements on top of the basic validation.
- **Estimate:** 3–4 hours

#### 2. DTO Mapping Consistency
- [ ] Use ModelMapper consistently (it's a dependency but mapping is still mixed)
- [ ] Create a utility class for common mappings
- [ ] Avoid manual mapping in controllers
- **Current:** Dedicated mappers exist (`OrderMapper`, `CouponMapper`,
  `LookupMapper`) alongside manual/ObjectMapper mapping — not yet uniform.
- **Estimate:** 4–5 hours

#### 3. Service Layer Transaction Management
- [ ] Add `@Transactional` where needed (only ~3 usages today)
- [ ] Roll back on exceptions; optimize transaction boundaries
- **Estimate:** 2–3 hours

#### 4. API Versioning
- [ ] Formal versioning strategy beyond the current `/api/v1` prefix
- [ ] Deprecation strategy for old versions
- **Estimate:** 2–3 hours

### Medium Priority

#### 5. Structured Logging
- [ ] JSON log format for production
- [ ] Request/response logging + correlation IDs (MDC)
- [ ] Sensitive-data masking (OTP, passwords, card hints)
- [ ] Environment-specific log levels
- **Current:** Basic `@Slf4j` logging.
- **Estimate:** 3–4 hours

#### 6. Rate Limiting
- [ ] Limit OTP generation and login attempts
- [ ] General per-user API rate limit
- **Tech:** Bucket4j
- **Note:** An `@Idempotent` aspect already guards duplicate submits (e.g. admin
  double-clicking add-product); true rate limiting is still outstanding.
- **Estimate:** 4–5 hours

#### 7. Database Indexing Optimization
- [ ] Compound indexes for common queries
- [ ] Monitor and optimize slow queries
- **Estimate:** 3–4 hours

#### 8. Pagination — *order list done, user orders left*
- [ ] Paginate `getUserOrders()`
- **Status:** Admin order list (`/order/admin/all`) and product listing are
  paginated; the per-user order list still returns a full `List`.
- **Estimate:** 1–2 hours

### Low Priority

#### 9. Security Enhancements — *JWT refresh + RBAC done*
- [ ] API key for third-party integrations
- [ ] CSRF protection review
- [ ] CORS configuration hardening
- **Status:** JWT refresh-token mechanism and role-based access
  (`@EnableMethodSecurity` + `@PreAuthorize`) are in place.
- **Estimate:** 3–4 hours

#### 10. Async Processing — *email done*
- [ ] Background job processing / queue for long-running tasks
- [ ] Async inventory updates
- **Status:** Email is already sent via `@Async`.
- **Estimate:** 3–4 hours

#### 11. Monitoring & Metrics — *actuator done*
- [ ] Prometheus metrics export
- [ ] Grafana dashboards
- [ ] DB / S3 health indicators
- **Status:** Spring Actuator is enabled.
- **Estimate:** 4–5 hours

#### 12. Test Coverage — *unit tests done*
- [ ] Integration tests for critical flows (cart → checkout → order) with
      Testcontainers / embedded MongoDB
- [ ] E2E tests (REST Assured or Postman/Newman) in CI
- [ ] Performance tests
- **Status:** Unit tests exist for all services (OTP, Cart, Checkout,
  CheckoutValidation, Order, Payment, Product, Coupon, Inventory, Lookup,
  Email, RefreshToken, User, Wishlist). Integration/E2E/perf outstanding.
- **Target:** 80%+ coverage

---

## Known Issues / Tech Debt

### Critical

#### 1. Price Validation Mismatch
- **Issue:** Cart price can become stale if a product price changes between
  add-to-cart and checkout.
- **Current:** `recalculateTotals()` re-runs before payment.
- **Better:** Snapshot product price at cart-add time; show a price-change
  warning if it drifts.
- **Priority:** High · **Estimate:** 2–3 hours

#### 2. Inventory Race Condition
- **Issue:** Multiple users can check out the same last unit simultaneously
  before stock is reduced.
- **Current:** No inventory reservation — stock reduced only after payment.
- **Solution:** Pessimistic locking or reservation at checkout creation.
- **Priority:** High · **Estimate:** 4–5 hours

### Medium

#### 3. Soft Delete — *orders only*
- **Issue:** Hard-deleting a Product/User that exists in order history breaks
  referential integrity.
- **Current:** Soft-delete implemented for `Order` only (`deleted`/`deletedAt`,
  all reads filtered).
- **Solution:** Extend the pattern to `Product` and `User`.
- **Priority:** Medium · **Estimate:** 3–4 hours

#### 4. CartItems Not an Entity
- **Issue:** `CartItems` is embedded in `Cart` without its own `@Id`, so
  individual item updates depend on list index position rather than ID.
- **Solution:** Add `@Id` to `CartItems` or use a separate collection.
- **Priority:** Medium · **Estimate:** 2–3 hours

#### 5. Order Number Collision (low probability)
- **Issue:** `ORD-yyyyMMdd-XXXXXX` random suffix has a non-zero collision
  probability under load.
- **Solution:** Uniqueness check on save, or UUID-based order numbers.
- **Priority:** Low · **Estimate:** 1–2 hours

---

## Infrastructure & Deployment

> Docker (`Dockerfile` + `docker-compose.yml`), the GitHub Actions CI/CD
> pipeline (`.github/workflows/ci-cd.yml`) and environment profiles
> (`application-local.yml` / `application-prod.yml`) are **done**.

### Medium Priority

#### 1. Kubernetes Deployment
- [ ] `Deployment`, `Service`, `ConfigMap` manifests
- [ ] Horizontal Pod Autoscaling on CPU
- [ ] Liveness and readiness probes
- **Estimate:** 6–8 hours

#### 2. Monitoring & Logging Infrastructure
- [ ] ELK (or similar) centralized logging
- [ ] Application monitoring + alert configuration
- **Estimate:** 8–10 hours

---

## Metrics to Track

- [ ] Test coverage percentage
- [ ] API response times
- [ ] Error rates
- [ ] Conversion rate (cart → order)
- [ ] Payment success rate
- [ ] User retention
- [ ] Average order value

---

## Ideas for Later

- Mobile app (React Native / Flutter)
- PWA (Progressive Web App)
- Multi-language / multi-currency support
- Social media login
- Live chat support
- Product bundles / subscriptions
- Gift cards
- Affiliate program

---

## Notes

- Prioritize based on business needs; re-evaluate quarterly.
- Track time spent vs estimated.
- Keep this file updated and celebrate completed items!

1. SQL injection
2. Cross-site scripting
3. Cross-site request forgery
4. Server-side request forgery
5. Misconfigured CORS
6. Remote code execution
7. Prompt injection
8. Session hijacking
9. Exposed API keys
10. Unauthenticated endpoints
11. Mass assignment
12. Unverified webhooks
13. Public storage buckets
14. No input validation
15. No file upload validation
16. Excessive Al permissions
17. Privilege escalation
18. Authentication bypass
19. > FAST
1. Add Redis caching to my app
2. Debounce the search box
3. Lazy-load the images
4. Convert photos to WebP
5. Paginate the API results
6. Fix the N+1 queries
7. Enable Brotli compression
8. > A SECURE
14. Hash passwords with Argon2id
15. Keep API keys on the server
16. Implement RBAC
17. Prevent SQL injection
18. Add rate limiting
19. Configure secure cookies
20. > SCALABLE
20. Implement horizontal scaling
21. Move heavy work to a job queue
22. Keep servers stateless
23. Add load balancing
24. Implement circuit breakers
25. Use idempotency keys
26. > RELIABLE
26. Add automated backups
27. Implement structured logging
28. Add Open Telemetry tracing
29. Set API timeouts
30. Add integration tests
31. Implement automated rollbacks
32. Monitor p95 API latency
