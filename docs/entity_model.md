# Entity Model

**Project:** Meeting & Workshop Management System
**Source:** [Requirements](requirements.md)
**Date:** 2026-05-13

---

## Entity Relationship Diagram

```mermaid
erDiagram
    USER ||--o{ MEETING_TEMPLATE : "creates"
    USER ||--o{ MEETING : "organizes"
    USER ||--o{ INVITATION : "receives"
    USER ||--o{ NOTE : "writes"
    USER |o--o{ ACTION_ITEM : "assigned to"
    MEETING_TEMPLATE ||--o{ TEMPLATE_ITEM : "contains"
    MEETING_TEMPLATE |o--o{ MEETING : "spawns"
    MEETING ||--o{ AGENDA_ITEM : "contains"
    MEETING ||--o{ INVITATION : "sends"
    MEETING ||--o{ NOTE : "captures"
    MEETING ||--o{ ACTION_ITEM : "produces"
    AGENDA_ITEM |o--o{ NOTE : "referenced by"
```

---

### USER

Represents an authenticated system user who can act as organizer, facilitator, or participant.

| Attribute     | Description                        | Data Type | Length/Precision | Validation Rules      |
|---------------|------------------------------------|-----------|------------------|-----------------------|
| id            | Unique identifier                  | Long      | 19               | Primary Key, Sequence |
| email         | Login email address                | String    | 100              | Not Null, Format: Email, Unique |
| display_name  | Name shown in the UI               | String    | 100              | Not Null              |
| password_hash | Bcrypt hash of the user's password | String    | 255              | Not Null              |
| created_at    | Timestamp of account creation      | DateTime  | -                | Not Null              |

---

### MEETING_TEMPLATE

Reusable meeting structure created by an organizer for repeated use.

| Attribute   | Description                            | Data Type | Length/Precision | Validation Rules                  |
|-------------|----------------------------------------|-----------|------------------|-----------------------------------|
| id          | Unique identifier                      | Long      | 19               | Primary Key, Sequence             |
| title       | Name of the template                   | String    | 100              | Not Null                          |
| description | Optional purpose or usage notes        | String    | 500              | Optional                          |
| created_by  | User who created the template          | Long      | 19               | Not Null, Foreign Key (USER.id)   |
| created_at  | Timestamp of template creation         | DateTime  | -                | Not Null                          |

---

### TEMPLATE_ITEM

A single agenda item defined within a meeting template, including its time budget.

| Attribute         | Description                           | Data Type | Length/Precision | Validation Rules              |
|-------------------|---------------------------------------|-----------|------------------|-------------------------------|
| id                | Unique identifier                     | Long      | 19               | Primary Key, Sequence         |
| template_id       | Owning template                       | Long      | 19               | Not Null, Foreign Key (MEETING_TEMPLATE.id) |
| title             | Short label for the agenda item       | String    | 100              | Not Null                      |
| time_limit_minutes| Allocated time in minutes             | Integer   | 10               | Not Null, Min: 1, Max: 480    |
| expected_outcome  | Desired result at end of this item    | String    | 500              | Optional                      |
| sort_order        | Position of the item within the template | Integer | 10              | Not Null, Min: 0              |

---

### MEETING

A scheduled, live, or completed meeting instance, optionally derived from a template.

| Attribute    | Description                                          | Data Type | Length/Precision | Validation Rules                            |
|--------------|------------------------------------------------------|-----------|------------------|---------------------------------------------|
| id           | Unique identifier                                    | Long      | 19               | Primary Key, Sequence                       |
| title        | Name of the meeting                                  | String    | 100              | Not Null                                    |
| template_id  | Source template (if created from one)                | Long      | 19               | Optional, Foreign Key (MEETING_TEMPLATE.id) |
| organizer_id | User responsible for the meeting                     | Long      | 19               | Not Null, Foreign Key (USER.id)             |
| scheduled_at | Planned date and time of the meeting                 | DateTime  | -                | Not Null                                    |
| location     | Physical location or virtual meeting URL             | String    | 200              | Optional                                    |
| status       | Lifecycle state of the meeting                       | String    | 20               | Not Null, Values: DRAFT, SCHEDULED, LIVE, COMPLETED, CANCELLED |
| public_token | Token enabling unauthenticated public agenda access  | String    | 64               | Optional                                    |

---

### AGENDA_ITEM

An agenda item belonging to a specific meeting instance, tracking live execution state.

| Attribute          | Description                               | Data Type | Length/Precision | Validation Rules                  |
|--------------------|-------------------------------------------|-----------|------------------|-----------------------------------|
| id                 | Unique identifier                         | Long      | 19               | Primary Key, Sequence             |
| meeting_id         | Owning meeting                            | Long      | 19               | Not Null, Foreign Key (MEETING.id)|
| title              | Short label for the agenda item           | String    | 100              | Not Null                          |
| time_limit_minutes | Allocated time in minutes                 | Integer   | 10               | Not Null, Min: 1, Max: 480        |
| status             | Execution state during or after the meeting | String  | 20               | Not Null, Values: PENDING, ACTIVE, COMPLETED, SKIPPED |
| sort_order         | Position of the item within the meeting   | Integer   | 10               | Not Null, Min: 0                  |

---

### INVITATION

Records that a specific user has been invited to a meeting and their current response.

| Attribute  | Description                              | Data Type | Length/Precision | Validation Rules                   |
|------------|------------------------------------------|-----------|------------------|------------------------------------|
| id         | Unique identifier                        | Long      | 19               | Primary Key, Sequence              |
| meeting_id | Meeting the invitation belongs to        | Long      | 19               | Not Null, Foreign Key (MEETING.id) |
| user_id    | Invited user                             | Long      | 19               | Not Null, Foreign Key (USER.id)    |
| role       | Role the user will play in the meeting   | String    | 20               | Not Null, Values: ORGANIZER, FACILITATOR, PARTICIPANT |
| status     | Invitation response state                | String    | 20               | Not Null, Values: PENDING, ACCEPTED, DECLINED |

**Constraints:** The combination of meeting_id and user_id must be unique.

---

### NOTE

A text note recorded by a participant during a meeting, optionally linked to an agenda item.

| Attribute      | Description                                  | Data Type | Length/Precision | Validation Rules                        |
|----------------|----------------------------------------------|-----------|------------------|-----------------------------------------|
| id             | Unique identifier                            | Long      | 19               | Primary Key, Sequence                   |
| meeting_id     | Meeting this note belongs to                 | Long      | 19               | Not Null, Foreign Key (MEETING.id)      |
| author_id      | User who wrote the note                      | Long      | 19               | Not Null, Foreign Key (USER.id)         |
| agenda_item_id | Agenda item the note is linked to (optional) | Long      | 19               | Optional, Foreign Key (AGENDA_ITEM.id)  |
| content        | Text content of the note                     | String    | 2000             | Not Null                                |
| created_at     | Timestamp when the note was saved            | DateTime  | -                | Not Null                                |

---

### ACTION_ITEM

An outcome or follow-up task recorded for a completed meeting, optionally assigned to a user.

| Attribute   | Description                                 | Data Type | Length/Precision | Validation Rules                   |
|-------------|---------------------------------------------|-----------|------------------|------------------------------------|
| id          | Unique identifier                           | Long      | 19               | Primary Key, Sequence              |
| meeting_id  | Meeting that produced this action item      | Long      | 19               | Not Null, Foreign Key (MEETING.id) |
| description | Description of the action to be taken       | String    | 500              | Not Null                           |
| assignee_id | User responsible for completing the action  | Long      | 19               | Optional, Foreign Key (USER.id)    |
| due_date    | Target completion date                      | Date      | -                | Optional                           |
| created_at  | Timestamp when the action item was recorded | DateTime  | -                | Not Null                           |
