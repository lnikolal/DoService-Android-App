# 📱 DoService Android App

An Android application for **managing service tasks**, designed as a **mobile extension of the [DoService Web Application (Spring Boot)](https://github.com/lnikolal/DoService-APP)**.  
It serves as the Android counterpart of the admin panel, enabling **admin** and **manager** users to view, edit, and create service tasks through an intuitive mobile interface.

---

## 🧩 Application Structure

The app consists of four main activities:

| Activity | Description |
|-----------|--------------|
| **MainActivity** | Handles user login using Basic Authentication |
| **DashboardActivity** | Displays all existing tasks and enables management actions |
| **EditTaskActivity** | Allows editing of existing tasks |
| **AddTaskActivity** | Enables creation of new tasks |

---

## ⚙️ Technologies and Libraries

### 🔗 Retrofit
Used for asynchronous communication with the backend REST API.

- Each request includes a **Basic Auth header** via the `AuthManager` class  
- JSON responses are automatically converted into Java objects (autoboxing)  
- Simple and efficient integration with REST endpoints  

### 🎨 FlexboxLayout
Used for dynamic rendering of technician checkboxes within **AddTaskActivity**.

- Provides a more flexible layout than `LinearLayout`  
- Adapts smoothly to various screen sizes  

---

## 🔐 Authentication and Permissions

- **Basic Auth** implemented using `SharedPreferences` — credentials are stored after a successful login  
- All subsequent requests automatically include saved credentials  
- Internet permission added in `AndroidManifest.xml`:
  ```xml
  <uses-permission android:name="android.permission.INTERNET" />
  ```
- `usesCleartextTraffic="true"` enabled (for HTTP communication during local development)

---

## 🧭 Activity Flow

### **MainActivity (Login)**
- User enters username and password  
- Displays a toast if fields are empty or if a network error occurs  
- On successful login → navigates to `DashboardActivity`

### **DashboardActivity**
- Displays a list of all tasks retrieved from the backend  
- Provides options to:  
  - ➕ Add new task (`AddTaskActivity`)  
  - ✏️ Edit existing task (`EditTaskActivity`)  
  - 🔄 Refresh the task list  
  - 🚪 Log out (removes credentials from `SharedPreferences`)

### **EditTaskActivity**
- Loads a task by its ID  
- If no changes are made → displays “No changes detected”  
- On successful update → shows confirmation message and returns to Dashboard  
- `Cancel` returns to Dashboard without modifications  

### **AddTaskActivity**
- Allows entry of all required fields for a new task:  
  - Client, date, description, service type, status, and assigned technicians  
- On success → displays confirmation and returns to Dashboard  
- On failure → displays error toast  

---

## ⚙️ Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/username/doservice-android.git
cd doservice-android
```

### 2. Open in Android Studio
- Open the project via **File → Open** and select the root folder.  
- Make sure **Android SDK 33+** is installed.  
- Gradle will automatically sync the required dependencies (Retrofit, Flexbox, etc.).

### 3. Configure Backend URL
- In `ApiClient.java`, update the base URL to point to your local or remote backend:
  ```java
  private static final String BASE_URL = "http://YOUR_LOCAL_IP:8080/api/";
  ```

### 4. Build & Run
- Connect an Android device or start an emulator  
- Build the app using:
  ```bash
  ./gradlew assembleDebug
  ```
- Run directly from Android Studio (**Run → Run 'app'**)  

### 5. Login
Use credentials of a valid user with **admin** or **manager** role (as defined in your DoService Spring Boot backend).

---

## 🧠 System Architecture

```
[DoService Web App - Spring Boot] <--> [REST API] <--> [DoService Android App]
```

- The web part (Spring Boot) includes the admin panel, authentication, and REST API  
- The Android part enables mobile access to the same data and functionality  

---

## 🎥 Demo & Interface Preview

A short demo video presentation of the Android app interface is available on YouTube:  

🎬 [Watch DoService Android App UI Demo](https://youtu.be/5ox7FbGBcK4)

> The original video file name: **DoService_app_UI.mp4**  
> *(The file is also included in the project archive for reference.)*

---

## 👨‍💻 Author

**Nikola Leposavić**  
📍 Belgrade, Serbia  
💼 [LinkedIn Profile](https://www.linkedin.com/in/nikola-leposavic)

---

## 📝 License

This project is released for **educational and demonstrational purposes**.  
Refactoring and further development are encouraged.
