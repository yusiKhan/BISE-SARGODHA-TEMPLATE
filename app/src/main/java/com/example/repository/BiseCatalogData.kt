package com.example.repository

import com.example.models.BoardNotice
import com.example.models.BoardServiceItem
import com.example.models.DownloadCatalogItem
import com.example.models.DownloadCategory
import com.example.models.EducationalLinkItem
import com.example.models.FaqItem
import com.example.models.NoticeCategory
import com.example.models.PressReleaseItem
import com.example.models.ServiceCategoryGroup
import com.example.models.SocialLinkItem

object BiseCatalogData {
    const val OFFICIAL_WEBSITE = "https://www.bisesargodha.edu.pk/"
    const val OFFICIAL_RESULTS_PORTAL = "https://results.bisesargodha.edu.pk/"
    const val OFFICIAL_FORMS_PORTAL = "https://forms.bisesargodha.edu.pk/"

    const val CONTACT_ADDRESS = "Near 49-Tail, Faisalabad Road, Sargodha, Punjab, Pakistan."
    const val CONTACT_PHONE = "048-3250041-42"
    const val CONTACT_EMAIL = "it.bise@gmail.com"

    val chairmanHeading = "Message from the Chairman"
    val chairmanDesignation = "Chairman, Board of Intermediate & Secondary Education, Sargodha"
    val chairmanPreview =
        "BISE Sargodha is committed to transparent, merit-based examinations and accessible digital e-services for students, parents, and institutions across Sargodha, Khushab, Mianwali, and Bhakkar."
    val chairmanFullMessage =
        "The Board of Intermediate and Secondary Education, Sargodha continues to modernize examination conduct, digital registration, online result dissemination, and transparent document verification across its jurisdiction (Sargodha, Khushab, Mianwali, and Bhakkar districts).\n\n" +
            "Through official online portals, students and affiliated institutions can access examination schedules, roll number slips, rechecking applications, migration/NOC requests, and IBCC-aligned document verification without unnecessary travel.\n\n" +
            "All official examination results, challans, and application statuses are issued exclusively through the board's verified portals at bisesargodha.edu.pk, results.bisesargodha.edu.pk, and forms.bisesargodha.edu.pk."

    val tickerAnnouncements = listOf(
        "Official Results Portal: results.bisesargodha.edu.pk — Check SSC & HSSC Annual / Second Annual Results",
        "Online E-Services & Verification: forms.bisesargodha.edu.pk",
        "Board Helpline: 048-3250041-42 | Email: it.bise@gmail.com",
        "Jurisdiction: Sargodha, Khushab, Mianwali & Bhakkar Districts"
    )

    val baselineNotices: List<BoardNotice> = listOf(
        BoardNotice(
            id = "bise_notice_results_portal",
            title = "SSC & HSSC Examination Results Portal (Annual & Second Annual)",
            category = NoticeCategory.RESULTS,
            publishedDate = "Official Portal",
            year = "2026",
            summary = "Access published Matric (9th/10th) and Intermediate (11th/12th) results directly via the official BISE Sargodha Results Portal.",
            portalUrl = OFFICIAL_RESULTS_PORTAL,
            isNewItem = true
        ),
        BoardNotice(
            id = "bise_notice_admissions",
            title = "Online Admission & Registration Portal for Regular & Private Candidates",
            category = NoticeCategory.ADMISSIONS,
            publishedDate = "Official Portal",
            year = "2026",
            summary = "Submit SSC and HSSC online admission forms, generate official bank challans, and review schedule instructions.",
            portalUrl = OFFICIAL_FORMS_PORTAL,
            isNewItem = true
        ),
        BoardNotice(
            id = "bise_notice_datesheets",
            title = "Examination Date Sheets & Schedules Directory",
            category = NoticeCategory.DATE_SHEETS,
            publishedDate = "Official Website",
            year = "2026",
            summary = "Check official SSC Part-I/II and HSSC Part-I/II written and practical examination date sheets published by BISE Sargodha.",
            portalUrl = OFFICIAL_WEBSITE,
            isNewItem = true
        ),
        BoardNotice(
            id = "bise_notice_roll_slips",
            title = "SSC & HSSC Roll Number Slips Download Portal",
            category = NoticeCategory.ROLL_SLIPS,
            publishedDate = "Official Portal",
            year = "2026",
            summary = "Regular institutions and private candidates can download official examination roll number slips and hall instructions.",
            portalUrl = OFFICIAL_FORMS_PORTAL
        ),
        BoardNotice(
            id = "bise_notice_notifications",
            title = "Examination Notifications & Conduct Instructions",
            category = NoticeCategory.EXAM_NOTIFICATIONS,
            publishedDate = "Official Website",
            year = "2026",
            summary = "Official circulars regarding examination centers, supervisory staff duties, and candidate guidelines.",
            portalUrl = OFFICIAL_WEBSITE
        ),
        BoardNotice(
            id = "bise_notice_press_releases",
            title = "Official Press Releases & Position Holder Updates",
            category = NoticeCategory.PRESS_RELEASES,
            publishedDate = "Official Website",
            year = "2026",
            summary = "Read official announcements from the Public Relations and Controller of Examinations offices.",
            portalUrl = OFFICIAL_WEBSITE
        ),
        BoardNotice(
            id = "bise_notice_tenders",
            title = "Board Tenders & Procurement Notices",
            category = NoticeCategory.TENDERS,
            publishedDate = "Official Website",
            year = "2026",
            summary = "View official procurement tenders and public bid invitations published by BISE Sargodha.",
            portalUrl = OFFICIAL_WEBSITE
        ),
        BoardNotice(
            id = "bise_notice_general",
            title = "Downloads, Fee Schedules & Affiliation Notices",
            category = NoticeCategory.GENERAL,
            publishedDate = "Official Website",
            year = "2026",
            summary = "Official forms, fee notifications, and institutional affiliation guidelines.",
            portalUrl = OFFICIAL_WEBSITE
        )
    )

    val pressReleases: List<PressReleaseItem> = listOf(
        PressReleaseItem(
            id = "pr_results_portal",
            title = "Official BISE Sargodha Results & Gazette Portal",
            publishedDate = "Official Portal",
            category = "Examination Updates",
            summary = "Students can verify SSC and HSSC examination results directly on results.bisesargodha.edu.pk.",
            fullBody = "All official SSC (Part-I & Part-II) and HSSC (Part-I & Part-II) Annual and Second Annual examination results, along with official gazettes, are published exclusively through BISE Sargodha's official results portal at results.bisesargodha.edu.pk. Tap below to open the live portal.",
            sourceUrl = OFFICIAL_RESULTS_PORTAL,
            mediaType = "Examination Updates"
        ),
        PressReleaseItem(
            id = "pr_online_services",
            title = "Digital E-Services: Verification, Migration, Rechecking & Corrections",
            publishedDate = "Official Portal",
            category = "Board Events",
            summary = "Online application workflows for IBCC verification, NOC, duplicate certificates, and corrections.",
            fullBody = "BISE Sargodha provides streamlined online forms for document verification (Abroad/IBCC, Personal Within Pakistan, Departmental), paper rechecking, migration/NOC, duplicate result cards, and student record corrections through forms.bisesargodha.edu.pk.",
            sourceUrl = OFFICIAL_FORMS_PORTAL,
            mediaType = "Press Release"
        ),
        PressReleaseItem(
            id = "pr_position_holders",
            title = "Position Holders & Annual Examination Highlights",
            publishedDate = "Official Website",
            category = "Position Holder Announcements",
            summary = "Official merit lists, topper announcements, and Chairman prize distribution updates on bisesargodha.edu.pk.",
            fullBody = "Official announcements of top position holders in SSC and HSSC Annual Examinations, press briefings, and Chairman activities are published on the official BISE Sargodha website.",
            sourceUrl = OFFICIAL_WEBSITE,
            mediaType = "Position Holders"
        ),
        PressReleaseItem(
            id = "pr_campus_media",
            title = "Official Media, Events & Board Gallery",
            publishedDate = "Official Website",
            category = "Photo & Video Gallery",
            summary = "Browse official board event coverage, examination monitoring updates, and official social channels.",
            fullBody = "Stay connected with official board events, examination hall monitoring briefings, and official media releases via bisesargodha.edu.pk and BISE Sargodha's verified YouTube and Facebook channels.",
            sourceUrl = OFFICIAL_WEBSITE,
            mediaType = "Media Gallery"
        )
    )

    val serviceCategories: List<ServiceCategoryGroup> = listOf(
        ServiceCategoryGroup(
            id = "cat_a",
            code = "A",
            title = "Registration",
            subtitle = "Student registration, corrections, cancellation & group changes",
            services = listOf(
                svc("reg_student", "A", "Student Registration", "New SSC & HSSC student enrollment with BISE Sargodha.", "Mandatory enrollment for regular/private candidates appearing in board examinations.", "Students enrolled in affiliated schools/colleges or eligible private candidates.", listOf("B-Form / CNIC", "Previous passed result card", "Institution forwarding (for regular)", "Passport-size photographs")),
                svc("reg_ssc", "A", "SSC Registration", "9th class registration through affiliated institutions.", "Registers Class 9 students for the SSC examination cycle.", "9th class students enrolled in recognized secondary schools.", listOf("Middle/8th school leaving certificate", "Student B-Form & Father CNIC", "School registration return")),
                svc("reg_hssc", "A", "HSSC Registration", "11th class registration for Intermediate programs.", "Registers Class 11 students across Pre-Medical, Pre-Engineering, ICS, I.Com, and Humanities.", "Matriculation pass candidates admitted in affiliated colleges.", listOf("SSC Result Card / Sanad", "Migration Certificate / NOC (if from another board)", "Student CNIC / B-Form")),
                svc("reg_correction", "A", "Registration Data Correction", "Rectify clerical errors in registration particulars.", "Corrects spelling, date of birth, or parent details on board registration records.", "Registered SSC/HSSC candidates with supporting school/NADRA proof.", listOf("Original Registration Card", "NADRA B-Form / Birth Certificate", "Head of Institution endorsement"), supportsToggle = true),
                svc("reg_cancel", "A", "Registration Cancellation", "Cancel an existing SSC or HSSC registration.", "Required when discontinuing or re-enrolling under a fresh board registration.", "Candidates seeking formal cancellation before admission.", listOf("Original Registration Card", "Written application & institution NOC", "Prescribed cancellation fee challan")),
                svc("reg_group_change", "A", "Group / Subject Change", "Update study group or elective subjects.", "Allows switching academic group or subjects within board deadlines.", "Registered candidates within notified schedule window.", listOf("Registration Card copy", "Principal recommendation letter", "Subject change fee challan"))
            )
        ),
        ServiceCategoryGroup(
            id = "cat_b",
            code = "B",
            title = "Online Admissions",
            subtitle = "SSC, HSSC, regular & private admission forms and schedules",
            services = listOf(
                svc("adm_ssc", "B", "SSC Admission", "Submit 9th/10th Annual or Second Annual admission form.", "Enrolls eligible candidates for Matriculation examinations.", "Registered SSC Part-I/II regular and private candidates.", listOf("Registration Number", "Paid Bank Challan", "Photocopy of B-Form")),
                svc("adm_hssc", "B", "HSSC Admission", "Submit 11th/12th Annual or Second Annual admission form.", "Enrolls eligible candidates for Intermediate examinations.", "Registered HSSC Part-I/II regular and private candidates.", listOf("SSC Certificate", "HSSC Registration Number", "Paid Admission Challan")),
                svc("adm_private", "B", "Private Candidate Admission", "Apply independently for eligible humanities/private subjects.", "Enables non-institutional candidates to sit in BISE Sargodha exams.", "Eligible candidates residing in Sargodha, Khushab, Mianwali, or Bhakkar.", listOf("CNIC / B-Form", "Previous Result Card", "Attested Admission Form & Challan")),
                svc("adm_regular", "B", "Regular Candidate Admission", "Institutional admission portal for affiliated schools & colleges.", "Processes batch admissions submitted by recognized institutions.", "Regular students via institutional portal login.", listOf("Institution Code", "Registration Returns", "Consolidated Fee Challan")),
                svc("adm_schedule", "B", "Admission Schedule", "Check single, double, and triple fee deadlines.", "Displays official admission submission windows notified by the board.", "All SSC/HSSC regular and private applicants.", listOf("Check official notification dates on bisesargodha.edu.pk"), portalUrl = OFFICIAL_WEBSITE),
                svc("adm_instructions", "B", "Admission Instructions", "Official rules for filling admission forms accurately.", "Prevents rejection due to incorrect subjects, photo specs, or challan mismatches.", "All examination candidates.", listOf("Read subject combinations and photo attestation rules"), portalUrl = OFFICIAL_WEBSITE),
                svc("adm_fee", "B", "Admission Fee Information", "Official fee structure and challan rules.", "Check official challan rates directly on forms.bisesargodha.edu.pk before payment.", "All candidates.", listOf("Generate official computerized bank challan from portal"))
            )
        ),
        ServiceCategoryGroup(
            id = "cat_c",
            code = "C",
            title = "Roll Number Slips",
            subtitle = "Download SSC & HSSC slips and examination instructions",
            services = listOf(
                svc("rns_ssc", "C", "SSC Roll Number Slips", "Download 9th and 10th class roll number slips.", "Required entry pass containing exam center, roll number, and date sheet.", "Candidates with approved SSC admission forms.", listOf("Form Number / B-Form / Old Roll Number")),
                svc("rns_hssc", "C", "HSSC Roll Number Slips", "Download 11th and 12th class roll number slips.", "Required entry pass containing exam center and subject timings.", "Candidates with approved HSSC admission forms.", listOf("Form Number / CNIC / Registration Number")),
                svc("rns_download", "C", "Download Roll Number Slip", "Direct access to the official Roll Number Slip portal.", "Retrieve and print your official BISE Sargodha slip.", "Private and regular candidates.", listOf("Candidate Form ID or Name & Father Name")),
                svc("rns_instructions", "C", "Examination Instructions", "Hall conduct, prohibited items, and reporting time rules.", "Ensure smooth entry and compliance with board examination regulations.", "All appearing candidates.", listOf("Original Roll Number Slip", "Original CNIC / B-Form", "Blue/Black ballpoint"), portalUrl = OFFICIAL_WEBSITE)
            )
        ),
        ServiceCategoryGroup(
            id = "cat_d",
            code = "D",
            title = "Result Cards",
            subtitle = "SSC & HSSC result cards and duplicate card applications",
            services = listOf(
                svc("rc_ssc1", "D", "SSC Part-I Result Card", "9th Class detailed marks / result card service.", "Official marks statement for SSC Part-I.", "Appeared 9th class candidates.", listOf("Roll Number", "Session & Year")),
                svc("rc_ssc2", "D", "SSC Part-II Result Card", "10th Class composite detailed marks sheet.", "Official Matriculation result card.", "Appeared 10th class candidates.", listOf("Roll Number", "Session & Year")),
                svc("rc_hssc1", "D", "HSSC Part-I Result Card", "11th Class detailed marks / result card service.", "Official marks statement for HSSC Part-I.", "Appeared 11th class candidates.", listOf("Roll Number", "Session & Year")),
                svc("rc_hssc2", "D", "HSSC Part-II Result Card", "12th Class composite detailed marks sheet.", "Official Intermediate result card.", "Appeared 12th class candidates.", listOf("Roll Number", "Session & Year")),
                svc("rc_duplicate", "D", "Duplicate Result Card Application", "Apply for replacement of lost or damaged result card.", "Issues a duplicate result card after verification of board record.", "Candidates whose original result card was lost/damaged.", listOf("Online application form", "CNIC/B-Form copy", "Affidavit / Lost report (as specified)", "Paid duplicate fee challan"))
            )
        ),
        ServiceCategoryGroup(
            id = "cat_e",
            code = "E",
            title = "Rechecking",
            subtitle = "SSC & HSSC paper rechecking, re-totaling & status",
            services = listOf(
                svc("rch_ssc", "E", "SSC Paper Rechecking", "Apply for rechecking of Matriculation answer scripts.", "Covers re-totaling of marks, unmarked questions check, and tally verification within 15 days of result declaration.", "SSC Part-I/II candidates within notified deadline.", listOf("Roll Number", "Result Copy", "Paid per-subject rechecking fee challan")),
                svc("rch_hssc", "E", "HSSC Paper Rechecking", "Apply for rechecking of Intermediate answer scripts.", "Covers re-totaling and verification of marked/unmarked answers per board rules.", "HSSC Part-I/II candidates within notified deadline.", listOf("Roll Number", "Result Copy", "Paid per-subject rechecking fee challan")),
                svc("rch_apply", "E", "Re-totaling / Rechecking Application", "Submit online rechecking application on official portal.", "Select subjects and generate official bank challan.", "All eligible post-result applicants.", listOf("Roll Number", "Subject Codes", "Mobile Number for board intimation")),
                svc("rch_status", "E", "Application Status", "Track your rechecking application on the official portal.", "View official board schedule and inspection status.", "Applicants with valid form/application number.", listOf("Application / Challan Number"))
            )
        ),
        ServiceCategoryGroup(
            id = "cat_f",
            code = "F",
            title = "Verification",
            subtitle = "Abroad/IBCC, Personal Within Pakistan & Departmental verification",
            services = listOf(
                svc("ver_abroad", "F", "Abroad / IBCC Verification", "Verify SSC/HSSC documents for IBCC and foreign attestation.", "Required prerequisite before IBCC attestation and overseas admissions/visas.", "Certificate/Result Card holders applying abroad.", listOf("Original Result Card / Sanad", "CNIC / B-Form", "Passport copy (if applicable)", "Official challan")),
                svc("ver_personal", "F", "Personal / Within Pakistan Verification", "Verify documents for domestic use within Pakistan.", "Confirm academic record authenticity for local institutions.", "Students and certificate holders in Pakistan.", listOf("Document copy", "CNIC / B-Form", "Official challan")),
                svc("ver_dept", "F", "Departmental / Students Verification", "Official verification for government departments & employers.", "Enables employers and universities to verify candidate credentials.", "Departments, universities, and authorized students.", listOf("Departmental letter", "Document copy", "Roll number & session details")),
                svc("ver_fee", "F", "Verification Fee Information", "Official fee guidance for each verification category.", "Fee varies by category (Abroad/IBCC vs Domestic vs Urgent/Normal); confirm on forms.bisesargodha.edu.pk.", "All verification applicants.", listOf("Computerized bank challan generated via official portal")),
                svc("ver_track", "F", "Verification Status & Tracking", "Check official verification status or download verification letter.", "Track processing directly on BISE Sargodha's official verification portal.", "Submitted verification applicants.", listOf("Application / Tracking Number"))
            )
        ),
        ServiceCategoryGroup(
            id = "cat_g",
            code = "G",
            title = "Migration and NOC",
            subtitle = "School/college change, board change, migration & NOC",
            services = listOf(
                svc("mig_inst", "G", "School / College Change", "Transfer between institutions within BISE Sargodha.", "Updates regular student affiliation from one recognized institution to another.", "Registered regular students.", listOf("Previous Institution Leaving/NOC", "Receiving Institution Consent", "Registration Card")),
                svc("mig_board", "G", "Board Change", "Inter-board migration from or to BISE Sargodha.", "Enables admission under another BISE or Federal Board jurisdiction.", "Registered or passed candidates relocating boards.", listOf("Result Card / Registration Card", "CNIC / B-Form", "Migration fee challan")),
                svc("mig_cert", "G", "Migration Certificate", "Apply for official BISE Sargodha Migration Certificate.", "Formal inter-board transfer certificate.", "Candidates joining another educational board or university requiring NOC.", listOf("Online Migration Form", "Last Result Card", "Paid Challan")),
                svc("mig_noc", "G", "NOC Application", "No Objection Certificate for higher studies or transfer.", "Issued for eligible candidates migrating outside board jurisdiction.", "SSC/HSSC candidates.", listOf("Application Form", "CNIC / B-Form", "Result Card")),
                svc("mig_instr", "G", "Migration Instructions", "Guidelines and eligibility rules for NOC/Migration.", "Review processing steps before submitting fees.", "All migration applicants.", listOf("Verify registration status and zero pending dues"), portalUrl = OFFICIAL_WEBSITE),
                svc("mig_track", "G", "Application Tracking", "Track Migration / NOC application status online.", "Check official status on forms.bisesargodha.edu.pk.", "Submitted migration applicants.", listOf("Application / Form Number"))
            )
        ),
        ServiceCategoryGroup(
            id = "cat_h",
            code = "H",
            title = "Certificates",
            subtitle = "New & duplicate SSC/HSSC certificates and DMC",
            services = listOf(
                svc("cert_new_ssc", "H", "New SSC Certificate", "Original Matriculation Sanad / Certificate issuance.", "Formal pass certificate issued after SSC Part-II pass.", "SSC Part-II passed candidates.", listOf("SSC Part-II Result Card", "CNIC / B-Form", "Institution / Private forwarding")),
                svc("cert_new_hssc", "H", "New HSSC Certificate", "Original Intermediate Sanad / Certificate issuance.", "Formal pass certificate issued after HSSC Part-II pass.", "HSSC Part-II passed candidates.", listOf("HSSC Part-II Result Card", "CNIC", "Institution / Private forwarding")),
                svc("cert_dup_ssc", "H", "Duplicate SSC Certificate", "Replacement for lost/damaged SSC Sanad.", "Issues duplicate Matriculation certificate after verification.", "Passed candidates with lost/damaged certificate.", listOf("Online form", "Affidavit / Newspaper notice (if required)", "CNIC", "Paid challan")),
                svc("cert_dup_hssc", "H", "Duplicate HSSC Certificate", "Replacement for lost/damaged HSSC Sanad.", "Issues duplicate Intermediate certificate after verification.", "Passed candidates with lost/damaged certificate.", listOf("Online form", "Affidavit / Newspaper notice (if required)", "CNIC", "Paid challan")),
                svc("cert_dmc", "H", "Detailed Marks Certificate", "Official subject-wise Detailed Marks Certificate (DMC).", "Shows composite marks across Part-I and Part-II.", "Appeared/passed SSC & HSSC candidates.", listOf("Roll Number", "CNIC / B-Form", "Fee challan")),
                svc("cert_dup_app", "H", "Duplicate Certificate Application", "Unified entry for duplicate certificate forms.", "Start duplicate Sanad/DMC application via official portal.", "Eligible candidates.", listOf("Original record details & paid challan"))
            )
        ),
        ServiceCategoryGroup(
            id = "cat_i",
            code = "I",
            title = "Student Information Corrections",
            subtitle = "Name, father's name, DOB, registration & CNIC corrections",
            services = listOf(
                svc("cor_name_change", "I", "Name Change", "Official student name change in board records.", "Updates student name across registration, result cards, and certificates per board rules.", "Registered/passed SSC & HSSC candidates.", listOf("NADRA B-Form / CNIC", "School Admission & Withdrawal Register", "Gazette/Court/Board prescribed proof"), supportsToggle = true),
                svc("cor_name_spell", "I", "Name Spelling Correction", "Correct typographical/spelling errors in student name.", "Aligns board record with NADRA B-Form and school register.", "SSC & HSSC candidates.", listOf("NADRA B-Form / CNIC", "School Record", "Original Result Card/Reg Card"), supportsToggle = true),
                svc("cor_fname_change", "I", "Father's Name Change", "Update father's name per official legal/NADRA record.", "Processed strictly under BISE Sargodha correction regulations.", "SSC & HSSC candidates.", listOf("Father CNIC & Candidate B-Form", "Institutional verification", "Prescribed fee challan"), supportsToggle = true),
                svc("cor_fname_corr", "I", "Father's Name Correction", "Correct clerical error in father's name.", "Rectifies mismatched father's name on board documents.", "SSC & HSSC candidates.", listOf("Father CNIC", "School Admission Register", "Original Board Documents"), supportsToggle = true),
                svc("cor_fname_spell", "I", "Father's Name Spelling Correction", "Fix minor spelling discrepancy in father's name.", "Matches spelling with NADRA family registration certificate/CNIC.", "SSC & HSSC candidates.", listOf("Father CNIC", "Candidate B-Form", "Paid correction challan"), supportsToggle = true),
                svc("cor_dob", "I", "Date of Birth Correction", "Correction in recorded Date of Birth.", "Subject to strict board time limits and school admission register verification.", "SSC & HSSC candidates.", listOf("NADRA Birth Certificate / B-Form", "Attested School Register extract", "Original Board Documents"), supportsToggle = true),
                svc("cor_regno", "I", "Registration Number Correction", "Resolve registration number discrepancy on records.", "Corrects duplicate or misprinted registration identifiers.", "Registered candidates.", listOf("Original Registration Card", "Admission Form copy", "Institution forwarding"), supportsToggle = true),
                svc("cor_fcnic", "I", "Father's CNIC Correction", "Update or correct father's CNIC number in board database.", "Ensures accurate NADRA linkage for results and scholarships.", "SSC & HSSC candidates.", listOf("Copy of Father CNIC", "Student B-Form", "Correction form"), supportsToggle = true)
            )
        ),
        ServiceCategoryGroup(
            id = "cat_j",
            code = "J",
            title = "Conduct and Marking",
            subtitle = "Examination staff, superintendent, invigilator, marking & TA/DA forms",
            services = listOf(
                svc("cm_sup", "J", "Superintendent Applications", "Apply for Centre Superintendent examination duty.", "Online application for eligible senior educators.", "Qualified teachers/officers under board criteria.", listOf("CNIC", "Service Certificate", "Institution Head endorsement")),
                svc("cm_dsup", "J", "Deputy Superintendent Applications", "Apply for Deputy Superintendent duty.", "Supports exam center supervision and record keeping.", "Eligible teaching staff.", listOf("CNIC", "Service details")),
                svc("cm_invig", "J", "Invigilator Applications", "Apply for Examination Hall Invigilator duty.", "Hall invigilation during SSC & HSSC examinations.", "Recognized school/college teachers.", listOf("CNIC", "Bank IBAN", "Service verification")),
                svc("cm_practical", "J", "Practical Examiner Applications", "Apply for SSC/HSSC practical examination duty.", "Conducts science/computer practical assessments.", "Subject specialist teachers.", listOf("Qualification & Teaching Experience", "CNIC")),
                svc("cm_head", "J", "Head Examiner / Paper Setter Forms", "Forms for Head Examiners and Paper Setters.", "Official marking supervision and paper setting workflows.", "Authorized senior subject specialists.", listOf("Board Appointment Letter", "Bank details")),
                svc("cm_sub", "J", "Sub Examiner Forms", "Forms for Sub-Examiners appointed for paper marking.", "Official script evaluation submission forms.", "Appointed Sub-Examiners.", listOf("Appointment Letter", "CNIC & Bank IBAN")),
                svc("cm_staff", "J", "Examination Staff Forms", "General examination duty & conduct forms.", "Access official conduct portal forms.", "Examination supervisory staff.", listOf("CNIC & Duty Reference")),
                svc("cm_tada", "J", "TA/DA Forms", "Travelling & Daily Allowance claim forms for exam duty.", "Official remuneration and TA/DA billing documentation.", "Appointed supervisory and marking staff.", listOf("Duty Slip", "Attendance/Relieving Certificate", "Bank IBAN")),
                svc("cm_inspect", "J", "Inspection Letters", "Download/verify examination center inspection orders.", "For authorized inspection teams and flying squads.", "Board-designated inspectors.", listOf("Official Portal Login"))
            )
        ),
        ServiceCategoryGroup(
            id = "cat_k",
            code = "K",
            title = "Other Services",
            subtitle = "Downloads, rules, fees, affiliation & institutional services",
            services = listOf(
                svc("oth_downloads", "K", "Downloads", "Official downloadable forms, date sheets & circulars.", "Access the centralized BISE Sargodha Downloads Library.", "Students, parents, and institutions.", listOf("No login required for public circulars"), portalUrl = OFFICIAL_WEBSITE),
                svc("oth_instructions", "K", "Examination Instructions", "Official examination code of conduct & rules.", "Essential rules for candidates and center staff.", "All stakeholders.", listOf("Read official exam guidelines"), portalUrl = OFFICIAL_WEBSITE),
                svc("oth_fees", "K", "Fee Information", "Official board fee schedules and bank challan guidance.", "Always generate computerized challans via official portal.", "All applicants.", listOf("Verify exact fee on forms.bisesargodha.edu.pk")),
                svc("oth_affiliation", "K", "Affiliation Services", "School & college affiliation / renewal applications.", "Institutional registration and inspection workflows.", "Private and public educational institutions.", listOf("Building/Lab records", "Faculty list", "Affiliation challan")),
                svc("oth_leaving", "K", "Leaving / Joining Permission", "Institutional leaving or joining permission requests.", "Official approval workflows for registered students.", "Regular students & heads of institutions.", listOf("Institution forwarding letter", "Registration Card")),
                svc("oth_inst", "K", "Institutional Services", "Dedicated portal for affiliated schools and colleges.", "Manage batch registrations, returns, and slips.", "Affiliated institutions in BISE Sargodha jurisdiction.", listOf("Institution Code & Official Credentials"))
            )
        )
    )

    private fun svc(
        id: String,
        cat: String,
        title: String,
        shortDesc: String,
        purpose: String,
        eligibility: String,
        docs: List<String>,
        supportsToggle: Boolean = false,
        portalUrl: String = OFFICIAL_FORMS_PORTAL
    ) = BoardServiceItem(
        id = id,
        categoryCode = cat,
        title = title,
        shortDescription = shortDesc,
        purpose = purpose,
        eligibility = eligibility,
        requiredDocuments = docs,
        portalUrl = portalUrl,
        supportsSscHsscToggle = supportsToggle,
        instructions = listOf(
            "Keep your CNIC / B-Form and previous board Roll Number or Registration Number ready.",
            "Submit applications exclusively through the official BISE Sargodha portal (forms.bisesargodha.edu.pk).",
            "Generate the computerized bank challan from the portal and retain the paid receipt and Application/Form Number for tracking."
        )
    )

    val downloadCatalog: List<DownloadCatalogItem> = listOf(
        DownloadCatalogItem("dl_datesheet", "SSC & HSSC Official Date Sheets", DownloadCategory.DATE_SHEETS, "Check and download official Matric & Intermediate date sheets from bisesargodha.edu.pk.", OFFICIAL_WEBSITE),
        DownloadCatalogItem("dl_exam_sched", "Annual & Second Annual Exam Schedules", DownloadCategory.EXAM_SCHEDULES, "Admission & examination calendar published by BISE Sargodha.", OFFICIAL_WEBSITE),
        DownloadCatalogItem("dl_adm_forms", "Online Admission Forms Portal", DownloadCategory.ADMISSION_FORMS, "Access official SSC & HSSC regular/private admission forms.", OFFICIAL_FORMS_PORTAL),
        DownloadCatalogItem("dl_reg_forms", "SSC & HSSC Registration Forms", DownloadCategory.REGISTRATION_FORMS, "Official student registration and correction form entry.", OFFICIAL_FORMS_PORTAL),
        DownloadCatalogItem("dl_roll_instr", "Roll Number Slip Instructions & Portal", DownloadCategory.ROLL_SLIP_INSTRUCTIONS, "Download roll number slips and review examination center instructions.", OFFICIAL_FORMS_PORTAL),
        DownloadCatalogItem("dl_gazette", "Official Result Gazettes & Portal", DownloadCategory.RESULT_GAZETTES, "Look up published results and official examination gazettes.", OFFICIAL_RESULTS_PORTAL),
        DownloadCatalogItem("dl_notif", "Official Board Notifications", DownloadCategory.NOTIFICATIONS, "Latest circulars, fee schedules, and administrative notices.", OFFICIAL_WEBSITE),
        DownloadCatalogItem("dl_rules", "Examination Rules & UMC Regulations", DownloadCategory.EXAM_RULES, "Official conduct rules, unfair means regulations, and marking guidelines.", OFFICIAL_WEBSITE),
        DownloadCatalogItem("dl_forms", "Verification, NOC & Certificate Forms", DownloadCategory.OFFICIAL_FORMS, "Official e-forms for IBCC verification, migration, duplicate cards & corrections.", OFFICIAL_FORMS_PORTAL),
        DownloadCatalogItem("dl_other", "Affiliation, Tenders & General Documents", DownloadCategory.OTHER, "Institutional affiliation checklists, tenders, and public downloads.", OFFICIAL_WEBSITE)
    )

    val educationalLinks: List<EducationalLinkItem> = listOf(
        EducationalLinkItem("ocas", "Online College Admissions System (OCAS)", "OCAS", "Admissions", "Punjab online college admission portal.", "https://ocas.punjab.gov.pk/"),
        EducationalLinkItem("peef", "Punjab Educational Endowment Fund (PEEF)", "PEEF", "Scholarships", "Merit scholarships for talented students in Punjab.", "https://www.peef.org.pk/"),
        EducationalLinkItem("ibcc", "Inter Board Committee of Chairmen (IBCC)", "IBCC", "Attestation", "Official attestation & equivalence portal.", "https://ibcc.edu.pk/"),
        EducationalLinkItem("lahore", "BISE Lahore", "LHR", "Punjab Board", "Board of Intermediate & Secondary Education, Lahore.", "https://www.biselahore.com/"),
        EducationalLinkItem("multan", "BISE Multan", "MUX", "Punjab Board", "Board of Intermediate & Secondary Education, Multan.", "https://web.bisemultan.edu.pk/"),
        EducationalLinkItem("faisalabad", "BISE Faisalabad", "FSD", "Punjab Board", "Board of Intermediate & Secondary Education, Faisalabad.", "https://www.bisefsd.edu.pk/"),
        EducationalLinkItem("rawalpindi", "BISE Rawalpindi", "RWP", "Punjab Board", "Board of Intermediate & Secondary Education, Rawalpindi.", "https://biserawalpindi.edu.pk/"),
        EducationalLinkItem("bahawalpur", "BISE Bahawalpur", "BWP", "Punjab Board", "Board of Intermediate & Secondary Education, Bahawalpur.", "https://bisebwp.edu.pk/"),
        EducationalLinkItem("dgkhan", "BISE D.G. Khan", "DGK", "Punjab Board", "Board of Intermediate & Secondary Education, Dera Ghazi Khan.", "https://www.bisedgkhan.edu.pk/"),
        EducationalLinkItem("sahiwal", "BISE Sahiwal", "SWL", "Punjab Board", "Board of Intermediate & Secondary Education, Sahiwal.", "https://bisesahiwal.edu.pk/"),
        EducationalLinkItem("fbise", "Federal Board (FBISE)", "FBISE", "Federal", "Federal Board of Intermediate & Secondary Education, Islamabad.", "https://www.fbise.edu.pk/")
    )

    val socialLinks: List<SocialLinkItem> = listOf(
        SocialLinkItem("fb", "Facebook", "https://www.facebook.com/bisesargodhaofficial/"),
        SocialLinkItem("yt", "YouTube", "https://www.youtube.com/@bisesargodhaofficial"),
        SocialLinkItem("email", "Email", CONTACT_EMAIL, isEmail = true),
        SocialLinkItem("li", "LinkedIn", "https://www.linkedin.com/"),
        SocialLinkItem("ig", "Instagram", "https://www.instagram.com/"),
        SocialLinkItem("x", "X", "https://x.com/")
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem("faq_adm_1", "Admissions", "How do private candidates apply for SSC or HSSC admissions?", "Private candidates must submit an online admission form through forms.bisesargodha.edu.pk within the notified single, double, or triple fee schedule, print the computerized bank challan, deposit the fee in the designated bank, and complete verification/submission per portal instructions.", OFFICIAL_FORMS_PORTAL),
        FaqItem("faq_exm_1", "Examinations", "Which districts fall under BISE Sargodha jurisdiction?", "BISE Sargodha serves Sargodha, Khushab, Mianwali, and Bhakkar districts for Matriculation (SSC) and Intermediate (HSSC) examinations.", OFFICIAL_WEBSITE),
        FaqItem("faq_res_1", "Results", "Where can I verify my official SSC or HSSC result?", "All official results for SSC Part-I/II and HSSC Part-I/II (Annual & Second Annual) are published at results.bisesargodha.edu.pk. Never rely on unofficial third-party sites.", OFFICIAL_RESULTS_PORTAL),
        FaqItem("faq_rns_1", "Roll Number Slips", "How do regular and private candidates obtain Roll Number Slips?", "Regular students receive their Roll Number Slips through their affiliated school/college portal, while private candidates can download their slips directly from forms.bisesargodha.edu.pk.", OFFICIAL_FORMS_PORTAL),
        FaqItem("faq_rch_1", "Rechecking", "What is the deadline and scope of paper rechecking?", "Paper rechecking applications must be submitted online within 15 days of result declaration. Rechecking verifies re-totaling of marks, unmarked answers, and tally accuracy per board regulations.", OFFICIAL_FORMS_PORTAL),
        FaqItem("faq_ver_1", "Verification", "Which verification type should I select for IBCC attestation?", "Choose 'Abroad / IBCC Verification' if you require IBCC attestation, foreign university admission, or embassy processing. Personal/Domestic verification is valid only within Pakistan.", OFFICIAL_FORMS_PORTAL),
        FaqItem("faq_mig_1", "Migration", "When do I need a Migration Certificate or NOC?", "A Migration Certificate / NOC is required when transferring from BISE Sargodha to another educational board (e.g., BISE Lahore or FBISE) or when requested by a university during admission.", OFFICIAL_FORMS_PORTAL),
        FaqItem("faq_cert_1", "Certificates", "How can I apply for a Duplicate Sanad or Result Card?", "Apply online via forms.bisesargodha.edu.pk under Duplicate Certificate / Result Card, attach required identity proof and supporting affidavit/report, and pay the prescribed bank challan.", OFFICIAL_FORMS_PORTAL),
        FaqItem("faq_cor_1", "Student Corrections", "What documents are needed for Name or Date of Birth correction?", "You must provide your NADRA B-Form/CNIC, attested school Admission & Withdrawal Register record, original board documents, and the prescribed correction form submitted within board rules.", OFFICIAL_FORMS_PORTAL),
        FaqItem("faq_trk_1", "Application Tracking", "How do I track my submitted verification, NOC, or correction form?", "Enter your Application / Form Number on the Track Application screen to save it for quick reference and open the official BISE Sargodha tracking portal for live status confirmation.", OFFICIAL_FORMS_PORTAL)
    )
}
