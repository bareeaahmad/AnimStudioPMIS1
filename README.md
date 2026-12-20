# ANIMORA STUDIO - Project Management Information System (Android)

A mobile app for an animation studio where employees log in, see their assigned projects, and track production progress (Script, Storyboard, Animation, Editing).
Built in **Java + XML** with Android Studio for the **Mobile App Development** course.

**Student:** Bareea Ahmad (24-arid-1018)

| Assignment | Content |
|---|---|
| Assignment 2 | Common screens: Splash, Login, Register, Forgot/Reset Password, Home, Profile |
| **Assignment 3** | **Adapters, SQLite data source, menus, tabs and navigation drawer** (added on top of Assignment 2) |

## Demo Login

| Field | Value |
|---|---|
| Email | `admin@animora.com` |
| Password | `123456` |

Authentication is simulated locally (hardcoded). Password recovery is simulated: after the message, the app opens the Reset Password screen as the email link would.

---

## Assignment 3: New Features

### Data source: SQLite (internal database)
`DatabaseHelper` creates a local database `animora.db` with three tables, filled with starter data on first launch:

| Table | Columns |
|---|---|
| `projects` | id, name, script, storyboard, animation, editing (progress %), deadline |
| `tasks` | id, title, project_id, done |
| `members` | id, name, role, project_id |

Full CRUD is implemented: add (+ button), read (lists), update (edit, mark done, complete stage) and delete. Data survives closing the app.

### Adapters
Custom `RecyclerView.Adapter` classes display the database rows as cards:
`ProjectAdapter` (progress bars), `TaskAdapter` (done tasks are crossed out) and `MemberAdapter`.

### Menus

| Menu | How to open | Actions |
|---|---|---|
| **Options menu** (toolbar) | Top bar of the Workspace | Search (live filter), Sort A-Z, Refresh, About, Logout |
| **Popup menu** | The three dots on a card | Projects: Edit, Complete current stage. Tasks: Mark done, Edit. Team: Edit |
| **Context menu** | Long-press a card | Details, Delete (with confirmation) |

### Tab navigation
The **Workspace** screen uses `TabLayout` + `ViewPager2` with three swipeable tabs: **Projects**, **Tasks**, **Team**. One reusable `ItemsFragment` serves all tabs. A floating **+** button adds an item to the current tab.

### Navigation drawer
The **Home** screen has a toolbar with a menu icon that opens a navigation drawer: Dashboard, Projects, Tasks, Team, My Profile and Logout.

### Home and Project Detail now read from the database
Home shows the first assigned projects and a "Due soon" banner from the database. Tapping a project opens the Project Detail screen with stage progress and the project's real team.

---

## Navigation Flow

```
Splash --> Login --> Register --> (back to Login)
             |
             |--> Forgot Password --> Reset Password --> (back to Login)
             |
             v  (correct credentials)
           Home (toolbar + Navigation Drawer)
             |-- Drawer: Dashboard | Projects | Tasks | Team | Profile | Logout
             |-- Project card ------> Project Detail (progress + team)
             |-- Projects / Tasks / Team --> Workspace (Tabs: Projects | Tasks | Team)
             |        |-- Options menu (Search, Sort, Refresh, About, Logout)
             |        |-- Popup menu (three dots on a card)
             |        |-- Context menu (long-press a card)
             |        '-- + button (add item)
             '-- Profile --> Logout --> Login
```

All screens are connected with explicit Intents.

---

## Assignment 2 Features (still working)
- Splash, Login, Register, Forgot Password, Reset Password, Home and Profile screens
- LinearLayout, GridLayout and ConstraintLayout
- Input validation, strings.xml, night-mode colors, consistent boho-style design

## Notes
- Only the employee view is implemented. A manager view is future work.
- Schedule, Reports and Settings cards show a "coming soon" message.
- Fonts: Super Sunkissed (titles) and Cocogoose Pro trial (non-commercial use).

## How to Run
1. Clone the repository and open it in Android Studio.
2. Wait for Gradle sync, then run on an emulator or a phone with USB debugging.
3. Log in with the demo account above.
