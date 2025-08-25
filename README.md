# PersianGeyser

**PersianGeyser** is a lightweight plugin for [GeyserMC](https://geysermc.org/) that fixes chat direction for **Persian (Farsi) and Arabic messages only**, which was originally made for [EldenGames](https://eldengames.com).  
English and other left-to-right languages remain untouched.

---

## ✨ Features
- 📝 Correct Right-to-Left rendering for Persian and Arabic chat messages.
- 🌐 English and other languages are not affected.
- 🔌 Plug-and-play – no configuration required.
- ⚡ Lightweight with no performance impact.
- 🔄 **Optional** PlaceholderAPI support.

---

## 📦 Installation
1. Download the latest release from [Releases](./releases).  
2. Place the `.jar` file in your `plugins/` folder.  
3. Restart your server.  
4. Done! Only Persian/Arabic messages will be displayed in RTL.

---

## 📖 Examples
Without PersianGeyser (wrong order):  وت رب دورد
With PersianGeyser installed: درود بر تو

---

## 🧩 PlaceholderAPI Integration
If you have [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) installed,  
PersianGeyser will automatically register the following placeholder:

- `%last_message%` → returns the player’s **last chat message** (after RTL fix if applicable).  

### Example usage:
- Show the player’s last message under their name with a scoreboard plugin.  
- Display recent messages in GUIs or tablist for easier communication.  

---

## ⚙️ Configuration
PersianGeyser includes a simple `config.yml` where you can:  
- Define **group-based chat formats** (e.g. different layouts per permission group).  
- Customize message appearance for your community.  

### 🔄 Reloading
To apply changes without restarting your server:  

/chatreload

**Permission:** `persiangeyser.reload`  

---

## 🛠️ Development
To build from source:  
```bash
git clone https://github.com/ElMand-o/PersianGeyser.git
cd PersianGeyser
./gradlew build

