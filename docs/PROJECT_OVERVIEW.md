# Project Overview

## Objective
The **Campus Placement Management System** digitizes and automates university placement drives end-to-end. It replaces manual spreadsheets and fragmented emails with a secure, role-based web platform connecting **Students**, **Recruiters**, and the **Training & Placement Office (TPO)**.

## End-to-End Workflow
1. **Onboarding:** TPO registers/approves hiring companies and creates recruiter accounts. Students self-register and complete their academic profile.
2. **Job Publishing:** Recruiters draft job postings and submit them for TPO review. Only TPO-approved jobs become visible to students.
3. **Eligibility Check:** The reusable backend eligibility engine evaluates each student's CGPA, active backlogs, branch, graduation year, profile completeness, and active TPO placement policies.
4. **Application & Resume:** Eligible students apply before the deadline with an optional PDF resume (verified by magic bytes and stored securely).
5. **Recruitment Rounds:** Recruiters schedule multi-stage rounds (`ONLINE_ASSESSMENT`, `TECHNICAL_INTERVIEW`, `HR_INTERVIEW`, `GROUP_DISCUSSION`), evaluate candidates, and advance application statuses.
6. **Offers & Decisions:** Recruiters extend offers (`OFFERED`); students accept (`ACCEPTED`) or decline (`DECLINED`).
7. **Notifications:** Every major event dispatches deduplicated in-app notifications via Spring application events. TPO can broadcast role-targeted announcements.
8. **Analytics:** Real-time SQL/JPQL aggregations power TPO KPIs, branch-wise placement percentages, company hiring activity, and the recruitment funnel.
