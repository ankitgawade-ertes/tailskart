











CREATE TABLE IF NOT EXISTS public."Address" (
    id character varying(255) NOT NULL PRIMARY KEY,
    city character varying(255) NOT NULL,
    "createdAt" timestamp(6) with time zone NOT NULL,
    "customerId" character varying(255) NOT NULL,
    "isDefault" boolean NOT NULL,
    label character varying(255) NOT NULL,
    line1 character varying(255) NOT NULL,
    line2 character varying(255),
    name character varying(255) NOT NULL,
    phone character varying(255) NOT NULL,
    pincode character varying(255) NOT NULL,
    state character varying(255) NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL
);



CREATE TABLE IF NOT EXISTS public."AdminUser" (
    id character varying(255) NOT NULL PRIMARY KEY,
    "createdAt" timestamp(6) with time zone NOT NULL,
    email character varying(255) NOT NULL,
    "isActive" boolean NOT NULL,
    "lastLoginAt" timestamp(6) with time zone,
    name character varying(255) NOT NULL,
    "notificationsSeenAt" timestamp(6) with time zone,
    "passwordHash" character varying(255) NOT NULL,
    role character varying(255) NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL,
    CONSTRAINT "AdminUser_role_check" CHECK (((role)::text = ANY ((ARRAY['SUPER_ADMIN'::character varying, 'ADMIN'::character varying, 'STAFF'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."AppointmentRequest" (
    id character varying(255) NOT NULL PRIMARY KEY,
    branch character varying(255) NOT NULL,
    "createdAt" timestamp(6) with time zone NOT NULL,
    "customerId" character varying(255),
    email character varying(255),
    name character varying(255) NOT NULL,
    "petName" character varying(255) NOT NULL,
    phone character varying(255) NOT NULL,
    "preferredDate" timestamp(6) with time zone NOT NULL,
    "preferredSlot" character varying(255) NOT NULL,
    reason character varying(255) NOT NULL,
    seq integer NOT NULL,
    species character varying(255) NOT NULL,
    "staffNote" character varying(255),
    status character varying(255) NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL,
    CONSTRAINT "AppointmentRequest_status_check" CHECK (((status)::text = ANY ((ARRAY['REQUESTED'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'CANCELLED'::character varying])::text[])))
);



CREATE SEQUENCE IF NOT EXISTS public."AppointmentRequest_seq_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;



ALTER SEQUENCE public."AppointmentRequest_seq_seq" OWNED BY public."AppointmentRequest".seq;



CREATE TABLE IF NOT EXISTS public."Breed" (
    id character varying(255) NOT NULL PRIMARY KEY,
    "createdAt" timestamp(6) with time zone NOT NULL,
    "imageUrl" character varying(255),
    name character varying(255) NOT NULL,
    note character varying(255) NOT NULL,
    pet character varying(255) NOT NULL,
    slug character varying(255) NOT NULL,
    "sortOrder" integer NOT NULL,
    tint character varying(255) NOT NULL,
    CONSTRAINT "Breed_pet_check" CHECK (((pet)::text = ANY ((ARRAY['DOG'::character varying, 'CAT'::character varying, 'SMALL'::character varying, 'PARENT'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."Category" (
    id character varying(255) NOT NULL PRIMARY KEY,
    blurb character varying(255) NOT NULL,
    "createdAt" timestamp(6) with time zone NOT NULL,
    "group" character varying(255) NOT NULL,
    "imageUrl" character varying(255),
    "isActive" boolean NOT NULL,
    name character varying(255) NOT NULL,
    pet character varying(255) NOT NULL,
    slug character varying(255) NOT NULL,
    "sortOrder" integer NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL,
    CONSTRAINT "Category_pet_check" CHECK (((pet)::text = ANY ((ARRAY['DOG'::character varying, 'CAT'::character varying, 'SMALL'::character varying, 'PARENT'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."ContactMessage" (
    id character varying(255) NOT NULL PRIMARY KEY,
    "createdAt" timestamp(6) with time zone NOT NULL,
    email character varying(255),
    message text NOT NULL,
    name character varying(255) NOT NULL,
    phone character varying(255),
    status character varying(255) NOT NULL,
    topic character varying(255) NOT NULL,
    CONSTRAINT "ContactMessage_status_check" CHECK (((status)::text = ANY ((ARRAY['NEW'::character varying, 'RESOLVED'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."ContentPage" (
    slug character varying(255) NOT NULL,
    body text NOT NULL,
    "createdAt" timestamp(6) with time zone NOT NULL,
    "isPublished" boolean NOT NULL,
    title character varying(255) NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL,
    "updatedBy" character varying(255)
);



CREATE TABLE IF NOT EXISTS public."Coupon" (
    id character varying(255) NOT NULL PRIMARY KEY,
    code character varying(255) NOT NULL,
    description character varying(255) DEFAULT ''::text NOT NULL,
    type character varying(255) NOT NULL,
    value integer NOT NULL,
    "maxDiscount" integer,
    "minOrder" integer DEFAULT 0 NOT NULL,
    "startsAt" timestamp with time zone,
    "endsAt" timestamp with time zone,
    "usageLimit" integer,
    "usedCount" integer DEFAULT 0 NOT NULL,
    "perCustomerLimit" integer,
    "firstOrderOnly" boolean DEFAULT false NOT NULL,
    scope character varying(255) DEFAULT 'ALL'::text NOT NULL,
    "scopeIds" text[] DEFAULT '{}'::text[],
    "minQty" integer DEFAULT 0 NOT NULL,
    "buyQty" integer,
    "getQty" integer,
    "isPublic" boolean DEFAULT true NOT NULL,
    "badgeText" character varying(255),
    "isActive" boolean DEFAULT true NOT NULL,
    "createdAt" timestamp with time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp with time zone DEFAULT now() NOT NULL
);



CREATE TABLE IF NOT EXISTS public."Customer" (
    id character varying(255) NOT NULL PRIMARY KEY,
    phone character varying(255) NOT NULL,
    name character varying(255),
    email character varying(255),
    "isBlocked" boolean DEFAULT false NOT NULL,
    "lastLoginAt" timestamp with time zone,
    "companyName" character varying(255),
    gstin character varying(255),
    pan character varying(255),
    tags text[] DEFAULT '{}'::text[],
    notes text DEFAULT ''::text NOT NULL,
    points integer DEFAULT 0 NOT NULL,
    "lifetimePoints" integer DEFAULT 0 NOT NULL,
    "referralCode" character varying(255),
    "referredById" character varying(255),
    "createdAt" timestamp with time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp with time zone DEFAULT now() NOT NULL
);



CREATE TABLE IF NOT EXISTS public."NewsletterSubscriber" (
    id character varying(255) NOT NULL PRIMARY KEY,
    "createdAt" timestamp(6) with time zone NOT NULL,
    email character varying(255) NOT NULL
);



CREATE TABLE IF NOT EXISTS public."Order" (
    id character varying(255) NOT NULL PRIMARY KEY,
    address jsonb NOT NULL,
    "billingCompany" character varying(255),
    "billingGstin" character varying(255),
    "couponCode" character varying(255),
    "createdAt" timestamp(6) with time zone NOT NULL,
    "customerId" character varying(255) NOT NULL,
    discount integer NOT NULL,
    "mrpTotal" integer NOT NULL,
    notes character varying(255),
    "paymentMethod" character varying(255) NOT NULL,
    "paymentStatus" character varying(255) NOT NULL,
    "placedAt" timestamp(6) with time zone,
    "pointsEarned" integer NOT NULL,
    "pointsRedeemed" integer NOT NULL,
    "razorpayOrderId" character varying(255),
    "razorpayPaymentId" character varying(255),
    seq integer NOT NULL,
    "shippingFee" integer NOT NULL,
    "shippingSpeed" character varying(255) NOT NULL,
    status character varying(255) NOT NULL,
    subtotal integer NOT NULL,
    total integer NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL,
    CONSTRAINT "Order_paymentMethod_check" CHECK ((("paymentMethod")::text = ANY ((ARRAY['COD'::character varying, 'RAZORPAY'::character varying, 'MOCK'::character varying])::text[]))),
    CONSTRAINT "Order_paymentStatus_check" CHECK ((("paymentStatus")::text = ANY ((ARRAY['PENDING'::character varying, 'PAID'::character varying, 'FAILED'::character varying, 'REFUNDED'::character varying])::text[]))),
    CONSTRAINT "Order_shippingSpeed_check" CHECK ((("shippingSpeed")::text = ANY ((ARRAY['STANDARD'::character varying, 'EXPRESS'::character varying])::text[]))),
    CONSTRAINT "Order_status_check" CHECK (((status)::text = ANY ((ARRAY['PENDING_PAYMENT'::character varying, 'PLACED'::character varying, 'PACKED'::character varying, 'SHIPPED'::character varying, 'OUT_FOR_DELIVERY'::character varying, 'DELIVERED'::character varying, 'CANCELLED'::character varying, 'RETURNED'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."OrderEvent" (
    id character varying(255) NOT NULL PRIMARY KEY,
    actor character varying(255),
    "createdAt" timestamp(6) with time zone NOT NULL,
    note character varying(255),
    "orderId" character varying(255) NOT NULL,
    status character varying(255) NOT NULL,
    CONSTRAINT "OrderEvent_status_check" CHECK (((status)::text = ANY ((ARRAY['PENDING_PAYMENT'::character varying, 'PLACED'::character varying, 'PACKED'::character varying, 'SHIPPED'::character varying, 'OUT_FOR_DELIVERY'::character varying, 'DELIVERED'::character varying, 'CANCELLED'::character varying, 'RETURNED'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."OrderItem" (
    id character varying(255) NOT NULL PRIMARY KEY,
    "artKind" character varying(255) NOT NULL,
    brand character varying(255) NOT NULL,
    "gstRate" integer NOT NULL,
    hsn character varying(255),
    image character varying(255),
    mrp integer NOT NULL,
    name character varying(255) NOT NULL,
    "orderId" character varying(255) NOT NULL,
    price integer NOT NULL,
    "productId" character varying(255),
    qty integer NOT NULL,
    sku character varying(255),
    slug character varying(255) NOT NULL,
    tint character varying(255) NOT NULL,
    "variantId" character varying(255),
    "variantLabel" character varying(255) NOT NULL
);



CREATE SEQUENCE IF NOT EXISTS public."Order_seq_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;



ALTER SEQUENCE public."Order_seq_seq" OWNED BY public."Order".seq;



CREATE TABLE IF NOT EXISTS public."OtpCode" (
    id character varying(255) NOT NULL PRIMARY KEY,
    attempts integer NOT NULL,
    "codeHash" character varying(255) NOT NULL,
    "consumedAt" timestamp(6) with time zone,
    "createdAt" timestamp(6) with time zone NOT NULL,
    "expiresAt" timestamp(6) with time zone NOT NULL,
    ip character varying(255),
    phone character varying(255) NOT NULL
);



CREATE TABLE IF NOT EXISTS public."PetProfile" (
    id character varying(255) NOT NULL PRIMARY KEY,
    birthday timestamp(6) with time zone,
    breed character varying(255),
    "createdAt" timestamp(6) with time zone NOT NULL,
    "customerId" character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    type character varying(255) NOT NULL
);



CREATE TABLE IF NOT EXISTS public."PointTransaction" (
    id character varying(255) NOT NULL PRIMARY KEY,
    actor character varying(255),
    "createdAt" timestamp(6) with time zone NOT NULL,
    "customerId" character varying(255) NOT NULL,
    note character varying(255),
    "orderId" character varying(255),
    points integer NOT NULL,
    reason character varying(255) NOT NULL,
    "reviewId" character varying(255),
    CONSTRAINT "PointTransaction_reason_check" CHECK (((reason)::text = ANY ((ARRAY['ORDER'::character varying, 'REVIEW'::character varying, 'REFERRAL'::character varying, 'REDEEM'::character varying, 'ADMIN'::character varying, 'REVERSAL'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."PrescriptionRequest" (
    id character varying(255) NOT NULL PRIMARY KEY,
    branch character varying(255) NOT NULL,
    "collectedAt" timestamp(6) with time zone,
    "createdAt" timestamp(6) with time zone NOT NULL,
    "customerId" character varying(255) NOT NULL,
    "fileKey" character varying(255) NOT NULL,
    "fileMime" character varying(255) NOT NULL,
    "fileName" character varying(255) NOT NULL,
    "fileSize" integer NOT NULL,
    note character varying(255),
    "petName" character varying(255) NOT NULL,
    "readyAt" timestamp(6) with time zone,
    seq integer NOT NULL,
    "staffNote" character varying(255),
    status character varying(255) NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL,
    CONSTRAINT "PrescriptionRequest_status_check" CHECK (((status)::text = ANY ((ARRAY['RECEIVED'::character varying, 'IN_REVIEW'::character varying, 'NEEDS_INFO'::character varying, 'READY_FOR_PICKUP'::character varying, 'COLLECTED'::character varying, 'REJECTED'::character varying])::text[])))
);



CREATE SEQUENCE IF NOT EXISTS public."PrescriptionRequest_seq_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;



ALTER SEQUENCE public."PrescriptionRequest_seq_seq" OWNED BY public."PrescriptionRequest".seq;



CREATE TABLE IF NOT EXISTS public."Product" (
    id character varying(255) NOT NULL PRIMARY KEY,
    seq integer NOT NULL,
    slug character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    brand character varying(255) NOT NULL,
    pet character varying(255) NOT NULL,
    "categoryId" character varying(255) NOT NULL,
    status character varying(255) DEFAULT 'ACTIVE'::text NOT NULL,
    description text DEFAULT ''::text NOT NULL,
    highlights text[] DEFAULT '{}'::text[],
    specs jsonb DEFAULT '[]'::jsonb,
    badge character varying(255),
    tags text[] DEFAULT '{}'::text[],
    "lifeStage" character varying(255),
    "breedSize" character varying(255),
    diet character varying(255),
    flavour character varying(255),
    options jsonb DEFAULT '[]'::jsonb,
    "videoUrl" character varying(255),
    hsn character varying(255),
    "gstRate" integer DEFAULT 18 NOT NULL,
    "artKind" character varying(255) DEFAULT 'bag'::text NOT NULL,
    tint character varying(255) DEFAULT '#f3ece1'::text NOT NULL,
    rating double precision DEFAULT 0.0 NOT NULL,
    "reviewCount" integer DEFAULT 0 NOT NULL,
    "minPrice" integer DEFAULT 0 NOT NULL,
    "maxDiscount" integer DEFAULT 0 NOT NULL,
    "createdAt" timestamp with time zone DEFAULT now() NOT NULL,
    "updatedAt" timestamp with time zone DEFAULT now() NOT NULL
);



CREATE TABLE IF NOT EXISTS public."ProductImage" (
    id character varying(255) NOT NULL PRIMARY KEY,
    alt character varying(255) NOT NULL,
    key character varying(255),
    "productId" character varying(255) NOT NULL,
    "sortOrder" integer NOT NULL,
    url character varying(255) NOT NULL
);



CREATE SEQUENCE IF NOT EXISTS public."Product_seq_seq"
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;



ALTER SEQUENCE public."Product_seq_seq" OWNED BY public."Product".seq;



CREATE TABLE IF NOT EXISTS public."Review" (
    id character varying(255) NOT NULL PRIMARY KEY,
    body text NOT NULL,
    "createdAt" timestamp(6) with time zone NOT NULL,
    "customerId" character varying(255) NOT NULL,
    "productId" character varying(255) NOT NULL,
    rating integer NOT NULL,
    status character varying(255) NOT NULL,
    title character varying(255) NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL,
    verified boolean NOT NULL,
    CONSTRAINT "Review_status_check" CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."Setting" (
    key character varying(255) NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL,
    "updatedBy" character varying(255),
    value jsonb NOT NULL
);



CREATE TABLE IF NOT EXISTS public."StockMovement" (
    id character varying(255) NOT NULL PRIMARY KEY,
    actor character varying(255),
    balance integer NOT NULL,
    "createdAt" timestamp(6) with time zone NOT NULL,
    delta integer NOT NULL,
    note character varying(255),
    reason character varying(255) NOT NULL,
    "variantId" character varying(255) NOT NULL,
    CONSTRAINT "StockMovement_reason_check" CHECK (((reason)::text = ANY ((ARRAY['RESTOCK'::character varying, 'ADJUST'::character varying, 'ORDER'::character varying, 'CANCEL'::character varying, 'IMPORT'::character varying, 'EDIT'::character varying])::text[])))
);



CREATE TABLE IF NOT EXISTS public."Variant" (
    id character varying(255) NOT NULL PRIMARY KEY,
    barcode character varying(255),
    "createdAt" timestamp(6) with time zone NOT NULL,
    grams integer,
    "imageUrl" character varying(255),
    images jsonb,
    "isActive" boolean NOT NULL,
    label character varying(255) NOT NULL,
    location character varying(255),
    "lowStockAt" integer NOT NULL,
    mrp integer NOT NULL,
    options jsonb,
    price integer NOT NULL,
    "productId" character varying(255) NOT NULL,
    sku character varying(255),
    "sortOrder" integer NOT NULL,
    stock integer NOT NULL,
    "updatedAt" timestamp(6) with time zone NOT NULL
);



CREATE TABLE IF NOT EXISTS public."WishlistItem" (
    "customerId" character varying(255) NOT NULL,
    "productId" character varying(255) NOT NULL,
    "createdAt" timestamp(6) with time zone NOT NULL
);



ALTER TABLE ONLY public."AppointmentRequest" ALTER COLUMN seq SET DEFAULT nextval('public."AppointmentRequest_seq_seq"'::regclass);



ALTER TABLE ONLY public."Order" ALTER COLUMN seq SET DEFAULT nextval('public."Order_seq_seq"'::regclass);



ALTER TABLE ONLY public."PrescriptionRequest" ALTER COLUMN seq SET DEFAULT nextval('public."PrescriptionRequest_seq_seq"'::regclass);



ALTER TABLE ONLY public."Product" ALTER COLUMN seq SET DEFAULT nextval('public."Product_seq_seq"'::regclass);






























































































































CREATE INDEX IF NOT EXISTS idx_address_customer ON public."Address" USING btree ("customerId");



CREATE INDEX IF NOT EXISTS idx_appt_customer ON public."AppointmentRequest" USING btree ("customerId");



CREATE INDEX IF NOT EXISTS idx_appt_status_created ON public."AppointmentRequest" USING btree (status, "createdAt");



CREATE INDEX IF NOT EXISTS idx_category_pet_sort ON public."Category" USING btree (pet, "sortOrder");



CREATE INDEX IF NOT EXISTS idx_order_customer_created ON public."Order" USING btree ("customerId", "createdAt");



CREATE INDEX IF NOT EXISTS idx_order_event_order ON public."OrderEvent" USING btree ("orderId", "createdAt");



CREATE INDEX IF NOT EXISTS idx_order_item_order ON public."OrderItem" USING btree ("orderId");



CREATE INDEX IF NOT EXISTS idx_order_status_created ON public."Order" USING btree (status, "createdAt");



CREATE INDEX IF NOT EXISTS idx_otp_phone_created ON public."OtpCode" USING btree (phone, "createdAt");



CREATE INDEX IF NOT EXISTS idx_pet_profile_customer ON public."PetProfile" USING btree ("customerId");



CREATE INDEX IF NOT EXISTS idx_point_customer_created ON public."PointTransaction" USING btree ("customerId", "createdAt");



CREATE INDEX IF NOT EXISTS idx_product_brand ON public."Product" USING btree (brand);



CREATE INDEX IF NOT EXISTS idx_product_category ON public."Product" USING btree ("categoryId");



CREATE INDEX IF NOT EXISTS idx_product_image_sort ON public."ProductImage" USING btree ("productId", "sortOrder");



CREATE INDEX IF NOT EXISTS idx_product_min_price ON public."Product" USING btree ("minPrice");



CREATE INDEX IF NOT EXISTS idx_product_status_pet ON public."Product" USING btree (status, pet);



CREATE INDEX IF NOT EXISTS idx_review_product_status ON public."Review" USING btree ("productId", status);



CREATE INDEX IF NOT EXISTS idx_rx_customer ON public."PrescriptionRequest" USING btree ("customerId");



CREATE INDEX IF NOT EXISTS idx_rx_status_created ON public."PrescriptionRequest" USING btree (status, "createdAt");



CREATE INDEX IF NOT EXISTS idx_stock_movement_variant ON public."StockMovement" USING btree ("variantId", "createdAt");



CREATE INDEX IF NOT EXISTS idx_variant_barcode ON public."Variant" USING btree (barcode);



CREATE INDEX IF NOT EXISTS idx_variant_product_sort ON public."Variant" USING btree ("productId", "sortOrder");































