![From Prompt to Production](thumbnail.png)

# From Prompt to Production: Building a Full Java App with AI Unified Process

> Live session: [youtube.com/live/4Fw4Qne9z8E](https://youtube.com/live/4Fw4Qne9z8E)
> Co-presented with [@simonmartinelli](https://github.com/simonmartinelli)

Most software starts with requirements that slowly turn into code. This session takes a different approach.

We start with a clear specification and build a full Java application live, using the AI Unified Process as the guiding method.

Together, we implement a real meeting management system using Spring Boot, Vaadin, JOOQ for persistence, Google login for authentication, and deployment to fly.io.

---

## Vision

We organize structured meetings and workshops.
We need a system to prepare, run, and track meetings in a guided and repeatable way.

The system should support planning and live execution of meetings based on reusable templates with agendas, time limits, notes, and defined outcomes.

**Actors**
- **Organizer** — Creates templates and runs meetings
- **Participant** — Takes notes and follows the agenda
- **Facilitator** — Guides execution and tracks progress
- **Viewer** — Accesses shared public meeting agendas

---

## What You Will See

We begin with a structured specification for a meeting system. From there, we build a working application that supports:

- Meeting templates with agendas and time limits
- Planning mode to prepare and adjust meetings
- Execution mode that guides the meeting step by step
- Timers for each agenda section
- Required notes before a section can be completed
- Outcomes such as Done or Needs Follow Up
- Persistent storage and shared public agenda views

---

## Why This Matters

Most teams treat specifications as suggestions. Here, the specification drives the system.

Using the AI Unified Process, we explore what changes when structure comes first and implementation follows it directly.

You will see where this approach works well, where it creates tension, and where human design decisions are still essential.

---

## Who This Is For

This session is for developers and architects who want a clearer link between specification and implementation, and a practical look at modern Java development with Spring Boot and Vaadin in a real system context.

---

## What You Will Get

By the end, you will have seen a complete path from specification to running software, and a concrete example of how the AI Unified Process can shape real-world system design and implementation.

---

## Roadmap

### Setup

- [ ] Create account and set up [Neon](https://neon.com) for the PostgreSQL database
- [ ] Create account and set up [fly.io](https://fly.io) for application hosting
- [ ] Create account, activate [Google Cloud Console](https://console.cloud.google.com) and configure Google Auth Platform Client
- [ ] Bootstrap the project from [vaadin-jooq-template](https://github.com/martinellich/vaadin-jooq-template) or generate it with [vaadin-jooq-archetype](https://github.com/martinellich/vaadin-jooq-archetype)

### Phase 1 — Inception

- [ ] Define the Business Requirements Catalog
- [ ] Align stakeholders on scope and goals
- [ ] Plan the test strategy
- [ ] Run quick iterations and collect early feedback

### Phase 2 — Elaboration

- [ ] Create Business Use Case Diagrams
- [ ] Define the Entity Model
- [ ] Create System Use Case Diagrams with business validation
- [ ] Develop test cases

### Phase 3 — Construction

- [ ] Write detailed System Use Case Specifications
- [ ] Generate application code with AI agent
- [ ] Implement unit and integration tests
- [ ] Developer review and iterative refinement

### Phase 4 — Transition

- [ ] User acceptance testing
- [ ] Continuous delivery and stakeholder feedback integration
- [ ] Production optimization
- [ ] Continuous improvement

---

## Tech Stack

| Concern | Technology |
|---|---|
| Framework | [Spring Boot](https://spring.io/projects/spring-boot) |
| UI | [Vaadin](https://vaadin.com) |
| Persistence | [JOOQ](https://www.jooq.org) |
| Database | [Neon PostgreSQL](https://neon.com) |
| Authentication | Google Login |
| Hosting | [fly.io](https://fly.io) |

---

## Resources

- [AI Unified Process Marketplace](https://github.com/AI-Unified-Process/marketplace) — Claude Code extensions and prompts
- [Vaadin Claude Plugin](https://github.com/vaadin/claude-plugin) — Claude plugin for Vaadin development
- [vaadin-jooq-archetype](https://github.com/martinellich/vaadin-jooq-archetype) — Maven archetype used to bootstrap this project
