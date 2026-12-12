# WicketX — Freemium & Premium Subscription System Architecture

> **Mode:** **DEMO SUBSCRIPTION MODE** (No real money charged; clearly labeled demo transactions & manual admin grant) with a production-ready modular architecture for **Razorpay** (Web/India) and **Google Play Billing** (Android).

---

## 1. Business Model & Plan Tiers

All standard live cricket features remain **100% free** for every user. Only advanced analytics, ad-free mode, custom alerts, and deep historical/comparison tools require a paid tier.

| Plan ID | Name | Price | Billing Cycle | Duration | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `free` | **Free Plan** | `₹0` | Lifetime | Perpetual | Default on signup / expiry fallback |
| `pro_monthly` | **WicketX Pro (Monthly)** | `₹11` | Monthly | 30 days | Auto-renewing or Demo/Manual |
| `pro_yearly` | **WicketX Pro (Yearly)** | `₹99` | Yearly | 365 days (12 months) | Billed ₹99 for 12 months (not ₹99/month) |
| `premium_yearly` | **WicketX Premium** | `₹399` | Yearly | 365 days (12 months) | Yearly only — no monthly Premium option |

### Feature Entitlement Matrix

- **Free Plan (`free` — ₹0 Lifetime):**
  - All Live Cricket Scores, Ball-by-ball commentary, Full match scorecards
  - Match schedule, International cricket, IPL & T20 leagues
  - Player profiles, Team profiles, Tournament info, Points tables
  - Cricket news, Basic match statistics, Basic cricket analytics
  - Favorite teams & players, Standard match notifications, Match results & history
- **WicketX Pro (`pro_monthly` — ₹11/month, `pro_yearly` — ₹99/year for 12 months):**
  - Everything in Free + Ad-free experience
  - Advanced Wagon Wheel, Manhattan Chart, Worm Chart, Match Momentum Graphs
  - Detailed bowling & batting analytics, Advanced player statistics
  - Team performance comparison, Extended historical stats, Advanced match insights
  - Custom match notifications, Advanced performance trends
- **WicketX Premium (`premium_yearly` — ₹399/year, Yearly only):**
  - Everything in Pro + Deep player comparison, Advanced head-to-head analysis
  - Complete historical performance insights, Custom analytics dashboard
  - Exclusive cricket reports, Premium performance analytics, Detailed player career insights
  - Priority customer support (`support.wicketx@gmail.com` / `8918633570`)

---

## 2. Database Schema (PostgreSQL / Relational)

### 2.1 `users`
```sql
CREATE TABLE users (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email           VARCHAR(255) UNIQUE NOT NULL,
  phone           VARCHAR(20),
  full_name       VARCHAR(120) NOT NULL,
  role            VARCHAR(20) NOT NULL DEFAULT 'user' CHECK (role IN ('user', 'admin', 'moderator')),
  active_plan_id  VARCHAR(32) NOT NULL DEFAULT 'free',
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

### 2.2 `subscription_plans`
```sql
CREATE TABLE subscription_plans (
  id              VARCHAR(32) PRIMARY KEY, -- 'free', 'pro_monthly', 'pro_yearly', 'premium_yearly'
  name            VARCHAR(80) NOT NULL,
  price_inr       INTEGER NOT NULL CHECK (price_inr >= 0), -- stored in INR (0, 11, 99, 399)
  currency        CHAR(3) NOT NULL DEFAULT 'INR',
  billing_cycle   VARCHAR(20) NOT NULL CHECK (billing_cycle IN ('lifetime', 'monthly', 'yearly')),
  duration_days   INTEGER, -- NULL for lifetime
  is_active       BOOLEAN NOT NULL DEFAULT TRUE,
  razorpay_plan_id VARCHAR(64),
  play_product_id  VARCHAR(64),
  updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

### 2.3 `user_subscriptions`
```sql
CREATE TABLE user_subscriptions (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  plan_id             VARCHAR(32) NOT NULL REFERENCES subscription_plans(id),
  status              VARCHAR(24) NOT NULL CHECK (status IN ('active', 'cancelled', 'expired', 'grace_period', 'demo_active')),
  provider            VARCHAR(24) NOT NULL CHECK (provider IN ('demo', 'admin_grant', 'razorpay', 'google_play')),
  provider_sub_id     VARCHAR(128),
  started_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  expires_at          TIMESTAMPTZ, -- NULL for Free lifetime
  next_renewal_at     TIMESTAMPTZ,
  cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE,
  cancelled_at        TIMESTAMPTZ,
  is_demo             BOOLEAN NOT NULL DEFAULT TRUE,
  created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_user_sub_active ON user_subscriptions(user_id, status, expires_at);
```

### 2.4 `subscription_features`
```sql
CREATE TABLE subscription_features (
  id              SERIAL PRIMARY KEY,
  feature_key     VARCHAR(64) UNIQUE NOT NULL, -- e.g. 'advanced_wagon_wheel', 'ad_free', 'deep_player_comparison'
  label           VARCHAR(120) NOT NULL,
  min_plan_id     VARCHAR(32) NOT NULL REFERENCES subscription_plans(id),
  category        VARCHAR(40) NOT NULL -- 'core', 'analytics', 'experience', 'support'
);
```

### 2.5 `coupons`
```sql
CREATE TABLE coupons (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code            VARCHAR(32) UNIQUE NOT NULL, -- e.g. 'WICKET20', 'PRO50'
  discount_type   VARCHAR(16) NOT NULL CHECK (discount_type IN ('percent', 'flat_inr')),
  discount_value  INTEGER NOT NULL CHECK (discount_value > 0),
  applicable_plan VARCHAR(32) REFERENCES subscription_plans(id), -- NULL = all paid plans
  max_redemptions INTEGER,
  redemption_count INTEGER NOT NULL DEFAULT 0,
  expires_at      TIMESTAMPTZ,
  is_active       BOOLEAN NOT NULL DEFAULT TRUE,
  created_by      UUID REFERENCES users(id),
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

### 2.6 `payment_transactions`
```sql
CREATE TABLE payment_transactions (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id             UUID NOT NULL REFERENCES users(id),
  subscription_id     UUID REFERENCES user_subscriptions(id),
  plan_id             VARCHAR(32) NOT NULL REFERENCES subscription_plans(id),
  coupon_id           UUID REFERENCES coupons(id),
  amount_inr          INTEGER NOT NULL CHECK (amount_inr >= 0),
  discount_inr        INTEGER NOT NULL DEFAULT 0,
  currency            CHAR(3) NOT NULL DEFAULT 'INR',
  provider            VARCHAR(24) NOT NULL CHECK (provider IN ('demo', 'admin_grant', 'razorpay', 'google_play')),
  provider_payment_id VARCHAR(128),
  idempotency_key     VARCHAR(128) UNIQUE NOT NULL,
  status              VARCHAR(24) NOT NULL CHECK (status IN ('demo_success', 'captured', 'failed', 'refunded', 'pending')),
  invoice_number      VARCHAR(40) UNIQUE NOT NULL,
  is_demo             BOOLEAN NOT NULL DEFAULT TRUE,
  created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

### 2.7 `payment_webhooks`
```sql
CREATE TABLE payment_webhooks (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  provider        VARCHAR(24) NOT NULL CHECK (provider IN ('razorpay', 'google_play')),
  event_id        VARCHAR(128) UNIQUE NOT NULL, -- prevents duplicate replay
  event_type      VARCHAR(80) NOT NULL,
  signature_valid BOOLEAN NOT NULL DEFAULT FALSE,
  payload         JSONB NOT NULL,
  processed_at    TIMESTAMPTZ,
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

### 2.8 `subscription_history`
```sql
CREATE TABLE subscription_history (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id         UUID NOT NULL REFERENCES users(id),
  subscription_id UUID REFERENCES user_subscriptions(id),
  action          VARCHAR(40) NOT NULL, -- 'activated', 'upgraded', 'cancelled', 'expired_downgrade', 'admin_extended', 'admin_granted'
  from_plan_id    VARCHAR(32),
  to_plan_id      VARCHAR(32) NOT NULL,
  actor_id        UUID REFERENCES users(id), -- user or admin
  notes           TEXT,
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

---

## 3. Server-Side Access Control & Lifecycle Rules

1. **Entitlement Middleware (`requireFeature(featureKey)`):**
   - Never trust client-side plan flags. Resolve `user_subscriptions` on the server where `status IN ('active', 'demo_active', 'cancelled')` AND `(expires_at IS NULL OR expires_at > NOW())`.
   - If `expires_at <= NOW()`, a scheduled job + request-time check automatically transitions `status = 'expired'`, downgrades `users.active_plan_id = 'free'`, and logs `expired_downgrade` in `subscription_history`.
2. **Cancel at Period End:**
   - When a user cancels, set `cancel_at_period_end = TRUE`, `cancelled_at = NOW()`, and keep `expires_at` intact so the user retains Pro/Premium access until the billing cycle ends.
3. **Duplicate Transaction Protection:**
   - Every checkout/demo activation requires a unique `idempotency_key` (`UUID`). The database `UNIQUE` constraint on `payment_transactions.idempotency_key` and `payment_webhooks.event_id` prevents double charges or replay attacks.
4. **Admin RBAC:**
   - All `/api/admin/subscriptions/*`, `/api/admin/coupons/*`, and `/api/admin/plans/*` routes require `req.user.role === 'admin'` and log every manual grant, extension, or price update to `subscription_history`.

---

## 4. Modular Payment Gateway Integration (Future Live Activation)

### 4.1 Razorpay (Web & Mobile Web)
- **Order Creation:** `POST /api/billing/razorpay/order` computes `amount_inr` server-side from `subscription_plans` minus validated `coupons` (never trusting client prices).
- **Signature Verification:** `POST /api/billing/razorpay/verify` verifies `HMAC_SHA256(razorpay_order_id + "|" + razorpay_payment_id, RAZORPAY_KEY_SECRET)` using `crypto.timingSafeEqual`.
- **Webhook (`POST /api/webhooks/razorpay`):** Validates `X-Razorpay-Signature`, stores raw event in `payment_webhooks`, and handles `subscription.activated`, `subscription.charged`, `subscription.halted`, and `subscription.cancelled`.

### 4.2 Google Play Billing (Android App)
- **Purchase Verification:** Android client sends `purchaseToken` + `productId` (`wicketx_pro_monthly` / `wicketx_premium_yearly`) to `POST /api/billing/google-play/verify`.
- **Server Check:** Backend calls Google Play Developer API (`purchases.subscriptionsv2.get`), acknowledges purchase, and syncs `expiryTime` to `user_subscriptions.expires_at`.
- **Real-Time Developer Notifications (RTDN):** Pub/Sub webhook handles `SUBSCRIPTION_RENEWED`, `SUBSCRIPTION_CANCELED`, `SUBSCRIPTION_EXPIRED`.

### 4.3 Demo Mode Isolation
- Controlled via `BILLING_MODE=demo` environment flag.
- All demo activations write `provider = 'demo'`, `is_demo = TRUE`, and invoice prefix `DEMO-INV-YYYYMMDD-XXXX` so demo revenue is strictly separated from live accounting.

---

## 5. Profile Subscription Status Contract & Automatic Sync

Every authenticated user's Profile and Account screens read from a **single authoritative backend endpoint** (`GET /api/me/subscription`) backed by `users`, `user_subscriptions`, `subscription_plans`, and `subscription_features`—never from a separate account or duplicate subscription store.

### 5.1 `GET /api/me/subscription` Response Schema
```json
{
  "user_id": "usr_9f8a7b6c",
  "plan_id": "pro_yearly",
  "plan_name": "WicketX Pro",
  "badge": {
    "label": "PRO MEMBER",
    "tier": "pro",
    "color": "green",
    "icon": "verified"
  },
  "status": "active",
  "status_message": "Your subscription is active.",
  "billing_cycle": "yearly",
  "price_inr": 99,
  "price_display": "₹99/year",
  "started_at": "2026-11-01T00:00:00Z",
  "expires_at": "2027-11-01T00:00:00Z",
  "next_renewal_at": "2027-11-01T00:00:00Z",
  "cancel_at_period_end": false,
  "unlocked_features": [
    "Ad-free experience",
    "Wagon Wheel & Worm Charts",
    "Match Momentum Graphs",
    "Advanced Player & Team Stats",
    "Custom Match Notifications"
  ],
  "is_demo": true
}
```

### 5.2 Exact Server-Mapped Status Messages
| Status Key | Condition | Exact UI Message |
| :--- | :--- | :--- |
| `active` | Paid plan active & `expires_at > NOW() + 7 days` | `"Your subscription is active."` |
| `expiring_soon` | Paid plan active & `expires_at <= NOW() + 7 days` | `"Your subscription is ending soon."` |
| `expired` | `expires_at <= NOW()`; auto-downgraded to `free` | `"Your subscription has expired. You are now on the Free Plan."` |
| `cancelled` | `cancel_at_period_end = TRUE` & `expires_at > NOW()` | `"Your subscription is cancelled but remains active until the expiry date."` |
| `none` | Free lifetime user (`₹0 / Lifetime`), no paid history | `"You haven't purchased a subscription yet."` |

### 5.3 Automatic Synchronization Triggers
1. **Demo / Razorpay Activation:** `POST /api/billing/demo/activate` or `POST /api/billing/razorpay/verify` updates `user_subscriptions` and `users.active_plan_id`, invalidating the user's cached `/api/me/subscription` payload.
2. **Automatic Expiry Downgrade:** Request-time guard + hourly cron transition expired rows (`status = 'expired'`, `users.active_plan_id = 'free'`), immediately switching the Profile badge to `FREE MEMBER`.
3. **Admin Grant / Extend / Revoke:** Actions in `AdminDashboard.html` (`POST /api/admin/subscriptions/grant|extend|revoke`) write to `user_subscriptions` and `subscription_history` so the user's Profile reflects the change on next fetch.

