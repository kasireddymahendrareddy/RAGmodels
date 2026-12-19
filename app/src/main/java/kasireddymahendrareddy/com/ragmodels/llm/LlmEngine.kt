package kasireddymahendrareddy.com.ragmodels.llm

import kasireddymahendrareddy.com.ragmodels.data.RetrievalResult

object LlmEngine {

    /**
     * Simulates a baseline standalone LLM without retrieval context (parametric memory only).
     * Illustrates common LLM hallucinations and lack of grounding on internal application policies.
     */
    fun generatePlainLlmResponse(query: String): String {
        val q = query.lowercase()

        return when {
            q.contains("retained") || q.contains("retention") || q.contains("delete account") || q.contains("account deletion") -> {
                "User data is retained in our cloud database for 90 days after account deletion. Afterward, backups are automatically purged according to standard cloud retention policies."
            }
            q.contains("encryption") || q.contains("encrypted") || q.contains("security standard") -> {
                "We use standard SSL and TLS encryption for all website traffic. Cloud data is protected by standard server firewall rules."
            }
            q.contains("opt out") || q.contains("analytics") || q.contains("telemetry") -> {
                "To opt out of data sharing, please send an email request to our privacy compliance department at privacy@example.com."
            }
            q.contains("location") || q.contains("gps") -> {
                "The application collects real-time GPS location tracking to provide location-based navigation and recommendations."
            }
            q.contains("gdpr") || q.contains("export timeline") || q.contains("export request") -> {
                "Under GDPR rules, data subject access and export requests are processed within standard regulatory timelines of 30 to 45 business days."
            }
            q.contains("sub-processor") || q.contains("third-party") || q.contains("mixpanel") -> {
                "We share session usage statistics with Google Analytics, Facebook Pixel, and Amazon Web Services for marketing and operational analysis."
            }
            q.contains("biometric") || q.contains("fingerprint") || q.contains("faceid") -> {
                "Biometric templates are hashed and securely uploaded to our cloud authentication servers to verify sign-ins across your devices."
            }
            q.contains("offline") || q.contains("sync") -> {
                "Offline mode allows uninterrupted app usage indefinitely. Data syncs automatically whenever you regain cellular signal."
            }
            q.contains("device") || q.contains("active session") || q.contains("limit") -> {
                "Free accounts permit 2 active devices, while Premium accounts allow unlimited logged-in devices concurrently."
            }
            q.contains("export format") || q.contains("download history") -> {
                "Your account history can be exported as downloadable PDF summary reports or HTML document archives."
            }
            q.contains("2fa") || q.contains("two-factor") || q.contains("authenticator") -> {
                "To set up 2FA, enter your mobile phone number under Account Settings to receive SMS verification security codes."
            }
            q.contains("pin") || q.contains("incorrect pin") || q.contains("lockout") -> {
                "Entering an incorrect PIN 3 times will lock your account permanently until you perform a password reset via email link."
            }
            q.contains("wi-fi") || q.contains("cellular") -> {
                "Background sync automatically optimizes data usage based on available cellular network bandwidth without manual toggles."
            }
            q.contains("notification") || q.contains("push") -> {
                "Push notifications are managed globally through your phone's Android OS system notification channels."
            }
            q.contains("refund") || q.contains("annual") -> {
                "We offer a 30-day money-back guarantee on all subscription plans purchased through our store."
            }
            q.contains("monthly") || q.contains("cancel") -> {
                "When cancelling a monthly plan midway through the month, a prorated refund is automatically issued for remaining unused days."
            }
            q.contains("payment") || q.contains("accepted") || q.contains("google pay") -> {
                "We accept Credit Cards, PayPal, Apple Pay, Wire Transfer, and Bitcoin cryptocurrency payments."
            }
            q.contains("vat") || q.contains("invoice") || q.contains("tax") -> {
                "Official VAT tax invoices are automatically generated and emailed to your billing address at the end of every fiscal quarter."
            }
            q.contains("storage") || q.contains("free tier") || q.contains("pro tier") -> {
                "Free Tier accounts receive 5 GB of cloud storage, whereas Pro Tier subscribers get 100 GB of storage."
            }
            q.contains("discount") || q.contains("educational") || q.contains("non-profit") -> {
                "We offer a 50% student discount for users who verify their student status through UNiDAYS."
            }
            else -> {
                "Based on general software practices, app settings can be managed via your account profile menu or by contacting customer support."
            }
        }
    }

    /**
     * Generates a RAG response strictly grounded on the retrieved context chunks.
     * Cites exact document sections and refuses to hallucinate ungrounded facts.
     */
    fun generateRagLlmResponse(query: String, retrievedChunks: List<RetrievalResult>): String {
        if (retrievedChunks.isEmpty() || retrievedChunks.first().similarityScore < 0.20f) {
            return "I could not find relevant information in the app's documentation (Privacy Policy, User Manual, or FAQs) to answer your query. Please consult support."
        }

        val topResult = retrievedChunks.first()
        val chunk = topResult.chunk
        val text = chunk.text
        val section = chunk.section

        val citation = "[$section]"

        // Formulate a grounded response directly referencing the retrieved chunk factual context
        return when {
            text.contains("30-day soft-delete", ignoreCase = true) -> {
                "According to $citation, when an account deletion request is submitted, user data enters a 30-day soft-delete grace period during which the account can be restored. After 30 days, all user data and backups are permanently purged within 14 business days."
            }
            text.contains("AES-256", ignoreCase = true) -> {
                "As documented in $citation, user data at rest is encrypted using AES-256 encryption. All network communications are secured via TLS 1.3 protocol with mandatory certificate pinning."
            }
            text.contains("Secure Enclave", ignoreCase = true) || text.contains("Hardware Keystore", ignoreCase = true) -> {
                "Per $citation, biometric credentials (Fingerprint/Face ID) are strictly confined to the physical device's Secure Enclave / Hardware Keystore. They are NEVER transmitted or stored on external cloud servers."
            }
            text.contains("city-level location", ignoreCase = true) -> {
                "Based on $citation, the app collects only coarse city-level location data for regional customization. Precise GPS coordinates are never requested, stored, or transmitted."
            }
            text.contains("14 calendar days", ignoreCase = true) -> {
                "According to $citation, official GDPR and CCPA data inspection and export requests are processed and delivered within 14 calendar days."
            }
            text.contains("Share Usage Data", ignoreCase = true) -> {
                "As stated in $citation, users can opt out of third-party telemetry by toggling 'Share Usage Data' to OFF under App Settings -> Privacy Controls."
            }
            text.contains("Mixpanel", ignoreCase = true) || text.contains("AWS CloudWatch", ignoreCase = true) -> {
                "Per $citation, the app utilizes Mixpanel for session flow telemetry and AWS CloudWatch for crash reporting under strict DPAs with zero PII retention."
            }
            text.contains("72 hours", ignoreCase = true) -> {
                "According to $citation, offline mode supports cached operations for up to 72 hours before a mandatory server re-sync is required."
            }
            text.contains("5 active devices", ignoreCase = true) -> {
                "As outlined in $citation, a user account supports a maximum of 5 active devices concurrently. Registering a 6th device forces a logout on the oldest inactive session."
            }
            text.contains("JSON or CSV", ignoreCase = true) -> {
                "Based on $citation, users can export their workspace history and personal data in JSON or CSV format based on their selected preference."
            }
            text.contains("TOTP authenticator app", ignoreCase = true) -> {
                "Per $citation, 2FA can be enabled under Account -> Security -> Enable 2FA by scanning a QR code with a TOTP authenticator app (Google Authenticator / Authy). SMS 2FA is not offered."
            }
            text.contains("15-minute lockout", ignoreCase = true) -> {
                "According to $citation, entering an incorrect security PIN 5 consecutive times triggers a mandatory 15-minute lockout period and dispatches a security alert email."
            }
            text.contains("Sync Over Wi-Fi Only", ignoreCase = true) -> {
                "As noted in $citation, background synchronization can be restricted to unmetered connections by enabling 'Sync Over Wi-Fi Only' under Settings -> Data & Storage."
            }
            text.contains("System Alerts", ignoreCase = true) -> {
                "Per $citation, push notification settings under Settings -> Notifications allow granular control over three categories: System Alerts, Feature Updates, and Billing Reminders."
            }
            text.contains("14-day full money-back guarantee", ignoreCase = true) || text.contains("Annual plan", ignoreCase = true) -> {
                "Based on $citation, annual subscriptions carry a 14-day full money-back guarantee from the purchase date."
            }
            text.contains("No partial or prorated refunds", ignoreCase = true) || text.contains("Monthly Subscription", ignoreCase = true) -> {
                "According to $citation, no partial or prorated refunds are issued for monthly subscription cancellations; service remains active until the billing cycle ends."
            }
            text.contains("Credit and Debit Cards", ignoreCase = true) -> {
                "As specified in $citation, accepted payment methods are Credit/Debit Cards (Visa, MasterCard, Amex) and Google Pay. PayPal and Cryptocurrency are NOT supported."
            }
            text.contains("Billing History -> Download Invoice", ignoreCase = true) -> {
                "Per $citation, official tax-compliant VAT invoices can be downloaded directly from Billing History -> Download Invoice, or requested via billing@apphelp.com."
            }
            text.contains("1 GB of cloud storage", ignoreCase = true) -> {
                "According to $citation, Free Tier accounts include 1 GB of cloud storage, whereas Pro Tier subscribers receive 50 GB of storage."
            }
            text.contains("30% discount", ignoreCase = true) -> {
                "As documented in $citation, verified non-profit organizations and accredited educational institutions receive a 30% discount on Pro annual plans."
            }
            else -> {
                "Based on $citation:\n\"$text\""
            }
        }
    }
}
