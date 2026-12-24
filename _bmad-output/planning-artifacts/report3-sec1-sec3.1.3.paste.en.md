## 1. Product Overview

The Citizen Waste Report Intake and Task Assignment System (WRMS) is a new software system for the People's Committee of Hòa Xuân Ward, Đà Nẵng. It lets citizens report waste problems, such as illegal dumping, and lets the ward receive, route, assign and verify the work on each report in one place. The report types, units and routing rules are kept in a configurable catalog, so the intake workflow can be extended in later releases. The system groups reports about the same site, so officers do not check each report one by one. It assigns tasks with deadlines and sends reminders before a task is overdue. It verifies the result with before and after photos and then informs the citizen.

WRMS has three clients for five user roles. Citizens use a Zalo Mini App. The Admin, ward officers and ward leaders use a web application; ward leaders can only view. Unit officers use an Android app in the field. An internal AI module screens photos, suggests report groups and suggests a priority. Officers always make the final decision, and the ward still receives reports when the AI module is down.

WRMS does not replace the 1022 hotline or the Góp ý Đà Nẵng app, and it does not receive reports from other channels. Some cases need a coordinating unit, such as the ward police, that has no account in WRMS. Ward officers contact that unit outside the system and only record the result in WRMS. The context diagram below shows WRMS as a single process, the external entities around it, and the data that flows between them in release 1.0. Later releases may send notifications to citizens through a verified Zalo Official Account and run a pilot deployment with real data once the ward approves.

![Context diagram](report3-sec1-context-diagram.png)

*Figure 1. WRMS system context diagram (release 1.0)*

#### 3.1.3 Screen Authorization

| Screen | Citizen | Admin | Ward Officer | Ward Leader | Unit Officer |
|---|:-:|:-:|:-:|:-:|:-:|
| **Zalo Mini App** | | | | | |
| Home (MA-1) | X | | | | |
|     Query Own Data | X | | | | |
| Registration – Phone Number (MA-2a) | X | | | | |
|     Share phone number through Zalo, or enter it manually | X | | | | |
| Registration – Consent (MA-2b) | X | | | | |
|     Give consent to personal data processing | X | | | | |
| Submit Report – Step 1 Report Type (MA-3) | X | | | | |
| Submit Report – Step 2 Photos and Description (MA-4) | X | | | | |
| Submit Report – Step 3 Location (MA-5) | X | | | | |
| Submit Report – Step 4 Review and Submit (MA-6) | X | | | | |
|     Submit report | X | | | | |
| Submission Receipt (MA-7) | X | | | | |
| Notifications (MA-8) | X | | | | |
|     Query Own Data | X | | | | |
| My Reports (MA-9) | X | | | | |
|     Query Own Data | X | | | | |
| Report Details (MA-10) | X | | | | |
|     Query Own Data | X | | | | |
|     Rate the result (1–5 stars) | X | | | | |
| Reply to Information Request (MA-11) | X | | | | |
|     Send reply with text and photos | X | | | | |
| Profile (MA-12) | X | | | | |
|     Update Own Data (name, phone number) | X | | | | |
| **Web** | | | | | |
| Login (Web-1) | | X | X | X | |
| First-time Password Change (Web-2) | | X | X | X | |
| Profile (Web-3) | | X | X | X | |
|     Update Own Data (name, password) | | X | X | X | |
|     Turn browser notifications and sound on or off\* | | X | X | | |
| Review Queue (Web-4) | | X | | X | |
|     Query All Data | | X | | X | |
|     Change representative report\* | | X | | | |
|     Decide flagged photo | | X | | | |
|     Accept and forward to a ward officer | | X | | | |
|     Reject report | | X | | | |
| All Report Groups (Web-5) | | X | | X | |
|     Query All Data | | X | | X | |
| Report Group Details (Web-6) | | X | X | X | |
|     Query All Data | | X | | X | |
|     Query Managed Data | | | X | | |
|     Merge groups, split reports, decide merge proposal | | X | | | |
|     Transfer ownership to another ward officer | | X | | | |
|     Change report type | | X | X | | |
|     Raise or confirm hazard flag | | X | X | | |
|     Remove hazard flag | | X | X | | |
|     Close as out of jurisdiction | | X | X | | |
|     Set final priority | | | X | | |
|     Record field verification | | | X | | |
|     Send information request to the citizen | | | X | | |
|     Assign task (unit officer or off-system unit) | | | X | | |
|     Revoke or reassign task | | | X | | |
|     Change task deadline | | | X | | |
|     Review decline reason | | | X | | |
|     Record off-system notification and result | | | X | | |
|     Close hazard handling | | | X | | |
| Acceptance (Web-7) | | | X | | |
|     Approve evidence | | | X | | |
|     Return evidence with a reason | | | X | | |
| To-Do (Web-8) | | | X | | |
|     Query Managed Data | | | X | | |
| My Report Groups (Web-9) | | | X | | |
|     Query Managed Data | | | X | | |
| Tasks (Web-10) | | | X | X | |
|     Query All Data | | | | X | |
|     Query Managed Data | | | X | | |
| Hazard Groups (Web-11) | | X | X | X | |
|     Query All Data | | X | | X | |
|     Query Managed Data | | | X | | |
| Notifications (Web-12) | | | X | | |
|     Query Own Data | | | X | | |
| Dashboard (Web-13) | | X | X | X | |
|     Query All Data | | X | | X | |
|     Query Managed Data | | | X | | |
| Hotspot Map (Web-14) | | X | X | X | |
|     Query All Data | | X | | X | |
|     Query Managed Data | | | X | | |
| Administration – Accounts (Web-15) | | X | | | |
|     Query All Data | | X | | | |
|     Add staff account | | X | | | |
|     Update staff account | | X | | | |
|     Lock or unlock account | | X | | | |
|     Reset password | | X | | | |
| Administration – Catalog (Web-16) | | X | | | |
|     Add field or report type | | X | | | |
|     Rename or hide field or report type | | X | | | |
| Administration – Handling Units (Web-17) | | X | | | |
|     Add handling unit | | X | | | |
|     Update unit mode, or hide unit | | X | | | |
| Administration – Routing Rules (Web-18) | | X | | | |
|     Update default lead unit and night time window | | X | | | |
|     Add or update coordination rule | | X | | | |
|     Delete coordination rule | | X | | | |
| Administration – Settings (Web-19) | | X | | | |
|     Update setting | | X | | | |
| Administration – Hidden Data (Web-20) | | X | | | |
|     Query All Data | | X | | | |
|     Reveal hidden data (one view, logged) | | X | | | |
| Administration – Data Export (Web-21) | | X | | | |
|     Export statistics to CSV | | X | | | |
| **Android App** | | | | | |
| Login (Mobile-1) | | | | | X |
| Change Password (Mobile-2) | | | | | X |
| Enable Notifications (Mobile-3) | | | | | X |
| To-Do (Mobile-4) | | | | | X |
|     Query Managed Data | | | | | X |
| All Tasks (Mobile-5) | | | | | X |
|     Query Managed Data | | | | | X |
| Task Details (Mobile-6) | | | | | X |
|     Query Managed Data | | | | | X |
|     Accept task (task assignee only) | | | | | X |
|     Call the environmental company, then record when it was notified (task assignee only) | | | | | X |
| Decline Task (Mobile-7) | | | | | X |
|     Decline task with a reason (task assignee only) | | | | | X |
| Camera (Mobile-8) | | | | | X |
| Submit Evidence (Mobile-9) | | | | | X |
|     Submit evidence photos (task assignee only) | | | | | X |
|     Record companions (task assignee only) | | | | | X |
| Report Hazardous Waste (Mobile-10) | | | | | X |
|     Report hazardous waste with photos and a note\* | | | | | X |
| Notifications (Mobile-11) | | | | | X |
|     Query Own Data | | | | | X |
| Profile (Mobile-12) | | | | | X |
|     Update Own Data (name, password) | | | | | X |
| App Update Required (Mobile-13) | | | | | X |
| Camera and Location Permission (Mobile-14) | | | | | X |

Notes:

- X means the role can open the screen, or can perform the activity on that screen.
- Query All Data covers the whole ward. For a ward officer, Query Managed Data covers only the report groups that the Admin forwarded to that officer. For a unit officer, it covers only the tasks where the officer is the assignee. Query Own Data covers the user's own reports, notifications and profile.
- Each account has exactly one role, and each role signs in on one client only. The server checks the role and the data scope on every API call. Hiding a button in the user interface is not the access control mechanism.
- A ward leader has read-only access. The server rejects every write request from a ward leader, except changes to the leader's own name and password. Ward leaders cannot see hidden data.
- The Admin cannot set the final priority, assign tasks or accept evidence. Version 1.0 has no hard delete of business data; rejected reports and removed photos are hidden and deleted automatically after 90 days. The only delete action is on coordination rules.
- Rows marked with \* are based on an assumption that the team still has to confirm.
