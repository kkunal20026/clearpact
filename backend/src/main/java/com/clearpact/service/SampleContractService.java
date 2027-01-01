/**
 * @author Kumar.Kunal
 * File: SampleContractService.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.service;

import com.clearpact.dto.SampleContractDto;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SampleContractService {

    private static final Logger logger = LoggerFactory.getLogger(SampleContractService.class);

    private static final List<SampleContractDto> SAMPLES = List.of(
            new SampleContractDto(
                    "vendor-saas-msa",
                    "CloudVendor Pro — Master Services Agreement (SaaS)",
                    "Vendor SaaS MSA",
                    "A B2B software agreement containing classic auto-renewal, unilateral pricing, liability, and data-usage traps.",
                    """
                    1. Term and Automatic Renewal
                    This Agreement shall commence on the Effective Date and remain in effect for an initial term of twelve (12) months. Thereafter, this Agreement shall automatically renew for successive twenty-four (24) month periods unless Customer delivers written notice of non-renewal at least ninety (90) days prior to the end of the then-current term. Vendor has no obligation to send renewal reminders.

                    2. Fees and Price Adjustments
                    Customer shall pay all invoices within seven (7) calendar days of receipt. Overdue balances shall accrue interest at 4% per month. Vendor reserves the right to increase subscription fees at its sole discretion at any time upon fifteen (15) days email notice, without any percentage cap.

                    3. Limitation of Liability
                    In no event shall Vendor be liable for any direct, indirect, incidental, or consequential damages arising out of this Agreement, and Vendor's total aggregate liability shall not exceed one hundred dollars ($100). Customer agrees to assume unlimited liability for any breach of acceptable use or confidentiality obligations.

                    4. Customer Data and AI Model Training
                    Customer grants Vendor a perpetual, irrevocable, royalty-free, worldwide license to use, analyze, and retain all Customer Data—including uploaded documents and transaction logs—to train and improve Vendor's commercial machine learning models and share aggregated insights with third-party partners.

                    5. Termination and Suspension
                    Vendor may suspend or terminate this Agreement for convenience at any time upon forty-eight (48) hours notice without refund of prepaid fees. Customer may not terminate for convenience during any initial or renewal term, and early cancellation triggers immediate payment of 100% of remaining contract fees.
                    """
            ),
            new SampleContractDto(
                    "commercial-office-lease",
                    "Harbor Tower — Commercial Office Lease Agreement",
                    "Commercial Lease",
                    "A small-business office lease with aggressive rent escalation, broad indemnification, and asymmetric default remedies.",
                    """
                    1. Lease Term and Holdover
                    The initial lease term is thirty-six (36) months. If Tenant fails to provide written notice of intent to vacate at least one hundred twenty (120) days before expiration, the Lease automatically renews for an additional thirty-six (36) month term at Landlord's prevailing market rate.

                    2. Base Rent and Unilateral Escalation
                    Monthly Base Rent is $4,500 due on the first day of each month. Landlord may adjust Base Rent and Common Area Maintenance (CAM) charges at its sole discretion every six (6) months upon thirty (30) days written notice with no upper cap.

                    3. Indemnification and Waiver
                    Tenant shall indemnify, defend, and hold harmless Landlord from and against any and all claims, damages, or liabilities occurring in or around the Building, including claims caused by Landlord's own negligence or structural defects.

                    4. Governing Law and Dispute Resolution
                    Any dispute arising from this Lease shall be resolved exclusively by binding arbitration administered in a jurisdiction selected solely by Landlord. Tenant waives all rights to jury trial and agrees to pay all of Landlord's attorneys' fees regardless of the outcome.
                    """
            )
    );

    public List<SampleContractDto> listSamples() {
        logger.debug("Entering listSamples count={}", SAMPLES.size());
        return SAMPLES;
    }

    public Optional<SampleContractDto> findById(String sampleId) {
        logger.debug("Entering findById sampleId={}", sampleId);
        return SAMPLES.stream()
                .filter(sample -> sample.id().equalsIgnoreCase(sampleId))
                .findFirst();
    }
}
