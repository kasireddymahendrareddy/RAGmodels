package kasireddymahendrareddy.com.ragmodels.data

object DocumentRepository {

    fun getDocuments(): List<AppDocument> = listOf(
        AppDocument(
            id = "doc_privacy_policy",
            title = "Privacy Policy & Data Security",
            category = "Privacy Policy",
            content = """
                [Privacy Policy §1.1 Overview]
                This Privacy Policy explains how our mobile application collects, uses, and safeguards user data. We prioritize user privacy and commit to transparent data processing practices in full compliance with global privacy regulations including GDPR and CCPA.

                [Privacy Policy §2.3 Data Encryption Standards]
                All user data saved on local storage is encrypted using industry-standard AES-256 encryption at rest. All network communications between the mobile application and backend services are secured using TLS 1.3 protocol with mandatory certificate pinning to prevent man-in-the-middle attacks.

                [Privacy Policy §2.5 Biometric Authentication Credentials]
                Biometric credentials such as Fingerprint, Touch ID, or Face ID templates are strictly confined to the physical device's Secure Enclave or Android Hardware Keystore. Biometric templates are never converted to raw images and are NEVER transmitted or stored on external cloud servers under any circumstances.

                [Privacy Policy §3.1 Location Data Collection]
                The mobile application collects only coarse city-level location data for regional customization. Precise GPS location coordinates are never requested, stored, or transmitted. Location processing occurs exclusively on-device.

                [Privacy Policy §4.1 Account Deletion and Data Retention]
                When a user requests account deletion, all personal records enter a 30-day soft-delete grace period during which the account can be restored. Following the 30-day grace period, all user data, backups, and media are permanently purged from all database servers within 14 business days.

                [Privacy Policy §5.2 Third-Party Analytics Opt-Out]
                Users can opt out of third-party telemetry and usage data analytics at any time by toggling 'Share Usage Data' to OFF under App Settings -> Privacy Controls. Once toggled off, no operational metrics or session logs are sent to analytics partners.

                [Privacy Policy §5.4 Sub-Processors and Data Partners]
                The application utilizes two third-party sub-processors: Mixpanel for anonymized session flow telemetry and AWS CloudWatch for crash telemetry. Both sub-processors operate under strict Data Processing Addendums (DPAs) with zero PII retention guarantees.

                [Privacy Policy §6.4 GDPR Rights and Data Export Timelines]
                Under GDPR and CCPA regulations, users hold the right to inspect and request a full export of their stored personal data. All official data export requests submitted through privacy support are processed and delivered within 14 calendar days.
            """.trimIndent()
        ),
        AppDocument(
            id = "doc_user_manual",
            title = "User Manual & Feature Guide",
            category = "User Manual",
            content = """
                [User Manual §1.4 Offline Access and Synchronization]
                The application supports full offline functionality for local drafting and document reading. Offline mode supports cached operations for up to 72 hours before a mandatory server re-sync is required to verify security tokens and update remote records.

                [User Manual §2.1 Two-Factor Authentication Setup]
                To enable Two-Factor Authentication (2FA), navigate to Account -> Security -> Enable 2FA. Scan the presented QR code using a Time-based One-Time Password (TOTP) authenticator app such as Google Authenticator or Authy. SMS-based 2FA is intentionally not offered for security reasons.

                [User Manual §2.2 Device Limits and Active Sessions]
                A single user account supports a maximum of 5 active devices concurrently. Registering a 6th active device will automatically trigger a force logout on the oldest inactive device session to maintain security boundaries.

                [User Manual §2.4 Incorrect PIN Security Lockout]
                If an incorrect security PIN is entered 5 consecutive times on the app unlock screen, the application enforces a mandatory 15-minute lockout period. Concurrently, an automated security alert email is dispatched to the registered account holder.

                [User Manual §3.5 Data Export Formats]
                Users can export their complete workspace history, saved notes, and activity logs at any time. The export engine generates downloadable archive bundles in JSON or CSV format based on user preference selected during export request.

                [User Manual §4.1 Push Notification Settings]
                Notification preferences can be granularly controlled by going to Settings -> Notifications. Users can individually toggle three distinct notification channels: System Alerts, Feature Updates, and Billing Reminders.

                [User Manual §4.3 Wi-Fi Only Background Synchronization]
                To save mobile cellular data, users can limit background synchronization to unmetered connections by turning ON 'Sync Over Wi-Fi Only' under Settings -> Data & Storage.
            """.trimIndent()
        ),
        AppDocument(
            id = "doc_billing_faqs",
            title = "Billing, Subscriptions & FAQs",
            category = "Billing & FAQs",
            content = """
                [Billing FAQ §1.2 Annual Plan Refund Policy]
                Annual subscription purchases are covered by a 14-day full money-back guarantee starting from the purchase timestamp. If a refund is requested within 14 days of subscribing, the full purchase amount is returned to the original payment method.

                [Billing FAQ §1.3 Monthly Subscription Cancellation Policy]
                Monthly subscriptions can be cancelled at any time. However, no partial or prorated refunds are issued for monthly plans; full account access and premium features remain active until the end of the current billing cycle.

                [Billing FAQ §2.1 Accepted Payment Methods]
                We accept major Credit and Debit Cards (Visa, MasterCard, American Express) and Google Pay for subscription payments. PayPal, direct bank transfers, and Cryptocurrency payments are currently NOT supported.

                [Billing FAQ §2.4 VAT Invoices and Tax Documentation]
                Team and Business account administrators can generate and download official tax-compliant VAT invoices directly by visiting Billing History -> Download Invoice in the web dashboard, or by contacting billing@apphelp.com.

                [Billing FAQ §3.1 Cloud Storage Tier Limits]
                Free Tier accounts include 1 GB of cloud storage space for attachments and sync files. Pro Tier subscribers receive an upgraded storage quota of 50 GB of cloud storage.

                [Billing FAQ §3.4 Educational and Non-Profit Discounts]
                We offer a 30% discount on Pro annual plans for verified non-profit organizations and accredited educational institutions. Verification proof (e.g. 501c3 documentation or .edu email domain) must be submitted to support.
            """.trimIndent()
        )
    )
}
