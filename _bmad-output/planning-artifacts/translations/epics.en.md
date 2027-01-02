---
status: final
language: en
translationOf: ../epics.md
sourceStepsCompleted: [1, 2, 3, 4]
---

# WRMS - Epic Breakdown

> English translation of `epics.md`. The Vietnamese file is the source of truth; do not use this file as input to sprint planning.

## Overview

This document breaks the WRMS requirements into epics and stories for the team to implement. The sources are the PRD (version of 16/11/2026), the PRD addendum, the architecture document (version of 16/11/2026), the decision file `chot-2026-10-29.md` and the routing proposal. The project has no UX document yet.

Terminology follows PRD §4. FR and NFR IDs are kept as in the PRD (FR-1 to FR-64; FR-46, 47, 48, 49, 54 are removed). The IDs of architecture decisions (AD-1 to AD-27), open points (M1 to M12), points to verify (S0 to S10) and risks (R1 to R11) follow the architecture document.

## Requirements Inventory

### Functional Requirements

58 FRs remain in force, arranged by the 12 business groups of PRD §5. The "Cut tier" line follows PRD §10.3: Core is "Thesis core (not cut)"; Routing/Jurisdiction/Safety is "Routing, jurisdiction and safety (not cut)"; Research is "Research (not cut)"; Cut-n is the n-th cut step of "Extras".

#### 5.1 Accounts and catalogues (business group 1)

FR-1: Resident registers an account via Zalo. A Resident registers a WRMS account with their Zalo account on the Zalo Mini App, with no password, no SMS and no separate phone-number verification step; an account is required before submitting a Report. An unregistered person can open the Mini App but cannot submit; on the first tap on submit Report, the Mini App opens the registration step: confirm use of the Zalo account and provide the phone number via `getPhoneNumber`, with an explanation of the purpose (a Ward Officer contacts the Resident when needed); a person who refuses to share the number cannot register and cannot submit. Each Zalo ID maps to exactly one Resident account; after registration the Resident enters directly, with no login screen; the account always has the Resident role and cannot raise its own role. The server must verify the Zalo identity and must not trust the ID sent by the Mini App (`getUserID`, or `getAccessToken` with `appsecret_proof`; the architecture decides). If the spike shows that `getPhoneNumber` does not work on the Development build, the Mini App lets the Resident type the number, without verification; mapping the Mini App ID to the per-OA user_id is left to the architecture.
  Label: none; Cut tier: Core; Assumption/pending confirmation: registration is a single confirmation step opened on the first submission, with no form other than the phone number (ward); the phone number is mandatory (ward); `getPhoneNumber` spike; inform the supervisor of the interpretation of "đăng ký" (register).

FR-2: Login, password, personal profile. Ward Officers, Task Assignees, Ward Leaders and Admins log in with an account and password, log out, change their password and edit their own personal profile; Residents enter with their Zalo account (FR-1), have no password and no password recovery, and can edit their own profile. Task Assignees log in on the mobile app; Ward Officers, Ward Leaders and Admins log in on the web; logging in on the wrong platform returns an error message that names the correct platform. An account locked by an Admin cannot log in, even if an old session still exists. When an officer forgets the password, an Admin resets it (FR-3).
  Label: CXM-4; Cut tier: Core; Assumption/pending confirmation: none.

FR-3: Admin manages officer accounts. The Admin (web) creates, edits, locks, unlocks and resets the password of Ward Officer, Task Assignee, Ward Leader and Admin accounts, including creating another Admin. When creating a Task Assignee, the Admin must select a Handling Unit in in-system mode. When the Admin locks a Task Assignee who is the Assignee of open Tasks, the Admin sees the number of those Tasks and the Owner Officer receives a notification to withdraw and reassign them (FR-43, FR-25). An account that already has an action history cannot be deleted, only locked.
  Label: CXM-4, CXM-2; Cut tier: Core; Assumption/pending confirmation: an Admin can create an Admin; notify the Owner Officer when locking an officer who has open Tasks; lock only, no deletion (all three decided by the team); open questions 4, 46.

FR-4: Admin manages the 2-level catalogue. The Admin (web) adds, edits and hides Domains and Categories; each Category belongs to exactly one Domain. Default data at installation: the 5 living-environment Domains in §4 and the 16 Categories in §3 of `de-xuat-phan-luong-2026-10-29.md`; the pavement, road and street-lighting Domains are not preinstalled. A hidden Category does not appear when a Resident submits a new Report; old Reports still show the correct Category name. The Pilot Domain cannot be hidden and its code cannot be changed; only its display name can be changed; the Admin interface has no action to switch AI on or off.
  Label: CXM-4; Cut tier: Core; Assumption/pending confirmation: none.

FR-5: Admin manages Handling Units. The Admin (web) adds, edits and hides Handling Units, sets the mode of each unit, and views the list of officers in each unit. Each unit has a code, a name, a type (specialised division, public service unit, outside UBND phường (Ward People's Committee)) and the mode "trong hệ thống" (in-system) or "phối hợp ngoài hệ thống" (off-system coordination) (FR-59). Defaults at installation: Phòng Kinh tế, Hạ tầng và Đô thị (Economy, Infrastructure and Urban Affairs Division); Phòng Văn hóa - Xã hội (Culture and Social Affairs Division); Trung tâm Cung ứng dịch vụ sự nghiệp công (Public Service Supply Centre); Trạm Y tế (Health Station) (in-system); Công an phường (Ward Police) (off-system coordination); only units located in the ward. A hidden unit does not appear in Routing Suggestions or when assigning a new Task; old Tasks still show the correct name; an in-system unit that has no Task Assignee yet shows a warning on the Admin screen.
  Label: CXM-2; Cut tier: Core (FR-1 to FR-8) and Routing/Jurisdiction/Safety (listed in both tiers); Assumption/pending confirmation: the default Handling Unit catalogue is pending ward confirmation; decision 9 of the brief (no unit outside the ward) is pending the ward; open question 24.

#### 5.2 Submitting a Report (business group 2)

FR-6: Submit a Report. A Resident (Mini App) submits a Report consisting of one Category, a description, one or more images taken directly or chosen from the library, and a location. The Report cannot be submitted when the Category, the image or the location is missing; an image is mandatory for every Category, including Noise (Tiếng ồn) and Air and odour (Không khí và mùi hôi); at most 5 images per Report. After submission, the Report is at Submitted and appears in the Submitter's Report list; the Report is saved and acknowledged even when the AI Module does not respond (FR-12, NFR-1). The description is optional, at most 300 words. A submission that fails because of network loss is kept as a draft on the phone for resubmission, for at most 24 hours (NFR-10); if the Resident declines data processing (FR-8), the Report is not submitted and is kept in the same way. When the Resident selects a Category in the Pilot Domain, the submission screen shows a fixed safety notice (if you see needles, chemicals, batteries or accumulators, do not touch them, take the photo from a distance, do not clean up yourself); the notice does not block submission.
  Label: none; Cut tier: Core; Assumption/pending confirmation: at most 5 images (decided by the team); mandatory image for every Category was decided on 11/11, ask the ward again.

FR-7: Determine the location. A Resident (Mini App) determines the location by GPS (`getLocation`), by the EXIF of an image when it has coordinates, by a pin on the map, or by typing the location. Default order: GPS; if permission is refused or there is no GPS, use the EXIF of the first image that has coordinates; if no image has any, require a pin on the map or a typed location. The backend turns a typed location into coordinates when it receives the submit command; if it cannot, the Report cannot be submitted. When the location is a set of coordinates, the Resident always sees the pin and can drag it before submitting; the system stores the location source (GPS, EXIF, pin or typed), shows the address derived from the coordinates via the Map Service (if the Map Service fails, the Report can still be submitted with coordinates), and assigns the Area (Hòa Xuân, Hòa Châu, Hòa Phước) from the coordinates at submission time. A location outside the boundary of Hòa Xuân ward cannot be submitted, and an explanatory message is shown; the boundary is the union of the three Areas, stored in a GeoJSON file in the configuration, built by the team from open data. If the spike shows that images from `chooseImage` no longer carry EXIF, the EXIF branch has no data and only GPS, the pin or a typed location is used.
  Label: none; Cut tier: Core; Assumption/pending confirmation: the order GPS, EXIF, pin (team); the Mini App can read EXIF (team, spike for question 36); blocking locations outside the boundary (ward); open questions 35 (VietMap), 36.

FR-8: Consent to personal data processing on submission. A Resident (Mini App) must consent to the Ward People's Committee processing images, location and contact information before submitting the first Report. The consent text states: the purpose; who can view (Admins and Ward Officers, Ward Leaders of the Ward People's Committee, Task Assignees who are given the work); the period after which the detailed data of rejected Reports and discarded images is hidden and then deleted (90 days, FR-41); the retention period for other Reports (provisional value 24 months); WRMS does not send images, descriptions or contact information outside the Ward People's Committee, the only exception being coordinates and a location typed by the Submitter, sent to the VietMap service to be turned into an address or coordinates; when the ward escalates the matter to a higher level or notifies the Ward Police, officers may share images, description and location, without the Submitter's full name and phone number. The system stores the time and the version of the consent text accepted. When the text changes version, the Resident must consent again before the next submission.
  Label: none; Cut tier: Core; Assumption/pending confirmation: 24 months is a provisional value (ward; open questions 10, 11); contact information is not shared when the matter is passed outside (ward); a version change requires renewed consent (team); open question 22.

#### 5.3 Automatic analysis (business group 3)

AI scope by Domain (table in §5.3, lines 408 to 415): Screening and Grouping (location, Category, image) run for all 5 Domains; the Image Label "rác" (waste) is for Waste and environmental sanitation (Rác và vệ sinh môi trường), "thoát nước" (drainage) is for Drainage and residential sanitation (Thoát nước và vệ sinh khu dân cư), the remaining three Domains have no label of their own but their images are still checked against the two labels; the Suggested Priority and the hazardous and medical labels apply only to Waste and environmental sanitation (the Pilot Domain); the Routing Suggestion uses the routing rule table, not images, in every Domain. The AI Module is a separate service, runs on the project's server and does not call any external AI API; every result is only a suggestion.

FR-9: Screen invalid images. The AI Module flags each image that may be invalid; each Flagged Image has exactly one of three reasons: not a real scene, unreadable, or repeated ("lặp lại" (repeated) means identical to another image already in WRMS, in the same or a different Report). Screening runs for every Domain. Screening never rejects a Report by itself; a Report with a Flagged Image still enters the Queue at Submitted.
  Label: none; Cut tier: Cut-2 (which also drops FR-15, the Flagged Image part of FR-13, the discarded-image deletion part of FR-41, RQ-4, SM-R3; the Admin reviews every image manually); Assumption/pending confirmation: the definition of "lặp lại" (repeated) (team); there is no source of invalid images for training yet (open question 9).

FR-10: Group Reports of the same site. The AI Module creates a Merge Proposal that links a new Report to an open Report Group (Submitted, Received or In Progress), based on location, Category and image; it does not group into a Group that is Completed or Closed. While the Merge Proposal awaits review, the new Report stays in its own single-member group, at Submitted, and appears in the Queue with the label "đề xuất gom" (merge proposal). If the Admin confirms, the Report joins the Group and takes the Group's state, and the Submitter is notified of that state; if the Admin dismisses it, the Report stays in the single-member group. Image comparison runs for all 5 Domains; location, Category and time window are filter conditions applied before image comparison; the distance threshold, the time window and the image similarity are parameters chosen through the evaluation in §6, not fixed in the PRD. The AI's Merge Proposal and the Admin's decision are stored separately, with enough detail to measure SM-2.
  Label: CXM-1; Cut tier: Research; Assumption/pending confirmation: a Merge Proposal is a link awaiting review (team); open question 1.

FR-11: Suggest a priority for the Pilot Domain. The AI Module recognises the waste types in the images of a Report in the Pilot Domain and derives a Suggested Priority of Low, Medium or High from the diversity of the waste and the presence of special waste (hazardous, medical, construction, bulky). A Report in another Domain has no Suggested Priority. Each Suggested Priority comes with the list of waste types detected; the Suggested Priority of a Group is the highest among the Reports of the Group. Re-running the AI Module only updates the Suggested Priority; it does not overwrite a Final Priority already set.
  Label: CXM-1; Cut tier: Research; Assumption/pending confirmation: the Suggested Priority of a Group takes the highest level (team); open questions 17 (minimum threshold), 34 (YOLOv8n licence).

FR-12: Intake does not depend on AI. The system receives the Report and puts it into the Queue when the AI Module fails, times out or is switched off for maintenance. The Report appears in the Queue as soon as it is submitted, with the label "đang phân tích" (analysing), until the AI result arrives or the time limit in NFR-2 (10 minutes) expires; on expiry the label changes to "chưa phân tích" (not analysed). A "chưa phân tích" (not analysed) Report is analysed again when the AI Module is working again, if it is still at Submitted. Every action of the Admin and the Ward Officer (receive, reject, set the Final Priority, assign a Task) can be done on a Report that is "đang phân tích" (analysing) or "chưa phân tích" (not analysed). When the AI fails, there is no automatic Hazard Flag; the Admin or the Owner Officer sets the Flag manually (FR-51).
  Label: none; Cut tier: Core; Assumption/pending confirmation: automatic re-analysis when the AI Module is working again (team).

FR-50: Detect signs of hazardous waste or medical waste. The AI Module assigns the label "nguy hại" (hazardous) or "y tế" (medical) to images of a Report in the Pilot Domain (as part of the waste-type recognition in FR-11); when a label exists, the system creates a Pending Hazard Flag for the Group of the Report (FR-51). The label "nguy hại" (hazardous) covers at least batteries, accumulators, fluorescent lamps, and chemical cans or bottles; the label "y tế" (medical) covers at least needles, syringes, medical dressings, and medicine bottles and vials. Each label comes with the labelled image and a confidence score, shown in the Red Alert; the threshold is tuned to favour recall; a Report with this label has a Suggested Priority of High. The AI Module does not confirm the Flag by itself, does not block the Resident from submitting, and does not reject the Report; Reports outside the Pilot Domain do not get this label from the AI. When a Group with a Pending Flag is merged into another Group (FR-10, FR-14), the target Group receives a Pending Flag if it has no Flag yet or its Flag is Removed or Resolved, and the open Tasks of the target Group go to On Hold; a Removed or Resolved Flag of the source group is not carried over.
  Label: none; Cut tier: Research (added after the brief, shares the model of FR-11); Assumption/pending confirmation: the list of hazardous and medical classes, favouring recall (supervisor); hazardous waste present means a Suggested Priority of High (team); open question 34.

FR-60: Image Labels for the two Image-AI Domains. The AI Module assigns the Image Label "rác" (waste) or "thoát nước" (drainage) with a confidence score to the images of every Report, including Reports that the Resident placed in another Domain; an image that matches no label has no Image Label. The Image Label is used only to suggest that the Admin or the Owner Officer correct the Category (FR-58); the suggestion appears when the Image Label belongs to a Domain different from the Domain the Resident chose and the confidence exceeds the threshold set in the configuration. The Image Label does not change the Category by itself, is not a condition of the routing rule table (FR-57), does not select the Handling Unit by itself, and does not create a Suggested Priority; when the Category is corrected, the Routing Suggestion is recomputed. The AI's label and the final Category are stored separately. When the AI Module fails, there is no Image Label; the Routing Suggestion still runs.
  Label: none; Cut tier: Cut-8; Assumption/pending confirmation: the Image Label is at Domain level, the Image Label runs for the images of every Report (supervisor); there is no data or metric yet for the "thoát nước" (drainage) label, the rate of wrong category-correction suggestions must be measured before switching it on (open question 30).

#### 5.4 Review and intake (business group 4)

Admin screens on the web; the Ward Officer does not see the Queue.

FR-13: Queue by Report Group. The Admin (web) views the Queue; each Group shows the Representative Report, the number of Reports, the Final Priority or the Suggested Priority (if any), the number of Flagged Images, and the labels "đang phân tích" (analysing), "chưa phân tích" (not analysed), "đề xuất gom" (merge proposal). The default sort is by Final Priority, or by Suggested Priority if there is none, then by oldest submission time; a Group with no priority at all is ranked as Medium; a Group with a Pending Hazard Flag always comes first with a red label, regardless of sort order and filters. The Queue can be filtered by Domain, Category, Priority and suggested Lead Unit. The Admin has a ward-wide list of Hazard Groups (every Group whose Flag is Pending or Confirmed, whatever its state; Pending first, then by oldest time the Flag was set); the Ward Officer has this list within the Groups they own. The default Representative Report is the earliest submitted Report with no Flagged Image (if all have one, it is the earliest submitted Report), and the Admin can change it; from a Group, the Admin can open every Report in the Group and the other open Groups within the configured radius (default 100 m); the Admin can correct the Category of a Report in the Queue, including following a suggestion from the Image Label (FR-58, FR-60). The Queue holds Groups at Submitted and Groups at Received or In Progress that still have Admin-only work (an undecided Flagged Image, or a locked Owner Officer); a Group at Submitted has no Final Priority yet, so the Final Priority is shown, read-only, only on rows of transferred Groups, with the source of the level; a Group with no level leaves the level cell empty (decisions 51, 52 of 23/12/2026).
  Label: CXM-1; Cut tier: Core (the Flagged Image part is dropped if step 2 is cut); Assumption/pending confirmation: the Queue sort order, the rule for choosing the Representative Report, the 100 m radius, the content and order of the Hazard Group list (decided by the team).

FR-14: Confirm merges, split and merge groups manually. The Admin (web) confirms or dismisses a Merge Proposal, splits one or more Reports out of a Group, and merges two Groups into one; only the Admin can do this, including for a Group already transferred to a Ward Officer (a Ward Officer who sees a wrong grouping informs the Admin). A split Report becomes a new single-member Group at Submitted; splitting is possible only from an open Report Group, not from a Completed or Closed Group. Merging is possible only when both Groups are at Submitted, or when a Group at Submitted is merged into a Group that is Received or In Progress; a merged Report takes the state of the target Group. Each confirmation, dismissal, split and merge records the actor and the time (FR-35).
  Label: CXM-1; Cut tier: Core; Assumption/pending confirmation: the condition for merging two Groups (team); only the Admin groups, splits and merges (ward).

FR-15: Decide on Flagged Images. The Admin (web) keeps or discards each Flagged Image. A discarded image is not shown to Task Assignees, is not used as a before image at Acceptance, and is deleted according to FR-41. When the Group has a Pending Hazard Flag, the Admin cannot discard an image carrying the label "nguy hại" (hazardous) or "y tế" (medical) until the Flag is confirmed or removed (FR-52). If every image of a Report is discarded: when the Group contains only that Report, the Admin cannot receive it and must reject it (FR-17); when the Group still has other Reports with valid images, the Admin rejects that Report, or receives the Group so that the Owner Officer sends a Supplement Request (FR-21).
  Label: none; Cut tier: the PRD does not place it in any tier; it only notes that it is dropped as a consequence when step 2 (FR-9) is cut; Assumption/pending confirmation: none.

FR-16: Receive and transfer a Report. The Admin (web) receives a Report Group and transfers it to a Ward Officer in one action: the Admin must select a Ward Officer who is not locked as the Owner Officer (FR-18), otherwise the Group cannot be received; every Report in the Group moves from Submitted to Received. The selection list shows the number of open Groups each Ward Officer currently owns; the system does not suggest a person. Every Submitter in the Group receives a Received notification (FR-32); the Owner Officer receives a notification of a new Group (FR-34). The Admin sees the Routing Suggestion (FR-58) for reference at intake; after the transfer, the Admin can still view the Group but does not set the Final Priority, does not assign Tasks and does not perform Acceptance.
  Label: none; Cut tier: Core; Assumption/pending confirmation: receive and transfer is one action; the Admin selects manually, with the number of open Groups shown (ward); open questions 16 (how to close a Received Group that needs no handling), 47 (criteria for choosing the Ward Officer, whether a suggestion is needed).

FR-17: Reject a Report. The Admin (web) rejects a Report at Submitted, with a mandatory reason; the Report goes to Rejected and its state can no longer change. Rejecting a Report in a multi-member Group splits that Report out of the Group; the remaining Reports stay unchanged. The Submitter receives a notification with the reason (FR-32) and can still see the reason after the detailed data has been deleted (FR-41). When the Group has a Pending Hazard Flag, the Admin cannot reject any Report of the Group until the Flag is confirmed or removed (FR-52).
  Label: none; Cut tier: Core; Assumption/pending confirmation: none.

FR-18: Owner Officer of a Report Group. The system records one Owner Officer for each Received Group: the Ward Officer to whom the Admin transfers the Group (FR-16). A Ward Officer sees and acts only on the Groups for which they are the Owner Officer (Group detail, Tasks, hotspot map, dashboard, statistics); they do not see the Queue or the Groups of other Ward Officers; the Owner Officer receives notifications about the Tasks of the Group (FR-34). The Admin can transfer an open Group again to another Ward Officer, with history recorded, and the old and new Owner Officers receive a notification; a Ward Officer cannot transfer it themselves. When the Admin locks a Ward Officer who still owns open Groups, the Admin sees the number of those Groups in order to transfer them again.
  Label: CXM-4; Cut tier: Cut-6 (the PRD writes "transfer of ownership (FR-18)"); Assumption/pending confirmation: only the Admin transfers ownership again; when a Ward Officer who still has open Groups is locked, the Admin transfers them again (ward); open questions 4, 47.

#### 5.5 Handling by the Ward Officer (business group 5)

Ward Officer screens on the web, only on the Groups they own.

FR-19: Set the Final Priority. The Ward Officer (web) sets or changes the Final Priority (Low, Medium, High) of a Report Group in every Domain, from the moment the Group is transferred to them (Received or In Progress); the Admin does not set the Final Priority. The Suggested Priority and the Final Priority are stored separately; the Final Priority is stored with the person who set it and the time; each change is recorded in the history (FR-35). For the Pilot Domain, the interface shows the Suggested Priority and the waste types detected next to the Final Priority selector. A Group must have a Final Priority before a Task is assigned.
  Label: none; Cut tier: Core; Assumption/pending confirmation: a Final Priority is mandatory before assignment (ward); decision 5 (who sets the Final Priority) is pending ward confirmation.

FR-20: Record a Field Verification. The Ward Officer (web, usable in a phone browser to take photos, NFR-7) records the Field Verification result (notes, images) on a Report Group at Received. The result is shown to the Assignee when viewing the Task (FR-42). Field Verification is not mandatory before assigning a Task.
  Label: none; Cut tier: Cut-6; Assumption/pending confirmation: Field Verification is not mandatory (ward).

FR-21: Request supplementary information. The Ward Officer (web) sends a Supplement Request to the Submitter of a Report at Received or In Progress; the Submitter replies with text and images in the Mini App. It cannot be sent for a Report at Submitted, Completed, Rejected or Closed; an open Supplement Request closes automatically when the Group goes to Closed. The supplementary information is attached to the exact Report of that Submitter, even when the Report belongs to a multi-member Group; a Resident can supplement only while a Supplement Request is open; there is no free supplement button. The Owner Officer receives a notification when the Submitter replies (FR-34).
  Label: none; Cut tier: Cut-7; Assumption/pending confirmation: none.

FR-22: Track Task progress. The Ward Officer (web) views the state, Deadline and history of every Task of the Groups they own, and changes the Deadline of an open Task. The Task list can be filtered by task state, Handling Unit, Assignee, overdue Tasks, nearly overdue, unread, not handled (FR-62). The Group detail shows every parallel Task, one line per Task: Unit, lead or supporting role, Assignee, state, Deadline, Read milestone and Handled milestone with their times; plus the Citizen-Replied milestone of the Group. Changing the Deadline records history and notifies the Assignee.
  Label: CXM-4; Cut tier: the Deadline-change part: Cut-7 (setting a new Deadline when the Flag is removed belongs to FR-52 and is not cut with it); the view and filter part: the PRD names no tier; Assumption/pending confirmation: the Ward Officer can change the Deadline (ward); decisions 8 and 13 are pending ward confirmation.

#### 5.6 Task assignment (business group 6)

FR-23: Assign a Task to one Task Assignee. The Ward Officer (web) assigns a Task for a Report Group at Received or In Progress, selecting the Handling Unit, one Task Assignee of that unit as the Assignee, and the Deadline; the Task is at Assigned and the Assignee receives a notification (FR-33). The Deadline is prefilled with 10 working days from the time of assignment, or 1 working day if the Final Priority is High; it can be edited; the two values and the working-day calendar are in the configuration; a Task cannot be assigned when the Deadline is missing or in the past. A Task cannot be assigned when that Unit already has an open Task in the Group (different Units can be assigned in parallel), when the Group is a Hazard Group (FR-53) or is Closed: the assign button is disabled and shows the reason; this rule also applies to FR-25. Each Group has exactly one Lead Unit among its open Tasks: the first Task is the lead if nothing else is chosen, and the lead can be changed when the old lead Task closes. The Assignee selection list contains only officers of the selected Unit and shows the number of open Tasks of each person; a Unit in off-system coordination mode has no Assignee and follows FR-59.
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: High uses the 1-working-day emergency value of Decision 132/2026/QĐ-CTUBND (ward; open question 29); showing the number of open Tasks (team); decision 8 (the Deadline replaces the SLA table) is pending the ward.

FR-25: Reassign a Task. The Ward Officer (web) assigns a new Task to the same Unit or another Unit after the previous Task has closed at Declined (reason accepted) or Cancelled. The new Task has a new Assignee and Deadline; the old Task stays unchanged in the history. The Report keeps its current state (Received or In Progress). Reassignment is not possible when the Group is a Hazard Group (FR-23).
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: none.

FR-43: Withdraw a Task. The Ward Officer (web) withdraws a Task at Assigned, Accepted, Returned or On Hold, with a mandatory reason; the Task goes to Cancelled and its state can no longer change. The Assignee receives a notification with the reason (FR-33); the Report keeps its current state and the Submitter receives no notification; if, after the withdrawal, every remaining Task is Approved, the Group goes to Completed. A Task at Submitted cannot be withdrawn (Acceptance must come first, FR-30), unless the Submitted Task has been moved to On Hold because of a Hazard Flag (FR-53). When the Ward Officer confirms the Hazard Flag (FR-52), the system withdraws the On Hold Tasks of the Group with the reason "Phát hiện chất thải nguy hại" (Hazardous waste detected), recording the actor as the Ward Officer who confirmed.
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: add the Cancelled state (ward confirms; open question 20).

#### 5.7 Accepting or declining a Task (business group 7)

FR-42: Task Assignee views their own tasks. The Task Assignee (mobile app) views the list and detail of the Tasks for which they are the Assignee; the list can be filtered by task state and overdue Tasks. The first time the Assignee opens the detail, the system records the Read milestone (FR-62). The detail includes: before images (except discarded images), location on the map, description, Category, Final Priority, Deadline, lead or supporting role, the other Units handling the same Group, the Field Verification result (if any), the reasons of previous returns, the Companions of the latest submission (if any). The Assignee has the button "Báo chất thải nguy hại" (Report hazardous waste) on a Task at Assigned, Accepted or Returned (FR-51). A Task at On Hold shows the red alert "Dừng xử lý, không tiếp xúc chất thải" (Stop handling, do not touch the waste); if the Task belongs to the Pilot Domain, the alert adds the sentence "Gọi ngay cho đơn vị đang dọn để dừng lại" (Call the unit that is cleaning now to stop it) and the button "Gọi Công ty môi trường" (Call the Environmental Company) when the configuration has a number (FR-64); when calling from there, the app asks nothing and records no milestone; there is no accept, decline or submit Evidence button; an Evidence draft waiting to be resent for a Task that has gone to On Hold or Cancelled cannot be sent; the app states the reason and keeps the draft.
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: none.

FR-26: Accept a Task. The Assignee (mobile app) accepts a Task at Assigned; the Task goes to Accepted. If the Report Group is at Received, every Report in the Group moves to In Progress and every Submitter receives a notification.
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: none.

FR-27: Decline a Task with a reason. The Assignee (mobile app) declines a Task at Assigned, with a mandatory reason (without a reason the Task cannot be declined); the Task goes to Declined and remains an open Task until it is reviewed. The Owner Officer receives a notification that the reason needs review (FR-34). A Task that is already Accepted cannot be declined.
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: declining is possible only at Assigned (team).

FR-28: Review the decline reason. The Ward Officer (web) accepts or does not accept the decline reason of a Task at Declined. Accepted: the Task closes, stays Declined, and the Ward Officer is taken to the reassignment step (FR-25). Not accepted: the Task goes to Accepted with the same Assignee and Deadline. The Assignee receives a notification of the review result in both cases (FR-33). When the Group is a Hazard Group, the reason can only be accepted; "không chấp nhận" (do not accept) is disabled until the Flag goes to Removed or Resolved (FR-53).
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: "người được giao tiếp tục" (the assigned person continues) means Declined goes to Accepted, not back to Assigned (ward).

#### 5.8 Acceptance (business group 8)

FR-29: Submit Evidence. The Assignee (mobile app) submits Evidence for a Task at Accepted or Returned; submission is not possible without at least one after-handling image. Evidence images must be taken directly in the app, with the GPS location and the capture time. The Task goes to Submitted; the Owner Officer receives a notification (FR-34). When submission fails because of network loss, the Evidence is kept as a draft for resubmission (NFR-10).
  Label: CXM-2, CXM-3; Cut tier: Core; Assumption/pending confirmation: Evidence images must be taken directly (ward).

FR-24: Record Companions. The Assignee (mobile app) can record Companions when submitting Evidence: only Task Assignees of the same Unit as the Task who are not locked, other than the Assignee themselves, can be selected; selecting no one is allowed. Each submission, including a resubmission after a return, stores its own list of Companions; the history keeps the earlier lists. Companions do not see the Task in the app and take no action on it; they receive only one kind of notification, when the Task moves to On Hold (FR-33). The Task details on the web and the Acceptance screen show the Companions of the latest submission. Replaces the Task Team from 24/12/2026 (decision 58); the PRD places FR-24 in §5.8.
  Label: CXM-2; Cut tier: Cut-4 (when cut, no Companions are recorded); Assumption/pending confirmation: Companions are selected only within the same Unit (team).

FR-30: Field Inspection and Acceptance. The Ward Officer (web, usable in a phone browser) views the before images (from the Reports in the Group) and the after images (from the Evidence) side by side, records the Field Inspection result, then approves or returns a Task at Submitted; the Admin does not take part. Approve: the Task goes to Approved; if every other Task of the Group is Approved or closed and the Group is not a Hazard Group, every Report in the Group goes to Completed and every Submitter receives a notification with at least one after-handling image (taken from the Evidence of the Lead Unit); if open Tasks remain, the Group stays In Progress. Return: a reason is mandatory; the Task goes to Returned; the Reports stay In Progress; the Assignee receives a notification with the reason. The Field Inspection result (notes, images) is stored with the Acceptance decision; recording it before approval is not mandatory.
  Label: CXM-2, CXM-3; Cut tier: Core; Assumption/pending confirmation: recording the Field Inspection result is not mandatory (ward); open question 32.

#### 5.9 Tracking and notifications (business group 9)

FR-31: Resident looks up progress. The Resident (Mini App) views the list of Reports they have submitted, the current state, the timestamps of state changes, the rejection reason (if any) and the after-handling image when Completed. A Resident sees only their own Reports, and does not see the Reports of other Submitters in the same Group, including images; they do not see the Task Assignee's name, the Handling Unit or the Task content. A Closed Report shows "Ngoài thẩm quyền của phường" (Outside the ward's jurisdiction), the Ward Officer's note if any, and the city's 1022 hotline. A Report in a Group with a Confirmed Hazard Flag shows the label "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng" (Hazardous waste present, the ward is coordinating with the competent unit) and safety advice, with the numbers 115 and 114.
  Label: CXM-3; Cut tier: Core; Assumption/pending confirmation: the Resident does not see Task information (ward); does not see other people's Reports in the same Group (team).

FR-32: Notifications to the Submitter. The system sends a notification to the Submitter at each change of Report state, including the Submitters of Reports that were merged into a group: Received, In Progress, Completed (with the after-handling image), Rejected (with the reason), Closed (with the information in FR-31), and when there is a Supplement Request. Several parallel Tasks do not generate several notifications; each Submitter in a Group of n members receives exactly one notification for each state change of the Group. There is a notification when the Hazard Flag changes to Confirmed (with safety advice); a Submitter whose Report is merged into a Group that has a Confirmed Flag receives this advice at the time of the merge; when a Confirmed Flag is removed, the Submitters who were warned receive a correction notification; there is no notification while the Flag is Pending or when a Pending Flag is removed. In v1 a notification to the Submitter is an item in the notification list of the Mini App (FR-44), not pushed to the phone.
  Label: CXM-3; Cut tier: Core; Assumption/pending confirmation: open question 32 (whether a separate written reply is needed).

FR-33: Notifications to the Task Assignee. The system sends notifications to the Assignee on Task events, and to the Companions when the Task moves to On Hold: a new Task; a result of the decline-reason review; returned (with the reason); nearly overdue (FR-39); Deadline changed (FR-22); Task withdrawn (FR-43). The reminder for a Task unread past the Read Deadline (FR-63) is sent only to the Assignee. There is a high-priority notification when a Task moves to On Hold (content: stop handling, do not touch the waste, leave the site; if the Task belongs to the Pilot Domain, it adds "Gọi ngay cho đơn vị đang dọn để dừng lại" (Call the unit that is cleaning now to stop it) with the phone number from the configuration) and when a Task returns to its previous state after the Flag is removed (FR-53). A notification opens directly to the related Task in the mobile app. The On Hold notification sent to Companions is the exception: it carries the full content in the notification itself and does not open the Task details (FR-24).
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: two events (Deadline change, withdrawal) added beyond decision 11 (team).

FR-34: Notifications to the Ward Officer. The system notifies the Owner Officer when the Admin transfers a Group to them, when Evidence is submitted, when a Task is declined, when a Task is overdue, when the Submitter replies to a Supplement Request, and when an off-system coordination Task (FR-59) passes its Deadline without a recorded result. Notifications are shown in the web with an unread count; no email and no SMS in v1. Notifications about a declined Task and an overdue Task stay visible until they are handled. The Admin has no event notifications: the Admin sees the number of Groups at Submitted in the Queue (decision 53 of 23/12/2026) and the Red Alert; the Red Alert appears for every active Admin and the Owner Officer of that Group (FR-51).
  Label: CXM-4; Cut tier: Core; Assumption/pending confirmation: Ward Officers receive notifications only in the web; the Admin receives no separate notifications (ward); notifications that need handling do not hide by themselves (team); open question 26.

FR-44: In-app notification list. The Resident (Mini App) and the Task Assignee (mobile app) review every notification received, mark it as read, and open the related Report or Task. Every notification in FR-32 and FR-33 is in the list, even when the push notification could not be delivered (NFR-6). The list shows the unread count.
  Label: none; Cut tier: Core; Assumption/pending confirmation: none.

FR-45: Resident rates the handling result. The Submitter (Mini App) rates the handling result of their Report from 1 to 5 stars (integer) when the Report is at Completed; rating is optional. Each Submitter rates once for each of their Reports, without editing, including the Submitters of Reports that were merged into a group. The Ward Officer can see the score in the Report Group detail and the average score in the statistics (FR-37). A low score does not reopen the Report; the Report stays at Completed.
  Label: none; Cut tier: Cut-5; Assumption/pending confirmation: each Submitter rates once, without editing; the score is shown to the Ward Officer in the Group detail and FR-37 (team).

FR-35: Report and Task history. The system records, with the actor and the time, every change: Report state, Task state, Final Priority, Deadline, ownership, Merge Proposals, group splits or merges, Routing Suggestions and the Ward Officer's decision, closing a Group as Out of Jurisdiction, the Hazard Flag state with its source, Hazard Closure, the tracking milestones in FR-62. The Admin, the Owner Officer and the Ward Leader can view the full history of a Report Group. The history cannot be edited or deleted through the interface, not even by the Admin. The data must be sufficient to compute the time from submission to Completed and the figures in FR-38.
  Label: none; Cut tier: Core; Assumption/pending confirmation: none.

FR-61: Ward Leader views everything, view only. The Ward Leader (web) views every Report Group in every state, every Task of the ward, the history (FR-35), the Assignee tracking milestones (FR-62), the hotspot map, the dashboard and the statistics; they see the same content as the Admin on the viewing screens (Queue, Group and Report detail, Task list, Hazard Group list), with no limit by Domain or Handling Unit. The Ward Leader has no action that changes business data, catalogues or configuration (no receiving, rejecting, grouping, splitting, setting the Final Priority, assigning, withdrawing, Acceptance, closing a Group, confirming or removing a Flag); the rule is checked on the server (NFR-4), not only by hiding buttons; they can change only their own password and profile. The Ward Leader cannot reopen the hidden data of Rejected Reports and discarded images (FR-41); they receive no notifications and do not see the Red Alert bar in v1. Ward Leader accounts are created by the Admin (FR-3); the consent text in FR-8 names the Ward Leaders of the Ward People's Committee in the list of people who can view.
  Label: CXM-4; Cut tier: Core; Assumption/pending confirmation: every Ward Leader views every Domain; the Ward Leader receives no notifications in v1 (ward; open question 33).

FR-62: Track the Assignee: read, handled, citizen replied. The system records the Read milestone and the Handled milestone for each Task of a Handling Unit in in-system mode, and records the Citizen-Replied milestone for each Report Group; the Admin and the Ward Leader view every Task, the Ward Officer views within the scope of FR-22, and a Task Assignee cannot view other people's milestones. Read milestone: the first time the Assignee opens the Task detail in the mobile app; if they accept, decline or report hazardous waste while there is no milestone yet, it is recorded at that time; a push notification reaching the device or marking as read in the notification list does not count. Handled milestone: the time of the most recent Evidence submission, shown only when the Task is at Submitted or Approved; any other state (including Returned, On Hold, Cancelled) shows "chưa xử lý" (not handled). Citizen-Replied milestone: recorded on the Group when the Group goes to Completed or Closed and the result notification has been sent to every Submitter; shown in the Group detail and on the Task line of the Lead Unit; there is no written reply composed by an officer and no separate deadline for replying to the citizen. The Task list can be filtered by "chưa đọc" (unread), "chưa xử lý" (not handled), Handling Unit and Assignee; the milestones are shown with their times, including the Environmental Company notified milestone (FR-64); an off-system coordination Task shows the times "đã báo" (notified) and "đã ghi kết quả" (result recorded) in the same position; the milestones are written to the history and cannot be edited through the interface.
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: "người phụ trách" (the person in charge) is the Assignee; "đã xử lý" (handled) means Evidence has been submitted; "đã trả lời công dân" (citizen replied) means the result notification has been sent, with no separate deadline (all three pending the ward; open questions 32, 33).

FR-64: Record the Environmental Company notified milestone. The Assignee (mobile app) calls the Environmental Company from the app and records the Environmental Company notified milestone; the Admin, the Ward Officer and the Ward Leader (web) view the milestone to track progress. It applies only to Tasks with an Assignee in a Group of the Pilot Domain. When the Task is at Accepted or Returned, the Task details have the button "Gọi Công ty môi trường" (Call the Environmental Company), which opens the phone's dialer with the number from the configuration prefilled; when the configuration has no number, the button is not shown. Pressing call does not record the milestone; when the Assignee returns to the app, the app asks "Đã báo được chưa?" (Have you notified them?): "Đã báo" (Notified) opens the milestone form with the channel "gọi điện" (phone call) prefilled; "Chưa" (Not yet) records nothing. The Assignee can also record the milestone without the call button, like "đã báo" (notified) in FR-59: channel (phone call, in person, written document), an optional note, and the time is the system time when saving. Notifying again records one more time; the milestone shows the latest one, and the earlier ones are in the history (FR-35); it cannot be edited or deleted through the interface. The milestone is optional: Evidence can still be submitted without it (FR-29); the system sends no reminder; the milestone does not go into the dashboard, the statistics or the SM figures (FR-37, FR-38). The milestone is shown next to the Read milestone and the Handled milestone, in the same place and with the same viewing scope as FR-62; when there is no milestone it shows "—". Decision 59, 24/12/2026.
  Label: CXM-2; Cut tier: Cut-4 (when cut, there is no call button and no milestone; the On Hold alert still keeps the sentence "Gọi ngay cho đơn vị đang dọn để dừng lại" (Call the unit that is cleaning now to stop it)); Assumption/pending confirmation: only waste cleanup needs the Environmental Company to be notified (ward); the milestone is recorded only at Accepted or Returned (team).

#### 5.10 Hotspot map, dashboard and statistics (business group 10)

Two data scopes: ward-wide for the Admin and the Ward Leader; the part they own for the Ward Officer.

FR-36: Hotspot map. The Admin, the Ward Officer and the Ward Leader (web) view a map of Report density in the ward, filtered by Domain, Category, Report state and time range. The Admin and the Ward Leader see the whole ward; the Ward Officer sees only Reports of the Groups they own (FR-18). A Rejected Report whose detailed data has been deleted is shown by Area, not by exact coordinates. Clicking a point opens the corresponding Report Group.
  Label: CXM-1; Cut tier: Cut-1; Assumption/pending confirmation: open questions 1, 35.

FR-37: Dashboard and statistics. The Admin, the Ward Officer and the Ward Leader (web) view figures by Category, Report state, Priority, Area, handling time, overdue Tasks and rejected Reports, within a selectable time range. The Admin and the Ward Leader see the whole ward; the Ward Officer sees only the figures of the Groups they own (excluding rejected Reports and Groups not yet transferred). Handling time is counted from the moment the Group goes to Received until Completed; Closed Groups are not counted in handling time; every figure can be recomputed from the history (FR-35); the figures for rejected Reports remain correct after the detailed data is deleted (FR-41). In addition: the Submitters' average rating by Category and Area; the number of Closed Groups by Category; the number of Tasks, handling time and on-time rate by Handling Unit; the median time from assignment to the Read milestone and to the Handled milestone, and the number of Tasks that were reminded as read-overdue, by Handling Unit; the number of Hazard Flags by source and outcome (confirmed, removed), and the time from the Flag to confirmation and to Hazard Closure.
  Label: CXM-1; Cut tier: Cut-3 (FR-38 is kept); Assumption/pending confirmation: the definition of handling time (team); open question 1.

FR-38: Figures for measuring the success criteria. The system records and exports the figures for SM-1 to SM-4 and exports the history (FR-35) to compute SM-R4. It must record: the times the Admin opens and closes the detail of each Report in a Group before receiving or rejecting (SM-1); the AI's Merge Proposals and the final Groups after the Admin confirms, dismisses, splits and merges (SM-2); the time of the Evidence submission that is approved (SM-3); the first time the Submitter opens the Report after the Report goes to Completed or Closed (SM-4); the Routing Suggestion and the final list of Units the Ward Officer assigns (SM-R6); the AI's "nguy hại" (hazardous) and "y tế" (medical) labels and the decision to confirm or remove the Flag (SM-C5, SM-R5). The figures are exported to CSV; only the Admin can export.
  Label: none; Cut tier: Core; Assumption/pending confirmation: CSV export; only the Admin exports CSV (team).

#### 5.11 Scheduled automatic jobs (business group 11)

FR-39: Nearly-overdue reminder. The System Timer reminds the Assignee when a Task at Assigned, Accepted or Returned has 24 hours left until the Deadline (default value 24 hours, set in the configuration). A Task whose Deadline is less than 24 hours from the time of assignment is reminded immediately on assignment. Each Task receives only one reminder per Deadline. Tasks at Submitted, Declined, Approved, Cancelled or On Hold are not reminded.
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: the 24-hour reminder value (ward); a near Deadline is reminded immediately (team).

FR-40: Overdue alert. The System Timer marks overdue Tasks and notifies the Owner Officer; the overdue notification is sent once per Deadline. The overdue label is shown in the Ward Officer's list (FR-22) and the Task Assignee's list (FR-42). A Task at Submitted awaiting Acceptance is not marked overdue; if it is Returned after the Deadline, it is overdue immediately. A Task at On Hold is not marked overdue; when it returns after the Flag is removed, the Task cannot have a Deadline in the past (FR-52).
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: none.

FR-63: Unread Task reminder. The System Timer reminds the Assignee when a Task at Assigned has no Read milestone after the Read Deadline counted from the time of assignment; the default Read Deadline is 4 hours, counted by the clock (not by the working-day calendar), set in the configuration. Each Task receives only one unread reminder; the reminder is sent as a push notification and is in the notification list (FR-33, FR-44). After the reminder, the Task carries the label "quá hạn đọc" (read overdue) in the lists of the Ward Officer and the Ward Leader; the label disappears when there is a Read milestone or the Task leaves Assigned; the Owner Officer receives no separate notification. Only Tasks at Assigned of in-system Units are reminded; off-system coordination Tasks are not reminded; when a Task returns to Assigned from On Hold, the Read Deadline is counted again from the time of return, and a Task already reminded before the pause is not reminded a second time.
  Label: CXM-2; Cut tier: Core; Assumption/pending confirmation: the Read Deadline is 4 hours by the clock; read-overdue only shows a label (ward; open question 33).

FR-41: Hide and delete expired data. Rejected Reports and images discarded by the Admin (FR-15) are hidden immediately from every screen (Queue, map, statistics, the Resident's app); after 90 days, the System Timer deletes their images, description, exact coordinates and typed location. During those 90 days the Admin can reopen the hidden data when a complaint must be answered, and each reopening is recorded in the history (FR-35). After deletion, a Rejected Report still keeps its Category, rejection reason, time and Area; the Submitter can still see the reason. A Flagged Image on which the Admin has not yet decided is not hidden or deleted; deleted data cannot be restored and does not appear in backups created after the deletion time. Rejected Reports and discarded images are not used as training or evaluation data, not even during the 90 hidden days.
  Label: none; Cut tier: Core (the discarded-image deletion part is dropped if step 2 is cut); Assumption/pending confirmation: only the Admin reopens hidden data (ward); Flagged Images not yet decided are not hidden or deleted (team); how old backups are handled (architecture); the 90-day basis under the 2011 Law on Complaints is pending the supervisor or the ward (open question 22).

#### 5.12 Routing, out of jurisdiction and hazardous waste (business group 12)

**A. Routing**

FR-57: Routing rule table. The Admin (web) manages the routing rule table: the default Lead Unit for each Domain (exactly one; the default at installation is the Economy, Infrastructure and Urban Affairs Division for all 5 Domains) and the rules that add Supporting Units. Each supporting rule consists of conditions and one Supporting Unit; the conditions are combined with "and" from Category, keywords in the description (compared after removing diacritics, in lower case), submission time window and Hazard Flag; a rule with no condition means "always" for that Domain; the Image Label is not a condition. The default data is the table in §3 of `de-xuat-phan-luong-2026-10-29.md`; the default night window is 22:00 to 06:00. Editing the table applies only to Groups received after the edit; Routing Suggestions already created do not change; each edit is recorded in the history. No machine-learning model is used for routing.
  Label: CXM-2; Cut tier: Routing/Jurisdiction/Safety; Assumption/pending confirmation: the rule table and the default night window are pending ward confirmation (open question 24).

FR-58: Routing Suggestion and confirmation. The system creates a Routing Suggestion for each Report Group: one Lead Unit and zero or more Supporting Units, each unit with a readable reason (for example "từ khóa: karaoke" (keyword: karaoke), "gửi lúc 23:10" (submitted at 23:10), "Cờ nguy hại" (Hazard Flag)); a Group that matches no supporting rule has only the Lead Unit. The Suggestion is created when the Report enters the Queue, and is recomputed when the AI Module result arrives, when the Group merges in another Report, or when the Admin or the Owner Officer corrects the Category; it is computed on the union of the Reports of the Group. The Ward Officer (web) removes or adds units, changes the Lead Unit, then presses assign; the system opens the Task assignment step (FR-23, FR-59) for each selected unit. The Image Label (FR-60) only suggests correcting the Category; it does not change it by itself. The Suggestion and the final list of units are stored separately to measure SM-R6; when the AI Module fails, there is still a Suggestion from Category, keywords and submission time.
  Label: CXM-2; Cut tier: Routing/Jurisdiction/Safety (the part that suggests correcting the Category from the Image Label: Cut-8; the rule table is not affected); Assumption/pending confirmation: the image label only suggests correcting the category (team).

FR-59: Off-system coordination Task. The Ward Officer (web) assigns a Task to a Handling Unit in off-system coordination mode (by default the Ward Police) and records by hand that the unit was notified and the result; the Task has no Assignee, sends no notification to anyone other than the Owner Officer, and its Deadline is prefilled as in FR-23. Recording "đã báo" (notified) with the time, the channel (phone call, in person, written document) and a note: the Task goes to Accepted, and a Group at Received goes to In Progress. Recording the result reported back by the unit with a note, and images if any: the Task goes to Approved; or it is withdrawn according to FR-43. There is no mandatory Evidence, no Acceptance and no On Hold; when the Deadline passes without a result, the Owner Officer is notified (FR-34). An off-system coordination Task cannot be the Lead Unit.
  Label: CXM-2; Cut tier: Routing/Jurisdiction/Safety; Assumption/pending confirmation: an off-system unit does not lead (team); open question 24.

**B. Out of Jurisdiction**

FR-56: Close a Group as Out of Jurisdiction. The Admin (web) closes a Report Group at Submitted, and the Owner Officer (web) closes a Group at Received or In Progress, with the reason "Ngoài thẩm quyền" (Out of Jurisdiction) and an optional note (free text). The Group goes to Closed; every Submitter receives a notification with the note (FR-31, FR-32). The Group cannot be closed when it has an open Task (the Task must first be withdrawn according to FR-43, or the decline reason reviewed according to FR-28), and a Hazard Group cannot be closed. Closed is a final state: no reopening, no new Report grouped into it; WRMS has no directory of agencies, does not store document numbers and does not track the result at higher levels.
  Label: CXM-2, CXM-3; Cut tier: Routing/Jurisdiction/Safety; Assumption/pending confirmation: Closed cannot be reopened; the Admin closes when the Group is at Submitted, the Owner Officer closes after the transfer (ward); open question 23.

**C. Hazardous waste**

FR-51: Hazard Flag and Red Alert. The system sets a Hazard Flag on a Report Group from four sources: (1) the AI Module (FR-50); (2) the Assignee presses "Báo chất thải nguy hại" (Report hazardous waste) in the mobile app, with at least one image taken directly in the app and a note; (3) the Admin sets it manually on a Group at Submitted, or the Owner Officer sets it manually on a Group at Received or In Progress, with a reason (the system creates a Pending Flag and confirms it immediately in the same action, so open Tasks pass through On Hold and then go to Cancelled); (4) merging a Group with a Pending Flag into another Group. Setting a Pending Flag moves every open Task of the Group at Assigned, Accepted, Submitted or Returned to On Hold (FR-53). The Red Alert is a fixed red bar on every web page of every Admin account that is not locked and of the Owner Officer of that Group, stating the source, Category, address, time since the Flag was set, the label and the labelled image (if the source is the AI), the Merge Proposal awaiting review and the open Tasks of the target Group (if any), and a button to open the Group; the bar is shown according to the Flag state (a person who logs in later still sees it), cannot be dismissed with "đã đọc" (read), and goes away only when the Flag is confirmed or removed. If the browser has granted permission, the web raises a browser notification and an alert sound when there is a new Red Alert; no SMS, email or Zalo in v1. Each Group has at most one Flag: a new source arriving while the Flag is Pending or Confirmed is only added to the existing Flag; a new source arriving while the Flag is Removed or Resolved brings the Flag back to Pending.
  Label: none; Cut tier: Routing/Jurisdiction/Safety (the browser notification and alert sound part: Cut-8); Assumption/pending confirmation: the Red Alert is web-only in v1 (ward; open questions 26, 33).

FR-52: Confirm or remove a Hazard Flag. The Admin (for a Group at Submitted) or the Owner Officer (for a Group already transferred) confirms or removes a Pending Flag on the web; the Owner Officer can remove a Confirmed Flag. While the Group still has a Merge Proposal awaiting review, the confirm button and the remove button are disabled until the Admin confirms or dismisses the Merge Proposal (FR-14); when the Admin confirms on a Group at Submitted, the Admin must select the Owner Officer in the same action, and the Group is received first (FR-16). Confirm: the Flag goes to Confirmed; every On Hold Task of the Group moves to Cancelled (FR-43); a Group at Received goes to In Progress; every Submitter is notified (FR-32); off-system coordination Tasks stay unchanged. Remove a Pending Flag: a reason is mandatory; if the sources include a Task Assignee, at least one new image taken at the site, with time and location, is also mandatory; if the source is only the AI Module or a group merge, the Flag can be removed at the desk, choosing an existing image of the Report as proof; the Flag goes to Removed, On Hold Tasks return to their state before the pause, and if the Deadline has passed the Ward Officer must set a new Deadline in the same action (independent of FR-22); the Assignee is notified (FR-33). Remove a Confirmed Flag: a reason and a new image taken at the site are mandatory; the Group returns to the normal flow; the Submitters who were warned receive a correction notification. Every confirmation and removal is recorded in the history; the AI's label and the decision of the person who confirms or removes are stored separately (FR-38).
  Label: none; Cut tier: Routing/Jurisdiction/Safety; Assumption/pending confirmation: removing a Flag that comes only from the AI does not require a site visit; the Admin handles the Flag while the Group is at Submitted, the Owner Officer after the transfer (ward).

FR-53: Lock internal assignment for Hazard Groups. The system blocks assigning and reassigning Tasks for a Group with a Pending or Confirmed Flag (FR-23, FR-25); the lock is checked on the server, not only by hiding the button; the assign button shows the reason "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn" (Signs of hazardous waste: the ward coordinates with the competent Unit, officers do not clean up themselves). On Hold Task: the Assignee cannot accept, decline or submit Evidence; the Ward Officer cannot approve or return; the Deadline stops counting, with no reminder and no overdue (FR-39, FR-40). A Hazard Group with a Task at Declined not yet reviewed: the Ward Officer can only accept the reason (FR-28). The lock opens only when the Flag goes to Removed or Resolved; no role, including the Admin and the Ward Officer, can bypass the lock without changing the Flag state.
  Label: none; Cut tier: Routing/Jurisdiction/Safety; Assumption/pending confirmation: add the On Hold state (decided by the team).

FR-55: Hazard Closure. The Ward Officer (web, usable in a phone browser) records the Hazard Closure for a Group with a Confirmed Flag, after the hazardous waste has been collected under the ward's procedure (outside the system). At least one site image taken directly, with time and location, and one conclusion, "hiện trường sạch" (site clean) or "còn chất thải thông thường" (ordinary waste remains), are mandatory; the note is optional. "Hiện trường sạch" (site clean): the Flag goes to Resolved; if the Group has no open Task left, the Group goes to Completed and every Submitter receives a notification with the image (FR-32). "Còn chất thải thông thường" (ordinary waste remains): the Flag goes to Resolved; the Group stays In Progress; the assignment lock opens (FR-53); the Ward Officer assigns a Task to clean up the rest under the normal flow, and the closure image is used as the before image at the Acceptance of that Task (FR-30). WRMS does not record minutes, hazardous-waste documents or the name of the collecting unit in separate fields.
  Label: none; Cut tier: Routing/Jurisdiction/Safety; Assumption/pending confirmation: open question 25 (which unit the ward coordinates with, who cordons off the site).

### NonFunctional Requirements

- NFR-1 Response on submission. After the images finish uploading, the app confirms receipt of the Report within 5 seconds for 95% of submissions, without waiting for the AI Module. (Assumption decided by the team.)
- NFR-2 Analysis time. The AI Module returns the result for 95% of Reports within 2 minutes while it is working; beyond 10 minutes the Report carries the label "chưa phân tích" (not analysed) (FR-12). (Assumption decided by the team.)
- NFR-3 Scale. Designed for about 100 Reports per month; runs stably with a peak of 50 Reports per day and 20 officer accounts in concurrent use. Labels CXM-1, CXM-4. (Assumption decided by the team.)
- NFR-4 Authorisation. Every API and screen checks the role. The Admin reads every Group, Task, hotspot map, dashboard and ward-wide statistics; apart from administration, the Admin can write only the review actions in §5.4 and the actions on Groups at Submitted (FR-51, FR-52, FR-56); the Admin does not set the Final Priority, does not assign Tasks and does not perform Acceptance. A Ward Officer reads and writes only on Groups for which they are the Owner Officer (including map, dashboard, statistics) and does not see the Queue. A Resident reads only their own Reports. A Task Assignee reads only the Report Group of a Task for which they are the Assignee, with the list of other Units handling the same Group; they do not read the Task content of other units and do not view the shared Queue. The Ward Leader reads everything the Admin can read on the business screens, except data hidden under FR-41; the APIs that write business data, catalogues and configuration reject Ward Leader accounts; the Ward Leader changes only their own password and profile. Label CXM-4.
- NFR-5 Security. Every connection uses HTTPS; passwords are stored hashed; images can be downloaded only through a permission-checked path, with no public path. A web session expires after 8 hours of inactivity; an account is locked out of login for 15 minutes after 5 consecutive wrong entries.
- NFR-6 Fallback notification. A push notification that cannot be delivered is still in the in-app notification list (FR-44) or on the web (FR-34).
- NFR-7 Language and platforms. Vietnamese interface; three interfaces: Zalo Mini App (Resident), mobile app for officers (Task Assignee), web (Ward Officer, Ward Leader, Admin). The Mini App and the mobile app follow the system font size; the web runs on recent Chrome and Edge, on screens from 1366 px wide. The mobile app targets Android first, installed by APK; iOS is done only if time remains. The screens where the Ward Officer takes photos at the site (FR-20, FR-30, FR-52, FR-55) are usable in a phone browser via `<input type="file" accept="image/*" capture>`; the Ward Officer does not log in to the mobile app; on the web, "chụp trực tiếp" (taken directly) means an image obtained via `capture`, the time is the upload time, and the location comes from the browser's Geolocation.
- NFR-8 AI runs internally. No image, location or description is sent to an external AI API. The Map Service receives only coordinates and the location typed by the Resident; the Notification Service receives only the notification content needed for its function.
- NFR-9 Logging. Errors and processing time of the AI Module are logged, enough to compute NFR-2 and to support the evaluation in §6.
- NFR-10 Weak network. The app compresses each image to at most 2 MB before upload. When submitting a Report or submitting Evidence fails, the draft is kept on the phone and a retry is offered; a Report draft is kept for at most 24 hours.
- NFR-11 Backup. Data is backed up daily and kept for 14 days; the team runs one trial restore before the pilot.

### Additional Requirements

The requirements below come from the architecture document and the decision file. They are not features, but they determine the order of work and the acceptance criteria of stories.

**Starting skeleton**

- The architecture does not specify a starter template and does not record an initialisation command. The team builds the skeleton for `apps/api`, `apps/web`, `apps/mini-app`, `apps/mobile`, `services/ai` itself, following the directory tree in the Structural Seed section and the Stack with pinned versions (Java 25, Spring Boot 4.1, PostgreSQL 18, Flyway 12; React 19.3 and Vite 8 for the web; React 18.2 and Vite 5.4 for the Mini App; Flutter 3.50; Python 3.14 and FastAPI 0.162).
- Done condition of the first sprint (R1): the `apps/api` skeleton can do seven things. (1) A test with row locking. (2) A partial unique index created by Flyway. (3) A GET that tries to write to the DB and is rejected. (4) An architecture test with ArchUnit. (5) Generate `contracts/openapi.json` and then generate `packages/api-client`, with a test that compares the field names of real JSON against `openapi.json`. (6) Re-encode a rotated image and check that the metadata is gone. (7) Send a test FCM notification.
- Verification point S0 must be done before anything else: `getAccessToken` on the Development build of the Mini App, then the backend calls `/v2.0/me` and receives `id`. There is no fallback that still satisfies FR-1.

**Foundation that every epic depends on**

- `core/lifecycle` is the only place that writes `report`, `report_group`, `task`, `merge_proposal`, `hazard_flag`, `hazard_source` (AD-7). The skeleton consists of the state-transition table in one file, `lockGroups`, `settleGroup`, `assertGroupState`. Eight business groups (2, 4, 5, 6, 7, 8, 11, 12) write commands here; the skeleton and the list of command names must exist in the first sprint (R5). The owner of each epic writes the commands of their epic and sends a pull request for the owner of `core/lifecycle` to review.
- The other `core` packages must have a skeleton before features are written: `core/db` (GETs run in a read-only transaction), `core/auth` (server-side sessions, opaque tokens, AD-5), global guards by prefix (AD-2, AD-3, AD-4), `core/scope` (row scope by role), `core/history` (append-only history, AD-9), `core/notification` (AD-10), `core/storage` (images and signed URLs, AD-14), `core/settings` (AD-16), `core/idempotency` (AD-19), `core/calendar` (working days), `core/error` (the `ApiError` error body), `core/routing` (pure routing function, AD-18; in Epic 0 it is only an empty package, the function is written in Story 12.1).
- The `jobs/` skeleton (AD-13): jobs scan the DB state, use `pg_try_advisory_xact_lock` and write `job_run`. Eight jobs: unread Task reminder; nearly-overdue reminder; overdue alert; overdue alert for off-system coordination Tasks; send to AI; push notifications; clean up unattached uploaded images; delete expired data.
- API contract (AD-1): DTOs, enums and error codes are declared once in the backend; `contracts/openapi.json` is generated by a test and committed; `packages/api-client` is generated by orval for the web and the Mini App; the Dart client of the mobile app is generated from the same file. No client declares its own types.
- Contract with the AI Module (AD-1, AD-11): Java classes in `integrations/ai` and pydantic in `services/ai`, both running tests on `contracts/ai-fixtures`.
- The client shell of each client (web, Mini App, mobile): the HTTP call layer (headers `X-Client`, `X-App-Version`, idempotency key, handling of 401 and 426), login, notification list, resend queue (Mini App for submitting Reports, mobile for submitting Evidence), the `/uploads` call. Feature developers only add screens. Every `zmp-sdk` call lives in `apps/mini-app/src/zalo` (AD-24).
- Mandatory CI: backend build and test; lint, type check and tests of the web and the Mini App; `flutter analyze` and `flutter test`; architecture tests; `openapi.json` matches the code; the Dart client matches `openapi.json`; AI fixture tests on both sides; boundary file check; migration file name check.

**Rules every story must follow**

- The backend holds every business rule, state transition and permission check; clients only validate input (AD-1).
- Every route is under `/api/v1` and belongs to exactly one prefix: `/resident`, `/assignee`, `/officer`, `/admin`. Each prefix has its own set of output DTOs; controllers do not return entities (AD-2). A row outside the scope returns 404. Each prefix has a test that calls every GET with an out-of-scope id and with a hidden Report.
- The Ward Leader (`WARD_LEADER`) can call only GET and HEAD (AD-3). The Admin uses only `/admin`; the Admin's business write permission ends at the transfer of the Group (AD-4). A Ward Officer calls commands only on Groups for which they are the `ownerOfficer`.
- One use case, one transaction; `@Transactional` only at the use-case layer; write functions of `core` use `MANDATORY`; no external service is called while holding a Group lock (AD-25, AD-27). A feature module does not import another feature module.
- Each table has exactly one writer and one `@Entity`; other packages read with SQL through `JdbcClient` (AD-27). Invariants are enforced by DB constraints; source data is never hard-deleted (AD-8).
- Every write command that changes state writes a `history_event` in the same transaction (AD-9). A notification is a row in the DB; the FCM push is secondary (AD-10).
- Commands that may be resent (submitting a Report, submitting Evidence, the commands on mobile) must be idempotent by a client-generated key (AD-19).
- AI runs outside the request; a late result does not override a human decision (AD-12). The AI Module is stateless and does not know the DB (AD-11).
- Images go through one upload path (`/uploads`) and one signed download path (`/files`); the backend re-encodes them and strips metadata (AD-14). Hiding is by field, deletion is by data owner (AD-15).
- Values awaiting the ward's answer live in the `setting` table or `config/seed`, not hard-coded (AD-16): default Deadline, Read Deadline, reminder value, retention period, radius, AI thresholds, the Environmental Company phone number.
- Migrations are named `V<yyyyMMddHHmm>__...`; enum columns are text with CHECK; times are `Instant` in UTC; lists return `PageResult`.

**Infrastructure and deployment**

- One server runs Docker Compose: Caddy (HTTPS, port 443), `api` (including `jobs`), `ai`, PostgreSQL, the image store on disk. The AI Module, PostgreSQL and the image store listen only on the internal network (AD-22).
- Three environments (AD-26): `local`, `demo` (sample data and role-play accounts, used for the thesis defence), `pilot` (real data; outside the v1 build scope). Deployment is by one script in `deploy/`.
- `GET /health` returns the state of the DB, the AI Module and the latest run of each job. Logs are JSON, carry a request id and contain no personal data.
- Daily backup, encrypted, stored off the server, kept for 14 days; one trial restore is run (NFR-11, AD-15).
- Secrets live outside the repo; the repo has only the list of names in `deploy/`.
- The Mini App is not deployed automatically per commit (quota of 300 deployments per month on the Development build). The APK is built with the exact pinned Flutter version and is not published to a store.

**External integrations and points to verify**

- Zalo: login (S0, S4), uploading images from `chooseImage` (S1), `getPhoneNumber` and `getLocation` on the Development build (S2), calling the backend from a phone (S3), the webview origin for CORS (S5), MapLibre in the webview and the 10 MB limit (S6), `zmp-cli` in the pnpm workspace (S7), drafts surviving a restart (S8), EXIF still present in images (S10). Each point has a fallback recorded in the architecture, except S0.
- Map (AD-21): `maplibre-gl` in the web and the Mini App, `maplibre_gl` in mobile, all reading the ward map file at `/map/` on the project server; no key in any client. VietMap Reverse v4 (coordinates to address), Geocode v4 and Place v4 (typed location to coordinates) are called from `integrations/map` of the backend with one key. A VietMap account is needed (M4).
- Firebase Cloud Messaging: pushes only to the Task Assignee's mobile app. A Firebase account is needed (M6).
- AI models (AD-23): CLIP `openai/clip-vit-base-patch32` for Screening and Image Labels; YOLOv8n for waste-type recognition. YOLOv8n is under AGPL-3.0; the team decided to publish the code on `main` under AGPL-3.0 (M5); no separate written confirmation is needed. `ultralytics` is isolated in `services/ai/pipelines`.

**Seed data**

- `config/seed`: 5 Domains, 16 Categories, 5 Handling Units, the default routing rule set according to `de-xuat-phan-luong-2026-10-29.md`, the default settings. The writer of each table loads its own part at startup.
- `config/boundary.geojson`: three Areas `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`, built by the team from open data (AD-17).
- The first Admin is created by `modules/accounts` from the deployment configuration.
- The `demo` environment needs sample data and a set of role-play accounts for all five roles.

**What the team must settle before the first sprint**

- M1: Maven and Spring Data JPA (currently an assumption).
- M2: who owns `core/` (first of all `core/lifecycle`), who keeps the `jobs/` skeleton, who keeps the client shell of each client.
- M3: decided 27/11/2026, `demo` runs on a VPS in Vietnam. Still open: provider, specification, domain name, who has access, who holds the backup key.
- M4, M6: decided 27/11/2026 for `demo`: the Zalo App, Google Cloud and Firebase accounts are registered to Quân, the other four members have admin rights, and Quân holds billing. Changed 29/12/2026: the map no longer uses Google Maps Platform. Still open in M4: the terms on storing addresses, the free quota and the holder of the VietMap account.
- M5: the team decided 27/11/2026 to publish the code on `main` under AGPL-3.0; no separate written confirmation is needed (user decision, 27/11/2026).
- M10: whether the AI Module running on CPU meets NFR-2 (measured by the person doing business group 3).

**Unclear points in the PRD, to settle when writing stories**

- The condition for a Group to go to Completed is written differently in four places (PRD lines 218, 255, 643, 709): whether at least one Approved Task is required.
- FR-14 allows splitting a Report out of a Received or In Progress Group back to Submitted, but the state table in §4.1 has no such transition, and FR-32 does not say what the Submitter is told.
- Cut step 6 in §10.3 cuts FR-18, while FR-16 and NFR-4 rely on the Owner Officer. It must be read as cutting only the part where the Admin transfers ownership again.
- No FR describes the action of the Owner Officer correcting the Category; FR-58 and FR-60 mention it only indirectly.
- Decided 23/12/2026 (`chot-2026-10-29.md` decisions 51, 52): FR-13 sorts the Queue by Final Priority, while FR-19 allows setting the Final Priority only after the Group is Received. A Group at Submitted has no Final Priority; the Final Priority shows only on rows of transferred Groups that still have Admin-only work (Stories 4.1, 4.10, 4.11).
- The architecture does not yet assign each `core/lifecycle` command to a business group; the assignment in this document is a proposal. Member assignment follows the PRD addendum; Epic 0 has no owner yet (M2).
- The edits of 13/11 and 16/11 to the PRD and the architecture have not gone through an independent re-check.

### UX Design Requirements

The project has no UX document yet (`bmad-ux` has not run), so this section has no requirements yet. The existing interface constraints are in NFR-7 and in the screen descriptions of each FR. When DESIGN.md and EXPERIENCE.md exist, the UX-DR requirements will be added here and allocated to stories.

### FR Coverage Map

Each FR belongs to exactly one epic. Some FRs have part of their work in another epic; that part is noted in the last column and in the "Cross-dependencies" section below the epic list.

| FR | Epic | Content | Work located in another epic |
| --- | --- | --- | --- |
| FR-1 | Epic 1 | Resident registers an account via Zalo | Results of spikes S0, S2 from Epic 0 |
| FR-2 | Epic 1 | Login, password, personal profile | Session mechanism from Epic 0 |
| FR-3 | Epic 1 | Admin manages officer accounts | |
| FR-4 | Epic 1 | Admin manages the 2-level catalogue | |
| FR-5 | Epic 1 | Admin manages Handling Units | |
| FR-6 | Epic 2 | Submit a Report | |
| FR-7 | Epic 2 | Determine the location | Results of spikes S6, S10 from Epic 0 |
| FR-8 | Epic 2 | Consent to personal data processing | |
| FR-9 | Epic 3 | Screen invalid images | |
| FR-10 | Epic 3 | Group Reports of the same site | Admin confirms or dismisses in Epic 4 (FR-14) |
| FR-11 | Epic 3 | Suggest a priority for the Pilot Domain | |
| FR-12 | Epic 3 | Intake does not depend on AI | |
| FR-50 | Epic 3 | Hazardous and medical labels | Creating the Flag from the label in Epic 12 (FR-51) |
| FR-60 | Epic 3 | Image Labels for the two Image-AI Domains | Suggestion to correct the Category in Epic 12 (FR-58) |
| FR-13 | Epic 4 | Queue by Report Group | Pinning Groups with a Flag and the Hazard Group list in Epic 12 |
| FR-14 | Epic 4 | Confirm merges, split and merge groups | |
| FR-15 | Epic 4 | Decide on Flagged Images | Blocking the discard of labelled images while the Flag is Pending in Epic 12 |
| FR-16 | Epic 4 | Receive and transfer a Report | Showing the Routing Suggestion in Epic 12 |
| FR-17 | Epic 4 | Reject a Report | Blocking rejection while the Flag is Pending in Epic 12 |
| FR-18 | Epic 4 | Owner Officer of a Report Group | |
| FR-19 | Epic 5 | Set the Final Priority | |
| FR-20 | Epic 5 | Record a Field Verification | |
| FR-21 | Epic 5 | Request supplementary information | |
| FR-22 | Epic 5 | Track Task progress | Needs Tasks from Epic 6; the milestones from Epic 9 (FR-62) |
| FR-23 | Epic 6 | Assign a Task to one Task Assignee | Assignment lock when there is a Flag in Epic 12 (FR-53) |
| FR-25 | Epic 6 | Reassign a Task | |
| FR-43 | Epic 6 | Withdraw a Task | Automatic withdrawal on Flag confirmation in Epic 12 |
| FR-26 | Epic 7 | Accept a Task | |
| FR-27 | Epic 7 | Decline a Task with a reason | |
| FR-28 | Epic 7 | Review the decline reason | Locking "không chấp nhận" (do not accept) when there is a Flag in Epic 12 |
| FR-42 | Epic 7 | Task Assignee views their own tasks | The "Báo chất thải nguy hại" (Report hazardous waste) button and the On Hold screen in Epic 12 |
| FR-29 | Epic 8 | Submit Evidence | |
| FR-24 | Epic 8 | Record Companions when submitting Evidence | On Hold notification for Companions in Epic 12 (Story 12.9) |
| FR-30 | Epic 8 | Field Inspection and Acceptance | |
| FR-31 | Epic 9 | Resident looks up progress | Showing Closed and the hazard label in Epic 12 |
| FR-32 | Epic 9 | Notifications to the Submitter | Each state-changing command writes its own notification row in the epic of that command |
| FR-33 | Epic 9 | Notifications to the Task Assignee | As FR-32; the FCM push uses the skeleton from Epic 0 |
| FR-34 | Epic 9 | Notifications to the Ward Officer | As FR-32; Red Alert in Epic 12 |
| FR-44 | Epic 9 | In-app notification list | |
| FR-45 | Epic 9 | Resident rates the handling result | |
| FR-35 | Epic 9 | Report and Task history | Each command writes its own history event in the epic of that command |
| FR-61 | Epic 9 | Ward Leader views everything, view only | Read-only guard from Epic 0; map and figures screens in Epic 10 |
| FR-62 | Epic 9 | Track the Assignee through three milestones | Recording the Read milestone in Epic 7; the Handled milestone in Epic 8 |
| FR-64 | Epic 9 | Record the Environmental Company notified milestone | Call button on the On Hold red band in Epic 12 |
| FR-36 | Epic 10 | Hotspot map | |
| FR-37 | Epic 10 | Dashboard and statistics | |
| FR-38 | Epic 10 | Figures for measuring the success criteria | Recording views during review in Epic 4; when the Submitter opens the Report in Epic 9 |
| FR-39 | Epic 11 | Nearly-overdue reminder | |
| FR-40 | Epic 11 | Overdue alert | |
| FR-63 | Epic 11 | Unread Task reminder | |
| FR-41 | Epic 11 | Hide and delete expired data | |
| FR-57 | Epic 12 | Routing rule table | |
| FR-58 | Epic 12 | Routing Suggestion and confirmation | |
| FR-59 | Epic 12 | Off-system coordination Task | |
| FR-56 | Epic 12 | Close a Group as Out of Jurisdiction | |
| FR-51 | Epic 12 | Hazard Flag and Red Alert | |
| FR-52 | Epic 12 | Confirm or remove a Hazard Flag | |
| FR-53 | Epic 12 | Lock assignment for Hazard Groups | |
| FR-55 | Epic 12 | Hazard Closure | |

**NFRs and the epic with primary responsibility**

| NFR | Epic | Notes |
| --- | --- | --- |
| NFR-1 Response on submission | Epic 2 | Submission does not wait for AI (AD-12) |
| NFR-2 Analysis time | Epic 3 | Measure M10 on CPU |
| NFR-3 Scale | Epic 0 | One server, one backend process |
| NFR-4 Authorisation | Epic 0 | Guards and `core/scope` in Epic 0; each epic has scope tests for its own routes |
| NFR-5 Security | Epic 0, Epic 1 | HTTPS, sessions and signed image URLs in Epic 0; passwords and login lockout in Epic 1 |
| NFR-6 Fallback notification | Epic 9 | |
| NFR-7 Language and platforms | Epic 0 | The client shell of the three clients; each epic builds its own screens |
| NFR-8 AI runs internally | Epic 0, Epic 3 | Network boundary in Epic 0; AI Module in Epic 3 |
| NFR-9 Logging | Epic 3 | |
| NFR-10 Weak network | Epic 2, Epic 8 | The resend queue of the client shell from Epic 0 |
| NFR-11 Backup | Epic 0 | |

## Epic List

13 epics. Epic 0 is the foundation. Epic 1 to Epic 12 share their numbers with the 12 business groups of PRD §5, to match the epics on Jira, the modules in the architecture and the assignment in the PRD addendum. The epic number is not the order of work; the order of work is given at the end of this section.

### Epic 0: Foundation and system skeleton

The team has a skeleton that runs end to end on the `demo` environment: the three clients open, call the backend through the generated contract, and the Zalo risk points have answers. After this epic, five people write the features of the remaining 12 epics in parallel on the same skeleton without waiting for each other.
**FRs covered:** no FR of its own. Covers the requirements from the architecture: spikes S0 to S10, the seven things of R1, the `core/` and `jobs/` skeletons, the API contract and the AI contract, the client shell of the three clients, CI, the `local` and `demo` environments, backup.
**NFRs:** NFR-3, NFR-4, NFR-5, NFR-7, NFR-8, NFR-11.
**Owner:** not assigned yet (M2). Architecture default: Leader keeps `core/lifecycle`.
**Notes:** this is a technical epic with no direct user value; the team accepts it because the architecture (R5, M2) requires the `core/` skeleton before the feature sprints. S0 is the first story, because there is no fallback for FR-1.

### Epic 1: Accounts, catalogues and Handling Units

Residents register with their Zalo account. Officers log in on their own platform. The Admin creates and locks officer accounts and manages Domains, Categories and Handling Units. After this epic the system has enough users and catalogues to receive Reports.
**FRs covered:** FR-1, FR-2, FR-3, FR-4, FR-5.
**Owner:** B.
**Notes:** loads the default data (5 Domains, 16 Categories, 5 Handling Units) and creates the first Admin from the deployment configuration. The notification to the Owner Officer when locking an officer who still has open Tasks (FR-3) needs Epic 6.

### Epic 2: Submitting a Report

A Resident submits a Report within a few minutes from the Zalo Mini App: choose the Category, take or choose images, confirm the location, consent to data processing. The Report is received immediately, without waiting for AI, and is not lost when the network is weak.
**FRs covered:** FR-6, FR-7, FR-8.
**NFRs:** NFR-1, NFR-10.
**Owner:** A.
**Notes:** the `submitReport` command; the `/uploads` image upload path; boundary check with `config/boundary.geojson`; drafts and idempotent resend.

### Epic 3: Automatic analysis

The AI Module analyses each new Report after submission: it flags images that may be invalid, proposes grouping Reports of the same site, suggests a priority and hazard labels for the Pilot Domain, and assigns Image Labels. When the AI fails, the Report still enters the Queue with the label "chưa phân tích" (not analysed).
**FRs covered:** FR-9, FR-10, FR-11, FR-12, FR-50, FR-60.
**NFRs:** NFR-2, NFR-8, NFR-9.
**Owner:** D.
**Notes:** the `applyAnalysis` command; the send-to-AI job; `services/ai` with CLIP and YOLOv8n. M5 is decided (publishing under AGPL-3.0); `MODELS.md` records this decision before training (Story 3.2). This epic also carries the research evaluation in PRD §6 (RQ, SM-R1 to SM-R5).

### Epic 4: Review and intake

The Admin reviews the Queue on the web: views the grouped Report Groups, confirms or dismisses Merge Proposals, splits and merges groups, decides on Flagged Images, corrects the Category, rejects with a reason, then receives the Group and transfers it to a Ward Officer.
**FRs covered:** FR-13, FR-14, FR-15, FR-16, FR-17, FR-18.
**Owner:** Leader.
**Notes:** the commands `decideMergeProposal`, `mergeGroups`, `splitReports`, `changeCategory`, `decideFlaggedImage`, `setRepresentative`, `receiveGroup`, `rejectReport`, `transferOwner`. The Queue works without Epic 3: single-member Groups, no Merge Proposals.

### Epic 5: Handling by the Ward Officer

The Ward Officer opens the Groups transferred to them, sets the Final Priority, records the Field Verification, sends Supplement Requests to the Submitter, and tracks the progress of every Task of the Groups they own.
**FRs covered:** FR-19, FR-20, FR-21, FR-22.
**Owner:** Leader.
**Notes:** the commands `setFinalPriority`, `changeDeadline`. The story for FR-22 is done after the first Task assignment story of Epic 6. Site photos are taken with the web on a phone.

### Epic 6: Task assignment

The Ward Officer assigns a Task with a Deadline to one Task Assignee, reassigns when the previous Task has closed, and withdraws with a reason.
**FRs covered:** FR-23, FR-25, FR-43.
**Owner:** C.
**Notes:** the commands `assignTask`, `setLeadTask`, `cancelTask`. The default Deadline is computed with `core/calendar`. Works without Epic 12: the Ward Officer selects the Unit manually.

### Epic 7: Accepting or declining a Task

The Task Assignee views their Tasks in the mobile app, accepts, or declines with a reason. The Ward Officer reviews the decline reason.
**FRs covered:** FR-26, FR-27, FR-28, FR-42.
**Owner:** C.
**Notes:** the commands `markTaskRead`, `acceptTask`, `declineTask`, `reviewDecline`. This is the first epic with business screens in the Flutter app.

### Epic 8: Acceptance

The Task Assignee submits Evidence with images taken directly at the site, and records Companions if any. The Ward Officer compares the before and after images, records the Field Inspection, then approves or returns. When every Task is done, the Group goes to Completed.
**FRs covered:** FR-24, FR-29, FR-30.
**NFRs:** NFR-10.
**Owner:** Leader.
**Notes:** the commands `submitEvidence`, `approveTask`, `returnTask`; `settleGroup` decides Completed. The Completed condition (written differently in four places in the PRD) must be settled before writing stories.

### Epic 9: Tracking and notifications

The Resident views the progress of their Reports, reads notifications in the Mini App and rates the result. The Task Assignee and the Ward Officer receive event notifications. The Ward Leader views every Group and Task of the ward, view only, and knows whether the Assignee has read, has handled and has replied to the citizen, and when the Environmental Company was notified. Every change has history.
**FRs covered:** FR-31, FR-32, FR-33, FR-34, FR-35, FR-44, FR-45, FR-61, FR-62, FR-64.
**NFRs:** NFR-6.
**Owner:** A.
**Notes:** this epic owns the catalogue of notification types, the wording, the notification list screens in the three clients, the FCM push job, the history screen and the Ward Leader screens. Writing notification rows and history events is in the story of each command in the other epics, through `core/notification` and `core/history`.

### Epic 10: Hotspot map, dashboard and statistics

The Admin and the Ward Leader view the ward-wide situation on the map and the dashboard; the Ward Officer views the part they own. The Admin exports the figures for measuring the success criteria to CSV.
**FRs covered:** FR-36, FR-37, FR-38.
**Owner:** D.
**Notes:** done last because it reads the data of every epic. FR-36 is the first cut step, FR-37 is the third cut step; FR-38 is not cut.

### Epic 11: Scheduled automatic jobs

The system automatically reminds about unread and nearly-overdue Tasks, alerts the Owner Officer about overdue Tasks, and hides then deletes the data of rejected Reports and discarded images after 90 days. The Admin can reopen hidden data when needed.
**FRs covered:** FR-39, FR-40, FR-41, FR-63.
**Owner:** C.
**Notes:** the commands `markReminderSent`, `revealHidden`, `purgeReport`; uses the `jobs/` skeleton from Epic 0.

### Epic 12: Routing, out of jurisdiction and hazardous waste

The system suggests the Lead Unit and the Supporting Units according to the rule table; the Ward Officer confirms and then assigns. Work for the Ward Police is recorded as off-system coordination. A Group that is Out of Jurisdiction is closed and the Submitters are notified. When there are signs of hazardous waste, the system raises the Red Alert, stops the open Tasks and locks assignment until the Flag is removed or resolved.
**FRs covered:** FR-51, FR-52, FR-53, FR-55, FR-56, FR-57, FR-58, FR-59.
**Owner:** B (proposed in the addendum, the team decides).
**Notes:** the commands `closeOutOfJurisdiction`, `recordExternalNotified`, `recordExternalResult`, `raiseHazard`, `confirmHazard`, `removeHazard`, `closeHazard`; the routing function in `core/routing`. This epic adds behaviour to the screens of Epics 3, 4, 6, 7, 9; those parts are stories of Epic 12 and do not modify the stories of the other epic.

### Order of work and dependencies

| Wave | Epic | Condition |
| --- | --- | --- |
| 1 | Epic 0 | Settle M1, M2 and the open part of M3 first; S0 before anything else |
| 2 | Epic 1, Epic 2 | Epic 2 needs the default catalogue of Epic 1 |
| 3 | Epic 3, Epic 4; the Resident part of Epic 9 (Stories 9.1 to 9.3: FR-31, FR-32, FR-44) | Needs Reports from Epic 2 |
| 4 | Epic 5, Epic 6; the routing part of Epic 12 (Stories 12.1 to 12.7: FR-57, FR-58, FR-59) | Needs Received Groups from Epic 4 |
| 5 | Epic 7, Epic 8; Story 12.8 (FR-56) and the hazard part of Epic 12 (FR-51, FR-52, FR-53, FR-55); Epic 11; Story 9.4 | Needs Tasks from Epic 6. Story 12.8 and Story 9.4 are built after Story 8.6 |
| 6 | The rest of Epic 9 (FR-33, FR-34, FR-35, FR-45, FR-61, FR-62, FR-64); Epic 10 | Needs the data of every earlier epic |

**Known cross-dependencies.** Because epic numbers follow the business groups, not the order of work, there are four places where an epic needs an epic with a higher number:

- FR-22 (Epic 5) needs the Tasks of Epic 6.
- FR-3 (Epic 1): the notification when locking an officer who still has open Tasks needs Epic 6.
- FR-50 (Epic 3) only creates the label; creating the Hazard Flag from the label is a story of Epic 12.
- FR-62 and FR-35 (Epic 9) display data written by the commands of Epic 4 to Epic 8 and Epic 12.

Each related story states this condition on its "Requirements" line, after "Needs:".

After the stories were written and reviewed, 20 stories need an epic with a higher number. The "Notes" column states the wave in which a story is built, or which part is verified later:

| Epic | Story | Needs | Notes |
| --- | --- | --- | --- |
| Epic 0 | 0.17 | Epic 1 and the business epics | Sample data for the defence. Done in the last wave |
| Epic 1 | 1.5 | Epic 4 | One criterion only: the lock confirmation shows the number of Groups the Ward Officer still owns (Story 4.11). Can be verified in wave 3 |
| Epic 1 | 1.14 | Epic 4, Epic 6 | Notification when locking an officer who still has open Tasks. Done in wave 4 |
| Epic 5 | 5.3, 5.5 | Epic 6 | Same wave 4; done after Story 6.1 |
| Epic 6 | 6.4, 6.5 | Epic 7 | Only the branch "the previous Task is Declined": testable after Story 7.7. The Cancelled branch can be done right away |
| Epic 9 | 9.5, 9.10, 9.11, 9.12 | Epic 12 | Wave 6, after Epic 12 |
| Epic 9 | 9.8, 9.13 | Epic 11, Epic 12 | Wave 6; Story 9.13 checks the full notification catalogue and is done last |
| Epic 10 | 10.2, 10.3, 10.4, 10.5, 10.7 | Epic 12 | Wave 6, after Epic 12 |
| Epic 10 | 10.6, 10.9 | Epic 11 | Wave 6, after Epic 11 |

Beyond the 20 stories above, four stories need a story with a lower number that is built in a later wave. The wave table above already follows this table:

| Story | Needs | How to build |
| --- | --- | --- |
| 9.4 | Epic 8 (wave 5) | Build in wave 5, after Story 8.6. The reject reason part needs only Epic 4 and can be built earlier |
| 12.4 | Story 7.5 (wave 5) | Build in wave 4. Only the criterion that a Received Group moves to In Progress when "notified" is recorded can be verified after Story 7.5. The Group moving to Completed after the result is recorded is verified in Story 8.6 |
| 12.8 | Story 7.5, Story 8.6 (wave 5) | Build in wave 5, after Story 8.6, because it needs the `citizenAnsweredAt` column |
| 11.3 | Story 9.7 (wave 6) | Build in wave 5. Only the FCM push criterion and the mobile app notification list can be verified after Story 9.7 |

**Notifications and history.** The notification type enum lives in `core/notification` (Story 0.11). The story of each command that inserts a notification adds its own enum value and writes its own history event; no story has to wait for Epic 9 to insert a notification. Epic 9 owns the wording, the list screens and the story that checks the full catalogue (Story 9.13).

**Assigning `core/lifecycle` commands to epics.** The architecture lists the command names but does not assign them to business groups. The assignment in the "Notes" line of each epic is a proposal of this document, pending confirmation by the owner of `core/lifecycle`.

<!-- STORIES -->

## Epic 0: Foundation and system skeleton

The team has a skeleton that runs end to end on the `demo` environment: the three clients open, call the backend through the generated contract, and the Zalo risk points have answers. After this epic, five people write the features of the remaining 12 epics in parallel on the same skeleton without waiting for each other.

This epic covers no FR. It covers the requirements from the architecture: spikes S0 to S10, the seven things of R1, the `core/` and `jobs/` skeletons, the API contract and the AI contract, the client shell of the three clients, CI, the `local` and `demo` environments, backup. A table is created only when a story needs it; later epics add their own columns and tables. Within Epic 0, building in story-number order is the correct dependency order; only Story 0.17 is built in the last wave. `core/routing` is only an empty package in this epic: the routing function belongs to Story 12.1, the `routing_suggestion` table belongs to Story 12.3, and `submitReport` does not call routing until Epic 12 connects it.

### Story 0.1: Verify Zalo login on the Development build

As a development team member,
I want to know whether the Zalo login flow works on the Development build of the Mini App,
So that the team is sure FR-1 is feasible before writing any feature.

**Acceptance Criteria:**

**Given** a Development build of the Mini App and a test backend running behind HTTPS
**When** the Mini App calls `getAccessToken` and sends the token to the backend, and the backend calls Zalo Graph `/v2.0/me`
**Then** the backend receives the `id` of the Zalo user
**And** the result states whether `appsecret_proof` is mandatory, the formula to compute it, and whether it goes in a header or a parameter (S4)

**Given** a real phone opens the Development build of the Mini App
**When** the Mini App calls the backend
**Then** the result states how the phone reaches the backend during development: directly to the dev machine, through an HTTPS tunnel, or through the `demo` server (S3)
**And** the result states the real origin the webview sends and whether the API domain must be declared on the Zalo management page (S5)

**Given** the spike has finished
**When** the team reads the result
**Then** there is a result file in the repo that states, for each of S0, S3, S4, S5, whether it passed or failed, with evidence
**And** if S0 fails, the stories that depend on Zalo login stop and FR-1 goes back to the team for review, because there is no fallback

**Requirements:** S0, S3, S4, S5; AD-6, AD-24; M6 (needs one Zalo App and one Development-build Mini App; the team must decide whose name the Zalo account is under before starting). **Do before every other story.**

### Story 0.2: Verify images, phone number, location and EXIF in the Mini App

As a development team member,
I want to know how the Zalo APIs for images, phone number and location behave on the Development build,
So that Epic 1 and Epic 2 choose the right option from the start.

**Acceptance Criteria:**

**Given** an image chosen with `chooseImage` in the Mini App
**When** the Mini App uploads the image to the backend with `fetch` and `FormData`, with an `Authorization` header
**Then** the result states whether this works
**And** if it does not, the result states the `openMediaPicker` option with the `serverUploadUrl` that was tried and the JSON shape Zalo requires the server to return (S1)

**Given** a Development build of the Mini App that has not been granted permissions
**When** the Mini App calls `getPhoneNumber` and `getLocation`
**Then** the result states what each API returns, including the error code if any
**And** the result decides: phone number from the API or typed in, location from the API or pin only (S2)

**Given** an image with EXIF coordinates chosen with `chooseImage`
**When** the Mini App reads the file with `exifr` before compression
**Then** the result states whether the EXIF coordinates are kept or lost (S10)
**And** if lost, the result states that the EXIF branch of FR-7 has no data

**Given** the spike has finished
**When** the team reads the result
**Then** the result file of Story 0.1 gains sections S1, S2, S10, each with the chosen option

**Requirements:** S1, S2, S10; AD-14, AD-24; M6. Needs: Story 0.1 (the Development-build Mini App, the test backend and the results file).

### Story 0.3: Verify map, workspace and draft in the Mini App

As a development team member,
I want to know the limits of Google Maps, the build tools and the Mini App storage,
So that the Mini App client shell is built right the first time.

**Acceptance Criteria:**

**Given** a Development build of the Mini App that loads the Maps JavaScript API through `@googlemaps/js-api-loader`
**When** the map screen is opened on a real phone
**Then** the result states whether the map displays, and whether a key restricted by HTTP referrer works with the origin of the Mini App
**And** the result states the app bundle size (must be under 10 MB) and the largest file (must be under 3 MB) (S6)
**And** if it fails, the result states the Leaflet 1.9.4 option and the need to notify the supervisor because it differs from the registration form

**Given** `apps/mini-app` is in the pnpm workspace together with a throwaway package using React 19 that the team sets up for this spike (there is no `apps/web` yet)
**When** `zmp-cli` is run to test and deploy
**Then** the result states whether `zmp-cli` works in the workspace or the Mini App must move out of it, and whether React 18 can live in the same repo as React 19 (S7)
**And** the throwaway package is deleted after the spike, or replaced by the real `apps/web` in Story 0.12

**Given** a draft made of text, location and images saved with `nativeStorage`
**When** the Mini App is fully closed and reopened
**Then** the result states which parts of the draft remain and which are lost (S8)

**Given** the spike has finished
**When** the team reads the result
**Then** the result file gains sections S6, S7, S8, and states that S9 (whether the Zalo `id` changes over time) cannot be checked by a spike

**Requirements:** S6, S7, S8, S9; AD-21, AD-24; M4, M6 (S6 needs a Maps JavaScript API key, which means a Google Cloud account that has a billing account). Needs: Story 0.1.
**Note 29/12/2026:** S6 with Google Maps was never run and will not be. S6 is checked again with MapLibre in Story 2.3.

### Story 0.4: Backend skeleton running with PostgreSQL

As a backend feature developer,
I want an `apps/api` project that runs with a real DB and has a uniform error shape and read/write convention,
So that I add my module without deciding the shared conventions myself.

**Acceptance Criteria:**

**Given** the repo has just been cloned and Docker is running
**When** the command to start the `local` environment is run
**Then** `api` and PostgreSQL 18 run with Docker Compose, and Flyway finishes the first migration
**And** the project uses Java 25, Spring Boot 4.1, Maven, with the package tree `core/`, `modules/`, `jobs/`, `integrations/` per the Structural Seed
**And** `open-in-view` is off, Hibernate only validates the schema, Flyway has `out-of-order` on, and the DB connection has a lock timeout (Conventions "Writing data", "Schema and migration")

**Given** the backend is running
**When** `GET /api/v1/health` is called
**Then** it returns the DB status
**And** the endpoint is a plain controller in `core`, outside the role guard

**Given** a GET handler tries to write to the DB
**When** the request runs
**Then** PostgreSQL rejects the write, because a filter in `core/db` wraps every GET and HEAD, except `/files` and `/health`, in a read-only transaction
**And** an integration test proves this (R1, thing 3)

**Given** a business error, an input validation error and an unexpected error
**When** the backend returns the error
**Then** all three have an error body of type `ApiError` written by `core/error`, with an error code and a `fields` list when needed
**And** `ProblemDetail` and the default Spring `/error` page are turned off

**Given** a request with an unknown field in the JSON
**When** the backend reads the request
**Then** the request is rejected, because the shared `JsonMapper` uses camelCase, ISO-8601 time in UTC, enums by name, and rejects unknown fields

**Given** a client calls Zalo, FCM or a map service
**When** the response has a field the backend does not declare
**Then** the client reads it with a separate relaxed `JsonMapper`, ignores the unknown field, and does not fail
**And** there is a test that reads a sample Zalo response with an extra field; the relaxed mapper is used only for responses from external services, not for requests from WRMS clients
**And** every client that calls out has a connect timeout and a read timeout (AD-27 rule 11)

**Given** the backend integration tests
**When** `mvn verify` is run
**Then** the tests run on a real PostgreSQL through Testcontainers
**And** the JVM and the DB connection are set to the UTC time zone

**Requirements:** R1 (thing 3); AD-3, AD-25, AD-27; M1 (the story is written to the architecture defaults, Maven and Spring Data JPA; Stories 0.5, 0.7, 0.8, 0.10, 0.11 follow the same defaults, so M1 must be decided before this story).
**To decide:** The architecture leaves the Java root package blank (the Structural Seed says "(root package)"). The team decides the package name together with M1, before the project is created, because changing it later means editing every file; the story does not name it itself.

### Story 0.5: Backend architecture tests and CI

As the owner of the backend skeleton,
I want CI to catch violations of the architecture rules automatically,
So that five people write in parallel without anyone silently breaking the boundaries between packages.

**Acceptance Criteria:**

**Given** the ArchUnit test suite in `apps/api`
**When** a feature module imports another feature module, or `core` imports `modules` or `integrations`
**Then** the architecture test fails (R1, thing 4)

**Given** the ArchUnit test suite
**When** an `@Entity` or a repository is used outside the package of the table's write owner, or a controller returns an entity or returns a DTO of another prefix
**Then** the architecture test fails (AD-27 rule 1; AD-2 rule 4)

**Given** the ArchUnit test suite
**When** two DTOs have the same name, or a DTO is declared nested inside another class
**Then** the architecture test fails (Conventions "Git and CI")

**Given** the ArchUnit test suite
**When** a `@Transactional` that is not of the `MANDATORY` kind is placed outside the use case class, or `@Transactional` is placed on a controller or on a `@Scheduled` method
**Then** the architecture test fails (AD-27 rule 4)
**And** `@Transactional` of the `MANDATORY` kind on a `core` write function passes the test, to match Story 0.8

**Given** the ArchUnit test suite
**When** code uses `REQUIRES_NEW`, `noRollbackFor`, Spring application events, `@Async`, `@SoftDelete`, `@SQLRestriction`, `@Where`, `@Filter`, `@Version`, `cascade = REMOVE` or `orphanRemoval`; or uses `LocalDateTime`, `Date`, `OffsetDateTime` in an entity, a DTO or the AI contract
**Then** the architecture test fails (AD-27 rules 3, 4, 9)

**Given** a migration file named in the wrong form instead of `V<yyyyMMddHHmm>__<description>.sql`
**When** CI runs
**Then** the migration name check step fails

**Given** the repo root
**When** CI runs
**Then** CI fails if there is no `LICENSE` file containing the AGPL-3.0 text (AD-23 rule 2)

**Given** a pull request to the main branch
**When** CI runs
**Then** CI builds the backend and runs the unit tests, integration tests and architecture tests
**And** the pull request cannot be merged when any step fails

**Requirements:** R1 (thing 4); AD-2 (rule 4), AD-23 (rule 2), AD-27 (rules 1, 3, 4, 9, 12); Conventions "Git and CI". Needs: Story 0.4.
**To decide:** (1) The architecture does not say how to recognise a "use case class" (AD-27 rule 4 only uses this name). The story reads it as: a class whose name ends with `UseCase`; the team decides before this test is written, because every epic names its classes by that rule. (2) The architecture does not say how the test knows which prefix a DTO belongs to. The story reads it as: by name, meaning the controller name and the DTO name contain the name of the audience (`Resident`, `Assignee`, `Officer`, `Admin`) as in the example in Conventions "Names in code"; DTOs of the shared prefixes carry none of those four names.

### Story 0.6: API contract generated from the backend for the three clients

As a client feature developer,
I want the data types and API call functions generated from the backend,
So that the client does not declare its own types and does not drift from the backend.

**Acceptance Criteria:**

**Given** the backend has at least one sample endpoint with a DTO, an enum and an error code
**When** the contract generation test runs
**Then** the file `contracts/openapi.json` is generated and committed
**And** in the file: enums are separate schemas, non-nullable fields are required, an absent value is written as `null`, keys are sorted, and every operation has an `ApiError` error response

**Given** `contracts/openapi.json` in the repo differs from the one just generated from code
**When** CI runs
**Then** CI fails

**Given** the real JSON returned by the sample endpoint
**When** the field name comparison test runs
**Then** every field name in the real JSON matches `contracts/openapi.json` (R1, thing 5)
**And** if springdoc reads the DTO with Jackson 2 and causes a name mismatch, the workaround is recorded

**Given** `contracts/openapi.json`
**When** the client generation command runs
**Then** `packages/api-client` is generated with orval, containing types and call functions through the HTTP adapter registered by the client shell, with enums as string union types
**And** the Dart client is generated into `apps/mobile/lib/api/generated` with OpenAPI Generator; this story only generates the code and checks that the generated code matches the contract, while compiling the Dart client inside the app belongs to Story 0.14

**Given** the generated code of `packages/api-client` or of the Dart client is edited by hand, or differs from `contracts/openapi.json`
**When** CI runs
**Then** CI fails

**Requirements:** R1 (thing 5); AD-1; R9. Needs: Story 0.4, Story 0.5 (CI). This story creates the pnpm workspace root for `packages/api-client` if Story 0.3 has not left one; where the Mini App sits in the workspace follows the result of S7.
**To decide:** The Dart client generator is an architecture assumption (AD-1 rule 4: OpenAPI Generator, the `dart-dio` generator) and is not yet in the Stack table. The story follows this assumption; the version of the tool is pinned in the repo.

### Story 0.7: Server-side session, prefix-based guard and row scope

As a backend feature developer,
I want the session mechanism, role check and row scope ready in `core`,
So that every route I add is authorised automatically in one way.

**Acceptance Criteria:**

**Given** a minimal `user` table (id, role, lock time, `zaloId`) and a `session` table
**When** `core/auth` creates a session for an account
**Then** the token is a random string, and the DB stores only the hash of the token
**And** `user.zaloId` has a partial unique index (applies only to rows with a `zaloId`), created with Flyway (R1, thing 2)

**Given** a valid session
**When** the account is locked or the session is deleted
**Then** the next request using that token gets 401 immediately

**Given** a request from the web and a request from the Mini App or mobile
**When** the backend authenticates
**Then** the web uses an `HttpOnly`, `Secure`, `SameSite=Strict` cookie; the Mini App and mobile use `Authorization: Bearer`
**And** a non-GET request from the web without the `X-Client` header is rejected
**And** the session filter is registered in the security chain, ahead of the read-only filter of Story 0.4 (AD-27 rule 5)

**Given** an account logging in from the wrong client type for its role
**When** the backend checks the role-to-client mapping (`RESIDENT` with `mini_app`, `TASK_ASSIGNEE` with `mobile`, the other three roles with `web`)
**Then** the backend returns the code `WRONG_PLATFORM` with the name of the correct platform

**Given** the global guard and a new route with no declared prefix
**When** the test that lists every route runs
**Then** the test fails if any route does not belong to exactly one prefix among `/resident`, `/assignee`, `/officer`, `/admin`, `/auth`, `/me`, `/config`, `/uploads`, `/files`, `/health`
**And** the guard by default rejects every route not mapped to a role

**Given** a `WARD_LEADER` account
**When** it calls a non-GET or non-HEAD route under `/officer`, or any route under `/admin`
**Then** the backend returns 403

**Given** `core/scope`
**When** a read query of a module combines the scope condition by prefix and role
**Then** rows outside the scope do not appear, and a GET by an id outside the scope returns 404
**And** there is a scope test template for each epic to copy for its own GETs
**And** in this story the test template runs on a test table created only in the tests, because no business table has a scope column yet

**Given** the backend runs in the `local` environment
**When** `POST /api/v1/auth/dev-session` is called with a role
**Then** the backend creates a test account for that role if none exists and returns a session, so that Stories 0.12 to 0.14 can check the shells before Epic 1 has the real login
**And** the session is returned in the form of the role's client type: a cookie for the three web roles, a `Bearer` token for `RESIDENT` and `TASK_ASSIGNEE` (AD-5 rule 3)
**And** this route is registered only in the `local` environment; there is a test that starts the application with a configuration that is not `local` and confirms the route does not exist

**Requirements:** R1 (thing 2); AD-2, AD-3, AD-4, AD-5; NFR-4, NFR-5. The `user` table is owned by `modules/accounts`; Epic 1 adds the remaining columns. Needs: Story 0.4. The criterion that returns 426 for an app below the minimum version is in Story 0.9, because this value is a setting.
**To decide:** (1) `user` is a PostgreSQL reserved word, while the architecture names the table `user` (Structural Seed). The story reads it as: keep the name `user` and always double-quote it in migrations, entities and read SQL; the alternative is to rename the table and update the architecture. The team decides before the first migration of this table. (2) Stories 0.13 and 0.14 check the shells with a "test session", but the documents do not say how a test session is created while the real login does not exist yet. The story reads it as: the route `POST /auth/dev-session` exists only in `local`, as in the criterion above; test accounts are inserted directly, without an `ACCOUNT` event (AD-4 rule 4 applies to real accounts, and `core/history` exists from Story 0.8); the route does not appear in `contracts/openapi.json`, so the contract-generation test of Story 0.6 runs with a configuration that does not have this route. The team confirms, because a passwordless login route that reaches `demo` is a vulnerability.

### Story 0.8: `core/lifecycle` skeleton, history and idempotency

As the owner of a business epic,
I want the lifecycle command skeleton to come with Group locking, the transition table, history writing and duplicate-submit protection,
So that I write only the commands of my epic in one mould.

**Acceptance Criteria:**

**Given** a minimal `report_group` table (id, status) and a sample command of `core/lifecycle`
**When** two transactions run the command on the same Group at the same time
**Then** the second transaction waits for the row lock of `lockGroups` and then re-reads the new status
**And** an integration test proves this (R1, thing 1)
**And** when a command takes two Groups, `lockGroups` locks them in ascending id order

**Given** the three state machines of PRD §4.1 (Report, Task, Hazard Flag) declared in one transition table file
**When** a command requests a transition that is not in the table
**Then** the backend returns 409 with the code `INVALID_STATE`

**Given** a lifecycle command has finished its part
**When** the command ends
**Then** the command calls `settleGroup`, the only place that decides Received to In Progress and In Progress to Completed
**And** `assertGroupState(actor, Group id or Report id, allowed statuses)` is available for a use case that writes only the module's own tables but depends on the Group status. In this story it checks only the status; the `ownerOfficer` check is added in Story 4.3 and the Submitter check in Story 5.7 (AD-25 rule 3)
**And** in this story `settleGroup` is only a skeleton: a test confirms that the sample command calls it; the Received to In Progress rule is written in Story 7.5 and the Completed condition in Story 8.6, once the `task` table exists

**Given** a write function of `core` is called when there is no transaction
**When** the function runs
**Then** the function raises an error, because every write function of `core` uses `MANDATORY` propagation

**Given** the `history_event` table and `core/history`
**When** a command writes an event in its transaction
**Then** the event has a type, a scope (`CASE`, `CONFIG`, `ACCOUNT`), an actor (account, `SYSTEM` or `AI`), a time, and a payload that is its own Java type
**And** a DB trigger rejects every UPDATE and DELETE on `history_event`

**Given** the `idempotency_key` table and a command carrying the `Idempotency-Key` header
**When** the command is sent a second time with the same account, the same command, the same key and the same content
**Then** the backend returns the result of the first time and does not create a new object
**And** the same key with different content returns 409 with the code `IDEMPOTENCY_KEY_REUSED`
**And** the key row is inserted with `INSERT … ON CONFLICT DO NOTHING`, as the first statement of the transaction

**Given** the skeleton document in the repo
**When** an epic owner reads it
**Then** it has the list of `core/lifecycle` command names with the epic that owns each command, the list of shared internal steps, the rule that a lifecycle command does not call another lifecycle command (AD-7 rule 9), and the process for sending a pull request to the skeleton owner for review

**Requirements:** R1 (thing 1); R5; AD-7, AD-9, AD-19, AD-25; M2. Needs: Story 0.4, Story 0.7.

### Story 0.9: Configuration, default data, working calendar and boundary file

As a feature developer,
I want every configuration value in exactly one place and readable through one gate,
So that no one hard-codes a value that is waiting for the ward to answer.

**Acceptance Criteria:**

**Given** the `setting` table and the setting key enum in `core/settings`
**When** the DB has a key that is not in the enum
**Then** the application does not start and reports the name of the unknown key

**Given** the default file in `config/seed`
**When** the backend starts on an empty DB, then starts again
**Then** the first time the default rows are inserted and one `CONFIG` event with the actor `SYSTEM` is written
**And** later runs insert only the missing rows and do not overwrite values the Admin has edited
**And** the default data is not loaded with Flyway

**Given** a logged-in client
**When** it calls `GET /api/v1/config`
**Then** it receives the configuration projection for its role, including the boundary file
**And** the response contains no secret

**Given** the backend is built from a commit, and the deployment configuration has a source-code address
**When** a client of any role calls `GET /api/v1/config`
**Then** the projection has `sourceUrl` (from the deployment configuration) and `commit` (recorded at build time)
**And** in every environment except `local`, the backend does not start when the source-code address is missing from the configuration

**Given** the setting for the minimum mobile app version
**When** a mobile app sends an `X-App-Version` lower than that value and calls any route, except `/files` and `/health` (these two routes do not carry `X-App-Version`)
**Then** the backend returns 426 with the code `APP_VERSION_TOO_OLD` (AD-1 rule 6)

**Given** `core/calendar` and the working-day calendar in the configuration
**When** 10 working days are added to a point in time
**Then** the result skips holidays and is computed in the `Asia/Ho_Chi_Minh` time zone
**And** there is a test table for the cases that cross a weekend and cross a holiday

**Given** `config/boundary.geojson`
**When** CI runs the boundary file check step
**Then** CI fails if the file is not a FeatureCollection with exactly three features with codes `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`, or if the regions overlap

**Given** a coordinate and the boundary file
**When** the backend assigns the Area
**Then** a coordinate inside a boundary gets exactly one Area code, a coordinate on a shared edge gets the code that comes first in alphabetical order, and a coordinate outside the boundary is reported as outside the ward

**Given** the team has built the real `config/boundary.geojson` from open data for the three Areas
**When** the file in the repo is checked
**Then** the file is present, with a data source note next to it, and has been compared by eye with the administrative map
**And** the file passes the CI check in the criterion above, and one test point inside each Area and one test point outside the ward give the correct Area assignment result

**Requirements:** AD-1 (rule 6), AD-16, AD-17, AD-23 (rule 2); decision 20. The boundary file is built by the team from open data. Needs: Story 0.5 (CI), Story 0.7 (sessions and guards), Story 0.8 (`core/history` for the `CONFIG` event).

### Story 0.10: Image upload and signed image download

As a feature developer who handles images,
I want one shared upload path and one shared download path,
So that every image in the system is checked, stripped of metadata and protected in one way.

**Acceptance Criteria:**

**Given** a valid session and an image file
**When** `POST /api/v1/uploads` is called with the image in the `file` part
**Then** the backend checks the file type by content, checks the size and pixel count per the settings, re-encodes the image, stores it in the private store under a random key, and returns `uploadId`
**And** a file that is not an image or exceeds the limits is rejected with a clear error code, including 413 when the size is too large

**Given** a JPEG image rotated by EXIF and with GPS coordinates in its metadata
**When** the backend re-encodes it
**Then** the stored image has the right orientation and no metadata remains (R1, thing 6)

**Given** a successful upload
**When** the DB is checked
**Then** the `image` table (`core/storage`) has one row with the file key, the uploader, the source, the capture time, `lat`, `lng`, the receive time (`receivedAt`, written by the backend), `hiddenAt` and `purgeAfter` (these two left empty, used by Epic 11), and `cleanedAt` (left empty; written by the cleanup job of Story 0.11)
**And** `POST /uploads` also accepts `source` (`CAMERA`, `WEB_CAPTURE` or `LIBRARY`, required), `capturedAt`, `lat`, `lng` (optional); a missing `source` or one outside the list gets 400 with a per-field error
**And** linking an image to an object (Report, Task) is added by the story of the command that attaches images; this story has no link column yet

**Given** an `uploadId` whose `cleanedAt` is not empty (set in a test)
**When** a command calls the `uploadId` check function of `core/storage` with this `uploadId`
**Then** the command gets the code `UPLOAD_EXPIRED`
**And** this function rejects an `uploadId` that was not uploaded by the caller; in this story it is checked by calling the function directly, because no business command attaches images yet

**Given** an `image` row created in the test and the URL-issuing function of `core/storage`
**When** an output schema calls this function for that image
**Then** the URL is a relative path `/files/:id` with an expiry and an HMAC signature, short-lived per the settings
**And** `GET /files/:id` with a wrong or expired signature is rejected
**And** a hidden or discarded image can be downloaded only with a URL that carries the reveal flag
**And** issuing a URL only for an image attached to an object the viewer can see by row scope (AD-14 rule 6) belongs to the story of each output schema, because this story has no attachment column yet

**Given** an account calling `/uploads` exceeds the rate limit or the daily image quota
**When** it calls again
**Then** the backend rejects with a rate-limit error code

**Requirements:** R1 (thing 6); AD-14, AD-15; NFR-5. New table: `image` (`core/storage`). The cleanup job for unattached images is a criterion of Story 0.11. Needs: Story 0.7 (sessions), Story 0.9 (the settings for the image limit, the quota and the URL expiry).

### Story 0.11: Notification skeleton, background jobs and FCM push

As a feature developer,
I want one way to insert a notification and one shared scan job skeleton,
So that my command notifies the right person and time-based work runs through one mechanism.

**Acceptance Criteria:**

**Given** the `notification` table and `core/notification`
**When** a command inserts a notification in its transaction
**Then** the row holds only the type (enum), the object id, typed parameters and the recipient; it holds no wording
**And** one command run produces at most one row for each pair of recipient and type
**And** the notification type enum lives in `core/notification`; the story of each command that inserts a notification adds the enum value for its type, and the wording belongs to Epic 9

**Given** the `jobs/` skeleton and a sample job
**When** two instances of the job run at the same time
**Then** only one instance gets the work, thanks to `pg_try_advisory_xact_lock`
**And** each run writes one `job_run` row, and processes at most the number of items set in the settings

**Given** a job that needs to call an external service
**When** the job runs
**Then** the outbound call is outside the transaction: it takes the work in one transaction, makes the outbound call, then writes the result in another transaction

**Given** the `device_token` table, the FCM service key in the secrets, and a test Android device that has an FCM token; the token is obtained with the shell of Story 0.14 if it exists, otherwise with a minimal test app attached to the same Firebase project, and the `device_token` row is inserted by hand for the test
**When** the push notification job runs with one notification row not yet pushed
**Then** the device receives the notification through FCM HTTP v1 (R1, thing 7)
**And** the job pushes only to the `device_token` rows of the recipient of that notification row
**And** `pushedAt` is written only after sending is done
**And** a token that FCM reports as no longer valid is deleted

**Given** the `jobs/` skeleton and the unattached-image cleanup job, as the first sample job
**When** an `uploadId` not yet attached to any object passes the cleanup period in the settings
**Then** the job deletes the file and writes `cleanedAt` on the `image` row; in this story no `image` row is attached to any object yet
**And** a later command using this `uploadId` gets the code `UPLOAD_EXPIRED` (Story 0.10)

**Given** the backend is running
**When** `GET /api/v1/health` is called
**Then** the response also includes the latest run of each job

**Requirements:** R1 (thing 7); AD-10, AD-13; NFR-6; M6 (needs a Firebase account). Needs: Story 0.9 (settings), Story 0.10 (`image` table). The complete push payload and opening to a Task belong to Story 9.7.

### Story 0.12: Web shell for Ward Officer, Ward Leader and Admin

As a web screen developer,
I want a web shell with the API call layer, role-based routing and shared error handling ready,
So that I add only the screens of my epic.

**Acceptance Criteria:**

**Given** `apps/web` built with React 19.3, Vite 8, React Router 8, Ant Design 6, TanStack Query 5
**When** the web is opened in the `local` environment
**Then** the web calls the backend through `packages/api-client`, with an HTTP adapter that sets the header `X-Client: web`
**And** no file in `apps/web` declares API types by itself

**Given** a request receives 401
**When** the shell handles it
**Then** the user is sent to the login screen
**And** an `ApiError` is displayed in one shared way, including per-field errors

**Given** the routing skeleton
**When** a feature developer adds a screen for a role
**Then** there is a place to declare screens by role `ADMIN`, `WARD_OFFICER`, `WARD_LEADER`, and a shared layout with a menu, a notification area and an area for the Red Alert strip
**And** the interface is in Vietnamese and usable from a width of 1366 px on Chrome and Edge

**Given** a pull request that changes `apps/web`
**When** CI runs
**Then** CI runs lint, type check and the web tests
**And** the lockfile of the pnpm workspace is committed (Conventions "Git and CI")

**Given** the web shell has a hand-written `uploadImage(file, source)` function, not a generated one
**When** the function is called with a file
**Then** the function sends `POST /uploads` as multipart, one file per request, with the shell headers, and returns the `uploadId`
**And** the web passes `source` as `WEB_CAPTURE` or `LIBRARY`

**Given** the `/config` projection has `sourceUrl` and `commit`
**When** the user opens the "About" item of the shell
**Then** they see a "Source code (AGPL-3.0)" link that opens `sourceUrl`, with the running commit
**And** the link and the commit are read from `/config`, not hard-coded in the client

**Requirements:** AD-1, AD-5, AD-23 (rule 2); NFR-7. The real login screen belongs to Epic 1. Needs: Story 0.6 (`packages/api-client`), Story 0.7 (the test session used to check the shell), Story 0.9 (`sourceUrl`, `commit`).

### Story 0.13: Zalo Mini App shell for Residents

As a Mini App screen developer,
I want a Mini App shell that isolates the Zalo part and has the API call layer ready,
So that the spike results affect only one folder.

**Acceptance Criteria:**

**Given** `apps/mini-app` built with `zmp-cli` 4, React 18.2, Vite 5.4, zmp-ui 1.11
**When** the Development build of the Mini App runs on a phone
**Then** the Mini App calls the backend with `Authorization: Bearer` and the header `X-Client: mini_app`
**And** the API types come from `packages/api-client`, or are generated from the `contracts/openapi.json` of the same commit if Story 0.3 concludes that the Mini App must be split out of the workspace

**Given** the source code of the Mini App
**When** `zmp-sdk` calls are searched for
**Then** every call is in `apps/mini-app/src/zalo`
**And** a CI check fails when `zmp-sdk` is imported outside that folder

**Given** a session token stored with `nativeStorage`
**When** the token is lost or the backend returns 401
**Then** the shell calls the silent login flow again instead of showing a login screen
**And** the real login (`POST /auth/zalo`) is connected in Story 1.8; the shell is checked with the test session of Story 0.7

**Given** the shell has a hand-written `uploadImage(file, source)` function, not a generated one
**When** the function is called with an image per option S1
**Then** the function sends `POST /uploads` as multipart, one file per request, with the shell headers, and returns the `uploadId`

**Given** the retry queue skeleton of the shell
**When** a command carrying an `Idempotency-Key` fails because the network is lost
**Then** the command is kept on the device and can be resent with the same key, with images uploaded first and the command sent afterwards
**And** the parts of the draft that survive a restart follow the result of S8

**Given** the Mini App build
**When** CI runs
**Then** CI runs lint, type check, tests, and fails when the bundle exceeds 10 MB or a file exceeds 3 MB
**And** CI does not deploy the Mini App by itself

**Given** the `/config` projection has `sourceUrl` and `commit`
**When** the user opens the "About" item of the shell
**Then** they see a "Source code (AGPL-3.0)" link that opens `sourceUrl`, with the running commit
**And** the link and the commit are read from `/config`, not hard-coded in the client
**And** the call that opens the external link sits in `apps/mini-app/src/zalo` (AD-24)

**Requirements:** AD-1, AD-5, AD-19, AD-23 (rule 2), AD-24; NFR-7, NFR-10; R2; M6 (Zalo App). Needs: the results of Stories 0.1 to 0.3; Story 0.6; Story 0.7 (test session); Story 0.9 (`sourceUrl`, `commit`).
**To decide:** The test session exists only in `local` (Story 0.7). If Story 0.1 concludes that the phone can reach the backend only through the `demo` server (S3), the criteria of this story that need a session are checked on the dev machine, and the on-phone part waits for the real login in Story 1.8. The team confirms this way of checking once the S3 result is in.

### Story 0.14: Flutter mobile app shell for Task Assignees

As a mobile app screen developer,
I want a Flutter shell with the API call layer, secure token storage and push notification receiving ready,
So that I add only the Task screens.

**Acceptance Criteria:**

**Given** `apps/mobile` built with Flutter 3.50, with the Flutter version pinned in the repo
**When** the app runs on an Android device
**Then** the app calls the backend through the Dart client generated in `lib/api/generated`, with `Authorization: Bearer`, `X-Client: mobile` and `X-App-Version`
**And** the session token is stored with `flutter_secure_storage`

**Given** the backend returns 426 with the code `APP_VERSION_TOO_OLD`
**When** the shell handles it
**Then** the app shows an update-required screen and allows no further action
**And** an unknown enum value from the backend is treated as `UNKNOWN` and does not break the app

**Given** the app has a session
**When** the app gets the FCM token with `FirebaseMessaging.instance.getToken()`
**Then** the shell keeps the token and calls one place that registers tokens; the route and command that write `device_token` belong to Story 1.6, and the shell is checked with a fake call
**And** the real login is connected in Story 1.6; the shell is checked with the test session of Story 0.7
**And** when a push notification arrives, the shell drops duplicate notifications by id and has a place to open the related object

**Given** the retry queue skeleton of the shell
**When** a command carrying an `Idempotency-Key` fails because the network is lost
**Then** the command is kept on the device and can be resent with the same key

**Given** the shell has a hand-written `uploadImage` function in Dart, not a generated one
**When** the function is called with an image
**Then** the function sends `POST /uploads` as multipart, one file per request, with the shell headers, and returns the `uploadId`

**Given** a pull request that changes `apps/mobile`
**When** CI runs
**Then** CI runs `flutter analyze`, `flutter test`, and checks that the Dart client matches `contracts/openapi.json`
**And** `flutter build apk` produces an APK that can be installed by hand
**And** `pubspec.lock` is committed (Conventions "Git and CI")

**Given** the `/config` projection has `sourceUrl` and `commit`
**When** the user opens the "About" item of the shell
**Then** they see a "Source code (AGPL-3.0)" link that opens `sourceUrl`, with the running commit
**And** the link and the commit are read from `/config`, not hard-coded in the client

**Requirements:** AD-1, AD-5, AD-10, AD-19, AD-23 (rule 2); NFR-7; A1 to A7; R2; M6 (needs the Firebase project and its Android configuration file to obtain an FCM token). Android first; no Android-only API in business code. Needs: Story 0.6 (Dart client), Story 0.7 (test session), Story 0.9 (the 426 criterion; `sourceUrl`, `commit`).
**To decide:** The `applicationId` of the Android app is not recorded in any document. The team decides it when registering the app on Firebase (M6), because the two values must match; the story does not set it itself.

### Story 0.15: AI Module skeleton and the contract between backend and AI

As a developer of the automatic analysis,
I want the AI Module and the backend to share one contract that is checked on both sides,
So that Epic 3 replaces the fake part with real models without changing the interface.

**Acceptance Criteria:**

**Given** `services/ai` built with Python 3.14, FastAPI and Pydantic 2, with the folders `app/`, `pipelines/`, `eval/` and the file `MODELS.md`
**When** `POST /v1/analyze` is called with a valid request
**Then** the AI Module returns a fake response with the correct schema: for images, the Screening flag, labels with confidence, and a fingerprint with its version; for Reports, a Suggested Priority with the waste type and at most one target Group; with the model version and the processing time
**And** `GET /health` of the AI Module returns the status

**Given** the set of JSON fixtures in `contracts/ai-fixtures`, covering every optional field
**When** the backend tests (`integrations/ai`) and the `services/ai` tests run
**Then** both sides read and write the same fixtures, in strict mode: an unknown field is an error
**And** CI runs the fixture tests on both sides

**Given** the `local` environment runs with Docker Compose
**When** the network is checked
**Then** the AI Module listens only on the internal Compose network, with no port open to the outside
**And** `GET /api/v1/health` of the backend also includes the AI Module status

**Given** the code of `services/ai`
**When** imports of `ultralytics` are searched for
**Then** they appear only in `services/ai/pipelines`
**And** `MODELS.md` has a license entry for each planned model and dataset

**Requirements:** AD-1, AD-11, AD-22, AD-23; NFR-8. The real models belong to Epic 3. The field names of the request and the response are set by this story in the fixtures; Epic 3 can change them by editing the fixtures and the classes on both sides in the same pull request. Needs: Story 0.4.

### Story 0.16: Demo environment, deployment and backup

As a development team member,
I want a `demo` environment with HTTPS, one-command deployment and backup,
So that the team tests on real phones and uses it for the defence.

**Acceptance Criteria:**

**Given** a VPS in Vietnam and a domain fixed per M3
**When** the deployment script in `deploy/` is run from the main branch
**Then** Caddy serves the web at `/` and the backend at `/api` over HTTPS, together with `api`, `ai`, PostgreSQL and the image store running with Docker Compose
**And** only port 443 is open to the outside; the AI Module, PostgreSQL and the image store listen only on the internal network

**Given** the deploy script in `deploy/`
**When** it runs with a commit
**Then** the script stops with an error code if the commit is not on `origin/main`, and writes the commit into the runtime configuration so that `/config` returns it
**And** when `services/ai` depends on `ultralytics`, the script stops with an error code if the repo is not public (AD-23 rule 2)
**And** the APK and the Mini App build used for `demo` are built from the same commit that runs on the server

**Given** the `deploy/` folder
**When** the repo is checked
**Then** a file lists the three platform accounts of `demo` (Zalo App, Google Cloud project, Firebase project) and the roles of their holders (owner, admin, billing) per AD-26 rule 6, without emails or phone numbers
**And** if the Google Cloud project has billing enabled, the file records the date the budget and cost alerts were set (changed 29/12/2026: Google Cloud now only serves Firebase)

**Given** the backend runs behind Caddy
**When** the backend is called directly with a fake `X-Forwarded-For` header, and the Caddyfile is checked
**Then** the backend trusts forwarded headers only from the address of Caddy, and the fake header is ignored
**And** the Caddyfile has no path to the image store folder; images go out only through `/files`

**Given** the deployment configuration
**When** the repo is checked
**Then** the repo contains no secret; `deploy/` has the list of required secret names
**And** CORS allows only the origin of the Mini App per the result of S5, with credentials not enabled

**Given** the backend is running on `demo`
**When** the log is read
**Then** the log is JSON on stdout, has a request id, and has no description, phone number, coordinates, token or `/files` query
**And** the springdoc documentation endpoint is turned off outside `local`

**Given** the backup script in `deploy/`
**When** the script runs daily
**Then** there is one PostgreSQL dump and one snapshot of the image store, encrypted, kept off the server, retained for exactly 14 days
**And** the script exits with an error code when the backup fails

**Given** a backup
**When** the team runs a restore trial with the script
**Then** the DB and the image store are loaded back, and the result of the trial is recorded in the repo

**Given** the Development build of the Mini App and the APK of the mobile app
**When** they are pointed at the `demo` environment
**Then** both call the backend from a real phone

**Requirements:** AD-15, AD-22, AD-23 (rule 2), AD-26 (rule 6); NFR-3, NFR-5, NFR-11; M3. The `pilot` environment is outside the scope of v1. Needs: Story 0.1 (the S5 result for CORS), Story 0.4, Stories 0.12 to 0.15 (the components that are deployed).
**To decide:** M3 decided a VPS in Vietnam (27/11/2026); the provider, specification, domain name and the two backup-key holders are still open. No document says where the backup copy is kept off the server. The story reads it as: the location is a parameter of the backup script, and the team decides the value together with M3; the encryption tool is chosen by whoever builds the story and recorded in `deploy/`.

### Story 0.17: Sample data and role-play accounts for the defence

As a development team member,
I want to load a set of sample data and role-play accounts into the `demo` environment with one command,
So that the team can replay the journeys UJ-1 to UJ-10 before the committee.

**Acceptance Criteria:**

**Given** the `demo` environment has just been deployed
**When** the sample data load command is run
**Then** there are role-play accounts for the Admin, Ward Officer, Ward Leader and the Task Assignee of each Handling Unit in in-system mode
**And** there are sample Report Groups in every status, including one Group with many Reports, one Group with a Hazard Flag and one Group with an overdue Task

**Given** the sample data
**When** the data source is checked
**Then** there is no real Resident data; the sample images are taken by the team or have a usable license
**And** the data is created through the system's use cases, not inserted directly into the tables of `core/lifecycle`

**Given** the `demo` environment already has data
**When** the load command is run again
**Then** the command does not create duplicate data

**Requirements:** AD-26; PRD §2.1. Needs: Epics 1 to 12; the demo Resident account must be a Developer or Admin of the Mini App, recorded in the to-do document on the Zalo page. **Do in the last wave**, after the business epics have the corresponding use cases; this is the only story of Epic 0 that is not in the first sprint.

## Epic 1: Accounts, catalogues and Handling Units

Residents register with their Zalo account. Officers log in on their own platform. The Admin creates and locks officer accounts and manages Domains, Categories and Handling Units. After this epic the system has enough users and catalogues to receive Reports.

This epic covers FR-1 to FR-5 and the password, login lock and session lifetime parts of NFR-5. Write owners: `user` belongs to `modules/accounts`; `domain`, `category`, `unit` belong to `modules/catalog`; `credential`, `session` belong to `core/auth`. A change in `core/auth` sends a pull request to the owner of `core`. The default routing rule set belongs to Epic 12. The Admin seeing the number of open Groups when locking a Ward Officer: the query belongs to Epic 4 (FR-18), and Story 1.5 only displays it. The Admin screen for editing settings (Story 1.13) has no FR of its own.

### Story 1.1: Load the catalogues and default Handling Units

As a Ward People's Committee officer receiving the system handover,
I want a freshly installed system to already have the Domains, Categories and default Handling Units,
So that Residents can choose a Category when submitting and the Admin continues to administer from the existing data.

**Acceptance Criteria:**

**Given** an empty DB and `config/seed` with 5 Domains and 16 Categories
**When** the backend starts
**Then** the `domain` table has exactly 5 living-environment Domains, each Domain with a fixed code and a display name equal to the full name in PRD §4
**And** the `category` table has exactly 16 Categories per §3 of `de-xuat-phan-luong-2026-10-29.md`, each Category having a fixed code and belonging to exactly one Domain
**And** there is no Domain about pavements, roads or street lighting

**Given** an empty DB and `config/seed` with 5 Handling Units
**When** the backend starts
**Then** the `unit` table has 5 units with the codes `KTHTDT`, `VHXH`, `TTCU`, `TYT`, `CA`, each unit with a code, a name, a type and a mode
**And** `KTHTDT`, `VHXH`, `TTCU`, `TYT` are in the `IN_SYSTEM` mode; `CA` (Ward Police) is in the `EXTERNAL` mode
**And** no city-level agency is in the default data

**Given** the DB already has default data, and one `domain`, `category` or `unit` row has been renamed or already has `hiddenAt`
**When** the backend restarts
**Then** `modules/catalog` inserts only the missing rows, does not overwrite the edited row and does not clear `hiddenAt` of the hidden row
**And** an existing row is recognised by its code, not by its name: a row that has been renamed is not inserted again
**And** a load that inserts rows writes one `CONFIG` event with the actor `SYSTEM`
**And** the default data is not loaded with Flyway

**Given** the deployment configuration has the Pilot Domain code
**When** the backend starts
**Then** that code points to the Domain Waste and environmental sanitation
**And** if the code matches no Domain in the DB, the application does not start and reports the name of the wrong setting

**Given** a session of a `RESIDENT` account
**When** `GET /api/v1/resident/categories` is called
**Then** it receives the 5 Domains with the Categories of each Domain, and a mark showing which Domain is the Pilot Domain
**And** an account of another role calling this route gets 403; a request with no session gets 401

**Requirements:** FR-4, FR-5 (default data); NFR-5; AD-4, AD-8, AD-16, AD-27. New tables: `domain`, `category`, `unit` (`modules/catalog`), each with a unique code column and a `hiddenAt` column (left empty on load; used by Story 1.11 and 1.12). `GET /resident/categories` is the route Epic 2 uses for the submit screen; it returns only rows that are not hidden.
**To decide:** (1) The documents do not set codes for the 5 Domains and the 16 Categories; the story sets the codes itself in `config/seed`. A Category needs a code because the Admin can rename a Category (Story 1.11), while the default routing rule set (Story 12.1) names specific Categories by name; Story 12.1 does not say what a rule uses to point to a Category, and the team should settle on pointing by this code. The story reads it as: a Category added by the Admin in Story 1.11 gets a code generated by the backend, and the Admin does not enter one. (2) PRD FR-5 does not state the type of each default unit; the story sets the two Divisions as specialised divisions, the Public Service Supply Centre and the Health Station as public service units, and the Ward Police as outside the Ward People's Committee.

### Story 1.2: Create the first Admin when the system is installed

As a Ward People's Committee officer receiving the system handover,
I want a freshly installed system to already have an Admin account,
So that I log in and administer right away without anyone inserting data by hand.

**Acceptance Criteria:**

**Given** the DB has no `ADMIN` account and the deployment configuration has the username and initial password of the first Admin
**When** the backend starts
**Then** `modules/accounts` creates an account with the role `ADMIN`, the password stored as an Argon2 hash in `credential`, and the must-change-password flag turned on
**And** there is one `ACCOUNT` event with the actor `SYSTEM`
**And** the initial password does not appear in the log, in the history event or in the repo

**Given** the DB already has at least one `ADMIN` account
**When** the backend restarts
**Then** no extra account is created and no password is reset

**Given** the DB has no `ADMIN` account and the deployment configuration lacks the first Admin information
**When** the backend starts
**Then** the application does not start and reports the name of the missing setting

**Requirements:** FR-3 (first Admin); NFR-5; AD-4, AD-8, AD-27. New table: `credential` (`core/auth`); add the username and full name columns to `user` (`modules/accounts`). Logging in with this account belongs to Story 1.3.

### Story 1.3: Log in and log out on the web

As an Admin, Ward Officer or Ward Leader,
I want to log in on the web with an account and password, and log out when I am done,
So that only I can use the permissions of my account.

**Acceptance Criteria:**

**Given** an `ADMIN`, `WARD_OFFICER` or `WARD_LEADER` account that is not locked
**When** the user enters the right username and password on the web login screen (`POST /api/v1/auth/login`)
**Then** the backend creates a session and sets an `HttpOnly`, `Secure`, `SameSite=Strict` cookie
**And** the web opens the first page for the role of the account
**And** `GET /api/v1/me` returns the id, full name, role and must-change-password flag of the logged-in account itself

**Given** a username that does not exist, or a wrong password
**When** the login is sent
**Then** the backend returns 401 with the same message for both cases and creates no session
**And** for a real account, the failed-attempt counter goes up by one atomic UPDATE statement, and this value remains after the request fails

**Given** an account that has entered a wrong password 5 times in a row
**When** it logs in again within the next 15 minutes, even with the right password
**Then** the backend rejects with 429 and the code `LOGIN_LOCKED`
**And** after 15 minutes, login with the right password succeeds
**And** every successful login resets the failed-attempt counter to 0

**Given** an account that is locked by an Admin
**When** it logs in with the right password
**Then** the backend rejects with the code `ACCOUNT_LOCKED` and creates no session

**Given** a `TASK_ASSIGNEE` account
**When** it logs in on the web with the right password
**Then** the backend returns the code `WRONG_PLATFORM` and creates no session
**And** the web shows a message saying this account must use the mobile app

**Given** an account with the must-change-password flag has just logged in
**When** the account calls any route other than `GET /me`, `POST /me/password` and `POST /auth/logout`
**Then** the backend returns 403 with the code `PASSWORD_CHANGE_REQUIRED`
**And** the web shows only the change-password screen

**Given** an account with the must-change-password flag is on the change-password screen
**When** the officer enters the right current password and a valid new password (`POST /api/v1/me/password`)
**Then** the new password is stored as a hash, the flag is turned off and the account can use the screens of its role
**And** the current session stays usable and every other session of the account is deleted

**Given** the change-password screen
**When** the current password is wrong, or the new password does not meet the rule
**Then** the backend returns 400 with per-field errors, and the password and the must-change-password flag are unchanged

**Given** a web session with no request for 8 hours
**When** the web sends the next request
**Then** the backend returns 401 and the web goes to the login screen

**Given** a valid session calls a GET
**When** the session filter updates the last activity time
**Then** the update runs outside the read-only transaction of the GET, and the GET still returns 200
**And** an integration test proves this

**Given** a valid web session
**When** the user clicks log out (`POST /api/v1/auth/logout`)
**Then** the `session` row is deleted and the cookie is deleted
**And** the next request using the old cookie gets 401

**Given** an address calling `/auth/login` exceeds the rate limit (the key and threshold are set in the settings)
**When** it calls again
**Then** the backend returns 429
**And** the address is taken from the forwarded header of the reverse proxy (AD-22), not from a header the client sets itself

**Requirements:** FR-2; NFR-5; AD-4 (change password at first login), AD-5, AD-14 (rate limit of `/auth`), AD-27. Client: web. Needs: Story 1.2. This story owns `POST /me/password` and the change-password screen; Story 1.7 reuses them for later self-service changes. Add a last activity time column to `session`; `credential` holds the failed-attempt counter and the login lock expiry time. New error codes: `LOGIN_LOCKED`, `ACCOUNT_LOCKED`, `PASSWORD_CHANGE_REQUIRED`.
**To decide:** (1) The PRD does not state a password strength rule. The story assumes: the new password has at least 8 characters and differs from the current password. (2) The documents do not state the rate limit threshold of `/auth/login`; the team sets the default value in the settings.

### Story 1.4: Admin creates and edits officer accounts

As an Admin,
I want to create and edit accounts for Ward Officers, Task Assignees, Ward Leaders and other Admins on the web,
So that each officer has exactly one account with the right role and Handling Unit.

**Acceptance Criteria:**

**Given** an Admin is logged in on the web
**When** the Admin creates an account (`POST /api/v1/admin/users`) with a username, full name, role `WARD_OFFICER`, `WARD_LEADER` or `ADMIN`, and an initial password
**Then** the account is created with exactly one role, the password stored as a hash, and the must-change-password flag turned on
**And** there is one `ACCOUNT` event recording the creator, the created account, the role and the time; the event does not contain the password
**And** the Admin can create another `ADMIN` account

**Given** the Admin creates an account with the role `TASK_ASSIGNEE`
**When** the Admin selects a Handling Unit in the `IN_SYSTEM` mode that is not hidden
**Then** the account is created and belongs to exactly that one Handling Unit
**And** the unit selection list on the form contains only `IN_SYSTEM` units that are not hidden

**Given** the Admin creates an account with the role `TASK_ASSIGNEE`
**When** the request has no Handling Unit, or selects a unit in the `EXTERNAL` mode, or selects a hidden unit
**Then** the backend returns 400 with an error on the Handling Unit field
**And** a request that creates another role but includes a Handling Unit is also answered with 400

**Given** an account with username X already exists
**When** the Admin creates another account with username X
**Then** the backend returns 409 with the code `ALREADY_EXISTS`

**Given** a request to create an account
**When** it lacks the username, full name, role or initial password, or the role is `RESIDENT`
**Then** the backend returns 400 with per-field errors

**Given** the Admin opens the account screen
**When** the web calls `GET /api/v1/admin/users`
**Then** it receives a `PageResult` of officer accounts, filterable by role, Handling Unit and lock status
**And** the list has no Resident accounts and no field contains a password or hash value

**Given** an id that does not exist, or the id of a Resident account
**When** the Admin calls `GET /api/v1/admin/users/:id` or `PATCH /api/v1/admin/users/:id`
**Then** the backend returns 404
**And** a `WARD_OFFICER`, `WARD_LEADER`, `TASK_ASSIGNEE` or `RESIDENT` account calling any route under `/admin/users` gets 403

**Given** an existing officer account
**When** the Admin edits the full name, or changes the Handling Unit of a Task Assignee to an `IN_SYSTEM` unit that is not hidden
**Then** the change is saved
**And** a request that changes the role or the username is rejected with 400

**Requirements:** FR-3; NFR-4; AD-4, AD-8, AD-9. Client: web. Add the Handling Unit column to `user` (`modules/accounts`).
**To decide:** (1) The PRD says the Admin "edits" accounts but does not say what can be edited; AD-4 mentions a "role change" event. The story assumes: only the full name and the Handling Unit can be edited, no role change, no username change. (2) The PRD does not address changing the Handling Unit of a Task Assignee who has open Tasks; the story does not block it yet.

### Story 1.5: Admin locks, unlocks and resets the password of officer accounts

As an Admin,
I want to lock, unlock and reset the password of officer accounts on the web,
So that people who no longer work cannot enter the system and people who forget their password can get back in.

**Acceptance Criteria:**

**Given** an officer account that is not locked and has a session
**When** the Admin locks the account (`POST /api/v1/admin/users/:id/lock`)
**Then** the account has a lock time, and every `session` and `device_token` row of the account is deleted
**And** the next request using the old session gets 401, and logging in again is rejected with the code `ACCOUNT_LOCKED`
**And** there is one `ACCOUNT` event recording the Admin who acted, the locked account and the time

**Given** a locked account
**When** the Admin unlocks it (`POST /api/v1/admin/users/:id/unlock`)
**Then** the lock time is removed and the account can log in again with the old password
**And** there is one `ACCOUNT` event

**Given** an officer who forgot the password
**When** the Admin resets the password (`POST /api/v1/admin/users/:id/reset-password`) with a new password
**Then** the new password is stored as a hash, the must-change-password flag is turned on, and the failed-attempt counter and the 15-minute login lock are cleared
**And** every existing session of the account is deleted
**And** there is one `ACCOUNT` event; the password does not appear in the event or in the log

**Given** an account that is already locked, or an account that is not locked
**When** the Admin locks the already locked account, or unlocks the account that is not locked
**Then** the backend returns 409 with the code `INVALID_STATE`

**Given** a Ward Officer who still owns open Report Groups
**When** the Admin taps lock on that account on the web
**Then** the lock confirmation box shows the number of those Groups so that the Admin can transfer them, taken from `GET /admin/owner-officers?userId=` (Story 4.11)
**And** before Story 4.11 exists, the confirmation box does not show this number and the lock still works

**Given** an Admin is logged in
**When** the Admin locks their own account
**Then** the backend returns 409 with the code `CANNOT_LOCK_SELF`

**Given** an id that does not exist, or the id of a Resident account
**When** the Admin calls lock, unlock or reset password
**Then** the backend returns 404
**And** an account that is not `ADMIN` calling these three commands gets 403

**Given** any officer account
**When** someone tries to delete the account
**Then** there is no route and no delete button for accounts; an account can only be locked
**And** every foreign key pointing to `user` uses `RESTRICT`

**Given** there are `ACCOUNT` events (create, lock, unlock, reset password)
**When** `ADMIN` calls `GET /api/v1/admin/account-events`, or `WARD_OFFICER`, `WARD_LEADER` call `GET /api/v1/officer/account-events`
**Then** they receive a `PageResult` of events, newest first, each row with the type, the actor, the affected account and the time
**And** `TASK_ASSIGNEE` and `RESIDENT` calling these two routes get 403

**Requirements:** FR-3; FR-2 (a locked account cannot log in, even when an old session exists); NFR-4, NFR-5; AD-4, AD-5, AD-8, AD-9, AD-10 (delete `device_token` on lock). Client: web. New error code: `CANNOT_LOCK_SELF`. The names of the two routes that read `ACCOUNT` events are set by the story; AD-4 states only the three roles that can read. The part where the Admin sees the number of open Tasks and the Owner Officer is notified is in Story 1.14. The query for the number of Groups a Ward Officer owns belongs to Story 4.11 (FR-18); this story only displays that number. Needs: Story 4.11, only for the criterion that shows the number of Groups in the confirmation box.
**To decide:** The PRD does not state whether an Admin can lock themselves, nor that at least one unlocked Admin must always remain. The story assumes: an Admin cannot lock themselves, so at least one usable Admin always remains.

### Story 1.6: Log in and log out on the mobile app

As a Task Assignee,
I want to log in on the mobile app with the account the Admin created for me,
So that I receive and handle Tasks on my phone.

**Acceptance Criteria:**

**Given** a `TASK_ASSIGNEE` account that is not locked
**When** the user enters the right username and password on the login screen of the mobile app
**Then** the backend creates a session and returns a token; the app stores the token with `flutter_secure_storage` and opens the main screen
**And** the app sends the FCM token of the device to `POST /api/v1/assignee/device-token`, and the token is written to `device_token` for this account

**Given** an FCM token already in `device_token` belonging to another account
**When** this `TASK_ASSIGNEE` account sends the same token to `POST /assignee/device-token`
**Then** the `device_token` row is re-linked to this account, and there are never two rows with the same token
**And** an account of another role calling this route gets 403

**Given** a `TASK_ASSIGNEE` account with the must-change-password flag
**When** it logs in successfully on the mobile app
**Then** the app shows only the change-password screen until `POST /me/password` (Story 1.3) succeeds

**Given** a `WARD_OFFICER`, `WARD_LEADER` or `ADMIN` account
**When** it logs in on the mobile app with the right password
**Then** the backend returns the code `WRONG_PLATFORM` and creates no session
**And** the app shows a message saying this account must use the web

**Given** a wrong password, an account under the 15-minute login lock, or an account locked by an Admin
**When** it logs in on the mobile app
**Then** the app shows the `message` of the `ApiError` and stays on the login screen

**Given** a valid mobile session
**When** the user taps log out
**Then** the `session` row and the `device_token` row of this device are deleted at the backend, and the token on the device is deleted
**And** the app goes to the login screen

**Given** the app is open with a session
**When** an Admin locks the account, or the session passes the mobile session lifetime set in the settings
**Then** the next request gets 401 and the app goes to the login screen

**Given** the app was closed while the session was still valid
**When** the app is reopened
**Then** the app goes straight to the main screen without asking for a password

**Requirements:** FR-2; NFR-5, NFR-7; AD-5, AD-10; A6. Client: mobile app. Needs: Story 1.4 (a Task Assignee account exists), Story 1.3 (`POST /me/password`), Story 0.14 (the token registration call point of the shell). This story owns the route and command that register `device_token` (AD-10: unique, re-linked at login); the real login of the shell connects here.
**To decide:** The documents do not state the default value of the mobile session lifetime (NFR-5 states only the 8-hour web session). The story keeps this value in the settings, with the default chosen by the team.

### Story 1.7: Officers change their password and edit their personal profile

As a Ward Officer, Task Assignee, Ward Leader or Admin,
I want to change my own password and edit my own personal profile,
So that my information is correct and only I know my password.

**Acceptance Criteria:**

**Given** an officer logged in on the web, or a Task Assignee logged in on the mobile app
**When** the profile screen is opened
**Then** they see the full name, username, role and Handling Unit (for a Task Assignee), taken from `GET /api/v1/me`
**And** `/me` returns only the account of the calling session and accepts no id parameter

**Given** the profile screen
**When** the officer edits the full name and saves (`PATCH /api/v1/me`)
**Then** the new full name is saved and shows on the next read
**And** `PATCH /me` accepts only `fullName`; any other field is rejected with 400

**Given** an officer who is not forced to change the password, opening the change-password screen from the profile
**When** the officer changes the password with `POST /api/v1/me/password` of Story 1.3
**Then** the screen shows that the change succeeded, and the officer stays in the current session
**And** the screen exists on the web and on the mobile app

**Given** a `WARD_LEADER` account
**When** it calls `PATCH /me` or `POST /me/password`
**Then** the command runs
**And** every other write route still returns 403 for this account

**Requirements:** FR-2; NFR-4, NFR-5; AD-3 (the Ward Leader can use `/me`), AD-5. Client: web and mobile app. Needs: Story 1.3 (`POST /me/password`, `GET /me`), Story 1.6 (the screen on the mobile app). This story owns `PATCH /me`; Story 1.10 only adds the Mini App screen.
**Decided (updated 24/12/2026):** an officer's personal profile has the full name, year of birth (YoB), phone number, password, email, avatar, position and department.
**Still to decide:** which fields the officer can edit and which the Admin manages. The story spec on branch `feat/1-7-staff-profile-password` (PR 55, not merged) records a decision of 25/12/2026: the officer edits the full name, year of birth, phone number, email and avatar, and changes the password; the Admin manages the position and department. The AC above are not yet updated to this list (`PATCH /me` currently accepts only `fullName`).

### Story 1.8: Residents enter the Mini App with their Zalo account

As a Resident,
I want to open the Mini App and be in straight away with my Zalo account,
So that I do not have to remember a password or go through a login screen.

**Acceptance Criteria:**

**Given** a Zalo user opens the Mini App for the first time
**When** the Mini App calls `getAccessToken` and sends the token to `POST /api/v1/auth/zalo`
**Then** `modules/accounts` calls `integrations/zalo` to get the `id` from Zalo Graph `/v2.0/me` (with `appsecret_proof` per the result of S4)
**And** a `user` row is created with `zaloId` equal to that `id`, the role `RESIDENT`, and an empty `registeredAt`, meaning not registered
**And** `core/auth` creates a session; the Mini App stores the token with `nativeStorage` and opens the main screen, with no login screen

**Given** a Resident who already has an account
**When** the Mini App is reopened, or the token on the device is lost, or the backend returns 401
**Then** the Mini App repeats the flow above silently and enters the same old account
**And** no second account is created for the same Zalo `id`

**Given** two first `POST /auth/zalo` requests of the same Zalo `id` arrive at the same time
**When** both run
**Then** the DB has exactly one account for that `id`, thanks to the unique index on `zaloId`
**And** both requests receive a session of the same account, and no request gets an error

**Given** a `POST /auth/zalo` request
**When** the request body has an `id` or `zaloId` field sent by the client itself
**Then** the backend rejects the request; the `id` is taken only from Zalo Graph

**Given** a wrong or expired access token
**When** `POST /auth/zalo` is called
**Then** the backend returns 401, creates no account and creates no session

**Given** Zalo Graph does not respond within the call timeout
**When** `POST /auth/zalo` is called
**Then** the backend returns an error with the code `ZALO_UNAVAILABLE`, and the Mini App shows a retry button

**Given** a `RESIDENT` account
**When** it calls `POST /auth/login` with any username or password, or uses its token to call a route under `/officer`, `/admin`, `/assignee`
**Then** it cannot log in with a password, because a Resident account has no `credential`
**And** the routes of other roles return 403; no API changes the role of a Resident account

**Given** a Resident who has not registered
**When** the Mini App is opened
**Then** they can still view the screens of the Mini App
**And** `GET /api/v1/me` returns the not-registered state (`registeredAt` is empty)

**Requirements:** FR-1, FR-2 (a Resident enters with a Zalo account, no password, no password recovery); AD-5, AD-6, AD-8, AD-24; S0, S4, S9. Client: Mini App; every `zmp-sdk` call is in `apps/mini-app/src/zalo`. New error code: `ZALO_UNAVAILABLE`. Add the phone number, `phoneVerified`, `registeredAt` (nullable) columns to `user` (`modules/accounts`); Story 1.9 writes these columns. The `zaloOaUserId` column (mapping by OA) is later work in the architecture; the story does not add it. Needs: Story 1.3 (`GET /me`), Story 0.13 (the Mini App shell, whose silent login connects here), the result of Story 0.1 (S0 passes; if it fails, stop this story).
**To decide:** The documents do not state the default value of the Mini App session lifetime. The story keeps this value in the settings; when the session expires, the Mini App logs in again silently.

### Story 1.9: Residents register an account with their phone number

As a Resident,
I want to register a WRMS account with one confirmation step and my phone number,
So that I can submit Reports and the Ward Officer can contact me when needed.

**Acceptance Criteria:**

**Given** a Resident who has not registered
**When** they tap "Gửi phản ánh" (Submit a Report) in the Mini App for the first time
**Then** the Mini App opens the registration step; the behaviour of the submit screen belongs to Epic 2
**And** the registration step shows a confirmation to use the Zalo account and an explanation of why the phone number is requested: the Ward Officer contacts them when needed
**And** the registration step has no field other than the phone number, no password, no SMS code

**Given** the deployment configuration sets the phone number source to `ZALO` (the default)
**When** the Resident agrees to give the phone number
**Then** the Mini App calls `getPhoneNumber` and sends the token to `POST /api/v1/resident/phone`
**And** the backend exchanges the token for the number through Zalo Graph `/v2.0/me/info`, stores the number with `phoneVerified = true` and writes `registeredAt`
**And** in this option, a request that sends a phone number directly instead of a token is answered with 400

**Given** the deployment configuration sets the phone number source to `ZALO` (the default)
**When** the Resident refuses to give the phone number
**Then** the account stays in the not-registered state and the Resident stays in the registration step
**And** the Mini App explains that a phone number is needed to submit a Report, and allows a retry

**Given** the deployment configuration sets the phone number source to `SELF_ENTRY`
**When** the Resident types in a phone number and confirms
**Then** `POST /api/v1/resident/phone` stores the number with `phoneVerified = false` and writes `registeredAt`, with no verification step
**And** a number that is not in the Vietnamese phone number format is answered with 400 with per-field errors; without a number the Resident cannot register
**And** in this option, a request that sends a token instead of a number is answered with 400

**Given** the phone number token has expired, or Zalo Graph returns an error
**When** `POST /resident/phone` is called
**Then** the backend returns an error, the account stays not registered, and the Mini App allows a retry

**Given** registration has just completed
**When** the backend returns the result
**Then** `GET /me` returns the registered state, with the role still `RESIDENT`
**And** the Mini App leaves the registration step so that the Resident can continue submitting; on later taps of "Gửi phản ánh" the registration step no longer shows

**Given** an account that is not `RESIDENT`
**When** it calls `POST /resident/phone`
**Then** the backend returns 403
**And** the phone number does not appear in the log

**Requirements:** FR-1; AD-1, AD-6, AD-22, AD-24; S2. Client: Mini App. Writes the phone number, `phoneVerified`, `registeredAt` columns created by Story 1.8. The backend rejecting a Report submit command from a not-registered account belongs to Story 2.4. Needs: Story 1.8; the deployment configuration decides which option is turned on (AD-6 rule 4); S2 on 22/11/2026 passed with a Developer account, so `demo` uses `ZALO`.
**Decided (updated 24/12/2026):** when a Resident registers, the Zalo Mini App takes the phone number from the Resident's Zalo account (option `ZALO`).
**Still to decide:** whether to keep the `SELF_ENTRY` option. If kept: PRD line 318 says only that the Resident types in the phone number themselves, with no verification; the Vietnamese number format rule is the story's own reading: 10 digits starting with 0, or `+84` followed by 9 digits.

### Story 1.10: Residents view and edit their own profile

As a Resident,
I want to view and edit my own profile in the Mini App,
So that the Ward Officer contacts the right person at the right number.

**Acceptance Criteria:**

**Given** a Resident who has registered
**When** the profile screen is opened in the Mini App
**Then** they see their full name (empty if not entered) and phone number, taken from `GET /api/v1/me`
**And** there is no password section and no password recovery section

**Given** the profile screen
**When** the Resident enters or edits the full name and saves (`PATCH /api/v1/me`)
**Then** the new full name is saved and shows on the next read
**And** the route is `PATCH /me` of Story 1.7, which accepts only `fullName`; any other field is rejected with 400

**Given** the profile screen
**When** the Resident changes the phone number
**Then** the Mini App reuses exactly the flow of Story 1.9 (`POST /resident/phone`), per the option turned on in the deployment configuration
**And** the new number replaces the old number, and `registeredAt` keeps the value of the first registration

**Given** a Resident who has not registered
**When** the profile screen is opened
**Then** they see the not-registered state and a button that opens the registration step of Story 1.9

**Given** `/me`
**When** a Resident calls `GET /me` or `PATCH /me`
**Then** only the account of the calling session can be read and edited; the route accepts no id parameter

**Requirements:** FR-2 (a Resident can edit their own profile); AD-5, AD-6. Client: Mini App. Needs: Story 1.9, Story 1.7 (`PATCH /me`).
**Decided (updated 24/12/2026):** the Resident profile has the full name, year of birth (YoB), phone number, email and avatar. There is no password, because the Resident enters the Mini App with a Zalo account (Story 1.8, 1.9). The AC above are not yet updated to this list (`PATCH /me` currently accepts only `fullName`).
**Still to decide:** the PRD does not state how a Resident changes the phone number after registering. The story assumes: changing the number goes through the same registration flow.

### Story 1.11: Admin manages Domains and Categories

As an Admin,
I want to add, edit and hide Domains and Categories on the web,
So that the catalogue Residents choose from when submitting always matches how the ward classifies.

**Acceptance Criteria:**

**Given** the Admin opens the catalogue screen on the web
**When** the web calls `GET /api/v1/admin/domains`
**Then** they see every Domain with its Categories, including hidden rows, with a mark for hidden rows and for the Pilot Domain
**And** the screen has no AI on/off operation

**Given** the catalogue screen
**When** the Admin adds a Domain with a code and a display name, or adds a Category with a name under a Domain
**Then** the new row is saved; each Category belongs to exactly one Domain
**And** a Domain code that duplicates an existing code is answered with 409 and the code `ALREADY_EXISTS`
**And** a new Category gets a unique code generated by the backend; the add and edit Category requests have no code field
**And** a missing Domain code, a missing name, or a Category with no Domain is answered with 400 with per-field errors

**Given** an existing Domain or Category
**When** the Admin edits the display name
**Then** the new name is saved
**And** a request that changes the code of a Domain, or moves a Category to another Domain, is rejected with 400

**Given** a Category that is shown
**When** the Admin hides that Category (`POST /api/v1/admin/categories/:id/hide`)
**Then** `GET /resident/categories` no longer returns that Category
**And** the `category` row remains and its name can still be read by id, so that old Reports of that Category show the right Category name

**Given** a Domain that is not the Pilot Domain
**When** the Admin hides that Domain
**Then** `GET /resident/categories` no longer returns that Domain and its Categories

**Given** a hidden Domain that has a Category that was hidden separately
**When** the Admin unhides the Domain
**Then** the separately hidden Category stays hidden; every `domain` and `category` row of the Domain can still be read by id while hidden

**Given** the Pilot Domain
**When** the Admin hides this Domain
**Then** the backend returns 409 with the code `PILOT_DOMAIN_PROTECTED`, and the web shows no hide button for this Domain
**And** the Admin can still change its display name

**Given** a Domain or Category that is hidden
**When** the Admin unhides it
**Then** that row shows again in `GET /resident/categories`
**And** hiding a row that is already hidden, or unhiding a row that is not hidden, is answered with 409 and the code `INVALID_STATE`

**Given** a successful add, edit, hide or unhide of the catalogue
**When** the command ends
**Then** there is one `CONFIG` event recording the Admin who acted, the affected row and the time
**And** there is no route to delete a Domain or Category; hiding sets a time column

**Given** an id that does not exist
**When** the Admin calls edit or hide
**Then** the backend returns 404
**And** an account that is not `ADMIN`, including `WARD_LEADER`, calling the catalogue routes under `/admin` gets 403

**Requirements:** FR-4; NFR-4; AD-4, AD-8, AD-16. Client: web. Uses the `hiddenAt` column of `domain` and `category` created by Story 1.1. New error code: `PILOT_DOMAIN_PROTECTED`. A Category added by the Admin gets a code generated by the backend, which cannot be edited (see "To decide" of Story 1.1). The backend rejecting a Report submit command with a hidden Category belongs to Story 2.4.
**To decide:** (1) The PRD states only "hide", not unhide; the story allows unhide so that a wrong hide can be fixed. (2) The PRD forbids changing only the code of the Pilot Domain; the code of a Domain with Image Labels is also in the deployment configuration (AD-16), so the story does not allow changing the code of any Domain after it is created. (3) The PRD does not state whether a Category can move to another Domain; the story does not allow it.

### Story 1.12: Admin manages Handling Units

As an Admin,
I want to add, edit and hide Handling Units, set the mode of each unit and see the officers of each unit,
So that Tasks are assigned to the unit that is actually taking the work.

**Acceptance Criteria:**

**Given** the Admin opens the Handling Unit screen on the web
**When** the web calls `GET /api/v1/admin/units`
**Then** they see every unit, including hidden units, each row with the code, name, type (specialised division, public service unit, outside the Ward People's Committee), mode (`IN_SYSTEM` or `EXTERNAL`) and the number of Task Assignees
**And** an `IN_SYSTEM` unit that has no unlocked Task Assignee account shows a warning on its row

**Given** the Handling Unit screen
**When** the Admin adds a unit with a code, name, type and mode
**Then** the unit is saved
**And** a code that duplicates an existing code is answered with 409 and the code `ALREADY_EXISTS`
**And** a missing code, name, type or mode, or a value outside the allowed list, is answered with 400 with per-field errors
**And** the add-unit screen shows a note: add only units located in the ward, do not add city-level agencies

**Given** an existing unit
**When** the Admin edits the name, type or mode
**Then** the change is saved
**And** a request that changes the code is rejected with 400

**Given** an `IN_SYSTEM` unit that still has unlocked Task Assignee accounts
**When** the Admin changes the mode to `EXTERNAL`
**Then** the backend returns 409 with the code `UNIT_HAS_ASSIGNEES`

**Given** an existing unit
**When** the Admin opens the unit detail (`GET /api/v1/admin/units/:id`)
**Then** they see the list of officers in the unit, each with full name, username and lock status
**And** an id that does not exist returns 404

**Given** a unit that is shown
**When** the Admin hides the unit (`POST /api/v1/admin/units/:id/hide`)
**Then** the unit is no longer in the Handling Unit selection list when creating a Task Assignee account (Story 1.4)
**And** the `unit` row remains and its name can still be read by id, so that old Tasks show the right unit name
**And** the Admin can unhide it; hiding a unit that is already hidden, or unhiding a unit that is not hidden, is answered with 409 and the code `INVALID_STATE`

**Given** a successful add, edit, hide or unhide of a unit
**When** the command ends
**Then** there is one `CONFIG` event recording the Admin who acted, the affected unit and the time
**And** there is no route to delete a unit

**Given** an account that is not `ADMIN`, including `WARD_LEADER`
**When** it calls the unit routes under `/admin`
**Then** the backend returns 403

**Requirements:** FR-5; NFR-4; AD-4, AD-8, AD-16. Client: web. Uses the `hiddenAt` column of `unit` created by Story 1.1. New error code: `UNIT_HAS_ASSIGNEES`. Filtering hidden units out of the Routing Suggestion belongs to Epic 12, and out of the Task assignment step belongs to Epic 6. Blocking a change of a Unit that is the default Lead Unit to `EXTERNAL` (AD-18) belongs to Epic 12.
**To decide:** (1) The PRD states only "hide", not unhide; the story allows unhide. (2) The PRD states a warning when a unit "has no Task Assignee yet"; the story counts by unlocked accounts, because a locked account cannot receive Tasks. (3) The PRD does not address changing the mode to "off-system coordination" while the unit still has Task Assignees; the story blocks it. (4) FR-5 says there are only units located in the ward and no city-level agencies; the system has no data to check this. The story reads it as: this is a rule for the Admin, the screen only reminds, and the backend does not block.

### Story 1.13: Admin views and edits settings

As an Admin,
I want to view and edit the configuration values of the system on the web,
So that I adjust time limits, quotas and consent text without editing code.

**Acceptance Criteria:**

**Given** an Admin is logged in on the web
**When** the web calls `GET /api/v1/admin/settings`
**Then** it receives the list of every key in the `core/settings` enum, each row with the key, the type, the current value and the last edit time
**And** the response contains no secret; `WARD_OFFICER`, `WARD_LEADER`, `TASK_ASSIGNEE`, `RESIDENT` calling this route get 403

**Given** a setting key and a value of the right type for that key
**When** the Admin edits it (`PATCH /api/v1/admin/settings/:key`)
**Then** the new value is saved and takes effect on the next read
**And** there is one `CONFIG` event recording the Admin who acted, the key, the old value, the new value and the time

**Given** a value of the wrong type or outside the range of the key (per the `core/settings` enum)
**When** the Admin edits
**Then** the backend returns 400 with an error on the value field and saves nothing
**And** a key that is not in the enum is answered with 404

**Given** two Admins edit the same key
**When** the two commands run one after the other
**Then** the later write wins, with no conflict error

**Given** the key is the data-processing consent text (Story 2.1)
**When** the Admin edits the text and saves
**Then** the consent text version goes up by 1 in the same transaction
**And** editing any other key does not change the consent version

**Given** the Admin opens the setting screen on the web
**When** they enter an invalid value and save
**Then** the screen shows the per-field error from the `ApiError` and keeps the entered value

**Requirements:** AD-16; PRD §4 (the Admin role administers time limits); no FR of its own. Client: web (`/admin`). Needs: Story 1.3. Stories that need to edit a setting write `Needs:` pointing to this story.
**To decide:** The PRD lacks an FR for the setting edit screen; the story follows AD-16 and the Admin role in PRD §4.

### Story 1.14: Notify the Owner Officer when locking a Task Assignee who still has open Tasks

As an Admin,
I want to see the number of open Tasks of the Task Assignee I am about to lock, and have the system notify the Owner Officer,
So that the Tasks of the locked person are withdrawn and reassigned, not forgotten.

**Acceptance Criteria:**

**Given** a Task Assignee who is the Assignee of n open Tasks
**When** the Admin opens that account's detail, or taps lock on the web
**Then** the web shows the number n before the Admin confirms the lock
**And** the number n counts Tasks in Assigned, Accepted, Submitted, Returned, On Hold, or Declined not yet reviewed

**Given** that Task Assignee has open Tasks belonging to the Groups of two different Owner Officers
**When** the Admin confirms the lock (`POST /admin/users/:id/lock`)
**Then** in the same lock transaction, `core/notification` inserts exactly one notification row for each Owner Officer, even if that person owns many affected Tasks
**And** the notification row holds only the type, the id of the locked account and the number of affected Tasks; it holds no wording
**And** the response of the lock command returns the number n

**Given** the lock command has just finished
**When** the open Tasks of the locked person are read
**Then** their status and Assignee are unchanged; withdrawing and reassigning is done by the Owner Officer (FR-43, FR-25)

**Given** a Task Assignee with no open Task, or an account of another role
**When** the Admin locks the account
**Then** no notification row is inserted and the number n is 0

**Given** `modules/accounts` needs to count Tasks
**When** the lock use case runs
**Then** it reads `task` and `report_group` with SQL, and writes to no table of `core/lifecycle`

**Requirements:** FR-3 (locking a Task Assignee who still has open Tasks); AD-10, AD-27. Client: web. Extends the lock command of Story 1.5. The notification type is added to the `core/notification` enum; the wording and the notification list screen belong to Epic 9. Needs: Epic 6 (the `task` table and the Assignee), Epic 4 (the `ownerOfficer` column of `report_group`). Do after Epic 6, not in wave 2.
**To decide:** FR-34 does not list this notification among the events that notify the Owner Officer, although FR-3 requires it. The story adds the enum value of this new notification type; Epic 9 writes the wording.

## Epic 2: Submitting a Report

A Resident submits a Report within a few minutes from the Zalo Mini App: choose the Category, take or choose images, confirm the location, consent to data processing. The Report is received immediately, without waiting for AI, and is not lost when the network is weak.

This epic covers FR-6, FR-7, FR-8, NFR-1 and the Report submission part of NFR-10. Write owner: `report`, `report_group` belong to `core/lifecycle` (command `submitReport`, written by the epic owner and sent as a pull request to the owner of `core/lifecycle`); `consent` belongs to `modules/submission`. The submit command does not call the AI Module and does not write `ai_analysis` (AD-12). Creating the Routing Suggestion at submission belongs to Epic 12. The Submitter's Report list and the progress detail belong to Epic 9 (FR-31).

### Story 2.1: Consent to personal data processing before submitting

As a Resident,
I want to read and consent to the Ward People's Committee processing my images, location and contact information before I submit my first Report,
So that I know what my data is used for, who sees it and how long it is kept.

**Acceptance Criteria:**

**Given** a setting holds the consent text and the current version (default loaded from `config/seed`)
**When** the Mini App calls `GET /api/v1/resident/consent`
**Then** it receives the current version, the text, and whether the caller has consented to that version
**And** the response concerns only the caller; an account that is not `RESIDENT` receives 403

**Given** the default consent text
**When** the text is read
**Then** the text states the purpose of processing images, location and contact information
**And** it states who may view them: the Admin and Ward Officers of the Ward People's Committee, the Ward Leader of the Ward People's Committee, and the Task Assignee assigned the work
**And** it states the period after which detailed data of rejected Reports and discarded images is hidden and then purged (default 90 days, set in a setting) and the retention period for other Reports (default 24 months, set in a setting)
**And** it states that WRMS does not send the Submitter's images, description or contact information outside the Ward People's Committee, the only exception being the coordinates and a location typed by the Submitter, sent to the VietMap service to be turned into an address or coordinates
**And** it states that when the ward escalates work to a higher level, or reports to the Ward Police or the hazardous waste collection unit, officers may share images, description and location, without the Submitter's name and phone number

**Given** a Resident who has not consented to the current version
**When** they open the consent step in the Mini App submit flow and tap consent (`POST /api/v1/resident/consent` with the version being displayed)
**Then** `modules/submission` stores one `consent` row with the account, the version and a timestamp written by the backend
**And** a later `GET /resident/consent` returns consented

**Given** a Resident who has not consented to the current version taps submit
**When** the Mini App checks consent before sending the command
**Then** the Mini App opens the consent step; the command is sent only after consent
**And** when a resend from the queue gets `CONSENT_REQUIRED` from the backend, the Mini App keeps the draft, opens the consent step, and after consent resends with the same `Idempotency-Key`

**Given** the consent step is displayed
**When** the Resident does not consent
**Then** the Mini App does not send the submit command and returns to the previous screen, keeping the content already entered (Story 2.8 keeps this content as a draft on the phone, for at most 24 hours)

**Given** a Resident who has consented to version 1, and the version in the setting changes to 2
**When** the Resident submits the next Report
**Then** `GET /resident/consent` returns not consented and the Mini App shows the consent step again with the version 2 text
**And** after consent, the `consent` table has an additional row for version 2; the version 1 row is unchanged

**Given** the Mini App is displaying an old version
**When** it sends `POST /resident/consent` with a version different from the current version
**Then** the backend returns 409 with code `CONSENT_VERSION_OUTDATED` and stores nothing
**And** the Mini App reloads the current text

**Given** a Resident who has consented to the current version
**When** they send `POST /resident/consent` again with the same version, or submit later Reports
**Then** there is no second `consent` row for the same account and version, and the original consent timestamp is unchanged
**And** the Mini App does not show the consent step again

**Requirements:** FR-8; PRD §8.1; AD-1, AD-15, AD-16. Client: Mini App. New table: `consent` (`modules/submission`), unique per account and version. Add setting keys: consent text, version, number of months to keep other Reports (default 24); number of days to keep hidden data (default 90), shared with Epic 11. New error code: `CONSENT_VERSION_OUTDATED`. The backend rejecting the submit command when consent is missing is in Story 2.4; the submit button and the submit command are built by Story 2.4, and this story provides the consent step and the check function for Story 2.4 and 2.8 to call. Needs: Story 1.8; the setting-edit story of Epic 1 (changing the consent text and version).
**Decided (updated 24/12/2026):** (1) A Resident who does not give the system permission has some functions limited. (2) When the Resident does not consent, the Report draft is kept for 24 hours.
**Still to decide:** (1) AD-16 puts the consent text in a setting the Admin can edit; the Admin edits it in the setting-edit story of Epic 1, and the version goes up when the text changes. This story only reads the setting. (2) M9: whether the consent text mentions the backup kept an extra 14 days; the story does not mention it yet. (3) 24 months is a provisional PRD value (open questions 10, 11). (4) PRD §8.1 includes the hazardous waste collection unit among the places the ward may share data with; the Consequences part of FR-8 lists only the higher level and the Ward Police. The story reads it as: the consent text follows §8.1 and names all three. (5) FR-8 only says consent is required "before the first Report is submitted". In the current story order, the phone number (Story 1.9), the uploaded images (Story 2.2) and the location token (Story 2.7) reach the backend before the consent step, and the location step (Story 2.3) opens before the consent step (since 29/12/2026 the map loads from the project server and sends nothing to a third party). The story reads it as: keep this order. When the Resident does not consent, the uploaded images are deleted after the cleanup period of the cleanup job for unattached images (Story 0.11), the backend does not store coordinates at the token exchange step (Story 2.7), and the phone number stays in the account. The team decides whether to move the consent step ahead of the registration step and the add-image step. (6) Which functions are limited when the Resident does not consent.

### Story 2.2: Choose a Category, enter a description and add images

As a Resident,
I want to choose a Category, write a description and add photos or library images on the submit screen,
So that my Report has enough information for the ward to handle.

**Acceptance Criteria:**

**Given** a registered Resident (Story 1.9) opens the submit screen
**When** the Mini App calls `GET /resident/categories`
**Then** the screen shows the visible Categories, ordered by Domain, and the Resident can choose exactly one Category
**And** a hidden Category or Domain is not in the list

**Given** the submit screen
**When** the Resident chooses a Category that belongs to a Pilot Domain
**Then** the screen shows a fixed safety notice: if you see a syringe, chemicals, a battery or an accumulator, do not touch it, take the photo from a distance, do not clean it up yourself
**And** the notice does not block going forward; choosing a Category of another Domain shows no notice

**Given** the submit screen
**When** the Resident takes a photo directly or chooses an image from the library (per the decided option S1)
**Then** the Mini App compresses each image to at most 2 MB and uploads it to `POST /api/v1/uploads`, receiving an `uploadId` for each image
**And** the screen shows the added images in the order they were added, and the Resident can remove any image

**Given** the maximum number of images per Report is read from `/config` (default 5, set in a setting)
**When** the Resident has added the maximum number of images
**Then** the Mini App does not allow adding more images and shows the limit

**Given** the submit screen with any Category, including the Categories of Noise and Air and odour
**When** the Resident has not chosen a Category, or no image has finished uploading
**Then** the Mini App does not allow moving to the location step and states clearly what is missing
**And** the description is a text field; it may be left empty and the Resident can still go forward

**Given** an image is uploading
**When** the network is lost, or the backend rejects the image (not an image, over the size limit, over the upload quota)
**Then** that image shows an error state with the server `message` if present, and can be retried or removed
**And** images already uploaded and the content already entered are not lost

**Given** the phone has a large system font size
**When** the submit screen is opened
**Then** text follows the system font size, the interface is in Vietnamese, and no part hides the continue button

**Requirements:** FR-6; NFR-7, NFR-10 (compress images to at most 2 MB); AD-14, AD-16, AD-24. Client: Mini App. Add a setting key for the maximum number of images (default 5) and include it in the Resident `/config` projection. The registration step that opens on the first tap of submit belongs to Story 1.9. Needs: Story 1.1 (`GET /resident/categories`), Story 1.9; result of Story 0.2 (S1).
**Decided (updated 24/12/2026):** an uploaded image, a location and a Category are required; the description is optional, at most 300 words.
**Still to decide:** FR-1 says the registration step opens "when the first Report is submitted"; the story reads this as when the Resident enters the submit screen, not when they tap the final submit button, so the Resident does not lose entered content.

### Story 2.3: Pin the location on the map within the ward boundary

As a Resident,
I want to see and drag a location pin on the map before submitting,
So that the Report points to the exact place of the problem and lies within Hòa Xuân ward.

**Acceptance Criteria:**

**Given** `deploy/` has a way to cut a PMTiles file to the frame of `config/boundary.geojson`
**When** `demo` is deployed
**Then** `/map/` serves the PMTiles file, style, fonts and sprites; a request with a `Range` header gets 206
**And** the Mini App origin can read `/map/`, and the style points to no other domain

**Given** a Development build of the Mini App opened on a real phone
**When** the map screen is opened
**Then** the S6 result is recorded in `spikes/zalo-login/KET-QUA.md`: whether the map appears, the app package size (under 10 MB) and the largest file (under 3 MB)
**And** if it fails, the map uses Leaflet 1.9.4 with `protomaps-leaflet`, reading the same PMTiles file; the other criteria are unchanged

**Given** the Mini App has obtained `mapStyleUrl` and the boundary file from `GET /api/v1/config`
**When** the Resident opens the location step
**Then** they see a MapLibre map restricted to the ward's frame, with the OpenStreetMap and Protomaps attribution
**And** the Mini App uses the boundary file from `/config` itself, not a bundled copy

**Given** the location step has no location from any source (no GPS, and no image has EXIF coordinates)
**When** the Resident has not placed the pin and has not typed a location
**Then** the location step also shows a location input; the Mini App asks for a pin on the map or a typed location, and does not allow moving to the submit step
**And** no default location is filled in automatically

**Given** the location input is enabled and the Resident has not placed the pin
**When** the Resident types a location and taps continue
**Then** the Mini App allows moving to the submit step and sends the typed location with the submit command, and the location source is `TEXT`
**And** the Mini App does not turn the typed location into coordinates and does not check the boundary for it; the backend turns it into coordinates when it receives the submit command (Story 2.4)
**And** if the backend rejects the typed location (it cannot be turned into coordinates, or the coordinates are outside the ward), the Mini App shows the backend message and returns the Resident to the location step to type again or drop a pin; the images and the entered content are not lost

**Given** there is already a location from GPS (location token) or from the EXIF coordinates of an image (Story 2.7)
**When** the Resident is in the location step
**Then** the location input is disabled; the Resident can still drag the pin

**Given** the map is open
**When** the Resident taps to place the pin or drags the pin elsewhere
**Then** the pin is always shown, the coordinates `lat`, `lng` (WGS84) update with the pin, and the location source is `PIN`

**Given** the pin is outside the union of the three Areas Hòa Xuân, Hòa Châu, Hòa Phước
**When** the Resident taps continue
**Then** the Mini App does not allow moving to the submit step and shows a message explaining that the location is outside Hòa Xuân ward
**And** dragging the pin inside the boundary allows going forward

**Given** the map fails to load (no network, `/map/` returns an error, or the webview has no WebGL)
**When** the Resident opens the location step
**Then** the Mini App reports that the map failed to load and offers a retry; the images and the entered content are not lost
**And** while there are no coordinates from any source, the Resident can still continue by typing a location in the input; until they do, the Mini App does not allow moving to the submit step

**Given** the Mini App source code
**When** searching for calls to an API that converts coordinates to an address, or a typed location to coordinates
**Then** there are none; the Mini App only loads the map from the project server

**Requirements:** FR-7 (pin, typed location, boundary); NFR-8; AD-17, AD-21, AD-24. Client: Mini App. Add `mapStyleUrl` to the `/config` projection of every role. The backend checks the boundary a final time in Story 2.4. Needs: Story 0.9 (the real boundary file and `/config`), Story 0.16 (the `demo` environment). S6 is checked in this story, before the pin screen is built.
**Decided (updated 24/12/2026):** (1) Some images come without a location: when there is no GPS and no image has EXIF coordinates, the location step also shows a location input; the coordinates are obtained after the Resident submits. When there is already a location from GPS (location token) or EXIF, the input is disabled. (2) The Report can still be submitted, provided the Resident types a location in the input or drops a pin on the map. These two points replace the earlier reading of the story (the pin step has only the map and the pin; with no map and no coordinates the Report cannot be submitted). (3) A typed location has the location source `TEXT`; the backend turns it into coordinates as soon as it receives the submit command (Story 2.4). If it cannot, or the coordinates are outside the ward, the backend rejects the command and the Mini App asks the Resident to type again or drop a pin. The AC above are updated for all three points.

### Story 2.4: Submit a Report

As a Resident,
I want to tap submit on a fully entered Report,
So that the Report is created right away and reaches the ward without waiting for the AI.

**Acceptance Criteria:**

**Given** a Resident who is registered, has consented to the current text version, has a visible Category, has from 1 up to the maximum number of images (default 5, set in a setting) of their own unattached `uploadId`, and has a location within the boundary (coordinates, or a typed location that the backend can turn into coordinates)
**When** the Mini App sends `POST /api/v1/resident/reports` with an `Idempotency-Key` header
**Then** the backend returns 201 with the Report id, status Submitted, submission time, Area and address (left empty until Story 2.6)

**Given** a valid submit command
**When** `submitReport` runs in one transaction
**Then** there is one `report` row with the Submitter, Category, description, `lat`, `lng`, location source (`GPS`, `EXIF`, `PIN` or `TEXT`), `areaCode` assigned from the coordinates per `config/boundary.geojson`, and the time the backend received the command (the address column is added by Story 2.6)
**And** the Report belongs to a new single-member Report Group at `SUBMITTED`; the `report` table has no status column
**And** the images are attached to the Report in the exact order they were sent, through the image-to-Report link with order that this story adds to the `image` table

**Given** a submit command has just succeeded
**When** the DB is checked
**Then** there is one `CASE` event in `core/history` for the submission, the actor is the Submitter, listing the Group id and Report id; the payload does not contain the description, coordinates, address, typed location or phone number
**And** no `notification` row is inserted and the backend does not call the AI Module in this request; the `ai_analysis` table does not exist yet in this story, it is created by Story 3.1

**Given** a submit command
**When** it lacks a Category, has no image, has more images than the maximum in the setting, lacks a location, has a description longer than the maximum number of words in the setting (default 300), has a typed location longer than the maximum number of characters in the setting (default 200), or the Category is hidden, belongs to a hidden Domain, or does not exist
**Then** the backend returns 400 with field-level errors and creates nothing
**And** there is a test for the branch of a Category in a hidden Domain

**Given** a submit command with a location outside the Hòa Xuân ward boundary
**When** the backend checks the boundary
**Then** the backend returns 400 with code `OUT_OF_BOUNDARY` and a `message` explaining that the location is outside the ward
**And** the Mini App shows that `message`

**Given** a submit command with a location typed by the Resident instead of coordinates (Story 2.3)
**When** the backend receives the submit command
**Then** the backend turns that location into coordinates within the request, then checks the boundary and assigns `areaCode` as it does for submitted coordinates
**And** the `report` row stores the resulting coordinates, the location source `TEXT`, and the text the Resident typed
**And** the conversion runs before the transaction opens, through `integrations/map`: VietMap Geocode v4 gives the `ref_id` of the first result, then Place v4 gives the coordinates (AD-21)
**And** the backend calls VietMap only after it has read the `Idempotency-Key` and checked registration, consent and the fields of the command; a command rejected at those steps does not call VietMap (AD-19, AD-21)
**And** logs and error messages contain no VietMap key, typed location or called URL

**Given** a submit command with a typed location
**When** the backend cannot turn the location into coordinates, or the resulting coordinates are outside the Hòa Xuân ward boundary
**Then** the backend returns 400 with code `LOCATION_UNRESOLVED` (cannot be converted) or `OUT_OF_BOUNDARY` (outside the ward), with an explanatory `message`, and creates nothing
**And** a VietMap failure, exhausted quota (423) or call timeout also returns `LOCATION_UNRESOLVED`, with a `message` suggesting a pin
**And** the Mini App shows that `message` and returns the Resident to the location step to type again or drop a pin; the images and the entered content are not lost

**Given** an account that is not registered, or has not consented to the current text version
**When** it sends `POST /resident/reports`
**Then** the backend returns 409 with code `NOT_REGISTERED` or `CONSENT_REQUIRED`
**And** the Mini App handles `CONSENT_REQUIRED` as in Story 2.1 (keep the draft, open the consent step, resend with the same `Idempotency-Key`), and `NOT_REGISTERED` with the registration step of Story 1.9

**Given** an account that is not `RESIDENT`, or a request with no session
**When** it calls `POST /resident/reports`
**Then** the backend returns 403, or 401

**Requirements:** FR-6, FR-7 (Area, boundary, location source), FR-8 (block submission without consent); NFR-4; AD-1 (the five conditions for rejecting a submit command, including an unregistered account), AD-7, AD-9, AD-12, AD-17, AD-19, AD-21 (only the backend turns a location into coordinates), AD-25. Client: Mini App. New table: `report` (`core/lifecycle`); add columns to `report_group` when needed; add the image-to-Report link with order to the `image` table (Story 0.10). New error codes: `OUT_OF_BOUNDARY`, `LOCATION_UNRESOLVED`, `NOT_REGISTERED`, `CONSENT_REQUIRED`. This story builds `integrations/map` and the VietMap call timeout setting (default 2 seconds per call); Story 2.6 reuses them. Calling `core/routing` inside `submitReport` is added by Epic 12. The Report appearing in the Submitter's list belongs to Epic 9 (FR-31). Needs: Story 1.9, Story 1.1, Story 2.1; the VietMap key (`CFRMS_VIETMAP_API_KEY`).
**Decided (updated 24/12/2026):** (1) The submit command also accepts a location typed by the Resident (Story 2.3), with the location source `TEXT`; the backend turns it into coordinates as soon as it receives the submit command. (2) If it cannot, or the coordinates are outside the ward, the backend returns 400 and the Mini App asks the Resident to type again or drop a pin. The AC above are updated. (3) The description is at most 300 words (Story 2.2).
**Added when copying into the documents (29/12/2026), not a team decision yet, for the team to confirm:** Geocode v4 then Place v4 are called before the transaction opens; the order of checks before calling VietMap; the key, the typed text and the URL are not logged; a VietMap failure, exhausted quota or timeout returns `LOCATION_UNRESOLVED`; the 200-character cap for the typed location.
**Still to decide:** (1) Whether the text the Resident typed is stored on `report`. The story assumes: it is stored, so that officers can see it; it does not go into the `CASE` event payload, and it is hidden and deleted like the address (AD-15). (2) How the words of the description are counted. The story assumes: split on whitespace, with a character cap to block a long string without whitespace. (3) A vague typed location (shop name, alley, no house number) may not be converted, or may be converted to the wrong place inside the ward; the VietMap documentation shows no confidence score for a result. The story assumes: take the first result; officers see the source `TEXT` and the typed text to compare. (4) The daily VietMap quota is shared by the whole system, so one account that submits repeatedly can use it up. The story assumes: no limit yet on the number of location conversions per account.

### Story 2.5: Resend a Report without creating a duplicate, and check uploaded images

As a Resident,
I want to resend a Report when the network is unstable without a duplicate being created,
So that one submission produces one Report.

**Acceptance Criteria:**

**Given** a submit command that has succeeded with key K
**When** the Mini App resends with the same account, the same key K and the same content
**Then** the backend returns the Report already created and does not create a new Report or Group
**And** the same key K with different content returns 409 with code `IDEMPOTENCY_KEY_REUSED`
**And** a rejected command leaves no key, so resending with the same key after fixing the error still runs

**Given** a submit command with a typed location that has succeeded with key K, and VietMap is failing
**When** the Mini App resends with the same key K and the same content
**Then** the backend returns the Report already created and does not call VietMap
**And** the request hash is computed from the typed text, not from the resulting coordinates

**Given** a submit command with an `uploadId` uploaded by someone else, or already attached to another object, or already cleaned up
**When** the backend checks the images
**Then** the first two cases return 400 with field-level errors; the cleaned-up case returns code `UPLOAD_EXPIRED`
**And** no Report or Group is created
**And** an image attached to a Report is not deleted by the cleanup job of Story 0.11

**Given** two submit commands with the same key K arrive at the same time
**When** both run
**Then** only one Report is created and both receive the same result, even when the VietMap call of one of them fails (the backend reads the key again before returning the error, AD-19 rule 7)

**Requirements:** FR-6; NFR-10; AD-14, AD-19, AD-21 (rule 5). Client: Mini App. Needs: Story 2.4.

### Story 2.6: Address from coordinates, confirmation screen and receipt time

As a Resident,
I want to see a confirmation screen with the address and the submission time right after I tap submit,
So that I know the Report has reached the ward without having to wait.

**Acceptance Criteria:**

**Given** valid coordinates from `GPS`, `EXIF` or `PIN`
**When** the backend processes the submit command
**Then** `integrations/map` calls VietMap Reverse v4 (`display_type=1`, two-level address) before opening the transaction, and the `display` field of the first result is stored on the Report
**And** if VietMap fails, returns an empty array, is out of quota (423) or exceeds the call timeout (set in the settings, default 2 seconds), the address is left empty and the submit command still succeeds
**And** logs and error messages contain no VietMap key, coordinates or called URL

**Given** a typed location (`TEXT`) that Story 2.4 has turned into coordinates
**When** the backend processes the submit command
**Then** the address comes from the `display` field of Place v4, and the backend does not call Reverse; one submit command calls VietMap at most twice

**Given** the backend returns 201 for the submit command
**When** the Mini App receives the result
**Then** the Mini App shows a confirmation screen that the Report was received, with status Submitted, submission time and the address if present

**Given** the `demo` environment and the AI Module is off
**When** the time is measured from when the Mini App sends the command (images already uploaded) to when it receives 201, at least 20 times
**Then** 95% of submissions receive confirmation within 5 seconds, and the measurement result is recorded in the repo
**And** a hung VietMap does not make the time exceed this threshold, including with a typed location (two calls)

**Requirements:** FR-7 (address); NFR-1; AD-21. Client: Mini App. Adds the address column (nullable) to `report` (`core/lifecycle`); VietMap is called through `integrations/map`. Needs: Story 2.4, Story 0.16 (the `demo` environment).
**To decide:** (1) FR-7 does not say to whom or when the address is shown; the story shows the address on the confirmation screen after submission (see Story 2.3). (2) The default VietMap timeout of 2 seconds and the minimum of 20 measurements are set by the story; the team decides. (3) Whether VietMap allows storing the address on the Report and showing it next to another map (M4); if not, no address is stored and only the Area is shown.

### Story 2.7: Get the location from GPS and image EXIF

As a Resident,
I want the Mini App to get the location automatically from GPS, or from the photo I took when GPS is unavailable,
So that I do not have to find the place on the map myself.

**Acceptance Criteria:**

**Given** the S2 result records that `getLocation` works and the Resident grants location permission
**When** the Resident opens the location step
**Then** the Mini App calls `getLocation` and then sends the token to `POST /api/v1/resident/location/resolve`
**And** the backend exchanges the token through Zalo Graph `/v2.0/me/info` and returns `lat`, `lng`
**And** the pin is placed at those coordinates for the Resident to confirm, and the location source is `GPS`

**Given** the Resident denies location permission, GPS is unavailable, or the token exchange fails
**When** among the added images there is one carrying EXIF coordinates
**Then** the Mini App uses the coordinates of the first image that has coordinates, in the order the images were added, and shows them as a pin for the Resident to confirm or drag again
**And** the location source is `EXIF`

**Given** there is no GPS and no image has EXIF coordinates
**When** the Resident opens the location step
**Then** the Mini App asks for a pin on the map or a typed location, as in Story 2.3

**Given** an image has just been chosen
**When** the Mini App processes the image
**Then** the EXIF coordinates are read on the device with `exifr` before compression, in `apps/mini-app/src/zalo`
**And** the backend does not read EXIF; the image stored in the backend has no metadata

**Given** the pin is at a location taken from GPS or EXIF
**When** the Resident drags the pin elsewhere
**Then** the location source sent is `PIN`

**Given** a location taken from GPS or EXIF is outside the ward boundary
**When** the Resident taps continue
**Then** the Mini App blocks and explains as in Story 2.3; a location from every source is checked against the boundary in the same way

**Given** the map fails to load (Story 2.3) and there are already coordinates from GPS or EXIF inside the ward boundary
**When** the Resident taps continue
**Then** the Mini App allows moving to the submit step with those coordinates, and the location source is `GPS` or `EXIF`
**And** the location step states that the map cannot be displayed and that the location comes from GPS or from the image

**Given** Story 0.2 concludes that `getLocation` does not work on the Development build (S2), or an image from `chooseImage` no longer has EXIF (S10)
**When** the Resident opens the location step
**Then** the branch that does not work is turned off: without GPS it goes straight to EXIF, then the pin or a typed location; without EXIF, GPS, the pin or a typed location remain

**Given** `POST /resident/location/resolve`
**When** the token is wrong or expired, or the caller is not `RESIDENT`
**Then** the backend returns an error with a code for the token, or 403 for the wrong role
**And** the backend does not store the coordinates at this step and does not write the coordinates to the log

**Requirements:** FR-7 (order GPS, EXIF, pin; location source); AD-6, AD-14, AD-22, AD-24; S2, S10. Client: Mini App. Needs: Story 2.3; result of Story 0.2 (S2, S10).
**Decided (updated 24/12/2026):** follow the order GPS → EXIF → pin of FR-7, as in the AC above. The option to prefer the image location (the photo was taken at A, the Resident is at B, and the map moves to A) is dropped. With no GPS and no image with EXIF coordinates, the Resident drops a pin on the map or types a location (Story 2.3).
**Still to decide:** (1) The PRD does not say what the location source is when the Resident drags the pin away from the GPS or EXIF location; the story records the source as `PIN`. (2) When the map fails to load but GPS or EXIF coordinates already exist, the PRD does not say whether to allow or block submission (see "Decided" of Story 2.3). The story reads it as: allow submission, per the FR-7 sentence "if the Map Service fails, the Report can still be submitted with the coordinates"; in that case the Resident cannot confirm the pin on the map.

### Story 2.8: Keep a draft and resend when the network is lost

As a Resident,
I want a Report that could not be sent because the network was lost to be kept on my phone to resend,
So that I do not have to enter it again from the start.

**Acceptance Criteria:**

**Given** the Resident taps submit in Story 2.4 and the command carries an `Idempotency-Key` (Story 2.5)
**When** the command fails because the network is lost or no response is received
**Then** the Report is kept as a draft on the phone through the Mini App client shell's resend queue, with the exact `Idempotency-Key` that was used
**And** the Mini App reports that it could not be sent and has a retry button

**Given** a draft waiting to be resent
**When** the Resident taps retry once the network is available
**Then** the Mini App first uploads the images that have not finished uploading, and then sends the command with the same `Idempotency-Key`
**And** if the earlier send actually reached the backend, the backend returns the Report already created; there is no duplicate Report
**And** on successful submission the draft is deleted and the Mini App shows the confirmation screen of Story 2.6

**Given** a draft and the Mini App is fully closed
**When** the Mini App is reopened
**Then** the draft keeps exactly the parts that Story 0.3 (S8) concludes survive a restart
**And** if the images not yet uploaded are gone, the Mini App asks the Resident to choose the images again, keeping the Category, description and location

**Given** a draft has an `uploadId` that the cleanup job has deleted
**When** it is resent and the backend returns code `UPLOAD_EXPIRED`
**Then** the Mini App keeps the draft, asks to choose the images again, and then can resend

**Given** a draft
**When** it is resent and the backend rejects it for a business reason (location outside the boundary, a typed location that cannot be turned into coordinates, Category now hidden)
**Then** the Mini App does not resend automatically, keeps the draft, and shows the server `message` for the Resident to correct
**And** after correction, the Resident can resend from that same draft

**Given** a draft
**When** it is resent and the backend returns `CONSENT_REQUIRED` or `NOT_REGISTERED`
**Then** the Mini App keeps the draft and opens the consent step (Story 2.1) or the registration step (Story 1.9)
**And** after that step, the Mini App resends from that same draft with the same `Idempotency-Key`

**Given** the session token expires during a resend
**When** the backend returns 401
**Then** the shell logs in again silently and then resends the command, and the draft is not lost

**Given** the Resident taps submit but declines at the consent step (Story 2.1)
**When** the Mini App returns to the previous screen
**Then** the Report is kept as a draft on the phone, for at most 24 hours, and the Mini App does not send it by itself
**And** the Resident can open the draft, consent, then submit from that same draft

**Given** a draft kept for more than 24 hours
**When** the Resident opens the Mini App
**Then** the draft is deleted from the phone

**Given** a draft
**When** the Resident chooses to delete the draft
**Then** the draft is deleted from the phone
**And** the backend has no endpoint for drafts; the draft exists only on the device

**Requirements:** FR-6 (keep a draft when submission fails because the network is lost); NFR-10; AD-14, AD-19; S8. Client: Mini App; uses the resend queue skeleton of Story 0.13. Needs: Story 2.4, Story 2.5, Story 2.6; result of Story 0.3 (S8).
**Decided (updated 24/12/2026):** a draft is kept for at most 24 hours and holds all the data of the Report (Category, description, images, location).
**Still to decide:** the default retention period for unattached images. AD-14 requires it to be no shorter than the time the client keeps a draft, so 24 hours or more. `settings-default.json` currently sets 72 hours (`unattached_upload_ttl_hours`), which satisfies this; the team confirms the value.

## Epic 3: Automatic analysis

The AI Module analyses each new Report after submission: it flags images that may be invalid, proposes grouping Reports of the same site, suggests a priority and hazard labels for the Pilot Domain, and assigns Image Labels. When the AI fails, the Report still enters the Queue with the label "chưa phân tích" (not analysed).

This epic covers FR-9, FR-10, FR-11, FR-12, FR-50, FR-60 and NFR-2, NFR-8, NFR-9. It replaces the fake response of Story 0.15 with the real model, and carries the research evaluation in PRD §6 (RQ-1 to RQ-4; SM-R1, SM-R2, SM-R3, SM-R5). The epic adds no HTTP route to the backend: all work runs in the send-to-AI job. The screens that use the results belong to other epics: the Queue, the decision on Merge Proposals and Flagged Images in Epic 4; the Suggested Priority next to the Final Priority selector in Epic 5; the Hazard Flag from labels and the Category correction suggestion in Epic 12. Stories 3.12, 3.13 (Cut-2) and 3.14 (Cut-8) come last so they can be dropped if time runs short; no other story depends on them.

### Story 3.1: Send a Report to the AI Module and derive the analysis status label

As an Admin,
I want every new Report to enter the Queue immediately, be sent to the AI Module in the background and be retried when the AI Module fails,
So that review does not depend on AI and I know which Reports have not been analysed.

**Acceptance Criteria:**

**Given** a Report has just been submitted, its Group is at Submitted, and the AI Module (the fake response of Story 0.15) is running
**When** the send-to-AI job in `jobs/` runs
**Then** the job creates one `ai_analysis` row for the attempt, with a start time, and then calls `POST /v1/analyze` outside a transaction
**And** when a response arrives, in one transaction: the `applyAnalysis` command runs first, then `modules/analysis` stores the raw result, the end time, the model version, the processing time reported by the AI Module, and marks the attempt as applied
**And** the Group stays at Submitted; the Epic 2 submit command does not call the AI Module and does not write any `ai_analysis` row

**Given** a Report that needs analysis
**When** the job builds the request
**Then** the request follows the contract schema of Story 0.15: the Report's facts, signed image URLs of the form `/files/:id`, the thresholds read through `core/settings`, the scope flag, the comparison set
**And** the scope flag is computed by the backend: on when the Report's Category belongs to a Pilot Domain (the code is in the deployment configuration)
**And** in this story the comparison set is empty; Story 3.3 fills it

**Given** the AI Module is off, returns an error, returns a response with the wrong schema (including an unknown field), or does not answer within the call's wait limit
**When** the job calls the AI Module
**Then** the attempt is recorded as an error, with an error code and an end time, by a separate committed use case
**And** `applyAnalysis` does not run for that attempt
**And** the Report stays at Submitted in its Group, and the job moves on to the next Report

**Given** a Report with no successful analysis
**When** another module reads the analysis status through the SQL view published by `modules/analysis`
**Then** the view returns "đang phân tích" (analysing) while the time since submission has not exceeded the limit (default 10 minutes per NFR-2, set in a setting), and "chưa phân tích" (not analysed) once it has
**And** a Report that has a successful analysis carries neither of these two labels
**And** the DB has no flag column that stores the label: the label is derived only from the `ai_analysis` rows and the setting

**Given** a Report whose latest attempt failed or timed out, and whose Group is still at Submitted
**When** the retry interval (set in a setting) has passed and the job runs
**Then** the job creates a new attempt
**And** when the AI Module works again, the "chưa phân tích" Report gets a result and loses the label

**Given** a Report with a failed attempt and its Group has left Submitted
**When** the job runs
**Then** the job does not create a new attempt for that Report
**And** a hidden Report (Rejected) gets no attempt at all

**Given** a result arrives after the Report has been rejected, or after a newer attempt for the same Report exists
**When** the apply-result use case runs
**Then** `applyAnalysis` returns "skipped" instead of reporting an error, and changes no row of `core/lifecycle`
**And** the attempt's result is still stored; only the latest unapplied attempt of each Report is passed into `applyAnalysis`

**Given** a Report that is "đang phân tích" or "chưa phân tích"
**When** the Admin or a Ward Officer runs a `core/lifecycle` command on the Group (receive, reject, set the Final Priority, assign a Task)
**Then** the command is not rejected because of the analysis status: no `core/lifecycle` command reads `ai_analysis`
**And** an integration test applies an analysis result after the Group has moved to Received, with no error and no change to the Group status

**Given** two copies of the send-to-AI job run at the same time
**When** both look for Reports needing analysis
**Then** only one copy gets the work; each run writes one `job_run` row and handles at most the number of items in the setting
**And** `GET /api/v1/health` includes the latest run of the send-to-AI job
**And** the story adds no route to the backend

**Requirements:** FR-12; NFR-2, NFR-9; AD-11, AD-12, AD-13, AD-25, AD-27. The `ai_analysis` table is created and written by `modules/analysis`. The `applyAnalysis` command of `core/lifecycle` is written by this epic; in this story the command only locks the Group, checks the Report and returns "applied" or "skipped". The Queue (Epic 4, FR-13) shows the two labels by reading this story's view. Needs: Story 0.8, 0.9, 0.10, 0.11, 0.15; Epic 2.
**To decide:** (1) The PRD and the architecture do not state default values for the retry interval and the wait limit of one AI call. The story sets provisional values in `config/seed`; the team decides after measuring in Story 3.8. (2) NFR-2 does not state where the 10 minutes start. The story reads it as counted from when the Report was submitted. (3) FR-12 only speaks of re-analysis while the Report is still at Submitted; it says nothing about a Report with no attempt yet whose Group has been received. The story follows AD-12: it still creates the first attempt, with no retry.

### Story 3.2: Settle licences, datasets and the evaluation image set

As the person working on automatic analysis,
I want the licence of each model and dataset settled, and a labelled evaluation image set,
So that training and evaluation in later stories do not breach licences and the criteria are not adjusted to fit model results.

**Acceptance Criteria:**

**Given** the file `services/ai/MODELS.md` from Story 0.15
**When** the story is done
**Then** the file has one entry for each model and library (CLIP weights `openai/clip-vit-base-patch32`, `transformers`, YOLOv8n, `ultralytics`, PyTorch) and each candidate dataset (TACO, TrashNet, UrbanDumpSight, and others if the team adds them): download source, licence, terms of use, and the decision to use or not with the reason
**And** UrbanDumpSight and TACO have a clear conclusion for R6: a download link and a usable licence, or excluded
**And** the code and weights of any model other than CLIP and YOLOv8n are recorded as "use" only when under Apache-2.0, MIT or BSD, or when there is a written decision from the team and the supervisor

**Given** the team decided M5 on 27/11/2026: the code on the `main` branch is published under AGPL-3.0
**When** the team plans to train YOLOv8n
**Then** training does not start until `MODELS.md` has an entry recording the M5 decision and its date (27/11/2026); no separate written confirmation is needed (user decision, 27/11/2026)
**And** that entry states the scope: all code on the `main` branch
**And** the repo root already has an AGPL-3.0 `LICENSE` file (Story 0.5)

**Given** a file listing allowed licences in the repo
**When** CI scans the dependencies of `apps/api`, `apps/web`, `apps/mini-app`, `apps/mobile` and `services/ai`
**Then** CI reports an error on a licence that is not on the list or is not compatible with AGPL-3.0
**And** `services/ai` uses the stricter list of AD-23 rule 3
**And** the licences of `zmp-sdk`, `zmp-ui` and JTS are re-checked against each package's own `LICENSE` file

**Given** the list of classes to recognise: ordinary waste, construction waste, bulky waste, and at least batteries, accumulators, fluorescent tubes, chemical cans or bottles, needles, syringes, medical bandages, medicine bottles
**When** checked against the datasets recorded as "use"
**Then** `MODELS.md` has a table recording which dataset each class comes from
**And** a class with no data source is recorded as "chưa có dữ liệu" (no data yet)

**Given** an evaluation image set taken by the team in public places in Hòa Xuân, several angles per site
**When** the manifest check script in `services/ai/eval` runs
**Then** each image in the manifest has: file hash, site label (images of the same site carry the same label), Domain and Category, coordinates, capture time, waste type, Priority
**And** an image with a hazardous or medical item is staged with safe sample items (battery casings, labelled empty bottles, unused syringes), with the label "nguy hại" (hazardous) or "y tế" (medical) per image
**And** the script reports an error when an image lacks a label, has a duplicate hash, or the file does not match its hash

**Given** the manifest of the evaluation image set and the list of training images
**When** the check script runs
**Then** no evaluation image is in the training data
**And** neither set contains images of real Reports, including Rejected Reports and discarded images (FR-41)
**And** the evaluation image files are not in the repo; the repo has only the manifest and a note of where they are stored

**Given** the priority criteria file written by the team (deriving Priority from the diversity of waste and the presence of special waste: hazardous, medical, construction, bulky)
**When** the git history is viewed
**Then** the criteria file and the Priority labels of the evaluation set are committed before any report of a model run on the evaluation set (SM-C4)
**And** the criteria file records the date the supervisor approved it
**And** the criteria file ranks "nguy hại" (hazardous) and "y tế" (medical) waste at High (PRD §8.2)
**And** part of the evaluation set also has labels assigned independently by a person outside the team using the same criteria, in a separate column of the manifest

**Requirements:** PRD §6 (Data, Evaluation rules), §8.1; FR-41; AD-23 (rules 2, 3); R6, R10, M5; SM-C4; the architecture Deferred item "Allowed licence list". Invalid images for Screening belong to Story 3.13; images for the "thoát nước" (drainage) label belong to Story 3.14. Needs: Story 0.15.
**To decide:** (1) The size of the evaluation set is still open in PRD §6; the story sets no number, and the report records the real number of images per Domain. (2) The handling of faces and number plates in self-taken images is still open (§8.1); the story reads it as: no evaluation image in which a face or number plate is clearly visible. (3) Whether to publish the image set (question 19); the story reads it as not published yet. (4) Evaluation images for Grouping in the three Domains with no image AI are still open; the story does not require them.

### Story 3.3: Compare the images of a new Report with open Groups

As an Admin,
I want the AI Module to compare a new Report with nearby open Report Groups by location, Category and image,
So that the system finds the Group of the same site without my having to search.

**Acceptance Criteria:**

**Given** a new Report and these Groups: an open Group (Submitted, Received or In Progress) within the coarse radius, an open Group outside the coarse radius, a Completed or Closed Group within the radius, and the Report's own Group
**When** the send-to-AI job builds the request
**Then** the comparison set contains only the open Groups within the coarse radius, not the Report's own Group; each Group comes with the Category, location, time and image fingerprints of the Reports in the Group
**And** the coarse radius and the three thresholds (distance, time interval, image similarity) are read through `core/settings` and travel in the request
**And** hidden or discarded images do not enter the comparison set (AD-15); fingerprints of a version different from the current one are not sent

**Given** a request with signed image URLs
**When** the AI Module analyses
**Then** the AI Module downloads the images through the URLs in the request, computes the fingerprint of each image with CLIP `openai/clip-vit-base-patch32` through `transformers`, and returns the fingerprints with the version
**And** `modules/analysis` stores the fingerprints and the version in `image_ai_result`
**And** if the AI Module cannot download an image it returns an error; the attempt is recorded as an error and retried per Story 3.1

**Given** the Groups in the comparison set
**When** the grouping function in `services/ai/pipelines` runs
**Then** a Group that fails the distance threshold, the Category condition or the time-interval threshold is not compared by image
**And** among the remaining Groups, the target Group is the one with the highest image similarity score that meets the image similarity threshold
**And** the response has at most one target Group with its score; if no Group qualifies there is no target Group

**Given** Reports belonging to all 5 Domains
**When** the AI Module analyses
**Then** image comparison runs for every Report, independent of the scope flag
**And** the `services/ai` source code contains no Domain code

**Given** the AI Module has just finished processing a request
**When** the AI Module's disk and memory are checked
**Then** no image or vector of that request remains
**And** restarting the AI Module and resending the same request gives the same result

**Given** the AI Module container has no route to the Internet
**When** `POST /v1/analyze` is called
**Then** the AI Module can still analyse, because weights are loaded from local files (NFR-8)
**And** all logic is in `services/ai/pipelines`; the API layer only calls into it

**Given** `MODELS.md`
**When** the story is done
**Then** the file records the structure of the image fingerprint and its version
**And** if the AI contract changes, the fixtures in `contracts/ai-fixtures` and the classes on both sides are changed in the same pull request

**Given** a Report with a stored raw result and fingerprint
**When** the `modules/analysis` delete function is called for that Report
**Then** the raw result and fingerprint are deleted; calling it repeatedly gives the same result
**And** the job that calls this function at the purge deadline belongs to Epic 11

**Requirements:** FR-10; NFR-8; AD-1, AD-11, AD-14, AD-15, AD-23. The `image_ai_result` table is created and written by `modules/analysis`, at most one row per image. The thresholds in this story are provisional values; Story 3.11 replaces them with values chosen through evaluation. Needs: Story 3.1, 3.2.
**To decide:** (1) The PRD says to filter by "Category" but does not say whether this means the same Category or the same Domain, and a Group may have several Categories. The story reads it as: the new Report shares a Category with at least one Report of the Group; the comparison method is a parameter of the grouping function so Story 3.9 can measure both. (2) The PRD does not say between the new Report and which point of the Group the time interval is counted. The story reads it as the most recently submitted Report of the Group.

### Story 3.4: Create Merge Proposals from analysis results

As an Admin,
I want the system to create a Merge Proposal linking a new Report to an open Report Group found by the AI Module,
So that I only have to confirm or dismiss instead of searching for duplicate Reports myself.

**Acceptance Criteria:**

**Given** a Report alone in its Group at Submitted, and the analysis result has a target Group at Submitted, Received or In Progress
**When** `applyAnalysis` runs
**Then** the command locks the current Group and the target Group by ascending id, then creates one `merge_proposal` row in the pending state, recording the Report, the target Group, the score and the model version
**And** the Report stays in its single-member group, at Submitted; the status of the two Groups does not change
**And** the command writes one history event with scope `CASE`, actor `AI`, listing the two Group ids and the Report id; the payload has only ids
**And** no notification row is inserted

**Given** the analysis result has a target Group that is no longer an open Report Group (Completed or Closed) when the command reloads the state inside the lock
**When** `applyAnalysis` runs
**Then** no Merge Proposal is created
**And** the command returns "skipped" for the grouping part, with no error; the rest of the result is still stored

**Given** the Report is no longer alone in its Group, or its Group has left Submitted
**When** `applyAnalysis` runs
**Then** no Merge Proposal is created

**Given** the Report already has a pending Merge Proposal, or already has a Merge Proposal decided by the Admin
**When** a new analysis result for that Report is applied
**Then** no new Merge Proposal is created, and a decided Merge Proposal is not reopened
**And** the DB has a partial unique index: each Report has at most one pending Merge Proposal

**Given** the analysis result has no target Group
**When** `applyAnalysis` runs
**Then** no Merge Proposal is created and the Report stays in its single-member group

**Given** a Merge Proposal has been created
**When** the Admin decides it in Epic 4
**Then** the AI's proposal row remains intact: the columns written by the AI (Report, target Group, score, creation time) are separate from the Admin's decision columns, enough to compute SM-2
**And** a `merge_proposal` row is never deleted

**Given** the apply-result use case runs twice for the same attempt
**When** the second run happens
**Then** the attempt is already marked as applied, so `applyAnalysis` returns "skipped" and creates no duplicate row

**Requirements:** FR-10; AD-7, AD-9, AD-12, AD-25; SM-2. This story creates the `merge_proposal` table, written by `core/lifecycle` through `applyAnalysis`. The "đề xuất gom" (Merge Proposal) label in the Queue belongs to Epic 4 (FR-13); confirming or dismissing with `decideMergeProposal` belongs to Epic 4 (FR-14), and Epic 4 adds the decision columns. Moving the Hazard Flag on merge belongs to Epic 12. Needs: Story 3.1, 3.3.
**To decide:** The PRD does not say what happens when the Admin has dismissed a Merge Proposal and the AI Module later reruns and finds a different target Group. The story reads it as: no new Merge Proposal for a Report that already has a decided proposal; the Admin merges by hand if needed (FR-14).

### Story 3.5: Train the waste type recognition model

As the person working on automatic analysis,
I want a YOLOv8n model fine-tuned on public datasets to recognise waste types,
So that the Suggested Priority and the hazardous and medical labels have real input.

**Acceptance Criteria:**

**Given** M5 is settled and recorded in `MODELS.md` (Story 3.2)
**When** the training script in `services/ai/pipelines` runs
**Then** the script fine-tunes YOLOv8n on the datasets recorded as "use" in `MODELS.md`, and only those datasets
**And** the training configuration (datasets and versions, class list, seed, hyperparameters) is in the repo; it can be rerun with one command

**Given** the model's class list
**When** checked against the class table in `MODELS.md`
**Then** the model has classes for ordinary waste, construction waste, bulky waste, and the hazardous and medical classes that have data
**And** each class is assigned to exactly one group: ordinary, construction, bulky, hazardous, medical; the assignment table is in `pipelines`

**Given** a test set split from the public datasets
**When** training finishes
**Then** the script writes precision, recall and mAP per class to a report file in `services/ai/eval`
**And** the report records the real figures, even when low; the story sets no minimum

**Given** the weights file after training
**When** the AI Module starts
**Then** the AI Module loads the weights from a local file, and `GET /health` returns the model version
**And** `MODELS.md` records the hash of the weights file, the datasets used and the training date
**And** `ultralytics` is imported only in `services/ai/pipelines`

**Given** an image containing waste
**When** the detection function in `pipelines` is called with a confidence threshold
**Then** the function returns a list of waste types (strings), each with its confidence and its group
**And** the threshold is a parameter of the function, not hard-coded

**Requirements:** FR-11, FR-50; RQ-1; AD-11, AD-23; NFR-8; R10. Evaluation on Hòa Xuân images belongs to Story 3.10. Needs: Story 3.2.

### Story 3.6: Suggest a priority for Reports in a Pilot Domain

As a Ward Officer,
I want each Report in a Pilot Domain to have a Suggested Priority with the list of detected waste types,
So that I can see the reason for the suggestion when setting the Final Priority.

**Acceptance Criteria:**

**Given** a request with the scope flag on (the Report belongs to a Pilot Domain)
**When** the AI Module analyses
**Then** the response has a Suggested Priority of Low, Medium or High, with the list of waste types detected in the images
**And** the Suggested Priority is computed by a pure function in `pipelines`, following the priority criteria file of Story 3.2 (diversity of waste and presence of special waste: hazardous, medical, construction, bulky)
**And** the function has a test table covering every row of the criteria file

**Given** a request with the scope flag off (the Report belongs to another Domain)
**When** the AI Module analyses
**Then** the AI Module does not run waste type detection; the response has no Suggested Priority and no waste types
**And** if the response still carries a Suggested Priority, the backend does not store it: a Report outside the Pilot Domain has no Suggested Priority

**Given** a successful analysis result is applied
**When** `modules/analysis` stores the result
**Then** the Suggested Priority and the list of waste types are written to the `ai_analysis` row of the attempt
**And** the current Suggested Priority of the Report is that of the latest successful applied analysis, read through the SQL view published by `modules/analysis`
**And** waste types are strings; a value the backend does not know is stored as is and skipped when displayed

**Given** a Group with several Reports with different Suggested Priorities
**When** the Group's Suggested Priority is read through the view
**Then** the result is the highest level among the Group's Reports, and it is not stored separately
**And** a Group with no Report that has a Suggested Priority has no Suggested Priority

**Given** a Group that already has a Final Priority
**When** a new analysis result for a Report in the Group is applied
**Then** only the Suggested Priority is updated; the Final Priority, who set it and when are unchanged
**And** `applyAnalysis` and `modules/analysis` write no column of the Final Priority

**Given** the AI Module fails
**When** the Report enters the Queue
**Then** the Report has no Suggested Priority and carries the label of Story 3.1

**Requirements:** FR-11; AD-1, AD-11, AD-12; PRD §8.2. The story adds the Suggested Priority and waste type columns to `ai_analysis` (`modules/analysis`). Showing the Suggested Priority in the Queue belongs to Epic 4 (FR-13); showing it next to the Final Priority selector belongs to Epic 5 (FR-19). Needs: Story 3.1, 3.2, 3.5.
**To decide:** (1) The PRD does not state the Suggested Priority when no waste type is detected in the images of a Report in a Pilot Domain. The story reads it as: no Suggested Priority, and an empty waste type list. (2) The PRD does not state what happens when the Admin corrects the Category so that the Report moves into or out of a Pilot Domain after analysis. The story reads it as: no re-analysis; the view returns the Suggested Priority only when the current Category belongs to a Pilot Domain.

### Story 3.7: Assign the "nguy hại" and "y tế" labels to images

As an Admin,
I want the AI Module to assign the label "nguy hại" (hazardous) or "y tế" (medical) to images of Reports in a Pilot Domain when it recognises the matching waste type,
So that the sign of hazardous waste is kept for the step that creates the Hazard Flag.

**Acceptance Criteria:**

**Given** a request with the scope flag on and an image containing a battery, accumulator, fluorescent tube, or chemical can or bottle
**When** the AI Module analyses
**Then** that image has the label "nguy hại" with a confidence
**And** an image containing a needle, syringe, medical bandage or medicine bottle has the label "y tế" with a confidence
**And** the table assigning model classes to the two labels is in `pipelines`, with tests

**Given** the thresholds of these two labels
**When** the job builds the request
**Then** the thresholds are separate keys in `core/settings`, apart from the general waste detection threshold, so they can be tuned to favour recall

**Given** a Report with at least one image carrying the label "nguy hại" or "y tế"
**When** the Suggested Priority function of Story 3.6 runs
**Then** the Report's Suggested Priority is High, returned by the Story 3.6 function per the criteria file; this story only checks for regression and does not redefine the rule

**Given** a request with the scope flag off
**When** the AI Module analyses
**Then** no image has the label "nguy hại" or "y tế"
**And** if the response still carries these two labels, the backend does not store them

**Given** an analysis result with labelled images
**When** the result is applied
**Then** `modules/analysis` stores the label and confidence per image in `image_ai_result`; the label is a string, and a value the backend does not know is stored as is and skipped
**And** the input of `applyAnalysis` carries the list of labelled images with confidence, and the command has a named step for the hazardous and medical labels
**And** in this story that step does nothing: it creates no Hazard Flag, moves no Task to On Hold, and turns on no Red Alert

**Given** a Report with labelled images
**When** the result is applied
**Then** the Report stays at Submitted in its Group; the AI Module does not reject the Report and does not block the Resident from submitting
**And** the AI's labels are kept unchanged after every Flag decision in Epic 12, enough to compute SM-R5 and SM-C5 (FR-38)

**Given** the AI Module fails
**When** the Report enters the Queue
**Then** no image has a label, and the Report carries the label "chưa phân tích" of Story 3.1

**Requirements:** FR-50; AD-1, AD-11, AD-12; PRD §8.2; R7. The story adds the hazardous and medical label columns to `image_ai_result`. Creating a Pending Hazard Flag from the label (FR-51), moving the Flag when Groups merge, and recomputing the Routing Suggestion after the AI result (FR-58) are Epic 12 stories, written into the named step of `applyAnalysis`. Needs: Story 3.1, 3.5, 3.6.
**To decide:** FR-50 says the class list is "settled together with the dataset in §6". If the usable public datasets do not have all eight minimum item types, the PRD does not say how to handle it. The story reads it as: label only the classes that have data; missing classes are recorded in `MODELS.md` and reported to the supervisor.

### Story 3.8: Measure analysis time on CPU and write the AI Module log

As the person working on automatic analysis,
I want to know whether the AI Module on CPU meets NFR-2, and to have enough log to recompute it,
So that the team settles M10 with measurements.

**Acceptance Criteria:**

**Given** the AI Module runs on PyTorch CPU build with the models of Story 3.3, 3.5 and 3.7
**When** the AI Module processes a request
**Then** it writes one JSON log line to stdout: request id, number of images, time of each step (image download, fingerprint computation, waste type detection), total time, model version
**And** a failed request has one log line with the error type
**And** the log has no description, coordinates or signed image URL

**Given** the `ai_analysis` rows
**When** the query in the repo is run
**Then** it computes, for a period: the number of attempts, the error rate by error code, the 50th and 95th percentiles of the time from when the Report was submitted to when the result was applied, and of the processing time reported by the AI Module (NFR-9)

**Given** the measurement script in `services/ai/eval` and the images of the evaluation set
**When** the script is run on the `demo` server or a machine with the same configuration, CPU only
**Then** the script sends requests for Reports with 1 image and with 5 images (the maximum number of images per FR-6), and writes a report: machine configuration, number of requests, 50th and 95th percentiles of the processing time
**And** the report concludes whether NFR-2 is met or not: 95% of Reports have a result within 2 minutes

**Given** the `demo` environment runs the full backend and AI Module
**When** Reports are submitted through the backend and left to the send-to-AI job
**Then** the report records the 95th percentile of the time from submission to when the result is applied, including the time waiting for the scan job
**And** the report records the scan cycle and the number of items per run currently set in settings

**Given** the measurement does not meet NFR-2
**When** the team reads the report
**Then** the report names the slowest step according to the log
**And** M10 is returned to the team for review; the story does not change NFR-2 itself

**Requirements:** NFR-2, NFR-9; M10; AD-12, AD-13, AD-22, AD-26. When Story 3.12 or 3.14 adds a step to the AI Module, rerun the script and update the report. Needs: Story 3.1, 3.3, 3.5, 3.7; Story 0.16.
**To decide:** (1) NFR-2 does not say whether the 2 minutes are counted from when the Report is submitted or from when the AI Module receives the request. The story measures both and concludes by the submission time. (2) The server configuration is not settled (M3); the report records the machine configuration measured.

### Story 3.9: Evaluate Grouping against the location-only baseline

As the person working on automatic analysis,
I want measurements of Grouping on the evaluation image set, set beside a location-only baseline,
So that I can answer RQ-3 and have a basis for choosing thresholds.

**Acceptance Criteria:**

**Given** the evaluation image set with site labels, and the manifest arranging the images into simulated Reports with location, Category and time
**When** the Grouping evaluation script in `services/ai/eval` runs
**Then** the script feeds each Report, in time order, through the same grouping function of `pipelines` that the API uses
**And** the script records precision and recall by report pair, against the site labels (SM-R2)
**And** the script does not reimplement the grouping logic

**Given** the same data
**When** the location-only grouping baseline runs
**Then** the report places the baseline's measurements beside those of grouping by location, Category and image, at the same distance threshold

**Given** simulated Reports belonging to 5 Domains
**When** the script writes the report
**Then** the report has overall measurements, separate measurements for the two Image-AI Domains, and separate measurements for the other three Domains
**And** any part with no evaluation images is recorded as "chưa có dữ liệu" (no data yet), not estimated

**Given** a grid of values for the distance threshold, the time interval and the image similarity
**When** the script is run with that grid
**Then** the report has a table of precision and recall for each threshold combination
**And** the table covers both readings of the Category condition stated in Story 3.3

**Given** the evaluation report
**When** it is committed to `services/ai/eval`
**Then** the report records the model version, the fingerprint version, the manifest hash and the command to rerun
**And** the report records the real figures, even when not better than the baseline; the story sets no target level

**Requirements:** FR-10; RQ-3, SM-R2; PRD §6, §12; AD-11. SM-2 measured in the pilot belongs to FR-38 (Epic 10). Needs: Story 3.2, 3.3.
**To decide:** The concrete measures of SM-R1 to SM-R3 (PRD §6) are an assumption awaiting supervisor approval. Stories 3.9, 3.10 and 3.13 measure by those measures; if the supervisor changes them, fix the scripts.

### Story 3.10: Evaluate waste type detection, Suggested Priority and hazard labels

As the person working on automatic analysis,
I want measurements of waste type detection, the Suggested Priority and the two hazardous and medical labels on the evaluation image set,
So that I can answer RQ-1 and RQ-2 and report SM-R1, SM-R5 and the counter-metric.

**Acceptance Criteria:**

**Given** the model of Story 3.5 and the evaluation image set taken in Hòa Xuân
**When** the evaluation script in `services/ai/eval` runs
**Then** the report has precision and recall per waste type and per group (ordinary, construction, bulky, hazardous, medical) (RQ-1)
**And** the recall of the hazardous and medical groups is reported separately

**Given** the Suggested Priority computed by the function of Story 3.6 for each simulated Report
**When** compared with the Priority labels assigned by the team
**Then** the report has the weighted kappa and the recall of the High level (SM-R1, RQ-2)
**And** the report has the miss rate of the High level (SM-C4)
**And** on the part with labels from the independent labeller, the report has the same measurements against those labels, and the agreement between labellers

**Given** images with the label "nguy hại" or "y tế" staged with safe sample items, and images without sample items
**When** the script is run with the labels of Story 3.7
**Then** the report has the per-image recall of each label, with precision (SM-R5)
**And** the report has a table of recall, precision and the rate of images without sample items that are still labelled, per threshold value (SM-C5 on the evaluation set)

**Given** the priority criteria file and the manifest committed in Story 3.2
**When** the script writes the report
**Then** the report records the commit ids of the criteria file and of the manifest used
**And** those two commits come before the commit of the first report

**Given** the evaluation report
**When** it is committed to `services/ai/eval`
**Then** the report states the limitation per PRD §6: the rules and the labels are both written by the team, so SM-R1 mainly measures detection accuracy after passing through the rules
**And** the report records the real figures, even when low; the story sets no target level

**Requirements:** FR-11, FR-50; RQ-1, RQ-2; SM-R1, SM-R5, SM-C4, SM-C5; PRD §6, §12. Comparing the Suggested Priority with the Final Priority and tracking SM-C5 in the pilot belong to FR-38 (Epic 10). Needs: Story 3.2, 3.5, 3.6, 3.7.
**To decide:** The PRD has no minimum threshold for putting the Suggested Priority into the system (question 17; the note in §6 proposes hiding the Suggested Priority if below the threshold). The story only reports measurements; it adds no mechanism to hide the Suggested Priority until the team and the supervisor decide.

### Story 3.11: Choose thresholds and put them in settings

As an Admin,
I want the AI thresholds to be in settings with values chosen through evaluation,
So that they can be tuned from Ward Officer feedback without redeploying.

**Acceptance Criteria:**

**Given** the reports of Story 3.9 and 3.10
**When** the team chooses thresholds
**Then** a decision file in `services/ai/eval` records, for each threshold: the chosen value, the matching measurement row in the report, and the reason
**And** the thresholds are: distance, time interval and image similarity for Grouping; the confidence for waste type detection; the separate thresholds of the labels "nguy hại" and "y tế"

**Given** the thresholds of the labels "nguy hại" and "y tế"
**When** the team chooses values
**Then** the values are chosen to favour recall
**And** the decision file records the recall, precision and the rate of mislabelled images at the chosen value (SM-R5, SM-C5)

**Given** the setting key enum in `core/settings`
**When** the backend starts on an empty DB
**Then** each threshold is a typed key, with a default value in `config/seed` equal to the value in the decision file
**And** on an environment that already has a provisional value, the new value is written by the edit-setting use case of Epic 1, with a `CONFIG` event

**Given** a threshold has just been edited in settings
**When** the send-to-AI job builds the next request
**Then** the request carries the new value, with no redeploy
**And** the stored results of Reports analysed earlier are unchanged

**Given** the source code of `services/ai` and `apps/api`
**When** searching for threshold values
**Then** no threshold is hard-coded: `pipelines` receives thresholds through parameters, the API receives them from the request, the backend reads them through `core/settings`
**And** rerunning the evaluation script with the chosen thresholds gives exactly the measurements recorded in the decision file

**Requirements:** FR-10, FR-11, FR-50; PRD §6 (third output product); AD-11, AD-16. The thresholds of Screening belong to Story 3.13; the thresholds of Image Labels belong to Story 3.14. The screen and use case for editing settings belong to Epic 1, not this story. Needs: Story 3.9, 3.10; Story 0.9; the edit-setting Story of Epic 1.
**To decide:** FR-10 says image similarity in the three Domains with no image AI is measured separately, but does not say whether those three Domains use separate thresholds. The story reads it as one common set of thresholds for all Domains; if the Story 3.9 report shows a split is needed, the team decides again.

### Story 3.12: Screen out invalid images

As an Admin,
I want the AI Module to flag each image that may be invalid, with one reason,
So that I know which images need a closer look during review.

**Acceptance Criteria:**

**Given** a request for a Report in any Domain
**When** the AI Module analyses
**Then** Screening runs on each image, independent of the scope flag
**And** each Flagged Image has exactly one reason among three: not a real scene, unreadable, duplicate
**And** an image matching several reasons gets one reason by a fixed order declared in `pipelines`, with tests

**Given** the send-to-AI job builds the request
**When** it selects the data to check "duplicate"
**Then** the request carries the compact hash of every unhidden image in WRMS, except the images of the Report being analysed
**And** hidden or discarded images are not in this set (AD-15)

**Given** an image matches an image in the compact hash set, or matches another image in the same request
**When** the AI Module analyses
**Then** that image is flagged with the reason duplicate
**And** only the image of the Report being analysed receives the flag; the earlier existing image is not flagged back
**And** re-analysing the same Report does not make its images flagged as duplicates of themselves

**Given** an analysis result with Flagged Images
**When** the result is applied
**Then** `modules/analysis` stores the flag, the reason and the compact hash of each image in `image_ai_result`
**And** the Report stays at Submitted in its Group; no Report is rejected
**And** the image is not hidden, not discarded, and stays visible until the Admin decides in Epic 4

**Given** the thresholds of Screening
**When** the job builds the request
**Then** the thresholds are read through `core/settings` and travel in the request; the value in this story is provisional, and Story 3.13 replaces it

**Given** the compact hash is added to the image fingerprint
**When** the story is done
**Then** the compact hash is a separate part with its own version; adding it does not invalidate the part of the fingerprint used for Grouping
**And** `MODELS.md` records how Screening uses CLIP `openai/clip-vit-base-patch32` (fine-tuned or not, on what data) and the structure of the compact hash
**And** the delete function of Story 3.3 also deletes the compact hash

**Given** the AI Module fails
**When** the Report enters the Queue
**Then** no image is flagged, and the Report carries the label of Story 3.1

**Requirements:** FR-9; AD-1, AD-11, AD-15, AD-23; PRD §8.2. Cut tier: Cut-2 (dropping this story also drops Story 3.13, FR-15 and the Flagged Image part of FR-13 in Epic 4). The story adds the screening flag, reason and compact hash columns to `image_ai_result`. The count of Flagged Images in the Queue and the decision to keep or discard (`decideFlaggedImage`) belong to Epic 4. After this story, rerun the measurement script of Story 3.8. Needs: Story 3.1, 3.3.
**To decide:** (1) FR-9 defines "duplicate" as matching an image "already in WRMS"; AD-11 and AD-15 compare only with unhidden images, so images of Rejected Reports and discarded images are not compared. The story is written per the architecture, as instructed; the team needs to confirm. (2) A source of invalid images for training does not exist yet (question 9) and FR-41 forbids using discarded images. The story reads it as: if there is no source, use CLIP without fine-tuning and state this clearly in `MODELS.md`. (3) Images stored before this story have no compact hash, so they are not compared for "duplicate" until recomputed; the recomputation belongs to the Deferred part of the architecture.

### Story 3.13: Evaluate Screening and choose the flag threshold

As the person working on automatic analysis,
I want measurements of Screening on invalid images built by the team,
So that I can answer RQ-4 and choose the flag threshold from measurements.

**Acceptance Criteria:**

**Given** the evaluation image set of Story 3.2
**When** the team adds self-built invalid images (screenshots, blurred images, repeated images)
**Then** the manifest records for each image whether it is valid or invalid, and the correct reason if invalid
**And** no image comes from a Rejected Report or is a discarded image (FR-41)
**And** the manifest check script of Story 3.2 still passes

**Given** the image set with validity labels
**When** the Screening evaluation script in `services/ai/eval` runs
**Then** the script calls the same screening function of `pipelines` that the API uses
**And** the report has the precision and recall of the flag (SM-R3), and separate measurements per reason

**Given** a grid of threshold values
**When** the script is run with that grid
**Then** the report has a table of precision and recall for each value
**And** the decision file of Story 3.11 gains the Screening threshold: the chosen value, the matching measurement row, the reason
**And** that value is the default of the matching key in `config/seed`

**Given** the evaluation report
**When** it is committed to `services/ai/eval`
**Then** the report records the model version, the manifest hash and the command to rerun
**And** the report records the real figures, even when low; the story sets no target level

**Requirements:** FR-9; RQ-4, SM-R3; PRD §6, §12; AD-16. Cut tier: Cut-2 (dropped together with Story 3.12). Needs: Story 3.2, 3.11, 3.12.

### Story 3.14: Assign the Image Labels "rác" and "thoát nước"

As an Admin,
I want each image to have the Image Label "rác" (waste) or "thoát nước" (drainage) with a confidence when the AI Module recognises the scene,
So that the system has a basis to suggest correcting the Category when a Resident chooses the wrong one.

**Acceptance Criteria:**

**Given** a request for a Report in any Domain
**When** the AI Module analyses
**Then** each image is classified into one of three classes: waste, drainage, other, using CLIP `openai/clip-vit-base-patch32`
**And** an image of the waste or drainage class has the matching Image Label with a confidence; an image of the other class has no Image Label
**And** Image Labels run for every Report, independent of the scope flag; the `services/ai` source code contains no Domain code

**Given** an analysis result with Image Labels
**When** the result is applied
**Then** `modules/analysis` stores the Image Label and confidence per image in `image_ai_result`, separate from the "nguy hại" and "y tế" labels and separate from the Report's Category
**And** the Category, Suggested Priority, Routing Suggestion and Handling Unit do not change because of an Image Label: an Image Label is not an input of `core/routing` or of the Suggested Priority function

**Given** the threshold for showing a Category correction suggestion
**When** the story is done
**Then** the threshold is a key in `core/settings`; the mapping from the two Image Labels to Domain codes is in the backend deployment configuration
**And** the story stores no Category correction suggestion: Epic 12 derives the suggestion at read time, from the stored Image Labels and the threshold

**Given** the evaluation image set with the correct Domain label of each image, including images of polluted canals and of burning waste if available
**When** the Image Label evaluation script in `services/ai/eval` runs
**Then** the report has the precision and recall of each Image Label
**And** the report has the rate of images whose Image Label points to a Domain different from the image's correct Domain, that is the rate of wrong Category correction suggestions, per threshold value
**And** the default value of the threshold in `config/seed` is taken from this report and recorded in the decision file of Story 3.11

**Given** the label "thoát nước" has no dataset yet
**When** the team looks for data
**Then** `MODELS.md` records the source and licence of the data used for the three classes
**And** if no usable data is found, the story stops and FR-60 is cut per step 8 of PRD §10.3

**Given** the AI Module fails
**When** the Report enters the Queue
**Then** the images have no Image Label; the other parts of the system do not depend on Image Labels

**Requirements:** FR-60; AD-11, AD-16, AD-23; PRD §6. Cut tier: Cut-8. The story adds the Image Label and confidence columns to `image_ai_result`. The Category correction suggestion from Image Labels and the correction itself belong to Epic 12 (FR-58) and Epic 4. After this story, rerun the measurement script of Story 3.8. Needs: Story 3.1, 3.2, 3.3, 3.11.
**To decide:** (1) The data and the measure for the label "thoát nước", and the acceptable rate of wrong Category correction suggestions, are still open (question 30). The story only reports measurements and sets no level. (2) FR-60 says the rate of wrong suggestions must be measured "before enabling" but the PRD does not state the enabling mechanism. The story reads it as: the team and the supervisor read the report first and only then let Epic 12 show the suggestion; no separate switch is added. (3) Whether Image Labels are at Domain level or detailed to Category is an assumption pending settlement together with the dataset; the story works at Domain level.

## Epic 4: Review and intake

The Admin reviews the Queue on the web: views the grouped Report Groups, confirms or dismisses Merge Proposals, splits and merges groups, decides on Flagged Images, corrects the Category, rejects with a reason, then receives the Group and transfers it to a Ward Officer.

### Story 4.1: View the Queue by Report Group

As an Admin,
I want to view a Queue of Report Groups awaiting review,
So that I know which Group to look at first.

**Acceptance Criteria:**

**Given** Groups at Submitted sent by Residents, with no Epic 3 result yet
**When** the Admin opens the Queue screen on the web and the web calls `GET /api/v1/admin/queue`
**Then** the response is a `PageResult` containing every Group at Submitted, returned by the `modules/intake` query through a separate `/admin` DTO
**And** each row has the Representative Report (first image, Category, address, submission time), the number of Reports in the Group, and the number of Flagged Images (0)
**And** the row shows no Suggested Priority or analysis label yet (Story 4.8 adds them); a Group at Submitted has no Final Priority, so the row has none (the Final Priority appears only on rows of transferred Groups, from Story 4.10)
**And** the Representative Report defaults to the earliest submitted Report of the Group (Story 4.10 changes this rule when there are Flagged Images)

**Given** the Queue has many Groups
**When** the Admin views the default order
**Then** the Group with the oldest submitted Report comes first
**And** Story 4.8 adds the Suggested Priority to the sort order; the Final Priority is not used to sort the Queue in this story

**Given** the Queue has Groups in many Domains and Categories
**When** the Admin filters by one Domain or one Category
**Then** only Groups that have a Report in that Domain or Category remain
**And** the list accepts `page` (from 1) and `pageSize`, and returns `items` and `total`

**Given** Groups at Received, In Progress, Completed, Closed, `REJECTED` or `MERGED`
**When** the Admin opens the Queue
**Then** none of those Groups appears (Stories 4.10 and 4.11 add Groups at Received or In Progress that still have Admin-only work)
**And** no image, description or address of a hidden Report is in the response

**Given** an account with role `WARD_OFFICER`, `WARD_LEADER`, `TASK_ASSIGNEE` or `RESIDENT`
**When** it calls `GET /api/v1/admin/queue`
**Then** the backend returns 403

**Given** the Admin is on any page of the web
**When** they look at the menu
**Then** the Queue item shows the number of Groups at Submitted, taken from `total` of the Queue query (from Story 4.10 still every Group at Submitted: the Chờ tiếp nhận (Awaiting intake) section plus pinned Groups at Submitted; decision 55)

**Given** an `ADMIN` account signs in to the web while the Overview screen (Story 10.4) does not exist yet
**When** the web opens the role's landing page (Story 1.3)
**Then** the Admin's landing page is the Queue, replacing the placeholder home page

**Requirements:** FR-13 (list, sort order by submission time, filter by Domain and Category); NFR-4; AD-2, AD-4, AD-12; `chot-2026-10-29.md` decisions 51 to 55. Needs: Epic 2. The Suggested Priority, the sort order by Priority, filtering by Priority and the labels "đang phân tích" (analysing) and "chưa phân tích" (not analysed) (provided by Story 3.1) are in Story 4.8; the Final Priority on rows of transferred Groups is in Story 4.10; the "đề xuất gom" (Merge Proposal) label is in Story 4.9; the number of Flagged Images is in Story 4.10. Not done here: status sections and rows of transferred Groups (Stories 4.10, 4.11); filtering by suggested Lead Unit, pinning Groups with a Hazard Flag, the list of Hazard Groups (Epic 12); `GET /officer/queue` for the Ward Leader (Epic 9, reuses this query); switching the Admin's landing page to the Overview (Story 10.4).
**Decided 23/12/2026** (`chot-2026-10-29.md` decisions 51, 52): a Group at Submitted never has a Final Priority, so the real order of these Groups is Suggested Priority (Story 4.8) then submission time. The Final Priority is shown, read-only, only on rows of transferred Groups that still have Admin-only work (Stories 4.10, 4.11). The target Group, already Received or In Progress, of a Merge Proposal has no row of its own; the Report with the Merge Proposal stays in a one-member Group at Submitted, and the Admin opens the target Group from that row (Story 4.9).

### Story 4.2: View Group detail, each Report, and log views

As an Admin,
I want to open a Group to see each Report and the nearby Groups,
So that I have enough information before receiving, rejecting, merging or splitting.

**Acceptance Criteria:**

**Given** any Group of the ward, in any status
**When** the Admin opens the Group from the Queue and the web calls `GET /api/v1/admin/groups/:id`
**Then** the response has the Group's status and every Report in the Group, with the Representative Report first
**And** each Report has Category, description, images, location with its location source, address, Area and submission time
**And** image URLs are signed `/files/:id` paths, provided by the `/admin` output schema

**Given** the nearby radius setting (default 100 m, set in a setting)
**When** the Admin opens the detail of a Group
**Then** the response lists other open Report Groups (Submitted, Received, In Progress) that have at least one Report within that radius of a Report of this Group, with the distance
**And** the distance is computed in the backend; the Admin can open each Group in the list

**Given** the Admin is reviewing a Group at Submitted
**When** the Admin opens the detail of a Report, then closes it (moves to another Report, returns to the Queue, or taps receive or reject)
**Then** the web sends `POST /api/v1/admin/reports/:id/views` twice, once for the open event and once for the close event, with the same client-generated `viewId`
**And** the `view_log` table (write owner is `modules/insights`) has one row for each event, with the Report id, the Admin account and a server-written time
**And** `view_log` rows cannot be edited or deleted

**Given** an open or close event has been recorded
**When** the web resends the same `viewId` with the same event
**Then** the backend returns success and creates no new row

**Given** the Admin closes the tab or leaves the page while a Report detail is open
**When** the browser leaves the page
**Then** the web sends the close event with `fetch` using `keepalive`
**And** if the close event does not arrive, the view has only an open time and is not treated as an error

**Given** the Admin calls `GET /api/v1/admin/groups/:id`
**When** the request runs
**Then** no row is written to `view_log` or `history_event`, because GET runs in a read-only transaction

**Given** a Group id or Report id that does not exist
**When** the Admin calls `GET /api/v1/admin/groups/:id` or `POST /api/v1/admin/reports/:id/views`
**Then** the backend returns 404
**And** an account with role `WARD_OFFICER` or `WARD_LEADER` calling these two routes receives 403

**Requirements:** FR-13 (open every Report in the Group, open Groups within the radius), FR-16 (the Admin can still view the Group after transfer); the view logging serves SM-1 of FR-38; NFR-4; AD-2, AD-3 (rule 3), AD-9, AD-14, AD-16. Creates the `view_log` table. Needs: Story 4.1. Exporting figures from `view_log` belongs to Epic 10.

### Story 4.3: Receive and transfer a Group to a Ward Officer

As an Admin,
I want to receive a Group and transfer it to a Ward Officer in one action,
So that the Group immediately has an Owner Officer to handle it until done.

**Acceptance Criteria:**

**Given** a Group at Submitted, including when it carries the label "đang phân tích" or "chưa phân tích", and a Ward Officer who is not locked
**When** the Admin taps receive, chooses that Ward Officer, and the web calls `POST /api/v1/admin/groups/:id/receive` with `ownerOfficerId`
**Then** the `receiveGroup` command moves the Group, that is every Report in the Group, from Submitted to Received
**And** the Group stores `ownerOfficer` and the receive time (two new columns on `report_group`, write owner is `core/lifecycle`)
**And** the Group leaves the Queue

**Given** the `receiveGroup` command succeeds on a Group with n Reports
**When** the transaction ends
**Then** there is one history event with scope `CASE`, actor Admin, listing the Group id, the ids of all Reports and the Owner Officer id
**And** each Submitter in the Group has exactly one notification row "phản ánh đã Received" (the Report has been Received), including a Submitter with several Reports in the Group
**And** the Owner Officer has one notification row "có Nhóm mới" (there is a new Group)
**And** the receive part (check the Owner Officer, set Received and `ownerOfficer`, write the receive event, insert the new-Group notification) is written as the internal step `receiveStep` of `core/lifecycle`; `receiveGroup` calls this step. Stories 12.15 and 12.16 call that same step and do not call `receiveGroup` (AD-7 rule 9)
**And** this story adds the `ownerOfficer` check to `assertGroupState`, with one rejection test for a Ward Officer who does not own the Group (AD-25 rule 3)

**Given** the Admin opens the Owner Officer selection box
**When** the web calls `GET /api/v1/admin/owner-officers`
**Then** the list contains every Ward Officer who is not locked, each with the number of open Groups (Received, In Progress) they are in charge of
**And** the web does not preselect or suggest anyone

**Given** a Group at Submitted
**When** the Admin calls the receive command without `ownerOfficerId`, or `ownerOfficerId` is a locked account or not a Ward Officer
**Then** the backend returns 400 with field-level errors and the Group stays at Submitted

**Given** a Group not at Submitted, or two Admins receiving the same Group
**When** the receive command runs
**Then** the command on a Group not at Submitted, and the later of two simultaneous commands, receives 409 with code `INVALID_STATE`
**And** a Group at `MERGED` returns 409 with code `GROUP_MERGED`

**Given** an account with role `WARD_OFFICER` or `WARD_LEADER`
**When** it calls `POST /api/v1/admin/groups/:id/receive`
**Then** the backend returns 403

**Given** a Group that has been transferred to Ward Officer A
**When** the combined read query of `core/scope` for role `WARD_OFFICER` runs
**Then** the Group is only in A's scope; other Ward Officers do not see it
**And** there is a scope test on this condition

**Given** a Group that has been Received
**When** the Admin opens `GET /api/v1/admin/groups` (ward-wide Group list, filtered by status and Owner Officer) and then opens the Group detail
**Then** the Admin can still view the Group and sees the Owner Officer's name
**And** the Admin's screen has no button to set the Final Priority, assign a Task or perform Acceptance

**Requirements:** FR-16, FR-18 (record the Owner Officer and the row scope of the Ward Officer), FR-12; NFR-4; AD-2, AD-4, AD-7, AD-9, AD-10. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 4.2; Story 1.4 (create Ward Officer), Story 1.5 (lock). Showing the Routing Suggestion at receipt belongs to Epic 12. The condition on discarded images is in Story 4.10; the condition on pending Merge Proposals is in Story 4.9. The notification wording and the notification list belong to Epic 9.

### Story 4.4: Merge two Report Groups

As an Admin,
I want to merge two Groups about the same site into one,
So that one site is handled only once.

**Acceptance Criteria:**

**Given** two Groups both at Submitted
**When** the Admin opens the source Group, chooses the target Group from the list of nearby open Groups or the ward-wide Group list, confirms, and the web calls `POST /api/v1/admin/groups/:id/merge` with `targetGroupId`
**Then** the `mergeGroups` command locks the two Groups by ascending id, then moves every Report of the source Group to the target Group
**And** the source Group goes to `MERGED` and keeps `mergedIntoId` pointing to the target Group; the row is not deleted
**And** no Submitter receives a notification, because the status does not change

**Given** the source Group at Submitted and the target Group at Received or In Progress
**When** the Admin merges the source into the target
**Then** the merged Reports take the status of the target Group; the target Group's Owner Officer, Final Priority and Tasks are unchanged
**And** each Submitter of a merged Report has exactly one notification row about that new status
**And** a Submitter already in the target Group receives no notification

**Given** a successful merge
**When** the transaction ends
**Then** there is one history event with scope `CASE` recording the acting Admin, the time, the two Group ids and the ids of all merged Reports
**And** if the Admin has not chosen a Representative Report for the target Group (Story 4.7), the Representative Report is chosen again by the default rule (FR-13) over the merged set of Reports; if the Admin has chosen one, it is kept (checked in Story 4.7)

**Given** a pair of Groups that does not meet the merge condition: the source Group is not at Submitted (including when both Groups are at Received or In Progress), or the target Group is Completed, Closed or `REJECTED`
**When** the Admin calls the merge command
**Then** the backend returns 409 with code `INVALID_STATE` and no Group changes
**And** a `targetGroupId` equal to the source Group or non-existent returns 400

**Given** a Group already at `MERGED`
**When** the Admin calls any command of this Epic on that Group
**Then** the backend returns 409 with code `GROUP_MERGED`
**And** that Group is not in the Queue or in `GET /api/v1/admin/groups`

**Given** an account with role `WARD_OFFICER`, even if it is the Owner Officer of the target Group
**When** it calls `POST /api/v1/admin/groups/:id/merge`
**Then** the backend returns 403; there is no merge route under `/officer`

**Requirements:** FR-14 (manual merge); NFR-4; AD-4, AD-7, AD-9, AD-10. This story creates the Group status value `MERGED` and adds the `mergedIntoId` column on `report_group`. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 4.3. Spreading the Hazard Flag and recomputing the Routing Suggestion on merge belong to Epic 12; cancelling Merge Proposals that become invalid is in Story 4.9.

### Story 4.5: Split Reports from a Group

As an Admin,
I want to split one or more Reports from a wrongly grouped Group,
So that each site is in exactly one Group.

**Acceptance Criteria:**

**Given** a Group at Submitted with two or more Reports
**When** the Admin selects one or more Reports, and the web calls `POST /api/v1/admin/groups/:id/split` with `reportIds`
**Then** the `splitReports` command turns each selected Report into a new single-member Group at Submitted
**And** the original Group keeps its status and the remaining Reports
**And** the new Groups are in the Queue

**Given** a Group at Received or In Progress with two or more Reports
**When** the Admin splits a Report
**Then** that Report becomes a new single-member Group at Submitted, with no Owner Officer, no Final Priority, no Tasks
**And** the original Group keeps its status, Owner Officer, Final Priority and all Tasks
**And** the split Report leaves the scope of the former Owner Officer
**And** this status transition is added to the transition table file of `core/lifecycle` through a pull request for the owner to approve

**Given** a successful split
**When** the transaction ends
**Then** there is one history event with scope `CASE` recording the acting Admin, the time, the original Group id, the new Group ids and the ids of the split Reports
**And** if the Representative Report is split off, the original Group chooses again by the default rule

**Given** a Group at Completed, Closed or `REJECTED`
**When** the Admin calls the split command
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** an open Group
**When** the Admin calls the split command with empty `reportIds`, with a Report not in the Group, or with every Report of the Group
**Then** the backend returns 400 and the Group does not change

**Given** an account with role `WARD_OFFICER`, even if it is the Owner Officer of the Group
**When** it calls `POST /api/v1/admin/groups/:id/split`
**Then** the backend returns 403

**Requirements:** FR-14 (split); NFR-4; AD-4, AD-7, AD-9. Needs: Story 4.4. Recomputing the Routing Suggestion on split belongs to Epic 12.
**To decide:** FR-14 allows splitting a Report from a Received or In Progress Group back to Submitted, but the status table in §4.1 has no such transition and FR-32 does not say what the Submitter is told. The story currently reads it as: follow FR-14, the split Report goes back to Submitted and re-enters the Queue, no notification is inserted for the Submitter, only history is written. To decide: whether to notify the Submitter and with what wording.

### Story 4.6: Reject a Report with a reason

As an Admin,
I want to reject an invalid Report and record the reason,
So that the Report does not go further and the Submitter knows why.

**Acceptance Criteria:**

**Given** a single-member Group at Submitted, including when it carries the label "đang phân tích" or "chưa phân tích"
**When** the Admin enters a reason and the web calls `POST /api/v1/admin/reports/:id/reject` with `reason`
**Then** the `rejectReport` command moves that Group to `REJECTED`
**And** the Report stores the reason, the rejecting Admin and the rejection time
**And** the Report leaves the Queue

**Given** a Group at Submitted with two or more Reports
**When** the Admin rejects one Report of the Group
**Then** that Report is split into a single-member group at `REJECTED`
**And** the remaining Reports stay in the old Group, at Submitted

**Given** a successful rejection
**When** the transaction ends
**Then** the Report has `hiddenAt` equal to the rejection time and `purgeAfter` equal to the rejection time plus the number of days to keep hidden data (default 90, set in a setting)
**And** there is one history event with scope `CASE` whose payload has only ids and the status value, and no text of the reason
**And** only the Submitter of that Report has one notification row "phản ánh bị Rejected" (the Report has been Rejected); the reason is built at read time

**Given** a Report that has been rejected and is hidden
**When** the Admin calls `GET /api/v1/admin/groups/:id` for that `REJECTED` group
**Then** the response has the Category, Area, the rejection reason and the times
**And** images, description, exact coordinates, address and typed location are `null`
**And** image URLs issued before the rejection no longer load the image
**And** the Report is not in the scope of any `WARD_OFFICER`

**Given** the Admin calls the reject command
**When** `reason` is missing or contains only whitespace
**Then** the backend returns 400 with field-level errors

**Given** a Report that belongs to a Group at Received, In Progress, Completed, Closed or `REJECTED`
**When** the Admin calls the reject command
**Then** the backend returns 409 with code `INVALID_STATE`
**And** every other command of this Epic on a `REJECTED` group also returns 409 with code `INVALID_STATE`

**Given** an account with role `WARD_OFFICER` or `WARD_LEADER`
**When** it calls `POST /api/v1/admin/reports/:id/reject`
**Then** the backend returns 403

**Requirements:** FR-17, FR-12; NFR-4; AD-4, AD-7, AD-9, AD-10, AD-15. Adds the rejection reason, rejecting person and time, `hiddenAt`, `purgeAfter` columns on `report`. Needs: Story 4.4. Blocking rejection when the Group has a Pending Hazard Flag belongs to Epic 12. Revealing hidden data and purging after 90 days belong to Epic 11. The Submitter viewing the reason in the Mini App belongs to Epic 9. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9.

### Story 4.7: Correct the Category and change the Representative Report

As an Admin,
I want to correct a wrongly chosen Category and choose the clearest Report as the representative,
So that the Group is displayed and routed correctly.

**Acceptance Criteria:**

**Given** a Report in a Group at Submitted and a visible Category in any Domain
**When** the Admin chooses that Category and the web calls `POST /api/v1/admin/reports/:id/change-category` with `categoryId`
**Then** the `changeCategory` command changes the Report's Category; the Domain follows the new Category
**And** there is one history event with scope `CASE` recording the acting Admin, the time, the old Category code and the new Category code
**And** the Submitter receives no notification
**And** the Queue's Domain and Category filters use the new Category

**Given** the Admin calls the change-Category command
**When** `categoryId` does not exist or is a hidden Category
**Then** the backend returns 400 with field-level errors

**Given** a Report in a Group not at Submitted
**When** the Admin calls the change-Category command
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** a Group at Submitted with two or more Reports
**When** the Admin chooses a Report as the representative and the web calls `POST /api/v1/admin/groups/:id/set-representative` with `reportId`
**Then** the `setRepresentative` command stores the choice on the Group (a new column on `report_group`)
**And** that Report is shown first in the Queue and in the Group detail
**And** this choice is kept when the Group is the target Group of the `mergeGroups` command (Story 4.4) or `decideMergeProposal` (Story 4.9); when the Admin has made no choice, the current default rule applies (Story 4.1; Story 4.10 changes this rule when there are Flagged Images)
**And** there is one history event recording the acting Admin and the new Representative Report id

**Given** the Representative Report chosen by the Admin is split from the Group or rejected
**When** the split or reject command finishes
**Then** the Group goes back to the default rule: the earliest submitted Report

**Given** the Admin calls the change-representative command
**When** `reportId` is not in the Group, or the Group is not at Submitted
**Then** the backend returns 400 when `reportId` is not in the Group, and 409 with code `INVALID_STATE` when the Group is not at Submitted

**Given** an account with role `WARD_OFFICER` or `WARD_LEADER`
**When** it calls either of the two routes above
**Then** the backend returns 403

**Requirements:** FR-13 (the Admin corrects the Category in the Queue; the Admin changes the Representative Report); NFR-4; AD-4, AD-7, AD-9. Needs: Story 4.6. The Category correction suggestion from Image Labels and recomputing the Routing Suggestion after a Category correction belong to Epic 12.
**Settled 22/11/2026** (AD-4, table "Lệnh theo vai trò"): the Admin corrects when the Group is at Submitted; the Owner Officer corrects when the Group is at Received or In Progress, through the `/officer` route of Story 12.7, with the same `changeCategory` command.

### Story 4.8: Queue shows analysis labels and Suggested Priority

As an Admin,
I want to see which Reports are being analysed and each Group's Suggested Priority right on the Queue,
So that I review the important Groups first without waiting for the AI.

**Acceptance Criteria:**

**Given** a Report just submitted, with no analysis result and not past the analysis time limit (default 10 minutes from submission, set in a setting; the labels and how they are derived belong to Story 3.1)
**When** the Admin opens the Queue
**Then** the Report's Group carries the label "đang phân tích" (analysing)
**And** when the limit passes with still no result, the label changes to "chưa phân tích" (not analysed)
**And** once there is a result, the Group no longer carries either of the two labels

**Given** a Group with several Reports, one of which has no result yet
**When** the Admin opens the Queue
**Then** the Group carries a label if at least one Report has no result; if both labels apply, the label "chưa phân tích" is shown

**Given** a Group carrying the label "chưa phân tích"
**When** the Admin opens the Queue or the Group detail
**Then** the label comes with the reminder "Chưa có kết quả AI, hãy tự xem ảnh (kể cả dấu hiệu chất thải nguy hại)" (No AI result yet, review the images yourself, including signs of hazardous waste) (FR-12)
**And** the label "đang phân tích" does not have this reminder

**Given** the SQL view published by Story 3.1 for the two labels
**When** the Queue query runs
**Then** `modules/intake` reads that view with SQL, without importing `modules/analysis`, and does not recompute the time-limit condition itself
**And** no flag column is stored

**Given** Groups in a Pilot Domain that have a Suggested Priority, and Groups with none
**When** the Admin views the Queue in the default order
**Then** a Group with Suggested Priority High comes first, then Medium, then Low; a Group with none is ranked as Medium; at the same level the oldest submission time comes first
**And** each row shows the Group's Suggested Priority, which is the highest level among the Group's Reports
**And** a Group with no level leaves the level cell empty, not "Trung bình" (Medium) (decision 52 of 23/12/2026)

**Given** the Queue has Groups at several levels
**When** the Admin filters by one Priority
**Then** only Groups with that level remain, computed by the same rule as the sort order

**Given** a Report in a Pilot Domain that has a Suggested Priority
**When** the Admin opens the Report detail (`GET /api/v1/admin/groups/:id`)
**Then** they see the Suggested Priority with the list of detected waste types
**And** a Report in another Domain has no Suggested Priority

**Given** a Group carrying the label "đang phân tích" or "chưa phân tích"
**When** the Admin receives, rejects, merges, splits or corrects the Category
**Then** the commands run as for a Group whose analysis is finished

**Requirements:** FR-13 (labels "đang phân tích", "chưa phân tích", Suggested Priority, filter by Priority), FR-12 (the label that reminds the Admin to review the images); NFR-2; AD-11, AD-12, AD-16, AD-27. This story adds the Suggested Priority to the display and sort order of the Queue (Story 4.1 sorts only by submission time). Needs: Story 4.7; Story 3.1, 3.6.
**To decide:** The label at the level of a Group with several Reports is not in the PRD. The story reads it as: the Group carries a label if at least one Report has no result, with "chưa phân tích" taking precedence.

### Story 4.9: Confirm or dismiss a Merge Proposal

As an Admin,
I want to confirm or dismiss each AI Merge Proposal,
So that only Reports that really belong to the same site go into one Group.

**Acceptance Criteria:**

**Given** a Report in a single-member group, at Submitted, with a pending Merge Proposal created by Epic 3
**When** the Admin opens the Queue and then opens that Group
**Then** the Group's row carries the label "đề xuất gom" (Merge Proposal)
**And** the detail shows the new Report beside the target Group: image, Category, distance, the target Group's status and the score returned by the AI

**Given** a pending Merge Proposal whose target Group is still open
**When** the Admin confirms and the web calls `POST /api/v1/admin/merge-proposals/:id/decide` with a confirm decision
**Then** the `decideMergeProposal` command puts the Report into the target Group; the Report takes the status of the target Group; the old single-member group goes to `MERGED` with `mergedIntoId`
**And** the Representative Report of the target Group chosen by the Admin (Story 4.7) is kept; if none was chosen, it is chosen again by the default rule
**And** if the target Group is at Received or In Progress, the Report's Submitter has exactly one notification row about that status; if the target Group is at Submitted, there is no notification

**Given** a pending Merge Proposal
**When** the Admin dismisses
**Then** the Report stays in its single-member group, at Submitted, and loses the label "đề xuất gom"
**And** a dismissed Merge Proposal does not return to pending

**Given** the Admin has just confirmed or dismissed a Merge Proposal
**When** the transaction ends
**Then** the decision, the deciding Admin and the time are stored in separate columns on `merge_proposal`, not overwriting the AI's proposal
**And** there is one history event with scope `CASE` for the Admin's decision, separate from the event of the AI's proposal

**Given** a Merge Proposal that is already decided, or the target Group has moved to Completed or Closed
**When** the Admin calls the confirm command
**Then** the backend returns 409 with code `INVALID_STATE`
**And** for a target Group that is no longer open, the Admin can still dismiss the Merge Proposal

**Given** pending Merge Proposals
**When** a merge, split or reject command makes the source Report no longer alone in a Group at Submitted, or makes the target Group go to `MERGED`
**Then** those Merge Proposals are cancelled in the same transaction, and the label "đề xuất gom" disappears
**And** the decide command on a cancelled Merge Proposal returns 409 with code `INVALID_STATE`

**Given** a Group at Submitted that has a Report with a pending Merge Proposal
**When** the Admin calls the receive command on that Group
**Then** the backend returns 409 with code `INVALID_STATE`, with a message asking to confirm or dismiss the Merge Proposal first

**Given** an account with role `WARD_OFFICER` or `WARD_LEADER`
**When** it calls `POST /api/v1/admin/merge-proposals/:id/decide`
**Then** the backend returns 403

**Requirements:** FR-14 (confirm, dismiss Merge Proposals), FR-13 (label "đề xuất gom"); the separate storage serves SM-2 of FR-38; NFR-4; AD-4, AD-7 (rule 8), AD-9, AD-10, AD-12. Adds decision columns on `merge_proposal`. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 4.8; Epic 3. Spreading the Hazard Flag on grouping belongs to Epic 12.
**To decide:** The PRD does not say whether the Admin can receive a Group while its Report still has a pending Merge Proposal; FR-52 sets this condition only for confirming and removing the Hazard Flag. The story currently reads it as: block receiving until the Admin confirms or dismisses, so that two Groups are not created for one site.

### Story 4.10: Decide on Flagged Images

As an Admin,
I want to keep or discard each Flagged Image,
So that invalid images do not reach the handling officers.

**Acceptance Criteria:**

**Given** a Group at Submitted with an image flagged by the Epic 3 Screening
**When** the Admin opens the Queue and then opens that Group
**Then** the Group's row shows the number of Flagged Images
**And** in the detail, each Flagged Image shows exactly one reason: not a real scene, unreadable, or duplicate

**Given** a Flagged Image with no decision yet
**When** the Admin taps keep and the web calls `POST /api/v1/admin/images/:id/decide-flag` with a keep decision
**Then** the `decideFlaggedImage` command stores the decision, the deciding Admin and the time, separate from the AI's flag
**And** the image continues to display as a normal image
**And** there is one history event with scope `CASE` for the decision

**Given** a Flagged Image with no decision yet
**When** the Admin taps discard
**Then** the command calls the `core/storage` function to set `hiddenAt` and `purgeAfter` on the image, with `purgeAfter` equal to the discard time plus the number of days to keep hidden data (default 90, set in a setting)
**And** from then on no output schema of any prefix issues a URL for this image, and URLs issued earlier no longer load the image
**And** the image is not used as a before-image for Acceptance and is not shown to the Task Assignee

**Given** an image that is not flagged, an image already discarded, or an image in a Group at Completed, Closed or `REJECTED`
**When** the Admin calls the decide command
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** a Flagged Image with no decision yet, in a Group at Received or In Progress
**When** the Admin opens the Group detail from the Queue or the ward-wide list and decides
**Then** the command runs as for a Group at Submitted; the Owner Officer has no route for this (PRD §4.1, FR-15; settled 22/11/2026)

**Given** a Group at Received or In Progress that still has an undecided Flagged Image
**When** the Admin opens the Queue and the web calls `GET /api/v1/admin/queue`
**Then** that Group is in the Queue, in the section for the Group's status (decision 51 of 23/12/2026)
**And** once every Flagged Image of the Group has a decision, the Group leaves the Queue, unless its Owner Officer is locked (Story 4.11)
**And** a Group at Received or In Progress with no Admin-only work left is not in the Queue

**Given** the Queue has Groups at Submitted, Received and In Progress
**When** the Admin views the Queue
**Then** the list is split into three status sections: Chờ tiếp nhận (Awaiting intake), Đã tiếp nhận (Received), Đang xử lý (In progress); each section header shows the section's number of Groups, taken from the backend, not counted on the loaded page (decision 53 of 23/12/2026)
**And** the Đã tiếp nhận and Đang xử lý sections can be collapsed; the Chờ tiếp nhận section cannot
**And** within each section, the sort order and filters stay as in Stories 4.1 and 4.8
**And** the Queue item on the menu counts every Group at Submitted, including Groups at Submitted pinned for a Pending Flag (Story 12.13); it does not count the Đã tiếp nhận and Đang xử lý sections (decision 55 of 24/12/2026)

**Given** the row of a Group at Received or In Progress in the Queue
**When** the Admin looks at the level cell
**Then** the cell shows the Final Priority if the Group has one, otherwise the Suggested Priority, with the source of the level (Final or Suggested); the Admin only views the Final Priority and does not set it (decision 52 of 23/12/2026)
**And** the sort order uses the level shown; a Group with no level leaves the level cell empty and sorts as Medium

**Given** a single-member Group in which every image of the Report has been discarded
**When** the Admin calls the receive command
**Then** the backend returns 409 with code `INVALID_STATE`, with a message that the Report must be rejected
**And** the Admin can reject that Report per Story 4.6

**Given** a Group in which one Report has had all its images discarded and another Report still has valid images
**When** the Admin calls the receive command on the Group, or rejects separately the Report that lost all its images
**Then** both commands can run

**Given** a Group with several Reports, among them a Report carrying a Flagged Image
**When** the system chooses the default Representative Report
**Then** it is the earliest submitted Report among those with no Flagged Image; if every Report has one, it is the earliest submitted Report

**Given** an account with role `WARD_OFFICER` or `WARD_LEADER`
**When** it calls `POST /api/v1/admin/images/:id/decide-flag`
**Then** the backend returns 403

**Requirements:** FR-15, FR-13 (number of Flagged Images, the Representative Report selection rule by Flagged Images, transferred Groups with Admin-only work in the Queue, the Final Priority on those rows); NFR-4; AD-4, AD-7, AD-9, AD-14, AD-15; `chot-2026-10-29.md` decisions 51 to 53 and 55. The PRD assigns no tier to FR-15; this story is dropped along with cut step 2 (FR-9), so it stands alone. If this story is cut, the status sections move to Story 4.11. Pinning Groups with a Hazard Flag above all sections belongs to Story 12.13. Needs: Story 4.9; Epic 3. The story adds the Admin decision columns (keep or discard, deciding Admin, decision time) on the `image` table created by Story 0.10; the columns are written by `core/storage`, through a function like the one that sets `hiddenAt`. Blocking the discard of an image carrying the label "nguy hại" or "y tế" while the Flag is Pending belongs to Epic 12. Purging discarded images after 90 days and revealing hidden images belong to Epic 11.

### Story 4.11: Reassign ownership to another Ward Officer

As an Admin,
I want to transfer an open Group to another Ward Officer,
So that the Group is not left unfinished when the Owner Officer is absent or locked.

**Acceptance Criteria:**

**Given** a Group at Received or In Progress owned by Ward Officer A, and Ward Officer B who is not locked
**When** the Admin chooses B and the web calls `POST /api/v1/admin/groups/:id/transfer-owner` with `ownerOfficerId`
**Then** the `transferOwner` command sets B as the Owner Officer; the Group status, Final Priority and Tasks are unchanged
**And** there is one history event with scope `CASE` recording the acting Admin, the time, the old and the new Owner Officer
**And** A and B each have one notification row about the transfer

**Given** a Group that has just been transferred from A to B
**When** the combined read query of `core/scope` runs
**Then** the Group, the Group's Tasks and notifications about Tasks from that point belong to B's scope
**And** A calling GET by the Group id under `/officer` receives 404

**Given** the Admin calls the transfer command
**When** `ownerOfficerId` is missing, equals the current Owner Officer, is a locked account, or is not a Ward Officer
**Then** the backend returns 400 with field-level errors

**Given** a Group at Submitted, Completed, Closed or `REJECTED`
**When** the Admin calls the transfer command
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** a locked Ward Officer who still owns open Groups
**When** the Admin opens the ward-wide Group list
**Then** the web shows that officer's name with the number of open Groups they still own, and the list can be filtered by that officer to transfer each Group
**And** `GET /api/v1/admin/owner-officers` has a parameter to also return locked Ward Officers who still own open Groups, with the number of Groups

**Given** a Group at Received or In Progress whose Owner Officer is locked
**When** the Admin opens the Queue
**Then** that Group is in the Queue, in the section for the Group's status, and the row shows the name of the locked Owner Officer (decision 51 of 23/12/2026)
**And** the Admin can open the Group from that row to reassign it
**And** once the Group is transferred to a Ward Officer who is not locked, the Group leaves the Queue, unless it still has an undecided Flagged Image (Story 4.10)
**And** the row's level cell follows the rule of Story 4.10 (decision 52)

**Given** the Admin is about to lock a `WARD_OFFICER` account on the account lock screen (Epic 1, Story 1.5)
**When** the screen calls `GET /api/v1/admin/owner-officers` with the `userId` parameter of that account
**Then** the response returns exactly that officer, even when not yet locked, with the number of open Groups (Received, In Progress) the officer owns
**And** this number equals the number of Groups in the ward-wide Group list filtered by that officer, so the Admin can transfer each Group (Epic 4 only builds the counting query; showing the number on the lock confirmation box is part of the Epic 1 screen)

**Given** an account with role `WARD_OFFICER`, even if it is the Owner Officer of the Group
**When** it tries to transfer the Group
**Then** there is no route to transfer ownership under `/officer`, and calling the route under `/admin` receives 403

**Requirements:** FR-18 (the Admin reassigns ownership; the number of Groups of a locked Ward Officer), FR-13 (Groups with a locked Owner Officer in the Queue); NFR-4; AD-4, AD-7, AD-9, AD-10; `chot-2026-10-29.md` decisions 51 to 53. Cut tier: Cut-6. If Story 4.10 is cut along with step 2, this story builds the status sections, the menu badge and the level cell of Story 4.10. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 4.3; Story 1.4 (create Ward Officer), Story 1.5 (lock). The account lock screen belongs to Epic 1 and uses the counting query above.
**To decide:** Cut step 6 in §10.3 says to cut "transferring ownership (FR-18)", while FR-16 and NFR-4 rely on the Owner Officer. The story currently reads it as: only this story is cut; recording the Owner Officer at receipt and the row scope of the Ward Officer (Story 4.3) are the core and are not cut. If this story is cut, the Groups of a locked Ward Officer have no way to be transferred in the system.

## Epic 5: Handling by the Ward Officer

The Ward Officer opens the Groups transferred to them, sets the Final Priority, records the Field Verification, sends Supplement Requests to the Submitter, and tracks the progress of every Task of the Groups they own.

### Story 5.1: View the list and details of the Groups I own

As a Ward Officer,
I want to see the Report Groups the Admin has transferred to me and open each Group,
So that I know what I am responsible for and have enough information to handle it.

**Acceptance Criteria:**

**Given** Ward Officer A is the Owner Officer of several Groups
**When** A opens the My Groups screen on the web and the web calls `GET /api/v1/officer/groups`
**Then** the response is a `PageResult` containing only the Groups whose `ownerOfficer` is A, returned by the query of `modules/casework` through a dedicated DTO of `/officer`
**And** each row has the Representative Report, the number of Reports, the Category, the Area, the status, and the receive time (the Final Priority is added by Story 5.2)
**And** the list filters by status (default is the open Report Groups: Received, In Progress), Domain and Category; it is sorted by the oldest receive time first

**Given** a Group owned by A
**When** A opens the Group and the web calls `GET /api/v1/officer/groups/:id`
**Then** the response has the status, the receive time and every Report in the Group
**And** each Report has the Category, the description, the images through signed `/files/:id` URLs, the location, the address, the Area, the submit time, and the Submitter's full name and phone number

**Given** a Group owned by Ward Officer B, and a Group still at Submitted
**When** A calls `GET /api/v1/officer/groups/:id` with the id of each of those Groups
**Then** the backend returns 404 for both
**And** neither of the two Groups is in A's `GET /api/v1/officer/groups`

**Given** a Group owned by A has one image the Admin discarded, and a `REJECTED` group of a rejected Report
**When** A opens the details of the Group they own, and calls `GET /api/v1/officer/groups/:id` with the id of the `REJECTED` group
**Then** the discarded image is not in the response and has no URL
**And** the call to the `REJECTED` group returns 404

**Given** a `WARD_LEADER` account
**When** it calls the two GET routes above
**Then** it receives every Group of the ward according to the scope of `core/scope`
**And** for a hidden `REJECTED` group, the response has the Category, the Area, the reject reason and the times; the images, the description, the exact coordinates, the address and the typed location are `null`

**Given** an `ADMIN`, `TASK_ASSIGNEE` or `RESIDENT` account
**When** it calls `GET /api/v1/officer/groups`
**Then** the backend returns 403
**And** the Ward Officer web menu has no Queue item

**Requirements:** the screen foundation for FR-19 to FR-22; NFR-4, NFR-7; AD-2, AD-14, AD-15. Needs: Story 4.3. The Ward Leader screens belong to Epic 9; here the story only ensures the route returns the correct scope for `WARD_LEADER`. Showing the Routing Suggestion, the Hazard Flag and the button that closes a Group on this screen belong to Epic 12.

### Story 5.2: Set the Final Priority of a Report Group

As a Ward Officer,
I want to set or change the Final Priority of a Group I own,
So that the priority is decided by a person, not by the AI.

**Acceptance Criteria:**

**Given** a Group I own, at Received or In Progress, in any Domain, including when a Report still has the label "đang phân tích" (analyzing) or "chưa phân tích" (not analyzed)
**When** the Ward Officer chooses Low, Medium or High and the web calls `POST /api/v1/officer/groups/:id/set-final-priority` with the chosen level
**Then** the `setFinalPriority` command saves the Final Priority with the setter and the time (three new columns on `report_group`, write owner is `core/lifecycle`)
**And** the Suggested Priority does not change, because it is stored in a separate column
**And** this story adds the Final Priority to the rows of the list and to the Group details of Story 5.1 (`GET /api/v1/officer/groups` and `GET /api/v1/officer/groups/:id`), empty when not set

**Given** a Group that already has a Final Priority
**When** the Ward Officer changes it to another level
**Then** the Final Priority, the setter and the time are updated
**And** each set or change has a history event with scope `CASE` recording the actor, the time, the old level, the new level and the Suggested Priority at that time

**Given** a Group in a Pilot Domain that already has the result of Epic 3
**When** the Ward Officer opens the Final Priority selector
**Then** the Suggested Priority and the list of detected waste types are shown next to the selector
**And** for a Group in another Domain, or when there is no AI result yet, this part is empty and the selector is still usable

**Given** a Ward Officer calls the command to set the Final Priority
**When** the level is missing or is not Low, Medium or High
**Then** the backend returns 400 with a per-field error

**Given** a Group I own at Completed or Closed
**When** the Ward Officer calls the command to set the Final Priority
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** a Group owned by another Ward Officer, or a Group at Submitted
**When** the Ward Officer calls the command to set the Final Priority
**Then** the backend returns 404

**Given** an `ADMIN` or `WARD_LEADER` account
**When** it calls `POST /api/v1/officer/groups/:id/set-final-priority`
**Then** the backend returns 403

**Requirements:** FR-19, FR-12; NFR-4; AD-3, AD-4, AD-7, AD-9. Needs: Story 5.1. Blocking Task assignment when the Group has no Final Priority is checked by the `assignTask` command of Epic 6. This story creates `report_group.finalPriority` and two columns for the setting person and setting time. The display of the Suggested Priority and the waste types has data only after Epic 3 exists.

### Story 5.3: Track the Tasks of the Groups I own

As a Ward Officer,
I want to view and filter every Task of the Groups I own,
So that I know which work is late and needs intervention.

**Acceptance Criteria:**

**Given** the Groups owned by Ward Officer A have Tasks created by Epic 6
**When** A opens the Tasks screen on the web and the web calls `GET /api/v1/officer/tasks`
**Then** the response is a `PageResult` containing every Task of the Groups whose `ownerOfficer` is A, including closed Tasks
**And** each row has the Group (Representative Report, Category), the Handling Unit, the Lead Unit or Supporting Unit role, the Assignee, the Task status, the Deadline and the overdue label
**And** the list is sorted by the nearest Deadline first

**Given** A's Task list
**When** A filters by Task status, Handling Unit or Assignee
**Then** only the Tasks matching the filter remain

**Given** Tasks in several statuses, some past the Deadline
**When** A filters by "quá hạn" (overdue)
**Then** only Tasks at Assigned, Accepted or Returned that are past the Deadline remain
**And** Tasks at Submitted or On Hold that are past the Deadline are not in the result and do not carry the overdue label

**Given** the due-soon reminder threshold (default 24 hours, set in a setting)
**When** A filters by "sắp quá hạn" (due soon)
**Then** only Tasks at Assigned, Accepted or Returned that are not past the Deadline and have no more than that threshold left to the Deadline remain
**And** "quá hạn" and "sắp quá hạn" are computed at read time from the Deadline and the status; no flag column is stored

**Given** a Group owned by A has several parallel Tasks
**When** A opens the Group details (`GET /api/v1/officer/groups/:id`)
**Then** each Task of the Group is one row: the Unit, the Lead Unit or Supporting Unit role, the Assignee, the status, the Deadline
**And** from each row A can open `GET /api/v1/officer/tasks/:id`

**Given** a Task of a Group owned by Ward Officer B
**When** A calls `GET /api/v1/officer/tasks/:id` with that id
**Then** the backend returns 404, and that Task is not in A's list
**And** the representative image on the Task row is never a discarded image

**Given** a `WARD_LEADER` account
**When** it calls `GET /api/v1/officer/tasks`
**Then** it receives every Task of the ward according to the scope of `core/scope`
**And** an `ADMIN` account calling this route receives 403

**Requirements:** FR-22 (view the status and the Deadline; filter by Task status, Handling Unit, Assignee, overdue, due soon; the Task rows in the Group details); NFR-4; AD-2, AD-13 (overdue is a predicate), AD-16. The PRD assigns no tier to the view and filter part of FR-22. Needs: Story 5.1; Epic 6. The milestone column and the two filters "chưa đọc" (unread) and "chưa xử lý" (not handled) are in Story 9.10 of Epic 9 (FR-62). Viewing the Task history uses the history screen of Epic 9. The overdue notification and the "quá hạn đọc" (read overdue) label belong to Epic 11.

### Story 5.4: Record a Field Verification

As a Ward Officer,
I want to record a note and images when I go to see the site before assigning work,
So that the Assignee knows the real condition of the site.

**Acceptance Criteria:**

**Given** a Group I own at Received, and the Ward Officer opens the web on a phone browser
**When** the Ward Officer enters a note, takes images through `<input type="file" accept="image/*" capture>`, the web uploads each image to `POST /api/v1/uploads`, then calls `POST /api/v1/officer/groups/:id/field-checks` with the note and the `uploadId`s
**Then** the use case of `modules/casework` calls `assertGroupState` first, then inserts a row into `field_check` (new table, write owner is `modules/casework`) and attaches the images, in one transaction
**And** each image carries source `WEB_CAPTURE`, the time is the upload time, and the location is from the browser Geolocation if the Ward Officer allows it
**And** there is a history event with scope `CASE` recording the actor and the time, the payload contains only ids

**Given** a Group that already has a Field Verification
**When** the Owner Officer opens the Group details
**Then** every Field Verification is shown in time order, with the note, the images, the recorder and the time
**And** each record creates a new row, it does not overwrite the previous one

**Given** the Field Verification screen
**When** opened on a phone browser (Chrome on Android) at a small width
**Then** entering the note, taking images and submitting works without horizontal scrolling
**And** if the Ward Officer denies the location permission, submitting still works and the image has no location

**Given** a Ward Officer calls the command to record a Field Verification
**When** there is no note and no image, or an `uploadId` was not uploaded by the same user
**Then** the backend returns 400
**And** an `uploadId` that has been cleaned up returns code `UPLOAD_EXPIRED`

**Given** a Group I own at In Progress, Completed or Closed
**When** the Ward Officer calls the command to record a Field Verification
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** a Group owned by another Ward Officer
**When** the Ward Officer calls the command to record a Field Verification
**Then** the backend returns 404
**And** an `ADMIN` or `WARD_LEADER` account calling this route receives 403

**Given** a Group with no Field Verification
**When** the Ward Officer assigns a Task under Epic 6
**Then** the assignment is not blocked for lack of a Field Verification

**Requirements:** FR-20; NFR-4, NFR-7; AD-2, AD-9, AD-14, AD-25. Cut tier: Cut-6. Needs: Story 5.1. Showing the Field Verification result to the Assignee on the mobile app (FR-42) belongs to Epic 7, reading the `field_check` table with SQL.

### Story 5.5: Change the Deadline of an open Task

As a Ward Officer,
I want to change the Deadline of an open Task,
So that the Deadline matches the real handling situation.

**Acceptance Criteria:**

**Given** an open Task of a Group I own
**When** the Ward Officer chooses a new Deadline in the future and the web calls `POST /api/v1/officer/tasks/:id/change-deadline` with the new Deadline
**Then** the `changeDeadline` command saves the new Deadline; the Task status does not change
**And** there is a history event with scope `CASE` recording the actor, the time, the old Deadline and the new Deadline
**And** the Assignee gets exactly one notification row "Hạn chót đổi" (Deadline changed)

**Given** a Task whose Deadline was just changed
**When** the Ward Officer views the Task list of Story 5.3
**Then** the new Deadline is shown, and the overdue label and the "quá hạn" and "sắp quá hạn" filters are computed from the new Deadline

**Given** a Ward Officer calls the command to change the Deadline
**When** the Deadline is missing or is in the past
**Then** the backend returns 400 with a per-field error and the old Deadline stays unchanged

**Given** a closed Task: Approved, Cancelled, or a reviewed Declined
**When** the Ward Officer calls the command to change the Deadline
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** an off-system coordination Task at Accepted (FR-59, no Assignee)
**When** the Owner Officer changes the Deadline
**Then** the new Deadline is saved and the history is written as above
**And** no notification row is inserted for anyone (Tasks of this kind are created by Epic 12)

**Given** a Task of a Group owned by another Ward Officer
**When** the Ward Officer calls the command to change the Deadline
**Then** the backend returns 404
**And** an `ADMIN` or `WARD_LEADER` account calling this route receives 403

**Requirements:** FR-22 (the Deadline change part); NFR-4; AD-4, AD-7, AD-9, AD-10. Cut tier: Cut-7. The notification type is added to the enum of `core/notification`. Needs: Story 5.3; Epic 6. Setting a new Deadline when removing a Hazard Flag belongs to FR-52 (Epic 12), does not use this story and is not cut with it. Reminding by the new Deadline belongs to Epic 11. The notification wording belongs to Epic 9.

### Story 5.6: Send a Supplement Request to the Submitter

As a Ward Officer,
I want to ask the Submitter of a Report for more information,
So that I have enough information before assigning work or during handling.

**Acceptance Criteria:**

**Given** a Report in a Group I own, the Group at Received or In Progress
**When** the Ward Officer enters the content to ask and the web calls `POST /api/v1/officer/reports/:id/supplement-requests`
**Then** the use case of `modules/casework` calls `assertGroupState` first, then inserts a row into `supplement_request` (new table, write owner is `modules/casework`) linked to exactly that Report
**And** only the Submitter of that Report gets a notification row "có Yêu cầu bổ sung" (there is a Supplement Request); other Submitters in the same Group do not
**And** there is a history event with scope `CASE` recording the actor and the time, the payload contains only ids

**Given** a Report that already has a Supplement Request
**When** the Owner Officer opens the Group details
**Then** under that Report each Supplement Request is shown: the content, the send time, and the state "đang mở" (open), "đã trả lời" (replied) or "đã đóng" (closed)
**And** the state is derived at read time: "đang mở" when there is no reply and the Group is at Received or In Progress; the `supplement_request` table has no status column

**Given** an open Supplement Request
**When** the Group moves to Closed
**Then** that request stops being open without any further command running, and shows "đã đóng"

**Given** a Ward Officer calls the command to send a Supplement Request
**When** the content is missing or contains only whitespace
**Then** the backend returns 400 with a per-field error

**Given** a Report in a Group I own, the Group at Completed or Closed
**When** the Ward Officer calls the command to send a Supplement Request
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** a Report at Submitted or Rejected, or in a Group owned by another Ward Officer
**When** the Ward Officer calls the command to send a Supplement Request
**Then** the backend returns 404, because the Report is out of scope
**And** an `ADMIN` or `WARD_LEADER` account calling this route receives 403

**Requirements:** FR-21 (the part where the Ward Officer sends the request); NFR-4; AD-2, AD-9, AD-10, AD-20, AD-25. Cut tier: Cut-7. Needs: Story 5.1. The notification wording and the notification list in the Mini App belong to Epic 9. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9.
**To decide:** FR-21 only says an open Supplement Request closes itself when the Group moves to Closed, and says nothing about when the Group moves to Completed. The architecture (AD-20) allows no status column and treats "đang mở" (open) as no reply and the Group at Received or In Progress. The story follows AD-20: an unanswered request also stops being open when the Group moves to Completed, and the Submitter can no longer reply (Story 5.7).

### Story 5.7: The Submitter replies to a Supplement Request in the Mini App

As a Submitter,
I want to reply to a Supplement Request with text and images inside the Mini App,
So that my report has enough information and handling continues.

**Acceptance Criteria:**

**Given** the Submitter has at least one open Supplement Request on their own Report
**When** they open the Mini App and the Mini App calls `GET /api/v1/resident/supplement-requests`
**Then** they receive their own open Supplement Requests, each row has the request content, the time and the related Report
**And** when there is no open Supplement Request, the Mini App has no button or screen to add information to a Report

**Given** an open Supplement Request
**When** the Submitter enters text, chooses images, or both, then submits: the Mini App compresses each image to at most 2 MB, uploads the images to `POST /api/v1/uploads` first, then calls `POST /api/v1/resident/supplement-requests/:id/reply` with an `Idempotency-Key` header
**Then** the reply and the images are attached to exactly that Supplement Request, that is, to exactly the Submitter's Report, including when the Report belongs to a multi-Report Group
**And** the Supplement Request stops being open and shows "đã trả lời" (replied)
**And** the Owner Officer of the Group gets a notification row "Người gửi đã trả lời Yêu cầu bổ sung" (the Submitter replied to the Supplement Request), and sees the reply and the images under that Report in the Group details
**And** there is a history event with scope `CASE` recording the Submitter and the time, the payload contains only ids

**Given** the reply command has succeeded
**When** the Mini App resends it with the same `Idempotency-Key` and the same content
**Then** the backend returns the result of the first call, creates no second reply and inserts no extra notification
**And** the same key with different content returns 409 with code `IDEMPOTENCY_KEY_REUSED`
**And** the key row is inserted as the first statement of the transaction, before `assertGroupState`

**Given** the reply command failed because the network was lost
**When** the Submitter taps retry
**Then** the Mini App keeps the text already entered and resends with the same `Idempotency-Key`; the images are uploaded again before the command is sent
**And** this flow does not use the resend queue of the Mini App client shell

**Given** a Submitter calls the reply command
**When** there is no text and no image
**Then** the backend returns 400

**Given** a Supplement Request that is no longer open: it has a reply, or the Group has moved to Completed or Closed
**When** the Submitter calls the reply command with a new key
**Then** the backend returns 409 with code `INVALID_STATE`, and the Mini App reports that the request is closed
**And** that request is no longer in `GET /api/v1/resident/supplement-requests`

**Given** a Supplement Request sent to another Submitter, including within the same Group
**When** the Submitter calls `POST /api/v1/resident/supplement-requests/:id/reply` with that id
**Then** the backend returns 404
**And** that request is not in this Submitter's list
**And** the Supplement Request of a hidden Report is not in anyone's list

**Given** a Report that already has a Supplement Request reply
**When** the delete job of Epic 11 needs to purge the data of that Report
**Then** `modules/casework` has a function that deletes the reply text and images of that Report, and running it several times gives the same result

**Requirements:** FR-21 (the part where the Submitter replies); NFR-4, NFR-10; AD-2, AD-9, AD-10, AD-14, AD-15 (rule 5), AD-19, AD-20, AD-25. Cut tier: Cut-7. Adds the reply text and reply time columns on `supplement_request` (Story 5.6); the write owner is `modules/casework`; reply images are attached through `core/storage`. The notification type is added to the enum of `core/notification`. Needs: Story 5.6. The entry points to this screen from the notification and from the Report details in the Mini App are wired by Epic 9. The rule "stops being open when the Group moves to Completed" follows the point to decide in Story 5.6.

## Epic 6: Task assignment

The Ward Officer assigns a Task with a Deadline to one Task Assignee, reassigns when the previous Task has closed, and withdraws with a reason.

### Story 6.1: Assign a Task to one Task Assignee

As a Ward Officer,
I want to assign a Task with a Deadline to a Task Assignee of a Handling Unit,
So that the Report Group I own has someone to handle it in the field.

**Acceptance Criteria:**

**Given** a Report Group at Received or In Progress of which I am the Owner Officer, that already has a Final Priority
**When** on the web I open the Group details, tap assign Task, choose a Handling Unit, an Assignee, a Deadline in the future, then submit `POST /api/v1/officer/groups/:id/tasks`
**Then** the `assignTask` command of `core/lifecycle` creates a Task at Assigned with exactly the chosen Unit, Assignee and Deadline
**And** the Task stores the Unit's mode (`IN_SYSTEM`) copied from the catalog at creation, and `readClockStartedAt` equals the assignment time (AD-13)
**And** the Group keeps its current status (Received or In Progress), and no Submitter gets a notification
**And** the `task` table is created with Flyway in this story, its only write owner is `core/lifecycle`, and it has an "đang mở" (open) column maintained by lifecycle and a `readClockStartedAt` column (this story sets it at assignment; Story 11.3 only reads it); the use case is in `modules/assignment`

**Given** the `assignTask` command has just finished
**When** the DB is checked in the same transaction
**Then** there is a history event with scope `CASE` recording the Task assignment, with the Group id, the id of every Report in the Group, the Task id, the Unit id, the Assignee id, the Deadline, the actor (the Ward Officer) and the time
**And** there is exactly one notification row of type "có Nhiệm vụ mới" (there is a new Task) for the Assignee, pointing to the Task (FR-33)

**Given** the Task assignment form on the web
**When** the web calls `GET /api/v1/officer/groups/:id/assignment-options` and `GET /api/v1/officer/units/:unitId/assignees`
**Then** the Unit list contains only Handling Units in in-system mode that are not hidden
**And** the Assignee list contains only Task Assignee accounts of the chosen Unit that are not locked
**And** a Unit in off-system coordination mode is not in the list of this story

**Given** Unit X already has an open Task in the Group (Assigned, Accepted, Submitted, Returned, On Hold, or an unreviewed Declined)
**When** I assign another Task to Unit X in the same Group
**Then** the backend returns 409 with code `ALREADY_EXISTS`, thanks to the partial unique index on the pair of Group and Unit of open Tasks (AD-8)
**And** assigning to Unit Y, which has no open Task in the Group, succeeds, and the two Tasks run in parallel
**And** on the form, a Unit that already has an open Task cannot be chosen and shows the reason

**Given** a Group I own is at Completed or Closed
**When** I call the assign Task command
**Then** the backend returns 409 with code `INVALID_STATE`
**And** on the web the assign button is locked and shows the reason based on the Group status, taken from `assignment-options`

**Given** a Group at Received that I own, with no Final Priority yet
**When** I call the assign Task command
**Then** the backend returns 409 with code `FINAL_PRIORITY_REQUIRED`, declared in the error code enum of the backend
**And** on the web the assign button is locked and shows the reason "Nhóm chưa có Mức cuối" (the Group has no Final Priority yet)

**Given** an assign Task request that is missing the Unit, missing the Assignee, missing the Deadline, or has a Deadline in the past
**When** the backend validates the request
**Then** the backend returns 400 with `fields` naming each wrong field and creates no Task
**And** an Assignee who does not belong to the chosen Unit, does not have the Task Assignee role, or is locked is also rejected with 400 and `fields`
**And** a hidden Unit is rejected with 400 and `fields`

**Given** a Group owned by another Ward Officer
**When** I call `GET assignment-options` or the assign command with that Group id
**Then** the backend returns 404
**And** an Admin account calling these routes receives 403; a Ward Leader account calling `POST` receives 403
**And** `GET /officer/units/:unitId/assignees` with a hidden Unit or a Unit in off-system coordination mode returns 404

**Requirements:** FR-23; FR-33 (new Task notification), FR-35 (history); AD-2, AD-4, AD-7, AD-8, AD-9, AD-10, AD-13, AD-18, AD-25; NFR-4. Cut tier: Core. Needs: Epic 4 (Group already Received, with an Owner Officer); the story of FR-19 in Epic 5 (Final Priority and the Group details screen); Epic 1 (Handling Units, Task Assignee accounts). The notification type "a new Task" (`TASK_ASSIGNED`) is added to the enum of `core/notification`; the wording belongs to Epic 9. Excludes: locking assignment when the Group has a Hazard Flag, the assignment step from the Routing Suggestion, assigning to a Supporting Unit in off-system coordination (all belong to Epic 12).
**To decide:** FR-23 does not say whether a locked Task Assignee account can be chosen as the Assignee. The story removes locked accounts from the list and rejects them in the command, inferred from FR-3 (locking an officer means withdrawing and reassigning) and FR-16.

### Story 6.2: Pre-fill the Deadline and see the Assignee's open Task count

As a Ward Officer,
I want the Deadline pre-filled by the Final Priority and to see how many Tasks each Task Assignee holds,
So that I assign quickly, within the prescribed time, and do not pile work on one person.

**Acceptance Criteria:**

**Given** a Group I own has a Final Priority of Low or Medium
**When** the web opens the assignment form and calls `GET /api/v1/officer/groups/:id/assignment-options`
**Then** the response has a suggested Deadline equal to the current time plus 10 working days, computed by `core/calendar` using the working-day calendar in the configuration
**And** the Deadline field on the form is pre-filled with that value

**Given** a Group I own has a Final Priority of High
**When** the web opens the assignment form
**Then** the suggested Deadline is the current time plus 1 working day

**Given** two settings "số ngày làm việc của Hạn chót mặc định" (working days of the default Deadline) (default 10, set in a setting) and "số ngày làm việc của Hạn chót khi Mức cuối là Cao" (working days of the Deadline when the Final Priority is High) (default 1, set in a setting), declared in the enum of `core/settings` and loaded from `config/seed`
**When** the value of a setting changes
**Then** later suggestions use the new value
**And** the Deadline of already assigned Tasks does not change
**And** there is no constant 10 or 1 in the web or backend code outside the default file

**Given** the assignment form has a pre-filled Deadline
**When** I edit the Deadline to another time in the future and then assign
**Then** the Task gets the Deadline I edited
**And** an empty Deadline or one in the past is still rejected as in Story 6.1

**Given** the chosen Unit has three Task Assignees, one of whom is the Assignee of two open Tasks
**When** the web calls `GET /api/v1/officer/units/:unitId/assignees`
**Then** each person in the list has the number of open Tasks of which they are the Assignee, counted across the whole ward; a person with no work shows 0
**And** the response contains only the number, not the content of Tasks of Groups I do not own

**Requirements:** FR-23; AD-2, AD-16; decision 15. Cut tier: Core. Needs: Story 6.1; `core/calendar` and `core/settings` from Epic 0 (Story 0.9); the setting-editing story of Epic 1 (for the criterion where a setting value changes).

### Story 6.3: Withdraw a Task

As a Ward Officer,
I want to withdraw a Task with a reason,
So that I take the work back when the Assignee cannot handle it and give it to someone else.

**Acceptance Criteria:**

**Given** a Task at Assigned, Accepted or Returned of a Group I own
**When** on the web I tap withdraw, enter a reason, then submit `POST /api/v1/officer/tasks/:id/cancel`
**Then** the `cancelTask` command moves the Task to Cancelled, saves the reason, and the Task is no longer an open Task
**And** the Group keeps its current status and no Submitter gets a notification
**And** the command ends with `settleGroup`

**Given** the `cancelTask` command has just finished
**When** the DB is checked in the same transaction
**Then** there is a history event with scope `CASE` recording the Task moving to Cancelled, with the previous status, the actor (the Ward Officer) and the time; the payload does not contain the wording of the reason
**And** there is exactly one notification row of type "Nhiệm vụ bị thu hồi" (the Task was withdrawn) for the Assignee, pointing to the Task; the reason is read from the Task at display time (FR-33, AD-10)

**Given** a withdraw request with no reason or a reason of only whitespace
**When** the backend validates the request
**Then** the backend returns 400 with `fields`, and the Task keeps its status

**Given** a Task at Submitted
**When** I call the withdraw command
**Then** the backend returns 409 with code `INVALID_STATE`
**And** on the web the withdraw button is locked with the reason "Phải Nghiệm thu trước" (Acceptance must be done first)

**Given** a Task at Declined, Approved or Cancelled
**When** I call the withdraw command
**Then** the backend returns 409 with code `INVALID_STATE` and writes no history and inserts no notification

**Given** a Task that is already Cancelled
**When** any command asks to change its status
**Then** the backend returns 409 with code `INVALID_STATE`, because Cancelled is a terminal status

**Given** a Task of a Group owned by another Ward Officer
**When** I call the withdraw command with that id
**Then** the backend returns 404
**And** an Admin account and a Ward Leader account calling this command receive 403

**Requirements:** FR-43; FR-33, FR-35; AD-2, AD-7, AD-9, AD-10. Cut tier: Core. The `task` table gets a withdrawal reason column and a withdrawal time column. The notification type "Task withdrawn" (`TASK_CANCELLED`) is added to the enum of `core/notification`; the wording belongs to Epic 9. `cancelTask` is written for Assigned, Accepted and Returned; the On Hold state is added to the transition table by Epic 12. Needs: Story 6.1; the withdraw button is on the Task row in the Group details (the screen of FR-22, Epic 5). Excludes: withdrawing a Task at On Hold and the automatic withdrawal when a Hazard Flag is confirmed (Epic 12). The case where the withdrawal moves the Group to Completed is written in Story 8.6.

### Story 6.4: Choose and change the Lead Unit

As a Ward Officer,
I want each Group to have exactly one Lead Unit among its open Tasks and to change it when the old lead Task closes,
So that it is always clear which Task decides the content of the reply to the Submitter.

**Acceptance Criteria:**

**Given** a Group I own that has no Task yet
**When** I assign the first Task and choose nothing about the lead
**Then** that Task is the lead Task (`isLead` is true)
**And** the history event of that assignment records the lead role
**And** the `task` table gets an `isLead` column and a partial unique index: each Group has at most one open lead Task (AD-8)

**Given** the Group already has an open lead Task
**When** I assign a Task to another Unit
**Then** the new Task is a Supporting Task by default
**And** if the request sets the new Task as the lead, the backend returns 409 with code `ALREADY_EXISTS`
**And** on the form, the "Đơn vị chủ trì" (Lead Unit) box is locked and shows the name of the Unit that is leading

**Given** the Group has a lead Task that is Approved and no open lead Task
**When** I submit a request to assign a new Task that sets it as the lead
**Then** the backend returns 409 with code `ALREADY_EXISTS`; because the unique index only blocks an open lead, the `assignTask` command checks this condition separately
**And** a new Task whose request does not set it as the lead is created as a Supporting Task
**And** on the form, the "Đơn vị chủ trì" (Lead Unit) box is locked and shows the name of the Approved Unit

**Given** the Group has no open lead Task and no lead Task that is Approved
**When** I open the assignment form
**Then** the "Đơn vị chủ trì" box is pre-selected and I can clear it
**And** if I clear it, the Task is created as a Supporting Task and the Group details state clearly that the Group has no Lead Unit yet

**Given** the lead Task of the Group has closed at Cancelled or Declined (reason accepted), and the Group still has an open Task of another Unit
**When** I submit `POST /api/v1/officer/tasks/:id/set-lead` for that open Task
**Then** the `setLeadTask` command sets that Task as the lead
**And** there is a history event with scope `CASE` recording the Lead Unit change, with the old and new lead Task ids
**And** the command inserts no notification, because FR-33 has no lead change event

**Given** the lead Task of the Group is open, or Approved
**When** I call `setLeadTask` for another Task of the Group
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** a Task that is no longer open, or a Task whose Unit mode is not `IN_SYSTEM`
**When** I call `setLeadTask` for that Task
**Then** the backend returns 409 with code `INVALID_STATE`, because the lead Task only belongs to an in-system Unit (AD-8)

**Given** a Task of a Group owned by another Ward Officer
**When** I call `setLeadTask` with that id
**Then** the backend returns 404
**And** an Admin account and a Ward Leader account calling this command receive 403

**Requirements:** FR-23; FR-35; AD-7, AD-8, AD-9. Cut tier: Core. Needs: Story 6.1, Story 6.3 (to have a closed lead Task); the Declined branch can be verified after Story 7.7.
**To decide:** (1) FR-23 only says to change the lead "when the old lead Task closes". The story reads "closes" as Cancelled or a reviewed Declined (per PRD lines 218 and 255), so a lead Task that is Approved stays the lead and cannot be changed. (2) When Tasks are assigned one by one, "chọn khác" (choosing otherwise) for the first Task leaves the Group temporarily without a Lead Unit, while §4 says each Group has exactly one Lead Unit once work is assigned. The story lets the officer clear the choice and only shows information, it does not block.

### Story 6.5: Reassign a Task

As a Ward Officer,
I want to assign a new Task after the previous Task closed at Declined or Cancelled,
So that the work is not left unfinished when the previous person could not do it.

**Acceptance Criteria:**

**Given** the Task of Unit X in a Group I own has been Cancelled, and the Group is at Received or In Progress
**When** on the web I tap "Giao lại" (Reassign) on that Task row, choose an Assignee and a Deadline, then assign to the same Unit X
**Then** `assignTask` creates a new Task at Assigned with the new Assignee, the new Deadline and a new `readClockStartedAt`
**And** the old Task keeps its Cancelled status, its reason and its history
**And** the reassign form opens with the Unit of the old Task, the Deadline is suggested again as in Story 6.2, and the old Deadline is not copied

**Given** the Task of Unit X has closed at Declined (reason accepted)
**When** I assign a new Task to Unit X or to Unit Y
**Then** the new Task is created at Assigned
**And** the old Declined Task does not change

**Given** the Group is at In Progress when I reassign
**When** the command finishes
**Then** the Group stays at In Progress; if the Group is at Received it stays at Received
**And** no Submitter gets a notification
**And** the new Assignee gets one notification row of type "có Nhiệm vụ mới" (there is a new Task), and there is a history event recording the assignment, as in Story 6.1

**Given** the lead Task of the Group has closed and the Group has no open or Approved lead Task
**When** I reassign
**Then** the "Đơn vị chủ trì" (Lead Unit) box is pre-selected for the new Task, per the rule of Story 6.4

**Given** the Task of Unit X is at Declined but its reason has not been reviewed
**When** I assign a new Task to Unit X
**Then** the backend returns 409 with code `ALREADY_EXISTS`, because an unreviewed Declined is still an open Task
**And** that Task row has no "Giao lại" (Reassign) button

**Given** the Group has moved to Completed or Closed
**When** I reassign
**Then** the backend returns 409 with code `INVALID_STATE`

**Requirements:** FR-25; FR-33, FR-35; AD-7, AD-8. Cut tier: Core. Needs: Story 6.1, 6.2, 6.3, 6.4; the Declined branch can be verified after Story 7.7; the "Giao lại" button is on the Task row in the Group details (the screen of FR-22, Epic 5). Excludes: locking reassignment when the Group is a Hazard Group (Epic 12).

## Epic 7: Accepting or declining a Task

The Task Assignee views their Tasks in the mobile app, accepts, or declines with a reason. The Ward Officer reviews the decline reason.

### Story 7.1: View my Task list on the mobile app

As a Task Assignee,
I want to see the list of Tasks of which I am the Assignee as soon as I open the app,
So that I know which work is waiting and which is overdue.

**Acceptance Criteria:**

**Given** I am logged in to the mobile app and I am the Assignee of several Tasks
**When** the app opens the list screen and calls `GET /api/v1/assignee/tasks`
**Then** I see every Task of which I am the Assignee, in every Task status, returned as a `PageResult` with `page` and `pageSize`
**And** each row has the Category and the Area of the Representative Report, the Final Priority, the Deadline, the Task status and the name of the Handling Unit
**And** the list is sorted by default by the nearest Deadline first
**And** the route is served by `modules/tasks`, uses a dedicated DTO of the `/assignee` prefix, and reads the `task` table with SQL

**Given** the Task list
**When** I filter by one Task status
**Then** the list shows only Tasks in that status

**Given** I have a Task at Accepted past the Deadline, a Task at Submitted past the Deadline and a Task at Assigned not yet at the Deadline
**When** I filter "Nhiệm vụ quá hạn" (overdue Tasks)
**Then** the list has only the Task at Accepted
**And** the overdue predicate is: the Task is at Assigned, Accepted or Returned and the Deadline is earlier than the current time, derived at read time, with no flag column (AD-13); this predicate is declared in one place in `core/lifecycle` and Story 11.2 reuses it

**Given** a Task whose Assignee is another Task Assignee
**When** I call `GET /api/v1/assignee/tasks`
**Then** that Task is not in the list, even if it has the same Handling Unit as me
**And** an account that is not a Task Assignee calling this route receives 403

**Given** I have no Task yet, or the app loses the network while loading the list
**When** the list screen appears
**Then** the app shows an empty state or an error message with a retry button, not a blank screen
**And** pulling down reloads the list

**Requirements:** FR-42; AD-1, AD-2, AD-13; NFR-4, NFR-7. Cut tier: Core. Needs: Story 6.1 (the `task` table); Epic 1 (mobile app login); the mobile app shell from Story 0.14. Excludes: the overdue label and the labels from time-based jobs (Epic 11).

### Story 7.2: View Task details

As an Assignee,
I want to open the details of a Task to see the images, the location and the requirements of the work,
So that I decide whether to accept it and know where to go.

**Acceptance Criteria:**

**Given** an open Task of which I am the Assignee
**When** I tap the Task in the list and the app calls `GET /api/v1/assignee/tasks/:id`
**Then** the details show: the before images of the Reports in the Group, the description and Category of each Report (the Representative Report first), the Final Priority, the Deadline, the Task status, the name of my Handling Unit and the Lead Unit or Supporting Unit role of the Task
**And** the details show the names of the other Units that have an open Task in the same Group, without the content of their Tasks
**And** the response does not contain the Submitter's full name or phone number, and does not contain the Read milestone or the Handled milestone of another Task
**And** the screen can be opened directly by Task id, so a notification can lead to it (the notification part belongs to Epic 9)

**Given** the Group of the Task has an image the Admin discarded
**When** I open the Task details
**Then** the discarded image is not in the response and no URL is issued for it
**And** every other image has a signed, short-lived URL of the form `/files/:id`

**Given** the Group of the Task has a Field Verification result recorded by the Ward Officer
**When** I open the Task details
**Then** the details show the note and the images of the Field Verification
**And** if the Group has no Field Verification, this section is not shown

**Given** one of my Tasks has closed (Approved, Cancelled, or Declined with the reason accepted)
**When** I open the details
**Then** the response only has the information of the Task (status, Deadline, Unit, Category, Area, withdraw reason or decline reason if any); no images, description, coordinates or address of the Group (AD-2)
**And** the app shows clearly that the Task is closed and has no action buttons

**Given** the id of a Task of which I am not the Assignee, or an id that does not exist
**When** I call `GET /api/v1/assignee/tasks/:id`
**Then** the backend returns 404

**Requirements:** FR-42; AD-2, AD-14, AD-20; NFR-4. Cut tier: Core. Needs: Story 7.1; Story 6.4 (Lead Unit or Supporting Unit role); the story of FR-20 in Epic 5 for the Field Verification criterion (FR-20 is Cut-6; when cut, drop that criterion). The two remaining items of the details per FR-42 are written in the stories that have the data: the reasons for the returns (Story 8.5); the Companions of the latest submission (Story 8.8). The map is written in Story 7.3, the Read milestone in Story 7.4. Excludes: the "Báo chất thải nguy hại" (Report hazardous waste) button and the On Hold screen (Epic 12).
**To decide:** (1) AD-2 says "Group content is only available while the Task is open" as an assumption of the architecture; FR-42 and NFR-4 do not state this limit. The story follows AD-2: a closed Task (including Approved) no longer returns images, description or location. (2) FR-42 lists "location, description, Category" in the singular, while a Group can have several Reports. The story shows them per Report of the Group, with the Representative Report first.

### Story 7.3: View the Task location on a map

As an Assignee,
I want to see the location of the Report Group on a map in the Task details,
So that I know where to go.

**Acceptance Criteria:**

**Given** the Task details are open (Story 7.2)
**When** the screen shows the location section
**Then** the app shows a map using `maplibre_gl`, with `mapStyleUrl` from `/config`, and pins at the locations of the Reports in the Group, with the address if there is one
**And** the map is restricted to the frame of the ward; the APK contains no map key (AD-21)
**And** when the map cannot load, the coordinates and the address are still shown as text

**Given** the Group of the Task has several Reports, and one Report has no address yet
**When** the screen shows the location section
**Then** each Report has a pin, and a Report without an address shows only its coordinates

**Given** a Task has closed (Approved, Cancelled, or Declined with the reason accepted)
**When** I open the details
**Then** the screen has no map, no coordinates and no address (AD-2)

**Requirements:** FR-42; AD-2, AD-21; NFR-4. Cut tier: Core. Needs: Story 7.2.

### Story 7.4: Record the Read milestone when the Task details are opened

As an Assignee,
I want opening the Task details to be recorded as the Read milestone,
So that the system knows I have seen the assigned work.

**Acceptance Criteria:**

**Given** a Task of which I am the Assignee and `task.readAt` is still empty
**When** the app opens the details and calls `POST /api/v1/assignee/tasks/:id/read`
**Then** the `markTaskRead` command writes `task.readAt` with the time the backend received the command
**And** there is a history event with scope `CASE` recording the Read milestone, the actor is the Assignee
**And** the `readAt` column is added to the `task` table in this story; viewing writes nothing through `GET` (AD-3)

**Given** `task.readAt` already has a value
**When** the app calls `POST /api/v1/assignee/tasks/:id/read` again
**Then** the backend returns success, `readAt` does not change and there is no new history event

**Given** a push notification of the Task has reached the device, or I have marked that notification as read in the notification list
**When** I have not opened the Task details
**Then** `task.readAt` is still empty

**Given** the id of a Task of which I am not the Assignee, or an id that does not exist
**When** I call `POST /api/v1/assignee/tasks/:id/read`
**Then** the backend returns 404

**Requirements:** FR-62 (record the Read milestone); FR-35; AD-3, AD-7, AD-9, AD-20. Cut tier: Core. Needs: Story 7.2.

### Story 7.5: Accept a Task

As an Assignee,
I want to accept an assigned Task,
So that the Ward Officer and the Submitter know someone is handling the work.

**Acceptance Criteria:**

**Given** a Task at Assigned of which I am the Assignee, in a Group at Received
**When** on the mobile app I tap accept and the app calls `POST /api/v1/assignee/tasks/:id/accept`
**Then** the `acceptTask` command moves the Task to Accepted
**And** `settleGroup` moves the Group from Received to In Progress, so every Report in the Group is at In Progress
**And** each Submitter of the Group gets exactly one notification row of type "phản ánh sang In Progress" (the Report moves to In Progress), pointing to their own Report (FR-32)

**Given** the `acceptTask` command has just finished on a Group at Received
**When** the DB is checked in the same transaction
**Then** there is a history event recording the Task from Assigned to Accepted, the actor is the Assignee
**And** there is a history event recording the Group from Received to In Progress, with the id of every Report in the Group

**Given** the Group is already at In Progress because another parallel Task has been accepted
**When** I accept my Task
**Then** the Task moves to Accepted, the Group stays at In Progress
**And** no Submitter gets an additional notification

**Given** `task.readAt` is still empty because I accept before the app has recorded the Read milestone
**When** the `acceptTask` command runs
**Then** the command writes `task.readAt` at that time and writes the history event of the milestone (AD-20)
**And** if `readAt` already exists it is kept as is

**Given** a Task of mine at Accepted, Declined, Submitted, Returned, Approved or Cancelled
**When** I call the accept command
**Then** the backend returns 409 with code `INVALID_STATE`
**And** the app reloads the Task details and shows the current status; the accept button only shows when the Task is at Assigned

**Given** the id of a Task of which I am not the Assignee
**When** I call the accept command
**Then** the backend returns 404
**And** a Ward Officer, Ward Leader or Admin account calling this route receives 403

**Requirements:** FR-26; FR-32, FR-35, FR-62; AD-7, AD-9, AD-10, AD-20; PRD §4.1 (Assigned to Accepted; Received to In Progress). Cut tier: Core. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 7.4. This story writes the Received to In Progress rule in `settleGroup`.

### Story 7.6: Decline a Task with a reason

As an Assignee,
I want to decline a Task I cannot do and write a reason,
So that the Ward Officer reviews it and assigns it to a more suitable person.

**Acceptance Criteria:**

**Given** a Task at Assigned of which I am the Assignee
**When** on the mobile app I tap decline, enter a reason, and the app calls `POST /api/v1/assignee/tasks/:id/decline`
**Then** the `declineTask` command moves the Task to Declined and saves the reason with the decline time
**And** the Task stays an open Task until it is reviewed, so that Unit cannot yet receive a new Task in the Group
**And** the Group keeps its current status, and no Submitter gets a notification

**Given** the `declineTask` command has just finished
**When** the DB is checked in the same transaction
**Then** there is a history event recording the Task from Assigned to Declined, the actor is the Assignee; the payload does not contain the wording of the reason
**And** the Owner Officer of the Group gets exactly one notification row of type "Nhiệm vụ bị từ chối, cần xét lý do" (the Task was declined, the reason needs review), pointing to the Task (FR-34)
**And** the notification points to the Task so the web shows it by Task status until the reason is reviewed (the display part belongs to Epic 9)

**Given** a decline request with no reason or a reason of only whitespace
**When** the backend validates the request
**Then** the backend returns 400 with `fields`, and the Task stays at Assigned
**And** on the app the submit button is locked while the reason box is empty

**Given** `task.readAt` is still empty
**When** the `declineTask` command runs
**Then** the command writes `task.readAt` at that time and writes the history event of the milestone (AD-20)

**Given** a Task of mine that is already Accepted
**When** I call the decline command
**Then** the backend returns 409 with code `INVALID_STATE`
**And** the app does not show the decline button for a Task that is not at Assigned; the statuses Declined, Submitted, Returned, Approved, Cancelled also receive 409 when the command is called

**Given** the id of a Task of which I am not the Assignee
**When** I call the decline command
**Then** the backend returns 404

**Requirements:** FR-27; FR-34, FR-35, FR-62; AD-7, AD-9, AD-10, AD-20. The `task` table gets a decline reason column and a decline time column. Cut tier: Core. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 7.4.

### Story 7.7: Review the decline reason

As a Ward Officer,
I want to view the decline reason of a Task and then accept or not accept it,
So that I reassign to someone else or require the Assignee to continue.

**Acceptance Criteria:**

**Given** a Task at Declined that is not yet reviewed, in a Group I own
**When** on the web I open the reason review screen and the web calls `GET /api/v1/officer/tasks/:id/decline`
**Then** I see the Unit, the Assignee, the Deadline, the decline reason and the decline time
**And** the screen has two buttons: accept the reason and do not accept the reason

**Given** a Task at Declined that is not yet reviewed, in a Group I own
**When** I accept the reason through `POST /api/v1/officer/tasks/:id/review-decline`
**Then** the `reviewDecline` command closes the Task: the Task keeps the Declined status and is no longer an open Task
**And** the Group keeps its current status
**And** the web takes me to the reassign step of Story 6.5, with the Unit of the just-closed Task pre-selected

**Given** a Task at Declined that is not yet reviewed, in a Group at Received
**When** I do not accept the reason
**Then** the Task moves to Accepted with the same Assignee and the same Deadline, it does not go back to Assigned
**And** `settleGroup` moves the Group from Received to In Progress, and each Submitter of the Group gets exactly one notification row of type "phản ánh sang In Progress" (the Report moves to In Progress) (FR-32)
**And** if the Group is already at In Progress the Group stays as is and no Submitter gets a notification

**Given** the `reviewDecline` command has just finished, with either result
**When** the DB is checked in the same transaction
**Then** the Assignee has exactly one notification row of type "kết quả xét lý do từ chối" (the result of the decline reason review), carrying the accept or not accept result, pointing to the Task (FR-33)
**And** there is a history event recording the review decision, the status of the Task before and after, the actor is the Ward Officer
**And** when the Group changes status there is one more history event recording Received to In Progress

**Given** a Task that is not at Declined, or is at Declined but has already been reviewed
**When** I call `reviewDecline`
**Then** the backend returns 409 with code `INVALID_STATE`
**And** a request missing the decision field is rejected with 400 and `fields`

**Given** a Task of a Group owned by another Ward Officer
**When** I call `GET /officer/tasks/:id/decline` or `POST /officer/tasks/:id/review-decline`
**Then** the backend returns 404
**And** an Admin account calling these routes receives 403; a Ward Leader account calling `POST` receives 403

**Requirements:** FR-28; FR-32, FR-33, FR-35; AD-2, AD-4, AD-7, AD-9, AD-10; PRD §4.1 (Declined to Accepted; Declined closes). The `task` table gets a review result column and a review time column; the "đang mở" (open) column is updated by lifecycle accordingly. Cut tier: Core. The notification type is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 7.6; Story 6.5 (the reassign step). Excludes: locking "không chấp nhận" (do not accept) when the Group is a Hazard Group (Epic 12). The case where accepting the reason moves the Group to Completed is written in Story 8.6.

## Epic 8: Acceptance

The Task Assignee submits Evidence with images taken directly at the site, and records Companions if any. The Ward Officer compares the before and after images, records the Field Inspection, then approves or returns. When every Task is done, the Group goes to Completed.

### Story 8.1: Submit Evidence with live-captured images

As an Assignee,
I want to take the after-handling images inside the app and submit them as Evidence,
So that the Ward Officer has a basis for Acceptance of the work I did.

**Acceptance Criteria:**

**Given** a Task at Accepted or Returned of which I am the Assignee
**When** on the mobile app I tap submit Evidence
**Then** the app opens the in-app camera to take images; there is no option to pick an image from the library
**And** each image is tagged with the GPS coordinates and the time of capture, compressed to at most 2 MB, then uploaded to `POST /api/v1/uploads` with source `CAMERA`, the capture time and the coordinates
**And** when the device does not grant location permission or has no GPS coordinates yet, the app does not allow taking Evidence images and states the reason

**Given** I have taken at least one after-handling image, optionally with a note
**When** the app calls `POST /api/v1/assignee/tasks/:id/evidence` with an `Idempotency-Key` header, the list of `uploadId`s and the note
**Then** in one transaction, the `submitEvidence` command of `core/lifecycle` runs first and moves the Task to Submitted, then `modules/acceptance` writes one `evidence` row and attaches the images to the Evidence (AD-25)
**And** the Group stays at In Progress, and no Submitter gets a notification
**And** the `evidence` table is created with Flyway in this story, its only write owner is `modules/acceptance`; each row has the Task, the submitter, the submit time and the note

**Given** the submit Evidence command has just finished
**When** the DB is checked in the same transaction
**Then** there is a history event with scope `CASE` recording the Task moving to Submitted with the Evidence id, the actor is the Assignee
**And** the Owner Officer of the Group gets exactly one notification row of type "Minh chứng được nộp" (Evidence submitted), pointing to the Task (FR-34)
**And** the submit time of the latest `evidence` row is the source of the Handled milestone; no separate column stores this milestone (AD-20)

**Given** a submit Evidence request with no image
**When** the backend validates the request
**Then** the backend returns 400 with `fields`, and the Task keeps its status
**And** on the app the submit button is locked while there is no image

**Given** a submit Evidence request with an image whose source is not `CAMERA`, or that is missing coordinates, or is missing the capture time
**When** the backend validates the request
**Then** the backend returns 400 with `fields` and writes nothing
**And** an `uploadId` not uploaded by me, or already attached to another object, is rejected; an `uploadId` that has been cleaned up returns code `UPLOAD_EXPIRED`

**Given** the submit command succeeded but the app did not receive the response
**When** the app resends the same request with the same `Idempotency-Key`
**Then** the backend returns the result of the first call, creates no second `evidence` row, and inserts no extra notification or history
**And** the same key with different content returns 409 with code `IDEMPOTENCY_KEY_REUSED`

**Given** a Task of mine at Assigned, Declined, Submitted, Approved or Cancelled
**When** I call the submit Evidence command
**Then** the backend returns 409 with code `INVALID_STATE`
**And** the app only shows the submit Evidence button when the Task is at Accepted or Returned

**Given** the id of a Task of which I am not the Assignee
**When** I call the submit Evidence command
**Then** the backend returns 404

**Requirements:** FR-29; FR-34, FR-35, FR-62 (Handled milestone); AD-7, AD-9, AD-10, AD-14, AD-19, AD-20, AD-25; NFR-10 (2 MB compression); A4. Cut tier: Core. Needs: Story 7.5 (Task at Accepted) and the details screen of Story 7.2; `Idempotency-Key` from Story 0.8; the mobile app client shell and camera from Story 0.14; `/uploads`, `/files` and the `image` table (which already has the columns for source, capture time and coordinates) from Story 0.10; the Returned branch can be verified after the story that returns a Task in this epic. The notification type "Evidence submitted" (`EVIDENCE_SUBMITTED`) is added to the enum of `core/notification`; the wording belongs to Epic 9. Excludes: blocking submission when the Task is at On Hold (Epic 12); choosing Companions (Story 8.8).

### Story 8.2: Keep an Evidence draft and resubmit when the network is lost

As an Assignee,
I want the Evidence to be kept on the phone when submission fails because the network is lost,
So that I do not have to retake the images after the site has been cleaned.

**Acceptance Criteria:**

**Given** I have taken the Evidence images and tap submit while the phone has no network
**When** the image upload or the submit command fails
**Then** the app keeps the Evidence as a draft on the device, including the images, the coordinates and capture time of each image, the note and the generated `Idempotency-Key`
**And** the Task shows the label "Minh chứng chờ gửi" (Evidence waiting to be sent) on the app and has a retry button
**And** the draft uses the resend queue of the mobile app shell (Story 0.14); the backend has no concept of a draft

**Given** an Evidence draft waiting to be sent
**When** the network returns and I tap retry
**Then** the app uploads the images not yet uploaded first, then sends the submit command with the same `Idempotency-Key`
**And** when the command succeeds, the draft is deleted from the device and the Task shows Submitted

**Given** the previous submit command actually reached the backend and succeeded
**When** the app resends the draft
**Then** the Task has exactly one Evidence submission, thanks to the `Idempotency-Key`
**And** the app treats this as success and deletes the draft

**Given** an Evidence draft waiting to be sent
**When** I fully close the app and reopen it
**Then** the draft is still there, with its images, and can be resent

**Given** a draft waiting to be sent for a Task the Ward Officer has withdrawn (Cancelled)
**When** the app resends the draft
**Then** the backend returns 409 with code `INVALID_STATE` and does not store the idempotency key, so a later send can reuse the same key (AD-19)
**And** the app reports that the Task has been withdrawn and keeps the draft as is, without deleting it

**Given** I have waiting drafts for two different Tasks
**When** I open the Task list
**Then** each Task has its own draft, resent independently of the other

**Requirements:** FR-29; FR-42 (the draft of a Cancelled Task); NFR-10; AD-19; A5. Cut tier: Core. Needs: Story 8.1; Story 6.3 (withdraw); the resend queue from Story 0.14. Excludes: the draft of a Task that has moved to On Hold (Epic 12).

### Story 8.3: View before and after images side by side

As a Ward Officer,
I want to see the before images of the Reports and the after images of the Evidence side by side,
So that I judge whether the work is done before Acceptance.

**Acceptance Criteria:**

**Given** a Task at Submitted of a Group I own
**When** on the web I open the Acceptance screen and the web calls `GET /api/v1/officer/tasks/:id/acceptance`
**Then** the screen shows the before images taken from every Report currently in the Group and the after images taken from the latest Evidence submission, placed side by side
**And** each after image comes with its capture time and GPS coordinates; the Evidence comes with the note, the Assignee and the submit time
**And** the route is served by `modules/acceptance`, using a dedicated DTO of the `/officer` prefix

**Given** the Group has an image the Admin discarded
**When** I open the Acceptance screen
**Then** the discarded image is not in the before images and no URL is issued for it
**And** every displayed image uses a signed, short-lived `/files/:id` URL

**Given** a Task that has been returned once and then resubmitted
**When** I open the Acceptance screen
**Then** the after images are from the latest submission
**And** the earlier submissions can still be viewed on the same screen, with the decision and the return reason of each one (the data exists after Story 8.5)

**Given** I open the Acceptance screen on a phone browser
**When** the screen is narrower than the two-column layout
**Then** the before and after images stack into two adjacent blocks vertically, and each image can still be viewed and zoomed
**And** the screen needs no horizontal scrolling

**Given** a Task that has no Evidence submission yet
**When** I open the Acceptance screen
**Then** the after images section is empty and says "Chưa có Minh chứng" (No Evidence yet)

**Given** a Task of a Group owned by another Ward Officer, or an id that does not exist
**When** I call `GET /api/v1/officer/tasks/:id/acceptance`
**Then** the backend returns 404
**And** an Admin account calling this route receives 403; a Ward Leader account can call it and can view the Tasks of every Group, except discarded images

**Requirements:** FR-30; FR-15 (a discarded image is not used as a before image); AD-2, AD-3, AD-14, AD-15; NFR-4, NFR-7. Cut tier: Core. Needs: Story 8.1. Excludes: the Hazard Closure image used as a before image (Epic 12, FR-55).

### Story 8.4: Approve a Task

As a Ward Officer,
I want to approve a Task that has submitted Evidence,
So that I record that the Unit has finished its part of the work.

**Acceptance Criteria:**

**Given** a Task at Submitted of a Group I own, and the Group still has an open Task of another Unit
**When** on the Acceptance screen I tap approve and the web calls `POST /api/v1/officer/tasks/:id/approve`
**Then** in one transaction, the `approveTask` command runs first and moves the Task to Approved, then `modules/acceptance` writes the approve decision, the approver and the time into the `evidence` row of the latest submission (AD-25)
**And** the Task is no longer an open Task
**And** the Group stays at In Progress and no Submitter gets a notification, because an open Task remains

**Given** the `approveTask` command has just finished
**When** the DB is checked in the same transaction
**Then** there is a history event with scope `CASE` recording the Task from Submitted to Approved with the id of the approved Evidence, the actor is the Ward Officer
**And** the command inserts no notification for the Assignee, because FR-33 has no "approved" event
**And** the command ends with `settleGroup`

**Given** an approved Evidence
**When** the `evidence` table is queried
**Then** the submit time of the approved submission can be found for each Task, enough to compute SM-3 (FR-38)

**Given** a Task at Assigned, Accepted, Declined, Returned, Approved or Cancelled
**When** I call the approve command
**Then** the backend returns 409 with code `INVALID_STATE` and writes nothing
**And** the approve button only shows when the Task is at Submitted

**Given** two tabs open the Acceptance screen of the same Task
**When** I approve in the first tab and then tap approve in the second tab
**Then** the second command receives 409 with code `INVALID_STATE`, with no duplicate history event

**Given** a Task of a Group owned by another Ward Officer
**When** I call the approve command with that id
**Then** the backend returns 404
**And** an Admin account and a Ward Leader account calling this command receive 403

**Requirements:** FR-30; FR-35, FR-38 (SM-3); AD-2, AD-4, AD-7, AD-9, AD-25; PRD §4.1 (Submitted to Approved). Cut tier: Core. The `evidence` table gets columns for the Acceptance decision (approve or return), the reason, the decider and the decision time. Needs: Story 8.3. The Group moving to Completed is written in Story 8.6; the Field Inspection is written in Story 8.7. Excludes: blocking approval when the Task is at On Hold (Epic 12).

### Story 8.5: Return a Task with a reason

As a Ward Officer,
I want to return a Task that is not acceptable with a reason,
So that the Assignee knows what more to do and then resubmits.

**Acceptance Criteria:**

**Given** a Task at Submitted of a Group I own
**When** on the Acceptance screen I tap return, enter a reason, and the web calls `POST /api/v1/officer/tasks/:id/return`
**Then** in one transaction, the `returnTask` command runs first and moves the Task to Returned, then `modules/acceptance` writes the return decision, the reason, the decider and the time into the `evidence` row of that submission (AD-25)
**And** the Task is still an open Task; the Group stays at In Progress
**And** no Submitter gets a notification

**Given** the `returnTask` command has just finished
**When** the DB is checked in the same transaction
**Then** there is a history event with scope `CASE` recording the Task from Submitted to Returned, the actor is the Ward Officer; the payload does not contain the wording of the reason
**And** the Assignee has exactly one notification row of type "Nhiệm vụ bị trả lại" (the Task was returned), pointing to the Task; the reason is read at display time (FR-33)

**Given** a return request with no reason or a reason of only whitespace
**When** the backend validates the request
**Then** the backend returns 400 with `fields`, and the Task stays at Submitted

**Given** a Task that has been returned
**When** the Assignee opens the Task details on the mobile app (Story 7.2)
**Then** the details show the reasons of every return, the newest first, with the time
**And** the submit Evidence button shows again; a new submission creates a new `evidence` row and the old row is kept as is

**Given** a Task at Returned
**When** the data of the Task is read
**Then** the `evidence` row of the returned submission still exists, with its submit time
**And** the Handled milestone of the Task is empty ("chưa xử lý" (not handled)) until the next submission, because the milestone only counts when the Task is at Submitted or Approved (AD-20)

**Given** a Task that is not at Submitted
**When** I call the return command
**Then** the backend returns 409 with code `INVALID_STATE`

**Given** a Task of a Group owned by another Ward Officer
**When** I call the return command with that id
**Then** the backend returns 404
**And** an Admin account and a Ward Leader account calling this command receive 403

**Requirements:** FR-30; FR-33, FR-35, FR-42 (the reasons of the returns on the mobile app, placed here because the data only exists from this story), FR-62; AD-2, AD-7, AD-9, AD-10, AD-20, AD-25; PRD §4.1 (Submitted to Returned). Cut tier: Core. It reuses the decision and reason columns on `evidence` added by Story 8.4. The notification type "Task returned" (`TASK_RETURNED`) is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 8.4; Story 7.2 (the details screen on the mobile app).

### Story 8.6: Complete the Report Group when every Task is done

As a Submitter,
I want to be told, with the after-handling images, when my report has been handled,
So that I know the site has been cleaned without asking the ward.

**Acceptance Criteria:**

**Given** a Group at In Progress with three Reports from three Submitters, with exactly one open Task at Submitted, and the Group has no Hazard Flag in effect
**When** the Ward Officer approves that Task under Story 8.4
**Then** `settleGroup` moves the Group to Completed in the same transaction, so all three Reports are at Completed
**And** there is a history event recording the Group from In Progress to Completed, with the id of every Report, the actor is the Ward Officer who approved

**Given** the Completed rule in `settleGroup`
**When** `settleGroup` runs at the end of any lifecycle command
**Then** a Group at In Progress moves to Completed if and only if: (a) it has no open Task, (b) it has no Hazard Flag at Pending or Confirmed, and (c) it has at least one Approved Task
**And** this rule lives only in `settleGroup`; no command sets Completed by itself
**And** condition (b) and the two exceptions of Epic 12 (Story 12.19: the "clean site" conclusion; the "ordinary waste remains" conclusion) are hooks; this story does not write any Flag behavior, and until Epic 12 exists (b) is always met

**Given** the Group has just moved to Completed
**When** the DB is checked in the same transaction
**Then** each Submitter of the Group has exactly one notification row of type "phản ánh sang Completed" (the Report moves to Completed), pointing to their own Report, with a parameter that is the id of at least one after-handling image (FR-32)
**And** the after-handling image is taken from the approved Evidence of the lead Task
**And** `group.citizenAnsweredAt` is written with that time, with a history event of the Citizen-Replied milestone (AD-20); the column is added to `report_group` in this story

**Given** a Group at In Progress with two parallel Tasks, one at Submitted and one at Accepted
**When** the Ward Officer approves the Task at Submitted
**Then** the Group stays at In Progress
**And** no Submitter gets a notification and `citizenAnsweredAt` stays empty

**Given** a Group at In Progress with one Approved Task and one Task at Accepted
**When** the Ward Officer withdraws the Task at Accepted under Story 6.3
**Then** the Group moves to Completed, with the notification, milestone and history as above
**And** if the Group has no Approved Task, then after the withdrawal the Group keeps its current status

**Given** a Group at In Progress with one Approved Task and one Task at Declined that is not yet reviewed
**When** the Ward Officer accepts the decline reason under Story 7.7
**Then** the Group moves to Completed, with the notification, milestone and history as above

**Given** a Group that is already Completed
**When** `settleGroup` runs again, or the Ward Officer calls the assign Task command for the Group
**Then** there is no new notification or history event, and `citizenAnsweredAt` does not change
**And** the assign Task command receives 409 with code `INVALID_STATE`; no command reopens a Completed Group

**Given** a Submitter with two Reports in the same Group
**When** the Group moves to Completed
**Then** that Submitter gets exactly one notification row (AD-10)

**Requirements:** FR-30, FR-43 (a withdrawal that makes the Group Completed); FR-32, FR-35, FR-62 (Citizen-Replied milestone); AD-7, AD-9, AD-10, AD-20; PRD §4.1 (In Progress to Completed). Cut tier: Core. The notification type "Report moved to Completed" is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 8.4; Story 6.3, Story 6.4 (lead Task); Story 7.7. Excludes: a Hazard Group moving to Completed through Hazard Closure (Epic 12, FR-55); the Submitter's screen for viewing after-handling images (Epic 9, FR-31).
**To decide:** (1) The Completed condition is written differently in four places of the PRD: line 218 (every Task Approved or closed), line 255 (adds "at least one Task Approved" and "not a Hazard Group"), line 643 (after a withdrawal, every remaining Task is Approved), line 709 (every other Task Approved or closed). The story follows the strictest reading, which is line 255 of §4.1: a Group that only has Cancelled or reviewed Declined Tasks does not move to Completed. (2) Per §4.1, accepting a decline reason or withdrawing the last open Task when there is already an Approved Task moves the Group to Completed at once, so the reassign step (FR-25, FR-28) can no longer be done. The story lets `settleGroup` run after every command and accepts this consequence. (3) FR-30 takes the after-handling image from the Evidence of the Lead Unit, but does not cover the case where the lead Task is not Approved (withdrawn, declined, or the Group has no lead). In that case the story takes the image from the most recent approved Evidence of the Group.

### Story 8.7: Record the Field Inspection together with the Acceptance decision

As a Ward Officer,
I want to record a Field Inspection note and images when approving or returning, including when I am standing at the site with a phone,
So that the Acceptance decision has a basis from the field.

**Acceptance Criteria:**

**Given** the Acceptance screen of a Task at Submitted of a Group I own
**When** I enter a Field Inspection note, add images, then tap approve
**Then** the request `POST /api/v1/officer/tasks/:id/approve` carries the note and the list of `uploadId`s of the Field Inspection images
**And** in the same transaction as the `approveTask` command, `modules/acceptance` saves the note and attaches the Field Inspection images to the Acceptance decision of that submission
**And** there is no separate route to record the Field Inspection apart from the decision

**Given** the Acceptance screen of a Task at Submitted
**When** I enter the Field Inspection result and then tap return with a reason
**Then** the Field Inspection result is saved together with the return decision, in the same way as `POST /api/v1/officer/tasks/:id/return`

**Given** I enter no note and add no Field Inspection image
**When** I approve or return
**Then** the command still succeeds, because the Field Inspection is not mandatory
**And** the decision is saved with an empty Field Inspection part

**Given** I open the Acceptance screen on a phone browser
**When** I tap add a Field Inspection image
**Then** the browser opens the camera through `<input type="file" accept="image/*" capture>`
**And** the image is compressed to at most 2 MB and uploaded to `POST /api/v1/uploads` with source `WEB_CAPTURE`; the time of the image is the upload time; the location comes from the browser Geolocation when the user allows it (NFR-7)
**And** the approve and return buttons and the reason box are usable on a phone screen without horizontal scrolling

**Given** an approve or return request rejected because of a wrong status (409, code `INVALID_STATE`) or a missing return reason (400)
**When** the transaction is rolled back
**Then** no Field Inspection note or image is saved
**And** an `uploadId` not uploaded by me is rejected; an `uploadId` that has been cleaned up returns code `UPLOAD_EXPIRED`

**Given** an Acceptance decision saved with a Field Inspection
**When** I reopen the Acceptance screen through `GET /api/v1/officer/tasks/:id/acceptance`
**Then** I see the Field Inspection note and images of each decision, view only, not editable
**And** another Ward Officer calling this GET receives 404; the response of the `/assignee` prefix does not contain the Field Inspection result

**Requirements:** FR-30; AD-2, AD-14, AD-25; NFR-7 (usable on a phone browser, `capture`), NFR-10 (2 MB compression); decision 19. Cut tier: Core. The `evidence` table gets a Field Inspection note column, and a junction table `evidence_check_image` (an `evidence` row, an image, an order) to attach Field Inspection images; the images use the `image` table from Story 0.10. Needs: Story 8.4, Story 8.5.
**To decide:** (1) FR-30 does not say whether a Field Inspection image must carry a location (unlike FR-52 and FR-55, which state "with time and location"). The story saves the location when the browser provides it, and does not block when it is missing. (2) FR-42 does not list the Field Inspection result in the Task details of the Task Assignee, only the return reasons. The story does not return the Field Inspection result to the mobile app.

### Story 8.8: Record Companions when submitting Evidence

As an Assignee,
I want to record the colleagues who went to the site with me when I submit Evidence,
So that the Ward Officer knows who was there, and those people are notified if the Task moves to On Hold.

**Acceptance Criteria:**

**Given** the Evidence submission form of Story 8.1
**When** I open the "Người đi cùng" (Companions) field
**Then** the list contains only Task Assignees of the same Unit as the Task who are not locked, except myself
**And** this field is optional; several people can be selected

**Given** I select n people (n ≥ 0) and then submit
**When** the app calls `POST /api/v1/assignee/tasks/:id/evidence` with `companionIds`
**Then** in the same transaction as Story 8.1, `modules/acceptance` writes one `evidence_companion` row per person, linked to the new `evidence` row
**And** the `evidence_companion` table is created with Flyway in this story; its only write owner is `modules/acceptance`; there is a unique key on the pair (Evidence, person)
**And** the history event of the submission records the ids of the Companions; the Companions receive no notification

**Given** `companionIds` contains a person of another Unit, a person who is not a Task Assignee, a locked account, a duplicate, or myself
**When** the backend validates the request
**Then** the backend returns 400 with `fields` and writes nothing

**Given** the Task is returned, then resubmitted with a different list
**Then** the new submission has its own list; the list of the previous submission is still kept in the history

**Given** the Task already has Evidence
**When** the Ward Officer opens the Task details on the web (Story 5.3) or the Acceptance screen (Story 8.3), or the Assignee opens the details on the app (Story 7.2)
**Then** they see the Companions of the latest submission; when there is no one, this field is not shown

**Given** I am only a Companion of a Task
**When** I call `GET /api/v1/assignee/tasks` or `GET /api/v1/assignee/tasks/:id`
**Then** the Task is not in the list; calling the details returns 404

**Given** the app resends with the same `Idempotency-Key`
**Then** there is no second `evidence_companion` row

**Requirements:** FR-24; FR-29, FR-35, FR-42; NFR-4; AD-19, AD-25. Cut tier: Cut-4 (when cut, the submission form has no Companions field). Needs: Story 8.1, 8.3, 5.3, 7.2. Excludes: the On Hold notification for Companions (Story 12.9).

## Epic 9: Tracking and notifications

The Resident views the progress of their Reports, reads notifications in the Mini App and rates the result. The Task Assignee and the Ward Officer receive event notifications. The Ward Leader views every Group and Task of the ward, view only, and knows whether the Assignee has read, has handled and has replied to the citizen, and when the Environmental Company was notified. Every change has history.

This epic is built in two halves. Stories 9.1 to 9.3 are the Resident part, need only Epic 0 and Epic 2, and are built in wave 3. Story 9.4 onward needs the business epics, listed in the "Requirements" line of each story; Story 9.4 is built in wave 5. Inserting notification rows and writing history events happens in the story of each command in the other epics. This epic holds the notification type catalog, the wording, the screens, the push job, the history screen and the Ward Leader screens.

### Story 9.1: Notification wording mechanism per prefix

As the owner of a business epic,
I want a mechanism that builds Vietnamese wording at read time, shared by all notification types,
So that my command only inserts the type and ids, and the recipient reads a clear sentence on the right client.

**Acceptance Criteria:**

**Given** the notification type enum in `core/notification` (exists since Story 0.11)
**When** an epic owner adds an enum value for their command
**Then** that value comes with its own Java parameter type; the wording entry of that type is added by Story 9.3, 9.6 or 9.8, not by the story of the command
**And** there is no type for `ADMIN` or `WARD_LEADER`

**Given** a notification type
**When** a command inserts a row through `core/notification`
**Then** the parameters of that type are a dedicated Java type, containing only ids, codes, status values and counts
**And** the decline reason, return reason, withdraw reason, notes, person names, addresses and file keys are not in the row

**Given** the wording builder of the three prefixes `/resident`, `/assignee`, `/officer`
**When** a client reads a notification row
**Then** the Vietnamese title and content are built at read time, from the type, the parameters and the current data of the object provided by the owning module, through the row scope of that prefix
**And** the builder runs with sample data in a test, without needing the list endpoint or Task data

**Given** a notification row pointing to an object that is hidden or has gone outside the reader's scope
**When** the wording builder runs
**Then** the content is the generic sentence of that type, with no hidden field and no image URL
**And** the builder does not report an error

**Given** the test table of the mechanism
**When** a type already has a wording entry but the entry lacks a title or content, or a type sent to a Task Assignee already has an entry but lacks a fixed push title
**Then** the test fails
**And** a pull request that adds an enum value that the mobile app receives also raises the minimum app version in the same pull request

**Requirements:** FR-32, FR-33, FR-34 (the wording mechanism part); NFR-8; AD-1, AD-2, AD-10. Needs: Story 0.11. Done first in wave 3. Notification types are added to the enum in `core/notification`; the wording belongs to Epic 9: the `/resident` wording in Story 9.3, `/assignee` in Story 9.6, `/officer` in Story 9.8, and the full catalog is verified in Story 9.13. A type with no wording entry yet does not fail the test of this story; checking that every type has an entry happens only in Story 9.13. The report details screen that shows Closed content and the hazard label belongs to Epic 12.
**To decide:** FR-14 lets a Report be split from a Group that is Received or In Progress back to Submitted, but FR-32 does not say what the Submitter is told. The story reads it as: the enum has no type for this, and `REPORT_STATUS_CHANGED` does not accept `SUBMITTED`.

### Story 9.2: View the list and details of my reports

As a Resident,
I want to see the list of reports I have submitted and the progress of each one in the Mini App,
So that I know how far the ward has got without asking again.

**Acceptance Criteria:**

**Given** a Resident who has submitted three Reports
**When** they open the "Phản ánh của tôi" (My reports) screen on the Mini App (`GET /resident/reports`)
**Then** the list has exactly those three Reports, the newest first, each row has the Category, the current status and the submit time
**And** the list returns a `PageResult`
**And** a just-submitted Report shows Submitted

**Given** one of their own Reports
**When** they open the details (`GET /resident/reports/:id`)
**Then** they see the current status (which is the status of the Group containing the Report), the status change times in order, the description, the images they submitted and the location
**And** the times are read from the `history_event` of that Report and do not include the actor's name

**Given** my Report has been merged into a Group that has Reports from other Submitters
**When** I view the list and details
**Then** I only see my own Report, with the status of the Group
**And** the response has no image, description or identity of the other Submitters

**Given** the Group of the Report already has Tasks
**When** I view the details
**Then** the DTO of `/resident` has no field about the Task Assignee name, the Handling Unit or the Task content
**And** a test checks the output schema of `/resident` for this

**Given** the id of a Report submitted by someone else, or an id that does not exist
**When** calling `GET /resident/reports/:id`
**Then** the backend returns 404

**Given** the Category of an old Report has been hidden by the Admin
**When** I view the list and details
**Then** the Report still shows the correct Category name

**Given** a Resident who has not submitted any Report
**When** they open the "Phản ánh của tôi" screen
**Then** the Mini App shows an empty state with a link to the submit report screen

**Requirements:** FR-31; NFR-4, NFR-7; AD-2 (rules 5, 6), AD-9. Needs: Epic 2. The reject reason, the after-handling image and the "Phản ánh đang ẩn" (hidden Report) criterion are in Story 9.4, because they need the `rejectReport` command of Epic 4. Showing Closed and the hazard label belongs to Epic 12.

### Story 9.3: View the notification list in the Mini App

As a Resident,
I want to review every notification I received in the Mini App, see the unread count and open the related report,
So that I do not miss any change to the reports I submitted.

**Acceptance Criteria:**

**Given** a Resident who has notification rows in the `notification` table
**When** they open the "Thông báo" (Notifications) screen on the Mini App (`GET /resident/notifications`)
**Then** the list shows all of their notifications, the newest first, each item has the title, the content built per Story 9.1, the time and the read or unread mark
**And** the list returns a `PageResult`

**Given** a Resident who has unread notifications
**When** the Mini App opens or returns to the home screen
**Then** the Mini App calls `GET /resident/notifications/unread-count` and shows the unread count on the notification icon

**Given** an unread notification
**When** they tap that item
**Then** the Mini App calls `POST /resident/notifications/:id/read`, `readAt` is written once, and the unread count drops by one
**And** the Mini App opens the related Report details (Story 9.2)
**And** calling the mark command again on a read notification does not change `readAt` and does not report an error

**Given** the id of a notification sent to someone else
**When** calling `POST /resident/notifications/:id/read`
**Then** the backend returns 404
**And** `GET /resident/notifications` never returns another person's notification

**Given** the notification types sent to the Submitter: `REPORT_STATUS_CHANGED` (parameter `status` takes `RECEIVED`, `IN_PROGRESS`, `COMPLETED`, `REJECTED`, `CLOSED`), `SUPPLEMENT_REQUESTED`, `HAZARD_ADVISORY`, `HAZARD_ADVISORY_RETRACTED`
**When** `GET /resident/notifications` builds the wording
**Then** `REJECTED` includes the reject reason read from the Report; `COMPLETED` includes at least one signed after-handling image URL; `CLOSED` states "Ngoài thẩm quyền của phường" (Out of the ward's jurisdiction), the officer's note if any, and the city call center 1022
**And** `HAZARD_ADVISORY` states "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng" (There is hazardous waste, the ward is coordinating with the competent unit), the advice not to touch or clear it yourself, with the numbers 115 and 114
**And** the wording of `/resident` has no Task Assignee name, Handling Unit name or Task content
**And** an item of a type whose command owner epic is not done yet is checked when that epic is done

**Requirements:** FR-44, FR-32 (the Submitter's channel in v1; the `/resident` wording); NFR-6; AD-2, AD-10. Needs: Story 9.1, Story 9.2. Add the `readAt` column to `notification` if Story 0.11 does not have it; the mark-as-read function is in `core/notification`. The Submitter does not receive FCM push in v1; the recipient filter of the push job belongs to Story 0.11 and Story 9.7.

### Story 9.4: View the reject reason and the after-handling image

As a Resident,
I want to see the reason when a report is rejected and the site image after the report is handled,
So that I know the final result of the report I submitted.

**Acceptance Criteria:**

**Given** one of my Reports has been rejected by the Admin
**When** I view the list and details on the Mini App
**Then** the Report is at Rejected, with the reject reason and the reject time
**And** the Category and the Area are still shown

**Given** a hidden Report (Rejected, with `hiddenAt`)
**When** calling `GET /resident/reports` and `GET /resident/reports/:id`
**Then** the description, the exact coordinates, the address and the typed location are null, and the response has no image URL of that Report
**And** these fields are only read through the view of the table owner

**Given** a Report that is not rejected and has an image the Admin discarded
**When** I view the details
**Then** the discarded image is not in the response

**Given** the detail data of a Rejected Report has been purged
**When** the Submitter views the details
**Then** the reject reason, the Category, the Area and the times are still shown

**Given** the Group of the Report is Completed
**When** I view the details
**Then** I see at least one after-handling image, taken from the approved Evidence of the Lead Unit, through a signed URL
**And** I do not see the Handling Unit name, the Assignee name or the note of the Evidence

**Given** a Group at In Progress with Evidence submitted but not yet approved
**When** I view the details
**Then** there is no after-handling image

**Given** a Group of three Reports from three Submitters that is Completed
**When** each Submitter views their own Report
**Then** all three see the after-handling image
**And** no one sees the image or description of the other two Reports

**Given** a `REPORT_STATUS_CHANGED` notification with `COMPLETED` or `REJECTED` in the notification list (Story 9.3)
**When** the Submitter opens the list
**Then** the Completed item comes with the after-handling image, and the Rejected item comes with the reject reason

**Requirements:** FR-31, FR-32; AD-2 (rules 5, 6), AD-14, AD-15. Needs: Story 9.2, Story 9.3, Epic 4 (`rejectReport`, `decideFlaggedImage`), Epic 8 (approved Evidence). Build in wave 5, after Story 8.6; the reject reason part needs only Epic 4 and can be built earlier. The "purged" criterion can be fully verified when Epic 11 exists. The Hazard Closure image belongs to Epic 12.
**To decide:** FR-30 says the after-handling image is taken from the Evidence of the Lead Unit. The PRD does not say which image to take when the Group is Completed but the Lead Unit has no approved Evidence (for example the lead Task was withdrawn, and a Supporting Task was approved). The story reads it as: no image is shown in that case.

### Story 9.5: Record the first time the Submitter opens a report that has a result

As a development team member who measures the success criteria,
I want the system to record the first time the Submitter opens a report after it has a result,
So that the share of Submitters who know the result can be computed (SM-4).

**Acceptance Criteria:**

**Given** one of my Reports is at Completed and no view has been recorded yet
**When** the Mini App opens the details and calls `POST /resident/reports/:id/views` with a `viewId` generated by the client
**Then** the `view_log` table has one row: the Submitter view type, the Report id, the `viewId` and the time
**And** if this call fails, the details screen still shows normally

**Given** the view above has been recorded
**When** the Mini App resends the same `viewId`, or reopens the Report with a new `viewId`
**Then** `view_log` still has only one row of this type for that Report
**And** the backend returns success

**Given** a Report at Submitted, Received, In Progress or Rejected
**When** calling `POST /resident/reports/:id/views`
**Then** the backend returns 409 with code `INVALID_STATE` and writes no row
**And** the Mini App does not call this route in those statuses

**Given** a Report at Closed
**When** the Submitter opens the details for the first time
**Then** the view is recorded as with Completed

**Given** the id of a Report submitted by someone else
**When** calling `POST /resident/reports/:id/views`
**Then** the backend returns 404

**Given** `GET /resident/reports/:id`
**When** the Submitter opens the details
**Then** the GET does not write `view_log`; writing only happens at the POST

**Requirements:** the "first time the Submitter opens a report" part of FR-38 (SM-4), assigned to Epic 9 by the FR Coverage Map; FR-31; AD-3 (rules 2, 3), AD-9, AD-25 (uses `assertGroupState`). Needs: Story 9.2, Epic 8 (Completed); Epic 12 for the Closed case. The `view_log` table is written by `modules/insights`, so this route is in `modules/insights`. Extends the `view_log` of Story 4.2: add a view type column (Admin or Submitter), and allow the Admin account column to be empty.

### Story 9.6: View the notification list on the mobile app

As a Task Assignee,
I want to review every Task notification in the mobile app, see the unread count and open the related Task,
So that I do not miss work when the push notification does not arrive.

**Acceptance Criteria:**

**Given** a Task Assignee who is the Assignee of two Tasks
**When** they open the "Thông báo" (Notifications) screen on the mobile app (`GET /assignee/notifications`)
**Then** the list shows the notifications of both Tasks, the newest first, each item has the title, the content built per Story 9.1, the time and the read or unread mark
**And** the list returns a `PageResult`

**Given** the notifications `TASK_RETURNED`, `TASK_CANCELLED` and `TASK_DECLINE_REVIEWED`
**When** viewing the list
**Then** the returned item and the withdrawn item come with the reason read from the Task; the review result item states whether the decline reason was accepted or not
**And** `TASK_ON_HOLD` states to stop handling, not to touch the waste, and to leave the site; if the Task belongs to the Pilot Domain, it adds the sentence "Gọi ngay cho đơn vị đang dọn để dừng lại" (Call the unit that is cleaning now to stop it) (this sentence is Core and needs no phone number; Story 9.15 adds the number)
**And** the remaining types for the Task Assignee (`TASK_ASSIGNED`, `TASK_DUE_SOON`, `TASK_DEADLINE_CHANGED`, `TASK_UNREAD_REMINDER`, `TASK_RESUMED`) have a title and content in the `/assignee` prefix

**Given** there are unread notifications
**When** the app opens or returns to the foreground
**Then** the app calls `GET /assignee/notifications/unread-count` and shows the unread count

**Given** an unread notification about a Task that has no Read milestone
**When** it is marked as read with `POST /assignee/notifications/:id/read`
**Then** the `readAt` of the notification is written
**And** the Read milestone of the Task stays empty

**Given** an item in the list
**When** they tap that item
**Then** the app opens the related Task details screen directly and marks the notification as read

**Given** the id of a notification sent to someone else
**When** calling `POST /assignee/notifications/:id/read`
**Then** the backend returns 404

**Given** the backend returns a notification type that the installed app version does not know
**When** the app displays the list
**Then** that item is shown with the wording built by the server, the type is treated as `UNKNOWN`, and the app does not error

**Requirements:** FR-44, FR-33 (the `/assignee` wording); NFR-6; AD-1, AD-2, AD-10, AD-20. Needs: Story 9.1, Epic 6 (Tasks), Epic 7 (the Task details screen).

### Story 9.7: Receive a push notification and open the Task directly

As a Task Assignee,
I want to receive a push notification on my phone and tap it to go to the right Task,
So that I know about new and urgent work as soon as I am at the site.

**Acceptance Criteria:**

**Given** a new notification row whose recipient is a `TASK_ASSIGNEE` and that person has a `device_token`
**When** the push notification job runs
**Then** the device receives an FCM notification whose payload contains only the notification id, the type, the Task id and a fixed title per type
**And** the payload has no description, address, reason or person name

**Given** a notification row whose recipient is a `RESIDENT` or `WARD_OFFICER`
**When** the push job runs
**Then** the job does not call FCM for that row

**Given** a notification row of type `TASK_ON_HOLD`
**When** the push job sends
**Then** the notification uses the FCM high priority and the fixed safety title "Dừng xử lý, không tiếp xúc chất thải, rời hiện trường" (Stop handling, do not touch the waste, leave the site)
**And** the other types use normal priority

**Given** a push notification has reached the device
**When** the Task Assignee taps the notification while the app is open, running in the background, or closed
**Then** the app opens the related Task details screen directly
**And** if there is no session yet, the app takes them to login and then opens that Task

**Given** FCM fails or does not reach the device
**When** the push job runs
**Then** `pushedAt` stays empty and the row is retried on the next run
**And** the notification is still in the list of Story 9.6
**And** if a notification reaches the device twice, the app drops the duplicate by notification id

**Given** the recipient has no `device_token`
**When** the push job runs
**Then** the job does not call FCM, and the notification is still in the in-app list

**Given** a push notification has reached the device but the Assignee has not opened the Task details
**When** viewing the Read milestone of the Task
**Then** the Read milestone is still empty

**Requirements:** FR-33 (open directly to the Task, high priority at On Hold); NFR-6, NFR-8; AD-10 (rules 4, 5), AD-13, AD-20. Needs: Story 9.6, Story 0.11, Story 0.14. The mechanism that writes `pushedAt` belongs to Story 0.11; this story completes the payload, the open-to-Task behavior and the rule that only `TASK_ASSIGNEE` is pushed. The `TASK_ON_HOLD` type is inserted by the command of Epic 12; here the story only sets up the push configuration for that type.

### Story 9.8: View notifications on the web and the needs-action section

As a Ward Officer,
I want to see notifications about the Groups I own on the web, with the unread count and a separate section for work waiting for me,
So that I know which work needs doing now without checking each Group.

**Acceptance Criteria:**

**Given** a Ward Officer who has notifications
**When** they open the notification area on the web (`GET /officer/notifications`)
**Then** the list shows their notifications, the newest first, with wording built per Story 9.1, returning a `PageResult`
**And** the notification icon shows the unread count from `GET /officer/notifications/unread-count`, refreshed when the page opens and periodically (default 60 seconds, set in a setting)
**And** the system sends no email or SMS

**Given** an unread notification
**When** they tap that item
**Then** the web calls `POST /officer/notifications/:id/read` and opens the related Report Group or Task

**Given** a `TASK_DECLINED` notification whose Task is still at Declined and not reviewed
**When** the Owner Officer opens the notification area, including after marking it as read
**Then** that item stays in the "Cần xử lý" (Needs action) section
**And** after the decline reason is reviewed (accepted or not accepted), that item leaves the "Cần xử lý" section

**Given** a `TASK_OVERDUE` notification whose Task is still an overdue Task
**When** the Owner Officer opens the notification area, including after marking it as read
**Then** that item stays in the "Cần xử lý" section
**And** that item leaves the "Cần xử lý" section when the Task is no longer overdue: the Deadline is changed to the future, Evidence is submitted, the Task is withdrawn or moves to On Hold

**Given** the id of a notification sent to someone else
**When** calling `POST /officer/notifications/:id/read`
**Then** the backend returns 404

**Given** an `EXTERNAL_TASK_OVERDUE` notification whose Task in off-system coordination still has no result
**When** the Owner Officer opens the notification area, including after marking it as read
**Then** that item stays in the "Cần xử lý" section
**And** that item leaves the "Cần xử lý" section when the Ward Officer records the result or the Task is withdrawn

**Given** a Group that the Admin has transferred to another Ward Officer
**When** the former Owner Officer opens the notification area
**Then** the old notifications about that Group show only the generic sentence, with no Group details
**And** no item of that Group remains in the former officer's "Cần xử lý" section
**And** the new Owner Officer sees in the "Cần xử lý" section every pending item of that Group, even though the original notifications were sent to the former officer
**And** the "Cần xử lý" section is a query by the current `ownerOfficer` (AD-10 rule 7)

**Given** a `WARD_LEADER` account
**When** calling `GET /officer/notifications` or `GET /officer/notifications/unread-count`
**Then** the backend returns 403
**And** the web does not show the notification icon for the Ward Leader

**Given** an `ADMIN` account
**When** they open the web
**Then** the web does not show the notification icon
**And** a route-listing test confirms there is no notification route under `/admin`

**Requirements:** FR-34 (the `/officer` wording); NFR-6; AD-2 (rule 2), AD-3 (rule 4), AD-10 (rule 7). Needs: Story 9.1, Epic 4 (transfer a Group), Epic 6, Epic 7 (decline a Task); Epic 11 for `TASK_OVERDUE`; Epic 12 for `EXTERNAL_TASK_OVERDUE`; the settings-edit story of Epic 1 (refresh period). The number of Groups at Submitted in the Queue on the Admin menu belongs to Story 4.1 (decision 53). Red Alert belongs to Epic 12.
**To decide:** FR-34 says the notifications for a declined Task and an overdue Task are "shown until handled" but does not define "handled". The story reads it per AD-10: the item stays shown as long as the Task is still at Declined and not reviewed, or is still an overdue Task.

### Story 9.9: View the history of a Report Group

As an Admin, Owner Officer or Ward Leader,
I want to view the full history of a Report Group, with the actor and the time,
So that I can trace who did what and when.

**Acceptance Criteria:**

**Given** a Report Group that has gone through many changes
**When** the Owner Officer opens the "Lịch sử" (History) section in the Group details on the web (`GET /officer/groups/:id/history`)
**Then** the list shows each event in time order: the change type in Vietnamese, the actor (name and role, "Hệ thống" (System) or "AI"), the time, and the before and after values when there are any
**And** the list returns a `PageResult`

**Given** an Admin or a Ward Leader
**When** the Admin calls `GET /admin/groups/:id/history` and the Ward Leader calls `GET /officer/groups/:id/history`, for any Group of the ward
**Then** both see the same event list as the Owner Officer of that Group

**Given** the change types listed in FR-35
**When** the test table of the history screen runs
**Then** each of the following types has a Vietnamese label: Report status, Task status, Final Priority, Deadline, ownership, Merge Proposal and the Admin's decision, split, merge, Routing Suggestion and the Ward Officer's decision, closing a Group as out of jurisdiction, Hazard Flag status with its source, Hazard Closure, Read milestone, Evidence submission, Citizen-Replied milestone, revealing hidden data
**And** the test fails when a `CASE` scope event type has no label

**Given** a Group formed by merging two Groups
**When** viewing the history of the target Group
**Then** the history includes the events before the merge of the Reports that were merged in

**Given** a `WARD_OFFICER` who is not the Owner Officer of the Group
**When** calling `GET /officer/groups/:id/history`
**Then** the backend returns 404
**And** there is no history route under `/resident` and `/assignee`

**Given** a Group that has a hidden Report
**When** viewing the history
**Then** the response has no description, exact coordinates, address, typed location, phone number or Submitter name

**Given** the history screen and the API
**When** trying to edit or delete an event
**Then** the interface has no edit or delete button, even for the Admin
**And** a route-listing test confirms there is no PUT, PATCH or DELETE route for the history

**Given** a Group that is Completed
**When** using only the history events of the Group
**Then** the time from submission to Completed and from Received to Completed can be computed
**And** a test checks this

**Requirements:** FR-35; NFR-4; AD-2, AD-9. Needs: Epic 4 (the Admin's Group details), Epic 5 (the Ward Officer's Group details). Events are written by the commands of the other epics; the label of each type can be verified when the epic that writes that type is done.

### Story 9.10: View the three Assignee tracking milestones and filter by milestone

As a Ward Officer, Admin or Ward Leader,
I want to see when each Task was read and handled, and when the Group replied to the citizen,
So that I know which Assignee the work is slow at.

**Acceptance Criteria:**

**Given** a Task of a Handling Unit in in-system mode
**When** viewing the Task list and the Group details on the web
**Then** the Task row shows the Read milestone with its time, taken from `task.readAt`
**And** a Task that has no milestone shows "chưa đọc" (unread)

**Given** a Task that has submitted Evidence
**When** the Task is at Submitted or Approved
**Then** the Task row shows the Handled milestone as the time of the latest Evidence submission
**And** when the Task is in another status, including Returned, On Hold and Cancelled, the row shows "chưa xử lý" (not handled)
**And** this milestone is computed at read time, not stored as a column

**Given** a Task that submits Evidence, is returned, then resubmits
**When** viewing the Task row after each step
**Then** one sees in turn the first submit time, "chưa xử lý", then the second submit time

**Given** a Group that is Completed or Closed
**When** viewing the Group details
**Then** the Citizen-Replied milestone shows with its time, taken from `group.citizenAnsweredAt`, in the Group details and on the Task row of the Lead Unit if the Group has that Task
**And** a Group that is not yet Completed or Closed has no such milestone

**Given** the Task list on the web
**When** filtering by "chưa đọc", "chưa xử lý", Handling Unit, Assignee, alone or combined
**Then** the list only keeps the Tasks matching every chosen condition

**Given** an `ADMIN`
**When** they call `GET /admin/tasks`
**Then** the view-only list has every Task of the ward, with the same milestone columns and filters as `GET /officer/tasks`
**And** a `WARD_OFFICER` or `WARD_LEADER` calling `GET /admin/tasks` receives 403

**Given** the DTO of `/assignee`
**When** a Task Assignee views their own Task and the list of other Units in the same Group
**Then** the response has no Read milestone or Handled milestone of a Task belonging to someone else

**Given** a Task in off-system coordination
**When** viewing the Task row
**Then** the row has no Read milestone and no Handled milestone; the times "đã báo" (notified) and "đã ghi kết quả" (result recorded) show in the same place

**Given** the screens and API of the milestones
**When** trying to edit a milestone
**Then** there is no button and no route that can edit a milestone

**Requirements:** FR-62; FR-22 (the milestone columns and the two filters "chưa đọc", "chưa xử lý" in the Ward Officer's Task list); NFR-4; AD-2 (rules 8, 9), AD-20. Needs: Epic 5 (the Task list and Group details of FR-22; this story adds the milestone columns and the two filters to them), Epic 6, Epic 7 (`markTaskRead` writes the Read milestone), Epic 8 (Evidence; `settleGroup` writes the Citizen-Replied milestone); Epic 12 for Tasks in off-system coordination. The "quá hạn đọc" (read overdue) label belongs to Epic 11. The Ward Officer's scope on `GET /officer/tasks` is in Story 5.3; the Ward Leader's scope is in Story 9.11.
**To decide:** The PRD does not say whether the "chưa đọc" and "chưa xử lý" filters include closed Tasks and Tasks in off-system coordination. The story reads it as: filter exactly by the milestone definition, so closed Tasks are included; Tasks in off-system coordination are not included because they do not have these two milestones.

### Story 9.11: Ward Leader views the Queue, Report Groups and Tasks of the whole ward

As a Ward Leader,
I want to view every Report Group and every Task of the ward on the web in view-only mode,
So that I grasp the slow work before the briefing without being able to change data by accident.

**Acceptance Criteria:**

**Given** a `WARD_LEADER` account logged in to the web
**When** they open the web
**Then** the menu has Queue, Report Groups and Tasks
**And** the menu has no account management, catalog, Handling Unit, rule table or configuration

**Given** the Queue has Groups
**When** the Ward Leader opens the Queue (`GET /officer/queue`)
**Then** they see the same content, the same sort order and the same filters as the Admin's Queue (FR-13)
**And** the route returns the DTO of the `/officer` prefix, the read query is taken from `modules/intake`

**Given** the route `GET /officer/queue`
**When** a `WARD_OFFICER` or an `ADMIN` calls it
**Then** the backend returns 403

**Given** Groups in every status, belonging to many Owner Officers, many Domains and many Handling Units
**When** the Ward Leader calls the routes of the Group list, the Group details, the Report details, the Task list (Story 5.1, 5.3) and the history (Story 9.9)
**Then** this story adds the `WARD_LEADER` scope to those same routes, and a test confirms the Ward Leader sees everything, not limited by Owner Officer, Domain or Handling Unit
**And** sees the tracking milestones of Story 9.10

**Given** a test that lists every non-GET and non-HEAD route under `/officer` and every route under `/admin`
**When** each route is called with a `WARD_LEADER` account
**Then** every route returns 403, including receive, reject, grouping, split, set Final Priority, assign, withdraw, Acceptance, close a Group, confirm or remove a Hazard Flag, edit the catalog and the configuration
**And** the Ward Leader can still change their own password and profile through `/auth` and `/me`

**Given** the Ward Leader opens the Queue, the Group details, the Report details and the Task details
**When** viewing the interface
**Then** no screen has an action button that changes data

**Given** the web layout of the Ward Leader
**When** opening any page
**Then** there is no notification icon and list
**And** there is no Red Alert banner area, and the web does not call the endpoint of that banner

**Given** a hidden Rejected Report and a discarded image
**When** the Ward Leader opens the details
**Then** the description, the exact coordinates, the address and the typed location are null and there is no URL for the hidden image; the Category, the Area, the reject reason and the times are still shown
**And** the interface has no button to reveal hidden data, and the reveal hidden data command returns 403 for the Ward Leader

**Given** the CSV export function
**When** the Ward Leader opens the web or calls the export command
**Then** the interface has no CSV export item, and the export command returns 403

**Given** a Ward Leader viewing session through all the screens above
**When** the DB is checked after that session
**Then** there is no new row in `history_event` and `view_log`, and no Task changes its Read milestone
**And** the POST routes that record views return 403 for `WARD_LEADER`

**Requirements:** FR-61; NFR-4; AD-2 (rule 8), AD-3, AD-4 (rule 1), AD-15 (rule 2). Needs: Epic 1 (the Ward Leader account), Epic 4 (the Queue and `modules/intake`), Epic 5, Epic 6, Story 9.8, Story 9.9, Story 9.10; Epic 12 (pinning Groups with a Flag at the top of the Queue: Story 12.13; filtering the Queue by suggested Lead Unit: Story 12.3) for the "same filters" part of the Queue. The read-only guard exists since Story 0.7. The criteria for revealing hidden data and CSV export can be fully verified when Epic 11 and Epic 10 exist. The hotspot map, dashboard and statistics for the Ward Leader belong to Epic 10.
**To decide:** the route `GET /officer/queue` open only to `WARD_LEADER` is an assumption of the architecture (the decisions file, decision 35), not yet reviewed by the team. The alternative is to let `WARD_LEADER` call GET under `/admin`. The story follows the architecture.

### Story 9.12: Ward Leader views the Hazard Group list

As a Ward Leader,
I want to view the list of Hazard Groups of the whole ward in view-only mode,
So that I know which sites show signs of hazardous waste.

**Acceptance Criteria:**

**Given** the ward has Groups carrying a Hazard Flag at Pending and Confirmed
**When** the Ward Leader opens the Hazard Group list screen on the web
**Then** the web calls `GET /officer/hazard-groups` of Story 12.13 and shows exactly the ward-wide list that route returns
**And** the screen has an entry in the Ward Leader menu

**Given** the Ward Leader opens a Group from the list
**When** viewing the Group details
**Then** there is no button to confirm, remove the Flag or record Hazard Closure
**And** those commands return 403 for `WARD_LEADER`

**Given** the ward has a Hazard Flag at Pending
**When** the Ward Leader opens any page on the web
**Then** the web does not show the Red Alert banner, does not fire a browser notification and does not play a sound

**Requirements:** FR-61 (the Hazard Group list and Red Alert part); AD-2 (rule 8), AD-3 (rule 4). Needs: Story 9.11, Story 12.13 (the Hazard Group list query and route, scoped by role), Epic 12 (the Red Alert banner).

### Story 9.13: Verify the notification catalog per event

As the keeper of the notification catalog,
I want a test suite that confirms each event in FR-32, FR-33 and FR-34 inserts the right type for the right person,
So that no event is missed or sent to the wrong person when the epics are put together.

**Acceptance Criteria:**

**Given** a Group of three Reports from three Submitters
**When** the Group moves in turn to Received (`receiveGroup`), In Progress (`acceptTask`) and Completed (`approveTask`)
**Then** after each change, each Submitter has exactly one `REPORT_STATUS_CHANGED` row with the corresponding status
**And** when the second Task of the Group is accepted, returned or withdrawn and the Group status does not change, no Submitter gets a new row

**Given** the remaining commands that change the Report status
**When** running `rejectReport`, confirming a Merge Proposal or merging a Submitted Group into a Group that is already Received or In Progress, `closeOutOfJurisdiction`, `reviewDecline` not accepted (the Group goes to In Progress), `recordExternalNotified` (the Group goes to In Progress), `confirmHazard` on a Group that is Received (goes to In Progress), `closeHazard` with the conclusion "site clean" (the Group goes to Completed)
**Then** the Submitter of the rejected Report has one row with `REJECTED`, the other Submitters in the Group do not
**And** the Submitter of the merged Report has one row carrying the status of the target Group
**And** every Submitter of the closed Group has one row with `CLOSED`
**And** with `reviewDecline`, `recordExternalNotified` and `confirmHazard` on a Received Group, each Submitter has one row with `IN_PROGRESS`; with `closeHazard`, one row with `COMPLETED`

**Given** the Admin confirms a Hazard Flag on a Group at Submitted (the Group goes through Submitted, Received, In Progress in one command)
**When** the command finishes
**Then** each Submitter has one `REPORT_STATUS_CHANGED` row carrying the final status `IN_PROGRESS` and one `HAZARD_ADVISORY` row, with no `RECEIVED` row
**And** each Submitter does not have two rows of the same type from this command (AD-10)

**Given** all the commands above that change the Report status have run
**When** the `status` values of `REPORT_STATUS_CHANGED` are checked
**Then** each of the values `RECEIVED`, `IN_PROGRESS`, `COMPLETED`, `REJECTED`, `CLOSED` is inserted by at least one command

**Given** a Supplement Request and a Hazard Flag
**When** the Ward Officer sends a Supplement Request; the Flag moves to Confirmed; a Report is merged into a Group that has a Confirmed Flag; a Confirmed Flag is removed
**Then** in turn: only the Submitter of that Report has `SUPPLEMENT_REQUESTED`; every Submitter has `HAZARD_ADVISORY`; the Submitter of the merged Report has `HAZARD_ADVISORY`; the Submitters who were warned have `HAZARD_ADVISORY_RETRACTED`
**And** no Submitter has a new row when the Flag is at Pending or when a Pending Flag is removed

**Given** a Task with an Assignee, whose latest Evidence submission records two Companions (Story 8.8)
**When** running `assignTask`, `reviewDecline` (both results), `returnTask`, `changeDeadline`, `cancelTask`, the due-soon reminder, moving to On Hold, returning after the Flag is removed
**Then** the Assignee has exactly one row of the corresponding type for each command: `TASK_ASSIGNED`, `TASK_DECLINE_REVIEWED`, `TASK_RETURNED`, `TASK_DEADLINE_CHANGED`, `TASK_CANCELLED`, `TASK_DUE_SOON`, `TASK_ON_HOLD`, `TASK_RESUMED`
**And** each Companion has only `TASK_ON_HOLD_COMPANION`, one row when the Task moves to On Hold; no row of any other type
**And** the unread reminder inserts `TASK_UNREAD_REMINDER` only for the Assignee
**And** a Task withdrawn automatically when a Flag is confirmed also inserts `TASK_CANCELLED`

**Given** a Group that has an Owner Officer
**When** running `receiveGroup`, `transferOwner`, `submitEvidence`, `declineTask`, the overdue report, the Submitter replying to a Supplement Request, the report of an overdue Task in off-system coordination, the Admin locking a Task Assignee who still has open Tasks
**Then** the Owner Officer has exactly one row of the corresponding type: `GROUP_ASSIGNED`, `EVIDENCE_SUBMITTED`, `TASK_DECLINED`, `TASK_OVERDUE`, `SUPPLEMENT_ANSWERED`, `EXTERNAL_TASK_OVERDUE`, `ASSIGNEE_LOCKED`
**And** with `transferOwner`, the new Owner Officer has `GROUP_ASSIGNED` and the former Owner Officer has `GROUP_REASSIGNED_AWAY`

**Given** all the commands above have run
**When** the `notification` table is checked
**Then** no row has a recipient that is `ADMIN` or `WARD_LEADER`
**And** every row can be built into wording through the endpoint of the recipient's prefix
**And** the test fails if any enum value is not inserted by some command in the test suite

**Requirements:** FR-32, FR-33, FR-34; NFR-6; AD-10. Needs: Story 9.1, Story 9.3, Story 9.6, Story 9.8, Epic 1 (FR-3), Epic 4, Epic 5, Epic 6, Epic 7, Epic 8, Epic 11, Epic 12. Done in wave 6. This story does not rewrite the notification insertion; any test that fails is fixed in the story of the corresponding command. Add the wording for any type still missing in the three list screens.
**To decide:** FR-52 can be read as the Submitter receiving three notifications (Received, In Progress, Confirmed Flag) when the Admin confirms the Flag on a Submitted Group. The story reads it as: two notifications (final status In Progress and the Confirmed Flag), following AD-10.

### Story 9.14: Rate the handling result

As a Submitter,
I want to rate the handling result of my report from 1 to 5 stars in the Mini App,
So that the ward knows how satisfied I am.

**Acceptance Criteria:**

**Given** one of my Reports is at Completed and has no rating yet
**When** I choose a number of stars and submit (`POST /resident/reports/:id/rating` with `stars`)
**Then** the `rating` table has one row with the Report id, the number of stars and the time
**And** the Report details show the number of stars I gave, and the rating button is gone

**Given** the `stars` value is not an integer from 1 to 5
**When** submitting the rating
**Then** the backend returns 400 with `fields`

**Given** the Report already has a rating
**When** submitting a rating a second time
**Then** the backend returns 409 with code `ALREADY_EXISTS`, thanks to the unique index of one rating per Report
**And** there is no route to edit or delete a rating

**Given** a Report at Submitted, Received, In Progress, Rejected or Closed
**When** submitting a rating
**Then** the backend returns 409 with code `INVALID_STATE`
**And** the Mini App does not show the rating section in those statuses

**Given** the id of a Report submitted by someone else
**When** calling `POST /resident/reports/:id/rating`
**Then** the backend returns 404

**Given** a Group of three Reports from three Submitters that is Completed
**When** all three Submitters rate, or some do not rate
**Then** each Submitter can rate exactly once for their own Report
**And** a person who does not rate is not blocked and not reminded

**Given** a Submitter gives 1 star
**When** the rating is saved
**Then** the Report stays at Completed, no new Task is created and no notification is inserted

**Given** a Group that has ratings
**When** the Owner Officer opens the Group details on the web
**Then** they see the number of stars of each Report that has been rated
**And** a Ward Officer who does not own that Group receives 404

**Requirements:** FR-45; AD-2, AD-8, AD-25 (uses `assertGroupState`). Cut tier: Cut-5. Needs: Story 9.2, Epic 8 (Completed), Epic 5 (the Ward Officer's Group details). Creates the `rating` table (unique Report id, number of stars, time); the table is written by `modules/tracking`. The average score in the statistics belongs to Epic 10 (FR-37).

### Story 9.15: Call the Environmental Company and record the notified milestone on the mobile app

As the Assignee of a waste cleanup Task,
I want to call the Environmental Company straight from the app and record when I notified them,
So that the Admin can track progress without me noting the time myself.

**Acceptance Criteria:**

**Given** the enum of `core/settings`
**Then** there is the key `ENV_COMPANY_PHONE`, of phone number type, empty by default; the Admin edits it on the screen of Story 1.13
**And** the `/config` projection for `TASK_ASSIGNEE` has this number, or `null` when it is empty

**Given** a Task of mine at Accepted or Returned, in a Group of the Pilot Domain, and the configuration has a number
**When** I open the details on the app
**Then** there is the button "Gọi Công ty môi trường" (Call the Environmental Company); pressing it makes the app open the dialer through `tel:`
**And** the app does not request the phone call permission and does not call the backend

**Given** I have just pressed call
**When** the app returns to the foreground
**Then** the app asks "Đã báo được chưa?" (Have you notified them?)
**And** choosing "Đã báo" (Notified): the app opens the milestone form with the channel "gọi điện" (phone call) prefilled
**And** choosing "Chưa" (Not yet): the app closes the dialog and records nothing

**Given** a Task as above, even when the configuration has no number
**When** I press "Ghi đã báo" (Record notified), choose the channel (phone call, in person, written document), optionally add a note, then save
**Then** the app calls `POST /api/v1/assignee/tasks/:id/env-company-notices`
**And** `modules/tracking` writes one `env_company_notice` row: the time taken from the server clock, the channel, the note, the person who recorded it
**And** there is one history event; nobody receives a notification

**Given** the Task already has one record
**When** I record again
**Then** there is one more new row; the details on the app show the latest one; there is no route to edit or delete

**Given** the Task is not at Accepted or Returned
**When** the command is called
**Then** the backend returns 409 `INVALID_STATE`; the app does not show the two buttons
**And** for a Task in another Domain, the backend returns 409 `NOT_APPLICABLE`
**And** a caller who is not the Assignee (including a Companion) receives 404
**And** a wrong channel or a note that is too long receives 400 with `fields`

**Given** the configuration has a number and the Task belongs to the Pilot Domain
**When** the system builds the `TASK_ON_HOLD` content (Story 9.6)
**Then** the sentence "Gọi ngay cho đơn vị đang dọn để dừng lại" (Call the unit that is cleaning now to stop it) includes that number

**Requirements:** FR-64; FR-33, FR-35, FR-62; NFR-4; AD-2, AD-16, AD-20, AD-25 (uses `assertTaskState`). Cut tier: Cut-4. Needs: Story 1.13, 7.2, 7.5, 8.5. Excludes: display on the web (Story 9.16); the call button on the On Hold red band (Story 12.10).

### Story 9.16: View the Environmental Company notified milestone on the web

As an Admin, a Ward Officer or a Ward Leader,
I want to see when the Assignee notified the Environmental Company,
So that I can track waste cleanup progress without calling to ask.

**Acceptance Criteria:**

**Given** a Task with an Assignee, in a Group of the Pilot Domain
**When** viewing the Task list and the Group details on the web (Story 9.10)
**Then** next to the Read milestone and the Handled milestone there is the item "Đã báo Công ty môi trường" (Environmental Company notified), with the time, channel and note of the latest record
**And** when there is no record yet, the item shows "—"

**Given** a Task in another Domain, or an off-system coordination Task
**Then** this item is not shown

**Given** the routes `/officer/tasks`, `/admin/tasks` and the Ward Leader's route
**Then** this item uses the same viewing scope as Story 9.10 and 9.11
**And** there is no filter by this item and no edit button; every record is in the history (Story 9.9)

**Requirements:** FR-64, FR-62; NFR-4; AD-2, AD-20. Cut tier: Cut-4. Needs: Story 9.10, 9.11, 9.15.

## Epic 10: Hotspot map, dashboard and statistics

The Admin and the Ward Leader view the ward-wide situation on the map and the dashboard; the Ward Officer views the part they own. The Admin exports the figures for measuring the success criteria to CSV.

This epic has three separate story groups. Stories 10.1 to 10.3 are FR-38 (core, not cut). Stories 10.4 to 10.7 are FR-37 (cut step 3). Stories 10.8 and 10.9 are FR-36 (cut step 1). FR-38 stories do not depend on FR-36 or FR-37 stories. Every figure is a query of `modules/insights` on the current tables and `history_event`; no counters are stored.

### Story 10.1: Export SM-1 and SM-2 data to CSV

As an Admin,
I want to export the data on Queue review effort and on Grouping to a CSV file,
So that the project team computes SM-1 and SM-2 outside the system.

**Acceptance Criteria:**

**Given** an Admin on the "Xuất số liệu" ("Export data") screen on the web
**When** they select a data set and click export (`POST /admin/exports` with the data set name)
**Then** the browser downloads a UTF-8 encoded CSV file with a column header row
**And** the system records a history event with the Admin who acted, the data set name and the time
**And** an unknown data set name returns 400

**Given** the export command
**When** a `WARD_OFFICER` or a `WARD_LEADER` calls `POST /admin/exports`
**Then** the backend returns 403
**And** a test that lists routes confirms there is no export route under `/officer`, and no GET route returns an export file

**Given** a Group of three Reports where the Admin opened the details of two Reports and then received the Group
**When** the SM-1 data set is exported
**Then** the file has two rows for that Group, one row per opening: Group id, Report id, Admin id, open time, close time, decision (receive or reject) and decision time
**And** an opening with no close leaves the close time column empty
**And** only openings before the Group is received or the Report is rejected are included

**Given** the Merge Proposals from the AI and the Admin's decisions
**When** the SM-2 data set is exported
**Then** the Merge Proposal file has one row per proposal: proposal id, Report id, target Group id, AI creation time, outcome (confirmed, dismissed, cancelled as invalid, undecided) and decision time
**And** the final Group file has one row per Report with its current Group id, after every confirm, dismiss, split and merge

**Given** a Report that the AI proposes to group into Group A, the Admin dismisses, and then the Admin merges by hand into Group B
**When** the SM-2 data set is exported
**Then** the Merge Proposal file records the proposal into Group A with the outcome "bác" ("dismissed")
**And** the final Group file records that Report as belonging to Group B

**Given** data that has a hidden Rejected Report and a Report whose detail data has been purged
**When** any data set is exported
**Then** the file has no description, exact coordinates, address, typed location, file key, image URL, full name or phone number
**And** those Reports still have rows with id, Category, Area and the times

**Requirements:** FR-38 (SM-1, SM-2); NFR-4; AD-3 (rules 3, 4), AD-4, AD-9, AD-15 (rule 9). Needs: Epic 3 (Merge Proposal), Epic 4 (the Admin's `view_log`; merge, split and merge decisions). Does not depend on FR-36 and FR-37 stories.
**To decide:** the architecture writes the CSV export "with history" but does not say which of the three `history_event` scopes (`CASE`, `CONFIG`, `ACCOUNT`) the export event belongs to. The story uses `CONFIG`.

### Story 10.2: Export SM-3, SM-4 and history data to CSV

As an Admin,
I want to export the data on on-time Tasks, on the Submitter opening the result, and the full history,
So that the project team computes SM-3, SM-4 and SM-R4.

**Acceptance Criteria:**

**Given** a Task that submits Evidence twice, the first returned and the second approved
**When** the SM-3 data set is exported
**Then** the file has one row for that Task: Task id, Group id, Handling Unit code, assign time, Deadline, time of the approved Evidence submission (the second) and approval time
**And** the file only includes Approved Tasks of Handling Units in in-system mode

**Given** Reports at Completed and at Closed, some opened by the Submitter and some not
**When** the SM-4 data set is exported
**Then** the file has one row per Report: Report id, Group id, status (Completed or Closed), the time it moved to that status and the time the Submitter first opened it
**And** a Report not yet opened leaves the open time column empty
**And** the file lets one compute the open rate within 7 days, with Completed and Closed separated

**Given** the `CASE` scope events in `history_event`
**When** the history data set is exported
**Then** the file has one row per event: event id, type, time, actor type (role, `SYSTEM` or `AI`), actor id, Group id, Report ids and payload
**And** the payload only has ids, codes and status values

**Given** a Group that has Completed
**When** only the history file is used
**Then** the time from submission to Completed and from Received to Completed of that Group can be computed
**And** there is a test that compares the result computed from the file with sample data

**Given** the three data sets of this story
**When** `WARD_OFFICER` or `WARD_LEADER` calls the export command, or the Admin exports successfully
**Then** the permission and the history event recording are the same as Story 10.1
**And** no file has hidden or purged content

**Requirements:** FR-38 (SM-3, SM-4, SM-R4), FR-35; AD-9, AD-15 (rule 9). Needs: Story 10.1, Epic 6, Epic 8 (Evidence and Acceptance), Story 9.5 (the Submitter's opening); Epic 12 for Closed Reports. Off-system coordination Tasks have no Evidence, so they are not in the SM-3 file.

### Story 10.3: Export SM-R6, SM-R5 and SM-C5 data to CSV

As an Admin,
I want to export the data on Routing Suggestions and on Hazard Flags,
So that the project team computes SM-R6 and SM-C5, and cross-checks SM-R5 when there is a pilot.

**Acceptance Criteria:**

**Given** a Group with a Routing Suggestion of Lead Unit A and Supporting Units B and C; the Ward Officer drops C, adds D and then assigns
**When** the SM-R6 data set is exported
**Then** the Suggestion file has three rows for that Group: A (lead), B and C (supporting), with the rule set version
**And** the final Unit file has three rows: A, B and D, each row recording the role of lead or supporting, taken from the Tasks created
**And** no file has a column for the reason of the suggestion

**Given** a Group with no Task assigned yet
**When** the SM-R6 data set is exported
**Then** that Group has a row in the Suggestion file and no row in the final Unit file

**Given** images labelled by the AI as "nguy hại" ("hazardous") or "y tế" ("medical")
**When** the SM-R5 and SM-C5 data sets are exported
**Then** the AI Label file has one row per label: Report id, image id, label, confidence, time and model version

**Given** a Hazard Flag from the AI that is removed, and a Flag reported by a Task Assignee that is confirmed
**When** the SM-R5 and SM-C5 data sets are exported
**Then** the Flag file has one row per time a Flag enters Pending: Group id, source, attach time, decision (confirmed, removed, undecided), role of the decider (Admin or Ward Officer) and decision time
**And** the file lets one compute the rate of AI-source Flags that are removed

**Given** the data sets of this story
**When** `WARD_OFFICER` or `WARD_LEADER` calls the export command, or the Admin exports successfully
**Then** the permission and the history event recording are the same as Story 10.1
**And** AI results purged under FR-41 are not in the file

**Requirements:** FR-38 (SM-R6, SM-R5, SM-C5); AD-9, AD-15 (rule 9), AD-18. Needs: Story 10.1, Epic 3 (AI labels), Epic 6 (Tasks), Epic 12 (Routing Suggestion, Hazard Flag).

### Story 10.4: View per-Report figures on the dashboard

As an Admin, Ward Officer or Ward Leader,
I want to see the number of Reports by category, status, Priority, Area and handling time over a time range,
So that I understand the Report situation within my scope.

**Acceptance Criteria:**

**Given** an Admin opens the Dashboard screen on the web and selects a time range
**When** the web calls `GET /admin/insights/reports` with that range
**Then** the screen shows the number of Reports by Category, by Report status, by Priority and by Area
**And** it shows the number of rejected Reports, the number of Closed Groups by Category, and the handling time
**And** a time range whose start date is after its end date returns 400

**Given** Groups that have Completed, a Closed Group and a Group still In Progress
**When** the handling time is computed
**Then** the handling time of a Group is counted from when the Group moves to Received until it moves to Completed
**And** a Closed Group and a Group not yet Completed are not counted in the handling time

**Given** a `WARD_OFFICER` who owns two Groups, while the ward has many other Groups, has rejected Reports and has Groups not yet transferred
**When** `GET /officer/insights/reports` is called
**Then** the figures only count those two Groups
**And** rejected Reports and Groups not yet transferred are not in the figures

**Given** a `WARD_LEADER`
**When** `GET /officer/insights/reports` is called with the same time range
**Then** they receive the ward-wide figures, equal to what the Admin sees

**Given** a sample data set
**When** the number of Reports by status and the handling time are recomputed from `history_event` only
**Then** the result equals the numbers on the dashboard
**And** no counter table or column is stored for the dashboard

**Given** a Rejected Report before and after its detail data is purged
**When** the Admin views the number of rejected Reports by Category and by Area
**Then** the number does not change
**And** the response has no description, exact coordinates, address, typed location or image URL

**Given** a Group in status `MERGED`
**When** the figures are computed
**Then** that Group is not counted

**Given** Completed Reports that have the Submitter's rating
**When** the dashboard is viewed
**Then** there is an average rating by Category and by Area, with the number of ratings

**Given** an `ADMIN` account signs in to the web after this story is done
**When** the web opens the role's landing page (Story 1.3)
**Then** the Admin's landing page is the Overview, replacing the Queue set by Story 4.1 (decision 54 of 23/12/2026)
**And** the Queue item stays on the menu, with the number of Groups at Submitted (decision 55)

**Requirements:** FR-37 (per-Report figure group); NFR-4; AD-2 (rules 8, 9), AD-3, AD-9, AD-15, AD-17; `chot-2026-10-29.md` decision 54. Cut tier: Cut-3; if cut step 3 is applied, the Admin's landing page stays the Queue. Needs: Epic 4, Epic 5 (Final Priority), Epic 8 (Completed); Epic 12 for Closed Groups; Story 9.14 for the rating (drop that criterion if cut step 5 is applied).
**To decide:** the PRD does not settle four points. (1) Whether "Priority" in the statistics is the Final Priority or the Suggested Priority; the story uses the Final Priority, and a Group with no Final Priority goes into an "chưa đặt" ("unset") bucket. (2) Which milestone the time range filters on; the story filters on the Report's submission time. (3) Whether the handling time shows the mean or the median; the story shows the median. (4) For a Group with several Categories, which Category a Closed Group is counted under; the story uses the category of the Representative Report.

### Story 10.5: View per-Task and per-Handling Unit figures

As an Admin, Ward Officer or Ward Leader,
I want to see the number of overdue Tasks and the results of each Handling Unit,
So that I know which Unit is slow.

**Acceptance Criteria:**

**Given** Tasks at Assigned, Accepted, Returned past the Deadline, and Tasks at Submitted, On Hold past the Deadline
**When** the dashboard is viewed
**Then** the number of overdue Tasks only counts the first group
**And** the figure is computed by a predicate on the Deadline, the status and the current time, with no flag column

**Given** Tasks of many Handling Units in the selected time range
**When** the web calls `GET /admin/insights/tasks` or `GET /officer/insights/tasks`
**Then** each Handling Unit has one row: number of Tasks, handling time and on-time rate
**And** the on-time rate is the number of Approved Tasks whose approved Evidence submission is before the Deadline, divided by the number of Approved Tasks

**Given** a `WARD_OFFICER`, a `WARD_LEADER` and an `ADMIN`
**When** the per-Task figures are viewed
**Then** the Ward Officer only sees figures from the Tasks of the Groups they own
**And** the Ward Leader and the Admin see ward-wide figures

**Given** a Handling Unit that the Admin has hidden but that has old Tasks
**When** the per-Unit table is viewed
**Then** that Unit still shows with its correct name

**Given** a sample data set
**When** the number of Tasks and the on-time rate by Unit are recomputed from `history_event` only
**Then** the result equals the numbers on the dashboard

**Requirements:** FR-37 (per-Task and per-Handling Unit figure group); NFR-4; AD-2, AD-9, AD-13 (rule 5). Cut tier: Cut-3. Needs: Story 10.4 (the Dashboard screen and the time range selector), Epic 6, Epic 7, Epic 8; Epic 12 for off-system coordination Tasks.
**To decide:** the PRD only defines handling time at the Group level; it does not say how the "handling time per Handling Unit" is computed, nor how to compute it for off-system coordination Tasks. The story reads it as: the median time from Task assignment to the approved Evidence submission; off-system coordination Tasks are counted in the number of Tasks, and are not counted in the handling time and the on-time rate.

### Story 10.6: View figures by read and handled milestones

As an Admin, Ward Officer or Ward Leader,
I want to know how long each Handling Unit usually takes to read and handle Tasks,
So that I see which Unit responds slowly from the first step.

**Acceptance Criteria:**

**Given** a Handling Unit with three Tasks read 1 hour, 3 hours and 8 hours after assignment
**When** the per-Unit table is viewed on the dashboard
**Then** the median time from assignment to the Read milestone of that Unit is 3 hours
**And** a Task with no Read milestone is not counted in the median

**Given** the Tasks of a Unit at Submitted, Approved, Returned and Cancelled
**When** the median time from assignment to the Handled milestone is computed
**Then** only Tasks currently at Submitted or Approved are counted, with the milestone being the latest Evidence submission

**Given** a Unit with two Tasks that have been reminded about an overdue read
**When** the per-Unit table is viewed
**Then** the column for the number of Tasks reminded about an overdue read for that Unit is 2
**And** the number counts the marker that the unread reminder was sent on the Task, even if the Task was read afterwards

**Given** a Handling Unit in off-system coordination mode
**When** the table is viewed
**Then** that Unit does not have these three figures

**Given** a `WARD_OFFICER`
**When** the table is viewed
**Then** the figures only count the Tasks of the Groups they own; the Ward Leader and the Admin see the whole ward

**Requirements:** FR-37 (read and handled milestone figure group), FR-62, FR-63; AD-13 (rule 4), AD-20. Cut tier: Cut-3. Needs: Story 10.5, Epic 7 (Read milestone), Epic 8 (Evidence), Epic 11 (the unread reminder marker).

### Story 10.7: View figures by Hazard Flag

As an Admin, Ward Officer or Ward Leader,
I want to see the number of Hazard Flags by source and outcome, and the Flag handling time,
So that I know where the alerts come from and whether they are handled fast or slow.

**Acceptance Criteria:**

**Given** the Hazard Flags in the selected time range
**When** the dashboard is viewed
**Then** there is the number of Flags by each source: AI Module; Task Assignee (the Assignee); Ward Officer; Grouping
**And** there is the number of Flags by outcome: confirmed, removed

**Given** a Flag that is attached, removed, and then attached again due to a new source
**When** the Flags are counted
**Then** each time a Flag enters Pending is counted once, taken from the Flag's history events

**Given** Flags that have been confirmed and Groups that have recorded Hazard Closure
**When** the dashboard is viewed
**Then** there is the time from Flag attachment to confirmation, and from Flag attachment to Hazard Closure
**And** Flags not yet confirmed and Groups that have not recorded Hazard Closure are not counted in these two figures

**Given** a `WARD_OFFICER`
**When** the Hazard Flag figures are viewed
**Then** only the Flags of the Groups they own are counted; the Ward Leader and the Admin see the whole ward

**Requirements:** FR-37 (Hazard Flag figure group); AD-2, AD-9. Cut tier: Cut-3. Needs: Story 10.4, Epic 12 (Hazard Flag, Hazard Closure).
**To decide:** FR-37 lists four sources, without the Admin, while FR-51 lets the Admin attach a Flag by hand on a Group at Submitted. The story reads it as: a Flag attached by hand by the Admin is counted together with the "Ward Officer" source. The PRD also does not say how to count a Flag with several sources; the story counts that Flag under each source. The two times show the median.

### Story 10.8: View the hotspot map

As an Admin, Ward Officer or Ward Leader,
I want to see the Report density on the ward map and to open a Report Group from a point,
So that I see which areas have many Reports.

**Acceptance Criteria:**

**Given** an Admin opens the "Bản đồ điểm nóng" ("Hotspot map") screen on the web
**When** the map finishes loading
**Then** the web uses `maplibre-gl`, with `mapStyleUrl` from `/config`
**And** the viewport is restricted to the ward's bounds, taken from the boundary file of `/config`
**And** the map shows the Report density of the whole ward (`GET /admin/insights/map`), each point being one Report

**Given** a `WARD_OFFICER` who owns two Groups
**When** they open the map (`GET /officer/insights/map`)
**Then** the map only has the Reports belonging to those two Groups
**And** the response has no point of another Group

**Given** a `WARD_LEADER`
**When** they open the map through `GET /officer/insights/map`
**Then** they see the Reports of the whole ward, like the Admin

**Given** a Group with three Reports at three different coordinates
**When** they view the map
**Then** that Group produces three points, one per Report
**And** clicking any point opens the details of the same Report Group that contains that Report

**Given** the responses of the two map routes
**When** the schema is checked
**Then** each point only has the Report id, the Group id, the Report's coordinates, Category, status and submission time; it has no description, image or Submitter information
**And** a Group in status `MERGED` produces no point; the Reports of a merged Group appear under the target Group

**Given** the map fails to load
**When** the map screen is opened
**Then** the web shows an error message, and the other screens still work
**And** the web does not call any geocode API directly

**Requirements:** FR-36; NFR-4, NFR-8; AD-2 (rules 8, 9), AD-17, AD-21. Cut tier: Cut-1. Needs: Epic 2, Epic 4, Epic 5. No FR-37 or FR-38 story depends on this story. The density is drawn with the `heatmap` layer or point clusters of MapLibre.
**To decide:** FR-36 says "Report density" without stating the unit of a point. The story currently reads it as: one point is one Report (its own coordinates), and clicking opens the Group that contains it.

### Story 10.9: Filter the hotspot map and view rejected Reports by Area

As an Admin, Ward Officer or Ward Leader,
I want to filter the map by Domain, Category, status and time range,
So that I see exactly the Report group I care about.

**Acceptance Criteria:**

**Given** the hotspot map is open
**When** they select a Domain, Category, Report status and time range, singly or combined
**Then** the map only keeps the Reports that match every selected condition
**And** clearing all filters returns the map to all data in the viewer's scope

**Given** a hidden Rejected Report, and a Rejected Report whose detail data has been purged
**When** the Admin or the Ward Leader views the map with status Rejected
**Then** neither Report has coordinates in the response
**And** they are counted in the number of rejected Reports of the corresponding Area, shown on the Area region drawn from the boundary file

**Given** a `WARD_OFFICER`
**When** they filter by status Rejected
**Then** the map has no rejected Report

**Given** a filter whose start date is after its end date
**When** the map route is called
**Then** the backend returns 400

**Requirements:** FR-36, FR-41 (do not show exact coordinates of hidden data); AD-15 (rule 2), AD-17. Cut tier: Cut-1. Needs: Story 10.8, Epic 4 (`rejectReport`); the "purged" criterion is fully verifiable once Epic 11 exists.

## Epic 11: Scheduled automatic jobs

The system automatically reminds about unread and nearly-overdue Tasks, alerts the Owner Officer about overdue Tasks, and hides then deletes the data of rejected Reports and discarded images after 90 days. The Admin can reopen hidden data when needed.

Every job in this epic uses the `jobs/` skeleton of Story 0.11: scan the DB state, one use case per item with its own transaction, call a command of `core/lifecycle`, re-check the condition inside the Group lock, and return "skipped" if it no longer holds. Overdue, nearly overdue and "read overdue" are predicates, with no flag column. Hiding right at rejection or at image discard is already done by the commands of Epic 4. The On Hold behavior and the job that alerts about overdue off-system coordination Tasks belong to Epic 12.

### Story 11.1: Remind about nearly-overdue Tasks

As an Assignee,
I want to be reminded when a Task is 24 hours from its Deadline,
So that I handle it before it becomes overdue.

**Acceptance Criteria:**

**Given** a Task at Accepted of an in-system Unit, 23 hours from the Deadline and not yet reminded for this Deadline
**When** the "nhắc sắp quá hạn" ("nearly-overdue reminder") job runs
**Then** the job calls the `markReminderSent` command (nearly-overdue kind) in a separate transaction for that Task
**And** the command writes the reminded Deadline value onto the Task, inserts one `TASK_DUE_SOON` row only for the Assignee, and records a history event with actor `SYSTEM`
**And** the notification is sent by the push job through FCM and appears in the notification list of the mobile app

**Given** a Task already reminded for the current Deadline
**When** the job runs again
**Then** there is no new notification
**And** when the Ward Officer changes the Deadline and the new Deadline is under 24 hours away, the Task is reminded exactly once more for the new Deadline

**Given** Tasks under 24 hours from the Deadline in each status
**When** the job runs
**Then** Tasks at Assigned, Accepted, Returned are reminded
**And** Tasks at Submitted, Declined, Approved, Cancelled, On Hold are not reminded
**And** off-system coordination Tasks are not reminded

**Given** a Task at Assigned, Accepted or Returned that is past the Deadline and has not been reminded as nearly overdue for this Deadline
**When** the job runs
**Then** the Task is not reminded as nearly overdue; the overdue alert belongs to Story 11.2 (`TASK_OVERDUE`)

**Given** a Task just assigned with a Deadline less than 24 hours after the assign time
**When** the job runs its next pass after the assignment
**Then** the Task is reminded right in that pass

**Given** the job has picked a Task to remind
**When** before the command acquires the Group lock, the Task has Evidence submitted, is withdrawn, moves to On Hold, or has its Deadline changed to more than 24 hours away
**Then** the command re-checks inside the lock and returns "skipped"
**And** there is no notification, no error, and the other Tasks in the pass are still processed

**Given** the setting for the nearly-overdue reminder milestone (default 24 hours)
**When** the Admin changes the value
**Then** the next run uses the new value

**Given** two copies of the job running together, and the number of Tasks to remind exceeds the maximum items per pass
**When** the job runs
**Then** only one copy takes the work, that pass processes at most the number of items in the setting, and the rest is left for the next pass
**And** each pass records one `job_run` row

**Requirements:** FR-39, FR-33; AD-7, AD-10, AD-13, AD-16, AD-25. Needs: Story 0.11, Epic 6, Epic 7, Epic 8 (Story 8.1, Story 8.5: the Submitted and Returned branches can be verified after these two stories), the setting-editing story of Epic 1 (for the criterion where the Admin changes the reminder milestone). The notification kind `TASK_DUE_SOON` is added to the enum of `core/notification`; the wording belongs to Epic 9. Add to `task` (write owner: `core/lifecycle`) a column for the reminded nearly-overdue Deadline value; add settings for the reminder milestone, the interval and the maximum items of the job. Join point with Epic 12: an On Hold Task is not reminded; when it returns, the rule above applies to its current Deadline.
**To decide:** FR-39 says a Task with a near Deadline is "reminded right at assignment". The story reads it as: remind in the next scan pass after assignment (the interval is a setting), without inserting a notification inside the assign command. The PRD also does not say whether 24 hours is by clock or by working hours; the story uses clock time, like the Read Deadline in FR-63.

### Story 11.2: Alert the Owner Officer about overdue Tasks

As an Owner Officer,
I want to be alerted when a Task of a Group I own is overdue, and to see an overdue label in the list,
So that I chase it, change the Deadline or withdraw it in time.

**Acceptance Criteria:**

**Given** a Task at Accepted of an in-system Unit that is past the Deadline and not yet alerted for this Deadline
**When** the "báo quá hạn" ("overdue alert") job runs
**Then** the job calls `markReminderSent` (overdue kind) in a separate transaction
**And** the command writes the alerted-overdue Deadline value onto the Task, inserts one `TASK_OVERDUE` row for the current Owner Officer of the Group, and records a history event with actor `SYSTEM`

**Given** a Task already alerted as overdue for the current Deadline
**When** the job runs again
**Then** there is no new notification
**And** when the Deadline is changed to a new time and then passed again, the Owner Officer receives exactly one notification for the new Deadline

**Given** a Task at Submitted that is past the Deadline
**When** the job runs
**Then** the Task does not carry the overdue label and there is no notification
**And** when the Ward Officer returns the Task after the Deadline, the Task carries the overdue label at once; the next run alerts if this Deadline has never been alerted

**Given** Tasks past the Deadline at On Hold, Declined, Approved, Cancelled
**When** the job runs
**Then** no Task is treated as overdue or alerted

**Given** the "overdue" predicate (a Task at Assigned, Accepted or Returned that is past the Deadline)
**When** the Task list of the Ward Officer on the web and of the Task Assignee on the mobile app is read
**Then** both show the overdue label from the same predicate declared in one place in `core/lifecycle`
**And** the label appears as soon as the Deadline passes, without waiting for the job to run
**And** `task` has no overdue flag column

**Given** the job has picked a Task to alert
**When** before the command acquires the Group lock, the Task has Evidence submitted, is withdrawn, moves to On Hold, or has its Deadline changed to the future
**Then** the command returns "skipped" and inserts no notification

**Requirements:** FR-40, FR-34; AD-10, AD-13 (rules 3, 4, 5). Needs: Story 11.1 (the `markReminderSent` command and the sample job), Epic 5 (the Task list of FR-22), Epic 6, Epic 7 (the list of FR-42; the overdue predicate of Story 7.1), Epic 8 (Story 8.1, Story 8.5: the Submitted and Returned branches can be verified after these two stories). The notification kind `TASK_OVERDUE` is added to the enum of `core/notification`; the wording belongs to Epic 9. Add to `task` a column for the alerted-overdue Deadline value. The "Cần xử lý" ("Needs action") section on the web belongs to Story 9.8. The overdue alert for off-system coordination Tasks belongs to Epic 12.

### Story 11.3: Remind about unread Tasks

As an Assignee,
I want to be reminded when an assigned Task passes its Read Deadline and I have not opened it,
So that I do not miss new work.

**Acceptance Criteria:**

**Given** a Task at Assigned of an in-system Unit, with no Read milestone, past the Read Deadline counted from `readClockStartedAt`, and never reminded as unread
**When** the "nhắc Nhiệm vụ chưa đọc" ("unread Task reminder") job runs
**Then** the job calls `markReminderSent` (unread kind) in a separate transaction
**And** the command writes the unread-reminded time onto the Task, inserts one `TASK_UNREAD_REMINDER` row for the Assignee only, and records a history event with actor `SYSTEM`
**And** the Owner Officer receives no notification
**And** the notification is pushed through FCM and appears in the notification list of the mobile app

**Given** a Read Deadline of 4 hours by default, set in a setting
**When** a Task is assigned at 17:00 on Friday and not yet opened
**Then** the Task is reminded in the first run after 21:00 on Friday, because the Read Deadline counts by clock, not by the working-day calendar

**Given** a Task already reminded as unread
**When** the job runs again, including after the Task returns to Assigned from On Hold
**Then** the Task is not reminded a second time

**Given** a Task already reminded as unread, with no Read milestone and still at Assigned
**When** the Ward Officer or the Ward Leader views the Task list on the web
**Then** the Task carries the label "quá hạn đọc" ("read overdue")
**And** the label disappears when the Assignee opens the Task details (a Read milestone exists) or when the Task leaves Assigned
**And** the label is a predicate computed at read time, and `task` has no flag column for this label

**Given** Tasks past the Read Deadline
**When** the job runs
**Then** Tasks that already have a Read milestone, Tasks not at Assigned (including On Hold) and off-system coordination Tasks are not reminded

**Given** the `readClockStartedAt` column on the Task (created and set at assignment by Story 6.1)
**When** the job computes the Read Deadline
**Then** the Read Deadline is always counted from the current value of this column; this story only reads the column
**And** resetting the column when the Task returns to Assigned from On Hold belongs to Epic 12

**Given** the job has picked a Task to remind
**When** before the command acquires the Group lock, the Assignee opens the details, accepts or declines the Task
**Then** the command returns "skipped" and inserts no notification

**Requirements:** FR-63, FR-33, FR-62; AD-13 (rules 4, 5), AD-16, AD-20. Needs: Story 11.1, Story 9.7 (FCM push), Epic 5 (the Task list of FR-22), Story 6.1 (the `readClockStartedAt` column), Epic 7 (`markTaskRead`). Build in wave 5; only the FCM push criterion and the mobile app notification list can be verified after Story 9.7 (wave 6). The notification kind `TASK_UNREAD_REMINDER` is added to the enum of `core/notification`; the wording belongs to Epic 9. Add to `task` a column for the unread-reminded time; add the Read Deadline setting. The nearly-overdue reminder and the overdue alert stay unchanged.

### Story 11.4: Purge the description, coordinates and images of rejected Reports on expiry

As a Submitter whose Report is rejected,
I want the photos, description and exact location of that Report to be permanently deleted after the committed period,
So that my data is not kept longer than what I agreed to.

**Acceptance Criteria:**

**Given** a hidden Rejected Report whose `purgeAfter` has passed
**When** the "xóa dữ liệu hết hạn" ("expired data purge") job runs
**Then** the job runs a separate use case for that Report: the `purgeReport` command locks the Group, re-checks the condition, then deletes the description, exact coordinates, address and typed location text (Story 2.4)
**And** the use case calls the image file delete function of `core/storage`
**And** the system records a history event with ids only, with actor `SYSTEM`

**Given** a Report whose detail data has been purged
**When** the DB and the image store are checked
**Then** the Report still keeps its Category, rejection reason, times and Area
**And** the purged columns are null in the DB and the image files are no longer in the store, so a backup made afterwards does not contain them

**Given** a Rejected Report whose `purgeAfter` has not yet arrived
**When** the job runs
**Then** the data is not touched
**And** `purgeAfter` is the value the `rejectReport` command set at rejection (retention days default 90, set in a setting)

**Given** a Report already purged, or a purge that failed midway while deleting files
**When** the job runs again
**Then** the final result is the same: all data purged, no error, no second history event for work already done
**And** the unfinished part of the failed pass is completed

**Given** the job has picked a Report to purge
**When** the command re-checks inside the lock and the Report no longer meets the condition
**Then** the command returns "skipped" and the other Reports in the pass are still processed

**Requirements:** FR-41 (the purge of Rejected Reports part); NFR-11; AD-7, AD-13, AD-15 (rules 4, 5, 8), AD-25. Needs: Story 0.11, Story 0.16, Epic 4 (`rejectReport` sets `hiddenAt` and `purgeAfter`). The Submitter still being able to see the rejection reason is in Story 9.4. The data of `modules/casework`, `modules/analysis` and `core/routing` is purged in Story 11.5.

### Story 11.5: Purge the data of other data owners when a Report expires

As a Submitter whose Report is rejected,
I want all data derived from that Report in other modules to be deleted at the same time,
So that no table keeps free text, location or files of the Report.

**Acceptance Criteria:**

**Given** `purgeReport` of Story 11.4 runs for a Report
**When** the use case calls the delete function of each data owner
**Then** the Supplement Request answers (`modules/casework`), the raw results and AI image fingerprints (`modules/analysis`), and the reason in the Routing Suggestion (`core/routing`) of that Report are deleted in the same use case
**And** each delete function lives in the data-owner module and `purgeReport` does not write directly to the table of another module

**Given** a Report whose detail data has been purged
**When** the DB and the image store are checked
**Then** no table in the five places (Report, image store, `modules/casework`, `modules/analysis`, `core/routing`) still holds free text, location or files of that Report
**And** the "no data remains" test lives in each data-owner epic and runs in the same test suite as `purgeReport`

**Given** a purge pass that failed after deleting the data of some data owners
**When** the job runs again
**Then** the remaining data owners are purged, with no error and no second history event

**Requirements:** FR-41 (the purge of Rejected Reports part); NFR-11; AD-13, AD-15 (rules 4, 5, 8). Needs: Story 11.4. The delete functions of `modules/casework`, `modules/analysis` and `core/routing` are written in this story if the tables already exist; for any table that does not exist yet, the owner of that epic (Epic 5, Epic 3, Epic 12) adds the delete function when creating the table, and this story's "no data remains" test runs again.

### Story 11.6: A one-time purge command for the restore script, and keeping hidden data out of the AI comparison set

As an operations team member,
I want a command that runs the purge job once after restoring a backup, and hidden data not to be sent to the AI Module,
So that purged data does not come back and hidden data does not leave the system.

**Acceptance Criteria:**

**Given** the restore script in `deploy/`
**When** the team restores from an old backup
**Then** there is a command that runs the purge job one time, for the script to call after loading the DB and the image store, before opening the API
**And** the command uses the same job and `purgeReport` of Story 11.4, with no second purge path

**Given** a hidden Rejected Report, not yet due for purge
**When** the backend selects the comparison set sent to the AI Module
**Then** the images of that Report are not in the comparison set

**Given** the backend source code
**When** the architecture test scans the route list
**Then** no route returns image content other than `/files/:id`

**Requirements:** FR-41; NFR-11; AD-14, AD-15 (rules 4, 5, 8). Needs: Story 11.4, Story 0.16. The AI comparison set criterion is checked once Epic 3 exists.

### Story 11.7: Purge discarded images on expiry

As a Submitter,
I want an image the Admin discards from my Report to be permanently deleted after the period,
So that invalid images do not stay in the system.

**Acceptance Criteria:**

**Given** an image discarded by the Admin, belonging to a Report that is not rejected, whose `purgeAfter` has passed
**When** the "xóa dữ liệu hết hạn" ("expired data purge") job runs
**Then** the delete function of `core/storage` deletes the image file from the store and marks the image as deleted
**And** the AI results and fingerprint of that image are deleted through the function of `modules/analysis`
**And** the system records a history event with ids only, with actor `SYSTEM`

**Given** a Flagged Image the Admin has not decided on, and an image the Admin decided to keep
**When** the job runs, at any time
**Then** neither image is hidden or deleted

**Given** a Report with a discarded image that has reached its purge time and other valid images
**When** the job runs
**Then** only the discarded image is deleted; the description, location and other images of the Report are unchanged

**Given** a discarded image that has already been deleted
**When** the job runs again
**Then** there is no error and no second history event

**Given** a hidden discarded image, not yet due for purge
**When** the backend selects the comparison set sent to the AI Module
**Then** that image is not in the comparison set

**Requirements:** FR-41 (the purge of discarded images part); AD-13, AD-14, AD-15. This part is dropped if cut step 2 (FR-9, FR-15) is applied. Needs: Story 11.4, Epic 4 (`decideFlaggedImage` sets `hiddenAt` and `purgeAfter` on the image), Epic 3.

### Story 11.8: Reveal hidden data

As an Admin,
I want to reveal the hidden data of a rejected Report or a discarded image during the retention period,
So that I can answer when the Submitter files a complaint.

**Acceptance Criteria:**

**Given** a hidden Rejected Report that is not yet purged
**When** the Admin clicks "Mở lại dữ liệu đang ẩn" ("Reveal hidden data") on the Report details on the web (`POST /admin/reports/:id/reveal`)
**Then** the `revealHidden` command returns the description, exact coordinates, address, typed location and image URLs with the reveal flag, HMAC-signed, short-lived per a setting
**And** the system records a history event with the Admin who acted, the Report id and the time

**Given** the Admin has just revealed the data
**When** they call the details `GET` of the Report again, or reload the page
**Then** the hidden fields are still null and there is no image URL
**And** the command stores no "đã mở" ("revealed") state; the URL with the reveal flag only exists in the response of that POST itself

**Given** the Admin reveals the same Report twice
**When** the history is checked
**Then** there are two events, one per reveal

**Given** a Report that is not rejected and has a hidden discarded image
**When** the Admin calls the reveal command for that Report
**Then** the response has the URLs with the reveal flag of those discarded images

**Given** a hidden image URL without the reveal flag, or a URL with the reveal flag that has expired
**When** `GET /files/:id` is called
**Then** the backend refuses

**Given** a `WARD_OFFICER` or a `WARD_LEADER`
**When** they call `POST /admin/reports/:id/reveal`
**Then** the backend returns 403
**And** the web of these two roles has no reveal button

**Given** a Report whose detail data has been purged, or a Report with nothing hidden
**When** the Admin calls the reveal command
**Then** the backend returns 409 with code `INVALID_STATE`
**And** a nonexistent id returns 404

**Requirements:** FR-41 (reveal hidden data), FR-35; NFR-4; AD-3 (rules 3, 4), AD-4 (rule 2), AD-14, AD-15 (rule 3). Needs: Story 0.10, Epic 4 (`rejectReport`, `decideFlaggedImage`, the Admin's Report details). The reveal event shows on the history screen of Story 9.9.

## Epic 12: Routing, out of jurisdiction and hazardous waste

The system suggests the Lead Unit and the Supporting Units according to the rule table; the Ward Officer confirms and then assigns. Work for the Ward Police is recorded as off-system coordination. A Group that is Out of Jurisdiction is closed and the Submitters are notified. When there are signs of hazardous waste, the system raises the Red Alert, stops the open Tasks and locks assignment until the Flag is removed or resolved.

This epic covers FR-57, FR-58, FR-59, FR-56, FR-51, FR-52, FR-53 and FR-55 and is built in two waves. Stories 12.1 to 12.8 (routing and out of jurisdiction) need Epic 4, Epic 5, Epic 6; Story 12.4 and 12.8 also need Story 7.5, and Story 12.8 also needs Story 8.6, so Story 12.8 is built in wave 5 and one criterion of Story 12.4 is verified in wave 5; only the `applyAnalysis` criterion of Story 12.3 becomes testable once Epic 3 exists. Stories 12.9 to 12.21 (hazardous waste) also need Epic 7, Epic 8, and Epic 3 for the AI source. Stories 12.22 and 12.23 belong to cut step 8 and stand alone so they can be dropped. Every other part belongs to the "Routing, jurisdiction and safety" tier, not cut. The `core/lifecycle` commands of the epic: `closeOutOfJurisdiction`, `recordExternalNotified`, `recordExternalResult`, `raiseHazard`, `confirmHazard`, `removeHazard`, `closeHazard`. This epic declares three new backend error codes: `HAZARD_LOCKED`, `OPEN_TASKS_EXIST`, `MERGE_PROPOSAL_PENDING`. The notification kinds that the commands insert are called by description; the story of the command that inserts a notification adds the enum value of that kind to `core/notification` (exists since Story 0.11); the wording belongs to Epic 9.

### Story 12.1: Default routing rule set and the routing function

As a Ward Officer,
I want the system to have a default rule set and a function that computes the Lead Unit and the Supporting Units with reasons,
So that every Report Group has a Handling Unit suggestion without a machine learning model.

**Acceptance Criteria:**

**Given** the DB has no rule set yet, and `config/seed` has the default rule set
**When** the backend starts after the default catalog and Handling Units are loaded
**Then** `modules/catalog` inserts version 1 into the `routing_rule_set` table: one document with the default Lead Unit of each Domain and the list of supporting rules
**And** the default Lead Unit of all 5 Domains is the Economy, Infrastructure and Urban Affairs Division (`KTHTDT`)
**And** there is a `CONFIG` event with actor `SYSTEM`
**And** restarting creates no new version and does not overwrite a version the Admin has edited; this data is not loaded by Flyway

**Given** the default rule set has just been loaded
**When** the list of supporting rules is read
**Then** there are exactly 14 rules per §3 of `de-xuat-phan-luong-2026-10-29.md`, each rule with one Supporting Unit, the conditions in one rule combined with "and"
**And** Waste and environmental sanitation: no condition to `TTCU`; Hazard Flag to `TYT`; keywords (kim tiêm, bông băng, thuốc, y tế; "needle, bandage, medicine, medical") to `TYT`; keywords (xe tải đổ, đổ trộm, ban đêm, biển số; "truck dumping, illegal dumping, at night, license plate") to `CA`
**And** Water source pollution: Category "Nước sinh hoạt có mùi, màu lạ" ("Domestic water with strange smell or color") to `TYT` and to `VHXH`; keywords (giếng, nước máy, tiêu chảy, đau bụng; "well, tap water, diarrhea, stomachache") to `TYT` and to `VHXH`
**And** Air and odor: Category "Đốt rác, đốt rơm" ("Burning trash, burning straw") to `CA`; keywords (khó thở, ho, ngất; "shortness of breath, cough, fainting") to `TYT`
**And** Noise: submitted in the night window to `CA`; Category "Karaoke, loa kéo" ("Karaoke, portable loudspeaker") to `VHXH`
**And** Drainage and residential sanitation: no condition to `TTCU`; Category "Ngập đọng sau mưa" ("Standing water after rain") and keywords (muỗi, sốt xuất huyết; "mosquito, dengue fever") to `TYT`

**Given** the routing function in `core/routing`
**When** the function is called with the Group's facts (for each Report: Domain, Category, description, submit time), the Flag state, the night window, the list of non-hidden Units and a rule set
**Then** the function returns one Lead Unit and zero or more Supporting Units, each unit with a structured reason (condition type and matched value)
**And** the function is a pure function: it does not read the DB, does not read the clock, does not call the AI Module
**And** Image Labels are not an input of the function

**Given** the function's test table with the default rule set
**When** the test runs
**Then** a Report of Category "Karaoke, loa kéo" submitted at 23:20 gives: `KTHTDT` as lead; `VHXH` as supporting with the reason Category "Karaoke, loa kéo"; `CA` as supporting with the reason "submitted at 23:20"
**And** a Report matching no supporting rule has only the Lead Unit
**And** a rule with no condition always matches every Report of that Domain
**And** the description "Thấy mấy cái KIM TIÊM" ("I see some NEEDLES") matches the keyword "kim tiêm": the keyword and the description are both stripped of diacritics and lowercased before comparing
**And** a rule with two conditions only matches when both are true
**And** a Group of two Reports where only one Report matches a rule still has that rule's Supporting Unit, because the function computes over the union of the Group's Reports
**And** the "Hazard Flag" condition is true when the Flag is at Pending or Confirmed, false when there is no Flag or the Flag is at Removed or Resolved
**And** a Unit appears at most once, and the Lead Unit is not in the supporting list
**And** a hidden Unit is not in the result (FR-5)

**Given** the default night window 22:00 to 06:00, set in a setting, computed in `Asia/Ho_Chi_Minh`
**When** the submit-time test table runs
**Then** submit time 21:59 is outside the window, 22:00 inside, 05:59 inside, 06:00 outside
**And** the instant 16:20 UTC is treated as 23:20 and falls inside the window
**And** the "submit time" is the moment the backend receives the submit command, not the time the client declared

**Requirements:** FR-57, FR-58; AD-16, AD-18, AD-27; decision 12 of 29/10. The `routing_rule_set` table is written by `modules/catalog` and is created by Flyway in this story (columns: version number, rule document, creator, creation time). Needs: Epic 1 (Domain, Category, default Handling Units).
**To decide:** (1) Compare keywords by whole word or by substring? The story compares by whole word, because after stripping diacritics "ho" is a substring of "khong". (2) The "Flooding with keyword" row of the proposal table is read as Category "Ngập đọng sau mưa" and keywords. (3) A Group with Reports in several Domains: the story takes the Lead Unit from the Domain of the Representative Report, while supporting rules examine each Report by its own Domain; the PRD does not say. (4) The PRD does not say which Flag states make the "Hazard Flag" condition true, nor whether the two endpoints 22:00, 06:00 belong to the window; the story reads them as in the criteria above.

### Story 12.2: Admin edits the routing rule set

As an Admin,
I want to view and edit the default Lead Unit of each Domain and the rules that add Supporting Units,
So that the suggestion matches how the ward divides work without editing code.

**Acceptance Criteria:**

**Given** an Admin logged in to the web
**When** they open the routing rule set screen (`GET /api/v1/admin/routing-rule-sets/current`)
**Then** the screen shows the current version number, the default Lead Unit of each Domain, and each supporting rule with its conditions (Category, keyword, night window, Hazard Flag) and Supporting Unit
**And** the screen shows the night window currently set in the setting

**Given** the Admin edits a rule and clicks save
**When** the web sends the whole document (`POST /api/v1/admin/routing-rule-sets`)
**Then** the backend creates a new version with a larger number; the old version does not change
**And** there is a `CONFIG` event recording the Admin who acted, the time and the version number
**And** no `routing_suggestion` row already created is changed

**Given** a document sent with the wrong structure
**When** the backend checks the structure on save
**Then** the backend returns 400 with `fields` and creates no version, in these cases: a Domain with no default Lead Unit or more than one; a rule missing a Supporting Unit; a Unit that does not exist or is hidden; a Category that does not belong to the rule's Domain; an empty keyword; a condition type not among the four allowed
**And** a rule with no condition is accepted and is read as "always"

**Given** a Unit in `EXTERNAL` mode
**When** the Admin sets that Unit as the default Lead Unit of a Domain
**Then** the backend returns 400 and creates no version

**Given** a Unit that is the default Lead Unit in the current version
**When** the Admin changes that Unit's mode to `EXTERNAL` on the Handling Unit screen
**Then** `modules/catalog` rejects with 409 and the mode does not change

**Given** the Admin edits the night window on the same screen
**When** they save
**Then** the two time marks are written to `setting` through `core/settings` and there is a `CONFIG` event
**And** a value not in hour and minute form is rejected with 400

**Given** a `WARD_OFFICER` or `WARD_LEADER` account
**When** it calls the two routes above
**Then** the backend returns 403

**Requirements:** FR-57, FR-35; AD-4, AD-16, AD-18. Needs: Story 12.1.
**To decide:** The night window is a setting (AD-16), not part of the rule set version. Changing the window therefore also affects the recomputation of an already received Group, while FR-57 says editing the table only applies to Groups received after the edit. Does the Group accept this, or should the window be put into the versioned document?

### Story 12.3: Routing Suggestion for each Group and display to the Admin at receive

As an Admin,
I want to see the Routing Suggestion of each Group in the Queue and at receive,
So that I pick a Ward Officer suited to the unit that will handle it.

**Acceptance Criteria:**

**Given** a Resident submits a Report and the AI Module is off
**When** the `submitReport` command finishes
**Then** in the same transaction there is one `routing_suggestion` row for the Group: Lead Unit, Supporting Units, the reason of each unit, the rule set version number used, the compute time
**And** `core/routing` is the write owner of this table; lifecycle reads `routing_rule_set` by SQL
**And** there is a `CASE` scope history event, actor `SYSTEM`, with a payload of only Unit ids and rule indexes, containing no text of the description

**Given** a Report that has just got an AI Module result
**When** `applyAnalysis` runs (even a result with no label)
**Then** the command calls routing and always inserts a new Suggestion row for the Report's current Group, computed over the union of the Group's current Reports (FR-58)
**And** the old Suggestion row stays; a received Group uses the recorded rule set version, a Group at Submitted uses the current version

**Given** a Group that already has a Suggestion
**When** the Admin merges more Reports (`mergeGroups` or confirming a Merge Proposal), splits Reports (`splitReports`), or edits the Category (`changeCategory`)
**Then** that command calls routing and inserts a new Suggestion row for each affected Group, computed over the union of the Group's current Reports
**And** the old Suggestion row stays; the newest row is the current Suggestion
**And** only `core/lifecycle` calls the routing function; there is an architecture test for this

**Given** a Group at Submitted with a Suggestion computed with version 1, and then the Admin saves version 2
**When** the Admin receives the Group (`receiveGroup`)
**Then** the Group records the current version number (2) at receive, and the Suggestion is recomputed with that version
**And** every later recomputation of the Group uses the recorded version, even if the Admin saves version 3

**Given** a Group received when the current version is 1
**When** the Admin saves version 2
**Then** the Group's Suggestion does not change

**Given** the Admin opens the Queue on the web
**When** they view a Group and open the receive step
**Then** each Queue row shows the suggested Lead Unit, and the Queue filters by suggested Lead Unit (FR-13)
**And** the Group details and the receive step show the Suggestion: Lead Unit, Supporting Units, a readable reason built by the server, for example "từ khóa: karaoke" ("keyword: karaoke"), "gửi lúc 23:10" ("submitted at 23:10"), "loại: Karaoke, loa kéo" ("category: Karaoke, loa kéo"), "Cờ nguy hại" ("Hazard Flag"); times are shown in Vietnam time
**And** the Admin only views the Suggestion: there is no Task assign button

**Given** the Group detail DTO of `/admin` and of `/officer` has an added Routing Suggestion field
**When** the Group detail GET is called with an id outside the caller's scope
**Then** the backend returns 404
**And** for the Group of a hidden Report, the reason of the returned Suggestion is empty

**Given** a Report that reaches its purge time
**When** the purge job calls the delete function of `core/routing` for that Report
**Then** the reason in the Suggestion rows generated from that Report is deleted; the Unit and the version number remain (AD-15)

**Requirements:** FR-58, FR-57, FR-16, FR-13 (the suggested Lead Unit column and filter), FR-35, FR-12; AD-9, AD-15, AD-18. This story creates by Flyway the `routing_suggestion` table (Group, Lead Unit, Supporting Units with reasons, rule set version number, compute time) and adds to `report_group` the column of the rule set version recorded at receive. Needs: Story 12.1; Epic 2 (`submitReport`); Epic 3 (`applyAnalysis`: only the criterion on recomputing after the AI result needs Epic 3, the other criteria can be done earlier); Epic 4 (Queue, `receiveGroup`, `mergeGroups`, `decideMergeProposal`, `splitReports`, `changeCategory`).
**To decide:** FR-57 says editing the table applies to Groups received after the edit. AD-18 says the Group records the version at receive, but the list of commands that call routing in AD-18 has no receive command. The story has the receive command recompute the Suggestion with the version just recorded; the owner of `core/lifecycle` must confirm.

### Story 12.4: Assign and record off-system coordination Tasks

As a Ward Officer,
I want to assign a Task to a Unit in off-system coordination mode and then record the notification and result myself,
So that the Ward Police's work is still in the Group's record even though they do not use the system.

**Acceptance Criteria:**

**Given** a Group at Received or In Progress that I own, with a Final Priority, and an `EXTERNAL` Unit (default Ward Police) with no open Task in the Group
**When** I assign a Task to that Unit on the web (`assignTask`)
**Then** the Task is at Assigned, with no Assignee, and is not the Lead Unit
**And** the Unit's `EXTERNAL` mode is copied onto the Task at creation
**And** the Deadline is prefilled as in FR-23: 10 working days from the assign time, or 1 working day if the Final Priority is High; the two marks are set in a setting; computed with `core/calendar`; editable
**And** no notification row is inserted; the command records a history event

**Given** the assign command to an `EXTERNAL` Unit
**When** the request has an Assignee, or sets the Task as lead
**Then** the backend returns 400 and creates no Task
**And** a missing Deadline or a Deadline in the past returns 400
**And** a Unit that already has an open Task in the Group returns 409 with code `ALREADY_EXISTS`

**Given** an off-system coordination Task at Assigned
**When** I record "đã báo" ("notified") (`recordExternalNotified`, `POST /api/v1/officer/tasks/:id/external-notified`) with the notification time, the channel (phone call, in person, document) and a note
**Then** the Task moves to Accepted and stores the three values above
**And** `settleGroup` moves a Group at Received to In Progress, and each Submitter receives exactly one In Progress notification
**And** a missing time, channel or note, or a notification time in the future, returns 400

**Given** an off-system coordination Task at Accepted
**When** I record the result the unit reported back (`recordExternalResult`, `POST /api/v1/officer/tasks/:id/external-result`) with a note, and a photo if any (uploaded through `/uploads`)
**Then** the Task moves to Approved, stores the result-recording time, and the command calls `settleGroup`
**And** a missing note returns 400; calling while the Task is still at Assigned returns 409 with code `INVALID_STATE`

**Given** an off-system coordination Task at Assigned or Accepted
**When** I withdraw it with a reason (`cancelTask` of Epic 6)
**Then** the Task moves to Cancelled and no one receives a notification

**Given** an off-system coordination Task
**When** there is a call to `acceptTask`, `declineTask`, `submitEvidence`, `approveTask`, `returnTask` or `markTaskRead` on it
**Then** the backend returns 409 with code `INVALID_STATE`
**And** `recordExternalNotified` and `recordExternalResult` on a Task of an `IN_SYSTEM` Unit also return 409 with code `INVALID_STATE`
**And** no Task Assignee sees this Task through `/assignee` (GET by id returns 404)

**Given** the Group details on the web of the Ward Officer
**When** the Group has an off-system coordination Task
**Then** the Task row shows the Unit, the coordination role, the status, the Deadline, the time of "đã báo" ("notified") and "đã ghi kết quả" ("result recorded") in the place of the Read milestone and the Handled milestone (FR-62), with the buttons to record "đã báo", record the result and withdraw depending on the status

**Given** the two write routes above
**When** a Ward Officer who does not own the Group calls them
**Then** the backend returns 404
**And** `ADMIN` and `WARD_LEADER` calling get 403

**Requirements:** FR-59, FR-23, FR-43, FR-62, FR-35; AD-7, AD-8, AD-18. This story adds to `task` (Flyway) the columns of the off-system Task: notified time, channel, "notified" note, result-recording time, result note, result photo (linked to `image`). Needs: Epic 5 (the Ward Officer's Group details); Epic 6 (`assignTask`, `cancelTask`); Story 7.5 (the Received to In Progress rule of `settleGroup`). Build in wave 4; only the criterion that the Group moves to In Progress when "notified" is recorded can be verified after Story 7.5 (wave 5). The record-result criterion only checks the call to `settleGroup`; whether the Group moves to Completed is decided by the rule of Story 8.6 and verified in that story.
**To decide:** Does a Group with only an Approved off-system coordination Task (no Lead Unit, no Evidence) move to Completed, and which photo goes in the Completed notification? §4.1 cites FR-59 on the Completed row, while FR-30 takes the photo from the Lead Unit's Evidence. The story only calls `settleGroup`; the rule is settled by Epic 8 together with the Completed condition. (2) Are the notes of "notified" and of the result required? FR-59 says "with ... a note" without saying required, while FR-56 explicitly says "optional note"; the story requires a note in both commands.

### Story 12.5: Alert the Owner Officer when an off-system coordination Task passes its Deadline

As an Owner Officer,
I want to be alerted when an off-system coordination Task has passed its Deadline with no result,
So that I call that unit back.

**Acceptance Criteria:**

**Given** an off-system coordination Task at Assigned or Accepted that is past the Deadline and not yet alerted for this Deadline
**When** the scan job of `jobs/` runs
**Then** the Owner Officer of the Group receives exactly one notification row of the kind "Nhiệm vụ phối hợp ngoài hệ thống quá Hạn chót chưa ghi kết quả" ("Off-system coordination Task past the Deadline with no result recorded"), inserted through `core/notification`
**And** lifecycle records the alerted Deadline value on the Task, in the same transaction

**Given** a Task already alerted for the current Deadline
**When** the job runs again
**Then** there is no second notification
**And** when the Deadline is changed to a new value and passed again, the Task is alerted once more for the new Deadline

**Given** the job has picked a Task to alert
**When** the re-check inside the Group lock finds the Task Approved or Cancelled
**Then** the use case returns "skipped", inserts no notification, and reports no error

**Given** two copies of the job running together
**When** both take the work
**Then** only one copy runs thanks to `pg_try_advisory_xact_lock`; the run records one `job_run` row; each pass processes at most the number of items set in a setting; each Task is one use case with its own transaction

**Given** an overdue Task of an `IN_SYSTEM` Unit
**When** this job runs
**Then** the job skips that Task (its overdue alert belongs to FR-40)

**Requirements:** FR-59, FR-34; AD-10, AD-13. Needs: Story 12.4; Story 0.11 (`jobs/` skeleton, `job_run`). This is a separate job of Epic 12, using the `jobs/` skeleton of Story 0.11; the alerted Deadline value is stored the same way as in Story 11.2 (the "alerted overdue for this Deadline" marker kept by lifecycle, AD-13) but in a separate column that this story adds to `task`, not using a column or command of Epic 11. This story does not change the job of Epic 11. The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9.

### Story 12.6: Ward Officer confirms the Routing Suggestion and then assigns Tasks to each Unit

As a Ward Officer,
I want to view the Group's Routing Suggestion, drop or add units, change the Lead Unit and then assign,
So that I assign work in parallel to the right units without having to remember the rules.

**Acceptance Criteria:**

**Given** a Group at Received or In Progress that I own and that has a Suggestion
**When** I open the Group details on the web
**Then** I see the Lead Unit and the Supporting Units of the current Suggestion, each unit with its reason, and preselected
**And** an `EXTERNAL` Unit carries the label "phối hợp ngoài hệ thống" ("off-system coordination")
**And** a Unit that already has an open Task in the Group shows as "đã giao" ("assigned") and cannot be selected again

**Given** the list of units being shown
**When** I drop a unit, add a non-hidden unit from the catalog, or change the Lead Unit
**Then** the change stays on the screen; no `routing_suggestion` row is edited
**And** exactly one Lead Unit is always selected, and an `EXTERNAL` Unit cannot be selected as lead

**Given** I have finished selecting units
**When** I click assign
**Then** the web opens the Task assign step in turn for each selected unit, prefilled with the Unit and the lead or supporting role: the step of FR-23 for an `IN_SYSTEM` Unit, the step of Story 12.4 for an `EXTERNAL` Unit
**And** each Task is created by a separate `assignTask` call; skipping or an error on one unit does not cancel the Tasks already created for other units

**Given** Tasks have been created for the Group
**When** the data to measure SM-R6 is read
**Then** the Suggestion is in `routing_suggestion`, while the final unit list is the set of Units of the Tasks created for the Group; the two parts are stored in two tables and do not overwrite each other
**And** the Ward Officer's decision is in the history through the event of each `assignTask` command

**Given** a Group that already has Tasks, and then the Suggestion is recomputed (for example the Admin merges more Reports)
**When** I reopen the Group details
**Then** I see the new Suggestion
**And** the system does not create, edit or withdraw any Task by itself

**Given** a `WARD_LEADER` account opens the Group details
**When** they view the Suggestion section
**Then** they see the same content, with no button to drop, add, change the lead, or assign
**And** a Ward Officer who does not own the Group calling the Group details GET gets 404

**Requirements:** FR-58, FR-23, FR-59, FR-35, FR-38 (SM-R6); AD-18. Needs: Story 12.3, Story 12.4; Epic 5 (Group details); Epic 6 (Task assign step, `assignTask`).
**To decide:** FR-58 says "the Suggestion and the final unit list are stored separately"; AD-18 says the final list is not stored separately but is the set of Units of the Tasks created. The story reads it as: stored separately means they do not overwrite each other, and no table is added for the click of assign. If the list must be stored at the moment of clicking assign (including dropped units), a write command is needed.

### Story 12.7: Owner Officer edits the Category

As an Owner Officer,
I want to edit the Category of a Report in a Group I own when the Resident picked it wrong,
So that the Routing Suggestion is recomputed with the correct category.

**Acceptance Criteria:**

**Given** a Report belonging to a Group at Received or In Progress that I own
**When** I choose another Category on the web (`POST /api/v1/officer/reports/:id/change-category`, the `changeCategory` command of Epic 4)
**Then** the new Category is saved; the history records the old category, the new category, the editor and the time
**And** in the same transaction, the Group's Routing Suggestion is recomputed with the rule set version the Group recorded at receive

**Given** a Group that already has Tasks
**When** I edit the Category
**Then** no Task is changed, and the Submitter receives no notification because the Report status does not change

**Given** the edit-category request
**When** the Category does not exist or is hidden
**Then** the backend returns 400
**And** a Group at Completed or Closed returns 409 with code `INVALID_STATE`

**Given** a Ward Officer who does not own the Report's Group
**When** they call the route above
**Then** the backend returns 404
**And** `WARD_LEADER` calling gets 403

**Requirements:** FR-58, FR-60, FR-35; AD-4, AD-7, AD-18. Needs: Story 12.3; Epic 4 (`changeCategory`); Epic 5.
**Settled 22/11/2026** (AD-4, table "Lệnh theo vai trò"): the Owner Officer edits when the Group is at Received or In Progress; the Admin does not edit after the Group is transferred. This route lives in `modules/intake`, the same module as the Admin's route (AD-4 rule 5; assumption M16).

### Story 12.8: Close an Out of Jurisdiction Group and notify the Submitters

As an Admin or an Owner Officer,
I want to close a Group that is not within the ward's jurisdiction with a note,
So that the Submitters know the Report is not handled by the ward and where to contact.

**Acceptance Criteria:**

**Given** a Group at Submitted in the Queue
**When** the Admin closes the Group with the reason "Ngoài thẩm quyền" ("Out of Jurisdiction") and an optional note (`closeOutOfJurisdiction`, `POST /api/v1/admin/groups/:id/close-out-of-jurisdiction`)
**Then** the Group moves to Closed, every Report in the Group carries status Closed, and the Group leaves the Queue
**And** each Submitter in the Group receives exactly one Closed notification with the note
**And** `settleGroup` records the Citizen-Replied milestone
**And** the history records who closed it, the time and the reason "Ngoài thẩm quyền"
**And** pending Merge Proposals that have this Group as source or target are cancelled

**Given** a Group at Received or In Progress that I own, with no open Task
**When** I close the Group on the web (`POST /api/v1/officer/groups/:id/close-out-of-jurisdiction`)
**Then** the result is the same as the criterion above
**And** the Supplement Requests of the Reports in the Group stop being open by the Epic 5 predicate when the Group moves to Closed: the Submitter can no longer answer (reuses the Epic 5 test, no new logic)

**Given** a Group that still has open Tasks, including a Declined Task not yet reviewed or an off-system coordination Task at Assigned, Accepted
**When** the Owner Officer calls the close command
**Then** the backend returns 409 with code `OPEN_TASKS_EXIST` and the Group does not change
**And** on the web the close button is locked, with the reason: the Tasks must be withdrawn or the decline reasons must be reviewed first

**Given** the close command
**When** the Admin calls it on a Group already at Received or In Progress
**Then** the backend returns 409 with code `INVALID_STATE` (AD-4 rule 3)
**And** a Ward Officer calling it on a Group still at Submitted or a Group they do not own gets 404
**And** `WARD_LEADER` calling gets 403
**And** calling on a Group already Completed or Closed returns 409 with code `INVALID_STATE`

**Given** a Group already Closed
**When** there is a command to merge Reports into the Group, assign a Task, or any command that changes status on the Group
**Then** the backend returns 409 with code `INVALID_STATE`: Closed is a terminal status, it is not reopened
**And** `applyAnalysis` creates no Merge Proposal into a Closed Group

**Given** the note on closing
**When** the stored data is viewed
**Then** the note is free text, optional; there is no field for an agency contact, a document number or a result at a higher level

**Given** a Submitter opens their Closed Report in the Mini App
**When** they view the details
**Then** they see the line "Ngoài thẩm quyền của phường" ("Outside the ward's jurisdiction"), the note if any, and the city's 1022 hotline
**And** another Resident calling GET on that Report gets 404

**Requirements:** FR-56, FR-31, FR-32, FR-35, FR-62; AD-4, AD-7, AD-20. Rejecting the closure of a Hazard Group is in Story 12.14. Needs: Epic 4 (Queue), Epic 5, Epic 6 (open Tasks), Story 7.5, Story 8.6 (`settleGroup` and the `citizenAnsweredAt` column), Story 9.2 (the FR-31 lookup screen in the Mini App). Build in wave 5, after Story 8.6. The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9.

### Story 12.9: Task Assignee reports hazardous waste from the field

As a Task Assignee in the field,
I want to report as soon as I see signs of hazardous waste, with photos,
So that handling stops and no one has to clean it up themselves.

**Acceptance Criteria:**

**Given** a Task at Assigned, Accepted or Returned where I am the Assignee, and the Group has no Flag
**When** I tap "Báo chất thải nguy hại" ("Report hazardous waste") on the mobile app, take at least one photo in the app, enter a note and send (`raiseHazard`, `POST /api/v1/assignee/tasks/:id/report-hazard`, with `Idempotency-Key`)
**Then** the Group has one `hazard_flag` row at `PENDING` and one `hazard_source` row recording the source Task Assignee, the reporter, the Task, the note, the photos and the time; the two tables are written by `core/lifecycle`
**And** every Task of an `IN_SYSTEM` Unit in the Group at Assigned, Accepted, Submitted or Returned moves to On Hold, and the status before the pause is stored on the Task
**And** the Deadline of those Tasks does not change
**And** a Declined Task not yet reviewed and an off-system coordination Task keep their status

**Given** the command above has finished
**When** the notifications and the history are viewed
**Then** the Assignee of each Task that just moved to On Hold receives one notification row of the kind "Nhiệm vụ chuyển On Hold" ("Task moved to On Hold", `TASK_ON_HOLD`), pushed through FCM with high priority and a fixed safe title; content: stop handling, do not touch the waste, leave the site
**And** each Companion of the latest submission (Story 8.8) of that Task receives one `TASK_ON_HOLD_COMPANION` row, with the same high priority, title and content
**And** tapping a `TASK_ON_HOLD_COMPANION` notification (a push notification or an item in the list) opens the notification content, not the Task
**And** the Submitters receive no notification
**And** the history records the Flag moving to Pending with its source, and each Task moving to On Hold, with the reporter as actor
**And** the Group's Routing Suggestion is recomputed

**Given** the reporter is the Assignee and the Task has no Read milestone
**When** the command runs
**Then** the Read milestone is recorded at that time

**Given** the hazardous waste report request
**When** there is no photo, no note, or a photo whose source is not `CAMERA`
**Then** the backend returns 400 and creates no Flag
**And** an `uploadId` that has been cleaned up returns code `UPLOAD_EXPIRED`

**Given** the command has run successfully once
**When** the app resends with the same `Idempotency-Key` and the same content
**Then** the backend returns the result of the first time and adds no `hazard_source`
**And** the same key with different content returns 409 with code `IDEMPOTENCY_KEY_REUSED`

**Given** a Group whose Flag is at Removed or Resolved
**When** a Task Assignee reports hazardous waste
**Then** that same `hazard_flag` row returns to `PENDING` and gets one more `hazard_source`; the unique index guarantees one Flag per Group
**And** when `raiseHazard` runs on a Group whose Flag is `PENDING` or `CONFIRMED`, the command only adds a `hazard_source`, does not change the Flag status and does not change any Task

**Given** the hazardous waste report route
**When** the Task is at Submitted, Declined, Approved, Cancelled or On Hold
**Then** the backend returns 409 with code `INVALID_STATE`
**And** a caller who is not the Assignee of the Task, including a Companion, gets 404

**Given** the Task details on the mobile app
**When** the Task is at Assigned, Accepted or Returned
**Then** the "Báo chất thải nguy hại" button shows only for the Assignee
**And** when sending fails because the network is lost, the app shows an error and lets the user resend with the same key

**Requirements:** FR-51 (source 2), FR-53, FR-33, FR-24 (notification for Companions), FR-42, FR-62, FR-35; AD-7, AD-8, AD-10, AD-14, AD-19, AD-20. This story creates by Flyway the tables `hazard_flag` (Group, status, time; a unique index of one Flag per Group) and `hazard_source` (source, reporter, Task, note, photo, time), adds to `task` the column of the status before pausing, and adds the On Hold status to the transition table of `task` (Epic 6 does not have it yet). The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 12.3; Story 0.11 (notification skeleton, FCM); Story 0.14 (mobile app receiving push); Epic 6; Epic 7 (the Task details screen on the mobile app); Story 8.8 for the Companion branch (dropped together when the team applies cut step 4).

### Story 12.10: An On Hold Task is locked from actions and shows a stop-handling warning

As a Task Assignee,
I want to clearly see that my Task is paused and I cannot act on it,
So that I leave the site and do not touch the waste.

**Acceptance Criteria:**

**Given** a Task at On Hold
**When** the Assignee calls `acceptTask`, `declineTask` or `submitEvidence`
**Then** the backend returns 409 with code `INVALID_STATE` and the Task does not change
**And** the `submitEvidence` error is not written to `idempotency_key`, so a later send can reuse the same key (AD-19)

**Given** a Task at On Hold
**When** the Ward Officer calls `approveTask` or `returnTask`
**Then** the backend returns 409 with code `INVALID_STATE`
**And** on the web, the Task row shows status On Hold with the reason "Tạm dừng do Cờ nguy hại" ("Paused due to Hazard Flag"), with no approve or return button

**Given** a Task at On Hold, including a Task that was at Submitted before the pause
**When** the Ward Officer withdraws it with a reason (`cancelTask`)
**Then** the Task moves to Cancelled (FR-43)
**And** this story adds On Hold to the source status set of `cancelTask` (Story 6.3 only has Assigned, Accepted, Returned); a Submitted Task that is not On Hold still returns 409 "Phải Nghiệm thu trước" ("Must be accepted first")
**And** the Assignee receives the withdrawal notification with the reason
**And** the `settleGroup` call is then the last open Task
**And** this On Hold to Cancelled transition is also the one Story 12.15 uses when confirming the Flag (automatic withdrawal)

**Given** the Assignee opens a Task at On Hold on the mobile app
**When** they view the details
**Then** the screen shows the red warning "Dừng xử lý, không tiếp xúc chất thải" ("Stop handling, do not touch the waste")
**And** there is no accept, decline, submit Evidence or "Báo chất thải nguy hại" button
**And** tapping the "Nhiệm vụ chuyển On Hold" notification opens this Task directly

**Given** a Task at On Hold that belongs to the Pilot Domain
**When** the Assignee views the details on the mobile app
**Then** the red warning adds the sentence "Gọi ngay cho đơn vị đang dọn để dừng lại" ("Call the unit that is cleaning now to stop it")
**And** once Story 9.15 exists and the configuration has a number, the red band adds the button "Gọi Công ty môi trường" ("Call the Environmental Company"); calling from there, the app does not ask "Đã báo được chưa?" ("Have you notified them?") and records no milestone

**Given** the mobile app's resend queue still holds an Evidence draft of a Task that has moved to On Hold or Cancelled
**When** the queue sends the draft and receives 409
**Then** the app shows the reason, keeps the draft and does not resend by itself

**Given** a Task at On Hold that is past the Deadline
**When** the Task list of the Ward Officer on the web and of the Task Assignee on the mobile app is viewed
**Then** the Task does not carry the overdue label (FR-53: the Deadline stops counting, no reminder, not overdue)

**Requirements:** FR-53, FR-42, FR-43, FR-33, FR-64 (call button on the red band); AD-19. The On Hold status is added by Epic 12 to the transition table of `cancelTask`. Needs: Story 12.9; Story 6.3 (`cancelTask`); Epic 7 (`acceptTask`, `declineTask`); Epic 8 (`submitEvidence`, `approveTask`, `returnTask`); Story 9.15 for the call button (Cut-4; when cut, the red band keeps only the sentence "Gọi ngay…").

### Story 12.11: Red Alert on the web for the Admin and the Owner Officer

As an Admin or an Owner Officer,
I want to see a red banner on every web page when a Hazard Flag is Pending,
So that I handle the Flag before anything else.

**Acceptance Criteria:**

**Given** a Group with a Flag at Pending
**When** an unlocked Admin opens any web page
**Then** the Red Alert area of the web shell shows a fixed red banner, one item per Flag: source, Category, address, time since the Flag was attached, and a button to open the Group
**And** the data comes from `GET /api/v1/admin/hazard-alerts`, which returns every `PENDING` Flag of the whole ward

**Given** a Ward Officer has the web open
**When** the web calls `GET /api/v1/officer/hazard-alerts`
**Then** only the `PENDING` Flags of the Groups where the caller is `ownerOfficer` are returned
**And** a Flag on a Group still at Submitted, with no Owner Officer yet, is seen only by the Admin
**And** after the Admin transfers ownership back, the banner shows for the new Owner Officer and disappears for the old Owner Officer

**Given** the Red Alert is not a notification row
**When** the web polls the list above, at an interval taken from `/config`
**Then** a person who logs in after the Flag was attached still sees the banner
**And** no `notification` row is inserted for the Red Alert
**And** the banner has no close button or "đã đọc" ("mark as read"); the item of a Flag only disappears when the Flag leaves `PENDING`, at the next poll

**Given** a Group that has been merged away (status `MERGED`)
**When** the web polls the list
**Then** the Flag of that Group is not in the list

**Given** a `WARD_LEADER` account
**When** it calls `GET /api/v1/officer/hazard-alerts`
**Then** the backend returns 403, and the web shows no banner for the Ward Leader
**And** `RESIDENT` and `TASK_ASSIGNEE` cannot call these two routes

**Given** the two routes are GET
**When** the test that tries to write to the DB through a GET runs
**Then** there is no write command; the photo in the banner (if any) is a signed URL issued after passing the row scope

**Requirements:** FR-51, FR-34, FR-61; AD-2, AD-3, AD-10. Needs: Story 12.9.
**To decide:** The default polling interval of the web. The PRD and the architecture do not give a value; the story makes it a setting, which the client gets through `/config`.

### Story 12.12: Hazard Flag from the AI Module's labels

As an Admin,
I want the system to automatically attach a Pending Flag when the AI Module sees signs of hazardous waste or medical waste in an image,
So that I am warned before anyone is assigned to clean it up.

**Acceptance Criteria:**

**Given** the analysis result of a Report in a Pilot Domain that has an image labelled "nguy hại" ("hazardous") or "y tế" ("medical"), and the Report's current Group is open and has no Flag
**When** `applyAnalysis` runs
**Then** in the same transaction, the Group has a `PENDING` Flag and one `hazard_source` recording source AI, the Report, the labelled images, the label and the confidence
**And** the history records an event with actor `AI`
**And** the Group's Routing Suggestion is recomputed

**Given** an AI result that arrives after the Group has been Received or In Progress and the Group has open Tasks
**When** `applyAnalysis` creates the Flag
**Then** the Tasks move to On Hold; the Assignees and Companions are notified as in Story 12.9

**Given** the Report's current Group is at Completed, Closed or Rejected
**When** `applyAnalysis` runs with the label "nguy hại" or "y tế"
**Then** no Flag is created or changed (AD-12)

**Given** a Group with a Flag at `PENDING` or `CONFIRMED`
**When** the `applyAnalysis` of another Report in the Group carries the label
**Then** the command only adds a `hazard_source`
**And** if the Flag is at Removed or Resolved, the Flag returns to `PENDING`
**And** one analysis creates a source only once

**Given** the AI Module fails, or the result has no label "nguy hại", "y tế"
**When** a Report enters the Queue
**Then** there is no automatic Flag
**And** no AI step confirms a Flag by itself, removes a Flag by itself, or rejects a Report

**Given** a `PENDING` Flag with an AI source
**When** the Admin or the Owner Officer views the Red Alert
**Then** the Flag's item also shows the label, the labelled images and the confidence
**And** if the Group is the source of a pending Merge Proposal, the item shows that Merge Proposal and the open Tasks of the target Group

**Given** the data to measure SM-C5 and SM-R5
**When** the DB is read
**Then** the AI's labels (in `image_ai_result` and `hazard_source`) and the human's confirm or remove decision (in `hazard_flag`) are in separate columns, and do not overwrite each other

**Requirements:** FR-51 (source 1), FR-50, FR-12, FR-35, FR-38; AD-9, AD-12. Needs: Story 12.9, Story 12.11; Epic 3 (`applyAnalysis`, `image_ai_result`).

### Story 12.13: Pin Groups with a Flag at the top of the Queue and the Hazard Group list

As an Admin or a Ward Officer,
I want a Group with a Pending Flag to always stand at the top of the Queue and a separate list of Hazard Groups,
So that no Hazard Group is lost in the regular list.

**Acceptance Criteria:**

**Given** the Queue has Groups carrying a `PENDING` Flag
**When** the Admin opens the Queue with any sort order and filter
**Then** those Groups stand at the top of the list with a red label, even when the filter does not match them
**And** among the pinned Groups, the Group with the oldest Flag attach time comes first
**And** when the Flag moves to Confirmed or Removed, the Group is no longer pinned
**And** once the Queue is split into status sections (Story 4.10), the pinned Groups sit above all sections, belong to none, and stay visible while the sections are collapsed (decision 53 of 23/12/2026)

**Given** the Admin opens the Hazard Group list (`GET /api/v1/admin/hazard-groups`)
**When** the backend returns the list
**Then** it has every Group with a Flag at Pending or Confirmed, whatever status the Group is in
**And** Pending Flags come first, then by oldest Flag attach time
**And** each row has the Flag status, source, Group status, Category, address, Owner Officer, Flag attach time; the list is returned as `PageResult`
**And** a Group with a Flag at Removed or Resolved, and a `MERGED` Group, are not in the list

**Given** a Ward Officer opens the Hazard Group list (`GET /api/v1/officer/hazard-groups`)
**When** the backend returns the list
**Then** it only has Groups where the caller is the Owner Officer, in the same order and the same columns as above (FR-13)

**Given** Ward Officer A
**When** they open by id the details of a Hazard Group owned by Ward Officer B
**Then** the backend returns 404
**And** the list returns no content of a hidden Report

**Given** a `WARD_LEADER` account
**When** it calls `GET /api/v1/officer/hazard-groups`
**Then** it receives the ward-wide list, in the same order and the same columns as above
**And** this story builds the query and two routes for the Admin, the Ward Officer and the Ward Leader; the Ward Leader's screen (view-only, Story 9.12) reuses this route

**Requirements:** FR-13, FR-51, FR-61; AD-2; `chot-2026-10-29.md` decision 53. The query is placed in `modules/intake` per AD-2 rule 8. Needs: Story 12.9; Epic 4 (Queue; sections in Story 4.10 or 4.11).
**Settled 22/11/2026:** AD-2 rule 8 was corrected to follow FR-13: `GET /officer/hazard-groups` is open to `WARD_OFFICER` (only the Groups they own) and `WARD_LEADER` (ward-wide), matching the criteria above; `GET /officer/queue` remains only for `WARD_LEADER` (decision file, decision 35). Story 9.12 has no 403 criterion for the Ward Officer on this route, so it needs no change.

### Story 12.14: Lock actions when a Group has a Hazard Flag

As a Ward Officer,
I want the system to block every action that sends staff to clean up or that destroys traces when a Group has a Hazard Flag,
So that no one can bypass the lock without confirming or removing the Flag.

**Acceptance Criteria:**

**Given** a Group with a Flag at Pending or Confirmed
**When** the Owner Officer assigns or reassigns a Task to an `IN_SYSTEM` Unit (`assignTask`, for FR-23 and FR-25 alike)
**Then** the backend returns 409 with code `HAZARD_LOCKED` and creates no Task
**And** on the web the assign button is locked and shows the reason "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn" ("Signs of hazardous waste: the ward coordinates with the competent Unit, staff do not clean up themselves")

**Given** a Hazard Group with a Task at Declined not yet reviewed
**When** the Owner Officer selects "không chấp nhận" ("do not accept") for the decline reason (`reviewDecline`)
**Then** the backend returns 409 with code `HAZARD_LOCKED` and the Task stays Declined
**And** "chấp nhận" ("accept") for the reason can still be done: the Task closes, stays Declined
**And** on the web the "không chấp nhận" button is locked with the reason

**Given** a Group at Submitted with a Pending Flag
**When** the Admin rejects a Report of the Group (`rejectReport`)
**Then** the backend returns 409 with code `HAZARD_LOCKED` and the Report does not change
**And** on the web the reject button is locked with the reason: the Flag must be confirmed or removed first

**Given** a Group with a Pending Flag and a Flagged Image carrying the label "nguy hại" ("hazardous") or "y tế" ("medical")
**When** the Admin chooses to discard that image (`decideFlaggedImage`)
**Then** the backend returns 409 with code `HAZARD_LOCKED`
**And** choosing to keep that image can still be done; an image not carrying the two labels above can still be discarded

**Given** a Hazard Group with no open Tasks
**When** the Admin or the Owner Officer calls `closeOutOfJurisdiction`
**Then** the backend returns 409 with code `HAZARD_LOCKED` and the Group does not move to Closed

**Given** a Hazard Group whose every Task is Approved or closed (for example, a result was just recorded for an off-system coordination Task)
**When** `settleGroup` runs
**Then** the Group does not move to Completed

**Given** a Group's Flag has just moved to Removed or Resolved
**When** the commands above are called again
**Then** the commands run under the regular rules
**And** while the Flag is at Pending or Confirmed, no parameter and no role can skip the check; an `ADMIN` calling assign Task still gets 403

**Requirements:** FR-53, FR-23, FR-25, FR-28, FR-17, FR-15, FR-56, FR-30; AD-7 (rule 3: one rejection test per condition). The criterion about Flagged Images is dropped if the team applies cut step 2. Needs: Story 12.8, Story 12.9; Epic 4 (`rejectReport`, `decideFlaggedImage`); Epic 6 (`assignTask`); Epic 7 (`reviewDecline`); Epic 3 for image labels.
**To decide:** (1) Does the assignment lock apply to `EXTERNAL` Units? FR-53 calls it the "internal assignment lock" and only cites FR-23, FR-25; the story does not lock the assignment of off-system coordination Tasks. (2) The default rule "Hazard Flag to Health Station" suggests an `IN_SYSTEM` Unit exactly when the assignment lock is closed. The story still shows the suggestion but it cannot be assigned; the ward or the team must settle the mode of the Health Station or drop this rule.

### Story 12.15: Confirm a Hazard Flag

As an Admin (for a Group at Submitted) or an Owner Officer (for a transferred Group),
I want to confirm a Flag at Pending,
So that the paused Tasks are withdrawn and the Submitters are warned.

**Acceptance Criteria:**

**Given** a Group at Received or In Progress that I own, with a `PENDING` Flag, with On Hold Tasks, and with no pending Merge Proposal
**When** I click confirm Flag on the web (`confirmHazard`, `POST /api/v1/officer/groups/:id/confirm-hazard`)
**Then** the Flag moves to `CONFIRMED`, storing the confirmer and the time
**And** every On Hold Task of the Group moves to Cancelled with the reason "Phát hiện chất thải nguy hại" ("Hazardous waste detected"), with me recorded as the actor
**And** moving On Hold to Cancelled uses the internal task-cancel step of `core/lifecycle`, the step that `cancelTask` (Story 6.3, extended in Story 12.10) also calls; `confirmHazard` does not call the `cancelTask` command (AD-7 rule 9)
**And** a Declined Task not yet reviewed and an off-system coordination Task keep their status
**And** `settleGroup` moves a Group at Received to In Progress

**Given** the confirm command has finished
**When** the notifications and the history are viewed
**Then** each Submitter in the Group receives exactly one notification of the kind "Cờ nguy hại Đã xác nhận" ("Hazard Flag Confirmed"), with safety advice
**And** if the Group has just moved from Received to In Progress, each Submitter receives exactly one more status-change In Progress notification (a different kind from the Flag kind, so it is the second row, not the third)
**And** the Assignee of each withdrawn Task receives one withdrawal notification with the reason
**And** the history records the Flag moving to Confirmed with the confirmer, and each Task moving to Cancelled; the `hazard_source` rows are not edited
**And** the Flag's item disappears from the Red Alert at the next poll, and the Routing Suggestion is recomputed

**Given** a Group at Submitted with a `PENDING` Flag and no pending Merge Proposal
**When** the Admin confirms the Flag and selects an unlocked Ward Officer as Owner Officer (`POST /api/v1/admin/groups/:id/confirm-hazard`, field `ownerOfficer`)
**Then** in the same transaction, the Group is received first through the `receiveStep` step of Story 4.3 (AD-7 rule 9), with every condition and consequence of that step: Submitted to Received, record the Owner Officer and the rule set version, the Owner Officer receives the new-Group notification
**And** then the Flag moves to `CONFIRMED` and the Group moves to In Progress
**And** per AD-10 one command run produces at most one row per recipient and kind pair: each Submitter receives one status-change notification carrying the final status (In Progress) and one "Cờ nguy hại Đã xác nhận" ("Hazard Flag Confirmed") notification, with no separate Received notification
**And** the Group leaves the Queue and is in the Owner Officer's Hazard Group list

**Given** the Admin confirms a Flag on a Group at Submitted
**When** the request is missing `ownerOfficer`, or `ownerOfficer` is not a Ward Officer, or is locked
**Then** the backend returns 400; the Group, the Flag and the Queue do not change (the rejection test of AD-4 rule 2)

**Given** a Group with a `PENDING` Flag that is the source or target of a pending Merge Proposal
**When** the Admin or the Owner Officer calls confirm
**Then** the backend returns 409 with code `MERGE_PROPOSAL_PENDING`
**And** on the web the confirm button is locked, with the reason: the Admin must confirm or dismiss the Merge Proposal first
**And** after the Admin decides the Merge Proposal, the button reopens

**Given** the confirm command
**When** the Group has no Flag, or the Flag is not at `PENDING`
**Then** the backend returns 409 with code `INVALID_STATE`
**And** the Admin calling on a Group already Received or In Progress gets 409 with code `INVALID_STATE` (AD-4 rule 3)
**And** a Ward Officer calling on a Group they do not own, or a Group still at Submitted, gets 404
**And** `WARD_LEADER` calling gets 403

**Requirements:** FR-52, FR-51, FR-43, FR-32, FR-33, FR-35, FR-38, FR-16; AD-4 (rule 2), AD-7, AD-10. The use case is placed in `modules/hazard`. This story adds the confirmer and confirmation time columns to `hazard_flag`. The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 12.9; Story 12.10 (`cancelTask` from On Hold); Epic 4 (`receiveGroup`, Merge Proposal); Epic 6 (`cancelTask`).
**To decide:** (1) The Admin confirming on a Group at Submitted: by the wording of FR-52 and the Flag table in §4.1, the Group goes Submitted, Received, then In Progress in one action; the wording of FR-52 can be read as the Submitter receiving three notifications (Received, In Progress, Hazard Flag Confirmed), while UJ-9 only says "the Group is received". The story follows AD-10 (one row per recipient and kind pair per command run): two notifications, the final status In Progress and Hazard Flag Confirmed. (2) Does the lock from a pending Merge Proposal apply when the Group is the source, or also when it is the target? The story locks both, following the wording of FR-52.

### Story 12.16: Attach a Hazard Flag by hand

As an Admin (for a Group at Submitted) or an Owner Officer (for a transferred Group),
I want to attach a Hazard Flag to a Group myself with a reason,
So that I can handle the case where the AI did not detect it or the AI Module is failing.

**Acceptance Criteria:**

**Given** a Group at Received or In Progress that I own, with no Flag or a Flag at Removed or Resolved, and with Tasks at Accepted and at Submitted
**When** I attach a Flag on the web with a reason (`raiseHazard` with a manual source, `POST /api/v1/officer/groups/:id/raise-hazard`)
**Then** the command creates a `PENDING` Flag with a manual `hazard_source` and confirms it at once in the same command; the Flag ends at `CONFIRMED`
**And** the Tasks go through On Hold and then to Cancelled with the reason "Phát hiện chất thải nguy hại" ("Hazardous waste detected"); the history records both steps of the Flag and of each Task
**And** every other consequence is the same as Story 12.15: a Group at Received moves to In Progress, the Submitters are notified, the Assignees receive the withdrawal notification
**And** the Assignees and Companions are notified "Nhiệm vụ chuyển On Hold" ("Task moved to On Hold") as in Story 12.9, with high priority
**And** the Red Alert is not raised, because the Flag does not stop at Pending
**And** the Routing Suggestion of the Group is recomputed

**Given** a Group at Submitted
**When** the Admin attaches a Flag with a reason and selects an Owner Officer (`POST /api/v1/admin/groups/:id/raise-hazard`, field `ownerOfficer`)
**Then** the Group is received first through `receiveStep` as in Story 12.15, then the Flag moves to `CONFIRMED`
**And** the Submitters receive notifications as in Story 12.15: one status-change notification carrying the final status and one Flag Confirmed notification
**And** the Routing Suggestion of the Group is recomputed
**And** a missing `ownerOfficer` returns 400 and nothing changes

**Given** the manual attach Flag request
**When** the reason is missing
**Then** the backend returns 400

**Given** a Group whose Flag is at `PENDING` or `CONFIRMED`
**When** the manual attach command runs
**Then** the command only adds one manual `hazard_source`; the Flag status does not change and a `PENDING` Flag is not confirmed by itself (FR-51)
**And** on the web the "Gắn Cờ nguy hại" ("Attach Hazard Flag") button only shows when the Group is not a Hazard Group

**Given** a Group that is the source or target of a pending Merge Proposal
**When** the manual attach is called
**Then** the backend returns 409 with code `MERGE_PROPOSAL_PENDING`

**Given** the manual attach command
**When** the Admin calls it on a Group already Received or In Progress
**Then** the backend returns 409 with code `INVALID_STATE` (AD-4 rule 3)
**And** a Ward Officer calling on a Group they do not own, or a Group still at Submitted, gets 404
**And** calling on a Group already Completed, Closed or Rejected returns 409 with code `INVALID_STATE`
**And** `WARD_LEADER` calling gets 403

**Given** the Group's Reports carry the label "đang phân tích" ("analyzing") or "chưa phân tích" ("not analyzed")
**When** the Admin or the Owner Officer attaches a Flag by hand
**Then** the action runs normally (FR-12)

**Requirements:** FR-51 (source 3), FR-52, FR-12, FR-43, FR-35; AD-4 (rule 2), AD-7. The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 12.15.
**To decide:** FR-52 only says the confirm button and the remove button are locked while a Merge Proposal is pending. A manual Flag attach includes the confirm step (and receive, if the Group is at Submitted), so the story locks this action too. The team must confirm.

### Story 12.17: Remove a Flag that is Pending

As an Admin (for a Group at Submitted) or an Owner Officer (for a transferred Group),
I want to remove a Pending Flag when inspection finds no hazardous waste,
So that the Group and the Tasks return to the regular flow.

**Acceptance Criteria:**

**Given** a `PENDING` Flag where every source recorded since the latest time the Flag entered `PENDING` is the AI Module or Grouping, and the Group has no pending Merge Proposal
**When** the Admin (Group at Submitted, `POST /api/v1/admin/groups/:id/remove-hazard`) or the Owner Officer (`POST /api/v1/officer/groups/:id/remove-hazard`) removes the Flag at the desk, with a reason and at least one existing photo of a Report in the Group as proof (`removeHazard`)
**Then** the Flag moves to `REMOVED`, storing the remover, the time, the reason and the proof photo
**And** the Flag's item disappears from the Red Alert, the Group is no longer pinned in the Queue, and the locks of Story 12.14 open
**And** the Submitters receive no notification
**And** the history records the remove event; the `hazard_source` rows are not edited; the Routing Suggestion is recomputed

**Given** a `PENDING` Flag with at least one source that is not the AI Module or Grouping (for example a Task Assignee reporting from the field)
**When** the Owner Officer removes the Flag
**Then** at least one new photo taken at the site is required, uploaded through the web with source `WEB_CAPTURE`, with time and location
**And** a missing new photo, or a photo without location, returns 400 and the Flag does not change
**And** the remove-Flag screen works on a phone browser (NFR-7)

**Given** a Group with On Hold Tasks
**When** the Flag is removed
**Then** each Task returns to exactly the status it had before the pause (Assigned, Accepted, Submitted or Returned)
**And** the Assignee receives a high-priority notification that the Task has returned
**And** a Task returning to Assigned has `readClockStartedAt` reset
**And** the history records each Task returning

**Given** an On Hold Task that is past the Deadline
**When** the Owner Officer removes the Flag
**Then** a new Deadline for that Task is required in the same request; missing, or a new Deadline in the past, returns 400 and nothing changes
**And** the new Deadline is recorded in the history and is in the notification to the Assignee
**And** this is inside `removeHazard`, and does not depend on the change-Deadline feature of FR-22
**And** a Task not yet past its Deadline keeps the old Deadline

**Given** the remove-Flag request
**When** the reason is missing, or the existing proof photo does not belong to the Group or has been discarded
**Then** the backend returns 400

**Given** a Group that is the source or target of a pending Merge Proposal
**When** remove Flag is called
**Then** the backend returns 409 with code `MERGE_PROPOSAL_PENDING`, and on the web the remove button is locked with the reason

**Given** the remove-Flag command
**When** the Group has no Flag, or the Flag is at Removed or Resolved
**Then** the backend returns 409 with code `INVALID_STATE`
**And** the Admin calling on a transferred Group gets 409 with code `INVALID_STATE` (AD-4 rule 3)
**And** a Ward Officer calling on a Group they do not own, or a Group still at Submitted, gets 404
**And** `WARD_LEADER` calling gets 403

**Requirements:** FR-52, FR-53, FR-33, FR-40, FR-63, FR-35, FR-38; AD-7, AD-13, AD-14; NFR-7. This story adds to `hazard_flag` the columns of the removal (remover, time, reason, proof photo). The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 12.9; Story 12.14 (the locks that are opened).
**To decide:** (1) Is removal at the desk required to choose an existing photo? FR-52 says "choose an existing photo of the Report as proof", UJ-9 only says the reason; the story requires at least one photo. (2) A `PENDING` Flag with an extra manual-attach source: FR-52 does not say; the story requires a new photo, as when there is a Task Assignee source.

### Story 12.18: Remove a Confirmed Flag

As an Owner Officer,
I want to remove a Confirmed Flag when I go to the site and find no hazardous waste,
So that the Group returns to the regular flow and the Submitters are corrected.

**Acceptance Criteria:**

**Given** a Group I own that has a `CONFIRMED` Flag
**When** I remove the Flag on the web with a reason and at least one new photo taken at the site, source `WEB_CAPTURE`, with time and location (`removeHazard`)
**Then** the Flag moves to `REMOVED`, storing the remover, the time, the reason and the photo
**And** the Tasks that were Cancelled at confirmation stay Cancelled
**And** the assignment lock opens: I can assign new Tasks to the Group
**And** the command calls `settleGroup`, and the Group moves to Completed when it meets the general condition of Story 8.6: no open Tasks, no Flag at Pending or Confirmed, and at least one Approved Task (a Task that was Cancelled at confirmation does not count, so a Group with only Cancelled Tasks stays In Progress)
**And** the history records the remove event; the Routing Suggestion is recomputed

**Given** a `CONFIRMED` Flag has just been removed
**When** the notifications are viewed
**Then** each Submitter in the Group, being those who received the warning at confirmation or at merge, receives exactly one correction notification

**Given** the remove `CONFIRMED` Flag request
**When** the reason is missing, the new photo is missing, or only an existing photo of the Report is sent
**Then** the backend returns 400 and the Flag does not change

**Given** a `CONFIRMED` Flag
**When** `ADMIN` calls remove
**Then** the backend returns 403
**And** a Ward Officer who does not own the Group gets 404
**And** `WARD_LEADER` gets 403

**Given** a Flag already at Removed
**When** there is a new source (AI Module, Task Assignee, Grouping or manual attach)
**Then** the Flag returns to Pending as for a Group with no Flag (FR-51)

**Requirements:** FR-52, FR-53, FR-32, FR-35; AD-7, AD-14; NFR-7. The screen works on a phone browser. The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 12.15, Story 12.17; Story 8.6 (`settleGroup`).

### Story 12.19: Record Hazard Closure

As an Owner Officer,
I want to record Hazard Closure with a site photo and a conclusion, after the hazardous waste has been collected off-system,
So that the Group is completed or returns to the regular assignment flow.

**Acceptance Criteria:**

**Given** a Group I own that has a `CONFIRMED` Flag and no open Tasks
**When** I record Hazard Closure on the web (`closeHazard`, `POST /api/v1/officer/groups/:id/close-hazard`) with at least one site photo taken directly (source `WEB_CAPTURE`, with time and location) and the conclusion "hiện trường sạch" ("site clean")
**Then** the Flag moves to `RESOLVED`; the photo, the conclusion, the note (if any), the recorder and the time are stored in the `closure` fields of `hazard_flag`
**And** `settleGroup` moves the Group to Completed, recording the Citizen-Replied milestone, even when the Group has no Approved Task (FR-55; a test for this branch)
**And** the Routing Suggestion of the Group is recomputed
**And** each Submitter receives exactly one Completed notification with the closure photo
**And** the history records the Hazard Closure with the conclusion

**Given** a Group with a `CONFIRMED` Flag and open Tasks (a Declined Task not yet reviewed or an off-system coordination Task)
**When** I record the conclusion "hiện trường sạch"
**Then** the Flag moves to `RESOLVED` and the Group stays In Progress
**And** the Submitters do not yet receive the Completed notification
**And** when the last open Task closes, `settleGroup` moves the Group to Completed without requiring an Approved Task

**Given** a Group I own that has a `CONFIRMED` Flag
**When** I record the conclusion "còn chất thải thông thường" ("ordinary waste remains")
**Then** the Flag moves to `RESOLVED` and the Group stays In Progress
**And** the assignment lock opens: I can assign a Task to clean up the rest through the regular flow
**And** the Submitters do not receive the Completed notification
**And** `settleGroup` does not set Completed in this command itself, even if the Group already had an Approved Task before; the Group only moves to Completed when a Task assigned after this closure is Approved and no open Task remains (a test for this branch)

**Given** a Task assigned after recording the conclusion "còn chất thải thông thường", and the Assignee has submitted Evidence
**When** the Ward Officer opens the Acceptance screen of that Task
**Then** the Hazard Closure photo is in the before-photo section, next to the after-photo of the Evidence (FR-30)

**Given** the record Hazard Closure request
**When** the photo is missing, the photo was not taken directly or has no location, or the conclusion is not one of the two allowed values
**Then** the backend returns 400 and the Flag does not change
**And** the note is optional; there is no separate field for a record, a voucher or the name of the collecting unit

**Given** the `closeHazard` command
**When** the Flag is not at `CONFIRMED`
**Then** the backend returns 409 with code `INVALID_STATE`
**And** `ADMIN` and `WARD_LEADER` calling get 403
**And** a Ward Officer who does not own the Group gets 404

**Given** a Ward Officer opens this screen on a phone browser
**When** they tap take photo
**Then** the browser opens the camera through `<input type="file" accept="image/*" capture>`, and the location is taken from the browser's Geolocation (NFR-7)

**Requirements:** FR-55, FR-53, FR-30, FR-32, FR-35, FR-62; AD-2, AD-7, AD-14; NFR-7. This story adds to `hazard_flag` the `closure` columns (photo, conclusion, note, recorder, time) and extends `settleGroup` of Story 8.6 per FR-55 (the hazard Group branch, the two hook points that Story 8.6 leaves), without changing the general condition of Story 8.6. The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 12.15; Epic 8 (the Acceptance screen, `settleGroup`, Story 8.6).
**To decide:** The conclusion "hiện trường sạch" when the Group still has open Tasks: FR-55 only covers the case of no open Tasks. The story moves the Flag to Resolved and keeps the Group In Progress, then to Completed when the last open Task closes. This must be settled together with the Completed condition of Story 8.6, which already declares the general rule (no open Tasks, no open Hazard Flag, at least one Approved Task) and treats the two exceptions of this story as hook points.

### Story 12.20: Merge a Group that has a Hazard Flag

As an Admin,
I want the Hazard Flag to follow the Report when I merge groups,
So that merging does not lose the warning and no one keeps cleaning up in the target Group.

**Acceptance Criteria:**

**Given** a source Group at Submitted with a `PENDING` Flag, and a target Group at Received or In Progress with no Flag or a Flag at Removed or Resolved
**When** the Admin merges the source Group into the target Group (`mergeGroups`, or confirming a Merge Proposal with `decideMergeProposal`)
**Then** in the same transaction, the target Group has a `PENDING` Flag with one `hazard_source` recording source Grouping and the source Group id
**And** every Task of an `IN_SYSTEM` Unit in the target Group at Assigned, Accepted, Submitted or Returned moves to On Hold; the Assignees and Companions are notified as in Story 12.9
**And** the Red Alert shows the target Group's Flag and no longer shows the source Group's Flag
**And** the history records the target Group's Flag with the Grouping source; the target Group's Routing Suggestion is recomputed

**Given** both Groups are at Submitted, the source Group has a `PENDING` Flag
**When** the Admin merges
**Then** the target Group has a `PENDING` Flag and is pinned at the top of the Queue

**Given** a target Group that already has a Flag at `PENDING` or `CONFIRMED`
**When** the Admin merges into it a source Group with a `PENDING` Flag
**Then** the target Group's Flag only gets one more `hazard_source`; the Flag status does not change

**Given** a source Group with a Flag at Removed
**When** the Admin merges into the target Group
**Then** the source Group's Flag is not transferred; the target Group's Flag and Tasks do not change

**Given** a target Group with a `CONFIRMED` Flag
**When** a Report is merged into the target Group, whether or not the source Group has a Flag
**Then** the Submitter of that Report receives exactly one notification with safety advice, along with the status notification of the target Group

**Given** a target Group with a `PENDING` Flag
**When** a Report with no Flag is merged in
**Then** the Submitter of that Report receives no notification about the Flag

**Requirements:** FR-51 (source 4), FR-50, FR-14, FR-32, FR-53, FR-35; AD-7, AD-12. The notification kind is added to the enum of `core/notification`; the wording belongs to Epic 9. Needs: Story 12.9, Story 12.11, Story 12.13, Story 12.15; Epic 4 (`mergeGroups`, `decideMergeProposal`).
**To decide:** The PRD does not say what happens to the Flag when the Admin splits a Report out of a Group that has a Flag (`splitReports`), even when that Report's own image carries the label "nguy hại" ("hazardous"). The story does not change `splitReports`: the new Group has no Flag, the Flag stays in the old Group. This is a place where a warning could be missed; it must be settled.

### Story 12.21: Submitter sees the hazardous waste label and safety advice

As a Submitter,
I want to see that my Report involves hazardous waste and what to do to stay safe,
So that I do not touch or clean it up myself.

**Acceptance Criteria:**

**Given** my Report belongs to a Group whose Flag is at Confirmed
**When** I open the Report list or details in the Mini App
**Then** the Report carries the label "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng" ("Hazardous waste present, the ward is coordinating with the competent unit")
**And** the details show safety advice (do not touch, do not clean up yourself) with the numbers 115 and 114

**Given** the Group's Flag is at Pending
**When** I open the Report
**Then** there is no label and no advice about hazardous waste

**Given** a Confirmed Flag has just been removed or has just moved to Resolved
**When** I reopen the Report
**Then** the label and the advice no longer show

**Given** the `/resident` DTO for the Report
**When** the response is read
**Then** there is only one field telling whether the Group has a Confirmed Flag
**And** there is no Flag source, no photo of other people, no Task Assignee name, no Handling Unit and no Task content

**Given** another Resident
**When** they call GET on my Report
**Then** the backend returns 404

**Requirements:** FR-31, FR-32; AD-2. The notifications to the Submitter are inserted by the commands of Stories 12.15, 12.16, 12.18, 12.20; the notification wording is kept by Epic 9. Needs: Story 12.15, Story 12.18, Story 12.19; Epic 9 (the FR-31 lookup screen in the Mini App).

### Story 12.22: Browser notification and sound for a new Red Alert

As an Admin or an Owner Officer,
I want the browser to play a notification and a sound when there is a new Red Alert,
So that I know even when I have another tab open.

**Acceptance Criteria:**

**Given** I am logged in to the web with an Admin or Ward Officer account
**When** I click the button to turn on browser notifications
**Then** the web asks for the browser's notification permission; the web does not ask by itself without a user action

**Given** the browser has allowed notifications
**When** the periodic poll of the Red Alert returns a `PENDING` Flag that this session has not yet seen
**Then** the web plays a browser notification and a sound for that Flag
**And** clicking the notification opens the corresponding Group

**Given** a `PENDING` Flag already announced in this session
**When** later polls still return that Flag
**Then** the web does not replay the notification or the sound

**Given** the browser has not allowed or has denied notifications
**When** there is a new Red Alert
**Then** the red banner still shows as in Story 12.11; no error shows
**And** the system does not send SMS, email or Zalo

**Given** a `WARD_LEADER` account
**When** it uses the web
**Then** there is no turn-on button, no browser notification and no sound

**Requirements:** FR-51. Cut tier: Cut-8. Needs: Story 12.11.

### Story 12.23: Suggest editing the Category based on the Image Label

As an Admin or an Owner Officer,
I want to be suggested to edit the Category when the AI's Image Label shows the Resident picked the wrong Domain,
So that the Report goes through the right routing rule table.

**Acceptance Criteria:**

**Given** a Report with an image carrying the Image Label "rác" ("trash") or "thoát nước" ("drainage"), where the Domain matching the label differs from the Domain the Resident chose, and the confidence exceeds the threshold set in a setting
**When** the Admin opens the Report in the Queue, or the Owner Officer opens the Report in the Group details
**Then** the web shows a Category edit suggestion: the label, the confidence and the Domain matching the label
**And** the suggestion is derived at read time by the output schema of `/admin` and `/officer` from the stored Image Label and the threshold; no table stores the suggestion (AD-11)
**And** the mapping from label to Domain comes from the deployment configuration

**Given** a suggestion is showing
**When** the user agrees and chooses a Category belonging to the suggested Domain
**Then** the web calls the existing edit-category command (`changeCategory`: the Epic 4 route for the Admin, the Story 12.7 route for the Owner Officer), and the Routing Suggestion is recomputed
**And** once the Report's Domain equals the label's Domain, the suggestion no longer shows

**Given** a suggestion is showing
**When** the user ignores it
**Then** the Category does not change: the Image Label does not change the Category by itself, does not choose a Handling Unit by itself, and is not an input of routing

**Given** an Image Label in the same Domain as the Category the Resident chose, a confidence not exceeding the threshold, an image with no Image Label, or the AI Module failing
**When** the Report is opened
**Then** there is no suggestion; the Routing Suggestion is still there

**Given** the data after the category edit
**When** the DB is read
**Then** the AI's Image Label and the final Category are in two separate places, and do not overwrite each other

**Given** a Report or Group details GET that has this suggestion field
**When** the caller is out of scope, or the Report is hidden
**Then** the backend returns 404 for an out-of-scope id, and returns no suggestion for a hidden Report

**Requirements:** FR-58, FR-60, FR-13; AD-11, AD-16. Cut tier: Cut-8. Needs: Story 12.7; Epic 3 (Image Label in `image_ai_result`); Epic 4 (`changeCategory`, the Report screen in the Queue).
**To decide:** (1) AD-11 only says the `/officer` schema derives the suggestion, while FR-13, FR-58 and UJ-2 let the Admin see the suggestion in the Queue; the story does it for `/admin` too. (2) UJ-2 says the system suggests changing to a specific Category ("Cống, mương tắc"; "Blocked sewer, ditch"), while FR-60 puts the Image Label at the Domain level; the story suggests the Domain and lets the user choose the Category. (3) Open question 30: the rate of wrong suggestions must be measured before turning it on.
