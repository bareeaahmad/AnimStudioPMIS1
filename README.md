# ANIMORA STUDIO - Project Management Information System (Android)

A mobile app for an animation studio where employees log in, see their assigned projects, and track production progress (Script, Storyboard, Animation, Editing).
Built for the **Mobile App Development** course assignment (Common Screens).

**Student:** _your name and ID_
**Language / Tools:** Java + XML, Android Studio

---

## Demo Login

| Field | Value |
|---|---|
| Email | `admin@animora.com` |
| Password | `123456` |

Authentication is **simulated locally** with hardcoded values. No backend is used.

---

## Implemented Screens

| # | Screen | Features |
|---|---|---|
| 1 | **Splash** | Logo and app name, opens Login automatically after 2.5 seconds |
| 2 | **Login** | Email and password fields, Login, Register and Forgot Password |
| 3 | **Register** | Full name, email, password and confirm password with validation |
| 4 | **Forgot Password** | Email input and a simulated recovery message |
| 5 | **Reset Password** | New password and confirm password with validation |
| 6 | **Home** | Module cards in a grid (Projects, Tasks, Team, Schedule, Reports, Settings) and assigned project cards with progress bars |
| 7 | **Profile** | User information and Logout |
| + | **Project Detail** | Per-stage progress (Script, Storyboard, Animation, Editing), overall progress and the assigned team |

---

## Navigation Flow

```
Splash
  |
  v
Login ----------------> Register --------> (back to Login)
  |
  |------------------> Forgot Password --> Reset Password --> (back to Login)
  |
  v  (correct credentials)
Home -----------------> Project Detail --> (back to Home)
  |
  v
Profile --> Logout --> Login
```

All screens are connected with **explicit Intents**.
Logout clears the back stack, so the Back button cannot return to Home after logging out.

---

## Technical Requirements Covered

| Requirement | Where it is used |
|---|---|
| Default and alternative resources | `strings.xml` for all text, `colors.xml` and `colors.xml (night)` for light and dark mode |
| LinearLayout | Login, Register, Forgot Password, Reset Password, Profile |
| GridLayout | Home module cards (2 columns) |
| ConstraintLayout | Splash screen |
| Text, email and password inputs | `textPersonName`, `textEmailAddress` and `textPassword` (with show/hide eye icon) |
| Button clicks and validation | Required fields, valid email format, minimum 6-character password, matching passwords |
| Explicit Intents | Navigation between all Activities |
| Consistent interface | Shared palette, fonts, rounded cards and boho-style backgrounds on all screens |

### Validation rules
- Fields cannot be empty
- Email must be a valid format
- Password must be at least 6 characters
- Password and confirm password must match

---

## Notes

- **Password recovery is simulated.** No email is sent. After the confirmation message, the app opens the Reset Password screen, as the link in a real email would.
- **Demo data:** project names, progress and team members are hardcoded.
- **Only the employee view** is implemented. A manager view is planned as future work.
- Module cards other than Projects show a "coming soon" message.
- Fonts: **Super Sunkissed** (titles) and **Cocogoose Pro trial** (labels, non-commercial use).

---

## How to Run

1. Clone this repository and open it in Android Studio.
2. Wait for Gradle sync to finish.
3. Run the app on an emulator or a real phone with USB debugging enabled.
4. Log in with the demo account above.
