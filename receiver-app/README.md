# SafeRoute — Emergency Contact Receiver & Sound Guide

This guide explains how a distinctive, piercing SOS emergency sound plays on an emergency contact's phone when SafeRoute transmits a distress signal.

---

## ⚠️ The Core Engineering Challenge: Why Regular SMS Doesn't Play a Siren by Default

On modern mobile operating systems (Android & iOS):
1. **Sandboxing & Privacy**: Plain SMS is delivered to the system text messaging app (Google Messages, Samsung Messages, Apple iMessage).
2. **Silent / DND Enclosure**: If the contact's phone is on Silent, Vibrate, or "Do Not Disturb" (DND), regular text messages will never make a loud noise.
3. **Sound Restrictions**: A sender cannot remotely execute code or change system volume on an arbitrary external phone via standard SMS alone.

To solve this for your college project, SafeRoute provides **two practical solutions**:
1. **The SafeRoute Emergency Receiver Companion App** (Dedicated automated alarm).
2. **Built-in Android Contact DND & Custom Tone Configuration** (Zero extra app required).

---

## 📱 Solution 1: The SafeRoute Emergency Receiver App (Included)

We have created the companion **SafeRoute Receiver** app in this directory (`receiver-app/`).

### How It Works:
```text
User Triggers SOS (Power Button / In-App)
               │
               ▼
Dispatches SMS with Header: "[SAFEROUTE-SOS] 🚨 EMERGENCY SOS! ..."
               │
               ▼
Emergency Contact's Phone Receives SMS
               │
               ▼
[SmsSosReceiver] captures SMS with priority 999
               │
               ├── 1. Wakes Screen (Full WakeLock + ShowWhenLocked)
               ├── 2. Bypasses DND / Silent via STREAM_ALARM at 100% Volume
               ├── 3. Programmatically Synthesizes 950Hz/650Hz Siren (AudioTrack)
               └── 4. Launches Full-Screen Emergency HUD with Google Maps Link
```

### Features:
- **AudioTrack 950Hz Siren**: Synthesizes a loud undulating distress wail programmatically using the device's alarm channel (`STREAM_ALARM`) at 100% volume. Works even if phone ringer is muted.
- **Lock Screen Pop-up**: `EmergencyAlertActivity` automatically displays on top of the lock screen with the sender's name and coordinates.
- **One-Tap Actions**:
  - 🗺️ **Open Live GPS on Google Maps**
  - 📞 **Call Contact**
  - 🚨 **Call National Police 112**
  - 🔇 **Silence Siren**

### How to Install & Test on the Receiver's Phone:
1. Open this `receiver-app` folder in Android Studio.
2. Connect the emergency contact's Android phone via USB (or test on an emulator).
3. Click **Run** (`Shift + F10`).
4. On the main screen, tap **"🔊 Test Emergency Siren Sound"** to test the siren at full blast!
5. Tap **"⚙️ Grant Do Not Disturb Override"** to ensure it sounds even during bedtime DND mode.

---

## 🛠️ Solution 2: Built-in Android Setup (No App Required on Receiver Phone)

If your emergency contact does not install the receiver app, you can configure their standard Android phone in 60 seconds:

### Step 1: Add User to "Starred Contacts" (Bypasses Do Not Disturb)
1. On the contact's phone, open **Contacts** and locate the user's name/number.
2. Tap the **⭐ Star** icon at the top of the contact card to mark them as a favorite.
3. Go to **Settings ➔ Sound & Vibration ➔ Do Not Disturb ➔ People (Who can interrupt)**.
4. Set **Messages** and **Calls** to: **"Starred contacts only"**.
*Result: Even if the contact is sleeping with DND on, messages from this user will ring through!*

### Step 2: Set a Custom Piercing Emergency Ringtone / Text Tone
1. Open the **Messages** app (or Contacts) on the receiver's phone.
2. Open the chat thread with the user and tap **Options (⋮) ➔ Details ➔ Notifications**.
3. Tap **Sound** and select a loud siren or alarm sound (e.g., "Alarm", "Siren", or a custom emergency tone).
4. Turn on **Vibrate** and set to strong or continuous pattern.

---

## 🎓 College Viva & Defense Questions

| Question | Strong Technical Answer |
| :--- | :--- |
| **Why can't standard SMS force a siren without special setup?** | Telephony security sandboxing prevents external SMS payloads from executing arbitrary audio code or raising system volume channels without receiver consent. |
| **How does the SafeRoute Receiver app bypass silent mode?** | It routes audio through `AudioAttributes.USAGE_ALARM` (`STREAM_ALARM`), which Android reserves for alarms and emergency alerts, overriding the standard media/ringer volume. |
| **How does the receiver app recognize SafeRoute alerts?** | All emergency texts use standardized headers (`[SAFEROUTE-SOS]`, `[SAFEROUTE-UPDATE]`, `[SAFEROUTE-SAFE]`), allowing `SmsSosReceiver` to filter and trigger exclusively on genuine distress signals. |
