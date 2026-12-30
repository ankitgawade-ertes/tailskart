package com.tailskart.shared.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import java.util.Arrays;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "tailskart")
public class TailskartProperties {
    private String nodeEnv = "development";
    private String corsOrigins = "http://localhost:3000,http://localhost:3001";
    private String cookieDomain = "";
    private String jwtSecret;
    private String adminJwtSecret;
    private String otpProvider = "console";
    private int otpTtlSeconds = 300;
    private int otpMaxPerHour = 5;
    private String paymentProvider = "mock";
    private String razorpayKeyId = "";
    private String razorpayKeySecret = "";
    private String razorpayWebhookSecret = "";
    private int pendingPaymentTtlMinutes = 30;
    private String storageDriver = "local";
    private String publicApiUrl = "http://localhost:4000";
    private String s3Bucket = "";
    private String privateS3Bucket = "";
    private String careBranches = "Pune — Baner";
    private String mediaCdnUrl = "";
    private String awsRegion = "ap-south-1";
    private int freeShippingMin = 49900;
    private int shippingFee = 4900;
    private int expressFee = 4900;
    private int codMin = 29900;
    private int codMax = 500000;
    private String sameDayPrefixes = "560";
    private boolean codEnabled = true;

    public boolean isProd() { return "production".equalsIgnoreCase(nodeEnv); }
    public boolean isTest() { return "test".equalsIgnoreCase(nodeEnv); }
    public List<String> getCorsOriginList() {
        return Arrays.stream(corsOrigins.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
    public List<String> getCareBranchList() {
        return Arrays.stream(careBranches.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
    public List<String> getSameDayPrefixList() {
        return Arrays.stream(sameDayPrefixes.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public String getNodeEnv() { return nodeEnv; }
    public void setNodeEnv(String nodeEnv) { this.nodeEnv = nodeEnv; }
    public String getCorsOrigins() { return corsOrigins; }
    public void setCorsOrigins(String corsOrigins) { this.corsOrigins = corsOrigins; }
    public String getCookieDomain() { return cookieDomain; }
    public void setCookieDomain(String cookieDomain) { this.cookieDomain = cookieDomain; }
    public String getJwtSecret() { return jwtSecret; }
    public void setJwtSecret(String jwtSecret) { this.jwtSecret = jwtSecret; }
    public String getAdminJwtSecret() { return adminJwtSecret; }
    public void setAdminJwtSecret(String adminJwtSecret) { this.adminJwtSecret = adminJwtSecret; }
    public String getOtpProvider() { return otpProvider; }
    public void setOtpProvider(String otpProvider) { this.otpProvider = otpProvider; }
    public int getOtpTtlSeconds() { return otpTtlSeconds; }
    public void setOtpTtlSeconds(int otpTtlSeconds) { this.otpTtlSeconds = otpTtlSeconds; }
    public int getOtpMaxPerHour() { return otpMaxPerHour; }
    public void setOtpMaxPerHour(int otpMaxPerHour) { this.otpMaxPerHour = otpMaxPerHour; }
    public String getPaymentProvider() { return paymentProvider; }
    public void setPaymentProvider(String paymentProvider) { this.paymentProvider = paymentProvider; }
    public String getRazorpayKeyId() { return razorpayKeyId; }
    public void setRazorpayKeyId(String razorpayKeyId) { this.razorpayKeyId = razorpayKeyId; }
    public String getRazorpayKeySecret() { return razorpayKeySecret; }
    public void setRazorpayKeySecret(String razorpayKeySecret) { this.razorpayKeySecret = razorpayKeySecret; }
    public String getRazorpayWebhookSecret() { return razorpayWebhookSecret; }
    public void setRazorpayWebhookSecret(String razorpayWebhookSecret) { this.razorpayWebhookSecret = razorpayWebhookSecret; }
    public int getPendingPaymentTtlMinutes() { return pendingPaymentTtlMinutes; }
    public void setPendingPaymentTtlMinutes(int pendingPaymentTtlMinutes) { this.pendingPaymentTtlMinutes = pendingPaymentTtlMinutes; }
    public String getStorageDriver() { return storageDriver; }
    public void setStorageDriver(String storageDriver) { this.storageDriver = storageDriver; }
    public String getPublicApiUrl() { return publicApiUrl; }
    public void setPublicApiUrl(String publicApiUrl) { this.publicApiUrl = publicApiUrl; }
    public String getS3Bucket() { return s3Bucket; }
    public void setS3Bucket(String s3Bucket) { this.s3Bucket = s3Bucket; }
    public String getPrivateS3Bucket() { return privateS3Bucket; }
    public void setPrivateS3Bucket(String privateS3Bucket) { this.privateS3Bucket = privateS3Bucket; }
    public String getCareBranches() { return careBranches; }
    public void setCareBranches(String careBranches) { this.careBranches = careBranches; }
    public String getMediaCdnUrl() { return mediaCdnUrl; }
    public void setMediaCdnUrl(String mediaCdnUrl) { this.mediaCdnUrl = mediaCdnUrl; }
    public String getAwsRegion() { return awsRegion; }
    public void setAwsRegion(String awsRegion) { this.awsRegion = awsRegion; }
    public int getFreeShippingMin() { return freeShippingMin; }
    public void setFreeShippingMin(int freeShippingMin) { this.freeShippingMin = freeShippingMin; }
    public int getShippingFee() { return shippingFee; }
    public void setShippingFee(int shippingFee) { this.shippingFee = shippingFee; }
    public int getExpressFee() { return expressFee; }
    public void setExpressFee(int expressFee) { this.expressFee = expressFee; }
    public int getCodMin() { return codMin; }
    public void setCodMin(int codMin) { this.codMin = codMin; }
    public int getCodMax() { return codMax; }
    public void setCodMax(int codMax) { this.codMax = codMax; }
    public String getSameDayPrefixes() { return sameDayPrefixes; }
    public void setSameDayPrefixes(String sameDayPrefixes) { this.sameDayPrefixes = sameDayPrefixes; }
    public boolean isCodEnabled() { return codEnabled; }
    public void setCodEnabled(boolean codEnabled) { this.codEnabled = codEnabled; }
}
