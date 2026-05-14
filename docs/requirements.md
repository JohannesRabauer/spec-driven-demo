# Requirements Catalog

**Project:** Meeting & Workshop Management System
**Source:** [Vision](vision.md)
**Date:** 2026-05-13

---

## Functional Requirements

| ID     | Title                        | User Story                                                                                                                                        | Priority | Status |
|--------|------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-001 | Create Meeting Template      | As an Organizer, I want to create meeting templates with agenda items, time limits, and expected outcomes so that meetings can be run in a repeatable and structured way. | High     | Open   |
| FR-002 | Edit Meeting Template        | As an Organizer, I want to edit existing templates so that I can improve them based on meeting experience.                                        | High     | Open   |
| FR-003 | Reuse Template for Meeting   | As an Organizer, I want to create a new meeting from an existing template so that I can reduce preparation time.                                  | High     | Open   |
| FR-004 | Schedule a Meeting           | As an Organizer, I want to schedule a meeting with a date, time, and location so that participants know when and where to join.                   | High     | Open   |
| FR-005 | Invite Participants          | As an Organizer, I want to invite participants to a scheduled meeting so that the right people are notified and prepared.                         | High     | Open   |
| FR-006 | Start and Run Live Meeting   | As a Facilitator, I want to start a live meeting and advance through agenda items so that the meeting follows the planned structure.              | High     | Open   |
| FR-007 | Track Agenda Item Timer      | As a Facilitator, I want to see a countdown timer per agenda item so that the meeting stays within its defined time limits.                       | High     | Open   |
| FR-008 | Mark Agenda Item Status      | As a Facilitator, I want to mark agenda items as complete or skipped so that actual progress is tracked during execution.                         | Medium   | Open   |
| FR-009 | Take Meeting Notes           | As a Participant, I want to take and save notes during a meeting so that important information is captured alongside the agenda.                  | High     | Open   |
| FR-010 | Record Meeting Outcomes      | As an Organizer, I want to record defined outcomes and action items for a completed meeting so that decisions are documented and traceable.        | High     | Open   |
| FR-011 | View Meeting Summary         | As a Participant, I want to view the meeting summary after it ends so that I can review what was discussed, decided, and assigned.                | Medium   | Open   |
| FR-012 | Access Public Agenda         | As a Viewer, I want to access a shared meeting agenda without an account so that I can see what will be covered without needing to register.     | Medium   | Open   |

---

## Non-Functional Requirements

| ID      | Title                  | Requirement                                                                                    | Category     | Priority | Status |
|---------|------------------------|------------------------------------------------------------------------------------------------|--------------|----------|--------|
| NFR-001 | Page Load Time         | All page loads must complete within 2 seconds under normal load (up to 50 concurrent users).   | Performance  | High     | Open   |
| NFR-002 | Timer Accuracy         | Agenda item countdown timers must update within 1 second of actual elapsed time.               | Performance  | High     | Open   |
| NFR-003 | Concurrent Meetings    | The system must support at least 20 simultaneous active meeting sessions without degradation.  | Scalability  | Medium   | Open   |
| NFR-004 | Availability           | The system must maintain 99.5% uptime during business hours (08:00–20:00 local time).          | Availability | High     | Open   |
| NFR-005 | Data Retention         | Meeting notes, outcomes, and agendas must be stored and retrievable for at least 24 months.    | Reliability  | Medium   | Open   |
| NFR-006 | Access Isolation       | Private meeting notes and participant lists must not be accessible to unauthenticated users.   | Security     | High     | Open   |

---

## Constraints

| ID    | Title                  | Constraint                                                                                                 | Category  | Priority | Status |
|-------|------------------------|------------------------------------------------------------------------------------------------------------|-----------|----------|--------|
| C-001 | Browser Support        | The application must run in Chrome, Firefox, and Safari (latest 2 major versions) without browser plugins. | Technical | High     | Open   |
| C-002 | Authentication Required | All write operations (creating templates, running meetings, taking notes) must require authenticated users. | Technical | High     | Open   |
| C-003 | Public Agenda Access   | Shared public meeting agendas must be accessible without requiring viewer registration or login.            | Business  | High     | Open   |
| C-004 | Real-Time Updates      | Live meeting state (timer, current agenda item) must be reflected to all participants within 3 seconds without manual refresh. | Technical | High     | Open   |
